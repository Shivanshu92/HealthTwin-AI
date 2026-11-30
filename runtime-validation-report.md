# Runtime Validation Report

**Generated**: 2026-11-27  
**Target**: `C:\Users\Lenovo\OneDrive\Documents\HealthTwin-AI`

## Summary

| Step | Status | Exit Code | Details |
|---|---|---:|---|
| Environment preflight | PASS | 0 | Node.js v24.22.0 and Playwright Chromium available; Docker unavailable; production services on ports 8080, 8001, 5173, and 27018 remained available |
| Spring Boot live restart | PASS | N/A (running) | Replaced PID 19304 with PID 3544 using the preserved configuration and JDK 21.0.11; startup completed in 7.737 seconds |
| Backend authentication/security tests | PASS | 0 | 21 passed: `AuthServiceTest`, `SecurityAndControllerTest`, and `DisabledAccountAuthenticationTest` |
| Patient API regression tests | PASS | 0 | 3 passed; 3 role tests skipped without isolated bootstrap credentials |
| Doctor/Admin API role tests | PASS | 0 | Strict suite: 3 passed; disabled-account login and disabled-token denial verified |
| Live authentication verification | PASS | 0 | `/health` and `/api-docs` returned 200; active login 200, invalid password 401, disabled login and previously issued disabled-account JWT 403 |
| Controlled reliability tests | PARTIAL (remediated in code) | N/A | Original fault scenarios are documented below; targeted regressions now cover database failure, stale labels, and ML-offline handling |
| Browser E2E (latest audit) | PASS (scoped workflows) | N/A | Prior patient/ML browser checks passed; the approved Admin role controls and synthetic Doctor workflow were subsequently verified, including assigned-patient access and cross-role denials |
| Targeted reliability fixes | PASS (automated + live) | 0 | Backend 61/61 tests under JDK 21.0.11; frontend 4/4 tests, lint, and build passed; restarted Spring and verified authentication, isolated MongoDB outage handling, stale labels, and ML-offline UI |
| Docker packaging validation | BLOCKED | 1 | Backend now uses a Maven/Java 21 multi-stage Docker build. Compose configuration was validated structurally, but the Docker daemon is unavailable at `npipe:////./pipe/dockerDesktopLinuxEngine`, so no images or containers were built or started. |

## JDK 21 Backend Test Compatibility Verification

**Verified**: 2026-11-27

- Active process Java: JDK 21.0.11
- Process-local `JAVA_HOME`: `C:\Program Files\Java\jdk-21.0.11`
- Maven runtime: Apache Maven 3.9.16 using JDK 21.0.11
- System `JAVA_HOME` remains unchanged: `C:\Program Files\Java\jdk-25`
- Project compiler target remains Java 21 (`<java.version>21</java.version>` and `<release>21</release>`)
- `ModelInfoControllerTest`: 4 passed, 0 failures, 0 errors
- `SecurityAndControllerTest`: 17 passed, 0 failures, 0 errors
- Complete backend suite: 61 passed, 0 failures, 0 errors, 0 skipped
- Command: `mvn clean test`

The earlier Java 25 failures were stale or incompatible class-format failures. Java 25 compiled test classes as class file version 69, while Spring's class scanner and the JDK 21 verification runtime could not read those classes. A clean Maven build under JDK 21 resolved the issue; no application security behavior or application source code required changes.

## Docker Packaging Verification

**Verified**: 2026-11-27

- [backend/Dockerfile](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/backend/Dockerfile) now uses `maven:3.9-eclipse-temurin-21` to compile the Spring Boot JAR and `eclipse-temurin:21-jre-alpine` as the runtime image.
- The backend build no longer depends on a prebuilt `backend/target/` JAR.
- Existing backend port `8080`, runtime entrypoint, MongoDB, ML, JWT, profile, bootstrap, demo, and CORS environment configuration remain unchanged in [docker-compose.yml](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/docker-compose.yml).
- [frontend/Dockerfile](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/frontend/Dockerfile) remains a valid Node 20 build plus nginx runtime image.
- [ml-service/Dockerfile](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/ml-service/Dockerfile) remains a valid Python 3.12 FastAPI image.
- Added `.dockerignore` files for the repository and each Docker build context. They exclude environment files, build/cache outputs, Git metadata, and log files. The ML context retains the model and dataset files required at runtime. MongoDB persistence remains outside image build contexts.
- `docker compose config --quiet` passed using process-local placeholder values for required secrets; no secret values were written to project files.
- Docker image builds were blocked because `docker info` could not connect to `npipe:////./pipe/dockerDesktopLinuxEngine`. No Docker daemon was started and no containers, images, volumes, or database records were changed.

## Demo Account Provisioning Audit — 2026-11-27

**Status: BLOCKED pending approved activation.**

### Required environment variables

The exact demo credential variables are:

- `APP_DEMO_ADMIN_EMAIL`
- `APP_DEMO_ADMIN_PASSWORD`
- `APP_DEMO_DOCTOR_EMAIL`
- `APP_DEMO_DOCTOR_PASSWORD`
- `APP_DEMO_PATIENT_ONE_EMAIL`
- `APP_DEMO_PATIENT_ONE_PASSWORD`
- `APP_DEMO_PATIENT_TWO_EMAIL`
- `APP_DEMO_PATIENT_TWO_PASSWORD`

These values are mapped through [application.properties](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/backend/src/main/resources/application.properties), [docker-compose.yml](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/docker-compose.yml), and [DataInitializerService.java](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/backend/src/main/java/com/healthtwinai/service/DataInitializerService.java).

### Safe read-only findings

- No local `.env` file currently exists.
- None of the eight demo credential variables or `SPRING_PROFILES_ACTIVE` is set in the current PowerShell process.
- MongoDB is listening on `127.0.0.1:27017`.
- The existing `healthtwin_db.users` collection contains 4 documents: 1 Admin, 1 Doctor, and 2 Patients. No account names, emails, or password hashes were inspected or printed.
- Ports 8080, 8001, 5173, and 27018 are not currently listening.
- No Spring Boot process using the application backend was found; only a Java process from the VS Code Java extension was detected.
- The current provisioning code cannot be live-verified until an approved backend startup/restart occurs.
- No credentials were generated or printed, no `.env` file was created or modified, no database records were changed, and no seeding script or seeding operation was run.

### Provisioning behavior

[DataInitializerService.java](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/backend/src/main/java/com/healthtwinai/service/DataInitializerService.java) activates only under `dev`, `demo`, or `admin-bootstrap`; production bypasses demo seeding. It skips initialization whenever the user collection is non-empty. For a genuinely empty collection, it:

1. Rejects missing variables.
2. Rejects duplicate email addresses.
3. Rejects repeated passwords.
4. Rejects passwords shorter than 16 characters.
5. Creates exactly one Admin, one Doctor, and two Patients with `ROLE_ADMIN`, `ROLE_DOCTOR`, `ROLE_PATIENT`, and `ROLE_PATIENT`.
6. Creates Doctor/Patient profile mappings and synthetic twin/observation data.
7. Never logs demo passwords or exposes them through the verification script.

The existing four-user MongoDB collection already satisfies the non-empty guard, so live demo seeding would skip without creating or overwriting accounts.

[seed_demo_data.py](C:/Users/Lenovo/OneDrive/Documents/HealthTwin-AI/scripts/seed_demo_data.py) is a read-only verification script: it checks for all eight variables, then performs login requests against the backend. It does not create users, update passwords, or write MongoDB records. It exits with status 2 when variables are missing and does not expose response bodies or tokens.

### Exact activation procedure after approval

1. Create a local `.env` from `.env.example` only if the deployment environment uses Docker Compose.
2. Populate all eight `APP_DEMO_*` values externally; do not commit or print them.
3. Set `SPRING_PROFILES_ACTIVE=dev` or `demo` only for a local demonstration environment.
4. Confirm the user collection is empty before first activation. The initializer will otherwise skip seeding.
5. With the user's approval, start or restart the backend using the approved environment.
6. Run `python scripts\seed_demo_data.py` only after the backend and MongoDB are ready.
7. Verify one login for each of Admin, Doctor, Patient one, and Patient two.

**Authentication remediation**: PASS — relevant backend tests, patient regression, strict Doctor/Admin API tests, and live authentication checks passed.

**Latest reliability verdict**: PASS. The updated Spring Boot classes are active in PID 3544; live authentication and isolated dependency-failure checks passed. Temporary verification services were stopped and removed after testing.

**Latest browser audit verdict**: PASS for the requested Patient/ML and approved Doctor/Admin browser workflows, based on the patient/ML evidence below and the approved Doctor/Admin follow-up at the end of this report. All services remained running; the browser was signed out after testing.

> The initial failed-startup attempt below is retained as diagnostic history. The later Spring/ML follow-ups and the final E2E results supersede its blocked statuses.

## Environment and Evidence

- Docker: **UNAVAILABLE**. `docker info` failed because the Docker Desktop Linux engine pipe was missing (`npipe:////./pipe/dockerDesktopLinuxEngine`).
- Node.js: **AVAILABLE**, `v24.22.0`.
- Playwright: **AVAILABLE**. `npx playwright install --with-deps chromium` completed successfully; Chromium was downloaded to the local Playwright cache.
- MongoDB: **PASS (isolated startup only)**. Started a temporary MongoDB instance on `127.0.0.1:27018`; its dedicated temporary data directory was removed during cleanup. No connection to or writes against the pre-existing MongoDB instance on port 27017 were made.
- FastAPI: **PASS (readiness only)**. `GET http://127.0.0.1:8001/health` returned `200` with `status: UP`, `diabetes_model_loaded: true`, and `heart_model_loaded: true`. Prediction requests were not exercised in this run.
- React/Vite: **PASS (readiness only)**. `GET http://127.0.0.1:5173/` returned `200`. Browser interaction was not exercised.
- Spring Boot: **FAIL**. `debugJavaApplication` reported that the debugger session started, but `GET http://127.0.0.1:8080/api-docs` failed with “Unable to connect to the remote server.” A subsequent `getDebugSessionInfo` reported no active debug session, and port 8080 was not listening. The launch tool did not provide the termination cause or application logs. No automatic relaunch was attempted.
- Testing strategy: no `plan.md` or runtime-validation configuration was present to supply an approved test strategy. No legacy E2E suite was discovered in the project.

All temporary service processes started for this attempt were stopped; ports 27018, 5173, 8001, and 8080 were confirmed closed afterward.

## Initial Attempt Workflow Results (Historical)

| Workflow | Status | Evidence / blocker |
|---|---|---|
| Registration and login | BLOCKED | Requires the unavailable Spring Boot API |
| Role-based access and authorization failures | BLOCKED | Requires the unavailable Spring Boot API |
| Patient creation and doctor assignment | BLOCKED | Requires the unavailable Spring Boot API |
| Vitals submission and MongoDB read-back | BLOCKED | No application writes or reads were attempted |
| ML prediction through Spring Boot | BLOCKED | ML readiness passed, but the backend integration path was unavailable |
| Digital Twin synchronization and patient isolation | BLOCKED | Requires the unavailable Spring Boot API and persisted patient data |
| Abnormal-vitals alert generation | BLOCKED | Requires vitals submission through the unavailable Spring Boot API |
| React dashboard updates | BLOCKED | Frontend HTTP readiness passed; authenticated browser workflows were not exercised |
| Failure scenarios and security checks | BLOCKED | No authenticated API flow could be run |

