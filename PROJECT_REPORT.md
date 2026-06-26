# Smart Hospital Management & Telemedicine Platform — Project Report

**Repository:** [github.com/deepakgoudasirsi/smart-hospital-platform](https://github.com/deepakgoudasirsi/smart-hospital-platform)

Enterprise-grade healthcare platform with microservices architecture for patient management, appointments, telemedicine, EHR, billing, pharmacy, notifications, and analytics.

---

## 📂 Dataset

This is an **operational healthcare data platform**, not a static CSV/ML dataset. Data is generated and stored across distributed services:

| Data Store | Contents |
|------------|----------|
| **PostgreSQL** (`auth_db`, `patient_db`, `appointment_db`, `billing_db`, `pharmacy_db`) | Users, patients, doctors, staff, EHR, insurance, appointments, invoices, payments, prescriptions, medicines |
| **Redis** | JWT refresh tokens, patient cache, analytics metrics (appointments, revenue, doctor utilization) |
| **Apache Kafka** | Event streams: user registration, patient registered, appointments, payments, stock alerts |

**Core entities:** Patients, Doctors, Staff, Appointments (in-person & telemedicine), Medical Records, Insurance, Invoices, Prescriptions, Virtual Visit Records, Waiting List entries.

**Sample access:** Register users/patients via API or React UI; analytics aggregates metrics from Kafka events in real time.

---

## 🛠️ Tools & Libraries

| Category | Technologies |
|----------|--------------|
| **Backend** | Java 17, Spring Boot 3.2, Spring MVC, Spring Data JPA, Hibernate, Spring Security, JWT, Spring Validation, Spring AOP, Spring Scheduler |
| **Architecture** | Microservices, Spring Cloud Gateway, REST APIs, Kafka (event-driven), Redis (caching) |
| **Database** | PostgreSQL, HikariCP connection pooling, JDBC via JPA |
| **Frontend** | React, Vite, React Router |
| **DevOps** | Docker, Docker Compose, GitHub Actions CI, Kubernetes manifests |
| **Patterns** | Singleton, Factory, Strategy, Observer, Builder |
| **Concurrency** | `ExecutorService`, `CompletableFuture` |
| **File I/O** | CSV export (`CsvExportService`), Java serialization (`ReportSnapshot`) |

---

## 🔎 Exploratory Data Analysis (EDA)

Operational and analytics exploration of hospital data:

| Analysis Area | What Is Explored |
|---------------|------------------|
| **Daily appointments** | Total, scheduled, completed, cancelled per day |
| **Revenue** | Daily and monthly payment totals from billing events |
| **Doctor utilization** | Appointment counts per doctor (Redis-backed) |
| **Patient statistics** | Total registered patients over time |
| **Appointment types** | In-person vs telemedicine split |
| **Pharmacy** | Low-stock medicines, prescription validation rates |

**Analytics endpoints:**

- `GET /api/analytics/dashboard`
- `GET /api/analytics/appointments/daily`
- `GET /api/analytics/revenue`
- `GET /api/analytics/doctors/utilization`
- `GET /api/analytics/export/csv` — downloadable CSV report

The React dashboard visualizes patients, appointments, pharmacy inventory, doctors, and billing.

---

## 🔧 Modeling & Results

System design and implementation outcomes:

| Component | Approach | Result |
|-----------|----------|--------|
| **Auth** | JWT + BCrypt + Redis refresh tokens | Secure login, registration, role-based users |
| **Scheduling** | Strategy pattern (in-person vs telemedicine) + doctor schedule slots | Conflict-free booking with waiting list |
| **Telemedicine** | Virtual visit records, meeting URLs, prescriptions, follow-ups | End-to-end remote consultation flow |
| **Billing** | Builder pattern for invoices | Invoice → payment → refund lifecycle |
| **Pharmacy** | Observer pattern for stock alerts | Prescription validation, dispense, low-stock Kafka alerts |
| **Notifications** | Factory + Strategy (Email/SMS) | Event-driven reminders from Kafka |
| **Integration** | API Gateway + 8 microservices + React UI | Single entry point at `:8080` |
| **CI/CD** | GitHub Actions (Maven build + Docker) | Automated build and image creation |

**Design patterns:** Singleton (`HospitalConfigHolder`), Factory, Strategy, Observer, Builder.

**Build status:** Maven tests pass; GitHub Actions CI green.

---

## 🔮 Future Directions

1. **ML / predictive analytics** — No-show prediction, appointment demand forecasting, readmission risk scoring
2. **Real integrations** — Twilio/AWS SNS for SMS, Zoom/WebRTC for video, Stripe for payments
3. **Security hardening** — OAuth2, per-service JWT resource servers, HIPAA-oriented audit logs
4. **Observability** — Prometheus, Grafana, distributed tracing (Zipkin/Jaeger)
5. **Mobile app** — Flutter/React Native patient & doctor apps
6. **FHIR / HL7** — Standard healthcare interoperability for EHR
7. **AI assistant** — Symptom triage chatbot and prescription suggestions
8. **Multi-tenant SaaS** — Support multiple hospitals on one platform
9. **Kubernetes production** — Helm charts, auto-scaling, secrets management
10. **Advanced reporting** — PDF reports, BI dashboards (Power BI / Metabase)

---

## Quick Links

- [README — setup & API docs](README.md)
- [Kubernetes deployment](k8s/README.md)
- [CI workflow](.github/workflows/ci.yml)
