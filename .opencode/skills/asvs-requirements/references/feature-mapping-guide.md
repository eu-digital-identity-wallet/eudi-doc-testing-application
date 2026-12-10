# Feature-to-ASVS Mapping Guide

This guide maps common web application feature categories to the OWASP ASVS v5.0.0 chapters that apply.

**CRITICAL RULES:**
- This guide tells you WHICH chapters to examine. It does NOT contain requirement IDs.
- NEVER guess or invent requirement IDs. Always read the actual IDs for the individual markdown files for each chapter.
- A requirement ID is hallucinated if it does not exist verbatim in the JSON. When in doubt, skip it.
- Only include requirements at or below the target verification level (L1/L2/L3).

**Verification Levels:**
- **L1 (Basic):** Only requirements with `"L": "1"`
- **L2 (Defined):** Requirements with `"L": "1"` or `"L": "2"`
- **L3 (High):** All requirements (L1, L2, and L3)

---

## ASVS v5.0.0 Chapter Overview

| Chapter | Name | When It Applies |
|---------|------|-----------------|
| V1 | Encoding and Sanitization | Every feature that processes input or produces output |
| V2 | Validation and Business Logic | Every feature that receives input or has multi-step flows |
| V3 | Web Frontend Security | Browser-facing features only. Skip for backend-only APIs. |
| V4 | API and Web Service | REST, GraphQL, WebSocket, and service-to-service endpoints |
| V5 | File Handling | File upload, download, storage, and export features |
| V6 | Authentication | Login, registration, password reset, MFA, SSO |
| V7 | Session Management | Session creation, timeout, termination, and re-auth |
| V8 | Authorization | Role/permission access control, IDOR, data-level auth |
| V9 | Self-contained Tokens | JWT, opaque tokens used for auth or session |
| V10 | OAuth and OIDC | OAuth/OIDC flows, social login, SSO providers |
| V11 | Cryptography | Password hashing, encryption, key management |
| V12 | Secure Communication | TLS, HTTPS, certificate management |
| V13 | Configuration | Deployment config, secrets, info leakage |
| V14 | Data Protection | Sensitive data handling, client-side storage, PII |
| V15 | Secure Coding and Architecture | Dependencies, defensive coding, concurrency |
| V16 | Security Logging and Error Handling | Auth events, error messages, audit logging |
| V17 | WebRTC | Real-time media, WebRTC signaling, TURN servers |

---

## Feature-to-Chapter Mapping

Use this as a starting point. Query the individual files for each chapter to get actual requirement IDs.

### Authentication (Login, Registration, Password Reset, MFA, SSO)
- **V6** (Authentication) — primary chapter, all sections
- **V7** (Session Management) — session creation on login/logout
- **V2** (Validation) — input validation, business logic, anti-automation
- **V12** (Secure Communication) — TLS for credential transmission
- **V11** (Cryptography) — V11.4 ONLY (password hashing). Skip V11.3 (block ciphers) unless the feature performs direct encryption.
- **V14** (Data Protection) — credential data protection
- **V16** (Security Logging) — auth event logging
- **V1** (Encoding) — injection prevention in credential fields
- **V3** (Web Frontend Security) — V3.2.2 (safe text rendering), V3.3.1 (Secure cookies), V3.4.1 (HSTS), V3.5.1 (CSRF tokens), V3.5.3 (POST for sensitive data). Skip V3.2.1 (content context), V3.4.2 (CORS), V3.5.2 (CORS preflight) unless the feature is an API or uses cross-origin requests.
- If JWT used: **V9** (Self-contained Tokens)
- If OAuth/OIDC used: **V10** (OAuth and OIDC)
- **DO NOT include V8** (Authorization) for login-only features. V8 applies to post-authentication access control (RBAC, IDOR, data-level permissions), not to the act of authenticating a user. Only include V8 if the feature explicitly manages roles, permissions, or resource access.

### Authorization (RBAC, Permissions, Admin Panels)
- **V8** (Authorization) — primary chapter, all sections
- **V7** (Session Management) — session handling during auth changes
- **V2** (Validation) — input validation, permission change logic
- **V14** (Data Protection) — data-level access controls
- **V16** (Security Logging) — authorization failure logging

