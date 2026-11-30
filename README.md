# HealthTwin AI: Digital Twin-Based Intelligent Patient Monitoring & Disease Prediction Platform

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18-blue.svg)](https://react.dev/)
[![FastAPI](https://img.shields.io/badge/FastAPI-0.115-teal.svg)](https://fastapi.tiangolo.com/)
[![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green.svg)](https://www.mongodb.com/)
[![License](https://img.shields.io/badge/Academic-Capstone_Project-purple.svg)]()

> **Final-Year B.Tech Computer Science and Artificial Intelligence & Machine Learning Capstone Project**  
> **Academic Prototype Notice**: HealthTwin AI is an educational decision-support prototype. It does not provide certified medical diagnoses. Always consult licensed medical professionals for health decisions.

---

## 1. Project Overview

**HealthTwin AI** maintains an evolving, digital counterpart for each patient, synchronizing demographic characteristics, physical metrics (automatic BMI calculation), and timestamped physiological vitals (blood pressure, resting heart rate, blood glucose, oxygen saturation SpO2, and body temperature).

The platform pairs rule-based clinical threshold evaluation with explainable machine learning models trained on gold-standard public benchmark datasets (Pima Indians Diabetes & UCI Cleveland Heart Disease) to estimate disease risks while providing clear feature attribution insights.

### Core System Capabilities
1. **Dynamic Patient Digital Twin**: Continuous state representation with automated BMI calculation and health status indicators (`NORMAL`, `ATTENTION_REQUIRED`, `CRITICAL`).
2. **Longitudinal Vitals Monitoring**: Entry of physiological parameters and visualization via interactive Recharts (BP trajectories, glucose curves, pulse rates).
3. **Explainable AI Disease Risk Estimation**: Asynchronous machine learning inference via Python FastAPI with calibrated probabilities and feature contribution breakdowns.
4. **Clinical Threshold Alert Engine**: Automated detection of abnormal readings (hypertensive crisis, hypoxia, hyperglycemia, tachycardia) with physician review workflows.
5. **Multi-Role Workspaces**: Strict role-based isolation between **Patients**, **Doctors**, and **Administrators**.
6. **Enterprise Security**: Stateless JWT authentication, BCrypt password hashing, patient data boundary protection, and immutable audit logging.

---

## 2. Technology Stack

- **Backend**: Java 21, Spring Boot 3.3.5, Spring Security 6, JWT (JJWT 0.12.6), Spring Data MongoDB, springdoc-openapi 2.6.0, Maven.
- **Frontend**: React 18, Vite, Tailwind CSS, React Router v6, Axios, Recharts, Lucide React icons.
- **Machine Learning**: Python 3.12, FastAPI, scikit-learn, Pandas, NumPy, Joblib, SHAP, Pytest.
- **Database**: MongoDB 7.0 (Local service or Docker).
- **Orchestration**: Docker Compose.

---

## 3. Directory Structure

```text
HealthTwin-AI/
├── backend/                  # Spring Boot 3 Java 21 Backend
│   ├── src/main/java/com/healthtwinai/
│   │   ├── config/           # Security, CORS, Swagger, RestClient
│   │   ├── controller/       # RESTful API Endpoints
│   │   ├── dto/              # Validated Request & Response Objects
│   │   ├── entity/           # MongoDB Documents
│   │   ├── exception/        # Centralized Exception Handler
│   │   ├── repository/       # MongoRepository Interfaces
│   │   ├── security/         # JWT Provider & Auth Filter
│   │   └── service/          # Digital Twin, Alert Engine, Observation, ML
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/                 # React 18 + Vite + Tailwind CSS Client
│   ├── src/
│   │   ├── api/              # Axios Client with JWT Interceptors
│   │   ├── components/       # RiskGauge, FeatureChart, VitalsCard, Navbar
│   │   ├── context/          # AuthContext Provider
│   │   └── pages/            # Patient, Doctor, Admin, and Landing Pages
│   ├── package.json
│   ├── tailwind.config.js
│   └── Dockerfile
│
├── ml-service/               # Python 3.12 FastAPI Microservice
│   ├── app/                  # FastAPI App, Schemas, Predictor
│   ├── datasets/             # Pima Diabetes & UCI Heart Disease CSVs
│   ├── models/               # Serialized Joblib Pipelines & Metrics
│   ├── train/                # Training & Cross-Validation Scripts
│   ├── tests/                # Pytest End-to-End Test Suite
│   ├── requirements.txt
│   └── Dockerfile
│
├── docs/                     # Full Project Documentation
│   ├── architecture/         # Layered Design & Security Architecture
│   ├── diagrams/             # Mermaid System, ER, and Sequence Diagrams
│   ├── api/                  # REST API Specification
│   ├── ml/                   # Model Evaluation & XAI Report
│   └── testing/              # Automated Test Execution Report
│
├── docker-compose.yml        # Multi-Container Compose File
├── .env.example              # Environment Configuration Template
├── .gitignore
└── README.md                 # Master Documentation
```

---

## 4. Development Demonstration Accounts

The `dev` and `demo` profiles seed the same synthetic Admin, Doctor, and two Patient accounts plus sample history only when the user collection is empty. Configure these eight variables with unique synthetic email addresses and distinct passwords of at least 16 characters before starting a fresh demo database:

- `APP_DEMO_ADMIN_EMAIL` / `APP_DEMO_ADMIN_PASSWORD`
- `APP_DEMO_DOCTOR_EMAIL` / `APP_DEMO_DOCTOR_PASSWORD`
- `APP_DEMO_PATIENT_ONE_EMAIL` / `APP_DEMO_PATIENT_ONE_PASSWORD`
- `APP_DEMO_PATIENT_TWO_EMAIL` / `APP_DEMO_PATIENT_TWO_PASSWORD`

The backend refuses to seed if values are missing, repeated, or too short; passwords are never logged. The initializer skips a non-empty user collection, so it does not change existing demo accounts or passwords. For Docker Compose, run `Copy-Item .env.example .env` in PowerShell, enter local values in `.env`, and do not commit it. When launching Spring Boot directly, export the variables in the process environment; Maven does not load `.env` automatically. Never activate demo seeding in production. The login page requires users to enter their own credentials.

### One-time production administrator bootstrap

For a new production deployment with no administrator account:

1. Configure the MongoDB and JWT secrets as described in the Docker setup below.
2. Set `SPRING_PROFILES_ACTIVE=admin-bootstrap`, `APP_ADMIN_BOOTSTRAP_EMAIL` to the intended administrator email, and `APP_ADMIN_BOOTSTRAP_PASSWORD` to a unique password of at least 16 characters in the deployment environment.
3. Start the backend once so it creates the administrator with BCrypt hashing. The bootstrap profile does not seed demo patients or doctors and skips creation if an administrator already exists.
4. Change `SPRING_PROFILES_ACTIVE` to `prod`, remove both `APP_ADMIN_BOOTSTRAP_*` values, and restart the backend. Do not leave the bootstrap profile enabled.

The password is not logged or returned by an API. Keep bootstrap credentials in a secret manager or protected environment configuration, not source control.

---

## 5. Local Setup & Execution Guide

### Prerequisites
- **Java**: JDK 21 or later
- **Maven**: 3.8+
- **Python**: 3.10+
- **Node.js**: v18+ / npm
- **MongoDB**: Running locally on `mongodb://localhost:27017`

For local backend development, set `APP_JWT_SECRET` to a private, randomly generated key and start Spring Boot with the `dev` profile. The seeded accounts above are available only in that profile.

### Step 1: Start Machine Learning Service
```bash
cd ml-service
python -m pip install -r requirements.txt

# Run model training and benchmark cross-validation (already pre-trained)
python train/train_models.py

# Launch FastAPI on port 8001
python -m uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
```
*Verify at: `http://localhost:8001/health` and `http://localhost:8001/docs`*

### Step 2: Start Spring Boot Backend
```bash
cd ../backend

# Run automated JUnit 5 tests
mvn clean test

# Launch backend application on port 8080
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
*Verify at: `http://localhost:8080/swagger-ui.html`*

### Step 3: Start React Frontend
```bash
cd ../frontend

# Install dependencies (already prepared)
npm install

# Start Vite development server
npm run dev
```
*Access web application at: `http://localhost:5173`*

---

## 6. Docker Compose Deployment (1-Command Startup)

Before starting the stack, copy `.env.example` to `.env`. Set separate, randomly generated values for `MONGO_ROOT_PASSWORD`, `MONGO_APP_PASSWORD`, and `APP_JWT_SECRET`; use URL-safe values of at least 32 characters for both MongoDB passwords. Set `SPRING_PROFILES_ACTIVE=dev` for a local demonstration or `prod` for production. Do not commit `.env`.

Then run:
```bash
docker compose up --build
```
- Frontend: `http://localhost:5173`
- Backend API: `http://localhost:8080`
- Swagger Documentation: `http://localhost:8080/swagger-ui.html`
- ML Microservice: `http://localhost:8001/docs`
- MongoDB: `127.0.0.1:27017` (published on loopback only; authenticate with the configured MongoDB user)

MongoDB's initialization script creates a `healthtwin_app`-style application account with `readWrite` access only to `healthtwin_db`; the backend uses that account, not the MongoDB root account. MongoDB initialization scripts run only when the data directory is empty.

**Existing MongoDB data:** do not remove or recreate the `mongo_data` volume. If it was initialized before authentication was enabled, back it up and create the MongoDB administrator and application users in that existing database before restarting with this configuration. The init script will not migrate a non-empty volume. A volume migration must preserve its existing data; do not run `docker compose down -v`.

---

## 7. Running Automated Test Suites

### Backend Tests (JUnit 5 + Mockito)
```bash
cd backend
mvn test
```
*Executes 11 unit and integration tests covering:*
- `JwtTokenProviderTest` — token generation, validation, expiry
- `AlertEngineServiceTest` — threshold alert logic (5 test cases)
- `DigitalTwinServiceTest` — BMI calculation, state sync
- `AuthServiceTest` — registration, duplicate account prevention
- `ObservationServiceTest` — observation persistence and twin update
- `SecurityAndControllerTest` — 5 security boundary enforcement tests
- `ModelInfoControllerTest` — 4 ML model metadata endpoint tests

> **Note on JDK 21+**: The project uses `mockito-subclass` mock maker (configured via `src/test/resources/mockito-extensions/`) to ensure Mockito works where byte-buddy agent attachment requires explicit JVM flags.

### Machine Learning Tests (Pytest)
```bash
cd ml-service
pytest tests/ -v
```
*7 test cases: health check, model info, diabetes (low/high risk), heart disease, and input validation — 100% pass rate.*

### Frontend Build Test
```bash
cd frontend
npm run build
```
*Compiles production asset bundle via Vite with zero errors.*

---

## 8. Academic Evaluation Summary

| Clinical Task | Benchmark Dataset | Evaluated Model | Accuracy | Recall | F1-Score | ROC-AUC |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Diabetes Risk** | Pima Indians (NIDDK) | Logistic Regression (Balanced) | 73.38% | 70.37% | 0.6496 | 0.8126 |
| **Heart Disease** | UCI Cleveland | Random Forest (120 Trees) | 81.97% | 96.97% | 0.8533 | 0.9145 |

Full experimental reports and confusion matrices are available in [`docs/ml/model_evaluation_report.md`](docs/ml/model_evaluation_report.md).
