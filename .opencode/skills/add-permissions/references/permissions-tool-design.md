# permissions-tool.py Design

`scripts/permissions-tool.py` is the deterministic helper bundled with the `add-permissions-new` skill (self-contained — not shared with other skills). It keeps the large permissions config out of model context while leaving every decision with the agent and user. It is the permissions analogue of `create-qs-feed`'s `feed-tool.py`.

## Problem

`permissionsconfiguration-config.json` is one large (~360 KB) minified JSON document with five arrays (`entityPermissionSets`, `permissionSets`, `roleDefinitions`, `scopeTypes`, `userOrganizations`) plus a `version`. Sending the whole file through the model to add or edit a few entries wastes context and makes accidental edits — a dropped comma, a clobbered sibling entry, a reformatted file — far more likely. The configuration is also applied as a full snapshot reconciled by `id`, so a careless rewrite can silently delete entries.

## Principle

The script does the bulk file I/O; the model makes the decisions.

The script:
- Summarizes what already exists (`summary`, `show`) so the model can reference and avoid names without reading the raw file.
- Applies a **small changes file** to the config: mint GUIDs, merge by `id` / `shortName`, auto-correct `snake_case` names, and keep every untouched entry byte-for-byte.
- Validates intra-file invariants and reference resolution.
- Preserves the file's exact on-disk style (BOM / no-BOM, minified vs pretty, trailing newline).

The model:
- Decides which object type and which fields are in scope.
- Confirms names, permission sets, scope values, and defaults with the user.
- Reviews the `plan` / dry-run before approving a write.
- Handles anything the tool deliberately does not (catalog spelling, cross-checking against the schema).

The model never has to open, hold, or rebuild the full config — that is the entire point.

## Constraints

- One Python script, **standard library only** (`json`, `re`, `argparse`, `uuid`, `os`, `copy`, `sys`).
- No external JSON tools (no jq, Node, or third-party packages) and no network calls.
- JSON is processed with the `json` module.
- The written file preserves the source style: same BOM state, minified-vs-indented, and trailing newline as the file it read. New entries are placed in canonical field order for tidiness.
- Existing entries the changes file does not touch are left exactly as they were (full-snapshot safe).
- `version` is never modified — it is advanced automatically when the file is applied.

## Commands

| Command | Input | Output | Purpose |
|---|---|---|---|
| `summary [-File <path>]` | config | counts + reference names | See version, per-array counts, and every `permissionSet` / `roleDefinition` / `scopeType` / filter name you might reference |
| `show -Array <a> [-Match k=v] [-Contains s]` | config | list or one entry | Browse an array's `shortName`s, or dump the single entry you are about to modify |
| `plan -Changes <path> [-File <path>]` | config + changes file | change + validation report | Preview exactly what the changes file would do and whether the result is valid — **no write** |
| `apply -Changes <path> [-DryRun] [-File <path>]` | config + changes file | edited config + report | Merge the changes file; `-DryRun` computes + validates without writing |
| `validate [-File <path>]` | config | OK or problem list | Check an existing file's intra-file references and invariants |

`-File` defaults to `./permissionsconfiguration-config.json`; run from the repo root that holds it.

## Typical flow

Define the helper path once (run from the repo root that contains the config):

```powershell
$tool = ".agents\skills\permissions\add-permissions-new\scripts\permissions-tool.py"

python $tool summary                                   # what exists to reference / avoid
python $tool show -Array entityPermissionSets -Contains <entity>   # inspect, if modifying
python $tool plan   -Changes <changesPath>             # preview (review gate)
python $tool apply  -Changes <changesPath> -DryRun     # compute + validate, still no write
python $tool apply  -Changes <changesPath>             # write (after approval)
python $tool validate                                  # final intra-file check
```

## Changes-file schema

The small artifact the model authors. Every section and array is optional.

```json
{
  "add": {
    "entityPermissionSets": [
      { "shortName": "MD.SuperSet.baggage_cart", "entityInternalName": "baggage_cart",
        "componentInternalName": "MasterData", "permissionSet": "masterdata_super_set",
        "createPermission": true, "executeAllPermission": true,
        "readAllPermission": true, "writeAllPermission": true }
    ]
  },
  "update": {
    "permissionSets": [
      { "match": { "shortName": "masterdata_super_set" },
        "patch": { "componentActionPermissions": { "add": [
          { "componentActionInternalName": "ViewChangeset", "componentInternalName": "MasterData", "executePermission": true }
        ] } } }
    ]
  },
  "remove": {
    "roleDefinitions": [ { "shortName": "obsolete_role" } ]
  }
}
```

- **add** — one entry per new object, **without `id`**. The tool mints a `uuid4` for the entry and for any nested scope filter (`fixedValueFilters` / `delegationFilters`) or delegated role that lacks one. Missing required fields, or a `shortName` that already exists, are reported and block the write.
- **update** — `match` selects exactly one existing entry by `shortName` / `id` (or `displayName` for user organizations); a match that resolves to 0 or >1 entries is an error. `patch` **replaces** a scalar field, or, when the value is `{ "add": [...] }` / `{ "remove": [...] }` on a list field, splices that list (used for adding changeset actions to an existing permission set, attributes to an entity permission set, etc.).
- **remove** — `match` by `shortName` / `id` / `displayName`. Because the configuration is a full snapshot, removing an entry here removes it entirely; treat as a destructive edit requiring confirmation.

## What the tool checks (and what it does not)

`validate` (run automatically inside `apply`, and standalone) enforces what is knowable from the file:

- Unique `id` and unique `shortName` within each array; unique scope-filter `shortName` across all scope types.
- Reference resolution: `entityPermissionSets.permissionSet` and `.scopeFilters[]`, `roleDefinitions.permissionSets[]`, `delegatedRoles.roleDefinition`, and `delegationFilterValues[].scopeType` all resolve to something defined in the file.
- Warnings for the documented silent-drop cases: a referenced fixed-value filter with no `fixedValueItems`, and an empty delegation value.

It deliberately does **not** check catalog/semantic correctness — whether a `componentInternalName`, `entityInternalName`, `attributeInternalName`, or action name actually exists and is spelled/cased right. Only the catalog can adjudicate that (the live file is even internally inconsistent, e.g. `"AODB"` in one place and `"Aodb"` in another). Verify those names against your catalog before applying.

## Auto-correction

The tool normalizes `snake_case` on the fields the skill guarantees are snake_case — `entityInternalName`, `attributePermissions[].attributeInternalName`, and the `entityInternalName` / `attributeInternalName` inside a scope filter's `scopedAttributes`. Each change is reported (e.g. `'BaggageCart' -> 'baggage_cart'`). It does **not** reshape `shortName` (there is no single mandatory pattern in the real data — only uniqueness matters) and does **not** touch `componentInternalName` or action names (those are catalog lookups, not format fixes).

## Intentional limits

- No catalog/schema validation (deferred to the catalog, by design).
- No `version` handling (it is advanced automatically when applied).
- No reordering or reformatting of existing entries — only appended/edited entries change.
- No network calls; validating against the catalog and applying the file are done outside this tool.
- One scope filter per scope type on an entity permission set, and delegation-value completeness across all reachable filters, are conventions the agent confirms — the tool warns on the simple cases but does not fully simulate how scopes resolve when access is evaluated.
