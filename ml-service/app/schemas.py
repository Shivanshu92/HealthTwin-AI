from pydantic import BaseModel, Field
from typing import List, Dict, Optional, Any

class FeatureContribution(BaseModel):
    feature: str
    value: float
    importance: float
    impact: str  # "INCREASES_RISK", "DECREASES_RISK", "NEUTRAL"
    description: str

class DiabetesPredictionRequest(BaseModel):
    patientId: Optional[str] = None
    pregnancies: int = Field(default=0, ge=0, le=25, description="Number of pregnancies")
    glucose: float = Field(..., ge=40.0, le=400.0, description="Fasting plasma glucose (mg/dL)")
    bloodPressure: float = Field(..., ge=30.0, le=220.0, description="Diastolic blood pressure (mm Hg)")
    skinThickness: float = Field(default=20.0, ge=0.0, le=100.0, description="Triceps skin fold thickness (mm)")
    insulin: float = Field(default=80.0, ge=0.0, le=900.0, description="2-Hour serum insulin (mu U/ml)")
    bmi: float = Field(..., ge=10.0, le=70.0, description="Body Mass Index (weight in kg / (height in m)^2)")
    diabetesPedigreeFunction: float = Field(default=0.47, ge=0.05, le=3.0, description="Diabetes pedigree function score")
    age: int = Field(..., ge=1, le=120, description="Age in years")

class HeartPredictionRequest(BaseModel):
    patientId: Optional[str] = None
    age: int = Field(..., ge=18, le=120, description="Age in years")
    sex: int = Field(..., ge=0, le=1, description="Sex (1 = male; 0 = female)")
    cp: int = Field(..., ge=0, le=3, description="Chest pain type (0-3)")
    trestbps: float = Field(..., ge=60.0, le=240.0, description="Resting blood pressure (mm Hg)")
    chol: float = Field(..., ge=100.0, le=600.0, description="Serum cholesterol in mg/dl")
    fbs: int = Field(default=0, ge=0, le=1, description="Fasting blood sugar > 120 mg/dl (1 = true; 0 = false)")
    restecg: int = Field(default=0, ge=0, le=2, description="Resting electrocardiographic results (0-2)")
    thalach: float = Field(..., ge=50.0, le=240.0, description="Maximum heart rate achieved")
    exang: int = Field(default=0, ge=0, le=1, description="Exercise induced angina (1 = yes; 0 = no)")
    oldpeak: float = Field(default=0.0, ge=0.0, le=10.0, description="ST depression induced by exercise relative to rest")
    slope: int = Field(default=1, ge=0, le=2, description="Slope of the peak exercise ST segment (0-2)")
    ca: int = Field(default=0, ge=0, le=4, description="Number of major vessels colored by flourosopy (0-4)")
    thal: int = Field(default=2, ge=0, le=3, description="Thalassemia (0 = normal, 1 = fixed defect, 2 = reversible defect, 3 = other)")

class PredictionResponse(BaseModel):
    predictionId: str
    diseaseType: str
    patientId: Optional[str] = None
    prediction: int  # 0 or 1
    riskScore: float  # Model-estimated probability; calibration has not been evaluated
    riskLevel: str  # "LOW", "MODERATE", "HIGH"
    modelIdentifier: str
    modelVersion: str
    featuresAnalyzed: Dict[str, float]
    featureContributions: List[FeatureContribution]
    clinicalDisclaimer: str
    timestamp: str

class ModelInfoResponse(BaseModel):
    serviceName: str
    version: str
    status: str
    models: Dict[str, Any]
