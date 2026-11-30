import unittest

from common import API_BASE, TIMEOUT, get, post, register_patient


class PredictionWorkflowTest(unittest.TestCase):
    def test_predictions_use_ml_service_and_persist_to_history(self):
        _, _, _, headers = register_patient()

        diabetes = {
            "glucose": 158.0,
            "bloodPressure": 88.0,
            "bmi": 24.8,
            "age": 42,
            "pregnancies": 0,
            "insulin": 95.0,
            "skinThickness": 24.0,
            "diabetesPedigreeFunction": 0.52,
        }
        heart = {
            "age": 42,
            "sex": 1,
            "cp": 1,
            "trestbps": 135.0,
            "chol": 220.0,
            "fbs": 0,
            "restecg": 0,
            "thalach": 160.0,
            "exang": 0,
            "oldpeak": 1.2,
            "slope": 1,
            "ca": 0,
            "thal": 2,
        }

        diabetes_response = post(
            f"{API_BASE}/predictions/diabetes",
            json_body=diabetes,
            headers=headers,
            timeout=TIMEOUT,
        )
        self.assertEqual(diabetes_response.status_code, 200)
        diabetes_result = diabetes_response.json()
        self.assertIn("LogisticRegression", diabetes_result.get("modelIdentifier", ""))
        self.assertGreaterEqual(diabetes_result.get("riskScore", -1), 0)
        self.assertLessEqual(diabetes_result.get("riskScore", 2), 1)
        self.assertTrue(diabetes_result.get("featureContributions"))

        heart_response = post(
            f"{API_BASE}/predictions/heart-disease",
            json_body=heart,
            headers=headers,
            timeout=TIMEOUT,
        )
        self.assertEqual(heart_response.status_code, 200)
        heart_result = heart_response.json()
        self.assertIn("RandomForest", heart_result.get("modelIdentifier", ""))
        self.assertGreaterEqual(heart_result.get("riskScore", -1), 0)
        self.assertLessEqual(heart_result.get("riskScore", 2), 1)
        self.assertTrue(heart_result.get("featureContributions"))

        history = get(
            f"{API_BASE}/predictions/me", headers=headers, timeout=TIMEOUT
        )
        self.assertEqual(history.status_code, 200)
        saved = history.json()
        self.assertTrue(any(item.get("id") == diabetes_result.get("id") for item in saved))
        self.assertTrue(any(item.get("id") == heart_result.get("id") for item in saved))

        missing_age = dict(diabetes)
        missing_age.pop("age")
        invalid = post(
            f"{API_BASE}/predictions/diabetes",
            json_body=missing_age,
            headers=headers,
            timeout=TIMEOUT,
        )
        self.assertEqual(invalid.status_code, 400)


if __name__ == "__main__":
    unittest.main()
