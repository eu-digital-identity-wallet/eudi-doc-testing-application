---
name: audit-code-quality
description: >
   "Use when auditing code changes for security vulnerabilities, performance bottlenecks, concurrency issues, 
   logging compliance, and test coverage. Produces a Code Review Scorecard. Do not use for functional correctness review 
   - focus is on NFRs and platform standards."
license: MIT
metadata:
  version: "1.0"
  maintainer: Ermis Team
  last_updated: "2026-08-05"
  categories: code-review, code-quality
  scope: platform:ermis
---

# Audit Code Quality

Use this skill to perform a rigorous NFR audit of code changes in Ermis microservices. This skill is analysis-only - do not modify any code.

---

## Important Guidelines

### DO
- Focus exclusively on the changed code and its immediate impact on surrounding files.
- Use the Traffic Light system: 🔴 Critical, 🟡 Warning, 🟢 Optimization.
- Check alignment with the approved Technical Design Proposal when one exists.
- Verify ErmisLogger compliance on every changed class.
- Flag REST path segments that violate kebab-case naming as 🔴 Critical findings.

### DON'T
- Do not modify any code.
- Do not nitpick stylistic choices unless they violate NFRs or platform conventions.
- Do not expand scope to unchanged files unless they are directly impacted.

---

## Step-by-Step Instructions

1. **Change Validation** - compare the implementation against the approved Technical Design Proposal. Verify every item in the proposal is addressed by the changed code.

2. **Input Validation & DoS Prevention**
   - Verify input validation happens as early as possible (DTO level or Gatekeeper length checks).
   - Audit for CWE-400 (Uncontrolled Resource Consumption): fields accepting large data (Base64, XML) must have strict size limits.
   - Verify content integrity for specific formats (XXE protection in SVG/XML, MIME type checks, HTML sanitisation).

3. **Security Audit** - scan for OWASP Top 10 issues (Injection, Broken Auth, Sensitive Data Exposure, SSRF) in new code.

4. **Concurrency & Thread-Safety Audit**
   - For Double-Checked Locking (DCL): verify `volatile` is present on the field being initialised.
   - Prefer `AtomicReference` over `volatile` + `synchronized` for simple lazy initialisation.
   - Check `synchronized` scope - prefer granular blocks over whole-method synchronisation.
   - Identify potential race conditions or deadlocks in new multi-threaded code paths.

5. **Performance Audit**
   - Identify new N+1 query patterns or inefficient loops.
   - Detect implicit DB triggers in Mappers/DTOs (MapStruct calling getters on Lazy-loaded JPA associations).
   - Check for improper resource handling (unclosed streams, connections).
   - Flag heavy operations inside `@Transactional` blocks.

6. **Test Integrity & Coverage Audit**
    - For security-related code (validators, filters, interceptors): verify 100% branch coverage (if/else/switch).
    - Check boundary conditions (nulls, empty strings, massive payloads, non-existent keys) are explicitly tested.
    - Confirm new code meets the project's minimum coverage threshold (80%) if a JaCoCo/Sonar report is available.
    - Flag near-identical `@Test` methods that share the same assertion logic — these should be consolidated into a `@ParameterizedTest`.

7. **Logging Compliance** - verify against Ermis logging standards:
   - `ErmisLogger` used exclusively; field named `log`; no SLF4J or Lombok `@Slf4j`.
   - No `ERROR` logs in business logic (`*Impl`, `*Service`, `*Controller`, `*Mapper`).
   - No payload data, method arguments, or response bodies in log statements (PII compliance).
   - No log-then-rethrow patterns; no string concatenation in log messages.

8. **Code Duplication Audit**
    - Flag duplicated or near-identical lines repeated within the same file or across changed files.
    - Identify copy-paste patterns in test classes (duplicated setup, assertions, or stubbing logic).
    - Recommend extraction into shared private methods, utility classes, or `@ParameterizedTest` where applicable.

9. **Code Quality** - evaluate readability and adherence to naming conventions available.

10. **Self-Validation** - before presenting the scorecard, confirm:
    - Every finding is backed by a specific line or pattern in the changed code.
    - No finding is a stylistic preference unless it violates a stated NFR.

