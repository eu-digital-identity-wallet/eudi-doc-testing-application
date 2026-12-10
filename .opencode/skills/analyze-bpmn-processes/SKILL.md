---
name: analyze-bpmn-processes
description: > 
  "Use when analysing Camunda BPMN 7 process files in Ermis microservices for async continuation anti-patterns 
  and the deprecated send/receive pattern. Requires a specific BPMN file, directory, or microservice name as input. 
  Analysis only - no file modifications."
license: MIT
metadata:
  version: "1.0"
  maintainer: Ermis Team
  last_updated: "2026-08-05"
  categories: bpmn, analysis
  scope: platform:ermis
---

# Analyze BPMN Processes

Use this skill to detect async continuation anti-patterns in Camunda BPMN 7 process files. This skill is analysis-only - no BPMN files are modified. Input is required before any analysis begins.

---

## Important Guidelines

### DO
- Analyse every element in every provided BPMN file without skipping any.
- Present findings in the conversation as a formatted table.
- Include every analysed BPMN file in the output, even if no smells are found.
- Report only the element ID and the identified smell - no confirmations of correct implementations.

### DON'T
- Do not begin analysis without a specific input (file, directory, or microservice name).
- Do not modify or refactor any BPMN file.
- Do not apply best practices not defined in this skill (e.g., do not flag Service Tasks with `asyncBefore` unless a pattern for Service Tasks exists here).
- Do not write a report file to disk - present findings in the conversation. Offer to write a file only if the user requests it.

---

## Required Input

One of the following must be provided before analysis begins. If not provided, ask the user before proceeding:
1. A specific BPMN file or list of BPMN files.
2. A directory containing BPMN files.
3. A microservice name - analyse all BPMN files in `resources/bpmn/` of the core sub-module. Ignore files under test directories.

---

## Anti-Patterns to Detect

### 1. Plain Start Event - missing async before
- **Smell:** A plain Start Event (not triggered by message correlation) does not have `asyncBefore` only.
- **Recommendation:** Must have `asyncBefore` only. Remove `asyncAfter` if present.

### 2. Message Start Event - missing async after
- **Smell:** A message Start Event (triggered by message correlation) does not have `asyncAfter` only.
- **Recommendation:** Must have `asyncAfter` only. Remove `asyncBefore` if present.

### 3. Intermediate Catch Event / Receive Task - missing async after
- **Smell:** An Intermediate Catch Event or Receive Task does not have `asyncAfter` only.
- **Recommendation:** Must have `asyncAfter` only.

### 4. Deprecated Send/Receive Pattern
- **Smell:** A process splits into two parallel branches (Parallel Gateway) where one branch sends a request (Service Task or Send Task) and the other waits for a response (Receive Task or Message Intermediate Catch Event), then joins back at a second Parallel Gateway.
- **Recommendation:**
  - The sending element (request branch) must have `asyncBefore` only and end with an End Event.
  - The receiving element (response branch) must have `asyncAfter` only and continue the flow after correlation.

### 5. Multi-Instance Call Activity (Parallel) - missing async after at multi-instance level
- **Smell:** A Multi-Instance Call Activity with parallel execution does not have `asyncAfter` at the multi-instance level.
- **Recommendation:** Must have `asyncAfter` only at multi-instance level.

---

## Step-by-Step Instructions

1. **Confirm input** - verify a BPMN file, directory, or microservice name has been provided. If not, ask before proceeding.
2. **Locate files** - for a microservice name, find all `.bpmn` files in `resources/bpmn/` of the core sub-module. Exclude test directories.
3. **Analyse every element** - for each BPMN file, inspect every element against the five anti-patterns above without skipping any.
4. **Compile findings** - for each smell found, record: BPMN file name, element ID, smell description.
5. **Present in conversation** - output one Markdown table per BPMN file with columns: `Element ID` | `Smell`. Include files with no findings (note "No smells identified").
6. **Offer file output** - after presenting, ask: "Would you like me to save this report as a Markdown file?"
7. **Self-Validation** - before presenting the report, confirm:
   - Every finding references a specific element ID and BPMN file name.
   - No BPMN file was skipped.
   - Every smell maps to one of the five anti-patterns defined above - no general impressions.

---

## Checklist

- [ ] A BPMN file, directory, or microservice name was provided before analysis began.
- [ ] Every `.bpmn` file in scope was analysed — none skipped.
- [ ] Every finding references a specific element ID and BPMN file name.
- [ ] Every smell maps to one of the five anti-patterns defined above — no general impressions.
- [ ] Every analysed BPMN file appears in the output table, even those with no findings.
- [ ] No BPMN files were modified.

---

## Expected Output

Presented in the conversation (not written to disk unless requested):

```
### report.bpmn
| Element ID | Smell |
|---|---|
| StartEvent_1 | Plain Start Event has asyncAfter - remove asyncAfter, keep asyncBefore only |
| IntermediateCatchEvent_2 | Intermediate Catch Event has no async continuation - add asyncAfter |

### clearance.bpmn
No smells identified.
```
