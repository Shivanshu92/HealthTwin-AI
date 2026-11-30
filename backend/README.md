# HealthTwin AI - Backend Service

Spring Boot 3 RESTful API backend for the HealthTwin AI Digital Twin Patient Monitoring and Disease Prediction Platform.

## Architecture
- **Framework**: Spring Boot 3.3.5 (Java 21)
- **Security**: Spring Security 6 with stateless JWT authentication & RBAC (`ROLE_PATIENT`, `ROLE_DOCTOR`, `ROLE_ADMIN`)
- **Database**: Spring Data MongoDB (`mongodb://localhost:27017/healthtwin_db`)
- **API Documentation**: OpenAPI 3 / Swagger (`/swagger-ui.html`)
- **Port**: 8080

## Features
- Dynamic Patient Digital Twin state maintenance & BMI calculations
- Temporal health observations recording (BP, HR, SpO2, Blood Glucose, Temperature)
- Rule-based clinical threshold alert engine with severity ranking & doctor review
- Doctor-patient authorization boundary management
- Machine learning prediction bridge to Python FastAPI service
- System administration, user activation management, and audit logging
- Automatic demo account seeding

## Demo Account Provisioning

No default demo usernames or passwords are published here. The `dev` or `demo` profile seeds the synthetic Admin, Doctor, and Patient accounts only for an empty database when the eight `APP_DEMO_*` values documented in the root README are configured. Passwords must be unique and at least 16 characters. The production profile does not seed demo accounts; the separate one-time admin bootstrap remains environment-based.

## Build and Test
```bash
mvn clean test
```

## Running Backend
```bash
mvn spring-boot:run
```
