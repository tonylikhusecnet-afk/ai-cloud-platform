# AI Document Intelligence & RAG Cloud Platform

# Deployment Guide

## 1. Overview

This document describes how to deploy the AI Document Intelligence & RAG Cloud Platform in:

1. Local development
2. Docker Compose
3. Kubernetes
4. AWS
5. CI/CD

The recommended deployment path is:

```text
Local Development
       ↓
Docker Compose
       ↓
Kubernetes
       ↓
AWS EKS
       ↓
CI/CD Production
```

---

# 2. Prerequisites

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

For Kubernetes:

```text
kubectl
Minikube or Kind
```

For AWS:

```text
AWS CLI
Terraform
kubectl
eksctl
```

Verify:

```bash
java -version
mvn -version
python --version
node --version
docker --version
docker compose version
kubectl version --client
terraform version
aws --version
```

---

# 3. Clone the Repository

```bash
git clone https://github.com/<your-account>/ai-cloud-platform.git

cd ai-cloud-platform
```

---

# 4. Environment Variables

Create a development environment configuration.

Example:

```text
DB_USERNAME=ai_user
DB_PASSWORD=change_me

JWT_SECRET=change_me

REDIS_HOST=localhost
REDIS_PORT=6379

KAFKA_BOOTSTRAP_SERVERS=localhost:9092

LLM_API_KEY=change_me
```

Never commit production secrets to Git.

---

# 5. Local PostgreSQL

Run PostgreSQL:

```bash
docker run -d \
  --name ai-postgres \
  -e POSTGRES_DB=ai_platform \
  -e POSTGRES_USER=ai_user \
  -e POSTGRES_PASSWORD=change_me \
  -p 5432:5432 \
  postgres:16
```

Verify:

```bash
docker ps
```

---

# 6. Enable pgvector

Use a PostgreSQL image containing pgvector or install the pgvector extension.

Example SQL:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Verify:

```sql
SELECT extname
FROM pg_extension
WHERE extname = 'vector';
```

---

# 7. Redis

Start Redis:

```bash
docker run -d \
  --name ai-redis \
  -p 6379:6379 \
  redis:7
```

Test:

```bash
docker exec -it ai-redis redis-cli ping
```

Expected:

```text
PONG
```

---

# 8. Kafka

Kafka can be deployed locally through Docker Compose.

Example architecture:

```text
Kafka
 |
 +-- document.uploaded
 +-- document.ocr.completed
 +-- document.embedding.completed
 +-- document.failed
```

Start:

```bash
docker compose up -d kafka
```

Check:

```bash
docker compose ps
```

---

# 9. Docker Compose Deployment

The recommended local deployment uses:

```text
infrastructure/docker/docker-compose.yml
```

Start:

```bash
docker compose \
  -f infrastructure/docker/docker-compose.yml \
  up -d
```

Check:

```bash
docker compose \
  -f infrastructure/docker/docker-compose.yml \
  ps
```

View logs:

```bash
docker compose \
  -f infrastructure/docker/docker-compose.yml \
  logs -f
```

View a specific service:

```bash
docker compose \
  -f infrastructure/docker/docker-compose.yml \
  logs -f document-service
```

Stop:

```bash
docker compose \
  -f infrastructure/docker/docker-compose.yml \
  down
```

Remove volumes:

```bash
docker compose \
  -f infrastructure/docker/docker-compose.yml \
  down -v
```

---

# 10. Build Spring Boot Services

Build all services individually.

Example:

```bash
cd backend/auth-service

mvn clean package
```

Document service:

```bash
cd backend/document-service

mvn clean package
```

RAG service:

```bash
cd backend/rag-service

mvn clean package
```

---

# 11. Build Docker Images

Example:

```bash
docker build \
  -t ai-auth-service:1.0.0 \
  backend/auth-service
```

Document service:

```bash
docker build \
  -t ai-document-service:1.0.0 \
  backend/document-service
```

