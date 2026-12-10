# Reference — Rules, Validation & Safety

Cross-cutting rules that decide whether an applied configuration succeeds and what it does. Internalize them before editing — several failure modes are silent.

## Contents
- [Full-snapshot, reconcile-by-id](#snapshot)
- [Uniqueness rules](#uniqueness)
- [Reference & processing order](#order)
- [Reference resolution (names must exist)](#references)
- [Versioning](#versioning)
- [Applying the configuration](#applying)
- [Pre-apply checklist](#checklist)

<a name="snapshot"></a>
## Full-snapshot, reconcile-by-id

The configuration is applied as a **full snapshot**, not a delta. For each of the five arrays, entries are reconciled by `id`:
- `id` already applied → the entry is **updated** to match the file;
- `id` not yet applied → the entry is **added**;
- an `id` previously applied but **absent from the file → removed**.

⇒ When editing `permissionsconfiguration-config.json` you keep all existing entries and add yours. Never submit only your new entries — that would delete everything else. Because you edit the file in place, this is automatic; just don’t remove entries you didn’t mean to.

<a name="uniqueness"></a>
## Uniqueness rules

- Every new entry needs a **new, unique `id` (GUID)**. Reusing an existing `id` overwrites that entry.
- `shortName` is a **unique alternate key** within each array. A *new* entry (new `id`) whose `shortName` collides with an existing entry is a hard validation error (`"… already exist"`).
- The same applies to scope **filter** `shortName`s (unique across all filters).

<a name="order"></a>
## Reference & processing order

Groups are processed in this order, because later groups resolve references into earlier ones:

```
scopeTypes → permissionSets → entityPermissionSets → roleDefinitions → userOrganizations
```

A referenced object must be **defined in the same file or already applied**. So if you add an entity permission set that references a brand-new permission set, add the permission set too (in the same file).

<a name="references"></a>
## Reference resolution (names must exist)

| Reference field | Resolves to | By |
|---|---|---|
| `componentInternalName`, `entityInternalName`, `attributeInternalName`, `*ActionInternalName` | catalog Component/Entity/Attribute/Action | `internalName`, **case-sensitive**, must be Active or Deprecated (not Archived) |
| `permissionSet` | Permission Set | `shortName` |
| `scopeFilters[]` | Scope Filter | `shortName` |
| `roleDefinition` | Role Definition | `shortName` |
| `scopeType` (in delegation filter values) | Scope Type | `shortName` |

- Catalog references (component/entity/attribute/action) that don’t resolve **reject the whole file** — all such errors are reported together and nothing is applied.
- But a name that is merely **misspelled vs the catalog** and slips through maps to an *empty* permission → silently grants nothing. Always verify names against the catalog.

<a name="versioning"></a>
## Versioning

`version` is handled for you: applying the same version as the latest stores it as `version + 1`; a lower version is rejected; a higher-than-next version is rejected. Don’t hand-pick a big number — keep the file’s current `version` (it is advanced automatically when applied).

<a name="applying"></a>
## Applying the configuration

- The finished file is applied through your configuration API — outside this skill.
- Because the configuration is a full snapshot, **removing an entry is a real deletion**. Removing a Role Definition or Delegated Role that users are still assigned to is especially destructive — confirm it explicitly before applying.
- Validate the file's **intra-file** correctness with the tool (`plan` / `apply -DryRun` / `validate`) before applying. The tool cannot check catalog-name correctness — verify component / entity / attribute / action names against your catalog.

<a name="checklist"></a>
## Pre-apply checklist

- [ ] All catalog references (`*InternalName`) exist and match case exactly.
- [ ] All `shortName` references (permission set, filter, role definition, scope type) exist in the file or are already applied.
- [ ] New entries: unique `id` + unique `shortName`; referenced new objects added in the same file.
- [ ] Any object referenced by a later group is defined earlier or already applied (order above).
- [ ] Scope filters have values (fixed items, or a delegated value per delegated role).
- [ ] No existing entries were removed unintentionally (full-snapshot); any intended removal was confirmed.
- [ ] `version` left as-is; JSON parses.
- [ ] The tool's intra-file validation (`plan` / `apply -DryRun` / `validate`) is clean.
