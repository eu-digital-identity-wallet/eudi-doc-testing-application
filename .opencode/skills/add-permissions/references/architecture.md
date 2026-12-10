# How the permissions configuration is organized

Read this once before editing. It explains how `permissionsconfiguration-config.json` is structured and what each field does, so you configure permissions correctly instead of copying JSON blindly. It describes *behavior* — the JSON templates for each object live in the other reference files.

## Contents
- [The file at a glance](#at-a-glance)
- [How the arrays reference each other](#references)
- [What this file defines vs only references](#defines-vs-references)
- [What each entity permission field grants](#fields)
- [How row scoping works](#scoping)
- [Silent-failure modes to avoid](#silent)

<a name="at-a-glance"></a>
## The file at a glance

One JSON object: a `version` number plus five arrays. Each array holds one kind of configuration object, identified by a unique `id` (GUID) and a unique `shortName`.

| Array | Holds | One entry is… |
|---|---|---|
| `scopeTypes` | scope types and their filters | a way to restrict *which rows* a permission applies to |
| `permissionSets` | permission sets (+ component / changeset actions) | an assignable grouping of access |
| `entityPermissionSets` | entity permission sets | access to **one entity**, inside **one** permission set |
| `roleDefinitions` | role definitions | a role that bundles permission sets |
| `userOrganizations` | tenants and their delegated roles | a tenant, plus the roles its users actually hold |

<a name="references"></a>
## How the arrays reference each other

Objects are wired together **by `shortName`** (not by `id`):

```
entityPermissionSets[]  ── permissionSet ─────────────────────────▶  permissionSets[].shortName
entityPermissionSets[]  ── scopeFilters[] ────────────────────────▶  a filter's shortName (inside scopeTypes[])
roleDefinitions[]       ── permissionSets[] ──────────────────────▶  permissionSets[].shortName
userOrganizations[]     ── delegatedRoles[].roleDefinition ───────▶  roleDefinitions[].shortName
userOrganizations[]     ── delegatedRoles[].delegationFilterValues[].scopeType ─▶ scopeTypes[].shortName
```

Read as an **assignment chain**: an entity's access lives in an *entity permission set* → grouped into a *permission set* → bundled into a *role definition* → handed to a tenant as a *delegated role*, which is the role a user actually holds. A referenced `shortName` must exist — in the same file or already applied — or the reference does not resolve.

<a name="defines-vs-references"></a>
## What this file defines vs only references

- **Defined here** (added / updated when the file is applied): the five arrays above — entity permission sets, permission sets, role definitions, scope types (and their filters), user organizations (and their delegated roles / filter values).
- **Only referenced** (must already exist in the catalog): `Component`, `Entity`, `Attribute`, `EntityAction`, `ComponentAction`, named by their exact `internalName`. This file cannot create them — a reference to a name that is not in the catalog grants nothing.

<a name="fields"></a>
## What each entity permission field grants

An entity permission set's fields decide what the role can do on that entity:

| Field | What it grants |
|---|---|
| `createPermission` | may create new records |
| `readAllPermission` | may read every attribute |
| `writeAllPermission` | may write every attribute |
| `executeAllPermission` | may execute every entity action |
| `attributePermissions[].readAccessPermission` | may read one specific attribute |
| `attributePermissions[].writeAccessPermission` | may write one specific attribute |
| `entityActionPermissions[].executePermission` | may execute one specific entity action |
| `scopeFilters[]` | restricts the permission to the rows the filter matches |

The per-attribute and per-action entries only **add** access on top of an otherwise-restricted set — they are ignored while the matching `readAll` / `writeAll` / `executeAll` flag is true. So a "Super Set" (all four flags true, no scope) grants full, unrestricted access, and adding attribute/action entries to it is redundant.

Component-level actions (UI actions, MasterData changeset actions) live on the **permission set** (`componentActionPermissions`), not on the entity permission set.

<a name="scoping"></a>
## How row scoping works

Scoping limits *which records* a permission applies to:

- **No scope filter** → the permission applies to **all** records.
- **A scope filter with values** → the permission applies only to records whose value for the filtered attribute is one of those values. A permission applies to a record only if **every** one of its scope filters matches.
- **A scope filter with no values** → the whole scoped permission is **dropped** (no access). Fixed-value filters carry their values in the file; delegation filters get their value per delegated role — a missing value means no access.

Two special delegation values:
- **`*`** — wildcard: the filter is ignored → unrestricted for that scope.
- **`{userid}`** — replaced with the current user's id → "only my own records".

Access from multiple qualifying sets combines: if any set grants access, it is granted.

<a name="silent"></a>
## Silent-failure modes to avoid

These do **not** raise an error — they just grant nothing, which is easy to miss:
- A referenced `internalName` (component, entity, attribute, action) that is not in the catalog, or has the wrong case → grants nothing.
- A scope filter with no supplied values (fixed items missing, or no delegated value) → the scoped permission is dropped.
- Reusing an existing `id` → silently **overwrites** that entry. Let the tool mint new GUIDs instead.
