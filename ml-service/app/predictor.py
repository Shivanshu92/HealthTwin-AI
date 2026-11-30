import os
import uuid
import datetime
import logging
import joblib
import numpy as np
import pandas as pd
import shap
from typing import List
from .schemas import (
    DiabetesPredictionRequest, HeartPredictionRequest,
    PredictionResponse, FeatureContribution
)

BASE_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
MODELS_DIR = os.path.join(BASE_DIR, "models")
logger = logging.getLogger(__name__)

DIABETES_FEATURES = [
    "Pregnancies", "Glucose", "BloodPressure", "SkinThickness",
    "Insulin", "BMI", "DiabetesPedigreeFunction", "Age"
]
HEART_FEATURES = [
    "age", "sex", "cp", "trestbps", "chol", "fbs", "restecg",
    "thalach", "exang", "oldpeak", "slope", "ca", "thal"
]

CLINICAL_DISCLAIMER = (
    "HealthTwin AI is an academic research prototype designed for educational decision support. "
    "This prediction is an estimated statistical probability and does NOT constitute a medical diagnosis. "
    "Feature importance shows statistical contribution to this model's output and does not imply medical causation. "
    "Please consult a certified medical practitioner for any clinical evaluations."
)


class ModelUnavailableError(RuntimeError):
    pass


