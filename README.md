# AI Document Intelligence & RAG Cloud Platform

A production-style **AI + Spring Boot + Microservices + Docker + Kubernetes + Cloud** platform for intelligent document processing, OCR, semantic search, and Retrieval-Augmented Generation (RAG).

The project demonstrates how to build and deploy an enterprise AI application using Java/Spring Boot for business services and Python for AI workloads.

---

## 1. Project Overview

The platform allows users to:

* Register and authenticate
* Upload PDF and image documents
* Extract text using OCR
* Split documents into searchable chunks
* Generate vector embeddings
* Store embeddings in PostgreSQL with pgvector
* Search documents using semantic similarity
* Ask questions about uploaded documents
* Generate answers using an LLM
* Return document sources and page references
* Monitor application health and performance
* Deploy locally using Docker Compose
* Deploy to Kubernetes
* Deploy to a public cloud environment
* Automatically build and deploy through CI/CD

### Main Technologies

| Category         | Technology                         |
| ---------------- | ---------------------------------- |
| Backend          | Java 21                            |
| Framework        | Spring Boot 3.x                    |
| Microservices    | Spring Cloud                       |
| Security         | Spring Security + JWT              |
| Database         | PostgreSQL                         |
| Vector Database  | PostgreSQL + pgvector              |
| Cache            | Redis                              |
| Messaging        | Apache Kafka                       |
| AI Framework     | Spring AI                          |
| OCR              | Python + FastAPI + PaddleOCR       |
| LLM              | OpenAI / Azure OpenAI / Local LLM  |
| Frontend         | React                              |
| Containerization | Docker                             |
| Orchestration    | Kubernetes                         |
| Cloud            | AWS / Azure                        |
| CI/CD            | GitHub Actions                     |
| Monitoring       | Prometheus + Grafana               |
| Testing          | JUnit 5 + Mockito + Testcontainers |

---

# 2. Architecture

```text
                              ┌──────────────────┐
                              │      React       │
                              │    Frontend      │
                              └────────┬─────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │   API Gateway    │
                              │  Spring Cloud    │
                              └────────┬─────────┘
                                       │
                  ┌────────────────────┼────────────────────┐
                  │                    │                    │
                  ▼                    ▼                    ▼
          ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
          │ Auth Service │     │   Document   │     │ RAG Service  │
          │ Spring Boot  │     │   Service    │     │  Spring AI   │
          └──────┬───────┘     └──────┬───────┘     └──────┬───────┘
                 │                    │                    │
                 ▼                    ▼                    ▼
          ┌──────────────┐     ┌──────────────┐     ┌──────────────┐
          │ PostgreSQL   │     │    Kafka     │     │  PostgreSQL  │
          │              │     │              │     │   pgvector   │
          └──────────────┘     └──────┬───────┘     └──────────────┘
                                      │
                                      ▼
                              ┌──────────────────┐
                              │   Python OCR     │
                              │ FastAPI/PaddleOCR│
                              └────────┬─────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │   Embedding      │
                              │     Model        │
                              └────────┬─────────┘
                                       │
                                       ▼
                              ┌──────────────────┐
                              │       LLM        │
                              │ OpenAI / Local   │
                              └──────────────────┘
```

---

# 3. Microservices

The backend is divided into independent services.

```text
backend/
│
├── api-gateway/
├── discovery-server/
├── auth-service/
├── document-service/
├── rag-service/
├── notification-service/
└── common/
```

### API Gateway

Responsible for:

* Request routing
* Authentication
* Authorization
* CORS
* Rate limiting
* Centralized API entry point

Example routes:

```text
/api/auth/**        → auth-service
/api/users/**       → auth-service
/api/documents/**   → document-service
/api/rag/**         → rag-service
```

---

# 4. Authentication

Authentication is implemented using Spring Security and JWT.

```text
Client
  │
  │ POST /api/auth/login
  ▼
Auth Service
  │
  ├── Validate credentials
  │
  └── Generate JWT
          │
          ▼
        Client
          │
          │ Authorization: Bearer <token>
          ▼
      API Gateway
```

Supported roles:

```text
ADMIN
USER
REVIEWER
```

---

# 5. Document Processing

The document processing pipeline is asynchronous.

```text
User
 │
 │ Upload PDF/Image
 ▼
Document Service
 │
 ├── Validate file
 ├── Store metadata
 ├── Store document
 └── Publish Kafka event
             │
             ▼
        OCR Service
             │
             ▼
       Extracted Text
             │
             ▼
          Chunking
             │
             ▼
         Embedding
             │
             ▼
       pgvector Store
             │
             ▼
           READY
```

