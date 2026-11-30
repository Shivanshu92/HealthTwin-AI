import os
import json
import joblib
import numpy as np
import pandas as pd
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from sklearn.model_selection import train_test_split, cross_val_score, StratifiedKFold
from sklearn.preprocessing import StandardScaler
from sklearn.impute import SimpleImputer
from sklearn.pipeline import Pipeline
from sklearn.linear_model import LogisticRegression
from sklearn.ensemble import RandomForestClassifier, GradientBoostingClassifier
from sklearn.metrics import (
    accuracy_score, precision_score, recall_score, f1_score,
    roc_auc_score, average_precision_score, confusion_matrix, roc_curve
)

BASE_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
DATASETS_DIR = os.path.join(BASE_DIR, "datasets")
MODELS_DIR = os.path.join(BASE_DIR, "models")
PLOTS_DIR = os.path.join(MODELS_DIR, "plots")
os.makedirs(MODELS_DIR, exist_ok=True)
os.makedirs(PLOTS_DIR, exist_ok=True)

RANDOM_STATE = 42


def _save_evaluation_plots(task_slug: str, title: str, y_test, y_prob, cm: list, roc_auc: float):
    fig, axes = plt.subplots(1, 2, figsize=(10, 4))

    fpr, tpr, _ = roc_curve(y_test, y_prob)
    axes[0].plot(fpr, tpr, color="#0d9488", lw=2, label=f"ROC curve (AUC = {roc_auc:.3f})")
    axes[0].plot([0, 1], [0, 1], color="#94a3b8", lw=1, linestyle="--")
    axes[0].set_xlabel("False Positive Rate")
    axes[0].set_ylabel("True Positive Rate")
    axes[0].set_title(f"{title} - ROC Curve")
    axes[0].legend(loc="lower right")
    axes[0].grid(alpha=0.25)

    cm_arr = np.array(cm)
    axes[1].imshow(cm_arr, interpolation="nearest", cmap=plt.cm.Blues)
    axes[1].set_title(f"{title} - Confusion Matrix")
    tick_marks = np.arange(2)
    axes[1].set_xticks(tick_marks)
    axes[1].set_yticks(tick_marks)
    axes[1].set_xticklabels(["Negative (0)", "Positive (1)"])
    axes[1].set_yticklabels(["Negative (0)", "Positive (1)"])
    axes[1].set_ylabel("Actual")
    axes[1].set_xlabel("Predicted")
    thresh = cm_arr.max() / 2.0
    for i in range(cm_arr.shape[0]):
        for j in range(cm_arr.shape[1]):
            axes[1].text(
                j, i, format(cm_arr[i, j], "d"),
                ha="center", va="center",
                color="white" if cm_arr[i, j] > thresh else "black",
                fontsize=12, fontweight="bold"
            )

    plt.tight_layout()
    plot_path = os.path.join(PLOTS_DIR, f"{task_slug}_evaluation.png")
    plt.savefig(plot_path, dpi=150)
    plt.close(fig)
    print(f"Saved evaluation plot to {plot_path}")


