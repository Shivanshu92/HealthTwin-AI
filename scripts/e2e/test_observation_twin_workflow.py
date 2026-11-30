import unittest

from common import API_BASE, TIMEOUT, get, post, register_patient


class ObservationTwinWorkflowTest(unittest.TestCase):
    def test_observation_persists_updates_twin_and_rejects_invalid_vitals(self):
        _, _, _, headers = register_patient()
        observation = {
            "systolicBp": 118,
            "diastolicBp": 76,
            "heartRate": 72,
            "bloodGlucose": 103.5,
            "oxygenSaturation": 98.5,
            "bodyTemperature": 36.7,
            "weight": 70.0,
            "height": 170.0,
            "symptoms": ["Synthetic baseline"],
            "notes": "Synthetic E2E observation",
            "source": "MANUAL",
        }

        created = post(
            f"{API_BASE}/observations",
            json_body=observation,
            headers=headers,
            timeout=TIMEOUT,
        )
        self.assertEqual(created.status_code, 200)
        observation_id = created.json().get("id")
        self.assertTrue(observation_id)

        history = get(
            f"{API_BASE}/observations/me", headers=headers, timeout=TIMEOUT
        )
        self.assertEqual(history.status_code, 200)
        self.assertTrue(any(item.get("id") == observation_id for item in history.json()))

        twin = get(
            f"{API_BASE}/digital-twins/me", headers=headers, timeout=TIMEOUT
        )
        self.assertEqual(twin.status_code, 200)
        self.assertEqual(twin.json().get("systolicBp"), 118)
        self.assertEqual(twin.json().get("diastolicBp"), 76)
        self.assertGreaterEqual(twin.json().get("totalObservationsCount", 0), 1)

        invalid = post(
            f"{API_BASE}/observations",
            json_body={"systolicBp": 10},
            headers=headers,
            timeout=TIMEOUT,
        )
        self.assertEqual(invalid.status_code, 400)


if __name__ == "__main__":
    unittest.main()