## Initial Attempt Issues (Historical)

| # | Severity | Description | Evidence |
|---|---|---|---|
| 1 | HIGH | Spring Boot did not remain available for HTTP requests after the debug launch. The cause is undetermined because no launch exception or application log was exposed. | `/api-docs` connection failed; no active debug session; port 8080 closed |
| 2 | MEDIUM | Full-stack E2E evidence is incomplete: no test strategy artifact was available, and integration/browser tests could not run after startup failed. | No `plan.md` or runtime-validation configuration found; tests blocked by startup failure |

## Changes and Test Artifacts

- No production source code was modified.
- No confirmed application defect could be reproduced or safely repaired in this run.
- No runnable E2E test files were added because startup failed and validation stopped before test execution.
- This report records the failed startup and blocked workflows; it is not evidence that the blocked workflows pass.

## Initial Attempt Follow-up (Superseded)

Capture the Spring Boot launch console output or application log, resolve the startup failure, and rerun the integration and Playwright tiers against the isolated MongoDB database. Then verify each blocked workflow with unique test data and cleanup.

## Initial Attempt Verdict (Historical)

```yaml
environment:
  docker: UNAVAILABLE — docker info could not connect to the Docker Desktop engine pipe
  node: AVAILABLE — v24.22.0
  playwright: AVAILABLE — Chromium installation completed successfully
  infra-tier: FALLBACK(local isolated MongoDB) — Docker daemon unavailable; temporary MongoDB used, then cleaned
  browser-tier: PRIMARY(Playwright) — installed, but not executed because Spring Boot failed startup
startup: FAIL — debug launch reported started; /api-docs unreachable; no active session or listener on 8080
integration: BLOCKED — exit_code: N/A; not run; Spring Boot unavailable
e2e: BLOCKED — exit_code: N/A; not run; application workflows not exercised
overall: FAIL — backend startup failure prevented integration and browser verification
```

## Spring Boot Runtime Follow-up

**Checked**: 2026-11-27 00:29 (+05:30)  
**Scope**: Spring Boot startup and endpoint diagnosis only.

The original debug-launch attempt has no captured application logs, so its specific termination cause cannot be established. A new foreground Maven launch from `backend` succeeded using the project’s Java 21 target and an isolated MongoDB instance. No production source, dependency, database, or security configuration files were changed.

Runtime configuration used:

- Maven command: `mvn spring-boot:run`
- Working directory: `C:\Users\Lenovo\OneDrive\Documents\HealthTwin-AI\backend`
- Java runtime: JDK 21.0.11
- Active profile: `admin-bootstrap`
- Server port: `8080`; context path: `/`
- MongoDB: isolated temporary instance on `127.0.0.1:27018`; the pre-existing listener on `27017` was not used
- JWT and bootstrap credentials were supplied only as process environment variables and are intentionally not recorded.

Startup evidence from the Maven console:

```text
Starting HealthTwinAiApplication using Java 21.0.11
The following 1 profile is active: "admin-bootstrap"
Finished Spring Data repository scanning ... Found 8 MongoDB repository interfaces.
Tomcat initialized with port 8080 (http)
Monitor thread successfully connected to server ... 127.0.0.1:27018 ... state=CONNECTED
Tomcat started on port 8080 (http) with context path '/'
Started HealthTwinAiApplication in 5.714 seconds (process running for 6.319)
One-time administrator bootstrap completed for <redacted-email>
```

No startup exception or stack trace was emitted. The Maven foreground process remained running as PID `20128` in the attached terminal session.

Configured and probed URLs:

| URL | Result | Notes |
|---|---:|---|
| `http://127.0.0.1:8080/health` | 200 | Actual Spring health mapping; response reports backend `UP` and ML service `DOWN` because FastAPI was not started for this diagnostic |
| `http://127.0.0.1:8080/api-docs` | 200 | Configured Springdoc JSON endpoint; public in `SecurityConfig` |
| `http://127.0.0.1:8080/swagger-ui.html` | 200 | Configured Swagger UI endpoint |
| `http://127.0.0.1:8080/api/health` | 403 | Not the health mapping; the security catch-all requires authentication for this path |

The existing workflow validation script uses `BASE_BACKEND = "http://localhost:8080/api"` for API routes and `BASE_ML = "http://localhost:8001"`. It does not define the backend health or API-docs URL. The correct backend health URL is `/health`, not `/api/health`.

Port `8080` was unbound before launch and is now owned by the Maven-launched Java process. MongoDB connected successfully; neither a Mongo connectivity failure nor a Spring Security rejection of the configured health/docs endpoints explains the earlier failure.

**Conclusion**: Spring Boot startup failure was not reproduced with `mvn spring-boot:run`; the application starts and serves the correct health and API-docs endpoints. The exact cause of the earlier debug-session termination remains undetermined because that attempt’s console output and selected JDK were not captured. Establishing that original cause would require those debug-launch logs and its selected runtime/arguments.

## FastAPI Runtime Follow-up

**Checked**: 2026-11-27 00:33 (+05:30)  
**Scope**: ML service startup, direct inference, and Spring-to-ML health connectivity.

- Working directory: `C:\Users\Lenovo\OneDrive\Documents\HealthTwin-AI\ml-service`
- No project `.venv` or `venv` directory was present. The existing Python 3.12.3 installation at `C:\Users\Lenovo\AppData\Local\Programs\Python\Python312\python.exe` was used; no packages were installed.
- The project README's startup command was used: `python -m uvicorn app.main:app --host 127.0.0.1 --port 8001 --reload`.
- The existing `requirements.txt` lists FastAPI, Uvicorn, Pydantic, scikit-learn, pandas, NumPy, Joblib, Matplotlib, SHAP, pytest, and httpx. The runtime dependencies needed for model loading/inference imported successfully.
- Existing model artifacts: `models/diabetes_model.joblib` and `models/heart_model.joblib`.
- Uvicorn reported `Application startup complete`; the reloader/server remained attached and listening on port `8001`.

| Request | Result | Observed result |
|---|---:|---|
| `GET http://127.0.0.1:8001/health` | 200 | `status=UP`; both `diabetes_model_loaded` and `heart_model_loaded` are true |
| `GET http://127.0.0.1:8001/model-info` | 200 | `status=OPERATIONAL`; LogisticRegression with 8 diabetes features and RandomForest with 13 heart-disease features |
| `POST http://127.0.0.1:8001/predict/diabetes` | 200 | Valid test fixture; prediction `0`, risk score `0.0347`, risk level `LOW`, LogisticRegression, 8 contributions |
| `POST http://127.0.0.1:8001/predict/heart-disease` | 200 | Valid test fixture; prediction `1`, risk score `0.7244`, risk level `HIGH`, RandomForest, 13 contributions |
| `GET http://127.0.0.1:8080/health` | 200 | Spring reports `status=UP` and `mlService=UP` |

The prediction inputs were synthetic examples matching the existing ML test fixtures; outputs are model estimates, not clinical findings.

Spring's `app.ml-service.base-url` defaults to `http://127.0.0.1:8001` in `application.properties`; `RestClientConfig` also defines a fallback base URL and a 10-second timeout. `MlServiceClient` calls `/health`, `/model-info`, `/predict/diabetes`, and `/predict/heart-disease` on that base URL. After FastAPI started, Spring's health endpoint successfully confirmed connectivity.

At verification, FastAPI remained listening on port `8001` (PID `1624`), Spring Boot remained listening on port `8080` (PID `20128`), and the isolated MongoDB remained listening on port `27018` (PID `9344`). No FastAPI startup or inference errors were logged.

## Final Full-Stack E2E Run

**Checked**: 2026-11-27  
**Scope**: Existing React/Vite, Spring Boot, FastAPI, and isolated MongoDB only. No production source, dependency, database, or security configuration was changed. All submitted health data was synthetic.

### Environment and live services

| Service | URL / port | Result |
|---|---|---|
| React/Vite | `http://127.0.0.1:5173/` | HTTP 200; PID 9884 |
| Spring Boot | `http://127.0.0.1:8080` | PID 20128; `GET /health` HTTP 200; reports `status=UP`, `mlService=UP` |
| FastAPI | `http://127.0.0.1:8001` | PID 1624; `GET /health` HTTP 200; both model-loaded flags true |
| Isolated MongoDB | `127.0.0.1:27018` | PID 9344; separate database `healthtwin_runtime_63fa390a` |

The React app used its configured `/api` Vite proxy. Browser resource timing showed successful 200 responses for the protected patient, observation, twin, alert, and prediction endpoints. Service health was rechecked after the workflows; all four processes remained listening. No service was stopped for failure simulation.

Browser-origin API requests used `http://127.0.0.1:5173/api/...` and were proxied to `http://127.0.0.1:8080/api/...`. The runnable API tests called the backend directly at `http://127.0.0.1:8080/api/...`.

### Runnable API integration tests

Command:

```text
python -m unittest discover -s scripts/e2e -p "test_*.py" -v
```

Final result: **exit code 0; 3 tests passed, 0 failed**. The first draft attempted to import `requests`, which is not installed in the selected system Python. The test helper was changed to Python's standard-library `urllib`; no dependency was installed. Test users and records use generated synthetic identifiers and remain only in the isolated runtime database; no data was deleted.

| Test file | Verified flow |
|---|---|
| `scripts/e2e/test_auth_workflow.py` | Register → login → `/auth/me` → own profile; missing token returns 403 and invalid password returns 401 |
| `scripts/e2e/test_observation_twin_workflow.py` | Register → post observation → read history → verify twin values/count; out-of-range systolic value returns 400 |
| `scripts/e2e/test_prediction_workflow.py` | Register → diabetes and heart predictions through Spring/FastAPI → verify model metadata, bounded risk score and contributions → read persisted history; missing required age returns 400 |

### Workflow evidence

