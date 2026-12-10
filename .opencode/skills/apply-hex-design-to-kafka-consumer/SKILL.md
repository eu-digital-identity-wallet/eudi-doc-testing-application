---
name: apply-hex-design-to-kafka-consumer
description: >
  Use when introducing a new Kafka event into an Ermis microservice end-to-end:
  domain entity, inbound port interface, port implementation, MapStruct mapper,
  and KafkaHandler — as a single vertical slice following hexagonal architecture.
  Do not use for modifying an existing consumer (use enhance-kafka-consumers instead).
  Do not use when only the KafkaHandler class is missing (use write-kafka-consumers instead).
  Do not use for Kafka producers.
license: MIT
metadata:
  version: "1.0"
  maintainer: Ermis Team
  last_updated: "2026-08-05"
  categories: hexagonal, kafka
  scope: platform:ermis
---

# Apply Hexagonal Design to a Kafka Consumer

Use this skill when a new Kafka event must be consumed end-to-end in an Ermis microservice.
It creates four artefacts in the correct layers — domain entity, inbound port interface,
port implementation, and inbound adapter (mapper + handler) — as one coherent vertical slice.

Reference implementation: `quota/QuotaRequestedEvent` flow in the CWM repository.

---

## Important Guidelines

### DO
- Work layer by layer: domain → core port → core service → adapter (mapper then handler).
- Keep domain entities free of Spring, JPA, Kafka, and shared-contract types.
- Place the inbound port interface in `*.core.port.inbound.messaging`.
- Place the port implementation in `*.core.service` and annotate it with `@Service`.
- Place the MapStruct mapper in `*.adapter.inbound.mapper` (not `adapter.mapper` — the inbound mapper belongs next to the handler).
- Place the `*KafkaHandler` in `*.adapter.inbound.kafka.{event-sub-package}`.
- Inject the port **interface**, never the implementation, into the handler.
- Map the shared-contract DTO to the domain entity using MapStruct before calling the port.
- Call `ack.acknowledge()` after the port method returns successfully.
- Use `@DomainServiceLogger` on the port implementation method.

### DON'T
- Do not import Spring, JPA, or Kafka types into `*-domain` or `*-core` modules.
- Do not put business logic in the `*KafkaHandler` — it belongs in the port implementation.
- Do not parse JSON or deserialise the payload in the port implementation — do it in the handler.
- Do not log the raw payload (PII compliance).
- Do not catch exceptions in the handler — let Spring Kafka's retry mechanism handle them.
- Do not hardcode topic names or group IDs — always reference application properties.
- Do not use `@Autowired` on fields — constructor injection only (`@RequiredArgsConstructor`).

---

## Pre-Implementation Filter

Confirm all of the following before writing any code:

1. The event is **new** — no existing handler, port, or domain entity covers it.
2. The shared-contract DTO for the event already exists in `cwm-contracts` (or equivalent). If not, stop and ask the user.
3. The `ack-mode` is known — read `spring.kafka.listener.ack-mode` from `application.properties` or the active profile yml. Default to `manual` if not found.
4. The topic property key is known — confirm the property name in `application.properties`.

---

## Step-by-Step Instructions

### Step 1 — Domain entity (`*-domain` module)

Create `Domain{Event}.java` in `com.intrasoft.ermis.cwm.{service}.domain.entity`.

- Annotate with `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`.
- Fields map directly to the data the core needs — no shared-contract or framework types.
- Implement `Serializable` if the entity will be stored or passed across process boundaries.

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Domain{Event} implements Serializable {
    private static final long serialVersionUID = /* generate */;

    private {FieldType} {field};
    // … additional fields
}
```

### Step 2 — Inbound port interface (`*-core` module)

Create `{Event}HandlerService.java` in `com.intrasoft.ermis.cwm.{service}.core.port.inbound.messaging`.

- One method only: `void on{Event}Received(Domain{Event} domain{Event})`.
- No Spring annotations — pure Java interface.

```java
public interface {Event}HandlerService {
    void on{Event}Received(Domain{Event} domain{Event});
}
```

### Step 3 — Port implementation (`*-core` module)

Create `{Event}HandlerServiceImpl.java` in `com.intrasoft.ermis.cwm.{service}.core.service`.

- Annotate with `@Service` and `@RequiredArgsConstructor(onConstructor_ = {@Autowired})`.
- Implement `{Event}HandlerService`.
- Annotate the method with `@DomainServiceLogger`.
- Inject only outbound port interfaces (repositories, Camunda facades, producers) — never adapters.

```java
@Service
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class {Event}HandlerServiceImpl implements {Event}HandlerService {

    private final {OutboundPort} {outboundPort};

    @Override
    @DomainServiceLogger
    public void on{Event}Received(Domain{Event} domain{Event}) {
        // business logic here
    }
}
```

### Step 4 — MapStruct mapper (`*-adapter` module)

Create `{Event}Mapper.java` in `com.intrasoft.ermis.cwm.{service}.adapter.inbound.mapper`.

- `@Mapper` interface — no implementation body unless custom logic is needed.
- Single method: `Domain{Event} sharedToDomain({SharedContractDTO} shared)`.
- Add Javadoc on the method.

```java
@Mapper
public interface {Event}Mapper {