RAG service:

```bash
docker build \
  -t ai-rag-service:1.0.0 \
  backend/rag-service
```

OCR:

```bash
docker build \
  -t ai-ocr-service:1.0.0 \
  ai/ocr-service
```

---

# 12. Test Docker Images

Run:

```bash
docker run \
  --rm \
  -p 8081:8080 \
  ai-auth-service:1.0.0
```

Health check:

```bash
curl http://localhost:8081/actuator/health
```

Expected:

```json
{
  "status": "UP"
}
```

---

# 13. Docker Registry

For production, images should be pushed to a container registry.

Examples:

```text
AWS ECR
Azure Container Registry
GitHub Container Registry
Docker Hub
```

Example image naming:

```text
<registry>/ai/auth-service:1.0.0
<registry>/ai/document-service:1.0.0
<registry>/ai/rag-service:1.0.0
<registry>/ai/ocr-service:1.0.0
```

---

# 14. Kubernetes Local Deployment

Create a namespace:

```bash
kubectl apply \
  -f infrastructure/kubernetes/namespace.yaml
```

Check:

```bash
kubectl get namespaces
```

Expected:

```text
ai-platform
```

---

# 15. Kubernetes ConfigMap

Apply:

```bash
kubectl apply \
  -f infrastructure/kubernetes/configmap.yaml
```

Check:

```bash
kubectl get configmap -n ai-platform
```

ConfigMaps should contain non-sensitive configuration only.

---

# 16. Kubernetes Secrets

Create secrets:

```bash
kubectl create secret generic ai-platform-secrets \
  -n ai-platform \
  --from-literal=DB_USERNAME=ai_user \
  --from-literal=DB_PASSWORD=change_me \
  --from-literal=JWT_SECRET=change_me \
  --from-literal=LLM_API_KEY=change_me
```

Check:

```bash
kubectl get secrets -n ai-platform
```

Do not store actual production credentials in Git.

---

# 17. Deploy PostgreSQL

```bash
kubectl apply \
  -f infrastructure/kubernetes/postgres.yaml
```

Check:

```bash
kubectl get pods -n ai-platform
```

Check service:

```bash
kubectl get svc -n ai-platform
```

---

# 18. Deploy Redis

```bash
kubectl apply \
  -f infrastructure/kubernetes/redis.yaml
```

Verify:

```bash
kubectl get pods -n ai-platform
```

---

# 19. Deploy Kafka

```bash
kubectl apply \
  -f infrastructure/kubernetes/kafka.yaml
```

Verify:

```bash
kubectl get pods -n ai-platform
```

---

# 20. Deploy Spring Boot Services

Apply:

```bash
kubectl apply \
  -f infrastructure/kubernetes/api-gateway.yaml

kubectl apply \
  -f infrastructure/kubernetes/auth-service.yaml

kubectl apply \
  -f infrastructure/kubernetes/document-service.yaml

kubectl apply \
  -f infrastructure/kubernetes/rag-service.yaml
```

Check:

```bash
kubectl get deployments -n ai-platform
```

Check pods:

```bash
kubectl get pods -n ai-platform
```

---

# 21. Deploy OCR Service

```bash
kubectl apply \
  -f infrastructure/kubernetes/ocr-service.yaml
```

Check:

```bash
kubectl get pods -n ai-platform
```

---

# 22. Kubernetes Services

Check:

```bash
kubectl get services -n ai-platform
```

Expected architecture:

```text
api-gateway
auth-service
document-service
rag-service
ocr-service
redis
kafka
postgres
```

---

# 23. Ingress

Apply:

```bash
kubectl apply \
  -f infrastructure/kubernetes/ingress.yaml
```

Check:

```bash
kubectl get ingress -n ai-platform
```

Example:

```text
api.example.com
```

Traffic:

```text
Internet
   |
   v
Ingress
   |
   v
API Gateway
   |
   v
Microservices
```

---

# 24. Horizontal Pod Autoscaler

Apply:

```bash
kubectl apply \
  -f infrastructure/kubernetes/hpa.yaml
```

Check:

```bash
kubectl get hpa -n ai-platform
```

Example:

```text
NAME              MINPODS   MAXPODS
document-service  2         10
rag-service       2         10
ocr-service       2         10
```

---

# 25. Kubernetes Health Checks

Each Spring Boot service should provide:

```text
/actuator/health
```

Kubernetes should use:

```text
livenessProbe
readinessProbe
startupProbe
```

Example concept:

```yaml
livenessProbe:
  httpGet:
    path: /actuator/health
    port: 8080

readinessProbe:
  httpGet:
    path: /actuator/health
    port: 8080
```

---

# 26. Rolling Deployment

Update the image:

```bash
kubectl set image deployment/document-service \
  document-service=<registry>/ai/document-service:1.1.0 \
  -n ai-platform
```

Watch:

```bash
kubectl rollout status \
  deployment/document-service \
  -n ai-platform
```

---

# 27. Rollback

If deployment fails:

```bash
kubectl rollout undo \
  deployment/document-service \
  -n ai-platform
```

Check:

```bash
kubectl rollout history \
  deployment/document-service \
  -n ai-platform
```

---

# 28. AWS Architecture

Production deployment can use:

```text
AWS
 |
 +-- Route 53
 |
 +-- Application Load Balancer
 |
 +-- EKS
 |
 +-- ECR
 |
 +-- RDS PostgreSQL
 |
 +-- S3
 |
 +-- ElastiCache Redis
 |
 +-- MSK Kafka
 |
 +-- CloudWatch
 |
 +-- IAM
 |
 +-- Secrets Manager
```

---

# 29. AWS VPC

The recommended production network contains:

```text
VPC
 |
 +-- Public Subnets
 |     |
 |     +-- Load Balancer
 |
 +-- Private Subnets
       |
       +-- EKS Nodes
       +-- RDS
       +-- Redis
```

Application workloads should not expose databases directly to the public Internet.

---

# 30. AWS ECR

Create repositories:

```text
ai-auth-service
ai-document-service
ai-rag-service
ai-ocr-service
ai-api-gateway
```

Authenticate Docker:

```bash
aws ecr get-login-password \
  --region <region> \
  | docker login \
  --username AWS \
  --password-stdin <account>.dkr.ecr.<region>.amazonaws.com
```

Tag:

```bash
docker tag ai-document-service:1.0.0 \
  <account>.dkr.ecr.<region>.amazonaws.com/ai-document-service:1.0.0
```

Push:

```bash
docker push \
  <account>.dkr.ecr.<region>.amazonaws.com/ai-document-service:1.0.0
```

---

# 31. AWS EKS

Create or provision the EKS cluster using Terraform or another approved infrastructure tool.

Example conceptual configuration:

```text
Cluster:
  Name: ai-platform
  Kubernetes: supported current version
  Nodes:
    minimum: 2
    maximum: 10
```

Connect:

```bash
aws eks update-kubeconfig \
  --region <region> \
  --name ai-platform
```

Verify:

```bash
kubectl get nodes
```

---

# 32. AWS RDS

Create PostgreSQL RDS in a private subnet.

Recommended:

```text
Database: PostgreSQL
Multi-AZ: Production
Encryption: Enabled
Backups: Enabled
Public access: Disabled
```

Application configuration:

```text
DB_HOST=<RDS endpoint>
DB_PORT=5432
DB_NAME=ai_platform
```

---

# 33. AWS S3

Create a private bucket:

```text
ai-platform-documents
```

Objects:

```text
documents/
    {userId}/
        {documentId}/
            contract.pdf
```

Security:

```text
Block Public Access = Enabled
Encryption = Enabled
Versioning = Recommended
Lifecycle Rules = Recommended
```

