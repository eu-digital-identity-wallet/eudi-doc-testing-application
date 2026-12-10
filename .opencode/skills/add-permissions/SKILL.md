---
name: add-permissions-new
description: 'Add or edit entries in the Permissions Configuration file (permissionsconfiguration-config.json) via the bundled deterministic scripts/permissions-tool.py helper (keeps the large ~360 KB config JSON out of model context). Covers all five levels — Entity Permission Sets (Super Set / Super Read Only Set), Permission Sets (+ component/changeset actions), Role Definitions, Scope Types (fixed-value & delegation filters), and User Organizations / Delegated Roles. Use whenever a new entity, role, permission set, scope type, or delegated role needs permissions configured, or when someone says "add permissions", "entity permissions", "permission set", "role definition", "scope type", "delegated role", "changeset actions", "Super Set", or "Super Read Only Set". Do NOT use for modifying existing entries without confirmation, and do NOT invent component/entity/attribute internal names — always verify them against the schema catalog.'
compatibility: Requires Python 3 on PATH. permissions-tool.py uses the standard library only — no third-party packages, jq, or Node.
license: MIT
metadata:
  version: "1.0"
  maintainer: Pulse Team
  last_updated: "2026-07-23"
  categories: security, permissions
  scope: platform:pulse
---

# Add Permissions

Add or extend entries in the Permissions Configuration. This skill covers the **whole** configuration, not just entity permissions. The configuration lives at `permissionsconfiguration-config.json` in the repo root.

You do **not** hand-edit that 360 KB file, and you never paste it into the conversation. All bulk file I/O goes through the bundled helper `scripts/permissions-tool.py`: it summarizes what already exists, mints GUIDs, merges a small **changes file** into the config, and validates the result — while you (with the user) make the decisions. That is what avoids pushing the full file for a modify, and avoids rebuilding the full file for a create.

Before authoring anything, understand the shape you are editing: read `references/architecture.md` once — it explains how the configuration file is organized and what each field does, so you know *why* each field matters. The per-object JSON templates live in the other reference files; `references/permissions-tool-design.md` documents exactly what the helper does and does not do.

## Operating rules (read before doing anything)

This skill edits **security configuration**, where a wrong guess silently grants or revokes access. Work as a careful assistant, not an autonomous author:

- **Consult, don't assume.** Pin down exactly what is being added and confirm it with the user before writing. Never add, remove, or change an entry on your own initiative. Anything the user hasn't given you — a name, a `shortName`, a permission set, a scope value — must be **asked for, not invented or defaulted**. (The tool mints GUIDs; that is the one thing you don't ask about.)
- **Recommend, then wait.** You may *propose* values from the patterns in this skill (a conventional `shortName`, "you likely also want a read-only set"), but present them as suggestions and get explicit approval before running `apply`. Do not proceed without the user's go-ahead.
- **If something looks wrong, stop and say so.** If `plan` reports a collision or unresolved reference, or the request contradicts the rules in `references/rules-and-validation.md` — a name that won't resolve, a duplicate `shortName`, a removal that would strand assigned users — don't work around it. Tell the user and stop.
- **Auto-correct mandatory formats.** A few fields have a *required shape*: entity/attribute `internalName` are snake_case. If the user gives one in the wrong shape (e.g. `SalesOrderItem`), the tool converts it (→ `sales_order_item`) and reports the change; surface that to the user. This is a formatting fix only. It does **not** apply to catalog names you must match exactly (component/entity/attribute names) — those you verify against the catalog, never reshape or guess.
- **Question vs. change.** If the user is only *asking* ("how do scope filters work?", "what is a Super Set?"), answer with an explanation or guidance and run no write commands. Only run `apply` once the user has actually asked to add/modify configuration **and** confirmed the details.

## Prerequisites

1. The access catalog referenced by your entries already exists. Components, Entities, Attributes, Entity Actions and Component Actions come from a catalog you *reference* — they are **not** created by this file. You can only reference them by their exact `internalName`.
2. You know the exact `internalName`s you will reference (snake_case entity/attribute names, the component name as registered — e.g. `Aodb`, `MasterData`, `UserProfiles`). Verify spelling and casing against the catalog; a wrong name does **not** raise an error, it silently grants nothing.
3. For entries that reference other config objects by `shortName` (a Permission Set, Scope Filter, Role Definition or Scope Type), that target exists in the same file or has already been applied. Run `summary` (below) to confirm it exists — `plan` will also fail loudly if it does not.
4. Python 3 is on PATH and the helper is present at `.agents\skills\permissions\add-permissions-new\scripts\permissions-tool.py`, and you can find `permissionsconfiguration-config.json` (run from the repo root that holds it, or pass `-File`).

Check all four **before** editing. If any is unmet — the catalog entry doesn't exist, you can't confirm an `internalName`, a referenced `shortName` isn't defined anywhere, or Python/the helper/the config file is missing — **stop immediately**. Tell the user which prerequisite failed, how to satisfy it (e.g. get the missing catalog entry registered first, or add the referenced object in the same changes file), and do not continue on assumption.

## Which configuration object are you adding?

Pick the level, then open its reference file for the JSON shape and rules. Each object goes into the matching top-level array of the config, via the changes file's `add` / `update` / `remove` sections.

| You want to… | Array | Reference file |
|---|---|---|
| Give a role access to an **entity** (CRUD, attributes, entity actions, row scoping) | `entityPermissionSets` | `references/entity-permission-sets.md` |
| Group entity access + **component/changeset actions** into an assignable unit | `permissionSets` | `references/permission-sets-and-roles.md` |
| Define a **role** that bundles permission sets | `roleDefinitions` | `references/permission-sets-and-roles.md` |
| Define a **scope type** and its fixed-value / delegation **filters** | `scopeTypes` | `references/scopes-and-delegation.md` |
| Assign a role to a **tenant** as a **delegated role** (+ filter values) | `userOrganizations` | `references/scopes-and-delegation.md` |

The most common task — configuring permissions for a newly added entity — is worked inline below (Steps 1–3). For every other object, follow the same three steps but take the field shape from the reference file.

## Required Questions

Before editing, ask and confirm:
1. Which configuration object(s) are being added, and into which array.
2. For an entity: the display name and entity `internalName` (snake_case), and the **component `internalName`** exactly as registered (do not assume `AODB`; it is often `Aodb`, `MasterData`, etc.).
3. The **`shortName`** of the Permission Set this entity access belongs to (must be an existing Permission Set — confirm with `summary`).
4. Whether this is an edit to an existing entry (needs explicit confirmation — the configuration is a full snapshot; see `references/rules-and-validation.md`).

## Step 1: Generate Unique GUIDs

You no longer hand-generate or paste GUIDs, and you never open the 360 KB file to find a free one. The tool mints a unique `id` (`uuid4`) for every new entry — and for nested scope filters and delegated roles — when you run `apply`. (Reusing an existing `id` still overwrites that entry, which is exactly why you let the tool mint them rather than copying one.)

Your real first move is to **get your bearings** so you reference names that exist and don't collide with an existing `shortName`. Define the helper path once and run from the repo root that holds the config:

```powershell
$tool = ".agents\skills\permissions\add-permissions-new\scripts\permissions-tool.py"

python $tool summary                                              # version, counts, and every referenceable name
python $tool show -Array entityPermissionSets -Contains <entity> # inspect existing entries (esp. before a modify)
python $tool show -Array permissionSets -Match shortName=<name>  # dump one entry in full
```

## Step 2: Create the configuration entries

Author a small **changes file** (e.g. `changes.json`) — never hand-edit the big config. The templates below are the *entry shape*; drop them into the changes file's `add` section (the tool mints `id`, so omit it).

**Common case — permissions for a new entity.** Add TWO entries to `entityPermissionSets`: a full-access "Super Set" and a read-only "Super Read Only Set". Replace every `{placeholder}`; keep the field set exactly.

```json
{
  "add": {
    "entityPermissionSets": [
      {
        "longName": "",
        "shortName": "{ComponentShort}.Super Set.{entity_internal_name}",
        "group": null,
        "description": "Full access to {Display Name} entity.",
        "entityInternalName": "{entity_internal_name}",
        "componentInternalName": "{ComponentInternalName}",
        "permissionSet": "{permission_set_short_name}",
        "entityActionPermissions": [],
        "attributePermissions": [],
        "createPermission": true,
        "executeAllPermission": true,
        "readAllPermission": true,
        "writeAllPermission": true,
        "scopeFilters": []
      },
      {
        "longName": "",
        "shortName": "{ComponentShort}.Super Read Only Set.{entity_internal_name}",
        "group": null,
        "description": "Read-only access to {Display Name} entity.",
        "entityInternalName": "{entity_internal_name}",
        "componentInternalName": "{ComponentInternalName}",
        "permissionSet": "{read_only_permission_set_short_name}",
        "entityActionPermissions": [],
        "attributePermissions": [],
        "createPermission": false,
        "executeAllPermission": false,
        "readAllPermission": true,
        "writeAllPermission": false,
        "scopeFilters": []
      }
    ]
  }
}
```

Notes that keep these entries correct (details in `references/entity-permission-sets.md`):
- `componentInternalName` and `permissionSet` are **references by name** — they must match existing catalog / config entries exactly. Do not hard-code `AODB`; use the real registered name. The tool will not catch a wrong catalog name (it can't); `plan` *will* catch a `permissionSet` that doesn't exist.
- A Super Set is deliberately **scopeless with all four flags true** → full unrestricted access. A Super Read Only Set has only `readAllPermission: true`.
- Only add `attributePermissions` / `entityActionPermissions` when you want *partial* access — they are ignored while the matching `readAll`/`writeAll`/`executeAll` flag is true, so never add them to a Super Set.
- Add `scopeFilters` only when the row-level access is restricted, and only after the referenced filter exists and its values are supplied — see `references/scopes-and-delegation.md`.

**Modifying an existing entry** (e.g. flip a flag, add an attribute): use an `update` op that matches by `shortName` and patches only the changed field — this touches that one entry, nothing else:

```json
{ "update": { "entityPermissionSets": [
  { "match": { "shortName": "Aodb.Super Read Only Set.flight" },
    "patch": { "attributePermissions": { "add": [
      { "attributeInternalName": "gate", "readAccessPermission": true, "writeAccessPermission": false } ] } } }
] } }
```

**Any other object type** (Permission Set, Role Definition, Scope Type, User Organization): take the field shape from the reference file in the router table above and put it under the matching array in `add`. The workflow (gather names → author changes file → `plan` → dry-run `apply` → `apply` → `validate`) is identical.

## JSON Syntax Rules

The tool owns the big file's syntax, so you no longer manage commas or trailing commas in the 360 KB document, and you never risk reformatting it: `apply` serializes valid JSON and **preserves the file's exact on-disk style** (minified, no BOM, no trailing newline) with every untouched entry byte-for-byte intact. Your only syntax job is that the **changes file itself is valid JSON** — a small, easy file. `plan` and `apply` will refuse to run on a malformed changes file and tell you where it broke.

## Changeset Component Action Permissions

Component-level actions (including MasterData changeset actions and UI actions) live on **Permission Sets**, not on Entity Permission Sets, as `componentActionPermissions`. For MasterData entities, the changeset actions must be present on the relevant permission set. First check whether they already exist (`show -Array permissionSets -Match shortName=<set>`); add only if this is the first entity that needs them, via an `update` op:

```json
{ "update": { "permissionSets": [
  { "match": { "shortName": "masterdata_super_set" },
    "patch": { "componentActionPermissions": { "add": [
      { "componentActionInternalName": "ViewChangeset",   "componentInternalName": "MasterData", "executePermission": true },
      { "componentActionInternalName": "CreateChangeset", "componentInternalName": "MasterData", "executePermission": true }
    ] } } }
] } }
```

The full action lists per set (Super Set = 8, Super Read Only Set = 2, Filter Quantity Set = 4) are in `references/permission-sets-and-roles.md` → "Changeset component actions".

## Step 3: Validate

Preview, dry-run, then write — each step is a gate:

```powershell
python $tool plan  -Changes changes.json          # what it will do + will the result be valid? (no write)
python $tool apply -Changes changes.json -DryRun  # recompute + validate, still no write
python $tool apply -Changes changes.json          # write after approval
python $tool validate                             # final intra-file check on the written file
Remove-Item changes.json                          # delete the temporary changes file once apply succeeded
```

`plan` is the review point: show the user the adds/updates/removes, the minted GUIDs, any snake_case auto-corrections, and any collision or unresolved-reference errors. `apply` refuses to write if the result would be invalid. Intra-file validation is all the tool can do: it cannot tell whether a catalog name (component, entity, attribute, action) is spelled or cased correctly — verify those against your catalog. Applying the finished file is done through your configuration API, outside this skill. See `references/rules-and-validation.md`.

## Quality Checklist

- [ ] Ran `summary` / `show` first; referenced `shortName`s (permission set, scope filter, role definition, scope type) exist
- [ ] Referenced catalog `internalName`s (component, entity, attribute, actions) verified against the schema (the tool can't check these)
- [ ] Change authored as a small changes file; the big config was not hand-edited or pasted into context
- [ ] `plan` is clean — no collisions, no unresolved references; snake_case auto-corrections reviewed with the user
- [ ] Super Set entry: all four permission flags `true`, no attribute/action/scope entries
- [ ] Super Read Only Set entry: only `readAllPermission` is `true`
- [ ] Any `scopeFilters` reference has its filter defined AND its values supplied (fixed items or a delegated value)
- [ ] `apply -DryRun` validated OK before the real `apply`
- [ ] For MasterData: changeset component action permissions present on the permission set (or confirmed already present)
- [ ] Full-snapshot understood: `apply` preserves existing entries; a `remove` is a real deletion and was confirmed
- [ ] For any edit/removal of an existing entry: explicitly confirmed with the user
- [ ] After a successful `apply`: the temporary `changes.json` was deleted

## Finishing up

When the work is done — whether you edited the file or just answered a question — close with a short **summary** so the user has context: what was added or changed (which arrays, the `shortName`s, and the GUIDs the tool minted), and anything you auto-corrected.

Once `apply` has succeeded, **delete the temporary `changes.json`** — it has served its purpose and the written config file is now the source of truth; leaving it behind risks it being re-applied or mistaken for pending work.

## Recommended next steps

Always close by telling the user what still has to happen for the change to take effect — don't leave them to guess. List the concrete follow-ups that apply, for example:
- Apply the written config file through your configuration API (this skill only edits the file; it does not deploy it).
- Supply delegated-role filter values if a delegated role was added.
- Add the changeset component actions on the permission set for a MasterData entity, if they aren't already present.

## See Also

- `references/permissions-tool-design.md` — what `permissions-tool.py` does, its commands, and the changes-file schema
- `references/architecture.md` — how the configuration file is organized and what each field does (read first)
- `references/entity-permission-sets.md` — entity access patterns (Super Set, partial, scoped; AODB vs MasterData)
- `references/permission-sets-and-roles.md` — permission sets, component/changeset actions, role definitions
- `references/scopes-and-delegation.md` — scope types, fixed/delegation filters, delegated roles, `*` and `{userid}`
- `references/rules-and-validation.md` — snapshot semantics, reference order, uniqueness, validation
- `processing-pipeline/create-entity` — create the entity schema first
- `masterdata/add-entity` — add a MasterData entity (includes permissions)
- `pulse/enable-masterdata` — enable the MasterData module end-to-end