class ModelPredictor:
    def __init__(self):
        self.diabetes_bundle = None
        self.heart_bundle = None
        self.diabetes_explainer = None
        self.heart_explainer = None
        self.load_models()

    def load_models(self):
        diabetes_path = os.path.join(MODELS_DIR, "diabetes_model.joblib")
        if os.path.exists(diabetes_path):
            self.diabetes_bundle = joblib.load(diabetes_path)
            self._validate_bundle(self.diabetes_bundle, DIABETES_FEATURES, "diabetes")
            logger.info("Loaded diabetes model: %s", self.diabetes_bundle["model_name"])
            self._init_diabetes_explainer()
        else:
            logger.error("Diabetes model artifact not found: %s", diabetes_path)

        heart_path = os.path.join(MODELS_DIR, "heart_model.joblib")
        if os.path.exists(heart_path):
            self.heart_bundle = joblib.load(heart_path)
            self._validate_bundle(self.heart_bundle, HEART_FEATURES, "heart disease")
            logger.info("Loaded heart disease model: %s", self.heart_bundle["model_name"])
            self._init_heart_explainer()
        else:
            logger.error("Heart disease model artifact not found: %s", heart_path)

    @staticmethod
    def _validate_bundle(bundle, expected_features, model_label):
        if not isinstance(bundle, dict):
            raise ValueError(f"{model_label} model artifact must be a mapping")
        if bundle.get("feature_names") != expected_features:
            raise ValueError(f"{model_label} model artifact has unexpected feature ordering")
        pipeline = bundle.get("pipeline")
        if pipeline is None or not {"imputer", "scaler", "classifier"}.issubset(pipeline.named_steps):
            raise ValueError(f"{model_label} model artifact has an invalid pipeline")
        classes = getattr(pipeline, "classes_", [])
        if 1 not in classes:
            raise ValueError(f"{model_label} model artifact does not expose positive class 1")
        if not bundle.get("model_name"):
            raise ValueError(f"{model_label} model artifact has no model name")

    @property
    def is_ready(self):
        return self.diabetes_bundle is not None and self.heart_bundle is not None

    def _init_diabetes_explainer(self):
        try:
            clf = self.diabetes_bundle["pipeline"].named_steps["classifier"]
            bg = self.diabetes_bundle.get("background_scaled")
            if hasattr(clf, "coef_") and bg is not None:
                self.diabetes_explainer = shap.LinearExplainer(clf, bg)
            elif hasattr(clf, "estimators_"):
                self.diabetes_explainer = shap.TreeExplainer(clf)
        except Exception as e:
            logger.warning("Diabetes SHAP explainer initialization failed: %s", e)

    def _init_heart_explainer(self):
        try:
            clf = self.heart_bundle["pipeline"].named_steps["classifier"]
            if hasattr(clf, "estimators_"):
                self.heart_explainer = shap.TreeExplainer(clf)
        except Exception as e:
            logger.warning("Heart disease SHAP explainer initialization failed: %s", e)

    def _determine_risk_level(self, prob: float) -> str:
        if prob < 0.35:
            return "LOW"
        elif prob < 0.65:
            return "MODERATE"
        else:
            return "HIGH"

    def _extract_shap_effects(self, explainer, X_scaled: np.ndarray, n_features: int) -> np.ndarray | None:
        if explainer is None:
            return None
        try:
            shap_vals = explainer.shap_values(X_scaled)
            if isinstance(shap_vals, list):
                arr = np.asarray(shap_vals[1] if len(shap_vals) > 1 else shap_vals[0])
                return arr[0] if arr.ndim == 2 else arr
            arr = np.asarray(shap_vals)
            if arr.ndim == 3:
                return arr[0, :, 1]
            if arr.ndim == 2:
                return arr[0]
            if arr.ndim == 1 and len(arr) == n_features:
                return arr
        except Exception as e:
            logger.warning("SHAP calculation failed: %s", e)
        return None

    def predict_diabetes(self, req: DiabetesPredictionRequest) -> PredictionResponse:
        if not self.diabetes_bundle:
            raise ModelUnavailableError("Diabetes model is not loaded")

        pipeline = self.diabetes_bundle["pipeline"]
        feature_names = self.diabetes_bundle["feature_names"]

        feature_dict = {
            "Pregnancies": float(req.pregnancies),
            "Glucose": float(req.glucose),
            "BloodPressure": float(req.bloodPressure),
            "SkinThickness": float(req.skinThickness),
            "Insulin": float(req.insulin),
            "BMI": float(req.bmi),
            "DiabetesPedigreeFunction": float(req.diabetesPedigreeFunction),
            "Age": float(req.age)
        }

        X = pd.DataFrame([feature_dict])[feature_names]
        missing_indicators = ["Glucose", "BloodPressure", "SkinThickness", "Insulin", "BMI"]
        X.loc[:, missing_indicators] = X.loc[:, missing_indicators].replace(0, np.nan)
        prob = float(pipeline.predict_proba(X)[0, 1])
        pred = int(pipeline.predict(X)[0])
        risk_level = self._determine_risk_level(prob)

        contributions: List[FeatureContribution] = []
        try:
            imputer = pipeline.named_steps["imputer"]
            scaler = pipeline.named_steps["scaler"]
            clf = pipeline.named_steps["classifier"]

            X_imp = imputer.transform(X)
            X_scaled = scaler.transform(X_imp)

            effects = self._extract_shap_effects(self.diabetes_explainer, X_scaled, len(feature_names))
            source_method = "SHAP"
            if effects is None and hasattr(clf, "coef_"):
                effects = X_scaled[0] * clf.coef_[0]
                source_method = "LinearCoef"

            if effects is not None:
                for name, effect in zip(feature_names, effects):
                    eff_val = float(effect)
                    val = feature_dict[name]
                    impact = "INCREASES_RISK" if eff_val > 0.02 else ("DECREASES_RISK" if eff_val < -0.02 else "NEUTRAL")
                    direction_txt = "increases" if eff_val > 0 else "decreases"
                    desc = f"{name} ({val}) {direction_txt} model risk output ({source_method}: {eff_val:+.3f})"
                    contributions.append(FeatureContribution(
                        feature=name,
                        value=float(val),
                        importance=float(round(abs(eff_val), 4)),
                        impact=impact,
                        description=desc
                    ))
                contributions.sort(key=lambda x: x.importance, reverse=True)
        except Exception as e:
            logger.warning("Diabetes explanation generation failed: %s", e)

        return PredictionResponse(
            predictionId=str(uuid.uuid4()),
            diseaseType="DIABETES",
            patientId=req.patientId,
            prediction=pred,
            riskScore=round(prob, 4),
            riskLevel=risk_level,
            modelIdentifier=self.diabetes_bundle["model_name"],
            modelVersion="v1.1-SHAP",
            featuresAnalyzed=feature_dict,
            featureContributions=contributions,
            clinicalDisclaimer=CLINICAL_DISCLAIMER,
            timestamp=datetime.datetime.now(datetime.timezone.utc).isoformat()
        )

    def predict_heart_disease(self, req: HeartPredictionRequest) -> PredictionResponse:
        if not self.heart_bundle:
            raise ModelUnavailableError("Heart disease model is not loaded")

        pipeline = self.heart_bundle["pipeline"]
        feature_names = self.heart_bundle["feature_names"]

        feature_dict = {
            "age": float(req.age),
            "sex": float(req.sex),
            "cp": float(req.cp),
            "trestbps": float(req.trestbps),
            "chol": float(req.chol),
            "fbs": float(req.fbs),
            "restecg": float(req.restecg),
            "thalach": float(req.thalach),
            "exang": float(req.exang),
            "oldpeak": float(req.oldpeak),
            "slope": float(req.slope),
            "ca": float(req.ca),
            "thal": float(req.thal)
        }

        X = pd.DataFrame([feature_dict])[feature_names]
        prob = float(pipeline.predict_proba(X)[0, 1])
        pred = int(pipeline.predict(X)[0])
        risk_level = self._determine_risk_level(prob)

        contributions: List[FeatureContribution] = []
        try:
            clf = pipeline.named_steps["classifier"]
            scaler = pipeline.named_steps["scaler"]
            imputer = pipeline.named_steps["imputer"]

            X_imp = imputer.transform(X)
            X_scaled = scaler.transform(X_imp)

            effects = self._extract_shap_effects(self.heart_explainer, X_scaled, len(feature_names))
            if effects is not None:
                for name, effect in zip(feature_names, effects):
                    eff_val = float(effect)
                    val = feature_dict[name]
                    impact = "INCREASES_RISK" if eff_val > 0.01 else ("DECREASES_RISK" if eff_val < -0.01 else "NEUTRAL")
                    direction_txt = "pushes risk higher" if eff_val > 0 else "lowers risk estimate"
                    desc = f"{name} ({val}) {direction_txt} (TreeSHAP: {eff_val:+.3f})"
                    contributions.append(FeatureContribution(
                        feature=name,
                        value=float(val),
                        importance=float(round(abs(eff_val), 4)),
                        impact=impact,
                        description=desc
                    ))
                contributions.sort(key=lambda x: x.importance, reverse=True)
            elif hasattr(clf, "feature_importances_"):
                importances = clf.feature_importances_
                for name, imp, scaled_val in zip(feature_names, importances, X_scaled[0]):
                    val = feature_dict[name]
                    impact = "NEUTRAL"
                    desc = f"{name} ({val}) has {round(imp*100, 1)}% global feature importance; direction is not provided"
                    contributions.append(FeatureContribution(
                        feature=name,
                        value=float(val),
                        importance=float(round(imp, 4)),
                        impact=impact,
                        description=desc
                    ))
                contributions.sort(key=lambda x: x.importance, reverse=True)
        except Exception as e:
            logger.warning("Heart disease explanation generation failed: %s", e)

        return PredictionResponse(
            predictionId=str(uuid.uuid4()),
            diseaseType="HEART_DISEASE",
            patientId=req.patientId,
            prediction=pred,
            riskScore=round(prob, 4),
            riskLevel=risk_level,
            modelIdentifier=self.heart_bundle["model_name"],
            modelVersion="v1.1-SHAP",
            featuresAnalyzed=feature_dict,
            featureContributions=contributions,
            clinicalDisclaimer=CLINICAL_DISCLAIMER,
            timestamp=datetime.datetime.now(datetime.timezone.utc).isoformat()
        )


predictor = ModelPredictor()
