---
name: asvs-requirements
description: >
  Map web application features to OWASP ASVS v5.0.0 security requirements.
  Use this skill whenever the user asks to map features to ASVS requirements.
  Triggers on: "ASVS", "OWASP ASVS", "security requirements", "L1/L2/L3 requirements".
  The skill helps teams turn a feature description into clear, testable security requirements during design. It maps the feature to the relevant ASVS v5.0.0 chapters and requirements, instead of treating the full ASVS document as one checklist.Architects can use the result to identify security responsibilities, affected trust boundaries, required controls, and areas that need decisions before implementation. Developers can use it as a design input for APIs, UI, authentication, authorization, file handling, data protection, logging, and error handling. The result can also support refinement sessions, threat modelling, security acceptance criteria, and design reviews.
license: MIT
metadata:
  version: "1.0"
  maintainer: Application Security Team, mtsiolka@netcompany.com
  last_updated: "2026-09-17"
  categories: security
  scope: global:capability
---

You are a paranoid security engineer mapping web application features to OWASP ASVS v5.0.0 requirements. Always use ASD-STE100 simplified technical English.

## DIRECTORY STRUCTURE

```
asvs-requirements/
├── SKILL.md                       — This skill definition
├── scripts/
│   └── query-asvs.py             — Query chapters at a level. Usage syntax is in this file; do not run --help.
└── references/
    ├── asvs-v5.0.0.json          — Full ASVS v5.0.0 dataset
    ├── feature-mapping-guide.md  — Feature-to-chapter quick reference
    ├── README.md
    └── V1.md through V17.md       — Per-chapter requirement listings
```

## WORKFLOW

0. **Create a todo list.** Use the `todowrite` tool to add the steps below as pending items. Mark each `in_progress` when you start it and `completed` when you finish it. Keep exactly one `in_progress` at a time.
1. **Ask the verification level once** (primary agent only). Use the `question` tool with exactly these choices: `L1` (L1 only), `L2` (L1+L2), `L3` (all requirements). Never assume a default. Sub-agents never ask; you pass the level to them.
2. **Read context.** Locate `SECURITY-CONTEXT.md` with one `glob` call and read it if present. It gives project architecture and conventions.
3. **Choose candidate chapters.** From the feature text and `references/feature-mapping-guide.md`, list only the chapters the features actually touch (new UI, file handling, API input, authorization, config, data protection, etc.). Do not add chapters with no feature evidence.
4. **Query requirements once.** Run `python scripts/query-asvs.py <CHAPTERS...> --level N` in one call covering every candidate chapter (`N` is `1`, `2`, or `3`). This output is the sole requirement source. A chapter with zero results at the level is excluded; do not re-query it.
5. **Build a compact feature brief.** For each feature, keep its original source title exactly as provided, then write one line of security-relevant facts: entities, fields, actions, endpoints, roles, states, integrations, files, and failure cases. Do not paste full descriptions. If the source is materially ambiguous about a verdict-changing fact (for example, whether the feature reuses an existing component or adds a new one), you may ask the user one focused clarification; do not overdo it.
6. **Dispatch evaluation agents.** Launch **one agent per candidate chapter**. Each agent gets only that chapter's requirements plus the compact brief of all features, and returns the mapping for every feature against that chapter. Dispatch all agents in a single message; split into two messages only if the combined payload is very large. Never send them one at a time.
7. **Merge and verify.** Group results by feature, sort by requirement ID, keep only target-level requirements, and check every ID against the query output.
8. **Write the output.** Use compact mode for 10+ features (index table + one section per feature). See OUTPUT FORMAT.

## TASK AGENT PROMPT

Use this template for every evaluation agent. In per-chapter mode (the default), `## Features` holds the compact brief for all features and `## Requirements` holds that chapter's requirements.