| Workflow | Status | Evidence |
|---|---|---|
| Frontend startup and API communication | PASS | `GET http://127.0.0.1:5173/` returned 200. Browser API resource entries show authenticated calls routed through `/api` to Spring. |
| Patient registration, login, JWT/session | PASS | UI registration and login succeeded; `POST /api/auth/register` and `/api/auth/login` returned 200; `/api/auth/me` returned 200 with the signed-in patient. |
| Patient profile creation/retrieval | PASS | `/api/patients/me` returned 200 for the patient; the dedicated API test also verified it after a fresh registration/login. |
| Role-based access | PARTIAL | Patient self-access succeeded. Patient access to admin/doctor resources was denied. Successful administrator/doctor workflows could not be exercised without authorized test accounts. |
| Doctor assignment and authorization | PARTIAL | Patient self-assignment and patient access to doctor/admin assignment routes returned 403. Legitimate doctor/admin assignment is BLOCKED pending authorized test credentials. |
| Vitals submission and persistence | PASS | UI `POST /api/observations` returned 200; `GET /api/observations/me` returned 200 and displayed the stored measurements and timestamps. The API test confirmed write/read-back. |
| Digital Twin synchronization | PASS | After two observations, the twin showed `Observations Synced: 2`, latest timestamp `11/27/2026, 12:46:34 AM`, and the latest observation's values (150/95 BP, pulse 75, glucose 181, SpO2 98%, temperature 36.8°C, weight 70 kg, height 170 cm). |
| Diabetes prediction | PASS | UI `POST /api/predictions/diabetes` returned 200; response rendered from `LogisticRegression (v1.1-SHAP)` with 69.8% probability (rounded to 70% in the UI) and feature contributions. |
| Heart disease prediction | PASS | UI `POST /api/predictions/heart-disease` returned 200; response rendered from `RandomForest (v1.1-SHAP)` with 87.7% probability (rounded to 88% in the UI) and feature contributions. |
| Prediction history and persistence | PASS | `GET /api/predictions/me` returned 200; both runs appeared in the history table and dashboard. The test suite also verified prediction write/read-back. |
| Abnormal-vitals alerts | PASS | The synthetic threshold observation generated four persisted alerts: blood-pressure warning, glucose warning, and informational BP/glucose delta alerts. `GET /api/alerts/me` returned 200; the patient alert page and dashboard displayed them with educational notices. |
| Dashboard real-data rendering | PASS | After navigation/refresh, the dashboard displayed the latest stored measurements, two observation rows, four alerts, both persisted model estimates, and the patient twin baseline. |
| Invalid/missing input | PASS | Invalid login returned 401; missing registration fields and unauthorized role registration returned 400; out-of-range observation and missing prediction age returned 400. A blank required heart-prediction field was blocked by browser form validation before submission. |
| Cross-patient isolation | PASS | The second synthetic patient could retrieve their own profile (200); attempting to access the first patient's profile returned 403. |
| Service-failure handling | BLOCKED | No outage/fault-injection configuration was available. Stopping FastAPI or another service would violate the instruction to keep all services running, so outage behavior was not tested. |

The displayed risk scores are model outputs from synthetic inputs and are not clinical conclusions or accuracy claims.

### Authorization and failure response evidence

| Request | HTTP |
|---|---:|
| `GET /api/auth/me` with patient JWT | 200 |
| `GET /api/patients/me` without JWT | 403 |
| `GET /api/admin/stats` with patient JWT | 403 |
| `GET /api/doctor/patients` with patient JWT | 403 |
| `POST /api/doctor/assign/{patientId}` as patient | 403 |
| `POST /api/admin/assign` as patient | 403 |
| Public registration requesting doctor/admin role | 400 |
| Registration with a missing required field | 400 |
| Login with invalid password | 401 |
| Missing prediction age / out-of-range observation | 400 |

### Patient-facing E2E verdict (before privileged-role follow-up)

```yaml
environment:
  docker: UNAVAILABLE — Docker Desktop engine was unavailable in the initial check
  node: AVAILABLE — v24.22.0
  playwright: AVAILABLE — Chromium installed; browser E2E was exercised in the existing browser session
  infra-tier: FALLBACK(local isolated MongoDB) — real isolated MongoDB on port 27018; Docker daemon unavailable
  browser-tier: PRIMARY(Playwright) — React patient workflows exercised against the live stack
startup: PASS — `mvn spring-boot:run` from `backend`; `/health` returned 200; startup time 5.714s
integration: PASS — exit_code: 0; 3 passed, 0 failed; auth, vitals/twin persistence, predictions/history, validation
e2e: PARTIAL — exit_code: N/A (manual browser run); patient workflows passed; authorized doctor/admin and outage injection blocked
overall: NEEDS_SIGNOFF — patient-facing workflows and security denials passed; privileged workflows and service-failure behavior still require authorized setup
```

## Doctor/Admin Provisioning and Authorization Follow-up

**Status**: Historical baseline, superseded by the disabled-account remediation section below.

**Approval**: The user approved creating synthetic accounts and records in a fresh isolated database. No credentials were printed or persisted to the report.

### Files changed for this follow-up

- `scripts/e2e/test_role_workflow.py` — added Admin role-change coverage, including subsequent Doctor login, Doctor-vs-Patient route authorization, and rejection of a Doctor's role-change request; retained the strict disabled-account login expectation.
- `runtime-validation-report.md` — added provisioning, role test evidence, findings, and verdict.

No production source, dependency, database, or security configuration files were changed.

### Provisioning findings

- Roles are `ROLE_PATIENT`, `ROLE_DOCTOR`, and `ROLE_ADMIN` in `Role.java`. `SecurityConfig` requires `ROLE_ADMIN` for `/api/admin/**` and `ROLE_DOCTOR` or `ROLE_ADMIN` for `/api/doctor/**`.
- Public `POST /api/auth/register` rejects Doctor and Admin roles. Doctor provisioning is supported through admin-protected `POST /api/admin/doctors/register`; this creates a BCrypt-hashed user, Doctor profile, and audit entry. Admin assignment uses `POST /api/admin/assign?doctorId=...&patientId=...`.
- Admin creation is supported only through the `admin-bootstrap` profile when its target database has no Admin. It requires an email and a bootstrap password of at least 16 characters, supplied through environment properties. The active database already had an Admin, so bootstrap correctly would not reset or replace it.
- The `dev`/`demo` initializer contains shared hardcoded demo credentials and seeds demo records. It was deliberately not used.
- MongoDB URI is externally configurable through `SPRING_DATA_MONGODB_URI`; the existing app stayed on port 8080 and its existing isolated database. A second Spring instance ran on port 8081, with `admin-bootstrap`, fresh per-run database names on the existing isolated MongoDB at `127.0.0.1:27018`, and per-process bootstrap/JWT secrets. The second instance was stopped after testing; no role or user fields were modified directly in MongoDB.

Four fresh test databases were created across isolated test iterations; their synthetic records were retained and not deleted:

- `healthtwin_roles_e2e_28d7981282b14e998527a76c5c290d51`
- `healthtwin_roles_e2e_129d7d0f47954a17b123bb2df78e53b5`
- `healthtwin_roles_e2e_3eb05d770f844e3d93ed8cfd9ea6adc7`
- `healthtwin_roles_e2e_c5eac78ace874986a13db20fc5d72438`

### Role test results

The latest strict command was `python scripts/e2e/test_role_workflow.py -v` against the fourth isolated database: **exit code 1; 2 passed, 1 failed**. It includes the added role-change assertions; those all passed before the same test method failed on disabled-account login. The first diagnostic iteration exposed an unexpected 403 for a disabled account's existing JWT. A later loose assertion allowed any non-200 login response; it observed HTTP 500 and exited 0. That assertion was tightened, and the latest strict run below is authoritative.

| Workflow | Status | Evidence |
|---|---|---|
| Secondary Spring startup and isolation | PASS | `mvn spring-boot:run`, profile `admin-bootstrap`, port 8081, fresh Mongo database; `/health` HTTP 200 and `mlService=UP`. A prior run completed startup in 5.831 seconds; latest run also passed readiness. |
| Bootstrap Admin login | PASS | `POST http://127.0.0.1:8081/api/auth/login` returned 200. |
| Admin user-management reads | PASS | `GET /api/admin/users`, `/patients`, `/doctors`, `/stats`, and `/audit-logs` returned 200. Synthetic Doctor appeared in the Admin doctor listing. |
| Admin role management | PASS | `PATCH http://127.0.0.1:8081/api/admin/users/{userId}/role?role=ROLE_DOCTOR` returned 200; the synthetic account then logged in through `/api/auth/login` and read `/api/doctor/me` with 200 while `/api/patients/me` returned 403. A Doctor attempting a role change returned 403. |
| Doctor provisioning and assignment | PASS | Admin `POST /api/admin/doctors/register` returned 200; Admin `POST /api/admin/assign` returned 200. Public Doctor/Admin registration returned 400. |
| Doctor login and assigned patient | PASS | Doctor login, `/api/doctor/me`, and `/api/doctor/patients` returned 200; assigned patient was present. |
| Assigned patient record/vitals access | PASS | Patient vitals submission returned 200. Doctor reads of `/api/patients/{id}`, `/api/observations/{id}`, `/api/digital-twins/{id}`, and `/api/alerts/{id}` returned 200; submitted observation was present in the Doctor-visible history. |
| Admin access to patient records | PASS | Admin reads of the synthetic patient profile, observations, twin, and alerts returned 200. |
| Cross-patient and cross-role restrictions | PASS | Doctor reads of an unassigned patient's profile, observations, twin, and alerts returned 403; Doctor self-assignment of that patient returned 403. Patient access to Doctor/Admin routes returned 403; Doctor access to Admin users returned 403; Patient cross-patient profile read returned 403. |
| Admin self-protection | PASS | Admin self-deactivation and self-demotion returned 400 without changing the bootstrap Admin. |
| Admin account-status management | PARTIAL | Disabling and re-enabling a synthetic patient returned 200. A request using that patient's previously issued JWT was denied with 403. |
| Disabled-account login | **FAIL** | After the account was disabled, `POST /api/auth/login` returned **500**, not an authentication denial response. This caused the final role test to exit 1. The test's `finally` block re-enabled the synthetic account (HTTP 200). |
| Doctor/Admin React UI | BLOCKED | Role permissions were tested against the live Spring API. Vite remained configured to proxy to the original port 8080, so no UI proxy/configuration change was made to point it at the isolated port 8081. |

### Confirmed defect and remaining work

The disabled-account login failure is confirmed by the HTTP 500 result. The source path explains the likely cause: `AuthService.authenticate` invokes `AuthenticationManager.authenticate` before its explicit disabled-account check; `UserPrincipal` reports the persisted enabled flag; and `GlobalExceptionHandler` maps `BadCredentialsException` to 401 but lets other exceptions fall through to a generic 500 response. This is consistent with Spring Security's disabled-user authentication exception escaping unmapped. No stack trace for this request was logged, so the exact runtime exception class was not captured.

The existing JWT was denied with 403, so it did not grant access. The observed status differs from the filter's explicit 401 branch; that status discrepancy was not further diagnosed in this run.

**Recommended minimal follow-up**: map disabled-account authentication failures to a deliberate 401 or 403 response and add a focused regression test. No production code or security rules were changed in this task.

After the role tests, the original services remained available: MongoDB `27018`, Vite `5173`, FastAPI `8001`, and Spring Boot `8080`; health/readiness probes returned HTTP 200 and Spring still reported `mlService=UP`. Port 8081 was no longer listening.

```yaml
role_test_startup: PASS — port 8081, admin-bootstrap, isolated database, /health 200
role_tests: FAIL — exit_code: 1; 2 passed, 1 failed; disabled-account login returned HTTP 500
patient_regression: PASS — exit_code: 0; `python -m unittest discover -s scripts\\e2e -v`; 3 passed, 3 role-only tests skipped without the isolated role-test environment
doctor_assigned_access: PASS — assigned data reads 200; unassigned/cross-role access denied 403
admin_management: PARTIAL — list/provision/assign/status/role-change operations passed; disabled-account login error remains
role_ui: BLOCKED — React proxy intentionally remained pointed at the existing backend on port 8080
overall: FAIL — confirmed disabled-account login HTTP 500 requires a production-code fix and retest
```

## Disabled-Account Login Remediation

**Verified**: 2026-11-27  
**Scope**: Disabled-account authentication failure only. Existing Spring Boot on port 8080, FastAPI on 8001, and Vite on 5173 were not stopped or restarted. A separate Spring test instance used port 8081 and isolated synthetic MongoDB databases on port 27018.

