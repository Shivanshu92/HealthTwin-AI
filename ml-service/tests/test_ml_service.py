import pytest
import runpy
from pathlib import Path
import pandas as pd
from fastapi.testclient import TestClient
from app.main import app
from app.predictor import predictor

client = TestClient(app)

def test_health_check():
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "UP"
    assert data["diabetes_model_loaded"] is True
    assert data["heart_model_loaded"] is True
    assert data["status"] == "UP"

def test_model_info():
    response = client.get("/model-info")
    assert response.status_code == 200
    data = response.json()
    assert "models" in data
    assert "diabetes" in data["models"]
    assert "heart_disease" in data["models"]
    assert len(data["models"]["diabetes"]["features"]) == 8
    assert len(data["models"]["heart_disease"]["features"]) == 13
    assert data["status"] == "OPERATIONAL"

def test_predict_diabetes_low_risk():
    payload = {
        "patientId": "P101",
        "pregnancies": 1,
        "glucose": 85.0,
        "bloodPressure": 70.0,
        "skinThickness": 20.0,
        "insulin": 75.0,
        "bmi": 22.4,
        "diabetesPedigreeFunction": 0.25,
        "age": 28
    }
    response = client.post("/predict/diabetes", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert data["diseaseType"] == "DIABETES"
    assert 0.0 <= data["riskScore"] <= 1.0
    assert data["riskLevel"] in ["LOW", "MODERATE", "HIGH"]
    assert len(data["featureContributions"]) > 0
    assert "clinicalDisclaimer" in data

def test_predict_diabetes_high_risk():
    payload = {
        "patientId": "P102",
        "pregnancies": 6,
        "glucose": 195.0,
        "bloodPressure": 96.0,
        "skinThickness": 38.0,
        "insulin": 240.0,
        "bmi": 38.5,
        "diabetesPedigreeFunction": 0.85,
        "age": 55
    }
    response = client.post("/predict/diabetes", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert data["riskScore"] > 0.5
    assert data["riskLevel"] in ["MODERATE", "HIGH"]

def test_predict_heart_disease():
    payload = {
        "patientId": "P103",
        "age": 58,
        "sex": 1,
        "cp": 2,
        "trestbps": 140.0,
        "chol": 260.0,
        "fbs": 1,
        "restecg": 0,
        "thalach": 155.0,
        "exang": 0,
        "oldpeak": 1.4,
        "slope": 1,
        "ca": 0,
        "thal": 2
    }
    response = client.post("/predict/heart-disease", json=payload)
    assert response.status_code == 200
    data = response.json()
    assert data["diseaseType"] == "HEART_DISEASE"
    assert 0.0 <= data["riskScore"] <= 1.0
    assert len(data["featureContributions"]) == 13
    assert any("SHAP" in c["description"] for c in data["featureContributions"])

def test_invalid_input_validation():
    # Glucose out of range (negative or over 400)
    payload = {
        "glucose": 500.0,
        "bloodPressure": 80.0,
        "bmi": 25.0,
        "age": 30
    }
    response = client.post("/predict/diabetes", json=payload)
    assert response.status_code == 422  # Unprocessable Entity

def test_invalid_heart_input_validation():
    payload = {
        "age": 200,
        "sex": 1,
        "cp": 2,
        "trestbps": 120.0,
        "chol": 200.0,
        "thalach": 150.0
    }
    response = client.post("/predict/heart-disease", json=payload)
    assert response.status_code == 422

def test_diabetes_zero_missing_values_match_training_imputation():
    payload = {
        "pregnancies": 1,
        "glucose": 120.0,
        "bloodPressure": 70.0,
        "skinThickness": 0.0,
        "insulin": 0.0,
        "bmi": 25.0,
        "diabetesPedigreeFunction": 0.5,
        "age": 35
    }
    zero_response = client.post("/predict/diabetes", json=payload)
    imputed_values = predictor.diabetes_bundle["pipeline"].named_steps["imputer"].statistics_
    feature_names = predictor.diabetes_bundle["feature_names"]
    imputed_payload = dict(payload)
    imputed_payload["skinThickness"] = float(imputed_values[feature_names.index("SkinThickness")])
    imputed_payload["insulin"] = float(imputed_values[feature_names.index("Insulin")])
    imputed_response = client.post("/predict/diabetes", json=imputed_payload)

    assert zero_response.status_code == 200
    assert imputed_response.status_code == 200
    assert zero_response.json()["riskScore"] == imputed_response.json()["riskScore"]
    assert zero_response.json()["featuresAnalyzed"]["Insulin"] == 0.0

def test_prediction_error_does_not_expose_internal_exception(monkeypatch):
    def fail_prediction(_request):
        raise ValueError("private model internals")

    monkeypatch.setattr(predictor, "predict_diabetes", fail_prediction)
    response = client.post("/predict/diabetes", json={
        "glucose": 120.0,
        "bloodPressure": 70.0,
        "bmi": 25.0,
        "age": 35
    })

    assert response.status_code == 500
    assert response.json()["detail"] == "Diabetes risk prediction failed"
    assert "private model internals" not in response.text

def test_missing_model_reports_degraded_readiness_and_service_unavailable(monkeypatch):
    monkeypatch.setattr(predictor, "diabetes_bundle", None)
    health_response = client.get("/health")
    prediction_response = client.post("/predict/diabetes", json={
        "glucose": 120.0,
        "bloodPressure": 70.0,
        "bmi": 25.0,
        "age": 35
    })

    assert health_response.status_code == 503
    assert health_response.json()["status"] == "DEGRADED"
    assert prediction_response.status_code == 503
    assert prediction_response.json()["detail"] == "Diabetes prediction model is unavailable"

def test_cors_rejects_unconfigured_origin():
    response = client.options(
        "/health",
        headers={
            "Origin": "https://untrusted.example",
            "Access-Control-Request-Method": "GET"
        }
    )

    assert "access-control-allow-origin" not in response.headers

def test_dataset_download_failure_exits_with_error(monkeypatch):
    def fail_read_csv(*_args, **_kwargs):
        raise OSError("dataset host unavailable")

    script_path = Path(__file__).parents[1] / "train" / "download_datasets.py"
    monkeypatch.setattr(pd, "read_csv", fail_read_csv)

    with pytest.raises(RuntimeError, match="Failed to download the diabetes dataset"):
        runpy.run_path(str(script_path))
