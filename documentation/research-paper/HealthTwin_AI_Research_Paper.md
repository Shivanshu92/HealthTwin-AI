# HealthTwin AI: Digital Twin-Based Intelligent Patient Monitoring and Disease Prediction Platform

**Shivanshu Yadav**  
School of Computer Science and Engineering, IILM University, Greater Noida, India

## Abstract

HealthTwin AI is an academic software prototype that brings patient-entered observations, a persistent patient-state representation, rule-based alerts, and disease-risk model outputs into one role-aware web application. The implementation separates a React client, a Java 21/Spring Boot API, a Python/FastAPI inference service, and MongoDB persistence. Authorized users submit timestamped observations through application workflows. The backend retains observation history, evaluates configured thresholds, and updates the latest eligible state of a software-maintained digital twin. Prediction requests travel from Spring Boot to FastAPI; the response and associated metadata are retained by the backend and reflected in prediction history and the twin. The repository contains a historical evaluation manifest, but its results are not reproduced here because the dataset inputs are retrieved through mutable third-party mirrors and the manifest does not bind them to dataset hashes. Previously recorded project results report 64 backend, 5 frontend, and 12 machine-learning service tests passing; the tests were not rerun for this paper. HealthTwin AI has not undergone clinical validation, probability calibration, prospective or external validation, or evaluation as a medical device. Its outputs are informational estimates, not diagnoses.

## Index Terms

Digital twin, patient monitoring, disease-risk estimation, machine learning, explainable AI, role-based access control.

## I. INTRODUCTION

Digital-twin research describes virtual representations linked to physical entities and maintained using data from those entities [1], [2]. Healthcare applications extend this idea toward patient-specific representations and precision health, while also raising challenges around data quality, interoperability, governance, and ethics [3]. Digital health programs and health-related artificial intelligence should be considered within these wider organizational and human-rights contexts, not as software-only questions [4], [5].

HealthTwin AI implements a narrower engineering interpretation: a software-maintained patient record that is updated by application workflows. It stores profile context, the latest eligible observation, derived status, alert counts, and recent model-risk fields. The project does not connect to physical sensors, wearables, hospital monitors, or an electronic health-record feed. It does not simulate physiology or continuously synchronize a physical patient with a digital counterpart.

The engineering problem addressed is the separation of patient observations, their longitudinal context, threshold alerts, risk-model output, and role-specific review into separate screens or services. The project integrates these workflows in a browser-based prototype with Patient, Doctor, and Administrator roles. Its contribution is implementation and service integration; it does not claim a new machine-learning algorithm, clinical efficacy, or clinical novelty.

This paper documents the source-backed architecture and implementation, then distinguishes stored benchmark and software-test records from independently reproduced or clinical evidence. No clinical research hypothesis was tested. The paper does not claim that real patient data were used, and it does not assert patient consent or ethics committee approval.

## II. RELATED WORK

Digital-twin reviews describe enabling technologies and challenges across engineering domains [1], [2]. In medicine and public health, Kamel Boulos and Zhang discuss potential uses and technical and ethical challenges of digital twins [3]. Those definitions and prospective capabilities provide context, but they should not be attributed to this implementation: HealthTwin AI maintains an application-level representation from recorded data rather than a bidirectionally connected or mechanistic model of a person.

Digital health guidance emphasizes that technical services must be situated within broader strategies for governance and health-system use [4]. The World Health Organization's AI guidance likewise emphasizes ethics, accountability, inclusion, and human rights in health-related AI [5]. These considerations matter because a numerical model output can be mistaken for a diagnosis even when the underlying model is not clinically evaluated.

The inference service uses scikit-learn pipelines for supervised classification [6]. The repository also contains feature-contribution output: SHAP is used where available, with model-specific fallback information in some cases. Feature contribution is an explanation of a model output, not proof of causal effect or clinical justification [9]. The heart-disease benchmark is identified by the project as the Cleveland data represented in the UCI Heart Disease collection [7], [8]. The project describes its diabetes task as the Pima Indians dataset; however, its downloader uses a third-party mirror and does not preserve an authoritative source identifier or checksum. This limitation is retained when interpreting its stored results.