    /**
     * Maps a shared-contract {@link {SharedContractDTO}} to a {@link Domain{Event}}.
     *
     * @param shared the shared-contract DTO
     * @return the domain entity
     */
    Domain{Event} sharedToDomain({SharedContractDTO} shared);
}
```

### Step 5 — KafkaHandler (`*-adapter` module)

Create `{Event}KafkaHandler.java` in `com.intrasoft.ermis.cwm.{service}.adapter.inbound.kafka.{event-sub-package}`.

- Annotate with `@Component` and `@RequiredArgsConstructor(onConstructor_ = {@Autowired})`.
- Inject `{Event}HandlerService` (the port interface) and `{Event}Mapper`.
- `@KafkaListener` with property-referenced `groupId` and `topics`.
- Deserialise the `ErmisEvent` payload using `JsonConverterFactory`.
- Guard with an `eventType` check before deserialising.
- Map to domain using the mapper; call the port; acknowledge.

```java
@Component
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
public class {Event}KafkaHandler {

    private final {Event}HandlerService {event}HandlerService;
    private final {Event}Mapper mapper;

    @KafkaListener(
        groupId = "${spring.kafka.consumer.group-id}",
        topics = {"${cwm.{service}.adapter.{topic-property}}"}
    )
    public void handle(@Payload ErmisEvent ermisEvent, Acknowledgment ack) {
        if ({SharedContractDTO}.class.getSimpleName().equals(ermisEvent.getEventType())) {
            {SharedContractDTO} event = JsonConverterFactory.getDefaultJsonConverter()
                .convertStringToObject(ermisEvent.getPayload(), {SharedContractDTO}.class);
            Domain{Event} domain{Event} = mapper.sharedToDomain(event);
            {event}HandlerService.on{Event}Received(domain{Event});
        }
        ack.acknowledge();
    }
}
```

### Step 6 — Build validation

Run the build for the affected modules:

```
mvn clean install -DskipITs -pl :{service}-domain,:{service}-core,:{service}-adapter -am
```

Fix all compilation errors before declaring done.

### Step 7 — Self-validate

Work through the [Checklist](#checklist) item by item. Do not declare done until every item passes.

---

## Checklist

- [ ] `Domain{Event}.java` in `*.domain.entity` — no Spring, JPA, or Kafka imports.
- [ ] `{Event}HandlerService.java` in `*.core.port.inbound.messaging` — pure Java interface.
- [ ] `{Event}HandlerServiceImpl.java` in `*.core.service` — `@Service`, `@RequiredArgsConstructor`, `@DomainServiceLogger` on the method, only outbound port interfaces injected.
- [ ] `{Event}Mapper.java` in `*.adapter.inbound.mapper` — `@Mapper` interface, `sharedToDomain` method with Javadoc.
- [ ] `{Event}KafkaHandler.java` in `*.adapter.inbound.kafka.{sub-package}` — `@Component`, `@RequiredArgsConstructor`, port interface injected (not impl).
- [ ] `@KafkaListener` `groupId` and `topics` reference application properties — no hardcoded values.
- [ ] Payload deserialised in the handler, not in the port implementation.
- [ ] `ack.acknowledge()` called after the port method returns — not inside a catch block.
- [ ] No exception swallowing in the handler.
- [ ] No raw payload logged (PII compliance).
- [ ] `mvn clean install -DskipITs` passes with no failures.

---

## Expected Output

Five new files, one per layer:

| File | Module | Package |
|---|---|---|
| `Domain{Event}.java` | `*-domain` | `*.domain.entity` |
| `{Event}HandlerService.java` | `*-core` | `*.core.port.inbound.messaging` |
| `{Event}HandlerServiceImpl.java` | `*-core` | `*.core.service` |
| `{Event}Mapper.java` | `*-adapter` | `*.adapter.inbound.mapper` |
| `{Event}KafkaHandler.java` | `*-adapter` | `*.adapter.inbound.kafka.{sub-package}` |

Build passes: `mvn clean install -DskipITs` with no failures for the affected modules.