Document status:

```text
UPLOADED
PROCESSING
OCR_COMPLETED
EMBEDDING_COMPLETED
READY
FAILED
```

---

# 6. RAG Architecture

Retrieval-Augmented Generation is used to answer questions based on the uploaded documents.

## Document ingestion

```text
PDF
 │
 ▼
OCR
 │
 ▼
Text
 │
 ▼
Cleaning
 │
 ▼
Chunking
 │
 ▼
Embedding Model
 │
 ▼
Vector
 │
 ▼
PostgreSQL + pgvector
```

## Question answering

```text
User Question
      │
      ▼
Embedding
      │
      ▼
Vector Similarity Search
      │
      ▼
Top-K Document Chunks
      │
      ▼
Prompt Construction
      │
      ▼
LLM
      │
      ▼
Answer + Sources
```

Example:

```http
POST /api/rag/query
Content-Type: application/json
Authorization: Bearer <JWT>
```

Request:

```json
{
  "documentId": "123",
  "question": "What is the termination period?"
}
```

Response:

```json
{
  "answer": "The termination period is 30 days.",
  "sources": [
    {
      "page": 5,
      "text": "Either party may terminate this agreement with thirty days written notice."
    }
  ]
}
```

---

# 7. Database Design

PostgreSQL stores transactional and document information.

Main tables:

```text
users
documents
document_pages
document_chunks
chat_sessions
chat_messages
audit_logs
```

Example:

```text
users
 ├── id
 ├── username
 ├── email
 ├── password_hash
 ├── role
 └── created_at

documents
 ├── id
 ├── user_id
 ├── file_name
 ├── file_type
 ├── file_size
 ├── storage_path
 ├── status
 ├── created_at
 └── updated_at

document_chunks
 ├── id
 ├── document_id
 ├── page_number
 ├── chunk_text
 ├── embedding
 └── created_at
```

The `embedding` field is stored using PostgreSQL `pgvector`.

---

# 8. Redis

Redis is used for:

* API caching
* Session information
* Rate limiting
* Distributed locks
* Frequently requested RAG results

Example:

```text
GET /api/documents/123
        │
        ▼
      Redis
        │
     Cache Hit?
      /     \
    Yes      No
    │         │
    ▼         ▼
 Response  PostgreSQL
              │
              ▼
            Redis
```

---

# 9. Apache Kafka

Kafka provides asynchronous communication between services.

Topics:

```text
document.uploaded
document.processing
document.ocr.completed
document.embedding.completed
document.failed
notification.created
```

Example:

```text
Document Service
       │
       │ document.uploaded
       ▼
      Kafka
       │
       ▼
   OCR Service
       │
       │ document.ocr.completed
       ▼
      Kafka
       │
       ▼
Embedding Service
```

This architecture prevents long-running AI processing from blocking the document upload API.

---

# 10. Python AI Services

AI-specific workloads are separated from the Java business layer.

```text
ai/
│
├── ocr-service/
│   ├── app/
│   │   ├── main.py
│   │   ├── ocr.py
│   │   └── models.py
│   ├── requirements.txt
│   └── Dockerfile
│
├── embedding-service/
│   ├── app/
│   ├── requirements.txt
│   └── Dockerfile
│
└── llm-service/
    ├── app/
    ├── requirements.txt
    └── Dockerfile
```

OCR technology can include:

```text
PaddleOCR
OpenCV
PyTorch
Transformers
```

---

# 11. Spring AI

The RAG service can use Spring AI for integration with:

* Chat models
* Embedding models
* Vector stores
* Prompt templates
* Retrieval
* Structured AI responses

Conceptually:

```text
Spring Boot
     │
     ▼
 Spring AI
     │
 ┌───┼──────────────┐
 ▼   ▼              ▼
LLM Embedding   Vector Store
```

---

# 12. Docker

Each application is containerized independently.

Example Dockerfile:

