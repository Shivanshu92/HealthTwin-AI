# HealthTwin AI - System Architecture and Data Model Diagrams

## 1. System Architecture Diagram

```mermaid
graph TD
    subgraph ClientLayer ["Client Layer (React 18 + Vite + Tailwind CSS)"]
        UI_Landing["Public Landing & About Pages"]
        UI_Patient["Patient Portal (Twin, Observations, Predictions, Alerts)"]
        UI_Doctor["Doctor Portal (Authorized Patients, Clinical Reviews)"]
        UI_Admin["Admin Portal (User Management, Audit Logs, Telemetry)"]
    end

    subgraph SecurityLayer ["Security & Routing Filter Chain"]
        CORS["CORS Filter"]
        JWT_Filter["JwtAuthenticationFilter (HMAC-SHA256)"]
        RBAC["Role-Based Access Manager (ROLE_PATIENT, ROLE_DOCTOR, ROLE_ADMIN)"]
    end

    subgraph ServiceLayer ["Spring Boot 3 Application Layer (Java 21)"]
        AuthSvc["AuthService & CustomUserDetailsService"]
        TwinSvc["DigitalTwinService (BMI & Dynamic State Sync)"]
        ObsSvc["ObservationService"]
        AlertEngine["AlertEngineService (Clinical Threshold Evaluator)"]
        PredSvc["PredictionService & RestClient"]
        DocSvc["DoctorService (Authorization Gate)"]
        AdminSvc["AdminService & AuditService"]
    end

    subgraph MLLayer ["Machine Learning Microservice (FastAPI + Port 8001)"]
        ML_API["FastAPI Inference Router"]
        DiabetesModel["Diabetes Pipeline (Logistic Regression + StandardScaler)"]
        HeartModel["Heart Disease Pipeline (Random Forest Ensemble)"]
        XAI_Engine["Explainability & Feature Contribution Breakdown"]
    end

    subgraph DatabaseLayer ["Persistence Layer (MongoDB 127.0.0.1:27017)"]
        Users[("users")]
        Patients[("patients")]
        Doctors[("doctors")]
        Twins[("digital_twins")]
        Observations[("health_observations")]
        Predictions[("predictions")]
        Alerts[("alerts")]
        AuditLogs[("audit_logs")]
    end

    UI_Patient -->|REST / JWT| CORS
    UI_Doctor -->|REST / JWT| CORS
    UI_Admin -->|REST / JWT| CORS

    CORS --> JWT_Filter --> RBAC
    RBAC --> AuthSvc
    RBAC --> TwinSvc
    RBAC --> ObsSvc
    RBAC --> AlertEngine
    RBAC --> PredSvc
    RBAC --> DocSvc
    RBAC --> AdminSvc

    ObsSvc -->|Updates Twin| TwinSvc
    ObsSvc -->|Evaluates Vitals| AlertEngine
    PredSvc -->|HTTP REST POST /predict/*| ML_API

    ML_API --> DiabetesModel
    ML_API --> HeartModel
    ML_API --> XAI_Engine

    AuthSvc --> Users
    AuthSvc --> Patients
    AuthSvc --> Doctors
    TwinSvc --> Twins
    ObsSvc --> Observations
    AlertEngine --> Alerts
    PredSvc --> Predictions
    AdminSvc --> AuditLogs
```

---

## 2. Entity-Relationship / Document Data Model

```mermaid
erDiagram
    USER ||--o| PATIENT : "has profile if ROLE_PATIENT"
    USER ||--o| DOCTOR : "has profile if ROLE_DOCTOR"
    PATIENT ||--|| DIGITAL_TWIN : "owns dynamic state"
    PATIENT ||--o{ HEALTH_OBSERVATION : "records vitals"
    PATIENT ||--o{ PREDICTION_RECORD : "submits inferences"
    PATIENT ||--o{ ALERT : "triggers alerts"
    DOCTOR ||--o{ PATIENT : "authorized to review"
    DOCTOR ||--o{ ALERT : "reviews & adds clinical remarks"
    USER ||--o{ AUDIT_LOG : "generates actions"

    USER {
        string id PK
        string email UK
        string password
        string fullName
        string role
        boolean enabled
        timestamp createdAt
    }

    PATIENT {
        string id PK
        string userId FK
        int age
        string gender
        string dateOfBirth
        string bloodGroup
        string phoneNumber
        string emergencyContact
        list assignedDoctorIds
    }

    DOCTOR {
        string id PK
        string userId FK
        string specialization
        string licenseNumber
        string hospitalAffiliation
        list assignedPatientIds
    }

    DIGITAL_TWIN {
        string id PK
        string patientId FK
        double height
        double weight
        double bmi
        string bmiCategory
        int systolicBp
        int diastolicBp
        int heartRate
        double bloodGlucose
        double oxygenSaturation
        double bodyTemperature
        string healthStatus
        int activeAlertCount
        timestamp lastUpdated
    }

    HEALTH_OBSERVATION {
        string id PK
        string patientId FK
        timestamp recordedAt
        string source
        int systolicBp
        int diastolicBp
        int heartRate
        double bloodGlucose
        double oxygenSaturation
        double bodyTemperature
        double weight
        list symptoms
        string notes
    }

    ALERT {
        string id PK
        string patientId FK
        string observationId FK
        string severity
        string category
        string parameterName
        string observedValue
        string thresholdRule
        string message
        string status
        string reviewedByDoctorId
        string doctorNotes
        timestamp createdAt
    }

    PREDICTION_RECORD {
        string id PK
        string patientId FK
        string diseaseType
        int prediction
        double riskScore
        string riskLevel
        string modelIdentifier
        map featuresAnalyzed
        list featureContributions
        timestamp createdAt
    }

    AUDIT_LOG {
        string id PK
        string actorUserId
        string actorRole
        string action
        string targetEntity
        string targetId
        string details
        timestamp timestamp
    }
```