Applications should access S3 using IAM roles rather than hard-coded access keys.

---

# 34. AWS Redis

Use ElastiCache for production Redis.

Purpose:

```text
Cache
Rate limiting
Distributed locks
Temporary application state
```

Redis should be placed inside the private network.

---

# 35. AWS Kafka

Production Kafka can use Amazon MSK.

Topics:

```text
document.uploaded
document.processing
document.ocr.completed
document.embedding.completed
document.failed
notification.created
```

Configure:

```text
Replication
Partitions
Retention
Encryption
Authentication
Monitoring
```

---

# 36. Terraform Deployment

Directory:

```text
infrastructure/terraform/
```

Initialize:

```bash
terraform init
```

Format:

```bash
terraform fmt -recursive
```

Validate:

```bash
terraform validate
```

Plan:

```bash
terraform plan
```

Apply:

```bash
terraform apply
```

Review the plan carefully before applying production changes.

---

# 37. Terraform Modules

Recommended structure:

```text
terraform/
 |
 +-- main.tf
 +-- variables.tf
 +-- outputs.tf
 |
 +-- modules/
       |
       +-- vpc/
       +-- eks/
       +-- rds/
       +-- s3/
       +-- redis/
       +-- iam/
```

Architecture:

```text
Terraform
   |
   +-- VPC
   +-- EKS
   +-- RDS
   +-- S3
   +-- Redis
   +-- IAM
```

---

# 38. CI/CD Pipeline

GitHub Actions workflow:

```text
Git Push
   |
   v
Checkout
   |
   v
Compile
   |
   v
Unit Tests
   |
   v
Integration Tests
   |
   v
Security Scan
   |
   v
Docker Build
   |
   v
Push Image
   |
   v
Deploy Kubernetes
   |
   v
Smoke Test
```

---

# 39. CI Pipeline

Example stages:

```text
build
test
package
docker
security
```

Maven:

```bash
mvn clean verify
```

Docker:

```bash
docker build -t ai-document-service:${GITHUB_SHA} .
```

---

# 40. Deployment Pipeline

Production deployment should use controlled environments:

```text
Development
     |
     v
Testing
     |
     v
Staging
     |
     v
Production
```

Production deployment can require manual approval.

---

# 41. Database Migration

Use Flyway or Liquibase.

Recommended:

```text
db/migration/
 |
 +-- V1__create_users.sql
 +-- V2__create_documents.sql
 +-- V3__create_document_chunks.sql
 +-- V4__create_chat_tables.sql
 +-- V5__create_audit_logs.sql
```

Never manually modify production schema without recording the change through the migration system.

---

# 42. Production Configuration

Use Spring profiles:

```text
application.yml
application-dev.yml
application-test.yml
application-prod.yml
```

Start production profile:

```bash
java \
  -jar application.jar \
  --spring.profiles.active=prod
```

Kubernetes:

```yaml
env:
  - name: SPRING_PROFILES_ACTIVE
    value: prod
```

---

# 43. Secrets Management

Development:

```text
Environment variables
```

Kubernetes:

```text
Kubernetes Secrets
```

AWS:

```text
AWS Secrets Manager
```

Secrets include:

```text
Database password
JWT secret
LLM API key
OAuth credentials
Cloud credentials
```

Do not store secrets in:

```text
Git
README
Dockerfile
application.yml
source code
```

---

# 44. Logging

Application logs should include:

```text
timestamp
service
level
traceId
requestId
userId where appropriate
message
exception
```

Example:

```text
2026-08-14T10:00:00Z
document-service
INFO
traceId=abc123
Document processing started
documentId=doc-123
```

Avoid logging:

```text
Passwords
JWT tokens
API keys
Sensitive document contents
Personal information unless required
```

---

# 45. Monitoring

Deploy:

```text
Prometheus
Grafana
```

