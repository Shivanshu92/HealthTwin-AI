# Architecture Diagram

HealthTwin AI is a browser-based healthcare decision-support prototype composed of a React client, a Spring Boot API, a Python inference service, and MongoDB. Its digital twin is a software representation of patient state; the inspected implementation does not include physical sensors or a hardware twin.

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart TD
    subgraph ClientLayer["Browser Client"]
        Browser["Web Browser"]
        ReactUI["React Application"]
    end
    subgraph WebLayer["Web Delivery"]
        Nginx["Nginx Static Hosting and API Proxy"]
    end
    subgraph AppLayer["Application API"]
        SpringAPI["Spring Boot REST API"]
    end
    subgraph MLService["Inference Service"]
        FastAPI["FastAPI Prediction API"]
        ModelFiles["Scikit-learn Model Artifacts"]
    end
    subgraph StorageLayer["Persistence"]
        MongoDB[("MongoDB Collections")]
    end

    Browser -->|"loads application and sends API requests"| Nginx
    Nginx -->|"serves static application assets"| Browser
    Browser -->|"runs"| ReactUI
    ReactUI -->|"calls /api through browser"| Nginx
    Nginx -->|"proxies /api requests"| SpringAPI
    SpringAPI -->|"reads and writes documents"| MongoDB
    SpringAPI -->|"REST prediction requests"| FastAPI
    FastAPI -->|"loads and evaluates"| ModelFiles
~~~

### Technology Stack Summary

| Layer | Technology | Version or configuration | Purpose |
|---|---|---|---|
| Browser UI | React, JavaScript, Vite | React 19 dependency range; Vite 8 dependency range | Role-aware client pages, forms, charts, and API calls |
| Web delivery | Nginx | Alpine image in frontend Dockerfile | Serves the built SPA and proxies `/api/` to the backend |
| Backend | Java, Spring Boot, Spring Security | Java release 21; Spring Boot 3.3.5 | REST APIs, authentication, authorization, business rules, and persistence orchestration |
| ML service | Python, FastAPI, scikit-learn | Python 3.12 Docker image; package minimums in requirements | Validates inference requests and serves packaged prediction pipelines |
| Data store | MongoDB | MongoDB 7.0 Docker image | Persists accounts, patient profiles, observations, twins, predictions, alerts, and audit records |
| Orchestration | Docker Compose | Normal and isolated demo Compose configurations | Connects the frontend, backend, ML service, and MongoDB containers |

### Data Storage & External Services

The backend uses Spring Data MongoDB repositories to persist application entities. For prediction requests, the backend sends REST requests to the FastAPI service, which loads the checked-in diabetes and heart-disease model artifacts. In the isolated demo Compose configuration, MongoDB is attached to a dedicated named volume and the frontend Nginx proxy routes API traffic to the backend. The application does not connect to physical monitoring hardware in the inspected code.

### Key Architectural Decisions

- Separates UI delivery, application APIs, ML inference, and document persistence into distinct services.
- Applies authentication and application business rules in Spring Boot; model inference is delegated to FastAPI.
- Uses a software-maintained patient twin updated from recorded observations and prediction results.

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart LR
    subgraph cPresentation["Presentation"]
        cBrowser["Browser"]
        cReact["React Pages and Auth Context"]
        cAxios["Axios API Client"]
    end
    subgraph cBackend["Spring Boot Backend"]
        cFilter["JWT Authentication Filter"]
        cWeb["REST Controllers"]
        cSecurity["Method Security and Access Checks"]
        cServices["Application Services"]
        cMlClient["ML REST Client"]
        cRepositories["Mongo Repositories"]
    end
    subgraph cInference["Python Inference"]
        cFastAPI["FastAPI Routes and Schemas"]
        cPredictor["Model Predictor and Explanations"]
        cArtifacts["Serialized Model Artifacts"]
    end
    subgraph cStorage["Document Storage"]
        cMongo["MongoDB"]
    end

    cBrowser -->|"loads"| cReact
    cReact -->|"requests through"| cAxios
    cAxios -->|"HTTP through Nginx proxy"| cFilter
    cFilter -->|"establishes identity"| cWeb
    cFilter -.->|"role and token checks"| cSecurity
    cWeb -->|"delegates"| cServices
    cSecurity -.->|"guards protected operations"| cWeb
    cServices -->|"queries and persists"| cRepositories
    cRepositories -->|"document operations"| cMongo
    cServices -->|"prediction requests"| cMlClient
    cMlClient -->|"HTTP REST"| cFastAPI
    cFastAPI -->|"validates and invokes"| cPredictor
    cPredictor -->|"loads"| cArtifacts
~~~

### Component Inventory

| Component | Layer | Type | Responsibility |
|---|---|---|---|
| React pages and Auth Context | Presentation | UI and client state | Renders Patient, Doctor, and Admin workspaces and maintains client authentication state |
| Axios API Client | Presentation | HTTP client | Sends backend requests and attaches the stored bearer token |
| Nginx | Web delivery | Static server and reverse proxy | Serves the production SPA and forwards `/api/` requests |
| JWT Authentication Filter | Backend security | Servlet filter | Validates bearer tokens and loads the current user |
| REST Controllers | Backend API | Spring MVC controllers | Exposes authentication, patient, twin, observation, prediction, alert, doctor, and admin routes |
| Method Security and Access Checks | Backend security | Authorization layer | Enforces role requirements and patient/doctor record boundaries |
| Application Services | Backend business logic | Spring services | Implements authentication, twin updates, observations, alerts, predictions, doctor workflows, and administration |
| ML REST Client | Backend integration | HTTP client | Calls FastAPI health, model information, and prediction endpoints |
| Mongo Repositories | Backend data access | Spring Data repositories | Reads and writes MongoDB documents |
| FastAPI Routes and Schemas | ML service | HTTP API | Validates prediction inputs and exposes readiness, metadata, diabetes, and heart-disease endpoints |
| Model Predictor and Explanations | ML service | Inference logic | Applies loaded pipelines and produces model risk estimates and feature contributions |
| Serialized Model Artifacts | ML service | Joblib files | Provides the fitted diabetes and heart-disease pipelines |
| MongoDB | Data store | Document database | Stores user, patient, doctor, twin, observation, prediction, alert, and audit-log documents |