## III. SYSTEM ARCHITECTURE AND METHODOLOGY

### A. Overall Architecture

The application separates presentation, application logic, inference, and persistence. The browser runs a React single-page application. Nginx serves the production frontend and proxies API requests. Spring Boot provides REST endpoints, authentication and authorization, business services, and MongoDB access. For inference, the backend calls the FastAPI service, which validates request schemas and invokes the packaged scikit-learn pipelines. Docker Compose defines the four-service demonstration topology.

![Figure 1. HealthTwin AI service architecture](../final-report/assets/figure-3-1-architecture.png)

**Fig. 1.** Service architecture documented for HealthTwin AI. The diagram depicts application services and does not imply sensor or hospital-system integration.

### B. Observation and Digital-Twin Update Pipeline

Observation values are submitted through authorized application workflows; the observation source defaults to `MANUAL`. The backend validates that at least one measurement is present, checks paired and ordered blood-pressure values, and rejects timestamps more than five minutes in the future. It retains out-of-order observations in history but does not let them replace the latest twin state. For an observation that advances the current state, the alert engine evaluates configured vital thresholds and the twin service updates the latest measurements, counts, status, and timestamp.

The twin is a stored application representation, not a physiological simulator. It includes profile attributes and context, BMI fields, supported current measurements and symptoms, latest-observation information, alert and observation counts, status, and recent diabetes and heart-disease risk fields. It is updated when the application processes a newer observation or a prediction response.

![Figure 2. Observation, alert, and twin update flow](../final-report/assets/figure-3-2-observation-flow.png)

**Fig. 2.** Observation workflow. Historical out-of-order readings are retained without replacing the current twin state.

### C. Disease-Risk Estimation

The FastAPI service exposes health and model-information endpoints and separate diabetes and heart-disease prediction endpoints. Pydantic schemas constrain the request fields. The diabetes pipeline uses eight inputs; the heart-disease pipeline uses thirteen. The training source compares Logistic Regression, Random Forest, and Gradient Boosting candidates using a stratified holdout split and five-fold stratified cross-validation, with a fixed random seed. The current training source selects candidates using mean cross-validation F1. Preprocessing in the checked-in model descriptions includes imputation and standard scaling.

The backend sends a prediction request to FastAPI, receives a class estimate, model-estimated probability, risk category, model identifier, feature information, and disclaimer, then persists a prediction record and updates the twin's latest-risk fields. The configured risk categories are implementation thresholds, not clinically validated decision boundaries. The probability is not calibrated. Feature contributions are model-associated information and must not be interpreted as causal effects.

The repository contains an evaluation manifest timestamped 26 November 2026, but its metric values are omitted from this paper because the dataset inputs come from mutable third-party GitHub URLs and the manifest does not bind the results to dataset hashes. The checked-in model artifacts predate the current cross-validation-based selection procedure, and this paper did not reproduce the evaluation. The available record is therefore insufficient to establish the exact dataset version and evaluation inputs for reporting numerical results. No current validated performance, generalization, calibration, or clinical accuracy is claimed.

![Figure 3. Disease-risk prediction and persistence flow](../final-report/assets/figure-3-3-prediction-flow.png)

**Fig. 3.** Prediction request, inference, persistence, twin update, and informational output.

### D. Alerts, Authentication, and Authorization

The alert engine evaluates configured blood-pressure, heart-rate, glucose, oxygen-saturation, and temperature thresholds, including selected changes between observations. It creates alert records with severity and status; the Doctor interface includes an alert-review workflow. These rules are software thresholds and are not represented as clinical triage guidance.

The backend uses stateless JWT authentication and Spring Security role rules [10]. Patient endpoints include own-profile and own-twin routes; patient-specific access checks restrict patients to their own records and Doctors to authorized patient assignments. Administrator routes are restricted to Administrators. The existing configuration intentionally permits Administrators on Doctor routes; that behavior is preserved. These implementation controls are not a security certification or proof of healthcare regulatory compliance.

## IV. IMPLEMENTATION

### A. Technology Stack