Monitor:

```text
JVM
CPU
Memory
HTTP latency
HTTP errors
Database connections
Kafka lag
Redis
OCR latency
Embedding latency
LLM latency
RAG retrieval latency
```

---

# 46. Smoke Tests

After deployment:

```bash
curl https://api.example.com/actuator/health
```

Expected:

```json
{
  "status": "UP"
}
```

Test login:

```bash
curl -X POST \
  https://api.example.com/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test",
    "password": "Password123!"
  }'
```

Test document upload:

```bash
curl -X POST \
  https://api.example.com/api/v1/documents \
  -H "Authorization: Bearer <JWT>" \
  -F "file=@contract.pdf"
```

Test RAG:

```bash
curl -X POST \
  https://api.example.com/api/v1/rag/query \
  -H "Authorization: Bearer <JWT>" \
  -H "Content-Type: application/json" \
  -d '{
    "documentId": "doc-123",
    "question": "What is the termination period?"
  }'
```

---

# 47. Troubleshooting

## Pod not starting

Check:

```bash
kubectl get pods -n ai-platform
```

Then:

```bash
kubectl describe pod <pod-name> -n ai-platform
```

Logs:

```bash
kubectl logs <pod-name> -n ai-platform
```

---

# 48. ImagePullBackOff

Check:

```bash
kubectl describe pod <pod-name> -n ai-platform
```

Possible causes:

```text
Wrong image name
Wrong image tag
Registry authentication
Missing imagePullSecret
Image does not exist
```

---

# 49. CrashLoopBackOff

Check:

```bash
kubectl logs <pod-name> \
  -n ai-platform \
  --previous
```

Typical causes:

```text
Invalid configuration
Database unavailable
Missing secret
Invalid environment variable
Application startup failure
```

---

# 50. Database Connection Failure

Check:

```text
DB_HOST
DB_PORT
DB_USERNAME
DB_PASSWORD
DB_NAME
```

Verify:

```bash
kubectl get secret -n ai-platform
```

Check PostgreSQL:

```bash
kubectl get pods -n ai-platform
```

---

# 51. Kafka Failure

Check:

```bash
kubectl get pods -n ai-platform
```

Check logs:

```bash
kubectl logs <kafka-pod> -n ai-platform
```

Verify:

```text
KAFKA_BOOTSTRAP_SERVERS
Topic name
Consumer group
Network connectivity
Authentication
```

---

# 52. RAG Failure

Check the complete pipeline:

```text
Document
   |
   v
OCR
   |
   v
Text
   |
   v
Chunking
   |
   v
Embedding
   |
   v
pgvector
   |
   v
Retrieval
   |
   v
LLM
```

Verify that:

```text
OCR completed
Chunks created
Embeddings generated
Vectors stored
Vector search returns results
LLM service available
```

---

# 53. Production Deployment Checklist

```text
- [ ] DNS configured
- [ ] HTTPS certificate configured
- [ ] Load balancer configured
- [ ] Kubernetes cluster available
- [ ] Container images pushed
- [ ] PostgreSQL configured
- [ ] pgvector enabled
- [ ] S3 configured
- [ ] Redis configured
- [ ] Kafka configured
- [ ] Secrets configured
- [ ] IAM permissions configured
- [ ] Database migrations completed
- [ ] Kubernetes manifests applied
- [ ] Ingress configured
- [ ] HPA configured
- [ ] Health checks configured
- [ ] Monitoring enabled
- [ ] Logging enabled
- [ ] Backup configured
- [ ] CI/CD configured
- [ ] Smoke tests passed
```

---

# 54. Backup Strategy

PostgreSQL:

```text
Automated backups
Point-in-time recovery
Retention policy
```

S3:

```text
Versioning
Lifecycle policies
Cross-region backup where required
```

Kafka:

```text
Replication
Retention
Recovery strategy
```