### Pre-fix reproduction and exact exception

Before changing production code, the strict role suite reproduced the defect against isolated database `healthtwin_auth_repro_6b8b168105004dbfa986d0df35f86cb1`:

- `POST http://127.0.0.1:8081/api/auth/login` for the disabled synthetic account returned HTTP **500**.
- The test command exited **1**: 2 passed, 1 failed.
- Spring Security trace logged: `Failed to authenticate since user account is locked`.
- The full thrown exception and relevant call stack were captured by invoking the real `DaoAuthenticationProvider` through `AuthService.authenticate` with a synthetic disabled `User`:

```text
org.springframework.security.authentication.LockedException: User account is locked
    at org.springframework.security.authentication.dao.AbstractUserDetailsAuthenticationProvider$DefaultPreAuthenticationChecks.check(AbstractUserDetailsAuthenticationProvider.java:325)
    at org.springframework.security.authentication.dao.AbstractUserDetailsAuthenticationProvider.authenticate(AbstractUserDetailsAuthenticationProvider.java:146)
    at org.springframework.security.authentication.ProviderManager.authenticate(ProviderManager.java:182)
    at com.healthtwinai.service.AuthService.authenticate(AuthService.java:58)
```

The HTTP request's exception was handled by the global advice, so Spring did not emit that exception stack in the application log. The captured trace above is from the same authentication provider and service path with synthetic test data; the isolated HTTP request independently confirmed the resulting 500.

**Root cause**: `UserPrincipal.isAccountNonLocked()` returned the same `enabled` flag as `isEnabled()`. Spring Security checks `isAccountNonLocked()` before `isEnabled()`, so a disabled account was classified as `LockedException`. `AuthService.authenticate()` therefore exited from `AuthenticationManager.authenticate()` before its later disabled-account check. `GlobalExceptionHandler` mapped `BadCredentialsException` but not `LockedException`, allowing it to fall through to the generic HTTP 500 handler.

### Minimal fix

- `UserPrincipal.isAccountNonLocked()` now returns `true`; this application has no separate locked-account state. The independent `isEnabled()` flag remains unchanged and continues to reject disabled users.
- `GlobalExceptionHandler` now maps Spring Security `DisabledException` to a controlled HTTP **403 Forbidden** response with a safe account-deactivated message.
- `SecurityConfig` and all role/authorization matchers were left unchanged.
- The explicit disabled-account guard in `AuthService` remains as defense if an authentication manager ever returns a disabled principal.

### Regression and verification results

| Test | Status | Evidence |
|---|---|---|
| Backend authentication/security tests | PASS | Exit 0; 21 tests, 0 failures/errors: `AuthServiceTest` (5), `SecurityAndControllerTest` (15), `DisabledAccountAuthenticationTest` (1). |
| Disabled provider behavior | PASS | Real `DaoAuthenticationProvider` now throws `DisabledException` for a disabled synthetic user; regression test covers the provider-to-service path. |
| Disabled login HTTP mapping | PASS | `SecurityAndControllerTest.testDisabledAccountLoginReturnsForbidden`: HTTP 403, safe response body. |
| Invalid credentials | PASS | Backend MockMvc test and live E2E return HTTP 401 with `Invalid email or password`. |
| Missing user | PASS | Added live E2E case returns HTTP 401, preserving username-hiding behavior. |
| Active patient login | PASS | Patient registration/login and authorized profile flow return HTTP 200. |
| Existing JWT after disablement | PASS | Strict role E2E rejects the previously issued token with HTTP 403; JWT filter/security rules were not changed. |
| Strict Doctor/Admin role suite | PASS | `python scripts/e2e/test_role_workflow.py -v`; exit 0, 3 passed. Disabled login is HTTP 403; existing disabled-account JWT is HTTP 403. |
| Patient regression suite | PASS | `python -m unittest discover -s scripts\\e2e -v`; exit 0, 3 passed and 3 role-only tests skipped because bootstrap credentials were not set for this run. |

The targeted Maven suite was run from a fresh temporary copy of the backend source, compiling with the project's Java 21 release target. The workspace's pre-existing `backend/target/classes` contained a Java 25 class file (major version 69); Spring Framework 6.1's class scanner failed to load it when running MockMvc tests directly from that target directory. The clean copy avoided touching or cleaning classes potentially used by the already-running Spring service. The temporary test copy was removed after verification.

The E2E suites used synthetic accounts only in isolated database `healthtwin_auth_fix_e2e_22b4a4078f3f47658bdff6cc46399121`. No MongoDB roles were edited directly, no production data was used, and no credentials were recorded. The test database records were retained. The temporary Spring process tree on 8081 was stopped after testing; the existing 8080/8001/5173 services were left running.

### Files modified

- `backend/src/main/java/com/healthtwinai/security/UserPrincipal.java`
- `backend/src/main/java/com/healthtwinai/exception/GlobalExceptionHandler.java`
- `backend/src/test/java/com/healthtwinai/service/DisabledAccountAuthenticationTest.java`
- `backend/src/test/java/com/healthtwinai/controller/SecurityAndControllerTest.java`
- `scripts/e2e/test_auth_workflow.py`
- `scripts/e2e/test_role_workflow.py`
- `runtime-validation-report.md`

```yaml
backend_auth_security: PASS — exit_code: 0; 21 passed, 0 failed
patient_regression: PASS — exit_code: 0; 3 passed, 3 role-only skipped
doctor_admin_role_suite: PASS — exit_code: 0; 3 passed
disabled_account_login: PASS — HTTP 403; exact pre-fix cause was LockedException, now a controlled DisabledException mapping
invalid_password_and_missing_user: PASS — HTTP 401
disabled_existing_jwt: PASS — HTTP 403 in isolated role E2E; no filter or authorization-rule changes
browser_role_ui: BLOCKED — React role-specific rendering remains unverified from the earlier workflow
overall: PASS for this authentication fix; no claim of full browser-E2E sign-off
```

## Live Spring Boot Restart and Authentication Verification

**Verified**: 2026-11-27  
**Approval**: The user approved restarting the Spring Boot process after reviewing the identified process and restart plan.  
**Scope**: Activate the disabled-account fix in the actual backend on port 8080 and verify its health, API documentation, and authentication behavior. FastAPI and Vite were not stopped.

### Preserved configuration and restart

Before restart, the application was PID `20128`, launched from the `backend` directory with Java 21.0.11 and the `admin-bootstrap` profile. Runtime environment was read from the application process in memory; no secret values were printed or recorded. The MongoDB URI remained `mongodb://127.0.0.1:27018/healthtwin_runtime_63fa390a`; the JWT secret, bootstrap settings, and service configuration were preserved. `SERVER_PORT` was unset (project default `8080`), and the ML service URL used the existing default `http://127.0.0.1:8001`.

The source fix was present in the workspace before restart. Only the Spring Boot application process was stopped, after approval. Spring was restarted from `C:\Users\Lenovo\OneDrive\Documents\HealthTwin-AI\backend` using the existing Maven project configuration and Java 21.0.11 (`mvn clean spring-boot:run`). The application rebuilt successfully and started in 5.464 seconds as PID `19304` on port `8080`. Startup logs confirmed the `admin-bootstrap` profile, MongoDB connectivity to `127.0.0.1:27018`, and that the existing administrator was detected, so one-time bootstrap was skipped. No production security rules or database configuration were changed.

The previous Maven terminal session later exited with code `1` and reported that its Spring Boot process had been terminated with exit code `-1`. That session belonged to the old PID `20128`, which was stopped for the approved restart; it is not the result of the replacement startup. PID `19304` was separately verified listening and responding before and after authentication tests.

### Live endpoint and authentication results

All authentication requests used synthetic test data in the isolated `healthtwin_runtime_63fa390a` database. Bootstrap credentials were supplied to the test process in memory and were not printed. The test completed with exit code **0**:

| Request / action | URL | HTTP result |
|---|---|---:|
| Backend health | `GET http://127.0.0.1:8080/health` | 200 |
| API documentation | `GET http://127.0.0.1:8080/api-docs` | 200 |
| Bootstrap Admin login | `POST http://127.0.0.1:8080/api/auth/login` | 200 |
| Synthetic active patient registration and login | `POST http://127.0.0.1:8080/api/auth/register`, then `POST http://127.0.0.1:8080/api/auth/login` | 200 |
| Invalid password | `POST http://127.0.0.1:8080/api/auth/login` | 401 |
| Missing user | `POST http://127.0.0.1:8080/api/auth/login` | 401 |
| Disable synthetic patient through authenticated Admin API | `PATCH http://127.0.0.1:8080/api/admin/users/{userId}/status?enabled=false` | 200 |
| Disabled-account login | `POST http://127.0.0.1:8080/api/auth/login` | 403 |
| Previously issued token after disablement | `GET http://127.0.0.1:8080/api/patients/me` | 403 |
| Re-enable synthetic patient through authenticated Admin API | `PATCH http://127.0.0.1:8080/api/admin/users/{userId}/status?enabled=true` | 200 |

The test's `finally` path re-enabled the account successfully. One synthetic patient record remains in the isolated database, enabled; no records or MongoDB roles were directly edited. Active/inactive account handling, invalid-password behavior, missing-user behavior, and token revocation were therefore verified against the newly compiled live application.

### Service state after verification

| Service | Listener | Readiness result |
|---|---|---|
| Spring Boot | `127.0.0.1:8080`, PID `19304` | `/health` HTTP 200; `/api-docs` HTTP 200 |
| FastAPI | `127.0.0.1:8001`, PID `1624` | `/health` HTTP 200 |
| React/Vite | `127.0.0.1:5173`, PID `9884` | `/` HTTP 200 |

FastAPI and Vite remained running throughout the restart and live auth test. No restart is pending.

```yaml
live_restart: PASS — approved; `mvn clean spring-boot:run`, JDK 21.0.11; PID 19304; port 8080; startup 5.464s
configuration_preservation: PASS — admin-bootstrap profile and isolated MongoDB database preserved; secret values withheld
health_and_docs: PASS — `/health` 200; `/api-docs` 200
active_login: PASS — HTTP 200
invalid_password_and_missing_user: PASS — HTTP 401 for both
disabled_account_login: PASS — HTTP 403
disabled_existing_jwt: PASS — HTTP 403
test_exit_code: 0
fastapi_and_vite: PASS — remained running; health/root probes returned HTTP 200
overall: PASS for live activation of the disabled-account authentication fix
```

## Controlled Reliability and Failure-Handling Run

**Checked**: 2026-11-27, approximately 01:52–01:59 (+05:30)  
**Approval**: The user approved isolated fault injection and, separately, a brief stop/restart of a temporary MongoDB instance on port 27019.  
**Scope**: Synthetic users and observations only. Temporary Spring Boot instances, a delay-only local ML stub, a separate Vite instance, and a dedicated MongoDB test instance were used. The existing services on 8080, 8001, 5173, and MongoDB 27018 were not stopped or reconfigured.

### Results