The inspected manifests and deployment definitions specify Java 21 and Spring Boot 3.3.5 for the backend; React and Vite for the browser client; Python 3.12 and FastAPI for model serving; scikit-learn, pandas, NumPy, Joblib, and SHAP in the ML service; MongoDB 7.0 for persistence; and Docker Compose with Nginx for the demonstration deployment. The frontend package manifest declares React 19 and React Router 7 dependency ranges. Older README badges and descriptions do not match all current manifests and were not used as version evidence.

### B. API and Persistence

Spring MVC controllers expose authentication, patient, Doctor, digital-twin, observation, prediction, alert, administration, and health routes. Services apply validation and workflow rules; Spring Data MongoDB repositories persist separate documents for users, profiles, observations, twins, predictions, alerts, and audit records. The ML service is called over REST by the backend and is not directly called by the browser in the described prediction flow.

The user interface provides role-aware dashboards and Patient pages for monitoring, digital-twin state, predictions, and alerts; Doctor pages for authorized patient review; and an Administrator dashboard. JWT bearer tokens are attached by the frontend API client. User-entered measurements and profile information, rather than sensor telemetry, are the source of the software twin's changing state.

### C. Containerized Demonstration

The Compose configuration defines MongoDB, the FastAPI inference service, the Spring Boot backend, and the Nginx frontend. The backend receives its MongoDB URI, ML-service URL, JWT secret, and other settings from environment-variable references. MongoDB data is stored in a named volume. The paper makes no claim that the demonstration topology is a production deployment.

## V. RESULTS AND DISCUSSION

### A. Implemented Workflow Evidence

Source inspection confirms the implemented flow from authorized observation submission through validation, history storage, threshold evaluation, and twin-state update. It also confirms the backend-to-ML-service prediction flow and persistence of prediction history and latest-risk fields. This is implementation evidence; it does not establish that the models are clinically useful or that the system improves patient outcomes.

### B. Previously Recorded Automated Tests

The project validation materials report 64 backend tests, 5 frontend tests, and 12 ML-service tests passing, for 81 previously recorded automated test passes. The existing backend Surefire summaries show zero failures, errors, or skipped tests across their recorded results. The frontend and ML counts are reported in the existing validation materials. Tests were not rerun for this paper.

| Test layer | Previously recorded passes | Evidence qualification |
|---|---:|---|
| Backend | 64 | Existing Maven/Surefire result summaries; not rerun for this paper |
| Frontend | 5 | Previously recorded project validation result; not rerun for this paper |
| ML service | 12 | Previously recorded project validation result; not rerun for this paper |
| **Total** | **81** | Component test counts, not 81 end-to-end tests |

These counts describe software test suites and must not be interpreted as clinical validation, medical accuracy, or a full system safety evaluation.

### C. Previously Documented Manual and Deployment Checks

The existing project validation report documents manual role/workflow checks and a Docker Compose demonstration in which four containers were reported running, MongoDB was reported healthy, and the frontend and backend health endpoint returned HTTP 200. These are previously documented checks; they were not repeated during paper preparation. They are separate from the automated test counts and do not establish end-to-end ML performance, production reliability, load capacity, or clinical readiness.

### D. Interpretation

The evidence supports an academic software integration: a role-aware client, backend business rules and persistence, a Python inference API, and a document database are connected in the documented demonstration environment. Numerical model metrics are not reported because the available manifest is not tied to immutable dataset inputs or checksums, and results were not independently reproduced for this paper. Dataset mirrors are not pinned in the downloader. The existing evaluation record is therefore insufficient to establish the exact input-version provenance required for reporting those scores.

## VI. LIMITATIONS AND FUTURE WORK

The twin is a software-maintained representation updated through application workflows. The inspected implementation has no physical IoT integration, continuous sensor stream, mechanistic physiological simulation, or hospital-system feed. The prediction outputs are not calibrated and are not diagnoses. No prospective or external validation, clinical validation, subgroup fairness study, clinical workflow study, or independent reproduction was performed for this paper. The user interface and service tests do not establish clinical safety or medical accuracy.

