---
name: analyze-idempotency-readiness
description: >
  Use when auditing Kafka consumers (*KafkaHandler classes) in an Ermis microservice to determine whether
  they are safe to re-deliver — i.e., idempotent. Detects missing idempotency guards, incorrect guard
  placement, unsafe ack ordering, and absent unit tests for the idempotency path. Produces a readiness
  report per consumer. Analysis only — no code is modified. Do not use for implementing idempotency
  (use design-technical-solutions followed by execute-technical-designs instead). Do not use for
  auditing REST endpoints or Kafka producers.
license: MIT
metadata:
  version: "1.0"
  maintainer: Ermis Team
  last_updated: "2026-08-05"
  categories: kafka, reliability
  scope: platform:ermis
---

# Analyze Idempotency Readiness

Use this skill to audit all Kafka consumers in a target Ermis microservice and determine whether each one is safe to re-deliver without causing duplicate side effects. This skill is analysis-only — no code is modified.

---

## Important Guidelines

### DO
- Scope the audit to a single named microservice at a time.
- Classify every `*KafkaHandler` class found in `*.adapter.inbound.kafka` as Ready, Partial, or Not Ready.
- Distinguish between the two approved idempotency approaches and flag any deviation.
- Verify that `ack.acknowledge()` is always called regardless of whether the event was a duplicate.
- Verify that unit tests cover both the "first delivery" and "duplicate delivery" paths for every consumer that has an idempotency guard.

### DON'T
- Do not modify any source file.
- Do not suggest adding new Maven dependencies.
- Do not flag consumers whose topic is inherently idempotent by design (e.g., full-state replacement topics) without evidence that the consumer itself is not guarded.
- Do not write a report file to disk — present findings in the conversation. Offer to write a file only if the user requests it.

---

## Required Input

A microservice name must be provided before analysis begins. If not provided, ask the user before proceeding.

---

## Approved Idempotency Approaches

Two approaches are used in the Ermis platform. Both are correct; mixing them in the same consumer is a finding.

### Approach A — Domain-owned idempotency service
- A `*IdempotencyService` interface lives in `*-core` and declares `hasEventBeenAlreadyProcessed(DomainEvent)`.
- The implementation checks a domain repository for the event ID; if absent, saves it and returns `false`; if present, returns `true`.
- The consumer (or the core service it delegates to) calls `if (!idempotencyService.hasEventBeenAlreadyProcessed(domainEvent)) { ... }` before any side-effecting logic.
- `ack.acknowledge()` is called unconditionally after the guard — not inside the `if` block.

### Approach B — Platform interceptor idempotency
- `KafkaConfiguration` wires a `ConsumerAwareRecordInterceptorImpl` backed by `IdempotencyContextStoreTwoStepAccessService`.
- The interceptor handles deduplication transparently before the handler method is invoked.
- No explicit guard is needed inside the handler method itself.
- Presence of the interceptor in `KafkaConfiguration` counts as coverage for all consumers in that microservice.

---

## Step-by-Step Instructions

1. **Confirm input** — verify a microservice name has been provided. If not, ask before proceeding.

2. **Locate all consumers** — find every class in `{microservice}-adapter/src/main/java/**/adapter/inbound/kafka/` that carries `@KafkaListener`. Include both `*KafkaHandler` and older `*Consumer` naming.

3. **Detect Approach B at microservice level** — check `KafkaConfiguration` (or equivalent `@Configuration` class) in the adapter module for `ConsumerAwareRecordInterceptorImpl` wired with `IdempotencyContextStoreTwoStepAccessService`. If present, all consumers in the microservice inherit platform-level deduplication; classify each as **Ready (Approach B)** unless they also contain explicit domain-level guards (note both).

4. **For each consumer not covered by Approach B**, inspect the handler method and any core service it delegates to:
   - Is there a call to `*IdempotencyService.hasEventBeenAlreadyProcessed(...)` before any write or side-effecting operation? → **Approach A guard present**.
   - Is the guard in the correct location? Acceptable locations: inside the handler method itself, or inside the first core service method called by the handler. Flag if the guard appears after a write operation.
   - Is `ack.acknowledge()` called unconditionally (outside the `if` block)? Flag if `ack.acknowledge()` is inside the `if` block or missing entirely.

5. **Check for swallowed exceptions** — flag any `catch (Exception e) { logger.warn(...) }` block that prevents the exception from propagating, as it defeats Kafka retry and can mask idempotency failures.

6. **Verify unit test coverage** — for each consumer classified as Ready (Approach A), check whether a `*UT` test class exists that:
   - Mocks the idempotency service returning `false` (first delivery) and verifies the side-effecting method is called.
   - Mocks the idempotency service returning `true` (duplicate) and verifies the side-effecting method is **not** called.
   - Verifies `ack.acknowledge()` is called in both scenarios.

7. **Self-Validation** — before presenting the report, confirm:
   - Every consumer in scope is classified — none skipped.
   - Every finding references a specific class name, method, and line pattern.
   - Every classification (Ready / Partial / Not Ready) is backed by evidence from the source code.
   - No code modifications were made.

---

## Classification Rules

| Classification | Criteria |
|---|---|
| ✅ Ready | Approach A guard present and correctly placed, `ack` unconditional, unit tests cover both paths — OR — Approach B interceptor wired in `KafkaConfiguration` |
| 🟡 Partial | Guard present but `ack` is conditional, or guard placement is after a write, or unit tests missing for duplicate path |
| 🔴 Not Ready | No guard and no Approach B interceptor detected |

---

## Checklist

- [ ] A microservice name was provided before analysis began.
- [ ] Every `@KafkaListener` class in `*.adapter.inbound.kafka` is classified — none skipped.
- [ ] Approach B interceptor presence checked in `KafkaConfiguration` before inspecting individual consumers.
- [ ] Every finding references a specific class name and code pattern — no general impressions.
- [ ] `ack.acknowledge()` placement verified for every consumer with a guard.
- [ ] Exception-swallowing `catch` blocks flagged where present.
- [ ] Unit test coverage verified for every Approach A consumer.
- [ ] No source files were modified.

---

## Expected Output

Presented in the conversation (not written to disk unless requested):

```
## Idempotency Readiness Report — {microservice}

### Platform interceptor (Approach B)
KafkaConfiguration: ConsumerAwareRecordInterceptorImpl wired — [Present / Absent]

### Consumer Findings

| Consumer class | Classification | Finding |
|---|---|---|
| FooEventKafkaHandler | ✅ Ready | Approach B interceptor covers this consumer |
| BarEventKafkaHandler | ✅ Ready | Approach A guard in BarIdempotencyService.hasEventBeenAlreadyProcessed(); ack unconditional; UT covers both paths |
| BazEventKafkaHandler | 🟡 Partial | Guard present but ack.acknowledge() is inside the if-block (line 47) — duplicate events will not be acknowledged |
| QuxEventKafkaHandler | 🔴 Not Ready | No idempotency guard found; no Approach B interceptor detected |

### Summary
Ready: 2 | Partial: 1 | Not Ready: 1
```