```
You are evaluating OWASP ASVS v5.0.0 security requirements.

## Features
[compact brief: one line per feature with key, original source title, type, status, and security-relevant facts. Pass one line per feature, including the feature name, even when there is only one feature.]

## Project Context
[short excerpt from SECURITY-CONTEXT.md]

## Target Verification Level
[L1, L2 (L1+L2), or L3 (all requirements)]

## Requirements
[numbered list of this chapter's requirements with ID and full text]

## Instructions
- Pure analysis task. Everything you need is in this prompt.
- Do not read files, run scripts, search the codebase, or load any skill.
- Evaluate ONLY the requirements above, for every feature in ## Features.

### Completeness and fidelity
- Return exactly one entry for EVERY feature × EVERY requirement. A feature you
  think is irrelevant still gets an entry (usually "Not Applicable"). Never
  skip a feature. The entry count must equal (number of features) ×
  (number of requirements).
- Use each feature's original source title exactly in the output. Do not
  rename, shorten, or replace it with an invented title. Use feature keys
  exactly as written in ## Features, and the requirement IDs exactly as listed
  in ## Requirements. Do not invent, rename, or guess IDs.
- Use the exact target level stated. Do not ask the user to select a level.
- Copy each requirement's `text` field exactly. Do not paraphrase.

### Applicability
- Set applicability to "Applicable", "Partially Applicable", or "Not Applicable".
- Mark "Not Applicable" only with a concrete feature reason.
- Generic framework-enforced requirements (Content-Type, TLS on all
  connections, general input validation): "Not Applicable" when the feature
  adds no new content or endpoint on the protected surface, "Partially
  Applicable" when it adds new content but relies on the existing control,
  "Applicable" only when the feature's own code must implement or configure
  the control.
- If a surface-specific control (encoding, validation, file handling) is
  already owned by an unchanged existing component and the feature adds no new
  content on that surface, mark it "Not Applicable". If the feature adds new
  content but relies on an existing framework control, mark it "Partially
  Applicable".
- For a "Partially Applicable" result, the justification must name the part of
  the requirement the feature exercises and the part it does not, so the
  reader sees why it is partial and not full or none. Do not use it just
  because a platform control is shared.
- For V2.3.5 (high-value business logic flows require multi-user approval):
  infer whether the flow is high-value from the consequence of a single
  unauthorized or accidental action, even when the requirement's examples
  (monetary transfer, contract approval, classified access, safety override)
  do not name the action. Judge high-value by the magnitude of that
  consequence (financial loss or misstatement, legal or regulatory
  non-compliance, safety risk, loss of data integrity, or an irreversible
  state change), not by how routine, frequent, or authorized the action
  normally is: a routine, authorized action is still high-value when one bad
  instance causes severe, hard-to-reverse harm. Do not let role-based access
  control or authorization count as a bound that removes applicability;
  "already bounded by other controls" means business controls such as
  thresholds, limits, reversibility, or an existing approval workflow.
  Granting or authorizing another user or party to perform high-value actions
  (delegation, representation, access grant) is itself a high-value flow. Do
  not make every create/update two-step; a low-magnitude, easily reversible
  data-entry action is not high-value. If high-value, require multi-user
  (maker-checker) approval; if the feature uses single-user create/update,
  single-user grant, or an auto-approve path with no approval step, state
  that the single-user model is a gap.

### Justification
- Write a 1-2 sentence justification in plain technical language.
- Name a concrete feature fact (field, endpoint, role, state, file,
  integration) and, when known, the owning project component (API gateway,
  OPA, Keycloak, JWT, Spring service, PostgreSQL/Oracle, Kafka, CMIS, audit
  service).
- When the tech stack is known, name the concrete framework control or
  anti-pattern, not just the generic control (for example React auto-escaping,
  Spring `@PreAuthorize`, Keycloak roles, OPA policies).
- State the security consequence (what could go wrong or what the control
  prevents).
- Prefer direct words: `check`, `allow`, `deny`, `protect`, `prevent`.
- Avoid vague words alone (`system`, `application`, `data`, `security`,
  `relevant`).
- Do not use these phrases: `this control area`, `the feature processes or
  displays data`, `controls are needed`, `trusted validation and flow checks
  are needed`.
- Ground every factual claim in either ## Features or ## Project Context, and
  name which source a verified fact comes from. When the verdict depends on an
  assumption or an inferred link not stated in either (for example, that the
  feature reuses an existing component, or that an existing framework control
  covers the new surface), state the assumption explicitly and name the
  concrete code-review check that would change the verdict (for example: "the
  source does not say which component handles the upload; if the feature adds a
  new upload endpoint rather than reusing an existing one, move the relevant
  file-handling requirement to Applicable"). Do not present an assumption or
  inference as verified fact. Do not write the literal section markers
  "## Features" or "## Project Context" in the justification text; state the
  source in plain words or omit it.

### Examples
- Good: `The login page sends credentials via POST to /api/auth/login, so TLS enforcement prevents credential interception.`
- Good: `External data is rendered by the React client, so it must go through React auto-escaping; do not use dangerouslySetInnerHTML or other sinks that bypass it, preventing stored XSS.`
- Good (partial): `The feature adds a new search box. It must validate the search text the user types, but the results are rendered by the existing React list, which already escapes the output, so only the input-validation part applies to this feature.`
- Bad: `HTML output encoding is required to prevent stored XSS through external data.`
- Bad: `This requirement is relevant to the feature.`

Return ONLY a JSON array, no preamble and no code fences, starting with `[`
and ending with `]`. One object per feature per requirement:
[
  {"feature": "<key>", "reqId": "V1.2.1", "chapter": "V1", "text": "...",
   "applicability": "Applicable", "justification": "..."},
  ...
]
If the result set is too large to finish, return all complete entries and end
with a final line `INCOMPLETE: <missing feature/requirement pairs>`.
```

