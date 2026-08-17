# AI Document Intelligence & RAG Cloud Platform

# API Documentation

## 1. API Overview

The platform exposes REST APIs through the API Gateway.

Base URL:

```text
http://localhost:8080
```

Production example:

```text
https://api.example.com
```

All protected endpoints require:

```http
Authorization: Bearer <JWT>
```

Content type:

```http
Content-Type: application/json
```

File upload endpoints use:

```http
Content-Type: multipart/form-data
```

---

# 2. API Versioning

The API uses versioned paths:

```text
/api/v1/auth
/api/v1/users
/api/v1/documents
/api/v1/rag
/api/v1/notifications
```

Example:

```text
POST /api/v1/auth/login
```

---

# 3. Authentication API

## 3.1 Register

```http
POST /api/v1/auth/register
```

Request:

```json
{
  "username": "tony",
  "email": "tony@example.com",
  "password": "Password123!"
}
```

Response:

```http
201 Created
```

```json
{
  "id": "1001",
  "username": "tony",
  "email": "tony@example.com",
  "role": "USER"
}
```

Validation:

```text
username: required
email: required and valid
password: minimum security requirements
```

---

# 4. Login

```http
POST /api/v1/auth/login
```

Request:

```json
{
  "username": "tony",
  "password": "Password123!"
}
```

Response:

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

---

# 5. Refresh Token

```http
POST /api/v1/auth/refresh
```

Request:

```json
{
  "refreshToken": "..."
}
```

Response:

```json
{
  "accessToken": "...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

---

# 6. Logout

```http
POST /api/v1/auth/logout
```

Header:

```http
Authorization: Bearer <JWT>
```

Response:

```http
204 No Content
```

---

# 7. Current User

```http
GET /api/v1/users/me
```

Header:

```http
Authorization: Bearer <JWT>
```

Response:

```json
{
  "id": "1001",
  "username": "tony",
  "email": "tony@example.com",
  "role": "USER"
}
```

---

# 8. Document API

## 8.1 Upload Document

```http
POST /api/v1/documents
```

Header:

```http
Authorization: Bearer <JWT>
```

Request:

```text
multipart/form-data