```dockerfile
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build:

```bash
mvn clean package -DskipTests
```

Build Docker image:

```bash
docker build -t ai-document-service .
```

Run:

```bash
docker run -p 8080:8080 ai-document-service
```

---

# 13. Docker Compose

Local development uses Docker Compose.

Services:

```text
postgres
redis
kafka
api-gateway
auth-service
document-service
rag-service
ocr-service
frontend
```

Start:

```bash
docker compose up -d
```

Check:

```bash
docker compose ps
```

Stop:

```bash
docker compose down
```

Remove volumes:

```bash
docker compose down -v
```

---

# 14. Kubernetes

The production deployment uses Kubernetes.

```text
infrastructure/kubernetes/
│
├── namespace.yaml
├── configmap.yaml
├── secret.yaml
│
├── api-gateway.yaml
├── auth-service.yaml
├── document-service.yaml
├── rag-service.yaml
├── ocr-service.yaml
│
├── postgres.yaml
├── redis.yaml
├── kafka.yaml
│
├── ingress.yaml
└── hpa.yaml
```

Kubernetes resources:

```text
Namespace
Deployment
Service
ConfigMap
Secret
Ingress
PersistentVolume
PersistentVolumeClaim
HorizontalPodAutoscaler
```

Deploy:

```bash
kubectl apply -f infrastructure/kubernetes/
```

Check:

```bash
kubectl get pods
kubectl get services
kubectl get ingress
```

---

# 15. Cloud Deployment

The application can be deployed to AWS.

Example architecture:

```text
                         AWS
                          │
                          ▼
                    Application Load
                       Balancer
                          │
                          ▼
                         EKS
                          │
          ┌───────────────┼────────────────┐
          │               │                │
          ▼               ▼                ▼
    Spring Boot       Spring Boot      AI Services
          │               │                │
          └───────────────┼────────────────┘
                          │
          ┌───────────────┼────────────────┐
          ▼               ▼                ▼
         RDS          ElastiCache          S3
      PostgreSQL         Redis          Documents
          │
          ▼
       pgvector
```

Recommended AWS services:

```text
EKS              Kubernetes
ECR              Container Registry
RDS              PostgreSQL
S3               Object Storage
ElastiCache      Redis
MSK              Kafka
ALB              Load Balancer
CloudWatch       Monitoring
IAM              Access Control
Secrets Manager  Secret Storage
```

---

# 16. Terraform

Cloud infrastructure can be provisioned using Terraform.

```text
infrastructure/terraform/
│
├── main.tf
├── variables.tf
├── outputs.tf
├── networking.tf
├── security.tf
├── database.tf
├── storage.tf
└── kubernetes.tf
```

Example workflow:

```bash
terraform init
terraform plan
terraform apply
```

Destroy development infrastructure:

```bash
terraform destroy
```

---

# 17. CI/CD

GitHub Actions automatically builds, tests, packages, and deploys the application.

```text
Developer
    │
    ▼
git push
    │
    ▼
GitHub
    │
    ▼
GitHub Actions
    │
    ├── Compile
    ├── Unit Test
    ├── Integration Test
    ├── Security Scan
    ├── Docker Build
    ├── Docker Push
    └── Kubernetes Deployment
```

Example pipeline:

```text
Source Code
    ↓
Maven
    ↓
JUnit
    ↓
Integration Test
    ↓
Docker Build
    ↓
ECR
    ↓
EKS
```

---

# 18. Testing

The project uses multiple testing levels.

## Unit Tests

```text
JUnit 5
Mockito
```

Example:

```text
DocumentServiceTest
RagServiceTest
AuthServiceTest
```

## Integration Tests

Use Testcontainers:

```text
PostgreSQL
Kafka
Redis
```

Example:

```text
DocumentServiceIntegrationTest
RagServiceIntegrationTest
```

## API Tests

Use:

```text
REST Assured
```

## AI Evaluation

Evaluate:

```text
Retrieval accuracy
Answer accuracy
Citation accuracy
Hallucination rate
Response latency
```

---

# 19. Monitoring

Spring Boot Actuator exposes health and metrics.

```text
/actuator/health
/actuator/info
/actuator/metrics
```

Prometheus collects metrics:

```text
Spring Boot
     │
     ▼
Actuator
     │
     ▼
Prometheus
     │
     ▼
Grafana
```

Monitor:

```text
CPU
Memory
HTTP request latency
HTTP error rate
Database connections
Kafka consumer lag
Redis performance
AI response latency
Token usage
RAG retrieval latency
```

---

# 20. Security

Security controls include:

```text
Spring Security
JWT
RBAC
HTTPS
Password hashing
Input validation
File type validation
File size limits
API rate limiting
Secret management
Audit logging
```

Never commit:

```text
API keys
JWT secrets
Database passwords
Cloud credentials
Private certificates
```

Use environment variables or a cloud secret manager.

---

# 21. Configuration

Development configuration:

```text
application.yml
application-dev.yml
application-prod.yml
```

Example:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ai_platform
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

  data:
    redis:
      host: localhost
      port: 6379
```

