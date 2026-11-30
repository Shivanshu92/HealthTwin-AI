import urllib.request
import os
import pandas as pd

datasets_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "datasets"))
os.makedirs(datasets_dir, exist_ok=True)

diabetes_path = os.path.join(datasets_dir, "diabetes.csv")
heart_path = os.path.join(datasets_dir, "heart.csv")

# 1. Pima Indians Diabetes Dataset
# Column names: Pregnancies, Glucose, BloodPressure, SkinThickness, Insulin, BMI, DiabetesPedigreeFunction, Age, Outcome
diabetes_url = "https://raw.githubusercontent.com/jbrownlee/Datasets/master/pima-indians-diabetes.data.csv"
diabetes_cols = ["Pregnancies", "Glucose", "BloodPressure", "SkinThickness", "Insulin", "BMI", "DiabetesPedigreeFunction", "Age", "Outcome"]

try:
    print(f"Downloading Diabetes dataset from {diabetes_url}...")
    df_diabetes = pd.read_csv(diabetes_url, header=None, names=diabetes_cols)
    df_diabetes.to_csv(diabetes_path, index=False)
    print(f"Saved Diabetes dataset: {len(df_diabetes)} rows, {len(df_diabetes.columns)} columns to {diabetes_path}")
except Exception as e:
    raise RuntimeError("Failed to download the diabetes dataset") from e

# 2. Cleveland Heart Disease Dataset
# Standard UCI Heart Disease dataset with columns: age,sex,cp,trestbps,chol,fbs,restecg,thalach,exang,oldpeak,slope,ca,thal,target
heart_url = "https://raw.githubusercontent.com/amankharwal/Website-data/master/heart.csv"

try:
    print(f"Downloading Heart Disease dataset from {heart_url}...")
    df_heart = pd.read_csv(heart_url)
    df_heart.to_csv(heart_path, index=False)
    print(f"Saved Heart Disease dataset: {len(df_heart)} rows, {len(df_heart.columns)} columns to {heart_path}")
except Exception as e:
    raise RuntimeError("Failed to download the heart disease dataset") from e