file = contract.pdf
```

Allowed examples:

```text
PDF
PNG
JPEG
JPG
```

Response:

```http
201 Created
```

```json
{
  "id": "doc-123",
  "fileName": "contract.pdf",
  "contentType": "application/pdf",
  "size": 182930,
  "status": "UPLOADED",
  "createdAt": "2026-08-14T10:00:00Z"
}
```

---

# 9. List Documents

```http
GET /api/v1/documents
```

Query parameters:

```text
page
size
status
sort
```

Example:

```http
GET /api/v1/documents?page=0&size=20&status=READY
```

Response:

```json
{
  "content": [
    {
      "id": "doc-123",
      "fileName": "contract.pdf",
      "status": "READY"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

---

# 10. Get Document

```http
GET /api/v1/documents/{documentId}
```

Example:

```http
GET /api/v1/documents/doc-123
```

Response:

```json
{
  "id": "doc-123",
  "fileName": "contract.pdf",
  "status": "READY",
  "size": 182930,
  "createdAt": "2026-08-14T10:00:00Z",
  "updatedAt": "2026-08-14T10:02:00Z"
}
```

---

# 11. Delete Document

```http
DELETE /api/v1/documents/{documentId}
```

Response:

```http
204 No Content
```

Only the document owner or an administrator can delete the document.

---

# 12. Process Document

```http
POST /api/v1/documents/{documentId}/process
```

Response:

```json
{
  "documentId": "doc-123",
  "status": "PROCESSING",
  "message": "Document processing has started."
}
```

Processing is asynchronous.

---

# 13. Document Status

```http
GET /api/v1/documents/{documentId}/status
```

Response:

```json
{
  "documentId": "doc-123",
  "status": "EMBEDDING_COMPLETED",
  "progress": 90
}
```

Possible status values:

```text
UPLOADED
PROCESSING
OCR_COMPLETED
EMBEDDING_COMPLETED
READY
FAILED
```

---

# 14. Document Text

```http
GET /api/v1/documents/{documentId}/text
```

Response:

```json
{
  "documentId": "doc-123",
  "pages": [
    {
      "pageNumber": 1,
      "text": "Agreement between..."
    },
    {
      "pageNumber": 2,
      "text": "The parties agree..."
    }
  ]
}
```

---

# 15. RAG API

## 15.1 Ask a Question

```http
POST /api/v1/rag/query
```

Request:

```json
{
  "documentId": "doc-123",
  "question": "What is the termination period?"
}
```

Response:

```json
{
  "answer": "The termination period is 30 days.",
  "confidence": 0.94,
  "sources": [
    {
      "documentId": "doc-123",
      "page": 5,
      "text": "Either party may terminate this agreement with thirty days written notice.",
      "score": 0.91
    }
  ]
}
```

---

# 16. Multi-Document RAG

The platform can support querying multiple documents.

```http
POST /api/v1/rag/query
```

Request:

```json
{
  "documentIds": [
    "doc-123",
    "doc-456",
    "doc-789"
  ],
  "question": "Which contract has the longest termination period?"
}
```

Response:

```json
{
  "answer": "Contract doc-789 has the longest termination period at 90 days.",
  "sources": [
    {
      "documentId": "doc-789",
      "page": 12,
      "score": 0.93
    }
  ]
}
```

---

# 17. Chat API

## Create Chat Session

```http
POST /api/v1/chat/sessions
```

Request:

```json
{
  "documentId": "doc-123",
  "title": "Contract Review"
}
```

Response:

```json
{
  "id": "session-123",
  "title": "Contract Review",
  "documentId": "doc-123"
}
```

---

# 18. Send Chat Message

```http
POST /api/v1/chat/sessions/{sessionId}/messages
```

Request:

```json
{
  "message": "What are the payment terms?"
}
```

Response:

```json
{
  "messageId": "msg-1001",
  "answer": "The payment terms require payment within 30 days.",
  "sources": [
    {
      "page": 8,
      "score": 0.89
    }
  ]
}
```

---

# 19. Chat History

```http
GET /api/v1/chat/sessions/{sessionId}/messages
```

Response:

```json
{
  "sessionId": "session-123",
  "messages": [
    {
      "role": "USER",
      "message": "What are the payment terms?"
    },
    {
      "role": "ASSISTANT",
      "message": "Payment is required within 30 days."
    }
  ]
}
```

---

# 20. Search API

Semantic document search:

```http
POST /api/v1/documents/search
```

Request:

```json
{
  "query": "termination agreement",
  "topK": 10
}
```

Response:

```json
{
  "results": [
    {
      "documentId": "doc-123",
      "page": 5,
      "text": "Either party may terminate...",
      "score": 0.94
    }
  ]
}
```

---

# 21. Notification API

Get notifications:

```http
GET /api/v1/notifications
```

Example response:

```json
{
  "notifications": [
    {
      "id": "notification-1",
      "type": "DOCUMENT_READY",
      "message": "contract.pdf is ready for analysis.",
      "read": false
    }
  ]
}
```

---

# 22. Health API

The API Gateway exposes:

```http
GET /actuator/health
```

Example:

```json
{
  "status": "UP"
}
```

Detailed health:

```http
GET /actuator/health
```

Example:

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP"
    },
    "redis": {
      "status": "UP"
    }
  }
}
```

---

# 23. Error Response

All APIs should return a consistent error structure.

Example:

```json
{
  "timestamp": "2026-08-14T10:00:00Z",
  "status": 404,
  "error": "DOCUMENT_NOT_FOUND",
  "message": "Document doc-123 was not found.",
  "path": "/api/v1/documents/doc-123",
  "traceId": "a72b8c9d"
}
```

---

# 24. HTTP Status Codes

| Status | Meaning                                  |
| ------ | ---------------------------------------- |
| 200    | Successful request                       |
| 201    | Resource created                         |
| 202    | Asynchronous request accepted            |
| 204    | Successful request without response body |
| 400    | Invalid request                          |
| 401    | Authentication required                  |
| 403    | Access denied                            |
| 404    | Resource not found                       |
| 409    | Resource conflict                        |
| 413    | File too large                           |
| 422    | Validation failure                       |
| 429    | Rate limit exceeded                      |
| 500    | Internal server error                    |
| 502    | Upstream service failure                 |
| 503    | Service unavailable                      |

---

# 25. Pagination

List APIs use:

```text
page
size
sort
```

Example:

```http
GET /api/v1/documents?page=0&size=20&sort=createdAt,desc
```

Response:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5
}
```