def train_diabetes():
    print("--- Training Diabetes Risk Prediction Model ---")
    data_path = os.path.join(DATASETS_DIR, "diabetes.csv")
    df = pd.read_csv(data_path)

    impute_cols = ["Glucose", "BloodPressure", "SkinThickness", "Insulin", "BMI"]
    for col in impute_cols:
        df[col] = df[col].replace(0, np.nan)

    feature_cols = [
        "Pregnancies", "Glucose", "BloodPressure", "SkinThickness",
        "Insulin", "BMI", "DiabetesPedigreeFunction", "Age"
    ]
    X = df[feature_cols]
    y = df["Outcome"]

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=RANDOM_STATE, stratify=y
    )

    candidates = {
        "RandomForest_Balanced": RandomForestClassifier(
            n_estimators=150, max_depth=6, min_samples_split=4,
            class_weight="balanced", random_state=RANDOM_STATE
        ),
        "RandomForest_Standard": RandomForestClassifier(
            n_estimators=150, max_depth=6, min_samples_split=4,
            random_state=RANDOM_STATE
        ),
        "GradientBoosting": GradientBoostingClassifier(
            n_estimators=120, learning_rate=0.06, max_depth=3,
            random_state=RANDOM_STATE
        ),
        "LogisticRegression": LogisticRegression(
            max_iter=1000, class_weight="balanced", random_state=RANDOM_STATE
        )
    }

    results = {}
    best_name = None
    best_cv_f1 = -1
    best_pipeline = None
    best_metrics = None
    best_y_prob = None

    for name, clf in candidates.items():
        pipe = Pipeline([
            ("imputer", SimpleImputer(strategy="median")),
            ("scaler", StandardScaler()),
            ("classifier", clf)
        ])

        cv_scores = cross_val_score(
            pipe, X_train, y_train,
            cv=StratifiedKFold(n_splits=5, shuffle=True, random_state=RANDOM_STATE),
            scoring="f1"
        )
        pipe.fit(X_train, y_train)

        y_pred = pipe.predict(X_test)
        y_prob = pipe.predict_proba(X_test)[:, 1]

        acc = float(accuracy_score(y_test, y_pred))
        prec = float(precision_score(y_test, y_pred, zero_division=0))
        rec = float(recall_score(y_test, y_pred, zero_division=0))
        f1 = float(f1_score(y_test, y_pred, zero_division=0))
        auc = float(roc_auc_score(y_test, y_prob))
        pr_auc = float(average_precision_score(y_test, y_prob))
        cm = confusion_matrix(y_test, y_pred).tolist()

        results[name] = {
            "cv_f1_mean": float(np.mean(cv_scores)),
            "cv_f1_std": float(np.std(cv_scores)),
            "test_accuracy": acc,
            "test_precision": prec,
            "test_recall": rec,
            "test_f1": f1,
            "test_roc_auc": auc,
            "test_pr_auc": pr_auc,
            "confusion_matrix": cm
        }
        print(f"[{name}] Acc: {acc:.4f}, Prec: {prec:.4f}, Rec: {rec:.4f}, F1: {f1:.4f}, ROC-AUC: {auc:.4f}, PR-AUC: {pr_auc:.4f}")

        cv_f1 = float(np.mean(cv_scores))
        if cv_f1 > best_cv_f1:
            best_cv_f1 = cv_f1
            best_name = name
            best_pipeline = pipe
            best_metrics = results[name]
            best_y_prob = y_prob

    print(f"-> Selected Diabetes Model: {best_name} with cross-validation F1: {best_cv_f1:.4f}")
    _save_evaluation_plots("diabetes", f"Diabetes ({best_name})", y_test, best_y_prob, best_metrics["confusion_matrix"], best_metrics["test_roc_auc"])

    X_train_imp = best_pipeline.named_steps["imputer"].transform(X_train)
    X_train_scaled = best_pipeline.named_steps["scaler"].transform(X_train_imp)

    model_path = os.path.join(MODELS_DIR, "diabetes_model.joblib")
    joblib.dump({
        "pipeline": best_pipeline,
        "feature_names": feature_cols,
        "model_name": best_name,
        "metrics": best_metrics,
        "background_scaled": X_train_scaled[:100]
    }, model_path)
    print(f"Saved diabetes model to {model_path}")

    return {
        "dataset": "Pima Indians Diabetes Dataset (NIDDK)",
        "sample_count": len(df),
        "features": feature_cols,
        "best_model": best_name,
        "comparison": results,
        "selected_metrics": best_metrics
    }


