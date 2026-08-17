# AI Document Intelligence & RAG Cloud Platform

# System Architecture

## 1. Overview

The AI Document Intelligence & RAG Cloud Platform is a cloud-native enterprise application designed to process business documents, extract text using OCR, generate vector embeddings, perform semantic retrieval, and answer user questions using Retrieval-Augmented Generation (RAG).

The system combines:

* Java 21
* Spring Boot
* Spring Cloud
* Spring Security
* Spring AI
* PostgreSQL
* PostgreSQL pgvector
* Redis
* Apache Kafka
* Python
* FastAPI
* PaddleOCR
* LLM services
* React
* Docker
* Kubernetes
* AWS
* Terraform
* GitHub Actions
* Prometheus
* Grafana

The architecture separates business services from AI processing services and uses asynchronous messaging for long-running document processing.

---

# 2. Architectural Goals

The main goals are:

1. Build a production-style Spring Boot application.
2. Apply microservice architecture.
3. Separate AI workloads from business services.
4. Support asynchronous document processing.
5. Implement RAG-based document question answering.
6. Provide secure REST APIs.
7. Containerize all services using Docker.
8. Deploy services to Kubernetes.
9. Support cloud deployment.
10. Implement CI/CD.
11. Provide monitoring and observability.
12. Make individual services horizontally scalable.

---

# 3. High-Level Architecture

```text
                                  Internet
                                     |
                                     v
                              +-------------+
                              |    React    |
                              |  Frontend   |
                              +------+------+
                                     |
                                  HTTPS
                                     |
                                     v
                              +-------------+
                              | API Gateway |
                              |Spring Cloud |
                              +------+------+
                                     |
              +----------------------+----------------------+
              |                      |                      |
              v                      v                      v
       +-------------+        +-------------+        +-------------+
       |    Auth     |        |  Document   |        |     RAG     |
       |   Service   |        |   Service   |        |   Service   |
       +------+------+        +------+------+        +------+------+
              |                      |                      |
              |                      |                      |
              v                      v                      v
        +-----------+          +-----------+          +-----------+
        |PostgreSQL |          |   Kafka   |          | pgvector  |
        +-----------+          +-----+-----+          +-----------+
                                     |
                                     v
                              +-------------+
                              | OCR Service |
                              |   FastAPI   |
                              +------+------+
                                     |
                                     v
                              +-------------+
                              |  Embedding  |
                              |   Service   |
                              +------+------+
                                     |
                                     v
                              +-------------+
                              |     LLM     |
                              +-------------+

              +-----------------------------------+
              |              Redis                |
              | Cache / Rate Limit / Lock / Data |
              +-----------------------------------+
```

---

# 4. Logical Components

The platform contains the following major components.

## 4.1 Frontend

Technology:

```text
React
JavaScript / TypeScript
HTML
CSS
```

Responsibilities:

* User registration
* Login
* Document upload
* Document listing
* Processing status
* Document search
* RAG question answering
* Chat history
* Source display
* Administrative functions

The frontend communicates only with the API Gateway.

---

# 5. API Gateway

Technology:

```text
Spring Cloud Gateway
Spring Security
```

The API Gateway is the single entry point for external API requests.

Example:

```text
/api/auth/**
/api/users/**
/api/documents/**
/api/rag/**
/api/notifications/**
```

Responsibilities:

* Routing
* Authentication
* Authorization
* CORS
* Rate limiting
* Request logging
* Correlation ID propagation
* Centralized security policy

Example:

```text
Client
  |
  v
API Gateway
  |
  +---- /api/auth ------> Auth Service
  |
  +---- /api/documents -> Document Service
  |
  +---- /api/rag -------> RAG Service
```

---

# 6. Discovery Server

The Discovery Server allows services to discover each other dynamically.

Possible technology:

```text
Spring Cloud Netflix Eureka
```

Example:

```text
AUTH-SERVICE
DOCUMENT-SERVICE
RAG-SERVICE
NOTIFICATION-SERVICE
```

Services register themselves with the discovery server.

```text
                    Discovery Server
                         |
        +----------------+----------------+
        |                |                |
        v                v                v
   Auth Service    Document Service   RAG Service
```

In a Kubernetes environment, Kubernetes Service DNS can replace Eureka.

---

# 7. Authentication Service

The Auth Service manages:

* User registration
* Login
* Password hashing
* JWT generation
* JWT validation
* Refresh tokens
* Roles
* User account management

Roles:

```text
USER
REVIEWER
ADMIN
```

Authentication flow:

```text
Client
  |
  | username/password
  v
Auth Service
  |
  | validate
  v
PostgreSQL
  |
  | valid
  v
JWT
  |
  v
Client
```

Subsequent requests:

```text
Authorization: Bearer <JWT>
```

---

# 8. Document Service

The Document Service manages the document lifecycle.

Responsibilities:

* Upload
* Metadata management
* File validation
* Document status
* Document ownership
* Document deletion
* Processing requests
* Audit information

Example lifecycle:

```text
UPLOADED
   |
   v
PROCESSING
   |
   v
OCR_COMPLETED
   |
   v
EMBEDDING_COMPLETED
   |
   v
READY
```

Failure:

```text
PROCESSING
   |
   v
FAILED
```

---

# 9. Object Storage

Original documents should not normally be stored directly inside PostgreSQL.

Instead:

```text
PostgreSQL
    |
    +-- metadata

Object Storage
    |
    +-- PDF
    +-- images
    +-- original files
```

Cloud deployment can use:

```text
Amazon S3
```

Example object key:

```text
documents/{userId}/{documentId}/contract.pdf
```

---

# 10. Kafka Architecture

Kafka provides asynchronous communication.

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
       |
       | document.uploaded
       v
     Kafka
       |
       v
 OCR Consumer
       |
       | document.ocr.completed
       v
     Kafka
       |
       v
Embedding Consumer
```

Advantages:

* Loose coupling
* Retry
* Scalability
* Asynchronous processing
* Failure isolation
* Event-driven architecture

---

# 11. OCR Service

Technology:

```text
Python
FastAPI
PaddleOCR
OpenCV
```

The OCR Service receives document images or document processing requests and extracts text.

Pipeline:

```text
PDF/Image
   |
   v
Image preprocessing
   |
   v
PaddleOCR
   |
   v
Text
   |
   v
Page-level result
```

Example result:

```json
{
  "documentId": "123",
  "pages": 10,
  "text": "Agreement between...",
  "confidence": 0.97
}
```

---

# 12. Text Processing

Extracted text is cleaned before embedding.

Processing steps:

```text
Raw OCR
   |
   v
Remove noise
   |
   v
Normalize whitespace
   |
   v
Detect pages
   |
   v
Split paragraphs
   |
   v
Chunk text
```

Example:

```text
Original document
        |
        v
Page 1
Page 2
Page 3
        |
        v
Paragraphs
        |
        v
Chunks
```

---

# 13. Chunking

Large documents are divided into smaller chunks.

Example:

```text
Document
  |
  +-- Chunk 1
  +-- Chunk 2
  +-- Chunk 3
  +-- Chunk 4
  +-- Chunk 5
```

Each chunk contains metadata:

```text
chunk_id
document_id
page_number
chunk_text
embedding
created_at
```

Chunk size and overlap should be configurable.

Example:

```text
chunk size: 500-1000 tokens
overlap: 50-150 tokens
```

The actual values should be tuned based on document type and retrieval quality.

---

# 14. Embedding Service

The Embedding Service converts text into numerical vectors.

```text
Text
 |
 v
Embedding Model
 |
 v
Vector
```

Example:

```text
"This agreement may be terminated..."
        |
        v