| Scenario | Status | Evidence |
|---|---|---|
| FastAPI unavailable | PASS with security finding | Test backend `http://127.0.0.1:8081` used isolated database `healthtwin_reliability_fastapi_down` and an unused ML URL on port 18001. `GET /health` returned 200 with `status=UP` and `mlService=DOWN`. A valid synthetic `POST /api/predictions/diabetes` returned 503. Prediction history stayed empty and the twin risk score remained null. |
| Prediction timeout | PASS | Backend `http://127.0.0.1:8083` used isolated database `healthtwin_reliability_ml_timeout` and a local stub on port 18002 that delayed POST responses for 12 seconds. With the configured 10-second RestClient timeout, prediction returned 503 after 10.11 seconds. No prediction record or twin risk score was created. The stub logged a client-side `ConnectionAbortedError` when Spring abandoned the delayed response; this was expected after timeout. |
| Invalid vitals | PASS | Synthetic `POST /api/observations` with systolic BP `10` returned 400, category `Validation Failed`, and `systolicBp: Systolic BP must be at least 40`. History remained unchanged (2 records before and after the browser/API check). |
| Stale/out-of-order vitals | PARTIAL | A 24-hour-old synthetic reading (200/130 BP, pulse 45) returned 200 and was persisted in history. The twin retained the newer 118/76 reading, its latest observation ID/time did not change, and the stale reading produced no alerts. The API response has no stale/applied-to-twin indicator. React showed the old measurement and timestamp in history/dashboard with no stale or out-of-order label. |
| MongoDB unavailable before Spring startup | PASS (fail-fast) | An initial isolated Spring attempt against unbound port 27019 exited 1 before opening HTTP. Startup failed while creating `MongoTemplate`/the JWT filter, with `MongoTimeoutException` caused by connection refusal. No existing MongoDB was stopped for this attempt. |
| MongoDB runtime outage | PARTIAL | With a temporary isolated MongoDB on 27019 and backend `http://127.0.0.1:8082`, stopping only that MongoDB caused public registration to return 503 with the sanitized message “The data store is temporarily unavailable.” An authenticated `GET /api/patients/me` returned 403 with an empty body; logs show `JwtAuthenticationFilter` caught `DataAccessResourceFailureException` and continued as unauthenticated. |
| MongoDB recovery/data integrity | PASS | The temporary database restarted from the same data directory. Existing patient/profile, observation history, and twin reads all returned 200. The pre-outage observation ID and twin values (122/78) were unchanged. Login for an account whose registration was attempted only during the outage returned 401, confirming that failed registration was not partially persisted. |
| React response to ML outage | PARTIAL | Separate Vite at `http://127.0.0.1:5174` used backend 8081. The prediction page showed “ML service offline — model info unavailable”; prediction returned 503 and the page displayed an error. It did not show a “Model Prediction Result” and history remained empty. However, the displayed error included the internal ML URL and raw connection-refused detail. The idle-state panel also said “Inference Ready” while the ML service was offline. |
| React response to MongoDB outage | BLOCKED | MongoDB outage responses were tested directly against Spring. A browser request through React was not run for the database failure; frontend rendering of that path remains unverified. |

The temporary test services were stopped after verification. Temporary ports 8081, 8082, 8083, 5174, 18002, and 27019 were confirmed closed. The original listeners remained active: Spring Boot PID 19304 (8080), FastAPI PID 1624 (8001), Vite PID 9884 (5173), and isolated MongoDB PID 9344 (27018). Final probes returned HTTP 200 for `/health`, `/api-docs`, FastAPI `/health`, and Vite `/`. FastAPI reported both models loaded and Spring reported `mlService=UP`.

No production code, dependencies, security rules, or service configuration were changed. Test-only Spring source copies and the temporary MongoDB data directory were removed. Synthetic patient records in the two dedicated reliability databases on the isolated MongoDB 27018 were retained; no database was dropped and no existing patient record was modified.

### Recommended fixes

1. **Sanitize ML failures**: return a stable, user-safe 503 message from `MlServiceException` handling; keep endpoint/transport exception details in server logs only. Make the prediction page’s idle state reflect model availability rather than always saying “Inference Ready.”
2. **Preserve dependency-failure status through authentication**: do not swallow database infrastructure exceptions in `JwtAuthenticationFilter` and convert them into a normal authorization denial. Return a sanitized 503 for dependency failure while keeping invalid credentials and unauthorized requests fail-closed. Add MongoDB readiness to health reporting.
3. **Identify stale observations explicitly**: include an `outOfOrder`/`appliedToTwin` field in the response (and define an explicit age policy if needed), mark stale historical rows in React, and avoid saying the twin reflects an observation when that reading was stored only as history. Continue preserving valid historical observations unless product policy explicitly rejects them.

```yaml
fastapi_unavailable: PASS — GET /health 200 with mlService=DOWN; prediction HTTP 503; no history/twin prediction written
prediction_timeout: PASS — 10-second configured timeout; HTTP 503 at 10.11s; no false prediction displayed or persisted
invalid_vitals: PASS — HTTP 400 with field validation details; no history growth
stale_vitals_backend: PASS — stale input excluded from twin and alerts; remains in historical store
stale_vitals_ui: FAIL — displayed with timestamp but no explicit stale/out-of-order marker
mongo_startup_unavailable: PASS — startup failed fast with MongoTimeoutException; no HTTP listener
mongo_runtime_write_failure: PASS — registration HTTP 503 with sanitized response
mongo_runtime_authenticated_read: FAIL — HTTP 403 empty body after JwtAuthenticationFilter swallowed database failure
mongo_recovery_integrity: PASS — prior synthetic observation/twin intact; failed registration not persisted
react_ml_error: PARTIAL — visible 503 error and no false result, but raw endpoint/transport details leaked; idle state still says “Inference Ready”
react_mongo_error: BLOCKED — backend behavior tested; browser rendering during MongoDB loss not exercised
existing_services_after_test: PASS — ports 8080/8001/5173/27018 remained available and final health probes returned 200
overall: PARTIAL — core persistence/prediction safeguards held; stale-data UX and database-error classification need remediation
```

## Latest Browser-Level Integration Audit

**Checked**: 2026-11-27, approximately 02:43–02:47 (+05:30)  
**Scope**: Browser workflows against the existing React/Vite, Spring Boot, FastAPI, and isolated MongoDB services. No production source, security, dependency, or service configuration was changed. No service was stopped or restarted. All test inputs and accounts were synthetic.

### Environment and service state

| Service | URL / port | Result |
|---|---|---|
| React/Vite | `http://127.0.0.1:5173/`, PID 9884 | HTTP 200 |
| Spring Boot | `http://127.0.0.1:8080`, PID 3544 | `/health` HTTP 200; `/api-docs` HTTP 200 |
| FastAPI | `http://127.0.0.1:8001`, PID 1624 | `/health` HTTP 200 |
| Isolated MongoDB | `127.0.0.1:27018`, PID 9344 | Existing isolated runtime database remained in use |

Spring's health endpoint continued to report the ML dependency as available. FastAPI model metadata returned HTTP 200 with `status=OPERATIONAL` and diabetes/heart-disease model entries. All four listeners were rechecked after the browser workflows and remained available.

The browser began with an authenticated synthetic patient session. The Admin bootstrap credentials were read from the running process environment and used only in memory to sign in through the React login form; credential values and tokens were not recorded. The current isolated database contained 14 synthetic users: 1 Admin, 13 Patients, and **0 Doctors**. No account was created for this audit.

### Workflow evidence

| Workflow | Status | Evidence |
|---|---|---|
| Patient dashboard and persisted data | PASS | React loaded `/patient/dashboard`; welcome panel and recent observations rendered. Authenticated `GET /api/observations/me?ascending=false` returned HTTP 200. |
| Current, historical, and outdated vitals | PASS | A synthetic observation timestamped 48 hours earlier was submitted through `POST http://127.0.0.1:8080/api/observations` and returned HTTP 200 with the backend's out-of-order marker. `/patient/monitoring` rendered both `Current` and `Outdated`; authenticated read-back returned HTTP 200 with 3 observations (2 not out-of-order, 1 out-of-order). |
| ML service health in React | PASS | `/patient/prediction` displayed `OPERATIONAL`; authenticated `GET /api/predictions/model-info` returned HTTP 200 with diabetes and heart-disease model entries. |
| Diabetes prediction through React | PASS | Synthetic inputs were submitted from the Diabetes form. The UI rendered a model result (`LogisticRegression`, version `v1.1-SHAP`) and a persisted history row. The UI request succeeded (HTTP 200). |
| Heart-disease prediction through React | PASS | Synthetic inputs were submitted from the Heart Disease form. The UI rendered a model result (`RandomForest`, version `v1.1-SHAP`) and a persisted history row. The UI request succeeded (HTTP 200). |
| Prediction history read-back | PASS | Authenticated `GET /api/predictions/me` returned HTTP 200. The history contained 5 synthetic records after the two latest browser submissions, including both disease types; the visible table grew from 3 to 5 rows. |
| Missing prediction input | PASS (client validation only) | Clearing required glucose and submitting was blocked by browser form validation; no result panel was displayed. A backend/ML failure response was not induced in this run. |
| Admin login and dashboard | PASS | The React sign-in flow navigated to `/admin/dashboard`; the Administrator Console and user directory rendered. Login completed successfully (HTTP 200). |
| Admin user listing | PASS | `GET /api/admin/users` returned HTTP 200 and 14 users. The dashboard rendered the user directory and statistics. |
| Admin account-status management | PASS | In the Admin UI, one enabled synthetic patient was deactivated and reactivated; both success messages appeared. A final authenticated Admin `GET /api/admin/users` returned HTTP 200 and confirmed the selected synthetic patient was enabled with its Patient role restored. No account or patient data was deleted. |
| Unauthorized role operation | PASS | A patient JWT attempted `PATCH /api/admin/users/{userId}/role?role=ROLE_DOCTOR`; Spring returned HTTP 403. This was an intentional denial; no role or record changed. |
| Patient navigation to Doctor workspace | PASS (route guard only) | A patient navigating to `/doctor/dashboard` was redirected to `/patient/dashboard`. |
| Doctor login, roster, assigned-patient history, and unassigned-patient denial | BLOCKED | No Doctor account exists in the active isolated database (role count 0). Therefore assigned-vs-unassigned Doctor data access and Doctor dashboard rendering could not be exercised. No Doctor account was provisioned without a fresh, explicit approval for that database. |
| Admin role-change UI | FAIL | The Admin dashboard has user status controls but no role-change control. Consequently role changes could not be exercised or verified through React. The backend Admin-only role endpoint exists; only the unauthorized patient request was tested in this browser run. |
| Backend/ML failed-prediction UI path | BLOCKED | A real service failure was not induced because the running services were to remain untouched. Client-side missing-field validation passed, but the error UI for a failed inference was not re-tested here. |

### Browser console and request failures

- One browser console error corresponded to the intentional role-change request that Spring denied with HTTP 403 (`Failed to load resource: the server responded with a status of 403 (Forbidden)`).
- The browser instrumentation reported the denied PATCH as aborted during the immediate return navigation; the in-page fetch had already received HTTP 403. This was the expected authorization test, not an unexplained service failure.
- No other failed requests or unexpected console errors were observed during the patient and Admin flows.

### Findings and follow-up

