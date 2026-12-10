# Reference — Entity Permission Sets (`entityPermissionSets[]`)

An entity permission set grants a role a set of permissions **on one entity**, inside **one Permission Set**. It is the atom of entity access; what each field grants is listed in `architecture.md`. Add entries to the top-level `entityPermissionSets` array.

## Contents
- [Full field reference](#fields)
- [Pattern: Super Set (full access)](#super-set)
- [Pattern: Super Read Only Set](#read-only)
- [Pattern: partial attribute access](#attributes)
- [Pattern: specific entity actions](#actions)
- [Pattern: row-scoped access](#scoped)
- [AODB vs MasterData](#aodb-vs-md)
- [Naming conventions](#naming)
- [Common mistakes](#mistakes)

<a name="fields"></a>
## Full field reference

| Field | Type | Required | Meaning |
|---|---|---|---|
| `id` | GUID | yes | unique; reconcile key. New entry → new GUID. |
| `shortName` | string | yes | unique across all entity permission sets. |
| `longName` | string | no | display; often `""`. |
| `group` | string/null | no | usually `null`. |
| `description` | string | no | free text. |
| `componentInternalName` | string (ref) | yes | the owning Component’s `internalName`, exactly as registered (e.g. `Aodb`, `MasterData`). |
| `entityInternalName` | string (ref) | yes | the Entity’s `internalName` (snake_case) under that component. |
| `permissionSet` | string (ref) | yes | `shortName` of an existing Permission Set this access is added to. |
| `createPermission` | bool | yes | may create new records. |
| `readAllPermission` | bool | yes | may read every attribute. |
| `writeAllPermission` | bool | yes | may write every attribute. |
| `executeAllPermission` | bool | yes | may execute every entity action. |
| `attributePermissions` | array | yes (may be `[]`) | per-attribute read/write; see below. |
| `entityActionPermissions` | array | yes (may be `[]`) | per-action execute; see below. |
| `scopeFilters` | array of string | yes (may be `[]`) | `shortName`s of scope filters; ≤1 per Scope Type. |

`attributePermissions[]` item: `{ "attributeInternalName": "<attr>", "readAccessPermission": bool, "writeAccessPermission": bool }` (a row where both are false is not stored — omit it).

`entityActionPermissions[]` item: `{ "entityActionInternalName": "<action>", "executePermission": true }` (execute=false is not stored — omit it).

<a name="super-set"></a>
## Pattern: Super Set (full, unrestricted access)

All four flags true, no attribute/action/scope entries — one scopeless permission that lets the role do everything on the entity.

```json
{
  "id": "{GUID}",
  "longName": "",
  "shortName": "{ComponentShort}.Super Set.{entity_internal_name}",
  "group": null,
  "description": "Full access to {Display Name} entity.",
  "entityInternalName": "{entity_internal_name}",
  "componentInternalName": "{ComponentInternalName}",
  "permissionSet": "{super_set_permission_set_short_name}",
  "entityActionPermissions": [],
  "attributePermissions": [],
  "createPermission": true,
  "executeAllPermission": true,
  "readAllPermission": true,
  "writeAllPermission": true,
  "scopeFilters": []
}
```

<a name="read-only"></a>
## Pattern: Super Read Only Set

Only `readAllPermission` is true.

```json
{
  "id": "{GUID}",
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
```

<a name="attributes"></a>
## Pattern: partial attribute access

When the role should read/write only some attributes, set the "all" flags off and list attributes. Real example (from the live config) — full access spelled out per attribute is unnecessary, but partial access looks like:

```json
{
  "id": "{GUID}",
  "shortName": "{ComponentShort}.Limited.{entity_internal_name}",
  "longName": "", "group": null, "description": "Limited access to {Display Name}.",
  "entityInternalName": "{entity_internal_name}",
  "componentInternalName": "{ComponentInternalName}",
  "permissionSet": "{permission_set_short_name}",
  "createPermission": false,
  "readAllPermission": false,
  "writeAllPermission": false,
  "executeAllPermission": false,
  "attributePermissions": [
    { "attributeInternalName": "some_attribute", "readAccessPermission": true, "writeAccessPermission": false },
    { "attributeInternalName": "another_attribute", "readAccessPermission": true, "writeAccessPermission": true }
  ],
  "entityActionPermissions": [],
  "scopeFilters": []
}
```

Note: `attributePermissions` are **ignored while `readAllPermission`/`writeAllPermission` are true** — so never add them to a Super Set. They only add access on top of an otherwise-restricted set.

<a name="actions"></a>
## Pattern: specific entity actions

```json
"entityActionPermissions": [
  { "entityActionInternalName": "approve", "executePermission": true },
  { "entityActionInternalName": "reject",  "executePermission": true }
]
```
`executeAllPermission: true` already grants every action, so only list actions when `executeAllPermission` is false.

<a name="scoped"></a>
## Pattern: row-scoped access

Reference a scope filter’s `shortName` to restrict which rows the permission applies to:

```json
"scopeFilters": [ "SO Items Is Prioritized" ]
```
Rules: at most **one** filter per Scope Type on a given entity permission set; the filter must scope an attribute that belongs to *this* entity; and the filter must have values (fixed items, or a delegated value supplied by the delegated role) or the whole scoped permission is silently dropped. See `scopes-and-delegation.md`.

<a name="aodb-vs-md"></a>
## AODB vs MasterData

- Set `componentInternalName` to the component as registered in the catalog. In the live model AODB entities sit under `"Aodb"` and MasterData under `"MasterData"` — **verify, do not assume `"AODB"`.**
- **MasterData** entities additionally rely on **changeset component actions** on the Permission Set (not on the entity permission set). See `permission-sets-and-roles.md` → "Changeset component actions".

<a name="naming"></a>
## Naming conventions (observed in the live config)

- `shortName`: `"{ComponentShort}.{SetKind}.{entity_internal_name}"`, e.g. `MD.SuperSet.aircraft_type_door`, or with spaces `MasterData.Super Set.aircraft_type_door`. Conventions vary; the hard rule is **uniqueness**.
- `longName`: frequently `""`. `group`: frequently `null`.
- `permissionSet`: a Permission Set `shortName` such as `masterdata_super_set`, `aodb_super_set`, `aodb_standard_access_set` — **not** the literal words "Super Set". Use the real existing set name.

<a name="mistakes"></a>
## Common mistakes

- Hard-coding `"componentInternalName": "AODB"` when the catalog uses `"Aodb"` → silently no access.
- Setting `permissionSet` to `"Super Set"` instead of the actual Permission Set `shortName`.
- Adding `attributePermissions`/`entityActionPermissions` to a Super Set (redundant; flags already grant all).
- Adding a `scopeFilters` reference without supplying the filter’s values → scope dropped, no access.
- Reusing an existing `id` → overwrites that entry. Colliding a `shortName` with a different `id` → rejected when applied.
