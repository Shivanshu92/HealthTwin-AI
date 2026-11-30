<!-- COVER -->
# CAPSTONE PROJECT REPORT

## ON

# HealthTwin AI: Digital Twin-Based Intelligent Patient Monitoring and Disease Prediction Platform

Submitted in partial fulfillment of the requirements for the award of the degree of

## BACHELOR OF TECHNOLOGY

Academic Session 2026-27

### By

**Shivanshu Yadav (CS-2341287)**

Under the guidance of **Dr. Pranav Shrivastava**

**SCHOOL OF COMPUTER SCIENCE AND ENGINEERING**  
**IILM UNIVERSITY, GREATER NOIDA**

Submission date: ____________________

<!-- SECTION_COVER -->

# CANDIDATE'S DECLARATION

I, **Shivanshu Yadav (CS-2341287)**, a student of the Bachelor of Technology in Computer Science and Engineering programme, declare that this individual capstone project report, entitled **"HealthTwin AI: Digital Twin-Based Intelligent Patient Monitoring and Disease Prediction Platform,"** describes work carried out under the guidance of **Dr. Pranav Shrivastava** at the School of Computer Science and Engineering, IILM University, Greater Noida.

I declare that the work presented here is my own and has not been submitted, in whole or in part, for the award of another degree. I have identified external sources used in the report and have distinguished verified project evidence from limitations and unverified claims. This declaration is pending my signature.

Student signature: ______________________________

Date: ____________________

<!-- PAGEBREAK -->

# CERTIFICATE

**DRAFT - PENDING AUTHORIZED COMPLETION AND SIGNATURES**

This is to certify that the project report entitled **"HealthTwin AI: Digital Twin-Based Intelligent Patient Monitoring and Disease Prediction Platform,"** submitted by **Shivanshu Yadav (CS-2341287)** in partial fulfillment of the requirements for the degree of Bachelor of Technology in the School of Computer Science and Engineering, IILM University, Greater Noida, is the candidate's individual capstone work carried out under the guidance of **Dr. Pranav Shrivastava**.

The certificate wording and project details are presented for institutional review. This page is not evidence of approval; the authorized signatories must verify and complete it.

| Required signatory | Name / designation | Signature | Date |
|---|---|---|---|
| Project Guide | Dr. Pranav Shrivastava | ____________________ | __________ |
| Discipline Lead / PL | ____________________ | ____________________ | __________ |
| Project Coordinator | ____________________ | ____________________ | __________ |

<!-- PAGEBREAK -->

# ACKNOWLEDGEMENT

I express my sincere gratitude to IILM University and the School of Computer Science and Engineering for the academic environment and resources that supported this individual capstone project. I am especially grateful to my Project Guide, **Dr. Pranav Shrivastava**, for his guidance and feedback during the development of HealthTwin AI.

I also acknowledge the support of the CSE faculty, the Discipline Lead, and the Project Coordinator. Finally, I thank my family for their encouragement throughout my studies. Any errors or limitations in this report remain my responsibility.

**Shivanshu Yadav**  
CS-2341287

<!-- PAGEBREAK -->

# ABSTRACT

HealthTwin AI is a web-based healthcare decision-support prototype that combines patient health-record management, a software-based digital twin, rule-based alerts, and machine-learning risk estimation. The project addresses the practical separation between patient-entered observations, longitudinal health context, risk-model output, and role-specific review workflows. It is not a clinical device and does not provide a diagnosis.

The application is implemented as a React and Vite frontend, a Java 21 Spring Boot REST backend, a Python FastAPI inference service, and a MongoDB document database. Stateless JWT authentication and server-side authorization support Patient, Doctor, and Administrator roles. Patients can manage their health profile, record observations, review monitoring history and alerts, and request diabetes or heart-disease risk estimates. The backend validates and stores observations, evaluates configured alert rules, updates the latest digital-twin state, and forwards prediction requests to the ML service. The inference service loads existing scikit-learn pipelines and returns model-estimated risk values with feature-contribution explanations. Prediction records and latest risk indicators are stored with the digital-twin record.

The twin is a software representation derived from profile information, manually entered observations, alert state, and prediction history. The inspected implementation does not integrate physical sensors, medical devices, or a continuous real-time data feed. Recorded model metrics are retained in the repository as exploratory benchmark evidence; they have not been independently reproduced for this report, and the checked-in model artifacts have not been retrained using the current cross-validation selection procedure.

The verified project test summary reports 64 backend tests, 5 frontend tests, and 12 ML-service tests passing, for 81 automated tests in total. The frontend production build and Docker Compose configuration validation also passed. The reported demonstration deployment returned HTTP 200 from the backend health endpoint and frontend, with the backend reporting the ML service as available. These engineering results do not establish clinical validity, safety, fairness, regulatory compliance, or medical accuracy. Further external validation, data-governance review, and clinical oversight would be required before any healthcare use beyond a controlled academic demonstration.

**Keywords:** digital twin, patient monitoring, disease-risk estimation, machine learning, Spring Boot, React, FastAPI, MongoDB, JWT

<!-- PAGEBREAK -->

# LIST OF TABLES

The page numbers below match the finalized Word and PDF pagination. The PDF has 37 physical pages; front matter uses lower-case Roman numerals and the main text starts at Arabic page 1.

| Table | Title | Page |
|---|---|---|
| 1.1 | Project roles and principal use | 2 |
| 2.1 | Literature and project relevance | 5 |
| 2.2 | Comparison of representative approaches | 6 |
| 3.1 | Principal MongoDB document collections | 10 |
| 3.2 | Functional requirements | 11 |
| 3.3 | Non-functional requirements and evidence | 11 |
| 3.4 | Technology stack | 13 |
| 3.5 | API families and responsibilities | 15 |
| 4.1 | Recorded model-artifact metrics | 17 |
| 4.2 | Verified automated tests | 18 |
| 4.3 | Demonstration and build evidence | 18 |
| 4.4 | Development challenges and recorded resolutions | 20 |
| 4.5 | Outstanding warnings and evidence limitations | 20 |
| B.1 | Implementation source traceability | 26 |
| C.1 | Submission-readiness checklist | 26 |

<!-- PAGEBREAK -->

# LIST OF FIGURES

The page numbers below match the finalized Word and PDF pagination.

| Figure | Title | Page |
|---|---|---|
| 3.1 | HealthTwin AI component architecture | 8 |
| 3.2 | Observation, alert, and digital-twin update flow | 9 |
| 3.3 | Disease-risk prediction and persistence flow | 9 |
| 3.4 | Role-oriented use-case overview | 10 |

<!-- PAGEBREAK -->

# LIST OF ABBREVIATIONS

