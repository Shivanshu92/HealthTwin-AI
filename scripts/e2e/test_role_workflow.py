import os
import unittest
import uuid

from common import API_BASE, TIMEOUT, get, post, register_patient, request


ROLE_TEST_ADMIN_EMAIL = os.environ.get("ROLE_TEST_ADMIN_EMAIL")
ROLE_TEST_ADMIN_PASSWORD = os.environ.get("ROLE_TEST_ADMIN_PASSWORD")


@unittest.skipUnless(
    ROLE_TEST_ADMIN_EMAIL and ROLE_TEST_ADMIN_PASSWORD,
    "requires the isolated admin-bootstrap test instance",
)
class RoleWorkflowTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        admin_login = post(
            f"{API_BASE}/auth/login",
            json_body={
                "email": ROLE_TEST_ADMIN_EMAIL,
                "password": ROLE_TEST_ADMIN_PASSWORD,
            },
            timeout=TIMEOUT,
        )
        if admin_login.status_code != 200:
            raise AssertionError(f"Bootstrap administrator login returned {admin_login.status_code}")
        cls.admin_token = admin_login.json()["token"]
        cls.admin_headers = {"Authorization": f"Bearer {cls.admin_token}"}
        admin_identity = get(f"{API_BASE}/auth/me", headers=cls.admin_headers)
        if admin_identity.status_code != 200:
            raise AssertionError(f"Administrator identity returned {admin_identity.status_code}")
        cls.admin_id = admin_identity.json()["id"]

        cls.patient_payload, _, cls.patient_token, cls.patient_headers = register_patient()
        patient_profile = get(f"{API_BASE}/patients/me", headers=cls.patient_headers)
        if patient_profile.status_code != 200:
            raise AssertionError(f"Patient profile returned {patient_profile.status_code}")
        cls.patient_id = patient_profile.json()["id"]

        cls.other_patient_payload, _, _, cls.other_patient_headers = register_patient()
        other_profile = get(f"{API_BASE}/patients/me", headers=cls.other_patient_headers)
        if other_profile.status_code != 200:
            raise AssertionError(f"Second patient profile returned {other_profile.status_code}")
        cls.other_patient_id = other_profile.json()["id"]

        cls.role_change_patient, cls.role_change_password, _, cls.role_change_headers = register_patient()
        role_change_profile = get(
            f"{API_BASE}/patients/me", headers=cls.role_change_headers
        )
        if role_change_profile.status_code != 200:
            raise AssertionError(f"Role-change patient profile returned {role_change_profile.status_code}")
        cls.role_change_user_id = role_change_profile.json()["userId"]

        doctor_password = f"Doctor-E2E-{uuid.uuid4().hex}-Aa9!"
        doctor_payload = {
            "email": f"doctor-{uuid.uuid4().hex}@healthtwin.test",
            "password": doctor_password,
            "fullName": "Synthetic E2E Doctor",
            "role": "ROLE_DOCTOR",
            "specialization": "E2E Test Specialty",
            "licenseNumber": f"TEST-{uuid.uuid4().hex[:12]}",
            "hospitalAffiliation": "Synthetic E2E Clinic",
        }
        doctor_provision = post(
            f"{API_BASE}/admin/doctors/register",
            json_body=doctor_payload,
            headers=cls.admin_headers,
        )
        if doctor_provision.status_code != 200:
            raise AssertionError(f"Admin doctor provisioning returned {doctor_provision.status_code}")
        cls.doctor_id = doctor_provision.json()["doctorId"]
        cls.doctor_email = doctor_payload["email"]
        cls.doctor_password = doctor_password

        doctor_login = post(
            f"{API_BASE}/auth/login",
            json_body={"email": cls.doctor_email, "password": doctor_password},
        )
        if doctor_login.status_code != 200:
            raise AssertionError(f"Doctor login returned {doctor_login.status_code}")
        cls.doctor_token = doctor_login.json()["token"]
        cls.doctor_headers = {"Authorization": f"Bearer {cls.doctor_token}"}

        assignment = post(
            f"{API_BASE}/admin/assign?doctorId={cls.doctor_id}&patientId={cls.patient_id}",
            headers=cls.admin_headers,
        )
        if assignment.status_code != 200:
            raise AssertionError(f"Admin assignment returned {assignment.status_code}")

        observation = post(
            f"{API_BASE}/observations",
            json_body={
                "systolicBp": 118,
                "diastolicBp": 76,
                "heartRate": 72,
                "bloodGlucose": 103.5,
                "oxygenSaturation": 98.0,
                "bodyTemperature": 36.7,
                "weight": 70.0,
                "height": 170.0,
                "symptoms": ["Synthetic role-test observation"],
                "notes": "Synthetic data for authorized doctor access",
                "source": "MANUAL",
            },
            headers=cls.patient_headers,
        )
        if observation.status_code != 200:
            raise AssertionError(f"Patient observation submission returned {observation.status_code}")
        cls.observation_id = observation.json()["id"]

        disabled_patient, cls.disabled_password, _, _ = register_patient()
        cls.disabled_email = disabled_patient["email"]
        disabled_profile = post(
            f"{API_BASE}/auth/login",
            json_body={
                "email": cls.disabled_email,
                "password": cls.disabled_password,
            },
        )
        if disabled_profile.status_code != 200:
            raise AssertionError(f"Status-test patient login returned {disabled_profile.status_code}")
        cls.disabled_patient_id = disabled_profile.json()["userId"]
        cls.disabled_token = disabled_profile.json()["token"]

    def test_admin_login_user_management_and_status_controls(self):
        self.assertEqual(
            get(f"{API_BASE}/admin/users", headers=self.admin_headers).status_code, 200
        )
        self.assertEqual(
            get(f"{API_BASE}/admin/patients", headers=self.admin_headers).status_code, 200
        )
        doctor_list = get(f"{API_BASE}/admin/doctors", headers=self.admin_headers)
        self.assertEqual(doctor_list.status_code, 200)
        self.assertTrue(any(item.get("id") == self.doctor_id for item in doctor_list.json()))
        self.assertEqual(
            get(f"{API_BASE}/admin/stats", headers=self.admin_headers).status_code, 200
        )
        self.assertEqual(
            get(f"{API_BASE}/admin/audit-logs", headers=self.admin_headers).status_code, 200
        )

        role_update = request(
            "PATCH",
            f"{API_BASE}/admin/users/{self.role_change_user_id}/role?role=ROLE_DOCTOR",
            headers=self.admin_headers,
        )
        self.assertEqual(role_update.status_code, 200)
        self.assertEqual(role_update.json().get("role"), "ROLE_DOCTOR")

        updated_role_login = post(
            f"{API_BASE}/auth/login",
            json_body={
                "email": self.role_change_patient["email"],
                "password": self.role_change_password,
            },
        )
        self.assertEqual(updated_role_login.status_code, 200)
        updated_role_headers = {
            "Authorization": f"Bearer {updated_role_login.json()['token']}"
        }
        self.assertEqual(
            get(f"{API_BASE}/doctor/me", headers=updated_role_headers).status_code, 200
        )
        self.assertEqual(
            get(f"{API_BASE}/patients/me", headers=updated_role_headers).status_code,
            403,
        )

        unauthorized_role_change = request(
            "PATCH",
            f"{API_BASE}/admin/users/{self.role_change_user_id}/role?role=ROLE_ADMIN",
            headers=self.doctor_headers,
        )
        self.assertEqual(unauthorized_role_change.status_code, 403)

        self_disable = request(
            "PATCH",
            f"{API_BASE}/admin/users/{self.admin_id}/status?enabled=false",
            headers=self.admin_headers,
        )
        self.assertEqual(self_disable.status_code, 400)
        self_demote = request(
            "PATCH",
            f"{API_BASE}/admin/users/{self.admin_id}/role?role=ROLE_PATIENT",
            headers=self.admin_headers,
        )
        self.assertEqual(self_demote.status_code, 400)

        disable = request(
            "PATCH",
            f"{API_BASE}/admin/users/{self.disabled_patient_id}/status?enabled=false",
            headers=self.admin_headers,
        )
        self.assertEqual(disable.status_code, 200)
        try:
            disabled_token_response = get(
                f"{API_BASE}/patients/me",
                headers={"Authorization": f"Bearer {self.disabled_token}"},
            )
            self.assertIn(disabled_token_response.status_code, (401, 403))
            disabled_login = post(
                f"{API_BASE}/auth/login",
                json_body={
                    "email": self.disabled_email,
                    "password": self.disabled_password,
                },
            )
            print(
                "Disabled account: existing JWT HTTP "
                f"{disabled_token_response.status_code}, login HTTP {disabled_login.status_code}"
            )
            self.assertEqual(disabled_login.status_code, 403)
        finally:
            enable = request(
                "PATCH",
                f"{API_BASE}/admin/users/{self.disabled_patient_id}/status?enabled=true",
                headers=self.admin_headers,
            )
            self.assertEqual(enable.status_code, 200)

    def test_doctor_assigned_records_and_cross_role_restrictions(self):
        self.assertEqual(
            get(f"{API_BASE}/doctor/me", headers=self.doctor_headers).status_code, 200
        )
        doctor_patients = get(
            f"{API_BASE}/doctor/patients", headers=self.doctor_headers
        )
        self.assertEqual(doctor_patients.status_code, 200)
        self.assertTrue(
            any(item.get("id") == self.patient_id for item in doctor_patients.json())
        )

        for resource in ("patients", "observations", "digital-twins", "alerts"):
            result = get(
                f"{API_BASE}/{resource}/{self.patient_id}",
                headers=self.doctor_headers,
            )
            self.assertEqual(result.status_code, 200, resource)

        patient_observations = get(
            f"{API_BASE}/observations/{self.patient_id}",
            headers=self.doctor_headers,
        )
        self.assertTrue(
            any(item.get("id") == self.observation_id for item in patient_observations.json())
        )

        for resource in ("patients", "observations", "digital-twins", "alerts"):
            result = get(
                f"{API_BASE}/{resource}/{self.other_patient_id}",
                headers=self.doctor_headers,
            )
            self.assertEqual(result.status_code, 403, resource)

        doctor_self_assignment = post(
            f"{API_BASE}/doctor/assign/{self.other_patient_id}",
            headers=self.doctor_headers,
        )
        self.assertEqual(doctor_self_assignment.status_code, 403)
        self.assertEqual(
            get(f"{API_BASE}/admin/users", headers=self.doctor_headers).status_code, 403
        )
        self.assertEqual(
            get(f"{API_BASE}/doctor/patients", headers=self.patient_headers).status_code,
            403,
        )
        self.assertEqual(
            get(f"{API_BASE}/admin/users", headers=self.patient_headers).status_code, 403
        )
        self.assertEqual(
            get(
                f"{API_BASE}/patients/{self.other_patient_id}",
                headers=self.patient_headers,
            ).status_code,
            403,
        )

    def test_admin_scope_and_public_privileged_registration_denials(self):
        for resource in ("patients", "observations", "digital-twins", "alerts"):
            result = get(
                f"{API_BASE}/{resource}/{self.patient_id}",
                headers=self.admin_headers,
            )
            self.assertEqual(result.status_code, 200, resource)

        for role in ("ROLE_DOCTOR", "ROLE_ADMIN"):
            privileged_registration = post(
                f"{API_BASE}/auth/register",
                json_body={
                    "email": f"public-{uuid.uuid4().hex}@healthtwin.test",
                    "password": f"Public-E2E-{uuid.uuid4().hex}-Aa9!",
                    "fullName": "Synthetic Public Role Test",
                    "role": role,
                },
            )
            self.assertEqual(privileged_registration.status_code, 400, role)


if __name__ == "__main__":
    unittest.main()