11. **REST API Compliance** - if the changed code involves REST controllers, APIs, or request/response handling, verify against the following Ermis REST API Guidelines:

    - No sequential database IDs exposed in URLs
    - Every path segment in `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PatchMapping` must use kebab-case matching `^[a-z][a-z\-0-9]*$`
    - This applies to both class-level `@RequestMapping` and method-level annotations
    - Examples:
        - ✅ `/v1/failed-eu-vies-reports`
        - ✅ `/v1/customs-declarations`
        - ❌ `/v1/failedEuViesReports` (camelCase)
        - ❌ `/v1/FailedEuViesReports` (PascalCase)
        - ❌ `/v1/failed_eu_vies_reports` (snake_case)
    - URIs use nouns (resources), not verbs (operations); HTTP verbs define actions
    - Collection names are pluralized (e.g., `/movements` not `/movement`)
    - Resource IDs match `[a-zA-Z0-9:.\_\-/]*`
    - URI depth does not exceed collection/item/collection
    - API is versioned in the URI (e.g., `/v2/movements`)

   **HTTP Methods & Status Codes**
    - `GET`: returns 200 (OK) for found, 404 (Not Found) for missing, 204 (No Content) for empty search results; body is empty in requests
    - `POST`: returns 201 (Created) with `Location` header on success; 400 (Bad Request) for invalid data; non-idempotent
    - `PUT`: returns 201 (Created), 200/204 (Updated), or 409 (Conflict); must be idempotent
    - `PATCH`: only used when partial update provides significant performance gain over PUT
    - Bulk endpoints use `/bulk` suffix

   **Error Handling**
    - Client errors use 4xx codes, server errors use 5xx
    - Error responses include structured error body with `code` and `message` fields
    - Multiple errors aggregated in a single 400 response (not one error per request cycle)
    - No implementation details, stack traces, or database errors exposed in responses
    - Global `@RestControllerAdvice` handles exceptions consistently

   **Search Endpoints**
    - Simple queries with limited parameters use `GET` with query params
    - Complex queries use `POST` with request body (not both for the same resource)
    - `POST` search endpoints used only when no `GET` alternative exists

   **Internationalization**
    - Language selection via `Accept-Language` header (RFC 5646 format)
    - Unsupported language returns 406 (Not Acceptable)
    - Response includes `Content-Language` header
    - Country-specific behavior changes use explicit query/path parameter (not just language header)

   **Documentation**
    - OpenAPI annotations present on REST endpoint interfaces
    - Documentation lives in the `*-adapter-rest-api` module interface, not the controller implementation
---

## Checklist

- [ ] Every finding is backed by a specific line or pattern in the changed code — no general impressions.
- [ ] No finding is a stylistic preference unless it violates a stated NFR.
- [ ] `ErmisLogger` compliance verified on every changed class.
- [ ] No payload data, method arguments, or response bodies appear in log statements.
- [ ] No `ERROR` logs in business logic classes (`*Impl`, `*Service`, `*Controller`, `*Mapper`).
- [ ] Input validation and size limits checked for fields accepting large data.
- [ ] New N+1 query patterns or lazy-load triggers in mappers flagged.
- [ ] Security-related code (validators, filters) has 100% branch coverage.
- [ ] Near-identical `@Test` methods flagged for consolidation into `@ParameterizedTest`.
- [ ] Code duplication flagged across changed files.
- [ ] Approval Status matches the presence or absence of 🔴 findings.
- [ ] REST endpoints: all path segments in @RequestMapping/@GetMapping/@PostMapping etc. use kebab-case (`^[a-z][a-z\-0-9]*$`), no camelCase or PascalCase.
- [ ] REST endpoints: no database IDs exposed in URLs, noun-based URIs, pluralized collections.
- [ ] REST endpoints: correct HTTP status codes per method (GET 200/404/204, POST 201/400, PUT 201/200/204/409).
- [ ] REST endpoints: structured error responses with code/message, no stack traces or implementation details leaked.
- [ ] REST endpoints: OpenAPI documentation present on interface in *-adapter-rest-api module.
- [ ] REST endpoints: URI versioning applied (e.g., /v2/...).

---

## Expected Output

A **Code Review Scorecard** containing:
1. **Approval Status** - `[Approved]` or `[Changes Requested]`
2. **Critical NFR Findings** - grouped by category, each with 🔴/🟡/🟢 rating, file reference, and recommended fix
3. **Test Coverage Audit** - `[Met / Partially Met / Not Met]`
4. **Suggested Refinements** - non-blocking improvements

