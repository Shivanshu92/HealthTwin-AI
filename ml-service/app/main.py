import os
import json
import logging
from fastapi import FastAPI, HTTPException, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from .schemas import (
    DiabetesPredictionRequest, HeartPredictionRequest,
    PredictionResponse, ModelInfoResponse
)
from .predictor import predictor, CLINICAL_DISCLAIMER, MODELS_DIR
from .predictor import ModelUnavailableError

logger = logging.getLogger(__name__)
allowed_origins = [
    origin.strip()
    for origin in os.getenv(
        "APP_CORS_ALLOWED_ORIGINS",
        "http://localhost:5173,http://localhost:3000"
    ).split(",")
    if origin.strip()
]

app = FastAPI(
    title="HealthTwin AI Machine Learning Microservice",
    description="Intelligent Disease-Risk Prediction and Explainable AI Service for Patient Digital Twins",
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=allowed_origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/health", tags=["System"])
def health_check():
    ready = predictor.is_ready
    return JSONResponse(
        status_code=status.HTTP_200_OK if ready else status.HTTP_503_SERVICE_UNAVAILABLE,
        content={
            "status": "UP" if ready else "DEGRADED",
            "service": "HealthTwin-AI-ML-Service",
            "diabetes_model_loaded": predictor.diabetes_bundle is not None,
            "heart_model_loaded": predictor.heart_bundle is not None,
            "disclaimer": CLINICAL_DISCLAIMER
        }
    )

@app.get("/model-info", response_model=ModelInfoResponse, tags=["Metadata"])
def get_model_info():
    metrics_file = os.path.join(MODELS_DIR, "evaluation_metrics.json")
    metrics_data = {}
    if os.path.exists(metrics_file):
        try:
            with open(metrics_file, "r") as f:
                metrics_data = json.load(f)
        except Exception as e:
            logger.exception("Unable to read model evaluation metrics from %s", metrics_file)
            metrics_data = {}

    return ModelInfoResponse(
        serviceName="HealthTwin AI ML Microservice",
        version="1.0.0",
        status="OPERATIONAL" if predictor.is_ready else "DEGRADED",
        models={
            "diabetes": {
                "algorithm": predictor.diabetes_bundle["model_name"] if predictor.diabetes_bundle else "Not loaded",
                "features": predictor.diabetes_bundle["feature_names"] if predictor.diabetes_bundle else [],
                "metrics": predictor.diabetes_bundle["metrics"] if predictor.diabetes_bundle else {}
            },
            "heart_disease": {
                "algorithm": predictor.heart_bundle["model_name"] if predictor.heart_bundle else "Not loaded",
                "features": predictor.heart_bundle["feature_names"] if predictor.heart_bundle else [],
                "metrics": predictor.heart_bundle["metrics"] if predictor.heart_bundle else {}
            },
            "benchmark_evaluation": metrics_data
        }
    )

@app.post("/predict/diabetes", response_model=PredictionResponse, tags=["Prediction"])
def predict_diabetes_risk(request: DiabetesPredictionRequest):
    try:
        return predictor.predict_diabetes(request)
    except ModelUnavailableError:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="Diabetes prediction model is unavailable"
        )
    except Exception as e:
        logger.exception("Diabetes risk prediction failed")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="Diabetes risk prediction failed"
        )

@app.post("/predict/heart-disease", response_model=PredictionResponse, tags=["Prediction"])
def predict_heart_risk(request: HeartPredictionRequest):
    try:
        return predictor.predict_heart_disease(request)
    except ModelUnavailableError:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="Heart disease prediction model is unavailable"
        )
    except Exception as e:
        logger.exception("Heart disease risk prediction failed")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="Heart disease risk prediction failed"
        )
