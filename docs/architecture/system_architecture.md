# HealthTwin AI - System Architecture Documentation

## 1. Executive Summary
**HealthTwin AI** is a digital twin healthcare web platform designed for intelligent patient health monitoring, longitudinal vital parameter analysis, rule-based clinical threshold alerts, and explainable disease-risk estimation.

Developed as a final-year B.Tech Computer Science and Artificial Intelligence & Machine Learning capstone project, the system demonstrates how digital twin engineering can bridge wearable/point-of-care observations, server-side threshold engines, and machine learning models within an academic decision-support prototype.

---

## 2. Layered Architecture Overview

The system is organized into decoupled layers:

### A. Presentation Layer (Frontend - React 18 + Vite + Tailwind CSS)
- **Role**: Responsive, role-aware user interface.
- **Port**: `5173` (development) or `80` (Docker Nginx production).
- **Core Modules**:
  - `Patient Portal`: Digital Twin visualizer, vitals observation form, longitudinal Recharts (BP, Glucose, HR, SpO2), Explainable AI Prediction console, and Alert viewer.
  - `Doctor Portal`: Clinical roster of authorized patients, digital twin inspection, and alert review module.
  - `Administrator Portal`: User lifecycle control (activation toggling), platform telemetry, and immutable audit log viewer.
  - `Authentication & Security`: Axios interceptor injecting `Authorization: Bearer <jwt>`, proactive 401 handling, and role-based route guards.

### B. Enterprise Application Layer (Backend - Spring Boot 3.3.5 / Java 21)
- **Role**: Core business logic, security enforcement, digital twin state management, alert evaluation, and persistence orchestration.
- **Port**: `8080`
- **Package Architecture**: `com.healthtwinai`
  - `config`: Security, CORS, Swagger OpenAPI 3, and RestClient configuration.
  - `controller`: REST endpoints for Auth, Patients, Digital Twins, Observations, Predictions, Alerts, Doctor, and Admin.
  - `service`: `DigitalTwinService`, `ObservationService`, `AlertEngineService`, `PredictionService`, `AuthService`, `DoctorService`, `AdminService`, and `AuditService`.
  - `security`: `JwtAuthenticationFilter`, `JwtTokenProvider`, `CustomUserDetailsService`, and `UserPrincipal`.
  - `entity`: MongoDB Documents (`User`, `Patient`, `Doctor`, `DigitalTwin`, `HealthObservation`, `PredictionRecord`, `Alert`, `AuditLog`).
  - `repository`: Spring Data MongoRepository interfaces.
  - `client`: `MlServiceClient` resilient HTTP client communicating with Python FastAPI.
  - `exception`: Centralized `GlobalExceptionHandler` with standardized error responses.

### C. Machine Learning Microservice Layer (Python 3.12 + FastAPI)
- **Role**: High-performance asynchronous ML inference and Explainable AI (XAI) feature factor evaluation.
- **Port**: `8001`
- **Modules**:
  - `Diabetes Pipeline`: Balanced Logistic Regression with median imputer and StandardScaler trained on Pima Indians Diabetes dataset.
  - `Cardiovascular Pipeline`: 120-estimator Random Forest ensemble trained on UCI Cleveland dataset.
  - `Explainability Engine`: Directional log-odds and tree-based feature importance breakdown showing factors increasing or decreasing patient risk.

### D. Data Persistence Layer (MongoDB 7.0)
- **Role**: Document storage.
- **Port**: `27017`
- **Database**: `healthtwin_db`
- **Key Collections**: `users`, `patients`, `doctors`, `digital_twins`, `health_observations`, `predictions`, `alerts`, `audit_logs`.

---

## 3. Privacy, Security & Boundary Enforcement
1. **Stateless JWT Authentication**: Passwords hashed with BCrypt. Tokens signed with HMAC-SHA256 (24-hour expiration).
2. **Strict Data Boundary Enforcement**:
   - Patients can only view and mutate their own profile, digital twin, observations, and predictions.
   - Doctors can only review records of patients explicitly mapped to their authorization list.
   - Administrators cannot bypass clinical safety constraints or self-assign medical credentials.
3. **Audit Logging**: Sensitive events (logins, registrations, patient assignments, alert reviews, account toggles) are recorded in the `audit_logs` collection.
4. **Academic Prototype Safeguard**: Prominent disclaimer banners are rendered on all client pages and embedded in prediction API response headers (`X-Clinical-Disclaimer`).