1. **Doctor browser workflows remain unverified** because the active isolated database has no Doctor-role account. No account was created during this validation-only run.
2. **Admin role-management UI is missing** despite the backend Admin role-update endpoint. This is a confirmed frontend integration gap; no production code was changed. It requires separate approval before implementation.
3. **Failed-inference UI behavior remains unverified in this run.** FastAPI stayed online; only required-field client validation was exercised. The prior isolated outage tests remain documented above.
4. The synthetic stale observation and two synthetic prediction records were retained in the isolated runtime database. The selected status-test patient was restored to enabled; no records were deleted or reset.

**Files modified in this browser audit**: `runtime-validation-report.md` only. No source files, security rules, dependencies, service configuration, or production data were changed.

```yaml
patient_dashboard_and_monitoring: PASS — browser rendering verified; observations GET 200; Current and Outdated labels visible
diabetes_prediction_ui: PASS — synthetic UI submission rendered LogisticRegression result and history entry; HTTP 200
heart_prediction_ui: PASS — synthetic UI submission rendered RandomForest result and history entry; HTTP 200
prediction_history: PASS — GET 200; 5 synthetic records; latest two UI submissions persisted
admin_login_and_listing: PASS — React sign-in succeeded; user list GET 200 with 14 users
admin_status_management: PASS — deactivate/reactivate messages shown; final Admin read-back confirmed enabled Patient
patient_role_denial: PASS — role-change PATCH returned 403; patient route guard redirected to patient dashboard
doctor_browser_workflows: BLOCKED — zero Doctor-role accounts; assigned/unassigned access not exercised
admin_role_change_ui: FAIL — no role-change control in Admin React UI
failed_prediction_ui: BLOCKED — no service fault injected; missing required input was blocked client-side
console_and_network: PASS WITH EXPECTED DENIAL — one console 403 from deliberate unauthorized role request; no other failures
service_availability: PASS — PIDs 3544/1624/9884/9344 remained on ports 8080/8001/5173/27018; all readiness probes 200
overall: PARTIAL — patient and Admin browser paths passed; Doctor workflows, role-change UI, and runtime failed-inference UI remain incomplete
```

## Targeted Reliability Fixes

**Checked**: 2026-11-27  
**Scope**: Targeted source changes and automated regression tests only. No fault injection, service restart, security-rule change, database write, or production-data access was performed.

### Root causes and fixes

1. **MongoDB outage returned 403 during authenticated reads**
   - Runtime evidence from the controlled run identified `org.springframework.dao.DataAccessResourceFailureException`, caused by `com.mongodb.MongoTimeoutException`/connection refusal.
   - `JwtAuthenticationFilter` caught the database exception through its broad `Exception` handler and continued the filter chain without an authenticated principal; Spring Security then returned 403.
   - The filter now handles `DataAccessException` separately, clears the security context, and writes the established safe database error shape with HTTP 503 and message `The data store is temporarily unavailable`. Invalid/malformed and expired JWT handling, disabled-account rejection, and authorization rules are unchanged. `SecurityConfig` was not modified.

2. **Out-of-order vitals had no UI status**
   - `ObservationService` already computed whether a reading advances the Digital Twin (`advancesTwin`). The result is now persisted as `outOfOrder` and exposed in observation responses, without changing timestamp acceptance, twin synchronization, or alert freshness behavior.
   - The patient dashboard and monitoring history distinguish `Current`, `Historical`, and `Outdated` readings. The monitoring submission message also explains when a stored reading was not applied to the current twin or alerts.

3. **ML outage state and error detail were misleading**
   - `GlobalExceptionHandler` now returns a stable, user-safe 503 message for ML failures rather than forwarding exception text. The frontend also sanitizes legacy ML error responses.
   - `ModelInfoBadge` reports service availability to the prediction page. The empty state reports checking/unavailable/ready accurately, and failed predictions remain cleared and are not displayed as valid results.

### Validation results

| Check | Status | Evidence |
|---|---|---|
| Backend full test suite | PASS | `mvn test` in a temporary backend source copy: 57 tests, 0 failures, 0 errors, 0 skipped; Maven reported `BUILD SUCCESS`. |
| Database failure/authentication behavior | PASS | `SecurityAndControllerTest`: synthetic `DataAccessResourceFailureException` returns 503 with the safe message; malformed JWT remains denied. Existing disabled-token and role restriction tests passed. `JwtTokenProviderTest` passed all 3 tests, including expired-token rejection. |
| Stale-reading behavior | PASS | `ObservationServiceTest`: an out-of-order reading is marked in the response while the existing no-alert/no-twin-replacement behavior remains; current reading remains unmarked. |
| ML error and prediction behavior | PASS | `ModelInfoControllerTest` verifies the safe 503 message. `PredictionServiceTest` verifies successful results still persist/update the twin and failed ML calls are neither persisted nor applied to the twin. |
| Frontend regression tests | PASS | `npm test`: 4 tests passed for current/historical/outdated labels, current-reading selection, ML availability states, and technical-error sanitization. |
| Frontend lint | PASS | `npm run lint` exit 0; non-fatal workspace lint warnings remain. |
| Frontend production build | PASS | `npm run build` exit 0. Vite reported the existing large-chunk advisory (>500 kB). |
| Existing service availability | PASS | Non-mutating GET probes returned HTTP 200: `http://127.0.0.1:8080/health`, `http://127.0.0.1:8001/health`, and `http://127.0.0.1:5173/`. |
| Live verification of new backend behavior | PASS | Replacement Spring PID 3544 returned 200 for `/health` and `/api-docs`; active login 200, invalid password 401, disabled login 403, and a previously issued disabled-account JWT 403. An isolated MongoDB outage on port 27019 produced the safe 503 response; React showed Current/Outdated labels and an offline ML state without a false prediction or internal details. |

No Spring Security rules were changed. The live auth test created one synthetic patient through the supported registration API, temporarily disabled/re-enabled it through the admin API, and retained it enabled in the isolated runtime database. No existing records were deleted or reset.

## Live Activation and Reliability Verification

**Checked**: 2026-11-27, approximately 02:22–02:33 (+05:30)  
**Approval**: The user approved the Spring restart and a separate isolated MongoDB/backend/Vite test setup.  
**Production services**: Only the Spring Boot process was restarted. FastAPI on 8001, Vite on 5173, and MongoDB on 27018 were not stopped or reconfigured.

### Spring Boot activation

- **Old process**: PID 19304, launched from `backend` with JDK 21.0.11, profile `admin-bootstrap`, and the isolated MongoDB database `healthtwin_runtime_63fa390a` on 127.0.0.1:27018. The restart preserved the existing process environment, including secret values in memory only.
- **Command**: `mvn clean spring-boot:run` from `C:\Users\Lenovo\OneDrive\Documents\HealthTwin-AI\backend`.
- **New process**: PID 3544, Java 21.0.11, profile `admin-bootstrap`, port 8080, context path `/`. Startup logs confirmed MongoDB connected and the existing bootstrap administrator was retained.
- The previous Maven runner reported child exit code `-1` after its Spring process was intentionally stopped for the approved restart. The replacement Maven/Spring process started successfully and remained active during final verification.
- **Live probes**:

| Request | Result |
|---|---|
| `GET http://127.0.0.1:8080/health` | HTTP 200; `status=UP`, `mlService=UP` |
| `GET http://127.0.0.1:8080/api-docs` | HTTP 200 |
| `GET http://127.0.0.1:8001/health` | HTTP 200; both model-loaded flags `true` |
| `GET http://127.0.0.1:5173/` | HTTP 200 |

### Live authentication checks

Requests were sent to `http://127.0.0.1:8080` using the active isolated runtime database and synthetic data only. Credential values are intentionally omitted.

| Request | Result |
|---|---|
| `POST /api/auth/login` with active bootstrap administrator | HTTP 200 |
| `POST /api/auth/login` with invalid password | HTTP 401 |
| `POST /api/auth/register` for one synthetic patient | HTTP 200 |
| `PATCH /api/admin/users/{userId}/status?enabled=false` | HTTP 200 |
| `GET /api/patients/me` with the JWT issued before disabling | HTTP 403 |
| `POST /api/auth/login` for the disabled account | HTTP 403 |
| Re-enable synthetic account through the admin status endpoint | HTTP 200 |
| Login after re-enabling | HTTP 200 |

The synthetic account was restored to enabled and retained; it was not deleted. The existing disabled-token denial and role rules remained unchanged.

### Isolated MongoDB outage and recovery

- A fresh temporary MongoDB instance on `127.0.0.1:27019`, Spring backend on `127.0.0.1:8082`, and a separate Vite server on `127.0.0.1:5174` were used. The backend ran from a temporary source copy, used a separate database (`healthtwin_live_ui_63fa390a`), and pointed to an unavailable ML URL on port 18001.
- Before the outage, authenticated `GET http://127.0.0.1:8082/api/patients/me` returned HTTP 200.
- Only the temporary MongoDB process on port 27019 was stopped. The same authenticated read returned **HTTP 503**, category `Database Error`, message `The data store is temporarily unavailable`.
- MongoDB was restarted on port 27019 with its same test data directory. The authenticated patient read returned HTTP 200 afterward, confirming recovery. The production MongoDB listener on port 27018 remained PID 9344 throughout.

### Stale-vitals and ML-offline UI checks

- On the isolated backend, `POST /api/observations` for a current synthetic reading returned HTTP 200 with `outOfOrder=false`; a synthetic reading timestamped 24 hours earlier returned HTTP 200 with `outOfOrder=true`. `GET /api/digital-twins/me` returned HTTP 200 and retained the current reading as the twin source.
- With FastAPI intentionally unavailable only to the isolated backend, `GET /api/predictions/model-info` returned HTTP 503 and a valid synthetic diabetes request returned HTTP 503 with a safe, user-facing message. No endpoint, connection string, exception detail, or internal port was exposed.
- Browser verification at `http://127.0.0.1:5174` showed one **Current** and one **Outdated** status badge. The prediction page showed **Prediction service unavailable**, displayed a safe error after submission, showed no **Model Prediction Result**, showed no prediction-history records, and did not display **Inference Ready** or technical connection details.

### Cleanup and limitations

- Temporary listeners on ports 27019, 8082, and 5174 were stopped; their temporary test directories were removed. Production listeners remained Spring PID 3544 (8080), FastAPI PID 1624 (8001), Vite PID 9884 (5173), and MongoDB PID 9344 (27018).
- No outage was injected into the production MongoDB or production FastAPI service. Successful live ML inference through the production browser was not repeated during this activation; production health reported `mlService=UP` and FastAPI reported both models loaded.
- **Files modified during this activation**: `runtime-validation-report.md` only. No production source, dependency, security, or database configuration was changed.

### Files changed

