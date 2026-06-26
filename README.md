# Smart Hospital Management & Telemedicine Platform

[![CI](https://github.com/deepakgoudasirsi/smart-hospital-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/deepakgoudasirsi/smart-hospital-platform/actions/workflows/ci.yml)

Enterprise-grade healthcare platform with **microservices architecture**, centralizing patient management, appointments, telemedicine, EHR, billing, pharmacy, notifications, and analytics.

**Repository:** https://github.com/deepakgoudasirsi/smart-hospital-platform  
**Project report:** [PROJECT_REPORT.md](PROJECT_REPORT.md) (dataset, tools, EDA, results, future work)

## Architecture

```mermaid
flowchart TB
    subgraph clients [Clients]
        Web[Web / Mobile App]
    end

    subgraph gateway [API Gateway :8080]
        GW[Spring Cloud Gateway + JWT]
    end

    subgraph services [Microservices]
        Auth[Auth Service :8081]
        Patient[Patient Service :8082]
        Appt[Appointment Service :8083]
        Billing[Billing Service :8084]
        Pharmacy[Pharmacy Service :8085]
        Notify[Notification Service :8086]
        Analytics[Analytics Service :8087]
    end

    subgraph infra [Infrastructure]
        PG[(PostgreSQL)]
        Redis[(Redis)]
        Kafka[Apache Kafka]
    end

    Web --> GW
    GW --> Auth & Patient & Appt & Billing & Pharmacy & Analytics & Notify
    Auth & Patient --> Redis
    Auth & Patient & Appt & Billing & Pharmacy & Notify & Analytics --> Kafka
    Auth & Patient & Appt & Billing & Pharmacy --> PG
    Analytics --> Redis
    Notify --> Kafka
```

## Microservices

| Service | Port | Responsibility |
|---------|------|----------------|
| **api-gateway** | 8080 | Single entry point, JWT validation, CORS, routing |
| **frontend** | 5173 / 3000 | React dashboard (Vite) |
| **auth-service** | 8081 | Login, registration, JWT, refresh tokens |
| **patient-service** | 8082 | Patients, doctors, EHR, insurance |
| **appointment-service** | 8083 | Booking, cancel, reschedule, waiting list, telemedicine |
| **billing-service** | 8084 | Invoices, payments, refunds |
| **pharmacy-service** | 8085 | Inventory, prescriptions, stock alerts |
| **notification-service** | 8086 | Email/SMS via Kafka events |
| **analytics-service** | 8087 | Dashboard, revenue, utilization |

## Design Patterns Used

- **Singleton** – `HospitalConfigHolder` (enum singleton) + Spring beans
- **Factory** – `SchedulingStrategyFactory`, `NotificationChannelFactory`
- **Strategy** – In-person vs telemedicine scheduling, Email/SMS channels
- **Observer** – `StockObserver` for low-stock Kafka alerts
- **Builder** – `InvoiceBuilder` for invoice creation

## Requirements Coverage

| Module | Endpoints / Features |
|--------|----------------------|
| **Patient** | Register, profile, medical history, insurance CRUD, contact lookup |
| **Staff** | `POST/GET/PUT /api/staff` |
| **Doctor** | CRUD, availability, specializations, schedule slots, consultation history |
| **Appointments** | Book, cancel, reschedule, waiting list |
| **Telemedicine** | Virtual visit records, meeting URL, prescription, follow-up |
| **Billing** | Invoices (builder), payments, refunds |
| **Pharmacy** | Inventory, prescription validate/dispense, stock alerts |
| **Notifications** | Email/SMS channels, Kafka-driven appointment & payment alerts |
| **Analytics** | Dashboard, daily appointments, revenue, doctor utilization, CSV export |

| Technology | Implementation |
|------------|----------------|
| Spring AOP | `AuditLoggingAspect` on all REST controllers |
| Serialization | `ReportSnapshot` + `SnapshotFileService` |
| File handling | `CsvExportService`, analytics CSV export |
| Multithreading | `ExecutorService`, `CompletableFuture` in appointment & analytics |
| Redis / Kafka | Caching, event-driven messaging |
| HikariCP | All PostgreSQL services |

## Tech Stack

- Java 17, Spring Boot 3.2, Spring Data JPA, Spring Security, JWT
- PostgreSQL, HikariCP connection pooling
- Redis caching (auth, patient, analytics)
- Apache Kafka event-driven messaging
- Docker & Docker Compose
- GitHub Actions CI

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker & Docker Compose (for full stack)

## Quick Start

### 1. Start infrastructure

```bash
docker compose up -d postgres redis zookeeper kafka
```

Wait until Postgres and Kafka are healthy (~30 seconds).

### 2. Build all services

```bash
mvn clean package -DskipTests
```

### 3. Run services locally

```bash
# Terminal 1 – Auth
cd auth-service && mvn spring-boot:run

# Terminal 2 – Patient
cd patient-service && mvn spring-boot:run

# ... repeat for other services
```

Or run the full stack with Docker (includes API Gateway + React UI):

```bash
docker compose up --build
```

- API Gateway: http://localhost:8080  
- React UI: http://localhost:3000  

### Frontend development

```bash
cd frontend && npm install && npm run dev
```

Opens http://localhost:5173 with API proxy to the gateway.

### Run locally (no Docker)

Requires **~500MB free disk** and Java 17+. Uses H2 in-memory DB (profile `local`).

```bash
# From project root — start core services
mvn spring-boot:run -pl auth-service -Dspring-boot.run.profiles=local \
  -Dspring-boot.run.jvmArguments="-Dnet.bytebuddy.experimental=true" -Dmaven.test.skip=true

# In separate terminals (or use scripts/start-local.sh):
mvn spring-boot:run -pl patient-service,appointment-service,analytics-service,api-gateway \
  -Dspring-boot.run.profiles=local \
  -Dspring-boot.run.jvmArguments="-Dnet.bytebuddy.experimental=true" -Dmaven.test.skip=true

# Frontend
cd frontend && npm install && npm run dev
```

| URL | Service |
|-----|---------|
| http://localhost:8080 | API Gateway |
| http://localhost:5173 | React UI |

Demo login: `demo@hospital.com` / `password123` (register first if needed).

### Run tests

```bash
mvn test
```

### Kubernetes

See [k8s/README.md](k8s/README.md) for manifests and deployment steps.

## API Examples

### Register & Login

```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"patient@hospital.com","password":"password123","firstName":"John","lastName":"Doe","phone":"+1234567890"}'

curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"patient@hospital.com","password":"password123"}'
```

### Register Patient

```bash
curl -X POST http://localhost:8082/api/patients \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john@hospital.com","phone":"+1234567890","bloodGroup":"O+"}'
```

### Book Appointment (Telemedicine)

```bash
curl -X POST http://localhost:8083/api/appointments \
  -H "Content-Type: application/json" \
  -d '{"patientId":1,"doctorId":1,"scheduledAt":"2026-06-10T10:00:00","type":"TELEMEDICINE","reason":"Follow-up"}'
```

### Create Invoice & Pay

```bash
curl -X POST http://localhost:8084/api/billing/invoices \
  -H "Content-Type: application/json" \
  -d '{"patientId":1,"appointmentId":1,"lineItems":[{"description":"Consultation","quantity":1,"unitPrice":150.00}]}'

curl -X POST http://localhost:8084/api/billing/invoices/1/payments \
  -H "Content-Type: application/json" \
  -d '{"amount":150.00,"paymentMethod":"CARD","transactionRef":"TXN-001"}'
```

### Analytics Dashboard

```bash
curl http://localhost:8087/api/analytics/dashboard
curl http://localhost:8087/api/analytics/appointments/daily
curl http://localhost:8087/api/analytics/revenue
curl http://localhost:8087/api/analytics/doctors/utilization
curl http://localhost:8087/api/analytics/export/csv -o dashboard.csv
```

### Staff & Doctor Schedule

```bash
curl http://localhost:8082/api/staff
curl -X POST http://localhost:8082/api/doctors/1/schedule \
  -H "Content-Type: application/json" \
  -d '{"dayOfWeek":"MONDAY","startTime":"09:00","endTime":"17:00","slotDurationMinutes":30}'
```

### Telemedicine Virtual Record

```bash
curl -X POST http://localhost:8083/api/telemedicine/appointments/1/virtual-record \
  -H "Content-Type: application/json" \
  -d '{"sessionNotes":"Stable vitals","durationMinutes":25}'
```

## Kafka Topics

| Topic | Events |
|-------|--------|
| `hospital.user.events` | User registration |
| `hospital.patient.events` | Patient registered |
| `hospital.appointment.events` | Booked, cancelled, reminders |
| `hospital.billing.events` | Payment completed, refunds |
| `hospital.pharmacy.events` | Low stock alerts |

## Project Structure

```
smart-hospital-platform/
├── PROJECT_REPORT.md       # Dataset, tools, EDA, results, future directions
├── common/                 # Shared DTOs, enums, events
├── api-gateway/            # Spring Cloud Gateway + JWT filter
├── frontend/               # React + Vite dashboard
├── k8s/                    # Kubernetes manifests
├── auth-service/
├── patient-service/
├── appointment-service/
├── billing-service/
├── pharmacy-service/
├── notification-service/
├── analytics-service/
├── scripts/init-databases.sql
├── docker-compose.yml
└── .github/workflows/ci.yml
```

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_USER` | hospital | Database user |
| `DB_PASSWORD` | hospital123 | Database password |
| `REDIS_HOST` | localhost | Redis host |
| `KAFKA_BOOTSTRAP` | localhost:9092 | Kafka brokers |
| `JWT_SECRET` | (see application.yml) | JWT signing key |

## License

MIT – Educational / portfolio project.
