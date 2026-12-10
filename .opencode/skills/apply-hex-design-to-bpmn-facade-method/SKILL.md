---
name: apply-hex-design-to-bpmn-facade-method
description: >
  Use when writing or refactoring a BPMN facade method in an Ermis microservice to enforce
  hexagonal architecture: extract Camunda variables in the facade, pass only domain types to
  the domain service port, and store results back into the execution context.
  Do not use for writing domain service implementations, for BPMN file modifications, or for
  writing Camunda integration tests.
license: MIT
metadata:
  version: "1.0"
  maintainer: Ermis Team
  last_updated: "2026-08-05"
  categories: hexagonal, bpmn
  scope: platform:ermis
---

# Apply Hexagonal Design to BPMN Facade Method

Use this skill when writing a new BPMN facade method, or when refactoring an existing one that leaks `DelegateExecution` into the domain layer. The facade is the only class permitted to touch `DelegateExecution`; domain service ports must never receive it.

---

## Important Guidelines

### DO
- Extract every Camunda variable inside the facade method before calling any domain service.
- Pass only plain Java types (String, BigInteger, List, domain objects) to domain service ports.
- Store gateway decision results back into `DelegateExecution` inside the facade — not inside the service.
- Use `CamundaUtil.getVariableAsBigInteger(...)` for numeric variables — never cast directly.
- Reference variable keys through an enum (e.g. `BpmnFlowVariablesEnum`) — never use magic strings.
- Annotate transactional facade methods with `@Transactional` at the facade level.
- Annotate observable facade methods with `@DomainServiceLogger` when the annotation is used in the module.
- Keep the facade method body under 20 lines; extract private helpers only for local, non-domain logic (e.g. computing a previous version number).

### DON'T
- Do not pass `DelegateExecution` to any domain service port method — this is the single hardest rule.
- Do not put business logic in the facade; it belongs in the domain service.
- Do not write multi-branch `if/else` inside a facade method — if a decision is needed, delegate to the domain service and let it return the answer.
- Do not use magic string literals for variable keys — always use the module's `BpmnFlowVariablesEnum` or equivalent constant class.
- Do not call `delegateExecution.getVariable(...)` more than once for the same key — assign to a local variable first.
- Do not suppress or catch exceptions — let them propagate to Camunda's incident mechanism.

---

## The Canonical Pattern

Every BPMN facade method follows one of two shapes. Choose based on whether the method drives a gateway or performs an action.

### Shape A — Action method (void)

```java
@Transactional
@DomainServiceLogger
public void <actionName>(DelegateExecution delegateExecution) {
    // 1. Extract variables — facade responsibility
    String declarationId  = (String) delegateExecution.getVariable(VAR_ENUM.DECLARATION_ID.getTypeValue());
    BigInteger version    = CamundaUtil.getVariableAsBigInteger(delegateExecution.getVariable(VAR_ENUM.DECLARATION_VERSION.getTypeValue()));
    String movementId     = (String) delegateExecution.getVariable(VAR_ENUM.MOVEMENT_ID.getTypeValue());

    // 2. Delegate — no Camunda types cross this line
    domainService.<action>(declarationId, version, movementId);
}
```

### Shape B — Gateway method (boolean or decision value)

```java
public boolean <mustDoSomething>(DelegateExecution delegateExecution) {
    // 1. Extract variables
    String declarationId = (String) delegateExecution.getVariable(VAR_ENUM.DECLARATION_ID.getTypeValue());
    BigInteger version   = CamundaUtil.getVariableAsBigInteger(delegateExecution.getVariable(VAR_ENUM.DECLARATION_VERSION.getTypeValue()));

    // 2. Delegate and capture result
    Set<BigInteger> applicableItems = domainService.determineApplicableItems(declarationId, version);

    // 3. Store result for downstream tasks — facade responsibility
    delegateExecution.setVariable(VAR_ENUM.APPLICABLE_ITEMS.getTypeValue(), applicableItems);

    // 4. Return gateway decision
    return !applicableItems.isEmpty();
}
```

---

## Pre-Implementation Filter

Before touching any facade method, confirm the target is **NOT**:
- A domain service implementation (`*ServiceImpl`) — business logic lives there, not here.
- A BPMN file (`.bpmn`) — use `analyze-bpmn-processes` for BPMN analysis.
- A Camunda integration test — use `write-camunda-integration-tests` instead.

**What TO implement:**
- A `*Facade` class method called directly from a Camunda Service Task expression.
- A new method on an existing facade that currently passes `DelegateExecution` into a service.

---

## Step-by-Step Instructions

1. **Identify the facade method scope** — locate the BPMN Service Task expression (e.g. `${myFacade.doSomething(execution)}`). Confirm it maps to a method on a `*Facade` class in `*-core`.

2. **Identify the domain service port** — find or create the `*Service` interface in `*-core/port`. The interface must declare methods that accept only domain types (no `DelegateExecution`, no Camunda imports).

3. **List all variables the method needs** — read the BPMN file or the existing facade body and enumerate every `delegateExecution.getVariable(...)` call. Map each to the correct enum constant.

4. **Write or rewrite the facade method** using Shape A or Shape B above:
   - Extract all variables at the top.
   - Call the domain service with plain types only.
   - For gateway methods: store the result via `setVariable`, then return the boolean.

5. **Verify the domain service port signature** — confirm no parameter is of type `DelegateExecution` or any Camunda class. If the existing port method accepts `DelegateExecution`, refactor it: move the variable extraction into the facade and update the port signature.

6. **Run the build** — `mvn clean install -DskipITs -pl <module>-core,<module>-adapter,<module>-app` and fix any compilation errors.

7. **Self-Validate** — work through the [Checklist](#checklist) below before declaring done.

---

## Checklist

- [ ] No `DelegateExecution` (or any `org.camunda.*` type) appears in any domain service port method signature.
- [ ] Every `delegateExecution.getVariable(...)` call is in the facade method body, not in a service.
- [ ] Every variable key is referenced through an enum constant — no magic strings.
- [ ] `CamundaUtil.getVariableAsBigInteger(...)` is used for numeric variables, not direct casting.
- [ ] Gateway methods call `delegateExecution.setVariable(...)` to store intermediate results before returning.
- [ ] Facade method body is ≤ 20 lines (excluding blank lines and comments).
- [ ] `@Transactional` is present on action methods that write to the database.
- [ ] No exception swallowing — no try/catch blocks in the facade method.
- [ ] Build passes: `mvn clean install -DskipITs` on the affected modules.

---

## Expected Output

- A facade method whose body contains only: variable extraction, optional local transformation, a single domain service call, and (for gateway methods) a `setVariable` + return.
- A domain service port interface whose methods accept only domain types — no Camunda imports anywhere in `*-core` or `*-domain`.
- Build passes on the affected modules.
