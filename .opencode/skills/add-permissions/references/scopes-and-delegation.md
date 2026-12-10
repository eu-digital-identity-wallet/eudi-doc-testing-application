# Reference — Scope Types (`scopeTypes[]`) and User Organizations / Delegated Roles (`userOrganizations[]`)

This is the **row-level scoping** story: a Scope Type defines *how* rows are filtered (which attributes, and either fixed values or a per-role delegated value); an Entity Permission Set opts in via `scopeFilters`; and a Delegated Role supplies the concrete value for a tenant. Get any link wrong and the scoped permission is silently dropped, so wire all three together.

## Contents
- [Scope Type — fields & template](#scope-type)
- [Fixed Value Filter vs Delegation Filter](#filter-kinds)
- [Scoped attributes](#scoped-attributes)
- [User Organization & Delegated Role — fields & template](#user-org)
- [Delegation filter values, `*` wildcard, `{userid}` placeholder](#values)
- [End-to-end scoping example](#example)

<a name="scope-type"></a>
## Scope Type — fields & template

Add to `scopeTypes[]`.

| Field | Type | Required | Meaning |
|---|---|---|---|
| `id` | GUID | yes | unique reconcile key |
| `shortName` | string | yes | unique; referenced by delegation filter values |
| `longName` | string | no | display |
| `description` | string | no | free text |
| `masterDataTableName` | string | yes | may be `""` |
| `fixedValueFilters` | array | yes (may be `[]`) | filters with values baked into the config |
| `delegationFilters` | array | yes (may be `[]`) | filters whose value is supplied per delegated role |

Each filter (in either array) needs its **own** `id` (GUID). Filter `shortName`s must be unique across all filters (this is what `entityPermissionSets[].scopeFilters` references).

```json
{
  "id": "{SCOPE_TYPE_GUID}",
  "shortName": "{scope_type_short_name}",
  "longName": "{Long Name}",
  "description": "{what this scopes}",
  "masterDataTableName": "",
  "fixedValueFilters": [],
  "delegationFilters": [
    {
      "id": "{FILTER_GUID}",
      "shortName": "{filter_short_name}",
      "longName": "{Long Name}",
      "description": "{...}",
      "scopedAttributes": [
        { "attributeInternalName": "is_prioritized", "entityInternalName": "sales_order_item", "componentInternalName": "AODB" }
      ]
    }
  ]
}
```

<a name="filter-kinds"></a>
## Fixed Value Filter vs Delegation Filter

| | Fixed Value Filter | Delegation Filter |
|---|---|---|
| Array | `fixedValueFilters` | `delegationFilters` |
| Values | `fixedValueItems` (list of strings) in the config | supplied per delegated role via `delegationFilterValues` |
| Extra field | `"fixedValueItems": ["A","B"]` | none |
| Effect | fixed row filter | value supplied per role; `*` = unrestricted |

Fixed Value Filter template (adds `fixedValueItems`):
```json
{
  "id": "{FILTER_GUID}",
  "shortName": "{filter_short_name}",
  "longName": "", "description": "{...}",
  "scopedAttributes": [ { "attributeInternalName": "region", "entityInternalName": "flight", "componentInternalName": "Aodb" } ],
  "fixedValueItems": [ "EU", "US" ]
}
```

<a name="scoped-attributes"></a>
## Scoped attributes

Each `scopedAttributes` item names the attribute the filter restricts on, fully qualified:
```json
{ "attributeInternalName": "<attr>", "entityInternalName": "<entity>", "componentInternalName": "<Component>" }
```
All three must exist in the catalog. When an Entity Permission Set references this filter, the filter must scope an attribute of *that same* entity, or the link is rejected when applied.

<a name="user-org"></a>
## User Organization & Delegated Role — fields & template

Add to `userOrganizations[]`. A User Organization is a tenant; its Delegated Roles are the roles users are actually assigned (the `id` here is the role identifier a user actually holds).

| Field | Type | Required | Meaning |
|---|---|---|---|
| `id` | GUID | yes | unique reconcile key (tenant) |
| `displayName` | string | yes | tenant name |
| `delegatedRoles` | array | yes (may be `[]`) | roles granted to this tenant |

Delegated role item:

| Field | Type | Required | Meaning |
|---|---|---|---|
| `id` | GUID | yes | the role identifier users actually hold |
| `displayName` | string | yes | role name shown to users |
| `roleDefinition` | string (ref) | yes | `shortName` of an existing Role Definition |
| `delegationFilterValues` | array | yes (may be `[]`) | one value per delegation filter the role’s permission sets use |

```json
{
  "id": "{USER_ORG_GUID}",
  "displayName": "{Tenant Name}",
  "delegatedRoles": [
    {
      "id": "{DELEGATED_ROLE_GUID}",
      "displayName": "{Role display name}",
      "roleDefinition": "{role_definition_short_name}",
      "delegationFilterValues": [
        { "scopeType": "{scope_type_short_name}", "value": "{value}" }
      ]
    }
  ]
}
```

<a name="values"></a>
## Delegation filter values, `*` wildcard, `{userid}` placeholder

- `delegationFilterValues[]` item: `{ "scopeType": "<scope_type_short_name>", "value": "<value>" }`.
- You must supply a value for **every** delegation filter reachable through the role’s permission sets, or the delegated role is reported as missing a value (and that scoped permission would grant nothing).
- **`"value": "*"`** — wildcard: the filter is ignored → the role gets unrestricted access for that scope.
- **`"value": "{userid}"`** — replaced at evaluation time with the caller’s user id → "only my own records".

<a name="example"></a>
## End-to-end scoping example

To restrict a role to prioritized sales-order items:
1. **Scope Type** `Is Prioritized` with a **delegation filter** `SO Items Is Prioritized` scoping `is_prioritized` on `sales_order_item`.
2. **Entity Permission Set** on `sales_order_item` adds `"scopeFilters": ["SO Items Is Prioritized"]`.
3. **Delegated Role** adds `{ "scopeType": "Is Prioritized", "value": "true" }` (or `"*"` for unrestricted).

All three must line up. Missing step 3 (no value) → the scoped permission is silently dropped and the role sees nothing through that scope.