Production credentials should be injected through Kubernetes Secrets or a cloud secret manager.

---

# 22. Project Directory

```text
ai-cloud-platform/
│
├── backend/
│   ├── api-gateway/
│   ├── discovery-server/
│   ├── auth-service/
│   ├── document-service/
│   ├── rag-service/
│   ├── notification-service/
│   └── common/
│
├── ai/
│   ├── ocr-service/
│   ├── embedding-service/
│   └── llm-service/
│
├── frontend/
│
├── infrastructure/
│   ├── docker/
│   ├── kubernetes/
│   └── terraform/
│
├── .github/
│   └── workflows/
│
├── docs/
│   ├── architecture.md
│   ├── api.md
│   └── deployment.md
│
└── README.md
```

---

# 23. Local Development

## Requirements

Install:

```text
Java 21
Maven 3.9+
Python 3.11+
Node.js 20+
Docker
Docker Compose
Git
```

Optional:

```text
kubectl
Minikube
Kind
Terraform
AWS CLI
```

---

## Clone Repository

```bash
git clone https://github.com/<your-account>/ai-cloud-platform.git

cd ai-cloud-platform
```

---

## Start Infrastructure

```bash
docker compose -f infrastructure/docker/docker-compose.yml up -d
```

Verify:

```bash
docker compose ps
```

---

## Start Spring Boot Services

For example:

```bash
cd backend/auth-service

mvn spring-boot:run
```

Document service:

```bash
cd backend/document-service

mvn spring-boot:run
```

RAG service:

```bash
cd backend/rag-service

mvn spring-boot:run
```

---

## Start OCR Service

```bash
cd ai/ocr-service

python -m venv .venv
```

Linux/macOS:

```bash
source .venv/bin/activate
```

Windows:

```powershell
.venv\Scripts\activate
```

Install dependencies:

```bash
pip install -r requirements.txt
```

Run:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

---

# 24. API Examples

## Register

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "username": "tony",
  "email": "tony@example.com",
  "password": "Password123!"
}
```

---

## Login

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "tony",
  "password": "Password123!"
}
```

---

## Upload Document

```http
POST /api/documents
Authorization: Bearer <JWT>
Content-Type: multipart/form-data
```

Example:

```text
document = contract.pdf
```

Response:

```json
{
  "id": "123",
  "fileName": "contract.pdf",
  "status": "UPLOADED"
}
```

---

## Query Document

```http
POST /api/rag/query
Authorization: Bearer <JWT>
Content-Type: application/json
```

```json
{
  "documentId": "123",
  "question": "What is the termination period?"
}
```

Response:

```json
{
  "answer": "The termination period is 30 days.",
  "sources": [
    {
      "page": 5,
      "text": "Either party may terminate this agreement..."
    }
  ]
}
```

---

# 25. Development Roadmap

## Phase 1 — Spring Boot

* [ ] Create Spring Boot project
* [ ] Configure Maven
* [ ] Create REST API
* [ ] PostgreSQL integration
* [ ] JPA entities
* [ ] Repository layer
* [ ] Service layer
* [ ] Controller layer
* [ ] Global exception handling
* [ ] Validation
* [ ] Swagger/OpenAPI

## Phase 2 — Security

* [ ] Spring Security
* [ ] JWT authentication
* [ ] Role-based authorization
* [ ] Password hashing
* [ ] API security
* [ ] Audit logging

## Phase 3 — Microservices

* [ ] API Gateway
* [ ] Discovery Server
* [ ] Auth Service
* [ ] Document Service
* [ ] RAG Service
* [ ] Notification Service
* [ ] Inter-service communication

## Phase 4 — Docker

* [ ] Dockerfile for each service
* [ ] Docker network
* [ ] PostgreSQL container
* [ ] Redis container
* [ ] Kafka container
* [ ] Docker Compose
* [ ] Health checks

## Phase 5 — AI

* [ ] Python OCR service
* [ ] PaddleOCR
* [ ] Document text extraction
* [ ] Text cleaning
* [ ] Chunking
* [ ] Embedding generation
* [ ] Vector database
* [ ] LLM integration
* [ ] RAG pipeline
* [ ] Source citation

