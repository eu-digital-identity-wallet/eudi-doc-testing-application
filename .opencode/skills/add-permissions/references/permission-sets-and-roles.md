# Reference — Permission Sets (`permissionSets[]`) and Role Definitions (`roleDefinitions[]`)

Permission Sets are the assignable grouping unit: Entity Permission Sets point *into* a Permission Set, and a Permission Set also carries **component-level actions** (UI actions, MasterData changeset actions). Role Definitions bundle Permission Sets into a role that can be delegated to a tenant.

## Contents
- [Permission Set — fields & template](#permission-set)
- [Component action permissions](#component-actions)
- [Changeset component actions (MasterData)](#changeset)
- [Role Definition — fields & template](#role-definition)
- [How they connect](#connect)

<a name="permission-set"></a>
## Permission Set — fields & template

Add to `permissionSets[]`.

| Field | Type | Required | Meaning |
|---|---|---|---|
| `id` | GUID | yes | unique reconcile key |
| `shortName` | string | yes | unique; **this is the name Entity Permission Sets and Role Definitions reference** |
| `longName` | string | no | display |
| `group` | string/null | no | usually `null` |
| `description` | string | no | free text |
| `componentActionPermissions` | array | yes (may be `[]`) | component-level actions granted (see below) |

Entity Permission Sets are **not** nested here — they live in `entityPermissionSets[]` and point back via their `permissionSet` field. A Permission Set with only entity access has `componentActionPermissions: []`.

```json
{
  "id": "{GUID}",
  "longName": "{Long Name}",
  "shortName": "{permission_set_short_name}",
  "group": null,
  "description": "{what this set grants}",
  "componentActionPermissions": []
}
```

<a name="component-actions"></a>
## Component action permissions

Each item grants execute on one component-level action:

```json
{ "componentInternalName": "{Component}", "componentActionInternalName": "{action}", "executePermission": true }
```

`componentInternalName` and `componentActionInternalName` must match the catalog exactly. Each one grants the role the ability to execute that component-level action. Example from the live config (UI + UserProfiles actions on one set):

```json
"componentActionPermissions": [
  { "componentActionInternalName": "admin.roles",         "componentInternalName": "UI",           "executePermission": true },
  { "componentActionInternalName": "home.dashboard",      "componentInternalName": "UI",           "executePermission": true },
  { "componentActionInternalName": "view_system_layouts", "componentInternalName": "UserProfiles",  "executePermission": true }
]
```

<a name="changeset"></a>
## Changeset component actions (MasterData)

MasterData entities are edited through changesets; the changeset actions are component actions on the relevant Permission Set. When adding the **first** MasterData entity to a set, ensure these are present (check first — add only if missing).

**Super Set** — all 8 changeset actions:
```json
{ "componentActionInternalName": "ViewChangeset",                    "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "CreateChangeset",                  "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "UpdateChangesetSameRole",          "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "ReviewChangesetSameRole",          "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "PublishChangesetSameRole",         "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "ReviewChangesetSameOrganization",  "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "PublishChangesetSameOrganization", "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "PublishChangesetAll",              "componentInternalName": "MasterData", "executePermission": true }
```

**Super Read Only Set** — 2 changeset actions:
```json
{ "componentActionInternalName": "ViewChangeset",            "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "PublishChangesetSameRole", "componentInternalName": "MasterData", "executePermission": true }
```

**Filter Quantity Set** — 4 changeset actions:
```json
{ "componentActionInternalName": "ViewChangeset",             "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "UpdateChangesetSameRole",   "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "ReviewChangesetSameRole",   "componentInternalName": "MasterData", "executePermission": true },
{ "componentActionInternalName": "PublishChangesetSameRole",  "componentInternalName": "MasterData", "executePermission": true }
```

<a name="role-definition"></a>
## Role Definition — fields & template

Add to `roleDefinitions[]`.

| Field | Type | Required | Meaning |
|---|---|---|---|
| `id` | GUID | yes | unique reconcile key |
| `shortName` | string | yes | unique; referenced by delegated roles |
| `longName` | string | no | display |
| `group` | string/null | no | usually `null` |
| `description` | string | no | free text |
| `requiresMultiFactorAuthentication` | bool | yes | whether acting in this role requires MFA |
| `permissionSets` | array of string | yes | `shortName`s of existing Permission Sets to bundle |

```json
{
  "id": "{GUID}",
  "longName": "{Long Name}",
  "shortName": "{role_definition_short_name}",
  "group": null,
  "description": "{what this role can do}",
  "requiresMultiFactorAuthentication": false,
  "permissionSets": [ "{permission_set_short_name_1}", "{permission_set_short_name_2}" ]
}
```

<a name="connect"></a>
## How they connect

```
entityPermissionSets[].permissionSet  ─────▶  permissionSets[].shortName
roleDefinitions[].permissionSets[]    ─────▶  permissionSets[].shortName
userOrganizations[].delegatedRoles[].roleDefinition ─▶ roleDefinitions[].shortName   (see scopes-and-delegation.md)
```

A role’s effective access = the union of the entity permission sets and component actions of all the Permission Sets it lists. Removing a Permission Set from a role, or a Role Definition that users still hold, is a destructive change — confirm it before applying; see `rules-and-validation.md`.