| Abbreviation | Full form | Use in this report |
|---|---|---|
| API | Application Programming Interface | Service communication boundary |
| AUC | Area Under the Curve | Stored model evaluation statistic |
| CORS | Cross-Origin Resource Sharing | Browser-origin access configuration |
| CRUD | Create, Read, Update, Delete | Data-management operations |
| DFD | Data Flow Diagram | Representation of information movement |
| HTTP | Hypertext Transfer Protocol | Web request and response protocol |
| IETF | Internet Engineering Task Force | Standards organization for RFC 7519 |
| JWT | JSON Web Token | Stateless bearer-token authentication |
| ML | Machine Learning | Model-based inference functionality |
| MongoDB | MongoDB document database | Persistent storage layer |
| NIDDK | National Institute of Diabetes and Digestive and Kidney Diseases | Dataset attribution stated by project documentation |
| REST | Representational State Transfer | HTTP service integration style |
| SCSE | School of Computer Science and Engineering | Academic school |
| SHAP | SHapley Additive exPlanations | Feature-contribution method used by the inference service |
| SPA | Single-Page Application | React frontend delivery model |
| UCI | University of California, Irvine | Repository of the Cleveland Heart Disease dataset |

<!-- PAGEBREAK -->

# TABLE OF CONTENTS

The Word table of contents and PDF page references were updated and verified against the final pagination. Clickable hyperlink behavior was not separately tested.

