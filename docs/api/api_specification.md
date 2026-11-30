# HealthTwin AI - RESTful API Specification

The HealthTwin AI backend exposes secure REST endpoints with JWT Bearer Authentication and role-based permissions (`ROLE_PATIENT`, `ROLE_DOCTOR`, `ROLE_ADMIN`). Interactive documentation is available via OpenAPI 3 / Swagger UI at `http://localhost:8080/swagger-ui.html`.

---

## 1. Authentication Endpoints (`/api/auth`)

### `POST /api/auth/register`
- **Description**: Registers a new patient or doctor account.
- **Access**: Public
- **Request Body**:
```json
{
  "email": "<registered-email>",
  "password": "<your-unique-password>",
  "fullName": "Jane Doe",
  "role": "ROLE_PATIENT",
  "age": 34,
  "gender": "FEMALE",
  "dateOfBirth": "1990-05-14",
  "bloodGroup": "A+",
  "phoneNumber": "+91 9876543210"
}
```
- **Response `200 OK`**:
```json
{
  "token": "<issued-jwt>",
  "tokenType": "Bearer",
  "userId": "673c...",
  "email": "<registered-email>",
  "fullName": "Jane Doe",
  "role": "ROLE_PATIENT",
  "patientId": "673c...",
  "message": "Authentication successful"
}
```

### `POST /api/auth/login`
- **Description**: Authenticates user credentials and issues a signed JWT token.
- **Access**: Public
- **Request Body**:
```json
{
  "email": "<registered-email>",
  "password": "<your-unique-password>"
}
```
- **Response `200 OK`**: Returns `AuthResponse` with JWT access token.

### `GET /api/auth/me`
- **Description**: Validates the active session and returns authenticated principal context.
- **Access**: Authenticated

---

## 2. Patient Management Endpoints (`/api/patients`)

### `GET /api/patients/me`
- **Description**: Returns demographic and medical history for the authenticated patient.
- **Access**: `ROLE_PATIENT`

### `PUT /api/patients/me`
- **Description**: Updates profile, emergency contacts, or chronic medical conditions.
- **Access**: `ROLE_PATIENT`

### `GET /api/patients/{patientId}`
- **Description**: Retrieves patient demographics.
- **Access**: Authorized Doctor, Patient Self, or Administrator.

---

## 3. Digital Twin Endpoints (`/api/digital-twins`)

### `GET /api/digital-twins/me`
- **Description**: Returns the dynamic real-time physiological digital twin of the authenticated patient.
- **Access**: `ROLE_PATIENT`
- **Response `200 OK`**:
```json
{
  "id": "673...",
  "patientId": "673...",
  "age": 48,
  "gender": "MALE",
  "height": 174.0,
  "weight": 78.5,
  "bmi": 25.9,
  "bmiCategory": "OVERWEIGHT",
  "systolicBp": 142,
  "diastolicBp": 92,
  "heartRate": 82,
  "bloodGlucose": 145.0,
  "oxygenSaturation": 97.0,
  "bodyTemperature": 37.1,
  "healthStatus": "ATTENTION_REQUIRED",
  "activeAlertCount": 1,
  "lastDiabetesRiskScore": 0.582,
  "lastDiabetesRiskLevel": "MODERATE",
  "lastUpdated": "2026-11-19T10:45:00Z"
}
```

### `GET /api/digital-twins/{patientId}`
- **Description**: Retrieves the digital twin of a specific patient.
- **Access**: Authorized Doctor or Administrator.

---

## 4. Health Observations Endpoints (`/api/observations`)

### `POST /api/observations`
- **Description**: Records a timestamped vital observation. Automatically synchronizes the patient's Digital Twin and evaluates clinical alert thresholds.
- **Access**: Authenticated
- **Request Body**:
```json
{
  "systolicBp": 145,
  "diastolicBp": 95,
  "heartRate": 78,
  "bloodGlucose": 135.0,
  "oxygenSaturation": 98.0,
  "bodyTemperature": 36.9,
  "weight": 78.0,
  "height": 174.0,
  "symptoms": ["Mild fatigue"],
  "notes": "Post-walk observation",
  "source": "MANUAL"
}
```

### `GET /api/observations/me?ascending=true`
- **Description**: Retrieves historical observation time-series for the authenticated patient.
- **Access**: `ROLE_PATIENT`

---

## 5. Disease Prediction Endpoints (`/api/predictions`)

### `POST /api/predictions/diabetes`
- **Description**: Executes machine learning inference on the Python FastAPI service, stores the prediction record, and updates the digital twin.
- **Access**: Authenticated
- **Request Body**:
```json
{
  "glucose": 145.0,
  "bloodPressure": 92.0,
  "bmi": 25.9,
  "age": 48,
  "pregnancies": 0,
  "insulin": 85.0,
  "skinThickness": 22.0,
  "diabetesPedigreeFunction": 0.45
}
```
- **Response Headers**: `X-Clinical-Disclaimer: Educational Decision-Support Prototype Only`
- **Response Body**:
```json
{
  "id": "673...",
  "predictionId": "550e8400...",
  "diseaseType": "DIABETES",
  "prediction": 1,
  "riskScore": 0.582,
  "riskLevel": "MODERATE",
  "modelIdentifier": "LogisticRegression_Balanced",
  "featureContributions": [
    {
      "feature": "Glucose",
      "value": 145.0,
      "importance": 0.612,
      "impact": "INCREASES_RISK",
      "description": "Glucose (145.0) increases estimated risk contribution"
    }
  ]
}
```

### `POST /api/predictions/heart-disease`
- **Description**: Executes cardiovascular disease prediction using the trained Random Forest model with explainable AI factors.
- **Access**: Authenticated

### `GET /api/predictions/me`
- **Description**: Retrieves the prediction history for the authenticated patient.
- **Access**: `ROLE_PATIENT`

---

## 6. Clinical Alert Endpoints (`/api/alerts`)

### `GET /api/alerts/me`
- **Description**: Returns threshold alerts triggered for the authenticated patient.
- **Access**: `ROLE_PATIENT`

### `PATCH /api/alerts/{alertId}/review`
- **Description**: Attending doctor reviews a patient alert and adds clinical remarks.
- **Access**: `ROLE_DOCTOR` or `ROLE_ADMIN`
- **Request Body**:
```json
{
  "status": "REVIEWED",
  "doctorNotes": "Advised follow-up ambulatory BP tracking."
}
```

---

## 7. Doctor & Administration Endpoints

- `GET /api/doctor/patients`: Returns all patients assigned to the authenticated doctor.
- `GET /api/admin/users`: Lists all system accounts.
- `PATCH /api/admin/users/{userId}/status?enabled={true/false}`: Toggles user access.
- `GET /api/admin/stats`: Returns telemetry (total users, active twins, predictions, alerts).
- `GET /api/admin/audit-logs`: Returns security audit logs.