[0.021, -0.112, 0.884, ...]
```

Vectors are stored in PostgreSQL using pgvector.

---

# 15. Vector Database

PostgreSQL + pgvector is used for semantic search.

Conceptually:

```text
document_chunks
--------------------------------
id
document_id
page_number
chunk_text
embedding vector
```

Query:

```text
User Question
      |
      v
Question Embedding
      |
      v
Vector Similarity Search
      |
      v
Top-K Chunks
```

The system can use cosine similarity or another supported vector distance metric.

---

# 16. RAG Service

The RAG Service is responsible for:

* Question processing
* Embedding generation
* Vector retrieval
* Context construction
* Prompt generation
* LLM invocation
* Source extraction
* Answer generation

Architecture:

```text
Question
   |
   v
Embedding
   |
   v
Vector Search
   |
   v
Top-K Context
   |
   v
Prompt
   |
   v
LLM
   |
   v
Answer
   |
   v
Sources
```

---

# 17. RAG Prompt Strategy

The system should instruct the LLM to answer using retrieved context.

Example:

```text
You are an enterprise document analysis assistant.

Answer the user's question using only the
provided document context.

If the information is not present in the
context, say that the information could not
be found in the document.

Do not invent facts.

Return the answer together with the source
page numbers.
```

This reduces hallucination.

---

# 18. Redis Architecture

Redis is used for:

```text
Caching
Rate limiting
Distributed locks
Session-related data
Frequently requested results
```

Example:

```text
GET /api/documents/123
        |
        v
      Redis
        |
     Hit?
    /    \
  Yes     No
  |        |
  v        v
Return   PostgreSQL
           |
           v
         Redis
```

---

# 19. Database Architecture

Main relational entities:

```text
User
Document
DocumentPage
DocumentChunk
ChatSession
ChatMessage
AuditLog
```

Relationships:

```text
User
 |
 +----< Document
          |
          +----< DocumentPage
          |
          +----< DocumentChunk

User
 |
 +----< ChatSession
          |
          +----< ChatMessage

User
 |
 +----< AuditLog
```

---

# 20. Docker Architecture

Each service is packaged as a Docker image.

```text
Docker Images
 |
 +-- api-gateway
 +-- auth-service
 +-- document-service
 +-- rag-service
 +-- notification-service
 +-- ocr-service
 +-- frontend
```

Infrastructure containers:

```text
PostgreSQL
Redis
Kafka
```

Docker Compose provides local development.

---

# 21. Kubernetes Architecture

Production deployment uses Kubernetes.

```text
Kubernetes Cluster
 |
 +-- ingress
 |
 +-- api-gateway
 |
 +-- auth-service
 |
 +-- document-service
 |
 +-- rag-service
 |
 +-- ocr-service
 |
 +-- notification-service
 |
 +-- redis
 |
 +-- kafka
 |
 +-- PostgreSQL
```

Each application service has:

```text
Deployment
Service
ConfigMap
Secret
```

External traffic enters through:

```text
Ingress
   |
   v
API Gateway
```

---

# 22. Kubernetes Scaling

Stateless services can be horizontally scaled.

Example:

```text
document-service
      |
      +---- Pod 1
      +---- Pod 2
      +---- Pod 3
```

Horizontal Pod Autoscaler can scale according to CPU, memory, or custom metrics.

Example:

```text
Minimum replicas: 2
Maximum replicas: 10
```

---

# 23. Cloud Architecture

AWS deployment:

```text
                         Internet
                            |
                            v
                      Route 53 / DNS
                            |
                            v
                         ALB
                            |
                            v
                          EKS
                            |
             +--------------+--------------+
             |              |              |
             v              v              v
        API Gateway    Document Service   RAG
             |              |              |
             +--------------+--------------+
                            |
             +--------------+--------------+
             |              |              |
             v              v              v
            RDS            S3          ElastiCache
        PostgreSQL       Documents        Redis
                            |
                            v
                          Kafka