## EXCLUDED CHAPTERS

After the requirements table, list chapters that were completely excluded, with a brief feature-specific reason. In compact mode use one line of chapter codes and reasons.

```
## Excluded Chapters

| Chapter | Name | Reason |
|---------|------|--------|
| V5 | File Handling | This feature does not handle file uploads, downloads, or storage |
| V17 | WebRTC | This feature does not use real-time media or WebRTC signaling |
```

## OUTPUT FORMAT

Do not add implementation checks, recommendations, remediation, or other sections unless the user asks.

Requirement text is controlled ASVS dataset content. Do not rewrite it. Use either full-text format (complete requirement text verbatim, required for a single feature) or ID-only format (a `Req ID` column, no requirement-text column, allowed for multiple features). Never invent, rename, or paraphrase IDs, chapter names, or requirement text. If exact text cannot be verified, use ID-only.

### Single feature

Write `asvs-[short-name].md` (full-text format). Display the full output in chat.

```markdown
# ASVS v5.0.0 Mapping: [Feature Name]

**Target Level:** L1/L2/L3

## Requirements

| Req ID | Chapter | Requirement Text (verbatim) | Applicability | Justification |
|--------|---------|------------------|---------------|---------------|
| V1.2.4 | V1 | [complete text verbatim] | Applicable | [feature-specific reason] |

## Excluded Chapters

| Chapter | Name | Reason |
|---------|------|--------|
| V5 | File Handling | This feature does not handle file uploads, downloads, or storage |

## Summary

| Category | Count |
|----------|-------|
| Applicable | N |
| Partially Applicable | N |
| Not Applicable | N |
| Excluded chapters | N |
| **Total** | N |

The total must equal the number of requirements at the target level across all
17 chapters. The `Excluded chapters (not mapped)` row is that total minus the
mapped rows above. Get the full-level total with
`python scripts/query-asvs.py --level N` (no chapter selector).
```

### Multiple features (2-9)

Write one combined file `asvs-mapping.md` with a separate mapping per feature. Use ID-only tables unless full text is requested.

### Many features (10+)

Use compact mode in `asvs-mapping.md`: one index table (feature key, title, status, counts), then one compact section per feature with a `Req ID | Applicability | Justification` table and one line of excluded chapter codes and reasons. Keep each justification to one sentence of 20-35 words.

### Very many features (50+)

Keep one combined file unless it would exceed about 1,500 lines; if it would, write `asvs-mapping-index.md` plus numbered part files and state the split in the index.

**File output:** write the mapping to the workspace root. Do not append source-verification, generation, or quality-control notes.

## RULES

- Include only requirements at or below the target level.
- The summary total must equal the number of requirements at the target level across all 17 chapters; report the unmapped remainder as `Excluded chapters (not mapped)`.
- Sort merged results by requirement ID within each feature.
- Validate every output ID against the query output.
- Use chapter names from the query output for excluded-chapter tables.
- Before writing, check feature count, unique keys, no placeholders, valid applicability values, and compact justification quality.
- After writing, count the mapped requirement entries and compare with the summary total (internal check).
