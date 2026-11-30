import os
import json
import uuid
import urllib.error
import urllib.request


API_BASE = os.environ.get("HEALTHTWIN_API_BASE", "http://127.0.0.1:8080/api")
BACKEND_HEALTH = os.environ.get("HEALTHTWIN_HEALTH_URL", "http://127.0.0.1:8080/health")
TIMEOUT = 10


class HttpResponse:
    def __init__(self, status_code, body):
        self.status_code = status_code
        self.body = body

    def json(self):
        return json.loads(self.body)


def request(method, url, json_body=None, headers=None, timeout=TIMEOUT):
    request_headers = dict(headers or {})
    body = None
    if json_body is not None:
        body = json.dumps(json_body).encode("utf-8")
        request_headers["Content-Type"] = "application/json"
    http_request = urllib.request.Request(
        url, data=body, headers=request_headers, method=method
    )
    try:
        with urllib.request.urlopen(http_request, timeout=timeout) as response:
            return HttpResponse(response.status, response.read().decode("utf-8"))
    except urllib.error.HTTPError as error:
        return HttpResponse(error.code, error.read().decode("utf-8"))


def get(url, headers=None, timeout=TIMEOUT):
    return request("GET", url, headers=headers, timeout=timeout)


def post(url, json_body=None, headers=None, timeout=TIMEOUT):
    return request(
        "POST", url, json_body=json_body, headers=headers, timeout=timeout
    )


def register_patient():
    unique_id = uuid.uuid4().hex
    password = f"E2E-{uuid.uuid4().hex}-Aa9!"
    payload = {
        "email": f"e2e-{unique_id}@healthtwin.test",
        "password": password,
        "fullName": "Synthetic E2E Patient",
        "role": "ROLE_PATIENT",
        "age": 37,
        "gender": "MALE",
        "bloodGroup": "A+",
        "dateOfBirth": "1989-01-01",
        "phoneNumber": f"+91 9{uuid.uuid4().int % 1_000_000_000:09d}",
    }

    health = get(BACKEND_HEALTH, timeout=TIMEOUT)
    if health.status_code != 200 or health.json().get("mlService") != "UP":
        raise AssertionError(f"Backend/ML readiness failed: HTTP {health.status_code}")

    response = post(f"{API_BASE}/auth/register", json_body=payload)
    if response.status_code != 200:
        raise AssertionError(f"Synthetic patient registration failed: HTTP {response.status_code}")

    data = response.json()
    token = data.get("token")
    if not token:
        raise AssertionError("Registration response did not contain a token")

    return payload, password, token, {"Authorization": f"Bearer {token}"}