### API Endpoints (REST, GraphQL, WebSocket)
- **V4** (API and Web Service) — primary chapter
- **V1** (Encoding) — injection prevention
- **V2** (Validation) — input validation, request sequencing
- **V8** (Authorization) — API access control
- **V12** (Secure Communication) — TLS for API traffic
- **V16** (Security Logging) — API request logging
- If JWT used: **V9** (Self-contained Tokens)
- If OAuth-protected: **V10** (OAuth and OIDC)

### File Upload and Download
- **V5** (File Handling) — primary chapter, all sections
- **V1** (Encoding) — content sanitization, CSV injection
- **V2** (Validation) — file type/size validation
- **V14** (Data Protection) — uploaded data protection
- **V16** (Security Logging) — file operation logging

### User Profile and Data Management
- **V14** (Data Protection) — primary chapter
- **V8** (Authorization) — data-level and field-level access
- **V6** (Authentication) — auth for sensitive changes
- **V7** (Session Management) — re-auth for sensitive changes
- **V1** (Encoding) — input/output encoding
- **V2** (Validation) — input validation, update flow integrity

### Payment and Transaction Features
- **V2** (Validation) — business logic, sequential flows
- **V14** (Data Protection) — payment data protection
- **V16** (Security Logging) — transaction logging
- **V11** (Cryptography) — encryption for payment data
- **V12** (Secure Communication) — TLS for payment traffic
- **V8** (Authorization) — transaction authorization
- **V1** (Encoding) — injection prevention

### Search and Filtering
- **V1** (Encoding) — injection prevention (SQL, NoSQL)
- **V2** (Validation) — input validation, query limits
- **V14** (Data Protection) — search result data masking
- **V8** (Authorization) — search result filtering by permissions
- **V16** (Security Logging) — search activity logging

### Notification and Messaging
- **V1** (Encoding) — message content sanitization
- **V2** (Validation) — rate limiting, input validation
- **V14** (Data Protection) — message content protection
- **V16** (Security Logging) — notification event logging

### Integration and Webhooks
- **V4** (API and Web Service) — HTTP validation
- **V1** (Encoding) — SSRF prevention
- **V12** (Secure Communication) — TLS for outbound calls
- **V13** (Configuration) — backend communication config
- **V16** (Security Logging) — integration event logging

### Reporting and Export
- **V5** (File Handling) — file download safety
- **V14** (Data Protection) — exported data protection
- **V8** (Authorization) — report access control
- **V1** (Encoding) — CSV injection prevention
- **V16** (Security Logging) — export event logging

### Real-time Features (Chat, Streaming)
- **V4** (API and Web Service) — WebSocket security
- **V1** (Encoding) — injection in real-time messages
- **V7** (Session Management) — session handling for real-time
- **V12** (Secure Communication) — WSS/TLS
- If WebRTC: **V17** (WebRTC)

### Admin and Configuration
- **V8** (Authorization) — admin access control
- **V13** (Configuration) — all sections
- **V16** (Security Logging) — admin activity logging
- **V6** (Authentication) — MFA for admin accounts
- **V11** (Cryptography) — key management
- **V15** (Secure Coding) — dependency management

### Rich Text and Content Editing
- **V1** (Encoding) — HTML sanitization, XSS prevention
- **V2** (Validation) — content input validation
- **V3** (Web Frontend Security) — content rendering safety
- **V14** (Data Protection) — content data protection

---

## Cross-Chapter Patterns

Some features inherently span multiple chapters:

1. **Auth → Session → Authorization:** Any authentication feature must also consider session management (V7) and post-auth access control (V8)
2. **API → Auth → Session → Authorization:** API endpoints require authentication, session handling, and authorization checks
3. **File Upload → Sanitization → Data Protection:** File handling requires content sanitization (V1), input validation (V2), and data protection (V14)
4. **Payment → Business Logic → Data Protection → Logging:** Payment features require sequential business logic (V2), data protection (V14), and audit logging (V16)
5. **Admin → Auth → Authorization → Logging → Configuration:** Admin features touch authentication (V6), authorization (V8), logging (V16), and configuration (V13)

---

## Frontend vs Backend Scope

| Scope | Skip These Chapters |
|-------|-------------------|
| **Backend-only** (internal API, background job) | V3 (Web Frontend Security) |
| **Frontend-only** (static page, no backend calls) | V4.2 (HTTP smuggling), V13 (Configuration) |