## Phase 6 — Kubernetes

* [ ] Namespace
* [ ] ConfigMap
* [ ] Secret
* [ ] Deployment
* [ ] Service
* [ ] Ingress
* [ ] PersistentVolume
* [ ] HPA
* [ ] Kubernetes monitoring

## Phase 7 — Cloud

* [ ] AWS account configuration
* [ ] VPC
* [ ] EKS
* [ ] ECR
* [ ] RDS
* [ ] S3
* [ ] ElastiCache
* [ ] Load Balancer
* [ ] IAM
* [ ] Secrets Manager

## Phase 8 — DevOps

* [ ] GitHub Actions
* [ ] Automated tests
* [ ] Docker build
* [ ] Image scanning
* [ ] Push to ECR
* [ ] Kubernetes deployment
* [ ] Rollback strategy
* [ ] Monitoring
* [ ] Logging
* [ ] Alerts

---

# 26. Production Architecture Goals

The final system should support:

```text
High Availability
        +
Horizontal Scaling
        +
Asynchronous Processing
        +
Secure Authentication
        +
AI/RAG
        +
Containerization
        +
Kubernetes
        +
Cloud Deployment
        +
CI/CD
        +
Observability
```

---

# 27. Key Interview Topics Demonstrated

This project can be used to demonstrate knowledge of:

### Java

```text
Java 21
OOP
Collections
Streams
Concurrency
Exception Handling
Design Patterns
```

### Spring Boot

```text
Dependency Injection
REST API
Spring Security
Spring Data JPA
Spring Validation
Actuator
Configuration
Profiles
```

### Microservices

```text
API Gateway
Service Discovery
Service-to-Service Communication
Circuit Breaker
Distributed Transactions
Event-Driven Architecture
```

### Database

```text
PostgreSQL
SQL
Indexes
Transactions
Connection Pooling
Query Optimization
pgvector
```

### Messaging

```text
Kafka
Producer
Consumer
Consumer Groups
Partitions
Offsets
Retry
Dead Letter Topics
```

### AI

```text
OCR
Embeddings
Vector Search
RAG
Prompt Engineering
LLM Integration
AI Evaluation
Hallucination Reduction
```

### Docker

```text
Dockerfile
Images
Containers
Networks
Volumes
Docker Compose
Multi-stage Builds
```

### Kubernetes

```text
Pod
Deployment
Service
Ingress
ConfigMap
Secret
HPA
PV/PVC
Rolling Deployment
```

### Cloud

```text
AWS
EKS
ECR
RDS
S3
Redis
IAM
Load Balancer
CloudWatch
```

### DevOps

```text
Git
GitHub Actions
CI/CD
Automated Testing
Container Registry
Security Scanning
Infrastructure as Code
Terraform
```

---

# 28. Resume Description

You can describe the project on your CV as:

> **AI Document Intelligence & RAG Cloud Platform**
> Designed and developed a cloud-native AI document processing platform using Java 21, Spring Boot, Spring Cloud, Spring AI, PostgreSQL/pgvector, Redis, Kafka, Python, Docker and Kubernetes. Implemented JWT-based authentication, asynchronous document processing, OCR, vector embeddings, semantic search and RAG-based question answering. Containerized microservices using Docker and deployed the platform to Kubernetes with CI/CD automation through GitHub Actions. Implemented monitoring using Spring Boot Actuator, Prometheus and Grafana.

---

# 29. Skills Demonstrated

```text
Java
Spring Boot
Spring Cloud
Spring Security
Spring AI
REST API
Microservices
PostgreSQL
pgvector
Redis
Kafka
Python
FastAPI
PaddleOCR
LLM
RAG
Docker
Kubernetes
AWS
Terraform
GitHub Actions
CI/CD
Prometheus
Grafana
```

---

# 30. Target Outcome

The completed project should demonstrate the complete engineering lifecycle:

```text
Business Requirement
       ↓
System Architecture
       ↓
Spring Boot Development
       ↓
Microservices
       ↓
Database
       ↓
AI / RAG
       ↓
Kafka
       ↓
Docker
       ↓
Kubernetes
       ↓
Cloud
       ↓
CI/CD
       ↓
Monitoring
       ↓
Production
```

This makes the project suitable as a **Senior Java / Spring Boot + AI / Cloud / Solution Engineer portfolio project**, rather than a simple Spring Boot CRUD application.

