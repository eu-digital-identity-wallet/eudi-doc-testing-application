---
name: apply-hex-design-to-kafka-producer
description: >
  Use when an existing Kafka producer in an Ermis microservice violates hexagonal architecture — missing port interface
  in core, wrong package placement, inline mapping, hardcoded topics, or payload logging. Audits the producer and
  applies all corrections. Do not use for writing a new producer from scratch — use write-kafka-producers instead.
  Do not use for Kafka consumers — use enhance-kafka-consumers instead.
license: MIT
metadata:
  version: "1.0"
  maintainer: Ermis Team
  last_updated: "2026-08-05"
  categories: hexagonal, kafka
  scope: platform:ermis
---

# Apply Hexagonal Design to Kafka Producer

Use this skill to bring an existing Kafka producer into full compliance with the hexagonal architecture pattern used
across Ermis microservices. Covers port interface placement, package correction, MapStruct mapper introduction,
ErmisEvent construction, topic/sourceId externalisation, and PII-safe logging.

Do not use this skill to write a new producer from scratch — use `write-kafka-producers` instead.
Do not use this skill for Kafka consumers — use `enhance-kafka-consumers` instead.

---

## Important Guidelines

### DO
- Place the port interface in `*-core` at `…core.port.outbound.messaging` (or `…core.port.outbound.kafka` if that
  sub-package already exists in the microservice).
- Place the implementation in `*-adapter` at `…adapter.outbound.kafka`.
- Use `@RequiredArgsConstructor` for constructor injection on the implementation class.
- Use a MapStruct mapper (in `…adapter.outbound.mapper` or `…adapter.mapper`) to convert the domain object to the
  shared contract DTO before serialising.
- Declare `JSON_CONVERTER` as `private static final JsonConverter JSON_CONVERTER = JsonConverterFactory.getDefaultJsonConverter();`.
- Set all six required `ErmisEvent` fields: `eventId`, `businessKey`, `eventType`, `creationDate`, `payload`, `sourceId`.
- Read topic name and `sourceId` from the adapter `@ConfigurationProperties` bean.
- Use `ProducerRecord<String, ErmisEvent>` — never the `kafkaTemplate.send(topic, key, value)` overload.

### DON'T
- Do not log the payload or any domain event field contents (PII compliance).
- Do not hardcode topic names or source IDs.
- Do not catch exceptions — let them propagate.
- Do not import Spring, Kafka, or adapter classes into the `*-core` port interface.
- Do not inject the `*ProducerImpl` concrete class anywhere — always inject the port interface.
- Do not refactor unrelated code in the same commit.

---

## Pre-Implementation Filter

Before making any change, confirm the target is an **existing** producer class (`*ProducerImpl`) that has at least one
of the following violations:

| Violation | How to detect |
|---|---|
| Missing port interface in `*-core` | No corresponding `*Producer.java` in `…core.port.outbound` |
| Wrong package | Impl is under `adapter.service` or any package other than `adapter.outbound.kafka` |
| No MapStruct mapper | Domain→DTO conversion done inline with `new ContractDTO()` |
| `JSON_CONVERTER` not static final | Field is injected or instantiated per call |
| Topic hardcoded | String literal in `new ProducerRecord<>(...)` |
| Payload logged | `log.info/debug` with event or record as argument |
| Core service injects `*ProducerImpl` directly | `@Autowired` or constructor param typed to the `Impl` |

If none of these violations exist, the producer already complies — stop and report.

---

## Step-by-Step Instructions

1. **Audit the target producer** — read the existing `*ProducerImpl.java` and list every violation from the table
   above. Read the core service(s) that inject it. Do not modify anything yet.

2. **Ensure the port interface exists in `*-core`** — if absent, create `{Name}Producer.java` in
   `…core.port.outbound.messaging` (or the existing `…core.port.outbound.kafka` sub-package):
   - No Spring or adapter imports.
   - Single method signature using only domain types as parameters.
   - No `throws` clause unless the existing callers already declare it.

3. **Fix the implementation package** — if the impl is not in `…adapter.outbound.kafka`, move it there. Update the
   `package` declaration and all import references in callers.

4. **Introduce or validate the MapStruct mapper** — if domain→DTO conversion is done inline:
   - Create `{Name}Mapper.java` in `…adapter.outbound.mapper` (or `…adapter.mapper` if that is the convention in
     this microservice).
   - Single method: `{ContractDTO} domainToDTO({DomainObject} domain)`.
   - Inject the mapper into the producer via constructor.
   - Replace inline mapping with a call to `{name}Mapper.domainToDTO(event)`.

5. **Fix `JSON_CONVERTER`** — if it is not `private static final`, change it to:
   ```java
   private static final JsonConverter JSON_CONVERTER = JsonConverterFactory.getDefaultJsonConverter();
   ```
   Remove any injected `JsonConverter` field.

6. **Verify all six `ErmisEvent` fields are set** — confirm `eventId`, `businessKey`, `eventType`, `creationDate`,
   `payload`, `sourceId` are all populated. Add any missing fields. Use
   `LocalDateTime.now().toInstant(ZoneOffset.UTC).toEpochMilli()` for `creationDate`.

7. **Externalise topic and sourceId** — replace any hardcoded string with a getter on the adapter
   `@ConfigurationProperties` bean. Add the field to the properties class if absent.

8. **Remove payload logging** — delete any `log.info/debug/warn` statement that passes the event, record, or payload
   as an argument. Structural logging (method entry/exit) is handled by the `KafkaListenerLoggingAspect` interceptor;
   no explicit log statement is needed in the producer.

9. **Fix callers in `*-core`** — for every service that injects the `*ProducerImpl` concrete class, replace the
   constructor parameter type with the port interface. Verify the `@RequiredArgsConstructor` chain still resolves.

10. **Build and self-validate** — run `mvn clean install -DskipITs` for the affected microservice module. Fix any
    failures. Then work through the [Checklist](#checklist) item by item before declaring done.

---

## Checklist

- [ ] Port interface exists in `*-core` at `…core.port.outbound.messaging` (or `…core.port.outbound.kafka`); no Spring/adapter imports.
- [ ] Implementation is in `*-adapter` at `…adapter.outbound.kafka`; annotated `@Component`.
- [ ] Implementation uses `@RequiredArgsConstructor` for constructor injection — no field injection.
- [ ] `JSON_CONVERTER` is `private static final JsonConverter JSON_CONVERTER = JsonConverterFactory.getDefaultJsonConverter();`.
- [ ] MapStruct mapper exists in `…adapter.outbound.mapper` (or `…adapter.mapper`) with a `domainToDTO` method; injected into the producer.
- [ ] All six `ErmisEvent` fields set: `eventId`, `businessKey`, `eventType`, `creationDate`, `payload`, `sourceId`.
- [ ] `ProducerRecord<String, ErmisEvent>` used; topic and `sourceId` read from `@ConfigurationProperties` — no hardcoded strings.
- [ ] No payload or domain event fields logged.
- [ ] No exceptions caught.
- [ ] All core services inject the port interface, not the `*ProducerImpl` class.
- [ ] `mvn clean install -DskipITs` passes with no failures.

---

## Expected Output

- Port interface `*Producer.java` in `*-core` at `…core.port.outbound.messaging`.
- `*Mapper.java` in `*-adapter` (if not already present).
- `*ProducerImpl.java` in `*-adapter` at `…adapter.outbound.kafka`, implementing the port interface.
- Topic field present in the adapter `@ConfigurationProperties` class.
- All core services referencing the port interface, not the implementation.
- Build passes: `mvn clean install -DskipITs`.