Production backup policies should be defined according to business RPO/RTO requirements.

---

# 55. Disaster Recovery

The system should define:

```text
RPO - Recovery Point Objective
RTO - Recovery Time Objective
```

Recovery components:

```text
Database backup
Object storage backup
Container images
Infrastructure as Code
Kubernetes manifests
Secrets backup/recovery process
```

Terraform allows infrastructure to be recreated from code.

---

# 56. Deployment Strategy

Recommended production strategy:

```text
Blue/Green
or
Rolling Deployment
```

For normal service updates:

```text
Version 1.0
    |
    v
Version 1.1
    |
    v
Rolling update
    |
    v
Health checks
    |
    v
Production
```

For high-risk changes:

```text
Canary Deployment
```

Example:

```text
95% traffic → v1
5% traffic  → v2
```

If v2 is stable:

```text
50% → v2
100% → v2
```

---

# 57. Security Deployment Checklist

```text
- [ ] HTTPS enabled
- [ ] Database private
- [ ] Redis private
- [ ] Kafka private
- [ ] S3 public access blocked
- [ ] IAM least privilege
- [ ] Secrets Manager configured
- [ ] JWT secret secured
- [ ] Container image scanning enabled
- [ ] Dependency scanning enabled
- [ ] Kubernetes RBAC configured
- [ ] Network policies configured
- [ ] Audit logs enabled
- [ ] Sensitive logs disabled
```

---

# 58. Complete Deployment Flow

The complete production flow is:

```text
Developer
   |
   v
GitHub
   |
   v
GitHub Actions
   |
   +-- Maven Build
   +-- Unit Test
   +-- Integration Test
   +-- Security Scan
   +-- Docker Build
   |
   v
AWS ECR
   |
   v
AWS EKS
   |
   +-----------------------------+
   |                             |
   v                             v
Spring Boot                    Python AI
Services                       Services
   |                             |
   +-------------+---------------+
                 |
                 v
              Kafka
                 |
       +---------+---------+
       |         |         |
       v         v         v
      RDS       Redis      S3
       |
       v
   pgvector
       |
       v
      RAG
       |
       v
      LLM
```

---

# 59. Recommended Deployment Sequence

Follow this order:

```text
1. PostgreSQL
2. pgvector
3. Redis
4. Kafka
5. Object Storage
6. Auth Service
7. Document Service
8. OCR Service
9. Embedding Service
10. RAG Service
11. API Gateway
12. Frontend
13. Ingress
14. Monitoring
15. CI/CD
16. Autoscaling
```

---

# 60. Final Production Validation

Before declaring the system production-ready, validate:

```text
Authentication
      ↓
Authorization
      ↓
Document Upload
      ↓
Kafka Event
      ↓
OCR
      ↓
Text Extraction
      ↓
Chunking
      ↓
Embedding
      ↓
pgvector
      ↓
RAG Retrieval
      ↓
LLM
      ↓
Answer
      ↓
Source Citation
      ↓
Audit Log
      ↓
Monitoring
```

The final deployment should provide:

```text
High Availability
+
Horizontal Scalability
+
Secure APIs
+
Asynchronous Processing
+
AI/RAG
+
Containerization
+
Kubernetes
+
Cloud Infrastructure
+
CI/CD
+
Monitoring
+
Backup
+
Disaster Recovery
```

---

# 61. Production Readiness

The project should be considered production-ready only after the following have been validated:

```text
Application Tests
Infrastructure Tests
Security Tests
Load Tests
Failure Recovery Tests
Database Recovery Tests
Kafka Recovery Tests
RAG Quality Tests
Monitoring Tests
Deployment Rollback Tests
```

The deployment architecture is designed so that the same application can progress from:

```text
Developer Laptop
       ↓
Docker Compose
       ↓
Local Kubernetes
       ↓
AWS EKS
       ↓
Production CI/CD
```

without requiring a fundamental redesign of the application.