---

# 26. Authentication Header

Protected APIs require:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Never send tokens as query parameters.

---

# 27. RBAC

Permissions:

| API                 | USER | REVIEWER | ADMIN |
| ------------------- | ---: | -------: | ----: |
| Upload document     |  Yes |      Yes |   Yes |
| Read own document   |  Yes |      Yes |   Yes |
| Delete own document |  Yes |      Yes |   Yes |
| Review documents    |   No |      Yes |   Yes |
| Manage users        |   No |       No |   Yes |
| Audit logs          |   No |       No |   Yes |

---

# 28. API Security

The API layer implements:

```text
JWT
RBAC
HTTPS
CORS
Rate limiting
Input validation
File validation
Request size limits
Audit logging
```

File upload validation should check:

```text
Filename
MIME type
File extension
File size
File content
Malware/security scanning where required
```

---

# 29. Idempotency

Operations that may be retried should support idempotency where appropriate.

Example:

```http
Idempotency-Key: 2f3a1e9c-...
```

This is especially useful for:

```text
Document processing
Payment-like operations
External AI requests
Notification operations
```

---

# 30. API Documentation

OpenAPI/Swagger should be enabled during development.

Example:

```text
http://localhost:8080/swagger-ui.html
```

or:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

---

# 31. API Sequence Example

Complete document processing flow:

```text
1. POST /auth/login
        |
        v
2. JWT returned
        |
        v
3. POST /documents
        |
        v
4. Document uploaded
        |
        v
5. Kafka event
        |
        v
6. OCR processing
        |
        v
7. Text extraction
        |
        v
8. Chunking
        |
        v
9. Embedding
        |
        v
10. pgvector storage
        |
        v
11. Document READY
        |
        v
12. POST /rag/query
        |
        v
13. Vector retrieval
        |
        v
14. LLM
        |
        v
15. Answer + sources
```

---

# 32. Example curl Commands

Login:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "tony",
    "password": "Password123!"
  }'
```

Upload:

```bash
curl -X POST http://localhost:8080/api/v1/documents \
  -H "Authorization: Bearer <JWT>" \
  -F "file=@contract.pdf"
```

Query:

```bash
curl -X POST http://localhost:8080/api/v1/rag/query \
  -H "Authorization: Bearer <JWT>" \
  -H "Content-Type: application/json" \
  -d '{
    "documentId": "doc-123",
    "question": "What is the termination period?"
  }'
```

---

# 33. API Design Principles

The APIs follow:

```text
RESTful resources
Consistent HTTP status codes
JSON responses
Versioned APIs
JWT authentication
RBAC authorization
Pagination
Validation
Consistent error responses
Correlation IDs
Idempotency where required
```

---

# 34. Future APIs

Potential future features:

```text
POST /api/v1/documents/{id}/summarize
POST /api/v1/documents/{id}/translate
POST /api/v1/documents/{id}/compare
POST /api/v1/documents/{id}/classify
POST /api/v1/documents/{id}/extract
POST /api/v1/rag/stream
GET  /api/v1/audit-logs
```

These can extend the platform without changing the fundamental architecture.