- `runtime-validation-report.md`
- `backend/src/main/java/com/healthtwinai/security/JwtAuthenticationFilter.java`
- `backend/src/main/java/com/healthtwinai/entity/HealthObservation.java`
- `backend/src/main/java/com/healthtwinai/dto/ObservationResponseDto.java`
- `backend/src/main/java/com/healthtwinai/service/ObservationService.java`
- `backend/src/main/java/com/healthtwinai/exception/GlobalExceptionHandler.java`
- `backend/src/test/java/com/healthtwinai/controller/SecurityAndControllerTest.java`
- `backend/src/test/java/com/healthtwinai/controller/ModelInfoControllerTest.java`
- `backend/src/test/java/com/healthtwinai/service/ObservationServiceTest.java`
- `backend/src/test/java/com/healthtwinai/service/PredictionServiceTest.java`
- `frontend/package.json`
- `frontend/test/patient-reliability.test.js`
- `frontend/src/utils/observationStatus.js`
- `frontend/src/utils/predictionServiceStatus.js`
- `frontend/src/components/common/ObservationStatusBadge.jsx`
- `frontend/src/components/common/ModelInfoBadge.jsx`
- `frontend/src/api/errorMessage.js`
- `frontend/src/pages/patient/PatientDashboard.jsx`
- `frontend/src/pages/patient/HealthMonitoringPage.jsx`
- `frontend/src/pages/patient/DiseasePredictionPage.jsx`

`npm run build` also generated ignored build outputs: `frontend/dist/index.html`, `frontend/dist/assets/index-DZjjH7Y4.css`, and `frontend/dist/assets/index-BvmvXnne.js`. The workspace has no Git metadata, so this inventory is based on the files edited/generated during the task rather than a Git diff.

## Approved Doctor/Admin Browser Follow-up

**Checked**: 2026-11-27  
**Scope**: Completed the previously blocked Doctor/Admin browser checks using the explicitly approved synthetic Doctor account and the existing isolated test database. No services were stopped or restarted, no security rules were changed, and no MongoDB records were edited directly.

### Provisioning and Admin workflow

- The synthetic Doctor was provisioned through the Admin UI. The Admin role selector changed the account `Doctor → Administrator → Doctor`; each role was reflected in the user directory. The account was left as a Doctor and assigned an existing synthetic patient through the Admin assignment UI.
- Admin sign-in and dashboard/user directory rendering had passed in the prior browser run. In this follow-up, the Admin bootstrap identity was used only in memory for read-only fixture lookup; login returned HTTP 200 and `GET /api/admin/users`, `/api/admin/patients`, and `/api/admin/doctors` each returned HTTP 200. No credentials or tokens were recorded.
- The final read-back found one Doctor-role user and one Doctor profile, and confirmed the synthetic Doctor was still Doctor-role. No user or patient records were deleted.

### Doctor workflow and authorization evidence

| Workflow | Status | Evidence |
|---|---|---|
| Doctor login and dashboard | PASS | Doctor login succeeded in the browser; the Doctor workspace and authorized-patient navigation rendered. |
| Assigned-patient listing and profile | PASS | The assigned synthetic patient appeared in the Doctor workspace. The patient detail view rendered the profile, Digital Twin measurements, alerts, and physiological trends. |
| Assigned patient data/history | PASS | With the Doctor token: `GET /api/patients/{assignedPatientId}` → 200; `GET /api/digital-twins/{assignedPatientId}` → 200; `GET /api/observations/{assignedPatientId}?ascending=true` → 200 (3 items); `GET /api/alerts/{assignedPatientId}` → 200 (4 items); `GET /api/predictions/{assignedPatientId}` → 200 (5 items). |
| Unassigned-patient access | PASS | `GET /api/patients/{unassignedPatientId}` → 403. The Doctor detail route displayed “Doctor is not authorized to access patient records…” and a Retry control. |
| Doctor self-assignment | PASS | `POST /api/doctor/assign/{unassignedPatientId}` → 403. |
| Doctor access to Admin resources | PASS | `GET /api/admin/users` with the Doctor token → 403. |
| Doctor role-change attempt | PASS | `PATCH /api/admin/users/{targetId}/role?role=ROLE_PATIENT` with the Doctor token → 403. |
| Admin role change and reflection | PASS | The Admin UI role selector successfully promoted the synthetic Doctor temporarily and restored Doctor; refreshed listing reflected both changes. |

### Browser errors and service state

- The unassigned-patient page generated expected HTTP 403 console entries for its protected patient subresources; the observed UI showed an authorization-specific message and retry action. No other console errors were captured in the follow-up.
- The browser recorder also noted two `net::ERR_ABORTED` events around the immediate route change after role/admin denial probes; the corresponding awaited authorization requests returned HTTP 403. These are recorded as navigation/test instrumentation events, not successful access or an application authorization failure.
- Final live probes: Spring Boot `http://127.0.0.1:8080/health` → 200 (PID 3544); FastAPI `http://127.0.0.1:8001/health` → 200 (PID 1624); Vite `http://127.0.0.1:5173/` → 200 (PID 9884). Isolated MongoDB remained PID 9344 on port 27018. No process was stopped or restarted.
- The browser was signed out after verification; the React page returned to `/login` and the session token was cleared from local storage.

### Combined browser verdict

The Patient dashboard/monitoring, stale-vitals labels, successful diabetes and heart-disease prediction UI flows, prediction history, and ML-unavailable error behavior are covered by the preceding browser and reliability sections. This follow-up closes the Doctor and Admin role-workflow gaps. The earlier exact-heading timeout was a test-selector mismatch: the rendered heading includes “(BP & Blood Glucose)”; follow-up assertions used the route, visible error state, and direct authorized API reads instead.

```yaml
doctor_login_dashboard_and_assigned_list: PASS — browser workspace rendered; assigned patient listed
doctor_assigned_profile_and_history: PASS — profile, twin, observations, alerts, predictions returned 200; history displayed
doctor_unassigned_patient_denial: PASS — profile API returned 403; UI displayed authorization message and Retry
doctor_self_assignment_denial: PASS — POST returned 403
doctor_admin_resource_and_role_denial: PASS — Admin user listing and role update returned 403
admin_login_listing_and_management: PASS — prior UI sign-in/listing succeeded; role changes and reflection verified
patient_and_ml_browser_workflows: PASS — see prior browser evidence above
console_and_network: PASS WITH EXPECTED DENIALS — expected 403 console messages; two route-change ERR_ABORTED events documented
service_availability: PASS — PIDs 3544/1624/9884/9344 remained active; HTTP probes 200
overall: PASS — requested Patient/ML and approved Doctor/Admin workflows verified across the recorded browser runs
```

**Files changed for the approved Doctor/Admin follow-up**: `frontend/src/pages/admin/AdminDashboard.jsx` (previously approved role-management UI) and `runtime-validation-report.md`. No additional production code was changed during this browser-validation continuation.

## Final Completeness and Submission Readiness Audit

**Checked**: 2026-11-27  
**Scope**: Read-only review of the project structure, documentation, runtime source, tests, and deployment configuration. No application services were stopped or restarted, and no source, dependency, configuration, or database files were changed.

### Verdict

**READY WITH LIMITATIONS** for a supervised academic demonstration using synthetic data and the currently running local services. **NOT READY for production deployment or clinical use.** The current workflows are integrated and have substantial prior live-test evidence, but clean Docker setup, data packaging, security hardening, and documentation accuracy remain submission risks.

### Current implementation and evidence

The project is organized into `backend/` (Spring Boot/MongoDB), `frontend/` (React/Vite), `ml-service/` (FastAPI and checked-in model artifacts), `scripts/` (including API E2E helpers), `docker/`, and `docs/`. Local `mongo_data/` is also present.

No explicit `TODO`, `FIXME`, `XXX`, or `NotImplementedError` markers were found in the inspected backend, frontend, or ML runtime source. The validated patient-facing flows use backend API data rather than mock records; synthetic fixtures and demo accounts remain in the development initializer and helper scripts. Seeded demo credentials are present in `backend/src/main/java/com/healthtwinai/service/DataInitializerService.java`, the root README, and scripts, but are not repeated here.

The following core capabilities are implemented and covered by the preceding validation entries in this report:

- Patient registration/login, JWT authentication, account disable handling, and Patient/Doctor/Admin authorization boundaries.
- Patient profile and observation workflows, MongoDB persistence, historical readings, timestamp/freshness checks, and synchronization of the latest accepted measurements into the Digital Twin state.
- Configured threshold-based alerts, persistence, review flows, prediction history, and role-restricted patient access.
- Diabetes and heart-disease inference through the Spring Boot-to-FastAPI integration, using loaded model artifacts; validation, service-unavailable handling, and patient-facing result/error behavior were exercised.
- React dashboards and stale-reading/ML-unavailable states. The most recent recorded browser checks cover patient, assigned Doctor, Admin, and cross-role denial workflows.

Read-only live probes during this audit returned HTTP 200 from `http://127.0.0.1:8080/health`, `http://127.0.0.1:8080/api-docs`, `http://127.0.0.1:8001/health`, and `http://127.0.0.1:5173/`. The backend health response reported `status=UP` and `mlService=UP`. This confirms endpoint availability only; `HealthController` checks FastAPI but does not check MongoDB, so `/health` is not proof of database readiness.

### Partial features and known limitations

- The Digital Twin is a latest-state summary updated from manually submitted observations and predictions. The project does not implement continuous sensor ingestion, a streaming/push channel, or a physiological simulation. Monitoring is therefore not continuous real-time monitoring.
- Alerts are generated from configured thresholds and displayed in the application. No external SMS, email, or push-notification integration was found.
- Model outputs are exploratory estimates, not diagnoses. `ml-service/README.md` explicitly says probabilities are uncalibrated and the checked-in artifacts have not been retrained using the updated cross-validation selection process. However, the root README and `docs/testing/test_execution_report.md` describe scores as calibrated. Correct these claims before submission; do not present benchmark results as independently validated clinical performance.
- Admin role promotion can create a Doctor profile containing basic identity fields without license/specialty details; demotion does not remove an existing role-specific profile. Role authorization passed, but Doctor onboarding/profile lifecycle needs a defined administrative process.
- The frontend stores JWTs in `localStorage`, and `AuthContext` suppresses `/auth/me` errors with an empty catch. This is a browser-token/XSS exposure concern and can obscure session-revalidation failures.

### Deployment, privacy, and setup findings

| Priority | Finding | Evidence and recommended action |
|---|---|---|
| HIGH | Local MongoDB files could be included in a submission | `mongo_data/` contains 25 database files recursively (16 at the directory root and 9 nested), including WiredTiger collections and a lock file, and `.gitignore` did not previously exclude it. Database contents were not inspected. Do not package or share this directory; exclude it from the submission and verify the submitted archive contains no database files. |
| HIGH | Clean Docker build is not reproducible from source alone | `backend/Dockerfile` copies `target/healthtwin-backend-1.0.0-SNAPSHOT.jar`, but `target/` is ignored and the Dockerfile has no Maven build stage. A clean checkout will not have the required JAR unless it is built first. Docker daemon was unavailable, so an image build could not be executed; status: **BLOCKED**. Add a reproducible build stage or explicitly document/build the artifact before Compose. |
| HIGH | Compose is not production-hardened | Backend and frontend ports are published without loopback binding, TLS is not configured, and Compose has no service health checks/readiness conditions. Do not expose this setup to untrusted networks or use real patient information; deploy behind TLS and restrict network access before any public deployment. |
| MEDIUM | Documentation and API contract are stale/inconsistent | Root README claims React 18/Router 6, while `frontend/package.json` specifies React 19.3.1/Router 7.18.6/Vite 8.3.6. Test counts differ across README/docs and current test files. The API spec claims public Doctor registration, while the backend rejects self-registration for Doctor roles, and it omits current Admin/Doctor operations. Update docs from the actual source and current test run. |
| MEDIUM | Demo/test helpers are not clean-run safe | `scripts/seed_demo_data.py` attempts public registration for privileged roles, contrary to current provisioning rules. E2E scripts create persistent synthetic records and have no automatic cleanup. Use only an isolated database, make helper failures explicit, and document/reset fixtures through supported APIs. Demo credentials are embedded in development/demo material; do not reuse or publish them as production credentials. |
| MEDIUM | Automated UI coverage is narrow | Source contains 57 backend `@Test` declarations, 12 ML pytest functions, and 4 frontend Node tests. The recorded backend result is 57/57 and frontend result is 4/4; browser workflows were also recorded manually. The four frontend tests are utility/reliability tests, not component-render coverage. `docs/testing/test_execution_report.md` lists older counts (backend 7, ML 6). Mermaid architecture/ER diagrams exist, but no CI workflow or saved browser screenshots/traces were found. |
| LOW | First-run instructions are inconsistent | Root README asks users to retrain models before launching, while the ML README supports starting from the checked-in artifacts. Root, module, and Compose startup guidance should be consolidated; `.env.example` exists, but no root `.env` was present during this audit. |