---

## 3. Use-Case Diagram

```mermaid
flowchart LR
    subgraph Actors
        P((Patient))
        D((Doctor))
        A((Administrator))
    end

    subgraph UseCases ["Platform Capabilities"]
        UC1([Register & Authenticate])
        UC2([Manage Health Profile & Demographics])
        UC3([View Dynamic Digital Twin State])
        UC4([Log Timestamped Health Observations])
        UC5([View Longitudinal Vital Trends])
        UC6([Request ML Disease-Risk Predictions])
        UC7([View Explainable AI Factors & Probability])
        UC8([View Clinical Threshold Alerts])
        UC9([Review Authorized Patients])
        UC10([Clinical Alert Review & Remarking])
        UC11([Manage User Accounts & Toggle Activation])
        UC12([Inspect System Audit Trail & Telemetry])
    end

    P --> UC1
    P --> UC2
    P --> UC3
    P --> UC4
    P --> UC5
    P --> UC6
    P --> UC7
    P --> UC8

    D --> UC1
    D --> UC9
    D --> UC3
    D --> UC5
    D --> UC7
    D --> UC10

    A --> UC1
    A --> UC11
    A --> UC12
    A --> UC9
```

---

## 4. Sequence Diagram: Observation Recording & Alert Triggering

```mermaid
sequenceDiagram
    autonumber
    actor Patient
    participant React as Frontend (React)
    participant ObsCtrl as ObservationController
    participant ObsSvc as ObservationService
    participant TwinSvc as DigitalTwinService
    participant AlertEng as AlertEngineService
    participant Mongo as MongoDB

    Patient->>React: Enters vitals (e.g. Systolic: 185, Diastolic: 122)
    React->>ObsCtrl: POST /api/observations (JWT in header)
    ObsCtrl->>ObsSvc: createObservation(patientId, dto)
    ObsSvc->>Mongo: Save HealthObservation
    ObsSvc->>TwinSvc: updateTwinFromObservation(patientId, obs)
    TwinSvc->>TwinSvc: Re-compute BMI & physiological parameters
    TwinSvc->>Mongo: Save updated DigitalTwin
    ObsSvc->>AlertEng: evaluateObservation(obs)
    AlertEng->>AlertEng: Evaluates against Clinical Threshold Matrix
    Note over AlertEng: Triggered: Hypertensive Crisis (Critical)
    AlertEng->>Mongo: Save Alert (status: PENDING)
    AlertEng-->>ObsSvc: Return List of Alerts
    ObsSvc->>TwinSvc: Update twin activeAlertCount & healthStatus (CRITICAL)
    ObsSvc-->>ObsCtrl: Return ObservationResponseDto
    ObsCtrl-->>React: HTTP 200 OK
    React->>Patient: Toast notification & Real-time chart update
```

---

## 5. Sequence Diagram: Machine Learning Disease Prediction & Explainability

```mermaid
sequenceDiagram
    autonumber
    actor Patient
    participant React as Frontend (React)
    participant PredCtrl as PredictionController
    participant PredSvc as PredictionService
    participant MLClient as MlServiceClient
    participant FastAPI as Python FastAPI (Port 8001)
    participant MLModel as Joblib Model & XAI Pipeline
    participant Mongo as MongoDB

    Patient->>React: Clicks "Calculate Machine Learning Risk Score"
    React->>PredCtrl: POST /api/predictions/diabetes (Clinical DTO)
    PredCtrl->>PredSvc: predictDiabetes(patientId, request)
    PredSvc->>MLClient: predictDiabetes(request)
    MLClient->>FastAPI: POST /predict/diabetes
    FastAPI->>MLModel: Pipeline inference (SimpleImputer + StandardScaler + Model)
    MLModel->>FastAPI: Return probability p=0.74, prediction=1
    FastAPI->>FastAPI: Calculate feature contributions (positive & negative log-odds effects)
    FastAPI-->>MLClient: PredictionResponse (riskScore, riskLevel, contributions)
    MLClient-->>PredSvc: PredictionResponseDto
    PredSvc->>Mongo: Save PredictionRecord
    PredSvc->>Mongo: Update DigitalTwin lastDiabetesRiskScore
    PredSvc-->>PredCtrl: Return PredictionResponseDto
    PredCtrl-->>React: HTTP 200 OK + "X-Clinical-Disclaimer" Header
    React->>Patient: Render RiskGauge (74% High Risk) & FeatureImportanceChart
```
