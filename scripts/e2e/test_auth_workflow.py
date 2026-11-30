import unittest

from common import API_BASE, TIMEOUT, get, post, register_patient


class AuthenticationWorkflowTest(unittest.TestCase):
    def test_register_login_and_authorized_profile_access(self):
        patient, password, _, _ = register_patient()

        login = post(
            f"{API_BASE}/auth/login",
            json_body={"email": patient["email"], "password": password},
            timeout=TIMEOUT,
        )
        self.assertEqual(login.status_code, 200)
        token = login.json().get("token")
        self.assertTrue(token)
        headers = {"Authorization": f"Bearer {token}"}

        identity = get(f"{API_BASE}/auth/me", headers=headers, timeout=TIMEOUT)
        self.assertEqual(identity.status_code, 200)
        self.assertEqual(identity.json().get("email"), patient["email"])

        profile = get(f"{API_BASE}/patients/me", headers=headers, timeout=TIMEOUT)
        self.assertEqual(profile.status_code, 200)
        self.assertEqual(profile.json().get("email"), patient["email"])

        unauthenticated = get(f"{API_BASE}/patients/me", timeout=TIMEOUT)
        self.assertEqual(unauthenticated.status_code, 403)

        invalid_login = post(
            f"{API_BASE}/auth/login",
            json_body={"email": patient["email"], "password": "invalid-e2e-password"},
            timeout=TIMEOUT,
        )
        self.assertEqual(invalid_login.status_code, 401)

        missing_user_login = post(
            f"{API_BASE}/auth/login",
            json_body={
                "email": f"missing-{patient['email']}",
                "password": "Synthetic-Missing-User-Password",
            },
            timeout=TIMEOUT,
        )
        self.assertEqual(missing_user_login.status_code, 401)


if __name__ == "__main__":
    unittest.main()