```

---

# 24. Security Architecture

Security layers:

```text
Internet
   |
   v
HTTPS
   |
   v
Load Balancer
   |
   v
API Gateway
   |
   v
JWT Validation
   |
   v
Role Authorization
   |
   v
Microservice
   |
   v
Database
```

Security principles:

* Least privilege
* Defense in depth
* Secure secrets
* Encryption in transit
* Encryption at rest
* Input validation
* File validation
* RBAC
* Audit logging

---

# 25. Observability

Monitoring architecture:

```text
Application
    |
    v
Spring Boot Actuator
    |
    v
Prometheus
    |
    v
Grafana
```

Logs:

```text
Application
    |
    v
Centralized Logging
    |
    v
OpenSearch / ELK
```

Important metrics:

```text
HTTP requests
HTTP errors
Response time
CPU
Memory
JVM
Database connections
Kafka lag
Redis performance
OCR processing time
RAG retrieval time
LLM response time
```

---

# 26. CI/CD Architecture

```text
Developer
   |
   v
Git Push
   |
   v
GitHub
   |
   v
GitHub Actions
   |
   +-- Build
   +-- Unit Test
   +-- Integration Test
   +-- Security Scan
   +-- Docker Build
   |
   v
Container Registry
   |
   v
Kubernetes
   |
   v
Production
```

---

# 27. Failure Handling

The system should handle failures gracefully.

Examples:

```text
OCR failure
   |
   v
Retry
   |
   v
Dead Letter Topic
   |
   v
Manual investigation
```

LLM failure:

```text
LLM unavailable
     |
     v
Retry with backoff
     |
     v
Fallback model/provider
     |
     v
Return controlled error
```

Database failure:

```text
Database unavailable
        |
        v
Connection pool retry
        |
        v
Circuit breaker
        |
        v
Service unavailable response
```

---

# 28. Scalability

The architecture supports independent scaling.

For example:

```text
OCR workload increases
        |
        v
Scale OCR Pods
```

RAG workload increases:

```text
RAG requests increase
        |
        v
Scale RAG Pods
```

Document uploads increase:

```text
Uploads increase
        |
        v
Kafka queue increases
        |
        v
Add document/OCR consumers
```

This avoids scaling the entire platform unnecessarily.

---

# 29. Design Principles

The implementation should follow:

```text
SOLID
Clean Architecture
Separation of Concerns
Dependency Injection
12-Factor Application Principles
RESTful API Design
Event-Driven Architecture
Stateless Services
Least Privilege Security
Infrastructure as Code
```

---

# 30. Architecture Decision Summary

| Requirement    | Solution              |
| -------------- | --------------------- |
| Business APIs  | Spring Boot           |
| API routing    | Spring Cloud Gateway  |
| Authentication | Spring Security + JWT |
| Database       | PostgreSQL            |
| Vector search  | pgvector              |
| Cache          | Redis                 |
| Messaging      | Kafka                 |
| OCR            | Python + PaddleOCR    |
| RAG            | Spring AI             |
| LLM            | Cloud/local provider  |
| Containers     | Docker                |
| Orchestration  | Kubernetes            |
| Cloud          | AWS                   |
| Infrastructure | Terraform             |
| CI/CD          | GitHub Actions        |
| Metrics        | Prometheus            |
| Visualization  | Grafana               |
| Logs           | OpenSearch / ELK      |

---

# 31. Conclusion

The architecture provides a complete enterprise AI platform that combines traditional backend engineering with modern AI and cloud-native technologies.

The key architectural characteristics are:

```text
Spring Boot
    +
Microservices
    +
Kafka
    +
AI / RAG
    +
PostgreSQL / pgvector
    +
Redis
    +
Docker
    +
Kubernetes
    +
Cloud
    +
CI/CD
    +
Observability
```

The system is designed to be extensible, scalable, secure, observable, and suitable for production-oriented development.