The test and deployment results cited here are previously recorded evidence, not fresh execution evidence. The manual and Docker checks are not a substitute for a recorded end-to-end validation protocol. The metric manifest contains no input hashes, and the downloader uses mutable third-party dataset locations; future reproducibility work should pin dataset versions, record checksums and data transformations, version the trained artifacts with their evaluation manifest, and rerun the documented evaluation against those exact inputs. Any future health-related use would additionally require appropriate clinical, privacy, security, fairness, and governance review. No human-subject research approval or consent is asserted in this paper.

## VII. CONCLUSION

HealthTwin AI integrates manually entered observations, a persistent software-based patient representation, rule-based alerts, role-specific application workflows, and diabetes and heart-disease inference services. The source and previously recorded test and deployment evidence support the description of an academic prototype, not a clinically validated system. Numerical model results are omitted because the available evaluation manifest does not establish immutable dataset provenance, and its results were not independently reproduced for this paper. The platform should be understood as informational decision-support software for demonstration and further engineering evaluation, not as a diagnostic or monitoring medical device.

## Acknowledgment

The author thanks **Dr. Pranav Shrivastava**, Project Guide, for guidance during the capstone project.

## References

[1] D. Jones, C. Snider, A. Nassehi, J. Yon, and B. Hicks, “Characterising the Digital Twin: A systematic literature review,” *CIRP Journal of Manufacturing Science and Technology*, vol. 29, pp. 36–52, May 2020, doi: [10.1016/j.cirpj.2020.02.002](https://doi.org/10.1016/j.cirpj.2020.02.002).

[2] A. Fuller, Z. Fan, C. Day, and C. Barlow, “Digital Twin: Enabling Technologies, Challenges and Open Research,” *IEEE Access*, vol. 8, pp. 108952–108971, 2020, doi: [10.1109/ACCESS.2020.2998358](https://doi.org/10.1109/ACCESS.2020.2998358).

[3] M. N. Kamel Boulos and P. Zhang, “Digital Twins: From Personalised Medicine to Precision Public Health,” *Journal of Personalized Medicine*, vol. 11, no. 8, Art. no. 745, 2021, doi: [10.3390/jpm11080745](https://doi.org/10.3390/jpm11080745).

[4] World Health Organization, *Global Strategy on Digital Health 2020–2025*. Geneva, Switzerland: WHO, 2021, ISBN: 978-92-4-002092-4. [Online]. Available: https://www.who.int/publications/i/item/9789240020924.

[5] World Health Organization, *Ethics and Governance of Artificial Intelligence for Health: WHO Guidance*. Geneva, Switzerland: WHO, 2021, ISBN: 978-92-4-002920-0. [Online]. Available: https://www.who.int/publications/i/item/9789240029200.

[6] F. Pedregosa *et al*., “Scikit-learn: Machine Learning in Python,” *Journal of Machine Learning Research*, vol. 12, no. 85, pp. 2825–2830, 2011. [Online]. Available: https://www.jmlr.org/papers/v12/pedregosa11a.html.

[7] R. Detrano *et al*., “International application of a new probability algorithm for the diagnosis of coronary artery disease,” *The American Journal of Cardiology*, vol. 64, no. 5, pp. 304–310, 1989, doi: [10.1016/0002-9149(89)90524-9](https://doi.org/10.1016/0002-9149(89)90524-9).

[8] UCI Machine Learning Repository, “Heart Disease,” dataset, doi: [10.24432/C52P4X](https://doi.org/10.24432/C52P4X). [Online]. Available: https://archive.ics.uci.edu/dataset/45/heart+disease.

[9] S. M. Lundberg and S.-I. Lee, “A Unified Approach to Interpreting Model Predictions,” in *Advances in Neural Information Processing Systems 30*, 2017. [Online]. Available: https://proceedings.neurips.cc/paper/2017/hash/8a20a8621978632d76c43dfd28b67767-Abstract.html.

[10] M. Jones, J. Bradley, and N. Sakimura, “JSON Web Token (JWT),” RFC 7519, Internet Engineering Task Force, May 2015. [Online]. Available: https://www.rfc-editor.org/rfc/rfc7519.
