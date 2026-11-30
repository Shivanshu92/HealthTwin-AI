# HealthTwin AI - Machine Learning Microservice

Python FastAPI microservice providing intelligent disease-risk estimation (Diabetes and Heart Disease) and explainable AI insights for the HealthTwin AI platform.

## Architecture
- **Framework**: FastAPI (Asynchronous Python REST API)
- **Engine**: scikit-learn, Pandas, NumPy, Joblib, SHAP
- **Port**: 8001
- Risk scores are model-estimated probabilities and are not calibrated; they are not clinical diagnoses.
- Training selects candidate models by cross-validation F1; held-out test metrics are reported after selection.

## Benchmark Datasets
1. **Pima Indians Diabetes Dataset**:
   - Source: National Institute of Diabetes and Digestive and Kidney Diseases
   - Size: 768 samples, 8 clinical features
   - Selected Model: Logistic Regression (balanced) with median imputation & standard scaling
   - Recorded evaluation: ROC-AUC: 0.8126, F1: 0.6496, Recall: 0.7037

2. **UCI Cleveland Heart Disease Dataset**:
   - Source: University of California Irvine ML Repository
   - Size: 303 samples, 13 clinical features
   - Selected Model: Random Forest Classifier (120 estimators)
   - Recorded evaluation: ROC-AUC: 0.9145, Accuracy: 81.97%, F1: 0.8533, Recall: 96.97%

These are the existing artifact metrics, not newly reproduced results. Their original model selection used the held-out test F1, so they should be treated as exploratory rather than independent performance estimates. The training script now selects candidates by cross-validation F1; the checked-in model artifacts have not been retrained.

## Endpoints
- `GET /health`: Microservice health check & model readiness.
- `GET /model-info`: Comprehensive model parameters, evaluated features, and metrics.
- `POST /predict/diabetes`: Estimates diabetes risk probability with feature contribution explanations.
- `POST /predict/heart-disease`: Estimates cardiovascular disease risk with feature contribution explanations.

## Startup
```bash
python -m uvicorn app.main:app --host 127.0.0.1 --port 8001 --reload
```

## Testing
```bash
pytest tests/
```
