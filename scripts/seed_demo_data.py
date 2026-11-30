"""Verify environment-provisioned demo accounts without creating accounts."""

import os
import sys
import requests

BASE = os.environ.get("APP_BACKEND_URL", "http://localhost:8080/api").rstrip("/")
ACCOUNTS = (
    ("Admin", "APP_DEMO_ADMIN_EMAIL", "APP_DEMO_ADMIN_PASSWORD"),
    ("Doctor", "APP_DEMO_DOCTOR_EMAIL", "APP_DEMO_DOCTOR_PASSWORD"),
    ("Patient one", "APP_DEMO_PATIENT_ONE_EMAIL", "APP_DEMO_PATIENT_ONE_PASSWORD"),
    ("Patient two", "APP_DEMO_PATIENT_TWO_EMAIL", "APP_DEMO_PATIENT_TWO_PASSWORD"),
)


def main():
    missing = [name for _, email_name, password_name in ACCOUNTS
               for name in (email_name, password_name) if not os.environ.get(name)]
    if missing:
        print("Configure these variables before starting the demo: " + ", ".join(missing), file=sys.stderr)
        return 2

    for label, email_name, password_name in ACCOUNTS:
        try:
            response = requests.post(
                f"{BASE}/auth/login",
                json={"email": os.environ[email_name], "password": os.environ[password_name]},
                timeout=10,
            )
        except requests.RequestException as error:
            print(f"[FAIL] {label} login check could not reach the backend ({type(error).__name__}).")
            return 1
        if response.status_code != 200:
            print(f"[FAIL] {label} login check failed (HTTP {response.status_code}); response body omitted.")
            return 1
        print(f"[OK] {label} login verified.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