### Test and verification status

- **PASS (historical, recorded above)**: backend 57/57 and frontend 4/4 automated tests; role and patient regressions; browser patient/Doctor/Admin workflows; MongoDB and FastAPI failure/recovery checks; stale-vitals and ML-offline UI checks.
- **PASS (this audit, availability only)**: HTTP 200 for backend health, API docs, FastAPI health, and Vite root page.
- **BLOCKED (this audit)**: Docker image/Compose clean-start verification, because the Docker daemon is unavailable.
- **NOT RUN (this audit)**: Automated test suites were not rerun during this inspection-only review. No `backend/target/surefire-reports/` artifacts were present, so historical test counts are evidenced by the prior entries in this report rather than preserved raw Surefire output. No current live MongoDB readiness conclusion is inferred from `/health`.

### Prioritized remaining work

1. **Before submission**: exclude `mongo_data/` and any generated/runtime data from the package; verify the final archive contents.
2. **Before claiming clean deployment**: fix the backend image build path and validate `docker compose up --build` on a Docker-enabled clean environment.
3. **Before any network deployment**: add TLS/reverse-proxy and network restrictions; review browser token storage and session error handling; add readiness checks for MongoDB and FastAPI.
4. **Before presentation**: reconcile README/API/test documentation with source, remove calibrated-probability claims, clearly label synthetic/demo accounts, and update test results from a fresh run.
5. **For completeness**: define Doctor credential/profile provisioning; consider component-level UI tests and saved, non-sensitive screenshots or a demonstration recording.

**Files modified for this final audit**: `runtime-validation-report.md` only. No production code, dependencies, configuration, services, or database records were changed.

## Submission-Safety Audit and Remediation

**Checked**: 2026-11-27  
**Scope**: Ignore rules, Git availability, local database/configuration artifacts, demo credential handling, and safe ZIP packaging. No services were stopped, no database contents were read or changed, and no credentials were copied into this report.

### Findings

- The workspace does not contain a `.git` directory; `git rev-parse`/status cannot identify the repository or index. Consequently, whether any `mongo_data/` files are tracked is **UNKNOWN/BLOCKED**. No Git removal operation was attempted.
- Twenty-five local database files were present under `mongo_data/` recursively (16 at its root and 9 in nested directories; WiredTiger data/index files, catalog/size metadata, and lock files). Their contents were not inspected, moved, or deleted.
- Before this remediation, `.gitignore` did not exclude `mongo_data/`, database dumps, private key/certificate files, or all `.env.*` variants. It already excluded common build outputs, logs, ZIPs, and dependency caches.
- No existing submission-ZIP script/workflow was found. A new packaging script now creates an archive while excluding local MongoDB data, `.env` files except the blank `.env.example` template, logs, database dump/storage formats, private keys/certificates, build outputs, caches, dependency folders, editor settings, and existing ZIPs. The script refuses to overwrite an existing archive and verifies its entries before reporting success.
- A root `.env` file was not present. `.env.example` is present and the password/secret fields are blank. `application.properties` obtains JWT and one-time bootstrap credentials from environment variables; `docker-compose.yml` also uses environment-variable references. Its MongoDB URI has a local development fallback, not an embedded credential.
- Fixed demonstration account passwords are embedded in `backend/src/main/java/com/healthtwinai/service/DataInitializerService.java` and documented in the root `README.md`; demo account material is also present in `scripts/seed_demo_data.py` and `scripts/verify_all_workflows.py`. Values are intentionally omitted here. The initializer is profile-gated to `dev`, `demo`, or `admin-bootstrap` and returns when `prod` is active. The separate one-time admin bootstrap uses environment variables and validates the password length.
- The current academic walkthrough uses the seeded demonstration identities. Keep those fixtures restricted to an isolated local `dev`/`demo` database. For public distribution, replace fixed reusable demo passwords with per-run credentials supplied out-of-band or generated locally; remove credentials from public documentation; use the existing one-time environment-based admin bootstrap; and never activate demo seeding in production. This source/documentation remediation was outside the permitted change scope. The ZIP script warns that it does **not** redact credential literals from source or documentation.
- No standalone log files or database dump archives were found outside `mongo_data/`. Generated dependencies/caches may exist locally; the ZIP workflow excludes them. No existing submission ZIP was overwritten or replaced.

### Git tracking and manual action

| Item | Status | Action |
|---|---|---|
| Exact tracked files under `mongo_data/` | **BLOCKED / UNKNOWN** | There is no Git metadata in this workspace, so an exact tracked-file list cannot be truthfully reported. The 25 local database files remain untouched. |
| Possible tracked database files in the actual Git checkout | **Manual verification required** | In the real checkout, inspect `git ls-files --stage -- mongo_data/`. If it lists files, after approval remove only the index entries with `git rm --cached -r -- mongo_data/`; this preserves the local working-tree database. This command was not run here. |
| Public demo credentials in source/docs | **REMAINING RISK** | The source and README remain unchanged under the requested scope. Review and rotate/redesign these before publishing a public source ZIP. |

### Files changed

- `.gitignore` — excludes `mongo_data/`, database storage/dump formats, non-template environment files, local/secret application overrides, SSH keys, and private key/certificate files while retaining `.env.example`.
- `scripts/create_submission_zip.ps1` — adds a verified, non-overwriting submission ZIP workflow with explicit local-data, secret-file, and generated-output exclusions.
- `runtime-validation-report.md` — records this audit and its limitations.

### Verification results

- **PASS** — Ignore rules were tested in a disposable temporary Git repository: 13 database, environment, log, archive, key, local configuration, and cache path patterns were ignored; `.env.example` remained includable. The temporary repository was removed; the project Git state was untouched.
- **PASS** — The packaging script created a temporary verification ZIP with 172 entries. Inspection found zero `mongo_data/` entries, zero `.env` secrets, zero logs, and zero generated build/cache directories; the blank `.env.example` was retained. The script's own archive verification also passed.
- **PASS** — An existing temporary output file was refused and remained byte-for-byte unchanged; no archive overwrite occurred.
- **PASS** — The temporary verification ZIP was removed after inspection. The local `mongo_data/` contents were not modified.
- **BLOCKED** — Actual Git tracking status cannot be checked without `.git` metadata. No `git rm`, commit, or push was performed.
- **REMAINING RISK** — The tested ZIP exclusions protect local files and generated artifacts, but the archive still contains application source/documentation with fixed profile-gated demo credentials. The script explicitly warns about this; it does not claim to sanitize source text.

**Files modified for this safety audit**: `.gitignore`, `scripts/create_submission_zip.ps1`, and `runtime-validation-report.md`. No database files, application source/authentication behavior, services, or Git index entries were changed.

## Demo Credential Security Remediation — 2026-11-27

**Status: PASS for source/documentation remediation and targeted automated tests. Live verification of the currently running application is BLOCKED because its Spring Boot process has not been restarted.**

### Findings and changes

- Replaced the fixed demo-account values in `DataInitializerService` with eight environment-provided values for the synthetic Admin, Doctor, and two Patient accounts. Seeding still runs only under the existing development/demo profiles and only for an empty user collection. Production suppression and the separate one-time admin-bootstrap path are unchanged.
- The initializer validates that all values are present before writing, email addresses are unique case-insensitively, passwords are distinct, and each password is at least 16 characters. Passwords continue to be BCrypt-hashed. Invalid/missing values fail explicitly without partial account writes.
- Updated initializer log labels to use the configured account email rather than the former fixed demo identity. Passwords are not logged.
- Added blank environment-variable templates and mappings in `.env.example`, `application.properties`, and Docker Compose.
- Removed fixed demo credentials from the root/backend READMEs and replaced API request examples with placeholders. The sample JWT is also now a non-usable placeholder.
- Updated `seed_demo_data.py` to verify the environment-provisioned roles through login instead of attempting public registration. Updated `verify_all_workflows.py` to read Doctor/Admin credentials from environment variables, generate a unique patient test password per run, and avoid printing response bodies or tokens.
- No MongoDB records were changed, and no services were stopped or restarted.

### Verification

- **PASS** — `mvn '-Dspring.classformat.ignore=true' '-Dtest=DataInitializerServiceTest,AuthServiceTest,DisabledAccountAuthenticationTest,JwtTokenProviderTest,SecurityAndControllerTest' test`: 34 tests passed, 0 failures/errors/skips. The Spring setting was needed because the local Java 25 compiler emits class-file major version 69, which the project’s existing classpath scanner cannot read by default.
- **PASS** — `python -m py_compile scripts\seed_demo_data.py scripts\verify_all_workflows.py`.
- **PASS** — Static scan found no fixed email/password values in the demo scripts’ credential payloads. The eight environment-variable names are present in the blank template, Spring configuration, and Docker Compose wiring.
- **BLOCKED** — Live Patient, Doctor, and Admin logins were not retested against the changed classes because that would require restarting the currently running backend. Existing database records/password hashes were not modified; the initializer skips a non-empty user collection.

### Remaining risks and setup

- For a fresh empty local/demo database, configure all eight `APP_DEMO_*` variables in an uncommitted `.env` before Docker Compose startup. For direct `mvn spring-boot:run`, export them in the process environment; Maven does not load `.env` automatically. Do not use demo seeding in production.
- Previously distributed copies of reusable demo credentials should be treated as known and rotated through the authorized account-management workflow. This remediation intentionally did not change database records or credentials for existing users.
- The current academic login workflow has not been live-verified against the new compiled code. Previously existing stored accounts remain untouched, but updated behavior requires an approved backend restart before live confirmation.

### Files changed for this remediation

- `.env.example`
- `docker-compose.yml`
- `backend/src/main/resources/application.properties`
- `backend/src/main/java/com/healthtwinai/service/DataInitializerService.java`
- `backend/src/test/java/com/healthtwinai/service/DataInitializerServiceTest.java`
- `README.md`
- `backend/README.md`
- `docs/api/api_specification.md`
- `scripts/seed_demo_data.py`
- `scripts/verify_all_workflows.py`
- `runtime-validation-report.md`