<!-- WORD_TOC_START -->
- [CHAPTER 1: INTRODUCTION](#chapter-1-introduction)
  - [1.1 Introduction and Background](#11-introduction-and-background)
  - [1.2 Problem Statement](#12-problem-statement)
  - [1.3 Scope of the Project](#13-scope-of-the-project)
  - [1.4 Research Hypothesis](#14-research-hypothesis)
  - [1.5 Objectives](#15-objectives)
  - [1.6 Organization of the Report](#16-organization-of-the-report)
- [CHAPTER 2: LITERATURE REVIEW](#chapter-2-literature-review)
  - [2.1 Background](#21-background)
  - [2.2 Review of Relevant Literature / Related Work](#22-review-of-relevant-literature--related-work)
  - [2.3 Comparative Analysis of Existing Approaches](#23-comparative-analysis-of-existing-approaches)
  - [2.4 Research Gap](#24-research-gap)
  - [2.5 Summary of Literature Review](#25-summary-of-literature-review)
- [CHAPTER 3: METHODOLOGY](#chapter-3-methodology)
  - [3.1 Proposed Methodology](#31-proposed-methodology)
  - [3.2 System Architecture / Design](#32-system-architecture--design)
  - [3.3 Materials, Dataset, or Resources](#33-materials-dataset-or-resources)
  - [3.4 Tools and Technologies](#34-tools-and-technologies)
  - [3.5 Implementation / Experimental Setup](#35-implementation--experimental-setup)
  - [3.6 Summary of Methodology](#36-summary-of-methodology)
- [CHAPTER 4: RESULTS AND DISCUSSION](#chapter-4-results-and-discussion)
  - [4.1 Implementation Outcomes](#41-implementation-outcomes)
  - [4.2 Experimental Results](#42-experimental-results)
  - [4.3 Performance Evaluation](#43-performance-evaluation)
  - [4.4 Comparative Analysis](#44-comparative-analysis)
  - [4.5 Discussion of Results](#45-discussion-of-results)
  - [4.6 Summary of Results and Discussion](#46-summary-of-results-and-discussion)
- [CHAPTER 5: CONCLUSION AND RECOMMENDATIONS](#chapter-5-conclusion-and-recommendations)
  - [5.1 Conclusion](#51-conclusion)
  - [5.2 Project Contributions](#52-project-contributions)
  - [5.3 Limitations](#53-limitations)
  - [5.4 Future Scope and Recommendations](#54-future-scope-and-recommendations)
- [3. REFERENCES AND APPENDICES](#3-references-and-appendices)
<!-- WORD_TOC_END -->

<!-- SECTION_MAIN -->

# CHAPTER 1: INTRODUCTION

## 1.1 Introduction and Background

Digital health systems increasingly connect data capture, application services, and analytical components. The World Health Organization's digital-health strategy emphasizes that technology initiatives require coordinated organizational, human, and technical resources rather than isolated software features [3]. In parallel, digital-twin literature describes a digital representation connected to a real-world entity through data and models, while identifying interoperability, data quality, validation, and governance as continuing challenges [1], [2].

HealthTwin AI applies these ideas to a bounded academic prototype. It maintains a digital record of a patient's profile and latest known state, collects health observations, applies configured alert rules, and records outputs from two machine-learning risk-estimation pipelines. A React interface presents information according to the user's role. A Spring Boot API mediates authentication, authorization, validation, persistence, alert evaluation, and communication with the model service.

The term *digital twin* in this report means a software-maintained patient representation, not a physical replica. The twin is updated from user-entered data and service outputs; no physical sensor, bedside monitor, wearable, or hospital information system is connected in the inspected implementation. It therefore does not provide continuous telemetry or a clinically validated simulation of physiology.

## 1.2 Problem Statement

Patient-monitoring information can be difficult to interpret when profile details, manually recorded measurements, historical observations, risk estimates, and alert review are separated across screens or tools. A software prototype can demonstrate how these data types and user roles may be brought together, but it must preserve record ownership and clearly distinguish informational model output from medical judgement.

The project problem is to design and implement a multi-role application that:

1. captures and persists patient-provided health observations;
2. maintains a current-state digital representation while retaining historical data;
3. evaluates configured rules and presents alert information;
4. provides diabetes and heart-disease risk estimates through separate ML pipelines; and
5. enforces role-aware access for Patients, Doctors, and Administrators.

The system is an academic decision-support prototype. It does not claim that its estimates improve clinical outcomes or replace professional assessment.

## 1.3 Scope of the Project

The implemented scope includes a browser SPA, a Spring Boot REST API, a FastAPI inference service, MongoDB persistence, role-aware workflows, and Docker Compose deployment configurations. The Patient role can access their profile, digital twin, observations, predictions, and alerts. The Doctor role can view assigned-patient monitoring information and review appropriate alerts. The Administrator role can manage user/role and assignment operations, view administrative statistics, and access audit-log functions. The security configuration intentionally permits both Doctor and Administrator roles on `/api/doctor/**`; administrative access is not equivalent to patient ownership and does not remove record-level access checks.

| Role | Principal use |
|---|---|
| Patient | Manage own profile, enter observations, review own twin and history, request supported risk estimates, and view alerts |
| Doctor | View assigned patients and monitoring information; perform permitted alert-review actions |
| Administrator | Manage accounts and assignments, view system statistics and audit records, and access explicitly permitted administrative routes |

**Table 1.1. Project roles and principal use.**

The scope excludes physical hardware, sensor integration, automated clinical triage, treatment recommendations, electronic health-record interoperability, continuous monitoring, production clinical operations, and independent clinical validation. No real-time hospital feed is represented.

## 1.4 Research Hypothesis

No clinical or statistical research hypothesis was tested. The work is an engineering capstone, not a clinical study. A design proposition motivated the implementation: *a role-aware application that combines observation history, a software-maintained patient state, configured alerts, and risk-estimation outputs can make these prototype data flows available in one interface.* This proposition was assessed through software implementation, automated tests, and recorded workflow checks, not through a controlled healthcare study or measured clinical outcomes.

## 1.5 Objectives

The project objectives were to:

1. build a role-aware web interface for Patient, Doctor, and Administrator workflows;
2. implement Spring Boot APIs with stateless JWT authentication and server-side authorization;
3. store users, patient profiles, observations, twins, predictions, alerts, and audit records in MongoDB;
4. maintain a software digital twin using profile attributes, the newest eligible observation, alert state, and the latest prediction indicators;
5. integrate the backend with FastAPI for diabetes and heart-disease risk estimates;
6. provide historical observation and prediction views and feature-contribution output;
7. package the system services using Docker and Compose; and
8. verify software behavior with component-level automated tests and bounded demonstration checks.

## 1.6 Organization of the Report

Chapter 1 introduces the problem, scope, and objectives. Chapter 2 summarizes digital-twin, digital-health, ML, and safe-AI literature relevant to the prototype. Chapter 3 documents the architecture, data, requirements, implementation, and experiment setup. Chapter 4 presents source-backed outcomes, recorded model metrics, software test results, runtime evidence, and limitations. Chapter 5 summarizes contributions and future work. The final section contains references and supporting appendices, including an explicit placeholder for the university-required research-paper submission proof.

<!-- PAGEBREAK -->

# CHAPTER 2: LITERATURE REVIEW

## 2.1 Background

Digital-twin systems are commonly described through a digital representation, a real entity or process, and a connection that synchronizes information between them. Jones et al. review digital-twin definitions and identify variation in what authors consider a twin, which makes the label dependent on the actual data connection and model capabilities [1]. Fuller et al. discuss enabling technologies and open challenges, including integration, data management, security, and validation [2]. These findings caution against calling every dashboard a fully realized twin.

HealthTwin AI uses the term in a deliberately limited sense. The software maintains a stateful patient representation that combines selected profile fields, the latest eligible observation, counts and status derived from alert records, and latest disease-risk indicators. It does not include a mechanistic physiological simulator, sensor synchronization, or a physical counterpart. The implementation is therefore best described as a software-based digital-twin prototype.

Digital-health and remote-monitoring platforms depend on more than data collection: access, interoperability, responsible governance, data quality, and professional interpretation shape whether a system can be used safely [3]. WHO guidance on AI for health emphasizes human rights, accountability, inclusiveness, and governance [4]. These principles are relevant because model scores about health can be misunderstood as diagnoses if their provenance, limitations, and intended use are not explicit.

## 2.2 Review of Relevant Literature / Related Work

**Digital twins.** The review by Jones et al. provides a useful conceptual foundation for distinguishing a data-linked representation from a static record [1]. Fuller et al. describe technologies and challenges that inform system decomposition and integration design [2]. HealthTwin AI follows a service-based design, but its twin remains limited to the data fields and update rules implemented in the backend.

**Digital health and remote monitoring.** WHO's global strategy frames digital health as a coordinated capability that should support health and well-being while remaining grounded in institutional and human context [3]. The project implements a manual observation workflow and history view. It should not be equated with an IoT or telemedicine platform: the inspected source has no device ingestion or continuous monitoring channel.

**Machine learning in health.** Scikit-learn provides standardized pipelines and estimators for the supervised classification workflows used by the project [5]. The ML service loads serialized pipelines, validates request schemas, returns estimates and feature contributions, and reports model metadata. The two benchmark tasks use the Pima Indians Diabetes dataset attribution and the UCI Cleveland Heart Disease dataset identified by project documentation [6], [7]. Small historical benchmark datasets are suitable for demonstrating an engineering pipeline, but they do not establish clinical transportability to a current population or care setting.

**Explainability and responsible use.** The project returns feature-contribution output alongside model results. Such explanations can help expose which model inputs influenced an output, but an explanation does not prove that the underlying prediction is correct or clinically appropriate. WHO's guidance stresses governance and accountability for AI in health [4]. The project therefore presents explanations as informational rather than as evidence of clinical justification.

**Authentication and API security.** The backend uses bearer JWTs for stateless authentication. RFC 7519 defines the compact token format and claims representation [8]. HealthTwin AI adds application-level role checks and record-level ownership/assignment checks in Spring Security and service/controller logic. A signed token is not itself a complete authorization policy; server-side resource checks remain necessary.

## 2.3 Comparative Analysis of Existing Approaches

| Source | Main topic | Relevance to HealthTwin AI |
|---|---|---|
| Jones et al. [1] | Digital-twin definitions and literature review | Grounds the distinction between a data-linked representation and a static record |
| Fuller et al. [2] | Digital-twin technologies and open challenges | Informs discussion of integration, data quality, security, and validation |
| WHO [3], [4] | Digital-health strategy and AI governance | Supports institutional context, human oversight, accountability, and responsible use |
| Pedregosa et al. [5]; UCI / Detrano [6], [7] | ML toolkit and heart-disease benchmark resource | Provides traceable context for pipeline technology and dataset |

**Table 2.1. Literature and project relevance.**

The comparison in Table 2.2 is conceptual. It does not represent a benchmark experiment against other products.

| Approach | Typical capability | Limitation addressed by HealthTwin AI | Boundary of this project |
|---|---|---|---|
| Paper or isolated manual records | Human-entered measurements and notes | Presents observations, history, alerts, and risk records within one role-aware application | No claim that this replaces a clinical record or workflow |
| Single-purpose classifier | Predicts one target from a feature vector | Integrates two model endpoints with backend persistence and patient context | No clinical external validation or calibration evidence |
| Remote-monitoring platform | May ingest measurements from devices and services | Demonstrates timestamped observations and a current-state view | No sensor, wearable, or continuous feed is implemented |
| Digital-twin platform | May synchronize a model with a physical system and support simulation | Maintains a patient software representation from recorded data | No physical twin, mechanistic simulation, or real-time synchronization |
| HealthTwin AI prototype | Combines accounts, observations, twin state, alerts, and two risk-estimation workflows | Demonstrates full-stack integration and role-specific views | Academic prototype; operational and clinical readiness are not established |

**Table 2.2. Comparison of representative approaches.**

## 2.4 Research Gap

The source literature and standards describe broad digital-twin and digital-health capabilities, while HealthTwin AI demonstrates a focused integration of application services. The project does not close a clinical research gap. Its engineering gap is narrower: to demonstrate a traceable flow from manually entered measurements through server-side validation, persistence, configured alerting, an updated software twin, and optional ML risk estimation in a single role-aware application.

Several evidence gaps remain. The project does not provide prospective or external validation, calibration testing, subgroup fairness analysis, clinical workflow evaluation, quantified availability or latency targets, or medical-device integration. The reported benchmark values come from checked-in evaluation artifacts and are explicitly exploratory, not independently reproduced for this report.

## 2.5 Summary of Literature Review

Literature supports careful integration of data, models, and governance, but also highlights that the digital-twin label and healthcare AI claims require precise boundaries. HealthTwin AI implements a software representation and model-assisted information flow, not a physical twin or clinical decision authority. Its most defensible contribution is the integration of role-aware web workflows with observation history, rules, persistence, and packaged ML inference, accompanied by explicit limitations.

<!-- PAGEBREAK -->

# CHAPTER 3: METHODOLOGY

## 3.1 Proposed Methodology

The project followed an incremental, service-oriented implementation method:

1. **Define user roles and resources.** Identify Patient, Doctor, and Administrator workflows and the records each role may access.
2. **Implement identity and access control.** Use stateless JWT authentication, Spring Security route rules, method-level checks, and resource ownership or assignment validation.
3. **Record and validate observations.** Accept timestamped measurements through the backend, validate combinations and ordering, persist the observation, evaluate alert rules for eligible new readings, and synchronize the twin.
4. **Build the patient representation.** Derive the latest displayed state from profile information, eligible observations, active alerts, and stored risk indicators.
5. **Integrate inference.** Send validated model inputs from Spring Boot to FastAPI; receive predictions and contribution metadata; persist the result and update the twin's latest-risk fields.
6. **Present role-specific views.** Use the React SPA to show dashboards, history, monitoring, alerts, and administration features.
7. **Package and verify.** Build and run the services using their Dockerfiles and Compose configurations; use existing automated test results and bounded HTTP/workflow checks as reported by the project owner.

This method demonstrates software behavior. It does not establish an efficacy or clinical-safety study.

## 3.2 System Architecture / Design

The system is divided into browser presentation, web delivery, application API, ML inference, and persistence layers. The frontend image builds the SPA with Node.js and serves the static output through Nginx. The backend uses Spring Boot and Spring Data MongoDB. Its prediction client calls the FastAPI service on the internal Compose network. MongoDB stores application documents in a named volume in the isolated demonstration stack.

![Figure 3.1. HealthTwin AI component architecture](assets/figure-3-1-architecture.png)

**Figure 3.1. HealthTwin AI component architecture.** The arrows describe application request and data movement; the figure does not imply a physical sensor connection.

### Data-flow diagrams

**Observation and twin update.** A Patient submits measurements through the React UI. The backend authenticates the request and applies input validation. A valid observation is saved in MongoDB. If its timestamp advances the latest state, configured alert rules are evaluated and the twin is updated; an out-of-order observation remains in history but does not replace the newer twin state.

![Figure 3.2. Observation, alert, and digital-twin update flow](assets/figure-3-2-observation-flow.png)

**Figure 3.2. Observation, alert, and digital-twin update flow.** The backend accepts manually entered observations; no device stream is shown because none is implemented.

**Prediction and persistence.** The patient prediction form sends feature values to the backend. Spring Boot associates the request with the authenticated patient, calls the appropriate FastAPI endpoint, and receives the model estimate and feature-contribution data. The backend stores a prediction record and updates the twin's relevant latest-risk fields before returning the result to the UI.

![Figure 3.3. Disease-risk prediction and persistence flow](assets/figure-3-3-prediction-flow.png)

**Figure 3.3. Disease-risk prediction and persistence flow.** Risk values are model estimates, not diagnoses; feature contributions do not constitute clinical explanation or validation.

### Use-case overview

The following figure summarizes the implemented role boundaries at a high level. Individual endpoint authorization remains controlled by Spring Security and server-side record checks.

![Figure 3.4. Role-oriented use-case overview](assets/figure-3-4-use-cases.png)

**Figure 3.4. Role-oriented use-case overview.** Administrators are intentionally authorized for `/api/doctor/**` by the existing configuration; record-level checks still apply.

### Database design

The MongoDB model uses separate document collections for user identity, Patient and Doctor profiles, health observations, digital twins, predictions, alerts, and audit logs. The data model is document-oriented; this report does not imply a relational schema or claim that a database migration was performed.

| Collection | Document role |
|---|---|
| `users` | Login identity, role, and enabled status |
| `patients` | Patient-specific profile and medical context |
| `doctors` | Doctor profile and assignment-related data |
| `health_observations` | Timestamped patient measurements and associated notes/symptoms |
| `digital_twins` | Current software representation, summary status, and latest risk indicators |
| `predictions` | Model output, feature metadata, contribution information, and creation time |
| `alerts` | Rule-generated alert category, severity, state, and review information |
| `audit_logs` | Recorded administrative or relevant audit events |

**Table 3.1. Principal MongoDB document collections.**

The service layer uses repositories to read and persist these documents. Observation history is ordered by recorded time. The twin tracks the latest eligible observation and counts observations and active alerts. The Compose demonstration configuration mounts MongoDB data to a named volume, separately from image build contexts. Credentials and JWT secrets are supplied through environment-variable references rather than hardcoded in the Compose file.

### Functional requirements

| ID | Functional requirement | Implemented behavior |
|---|---|---|
| FR-1 | Authenticate users | Registration and login APIs issue and validate JWT-based sessions |
| FR-2 | Enforce role-aware access | Patient, Doctor, and Administrator routes use server-side role rules |
| FR-3 | Maintain patient profiles | Patient profile endpoints support own-profile retrieval and updates |
| FR-4 | Record observations | Patients submit one or more supported measurements with timestamp and optional context |
| FR-5 | Preserve observation history | Backend persists observations and exposes ordered history |
| FR-6 | Maintain the digital twin | The latest eligible observation, profile attributes, alert counts, and risk indicators update a stored representation |
| FR-7 | Evaluate configured alerts | New eligible observations are evaluated for supported vital categories |
| FR-8 | Estimate diabetes risk | Backend calls the diabetes inference endpoint and stores the result |
| FR-9 | Estimate heart-disease risk | Backend calls the heart-disease inference endpoint and stores the result |
| FR-10 | Present model information | Model metadata is retrieved through the backend and displayed in the client |
| FR-11 | Support Doctor monitoring | Doctors can list and review authorized assigned-patient information |
| FR-12 | Support administration | Administrator endpoints expose user, role, assignment, statistics, and audit-log operations |

**Table 3.2. Functional requirements mapped to implemented behavior.**

### Non-functional requirements and evidence

| Quality attribute | Design or control | Evidence and limitation |
|---|---|---|
| Security | JWT filter, stateless Spring Security, BCrypt password encoding, role checks, record-level authorization | Automated tests and role workflow checks reported as passing; no external penetration assessment or compliance certification claimed |
| Data integrity | Input validation, timestamp ordering, persistence services, named MongoDB volume | Unit/integration and workflow checks reported; no production recovery objective tested |
| Maintainability | Separate frontend, backend, ML service, and data store | Source tree and Compose boundaries are present |
| Portability | Dockerfiles and Compose service definitions | Compose configuration validation and demonstration deployment reported; no production orchestration claim |
| Usability | Role-specific navigation, status labels, monitoring and history views | Patient, Doctor, and Admin workflows manually checked as reported; no formal usability study |
| Performance | No target or benchmark asserted | Throughput, p95 latency, concurrency, and load limits were not measured for this report |
| Safety | Informational disclaimer and non-clinical framing | Does not establish clinical safety or regulatory status |

**Table 3.3. Non-functional requirements and available evidence.**

## 3.3 Materials, Dataset, or Resources

### Model datasets

The repository documentation identifies the diabetes task as using the Pima Indians Diabetes dataset attributed there to NIDDK [9]. The dataset file contains 768 records and eight model features. The heart-disease task uses the Cleveland subset represented in the UCI Heart Disease dataset, which lists 303 instances and 13 features [6], [7]. The project README supplies these dataset descriptions; independent provenance, consent, and current population representativeness were not re-audited for this report.

The model inputs are not identical to the monitoring measurements collected by the application. The diabetes pipeline uses pregnancies, glucose, blood pressure, skin thickness, insulin, BMI, diabetes pedigree function, and age. The heart-disease pipeline uses 13 fields including age, sex, chest-pain category, resting blood pressure, cholesterol, fasting blood sugar, ECG category, maximum heart rate, exercise angina, ST depression, slope, vessel count, and thalassemia category. Values and schema constraints are handled by the ML service; output quality still depends on correct, comparable input data.

### Candidate models and preprocessing

The checked-in diabetes artifact is identified as Logistic Regression with balanced class weighting. Its pipeline uses median imputation and standard scaling. The heart-disease artifact is identified as a Random Forest with 120 estimators, using mean imputation and standard scaling. The training code compares Logistic Regression, Random Forest, and Gradient Boosting candidates using a stratified holdout split and five-fold stratified cross-validation. The training script now selects by cross-validation F1, while the repository README warns that the checked-in artifacts have not been retrained under this changed selection procedure. Accordingly, the stored metrics are historical artifact values and not newly reproduced selection results.

## 3.4 Tools and Technologies

| Layer | Technology | Version or configuration | Purpose |
|---|---|---|---|
| Frontend | React, JavaScript, Vite | React 19 and Vite 8 dependency ranges in `frontend/package.json` | Role-specific SPA, forms, charts, and API requests |
| Web server | Nginx | Alpine runtime image in `frontend/Dockerfile` | Serves compiled frontend assets and handles configured web routing |
| Backend | Java 21, Spring Boot, Spring Security | Spring Boot 3.3.5; compiler release 21 | REST endpoints, authentication, authorization, validation, business services |
| Token format | JWT | JJWT 0.12.6 | Stateless bearer-token authentication |
| ML API | Python, FastAPI, Pydantic | Python 3.12 Docker image; package constraints in `ml-service/requirements.txt` | Request validation, model information, health checks, prediction endpoints |
| ML toolkit | scikit-learn, pandas, NumPy, SHAP, joblib | Dependency ranges in `ml-service/requirements.txt` | Preprocessing, inference, model serialization, and feature contributions |
| Persistence | MongoDB | MongoDB 7.0 Compose image | Stores application documents |
| Containerization | Docker and Docker Compose | Separate normal/demo configurations | Service packaging and networked orchestration |
| Testing | JUnit 5 / Spring test, Node test runner, pytest | Existing project test configuration | Backend, frontend, and ML-service verification |

**Table 3.4. Technology stack and implementation purpose.**

## 3.5 Implementation / Experimental Setup

### Frontend

The React application exposes registration and login, a landing/about area, and role-specific Patient, Doctor, and Admin screens. Patient pages include dashboard, digital-twin, health-monitoring, alerts, and disease-prediction views. Shared components include vital cards, observation-status badges, risk gauges, feature-importance visualization, model information, and a clinical disclaimer banner. The API client supplies bearer-token requests and user-facing error messages.

Optional numeric prediction inputs are normalized by a helper that omits blank values and rejects non-finite numeric values. This prevents blank form fields from being serialized as invalid numeric content. The UI displays model output and history without treating a risk estimate as a diagnosis.

### Backend

The backend is organized around Spring MVC controllers, services, repositories, entities, and DTOs. The configured API includes authentication, patient, doctor, digital-twin, observation, prediction, alert, administrative, and health routes. Spring Data MongoDB repositories persist the associated documents. Spring's HTTP client connects the application backend to the ML service.

The observation service requires at least one measurement, validates paired systolic/diastolic values and their ordering, rejects timestamps more than five minutes in the future, and defaults unspecified observation source to manual. An observation that does not advance the newest timestamp is retained as out of order. Alert evaluation is applied to an advancing observation, and the twin is synchronized from the most recent eligible reading.

The twin stores profile metadata, current measurements, symptoms, BMI fields, latest-observation reference and time, observation and active-alert counts, derived status, and most recent diabetes and heart-disease risk fields. It is a persisted application view, not a physiological simulator.

### Machine-learning service

The FastAPI application exposes `/health`, `/model-info`, `/predict/diabetes`, and `/predict/heart-disease`. Pydantic request schemas validate feature values. The predictor loads serialized joblib model bundles and returns model identifiers, a risk estimate, risk category, and feature-contribution data. Health and model-information endpoints expose readiness and artifact metadata. The source documents that returned risk values are not calibrated and are not clinical diagnoses.

### Authentication and authorization

The backend uses stateless sessions, a JWT authentication filter, and BCrypt password encoding. Public routes include authentication registration/login and selected documentation/health endpoints. The configuration restricts `/api/admin/**` to the Administrator role and `/api/doctor/**` to Doctor or Administrator. Other protected API families require authentication, with controller/service-level ownership and assignment checks constraining access to patient records. Missing authentication is configured to return HTTP 401; authenticated requests lacking permission are expected to return HTTP 403. The project reports passing negative access checks, including Patient denial on Doctor/Admin operations and Doctor denial on Admin operations. Admin access to Doctor routes is an intentional configuration decision and is preserved.

These controls are application behavior, not proof of full healthcare security compliance. JWT key management, deployment hardening, data retention, audit review, legal basis, privacy impact assessment, and security testing require separate operational governance.

### API integration

| API family | Representative endpoint(s) | Responsibility |
|---|---|---|
| Authentication | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` | Account registration, login, and authenticated identity |
| Patient | `/api/patients/me` | Own patient profile |
| Doctor | `/api/doctor/me`, `/api/doctor/patients` | Doctor profile and authorized patient list |
| Observations | `POST /api/observations`, `GET /api/observations/me` | Submit and read patient observations |
| Digital twin | `/api/digital-twins/me` and authorized patient-specific routes | Read/update a patient software twin |
| Predictions | `/api/predictions/model-info`, `POST /api/predictions/diabetes`, `POST /api/predictions/heart-disease`, `/api/predictions/me` | Model metadata, inference requests, and stored history |
| Alerts | `/api/alerts/me`, patient-specific read, and `/review` | Patient alert listing and authorized review |
| Administration | `/api/admin/users`, `/patients`, `/doctors`, `/stats`, `/audit-logs`, `/assign` | Administrative listings, assignment, statistics, audit functions |
| ML service | `GET /health`, `GET /model-info`, `POST /predict/diabetes`, `POST /predict/heart-disease` | Model readiness, metadata, and inference |

**Table 3.5. API families and representative responsibilities.** Endpoint authorization is determined by the security configuration and resource checks; this summary is not a substitute for the API contract.

### Docker deployment

The backend Dockerfile has a multi-stage Java 21 build: a Maven/Temurin 21 builder packages the application, and a Temurin 21 JRE Alpine image runs the resulting JAR. The frontend image builds static assets with Node 20 and serves them using Nginx. The ML image uses Python 3.12. Compose wires the frontend, backend, inference service, and MongoDB. The isolated demo configuration uses a dedicated network and named MongoDB volume, health-checks the database, and injects secret values through environment-variable references. No secret values are included in this report.

Compose configuration validation and a four-container demonstration deployment were reported successful. The database container was reported healthy, the backend health endpoint returned HTTP 200 with backend and ML service available, and the frontend returned HTTP 200. This is deployment evidence for the reported configuration; it is not a production-readiness certification or a load test.

### Experimental and verification setup

Model figures in Chapter 4 are read from the existing evaluation artifact dated 26 November 2026 and described in `ml-service/README.md`. Automated test results are the previously verified project-owner summary dated 27 November 2026. Per instruction, this report did not rerun tests, start/stop services, make database requests, rebuild images, or regenerate model artifacts.

## 3.6 Summary of Methodology

The implementation separates user interaction, business rules and authorization, model inference, and persistence. Observations enter through the backend, which validates time/order and updates alerts and twin state. Prediction requests pass from Spring Boot to FastAPI and return to the backend for persistence. Docker Compose supplies the demonstration runtime. The resulting evidence supports software integration and behavior, not clinical or production readiness.

<!-- PAGEBREAK -->

# CHAPTER 4: RESULTS AND DISCUSSION

## 4.1 Implementation Outcomes

The implemented prototype contains:

- a React SPA with Patient, Doctor, and Administrator navigation;
- JWT-based authentication and server-side role and record-access controls;
- patient profile, observation history, and a persistent software twin;
- rule-generated warning/critical alert records and authorized alert-review routes;
- diabetes and heart-disease inference endpoints with model metadata and feature-contribution output;
- prediction history and latest-risk indicators in the twin;
- MongoDB persistence for application data and audit-related documents; and
- Dockerfiles and Compose definitions for the four-service demonstration.

The source-backed workflow does not include automatic sensor input or real-time physiological streaming. Patients or test users supply observations through the application; the backend applies timestamp-based rules before updating the current twin representation.

## 4.2 Experimental Results

The following are recorded metrics in the repository's existing `ml-service/models/evaluation_metrics.json` artifact, timestamped 26 November 2026. They are reported for traceability, not as results independently reproduced for this report.

| Task | Artifact model | Dataset size and features | Recorded ROC-AUC | Recorded F1 | Recorded recall | Additional recorded value |
|---|---|---|---:|---:|---:|---|
| Diabetes risk | Logistic Regression (balanced) | 768 records; 8 features | 0.8126 | 0.6496 | 0.7037 | Accuracy 0.7338; precision 0.6032 |
| Heart-disease risk | Random Forest (120 estimators) | 303 records; 13 features | 0.9145 | 0.8533 | 0.9697 | Accuracy 0.8197; precision 0.7619 |

**Table 4.1. Recorded model-artifact metrics.**

The README states that the checked-in artifact selection was originally based on held-out test F1 and that the current training script now selects candidates by cross-validation F1; the artifacts have not been retrained under the updated selection method. The available values therefore describe existing artifacts and should be treated as exploratory. A held-out score from this small benchmark is not an independent clinical estimate. The README also states that the returned risk values are not calibrated. No clinical sensitivity target, threshold utility, prospective result, confidence interval, or subgroup performance is claimed here.

## 4.3 Performance Evaluation

### Automated software tests

| Component | Tests passed | Failures | Errors | Skipped | Reported result |
|---|---:|---:|---:|---:|---|
| Spring Boot backend | 64 | 0 | 0 | 0 | Maven `BUILD SUCCESS` using JDK 21 |
| React frontend | 5 | 0 | 0 | 0 | Test suite passed |
| FastAPI ML service | 12 | 0 | 0 | 0 | pytest suite passed |
| **Total** | **81** | **0** | **0** | **0** | **Component-level automated tests** |

**Table 4.2. Verified automated test summary as of 27 November 2026.**

The 81 count is the sum of component test suites, not a count of end-to-end tests. The project owner also reported a successful frontend production build. These tests cover software behavior represented in the test suites; they do not establish clinical validity.

### Runtime and deployment checks

| Check | Reported outcome | Interpretation |
|---|---|---|
| Docker Compose configuration | PASS | Compose configuration validation succeeded |
| Demonstration containers | PASS | Four containers reported running; MongoDB reported healthy |
| Backend health | PASS | HTTP 200; backend status and ML-service status reported UP |
| Frontend endpoint | PASS | HTTP 200 |
| Patient, Doctor, and Admin workflows | PASS | Manual workflow checks were reported separately from automated tests |
| Frontend lint | 0 errors; 55 warnings | Warnings remain and should be reviewed |
| Frontend production bundle | Build succeeded; large-bundle warning | Build is successful, but bundle size should be optimized |
| ML-service tests | Deprecation warning observed | Test dependency deprecation remains a maintenance item |

**Table 4.3. Demonstration and build evidence reported by the project owner.**

No response-time, throughput, memory, or concurrent-user benchmark was provided for this report. Endpoint availability and container health are operational checks, not proof of scalability or service-level objectives.

## 4.4 Comparative Analysis

The project combines a broader software workflow than a standalone classifier: user roles, observations, twin state, alerts, prediction history, and deployment are connected through service boundaries. The test results indicate that the implemented code paths passed the reported component suites. There is no controlled comparison against a clinical platform, an external twin system, or alternative production model. Consequently, no claim of superior accuracy, lower latency, improved outcomes, or reduced workload is supported.

At the model level, the stored heart-disease artifact has higher recorded ROC-AUC and F1 than the stored diabetes artifact on their respective evaluation tasks. The datasets, features, class balance, and prediction targets differ, so the two rows are not directly comparable. Metrics are not a cross-disease ranking, and they do not imply that either model generalizes to a current patient population.

## 4.5 Discussion of Results

### Development challenges and resolutions

| Challenge | Cause and resolution reflected in project evidence | Verification and learning |
|---|---|---|
| Maven ran with JDK 25 while the project targets Java 21 | Java 25 emitted class-file major version 69 in stale compiled test artifacts, which the project's Spring test scanner could not read. The successful compatibility run used JDK 21 and the project retained Java release 21; no dependency downgrade or security behavior change was required. | The reported full backend run under JDK 21 passed 64 tests. Keep the build JVM aligned with the declared release and avoid reusing incompatible stale class outputs. |
| ML test imports depended on the service working directory | The FastAPI package is under `ml-service/app`; invoking its tests from the repository root can leave the package root outside the import path. The service's documented test command is run from its own directory. | The 12-test ML suite was reported passing. Execute test tooling from the module root or configure package discovery explicitly. |
| Mongo initialization and application-user setup | MongoDB initialization scripts run only for an empty data directory. The current initializer uses LF line endings and validates environment-supplied application-user fields before creating a least-privilege read/write user for the configured database. | Compose validation and the reported healthy demonstration database provide integration evidence. Existing non-empty volumes require a separate, non-destructive account/data procedure; initialization scripts are not migrations. |
| Blank optional numeric prediction fields | Empty UI strings were not valid numeric values for the FastAPI request schema. The frontend helper now omits blank optional numbers and rejects non-finite values. | The existing frontend test covers blank omission and `NaN`; the reported frontend suite passed. Input normalization should occur before JSON serialization. |
| Authentication status consistency and role regression coverage | Protected unauthenticated requests need a deliberate 401 response, while authenticated but unauthorized requests should remain 403. The approved Spring Security entry point and focused controller tests preserve this distinction and the intentional Admin-to-Doctor route rule. | The reported backend suite passed under JDK 21. Authorization behavior must be tested at the server, not inferred from hidden client navigation. |
| Docker build reproducibility | The backend Dockerfile now builds the JAR in a Java 21 Maven stage and uses a Java 21 runtime stage. Frontend and ML service images use their existing Node/Nginx and Python runtime patterns. | Compose validation and the running demonstration stack were reported successful. Configuration validation alone is not the same as a clean-room rebuild or production deployment. |

**Table 4.4. Development challenges and recorded resolutions.**

### Limitations and remaining evidence gaps

| Area | Limitation |
|---|---|
| Clinical validity | No prospective study, clinician adjudication, independent validation cohort, or clinical performance threshold is reported |
| Model reliability | Stored artifacts are not calibrated; artifacts have not been retrained after the training-selection change; no current independent reproduction was performed |
| Population and fairness | Dataset size and historical source limit representativeness; no subgroup analysis or fairness evaluation is reported |
| Digital twin | Software state is updated from entered records and predictions; there is no sensor/device integration or mechanistic physiological simulation |
| Monitoring | Observations are entered through application workflows; continuous real-time monitoring is not implemented |
| Privacy and regulatory readiness | No healthcare privacy certification, regulatory approval, formal privacy impact assessment, or production threat-model sign-off is claimed |
| Performance | No load, scalability, latency, or recovery objective measurements are provided |
| Test scope | Automated test counts are component-level; they do not replace independent security, clinical, accessibility, or usability testing |
| Operations | Compose and demo availability were checked, but production orchestration, disaster recovery, backups, and high availability were not established |

**Table 4.5. Outstanding warnings and evidence limitations.**

### Safe interpretation

The observed test and health-check results support that the packaged services and tested software paths operated in the reported demonstration environment. They do not prove model quality, safety under clinical conditions, proper treatment decisions, or compliance with healthcare regulation. All risk outputs should remain informational and be reviewed by qualified professionals in any real-world context. The service's disclaimer and the report's limitations are necessary safeguards, but disclaimers alone do not make a system clinically safe.

## 4.6 Summary of Results and Discussion

The project owner reports 81 passing automated tests across the backend, frontend, and ML service, a successful frontend build, valid Compose configuration, successful demonstration container checks, HTTP 200 responses for the backend health endpoint and frontend, and manual role-workflow verification. Existing model artifacts include benchmark metrics, but their provenance and selection caveats prevent clinical interpretation. Lint warnings, bundle size, an ML dependency deprecation, unmeasured performance, and outstanding clinical and operational validation remain open limitations.

<!-- PAGEBREAK -->

# CHAPTER 5: CONCLUSION AND RECOMMENDATIONS

## 5.1 Conclusion

HealthTwin AI demonstrates an integrated web application in which role-specific users can work with patient profiles, observations, alerts, a software-maintained patient representation, and two ML inference flows. The React frontend, Spring Boot backend, FastAPI service, MongoDB, and Docker Compose configuration provide the implemented technical foundation. The backend's timestamp-aware observation flow preserves historical data while updating the twin only from eligible newer observations. Prediction outputs are persisted and associated with the relevant patient representation.

The project meets its engineering objective of demonstrating full-stack integration and role-aware workflows in an academic prototype. It does not demonstrate a clinically valid diagnostic system, a hardware-connected digital twin, or production healthcare readiness. Test success is evidence of software behavior only.

## 5.2 Project Contributions

The individual project contributions are:

1. a multi-role web application connecting Patient, Doctor, and Administrator workflows;
2. server-side JWT authentication, role enforcement, and patient/assignment access checks;
3. timestamped observation storage, alert evaluation, and synchronization of a software twin;
4. two separately packaged model inference paths integrated through REST;
5. persistence of prediction history and latest risk indicators; and
6. automated component tests and demonstration deployment evidence, reported with explicit clinical caveats.

The contribution is integration and implementation, not a newly invented ML algorithm or a claim of clinical novelty.

## 5.3 Limitations

The main limitations are the absence of clinical validation, calibration, prospective testing, subgroup analysis, and independent model reproduction; the small and historical benchmark datasets; the non-physical, non-real-time software-twin boundary; and the absence of measured performance and production reliability targets. Additional review is needed for privacy, data retention, security hardening, clinical governance, and user-centered evaluation. The report's certificate is unsigned, and the university-required research-paper submission proof remains pending.

## 5.4 Future Scope and Recommendations

Recommended future work, subject to institutional, privacy, and clinical approvals, is:

1. **Independent model validation:** retrain and evaluate models with a documented protocol, strict separation of development and test data, calibration analysis, confidence intervals, external cohorts, and subgroup performance.
2. **Clinical governance:** define intended use, human oversight, risk management, data governance, consent, privacy safeguards, and regulatory requirements before any clinical deployment.
3. **Interoperability:** assess standards-based integration with authorized health-record systems and document terminology, units, provenance, and data mappings.
4. **Device integration:** if approved and technically supported, add authenticated device ingestion with provenance, time synchronization, missing-data handling, and safe failure behavior; do not describe the current system as connected to devices.
5. **Twin semantics:** document state provenance, stale-data handling, model assumptions, synchronization guarantees, and uncertainty.
6. **Security and operations:** conduct independent threat modeling and security testing, rotate and protect deployment secrets, define backups and restore procedures, monitor service health, and evaluate production-grade orchestration.
7. **Performance and usability:** define response-time and concurrency targets, run controlled load tests, and conduct accessibility and user studies with appropriate review.
8. **Frontend quality:** address the 55 lint warnings, reduce the large bundle, and update the deprecated ML test dependency.
9. **Submission completion:** obtain authorized certificate signatures and attach authentic proof of research-paper submission before the university's End-Term Project Evaluation.

These recommendations describe potential future work; they are not claims of existing implementation.

<!-- PAGEBREAK -->

# 3. REFERENCES AND APPENDICES

## References

[1] D. Jones, C. Snider, A. Nassehi, J. Yon, and B. Hicks, "Characterising the Digital Twin: A systematic literature review," *CIRP Journal of Manufacturing Science and Technology*, vol. 29, pp. 36-52, 2020, doi: 10.1016/j.cirpj.2020.02.002.

[2] A. Fuller, Z. Fan, C. Day, and C. Barlow, "Digital Twin: Enabling Technologies, Challenges and Open Research," *IEEE Access*, vol. 8, pp. 108952-108971, 2020, doi: 10.1109/ACCESS.2020.2998358.

[3] World Health Organization, *Global Strategy on Digital Health 2020-2025*. Geneva, Switzerland: WHO, 2021. ISBN 978-92-4-002092-4. Available: https://www.who.int/publications/i/item/9789240020924.

[4] World Health Organization, *Ethics and Governance of Artificial Intelligence for Health: WHO Guidance*. Geneva, Switzerland: WHO, 2021. ISBN 978-92-4-002920-0. Available: https://www.who.int/publications/i/item/9789240029200.

[5] F. Pedregosa et al., "Scikit-learn: Machine Learning in Python," *Journal of Machine Learning Research*, vol. 12, no. 85, pp. 2825-2830, 2011. Available: https://www.jmlr.org/papers/v12/pedregosa11a.html.

[6] R. Detrano et al., "International application of a new probability algorithm for the diagnosis of coronary artery disease," *The American Journal of Cardiology*, vol. 64, no. 5, pp. 304-310, 1989, doi: 10.1016/0002-9149(89)90524-9.

[7] University of California, Irvine, Machine Learning Repository, "Heart Disease" dataset, 1988. Available: https://archive.ics.uci.edu/dataset/45/heart+disease. Accessed: 30 Nov. 2026.

[8] M. Jones, J. Bradley, and N. Sakimura, "JSON Web Token (JWT)," RFC 7519, Internet Engineering Task Force, May 2015. Available: https://www.rfc-editor.org/rfc/rfc7519.

[9] HealthTwin AI project source, `ml-service/README.md`, `ml-service/train/train_models.py`, and `ml-service/models/evaluation_metrics.json`. Repository documentation and existing artifacts describing the diabetes and heart-disease pipelines and recorded metrics; the artifacts were not retrained or independently reproduced for this report.

*Bibliographic details were checked against the publisher/organization landing pages, Crossref metadata, the UCI repository, JMLR, and the IETF RFC record on 30 November 2026. Only sources cited in the report are listed.*

## APPENDIX A: RESEARCH-PAPER SUBMISSION PROOF - PENDING

The IILM SCSE format identifies research-paper preparation and submission as a compulsory capstone component and requires submission proof for the End-Term Project Evaluation. No authentic submission receipt or proof was located in the project materials reviewed for this report. This placeholder is not proof of submission.

**Attach the genuine submission evidence here before final evaluation:**

- Paper title matching the approved project title or the approved research-paper title: ______________________________
- Journal, conference, or submission venue: ______________________________
- Submission ID / confirmation reference: ______________________________
- Submission date: ______________________________
- Attach the original confirmation page or official receipt: **PENDING**

Do not mark the paper as submitted or accepted until the institution or venue has provided verifiable evidence.

## APPENDIX B: IMPLEMENTATION TRACEABILITY

The following source files were inspected to ground the implementation description. Paths are relative to the project root.

| Topic | Source files |
|---|---|
| Java 21 and Spring Boot build | `backend/pom.xml`, `backend/Dockerfile` |
| Route security and JWT | `backend/src/main/java/com/healthtwinai/config/SecurityConfig.java`, `backend/src/main/java/com/healthtwinai/security/JwtAuthenticationFilter.java` |
| Observation validation and ordering | `backend/src/main/java/com/healthtwinai/service/ObservationService.java` |
| Digital-twin representation | `backend/src/main/java/com/healthtwinai/service/DigitalTwinService.java`, `backend/src/main/java/com/healthtwinai/entity/DigitalTwin.java` |
| Backend-to-ML orchestration | `backend/src/main/java/com/healthtwinai/service/PredictionService.java`, `backend/src/main/java/com/healthtwinai/client/MlServiceClient.java` |
| MongoDB document collections | `backend/src/main/java/com/healthtwinai/entity/` |
| Frontend role pages and request client | `frontend/src/pages/`, `frontend/src/api/axiosClient.js`, `frontend/src/context/AuthContext.jsx` |
| Optional prediction-field normalization | `frontend/src/utils/optionalNumericFields.js`, `frontend/test/patient-reliability.test.js` |
| ML API and inference | `ml-service/app/main.py`, `ml-service/app/predictor.py`, `ml-service/app/schemas.py` |
| Model selection and metrics | `ml-service/train/train_models.py`, `ml-service/models/evaluation_metrics.json`, `ml-service/README.md` |
| Deployment wiring | `docker-compose.yml`, `docker-compose.demo.yml`, `frontend/Dockerfile`, `ml-service/Dockerfile` |

**Table B.1. Implementation source traceability.**

## APPENDIX C: SUBMISSION-READINESS CHECKLIST

| Item | Status |
|---|---|
| Student name, roll number, programme, school, and academic session | Included as confirmed |
| Project guide name | Included as confirmed |
| Individual-project authorship | Reflected throughout |
| Official chapter and section structure | Included |
| Figure and table numbering | Included; Word/PDF page references updated and verified against the 37-page PDF |
| Clinical validation or accuracy claims | Not made |
| Application screenshots | Not included; none were supplied for this report |
| Certificate signatures and approval | Pending authorized completion |
| Student declaration signature and date | Blank for student completion |
| Research-paper submission proof | Pending; attach authentic evidence |
| Final guide verification and end-term documents | Required before submission; not represented as completed |

**Table C.1. Submission-readiness checklist.**