def train_heart():
    print("\n--- Training Heart Disease Risk Prediction Model ---")
    data_path = os.path.join(DATASETS_DIR, "heart.csv")
    df = pd.read_csv(data_path)

    feature_cols = [
        "age", "sex", "cp", "trestbps", "chol", "fbs", "restecg",
        "thalach", "exang", "oldpeak", "slope", "ca", "thal"
    ]

    X = df[feature_cols]
    y = df["target"]

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=RANDOM_STATE, stratify=y
    )

    candidates = {
        "RandomForest": RandomForestClassifier(
            n_estimators=120, max_depth=5, min_samples_split=4, random_state=RANDOM_STATE
        ),
        "GradientBoosting": GradientBoostingClassifier(
            n_estimators=100, learning_rate=0.08, max_depth=3, random_state=RANDOM_STATE
        ),
        "LogisticRegression": LogisticRegression(max_iter=1000, random_state=RANDOM_STATE)
    }

    results = {}
    best_name = None
    best_cv_f1 = -1
    best_pipeline = None
    best_metrics = None
    best_y_prob = None

    for name, clf in candidates.items():
        pipe = Pipeline([
            ("imputer", SimpleImputer(strategy="mean")),
            ("scaler", StandardScaler()),
            ("classifier", clf)
        ])

        cv_scores = cross_val_score(
            pipe, X_train, y_train,
            cv=StratifiedKFold(n_splits=5, shuffle=True, random_state=RANDOM_STATE),
            scoring="f1"
        )
        pipe.fit(X_train, y_train)

        y_pred = pipe.predict(X_test)
        y_prob = pipe.predict_proba(X_test)[:, 1]

        acc = float(accuracy_score(y_test, y_pred))
        prec = float(precision_score(y_test, y_pred, zero_division=0))
        rec = float(recall_score(y_test, y_pred, zero_division=0))
        f1 = float(f1_score(y_test, y_pred, zero_division=0))
        auc = float(roc_auc_score(y_test, y_prob))
        pr_auc = float(average_precision_score(y_test, y_prob))
        cm = confusion_matrix(y_test, y_pred).tolist()

        results[name] = {
            "cv_f1_mean": float(np.mean(cv_scores)),
            "cv_f1_std": float(np.std(cv_scores)),
            "test_accuracy": acc,
            "test_precision": prec,
            "test_recall": rec,
            "test_f1": f1,
            "test_roc_auc": auc,
            "test_pr_auc": pr_auc,
            "confusion_matrix": cm
        }
        print(f"[{name}] Acc: {acc:.4f}, Prec: {prec:.4f}, Rec: {rec:.4f}, F1: {f1:.4f}, ROC-AUC: {auc:.4f}, PR-AUC: {pr_auc:.4f}")

        cv_f1 = float(np.mean(cv_scores))
        if cv_f1 > best_cv_f1:
            best_cv_f1 = cv_f1
            best_name = name
            best_pipeline = pipe
            best_metrics = results[name]
            best_y_prob = y_prob

    print(f"-> Selected Heart Disease Model: {best_name} with cross-validation F1: {best_cv_f1:.4f}")
    _save_evaluation_plots("heart_disease", f"Heart Disease ({best_name})", y_test, best_y_prob, best_metrics["confusion_matrix"], best_metrics["test_roc_auc"])

    X_train_imp = best_pipeline.named_steps["imputer"].transform(X_train)
    X_train_scaled = best_pipeline.named_steps["scaler"].transform(X_train_imp)

    model_path = os.path.join(MODELS_DIR, "heart_model.joblib")
    joblib.dump({
        "pipeline": best_pipeline,
        "feature_names": feature_cols,
        "model_name": best_name,
        "metrics": best_metrics,
        "background_scaled": X_train_scaled[:100]
    }, model_path)
    print(f"Saved heart model to {model_path}")

    return {
        "dataset": "UCI Cleveland Heart Disease Dataset",
        "sample_count": len(df),
        "features": feature_cols,
        "best_model": best_name,
        "comparison": results,
        "selected_metrics": best_metrics
    }


if __name__ == "__main__":
    import datetime
    report = {
        "timestamp": datetime.datetime.now(datetime.timezone.utc).isoformat(),
        "random_seed": RANDOM_STATE,
        "diabetes_task": train_diabetes(),
        "heart_disease_task": train_heart()
    }
    metrics_path = os.path.join(MODELS_DIR, "evaluation_metrics.json")
    with open(metrics_path, "w") as f:
        json.dump(report, f, indent=2)
    print(f"\nAll models trained and evaluated. Metrics report saved to: {metrics_path}")
