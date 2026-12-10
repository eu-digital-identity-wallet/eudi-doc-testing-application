#!/usr/bin/env python3
"""permissions-tool.py — deterministic helper for permissionsconfiguration-config.json.

Bundled with the `add-permissions-new` skill. Standard library only
(`json`, `re`, `argparse`, `uuid`, `os`, `copy`, `sys`) — no third-party packages,
no jq/Node/anything external.

Why this exists
---------------
The permissions config is one large (~360 KB) JSON document. Pushing it through the
model wastes context and invites accidental edits. This script does the bulk file I/O
so the *model never has to read or rebuild the whole file*:

  - `summary` / `show`  -> compact views of what already exists (names to reference / avoid)
  - `plan`              -> preview what a small changes file would do (the review gate)
  - `apply`             -> merge the changes file into the config, deterministically
  - `validate`          -> intra-file invariants + reference resolution

The MODEL decides *what* to change and writes a small changes file. The SCRIPT applies it:
generates GUIDs, merges by id / shortName, auto-corrects snake_case names, checks
uniqueness and intra-file references, and preserves the file's exact on-disk style.

Catalog/semantic correctness (does `componentInternalName` exist? is the name spelled
right?) is intentionally NOT checked here — only the server-side
`validatepermissionsconfiguration` endpoint can adjudicate that. This tool guards the
things that are knowable from the file alone.

Changes-file schema (all sections optional; each is {arrayName: [ ... ]}):

  {
    "add": {
      "entityPermissionSets": [ { "shortName": "...", "entityInternalName": "...",
                                  "componentInternalName": "Aodb", "permissionSet": "..." } ]
    },
    "update": {
      "permissionSets": [ { "match": {"shortName": "aodb_super_set"},
                            "patch": { "componentActionPermissions": {"add": [ {...} ]} } } ]
    },
    "remove": {
      "roleDefinitions": [ {"shortName": "obsolete_role"} ]
    }
  }

- add    : entries WITHOUT `id` (the tool mints uuid4, including nested filter/role ids).
- update : match one entry by shortName/id/displayName; `patch` replaces a scalar field,
           or does a list op when the value is {"add": [...]} / {"remove": [...]}.
- remove : match by shortName/id/displayName (guarded — full-snapshot deletion).
"""

import argparse
import copy
import json
import os
import re
import sys
import uuid

ARRAYS = ["entityPermissionSets", "permissionSets", "roleDefinitions", "scopeTypes", "userOrganizations"]
DEFAULT_CONFIG = "permissionsconfiguration-config.json"
GUID_RE = re.compile(r"^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

# Per-array shape: how to reconcile, what is required, defaults, canonical field order,
# which fields get snake_case auto-correction, and which nested lists carry their own id.
SCHEMA = {
    "entityPermissionSets": {
        "match_keys": ["shortName", "id"],
        "required": ["shortName", "entityInternalName", "componentInternalName", "permissionSet"],
        "defaults": {
            "longName": "", "group": None, "description": "",
            "entityActionPermissions": [], "attributePermissions": [],
            "createPermission": False, "executeAllPermission": False,
            "readAllPermission": False, "writeAllPermission": False, "scopeFilters": [],
        },
        "order": ["id", "longName", "shortName", "group", "description", "entityInternalName",
                  "componentInternalName", "permissionSet", "entityActionPermissions",
                  "attributePermissions", "createPermission", "executeAllPermission",
                  "readAllPermission", "writeAllPermission", "scopeFilters"],
        "snake_paths": ["entityInternalName", "attributePermissions[].attributeInternalName"],
        "nested_id_lists": [],
    },
    "permissionSets": {
        "match_keys": ["shortName", "id"],
        "required": ["shortName"],
        "defaults": {"longName": "", "group": None, "description": "", "componentActionPermissions": []},
        "order": ["id", "longName", "shortName", "group", "description", "componentActionPermissions"],
        "snake_paths": [],
        "nested_id_lists": [],
    },
    "roleDefinitions": {
        "match_keys": ["shortName", "id"],
        "required": ["shortName"],
        "defaults": {"longName": "", "group": None, "description": "",
                     "requiresMultiFactorAuthentication": False, "permissionSets": []},
        "order": ["id", "longName", "shortName", "group", "description",
                  "requiresMultiFactorAuthentication", "permissionSets"],
        "snake_paths": [],
        "nested_id_lists": [],
    },
    "scopeTypes": {
        "match_keys": ["shortName", "id"],
        "required": ["shortName"],
        "defaults": {"longName": "", "description": "", "masterDataTableName": "",
                     "fixedValueFilters": [], "delegationFilters": []},
        "order": ["id", "shortName", "longName", "description", "masterDataTableName",
                  "fixedValueFilters", "delegationFilters"],
        "snake_paths": [
            "fixedValueFilters[].scopedAttributes[].entityInternalName",
            "fixedValueFilters[].scopedAttributes[].attributeInternalName",
            "delegationFilters[].scopedAttributes[].entityInternalName",
            "delegationFilters[].scopedAttributes[].attributeInternalName",
        ],
        "nested_id_lists": ["fixedValueFilters", "delegationFilters"],
    },
    "userOrganizations": {
        "match_keys": ["displayName", "id"],
        "required": ["displayName"],
        "defaults": {"delegatedRoles": []},
        "order": ["id", "displayName", "delegatedRoles"],
        "snake_paths": [],
        "nested_id_lists": ["delegatedRoles"],
    },
}


# ----------------------------------------------------------------------------- helpers
def fail(msg):
    print("ERROR: " + msg, file=sys.stderr)
    sys.exit(1)


def to_snake(value):
    """PascalCase / camelCase / spaced / hyphenated -> snake_case. Already-snake is unchanged."""
    s = str(value).strip()
    s = re.sub(r"[\s\-]+", "_", s)
    s = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", "_", s)
    s = re.sub(r"(?<=[A-Z])(?=[A-Z][a-z])", "_", s)
    s = s.lower()
    s = re.sub(r"_+", "_", s).strip("_")
    return s


def _normalize_path(node, parts, corrections, prefix):
    """Walk a dotted path (with `[]` list hops) and snake_case the terminal string field."""
    part = parts[0]
    rest = parts[1:]
    is_list = part.endswith("[]")
    name = part[:-2] if is_list else part
    if not isinstance(node, dict) or name not in node:
        return
    val = node[name]
    if is_list:
        if isinstance(val, list):
            for i, item in enumerate(val):
                if rest:
                    _normalize_path(item, rest, corrections, "%s%s[%d]." % (prefix, name, i))
    elif rest:
        _normalize_path(val, rest, corrections, "%s%s." % (prefix, name))
    elif isinstance(val, str):
        snaked = to_snake(val)
        if snaked != val:
            corrections.append("%s%s: '%s' -> '%s'" % (prefix, name, val, snaked))
            node[name] = snaked


def reorder(arr_name, entry):
    """Return the entry with keys in the array's canonical order (extras kept at the end)."""
    order = SCHEMA[arr_name]["order"]
    out = {k: entry[k] for k in order if k in entry}
    for k, v in entry.items():
        if k not in out:
            out[k] = v
    return out


# --------------------------------------------------------------------------------- I/O
def discover_config(explicit):
    if explicit:
        if not os.path.isfile(explicit):
            fail("config file not found: %s" % explicit)
        return explicit
    if os.path.isfile(DEFAULT_CONFIG):
        return DEFAULT_CONFIG
    fail("could not find %s in the current directory. Run from the repo root or pass -File."
         % DEFAULT_CONFIG)


def load_config(path):
    raw = open(path, "rb").read()
    bom = raw[:3] == b"\xef\xbb\xbf"
    text = raw.decode("utf-8-sig")
    try:
        data = json.loads(text)
    except json.JSONDecodeError as exc:
        fail("%s is not valid JSON: %s" % (path, exc))
    minified = "\n" not in text.strip()
    indent = None
    if not minified:
        m = re.search(r"\n(\s+)\S", text)
        indent = len(m.group(1)) if m else 2
    style = {"bom": bom, "minified": minified, "indent": indent, "trailing_nl": text.endswith("\n")}
    for arr in ARRAYS:
        data.setdefault(arr, [])
    return data, style


def dumps_styled(data, style):
    if style["minified"]:
        s = json.dumps(data, separators=(",", ":"), ensure_ascii=False)
    else:
        s = json.dumps(data, indent=style["indent"], ensure_ascii=False)
    if style["trailing_nl"]:
        s += "\n"
    return s


def write_config(path, data, style):
    body = dumps_styled(data, style).encode("utf-8")
    if style["bom"]:
        body = b"\xef\xbb\xbf" + body
    open(path, "wb").write(body)


# ------------------------------------------------------------------------- references
def ref_targets(data):
    filters = set()
    for st in data.get("scopeTypes", []):
        for f in st.get("fixedValueFilters", []) + st.get("delegationFilters", []):
            filters.add(f.get("shortName"))
    return {
        "permissionSets": {e.get("shortName") for e in data.get("permissionSets", [])},
        "roleDefinitions": {e.get("shortName") for e in data.get("roleDefinitions", [])},
        "scopeTypes": {e.get("shortName") for e in data.get("scopeTypes", [])},
        "filters": filters,
    }


def validate(data):
    """Return (errors, warnings) from intra-file invariants and reference resolution."""
    errors, warnings = [], []

    for arr in ARRAYS:
        seen_id, seen_sn = {}, {}
        for i, e in enumerate(data.get(arr, [])):
            _id = e.get("id")
            if _id is not None:
                if _id in seen_id:
                    errors.append("%s: duplicate id %s (entries %d and %d)" % (arr, _id, seen_id[_id], i))
                else:
                    seen_id[_id] = i
                if not GUID_RE.match(str(_id)):
                    warnings.append("%s: id '%s' is not a GUID" % (arr, _id))
            sn = e.get("shortName")
            if sn is not None:
                if sn in seen_sn:
                    errors.append("%s: duplicate shortName '%s'" % (arr, sn))
                else:
                    seen_sn[sn] = i

    seen_filter = {}
    for st in data.get("scopeTypes", []):
        for f in st.get("fixedValueFilters", []) + st.get("delegationFilters", []):
            sn = f.get("shortName")
            if sn in seen_filter:
                errors.append("scope filter: duplicate shortName '%s'" % sn)
            else:
                seen_filter[sn] = st.get("shortName")

    t = ref_targets(data)
    for e in data.get("entityPermissionSets", []):
        who = e.get("shortName")
        if e.get("permissionSet") not in t["permissionSets"]:
            errors.append("entityPermissionSets '%s': permissionSet '%s' not found" % (who, e.get("permissionSet")))
        for sf in e.get("scopeFilters", []):
            if sf not in t["filters"]:
                errors.append("entityPermissionSets '%s': scopeFilter '%s' not found" % (who, sf))
    for r in data.get("roleDefinitions", []):
        for ps in r.get("permissionSets", []):
            if ps not in t["permissionSets"]:
                errors.append("roleDefinitions '%s': permissionSet '%s' not found" % (r.get("shortName"), ps))
    for u in data.get("userOrganizations", []):
        for dr in u.get("delegatedRoles", []):
            if dr.get("roleDefinition") not in t["roleDefinitions"]:
                errors.append("userOrganizations '%s' / delegatedRole '%s': roleDefinition '%s' not found"
                              % (u.get("displayName"), dr.get("displayName"), dr.get("roleDefinition")))
            for fv in dr.get("delegationFilterValues", []):
                if fv.get("scopeType") not in t["scopeTypes"]:
                    errors.append("userOrganizations '%s' / delegatedRole '%s': scopeType '%s' not found"
                                  % (u.get("displayName"), dr.get("displayName"), fv.get("scopeType")))
                if fv.get("value", "") == "":
                    warnings.append("userOrganizations '%s' / delegatedRole '%s': empty delegation value for scopeType '%s' (scope silently dropped)"
                                    % (u.get("displayName"), dr.get("displayName"), fv.get("scopeType")))

    referenced = set()
    for e in data.get("entityPermissionSets", []):
        referenced.update(e.get("scopeFilters", []))
    for st in data.get("scopeTypes", []):
        for f in st.get("fixedValueFilters", []):
            if f.get("shortName") in referenced and not f.get("fixedValueItems"):
                warnings.append("fixedValueFilter '%s' is referenced but has no fixedValueItems (scope silently dropped)"
                                % f.get("shortName"))
    return errors, warnings


# ------------------------------------------------------------------- change application
def prepare_add(arr_name, raw_entry):
    """Normalize, default, and mint ids for one new entry. Returns (entry, corrections, missing, minted)."""
    spec = SCHEMA[arr_name]
    entry = copy.deepcopy(raw_entry)
    corrections = []
    for path in spec["snake_paths"]:
        _normalize_path(entry, path.split("."), corrections, "")

    missing = [f for f in spec["required"] if entry.get(f) in (None, "")]

    out = copy.deepcopy(spec["defaults"])
    out.update(entry)

    minted = []
    if not out.get("id"):
        out["id"] = str(uuid.uuid4())
        minted.append(("id", out["id"]))
    for list_name in spec["nested_id_lists"]:
        for item in out.get(list_name, []):
            if isinstance(item, dict) and not item.get("id"):
                item["id"] = str(uuid.uuid4())
                minted.append((list_name, item["id"]))
    return out, corrections, missing, minted


def find_match(arr_list, match):
    return [i for i, e in enumerate(arr_list) if all(e.get(k) == v for k, v in match.items())]


def apply_patch(entry, patch):
    """Apply a patch dict to an entry. List-valued {'add'/'remove'} does a list op; else replace."""
    changed = []
    for k, v in patch.items():
        if isinstance(v, dict) and set(v.keys()) <= {"add", "remove"} and isinstance(entry.get(k), list):
            for item in v.get("add", []):
                if item not in entry[k]:
                    entry[k].append(item)
                    changed.append("%s += %s" % (k, json.dumps(item, ensure_ascii=False)))
            for item in v.get("remove", []):
                if item in entry[k]:
                    entry[k].remove(item)
                    changed.append("%s -= %s" % (k, json.dumps(item, ensure_ascii=False)))
        else:
            entry[k] = v
            changed.append("%s = %s" % (k, json.dumps(v, ensure_ascii=False)))
    return changed


def apply_changes(data, changes):
    """Apply a changes file to a deep copy of data. Returns (new_data, report)."""
    new = copy.deepcopy(data)
    report = {"add": [], "update": [], "remove": [], "corrections": [], "errors": []}

    for arr in ARRAYS:
        for raw in changes.get("add", {}).get(arr, []):
            out, corr, missing, minted = prepare_add(arr, raw)
            label = out.get("shortName") or out.get("displayName")
            if missing:
                report["errors"].append("add %s '%s': missing required field(s) %s" % (arr, label, missing))
                continue
            sn = out.get("shortName")
            if sn is not None and any(e.get("shortName") == sn for e in new[arr]):
                report["errors"].append("add %s: shortName '%s' already exists (would collide)" % (arr, sn))
                continue
            if any(e.get("id") == out["id"] for e in new[arr]):
                report["errors"].append("add %s: id '%s' already exists (would collide)" % (arr, out["id"]))
                continue
            new[arr].append(reorder(arr, out))
            report["add"].append({"array": arr, "label": label, "id": out["id"], "minted": minted})
            report["corrections"].extend("%s add '%s': %s" % (arr, label, c) for c in corr)

        for op in changes.get("update", {}).get(arr, []):
            match, patch = op.get("match", {}), op.get("patch", {})
            idxs = find_match(new[arr], match)
            if len(idxs) != 1:
                report["errors"].append("update %s: match %s resolved %d entries (need exactly 1)" % (arr, match, len(idxs)))
                continue
            changed = apply_patch(new[arr][idxs[0]], patch)
            report["update"].append({"array": arr, "match": match, "changes": changed})

        for op in changes.get("remove", {}).get(arr, []):
            match = op if isinstance(op, dict) else {"shortName": op}
            idxs = find_match(new[arr], match)
            if not idxs:
                report["errors"].append("remove %s: match %s not found" % (arr, match))
                continue
            for i in sorted(idxs, reverse=True):
                removed = new[arr].pop(i)
                report["remove"].append({"array": arr, "label": removed.get("shortName") or removed.get("displayName")})

    return new, report


# ------------------------------------------------------------------------------ output
def print_change_report(report):
    for a in report["add"]:
        extra = "".join("\n     minted %s=%s" % (k, v) for k, v in a["minted"])
        print("  + add    %-22s %s  (id=%s)%s" % (a["array"], a["label"], a["id"], extra))
    for u in report["update"]:
        print("  ~ update %-22s %s -> %s" % (u["array"], u["match"], "; ".join(u["changes"]) or "(no change)"))
    for r in report["remove"]:
        print("  - remove %-22s %s" % (r["array"], r["label"]))
    if report["corrections"]:
        print("\n  auto-corrected (snake_case):")
        for c in report["corrections"]:
            print("    * " + c)
    if not (report["add"] or report["update"] or report["remove"]):
        print("  (no operations in changes file)")


def print_validation(errors, warnings):
    for e in errors:
        print("  ERROR   " + e)
    for w in warnings:
        print("  WARN    " + w)
    if not errors and not warnings:
        print("  OK - no problems found")


# ---------------------------------------------------------------------------- commands
def cmd_summary(args):
    data, _ = load_config(discover_config(args.File))
    print("version: %s" % data.get("version"))
    print("counts:")
    for arr in ARRAYS:
        print("  %-22s %d" % (arr, len(data.get(arr, []))))
    print("\npermissionSets (reference by shortName):")
    for e in data.get("permissionSets", []):
        print("  " + str(e.get("shortName")))
    print("\nroleDefinitions:")
    for e in data.get("roleDefinitions", []):
        print("  " + str(e.get("shortName")))
    print("\nscopeTypes and their filters:")
    for st in data.get("scopeTypes", []):
        print("  %s" % st.get("shortName"))
        for f in st.get("fixedValueFilters", []):
            print("    [fixed]     %s" % f.get("shortName"))
        for f in st.get("delegationFilters", []):
            print("    [delegated] %s" % f.get("shortName"))


def cmd_show(args):
    data, _ = load_config(discover_config(args.File))
    if args.Array not in ARRAYS:
        fail("unknown -Array '%s'. One of: %s" % (args.Array, ", ".join(ARRAYS)))
    items = data.get(args.Array, [])
    if args.Match:
        if "=" not in args.Match:
            fail("-Match must be key=value, e.g. -Match shortName=aodb_super_set")
        k, v = args.Match.split("=", 1)
        hits = [e for e in items if str(e.get(k)) == v]
        if not hits:
            print("no %s entry with %s == %s" % (args.Array, k, v))
            return
        print(json.dumps(hits if len(hits) > 1 else hits[0], indent=2, ensure_ascii=False))
        return
    label_key = "displayName" if args.Array == "userOrganizations" else "shortName"
    for e in items:
        label = str(e.get(label_key))
        if not args.Contains or args.Contains.lower() in label.lower():
            print(label)


def _load_changes(path):
    if not os.path.isfile(path):
        fail("changes file not found: %s" % path)
    try:
        return json.loads(open(path, "rb").read().decode("utf-8-sig"))
    except json.JSONDecodeError as exc:
        fail("changes file is not valid JSON: %s" % exc)


def cmd_plan(args):
    data, _ = load_config(discover_config(args.File))
    changes = _load_changes(args.Changes)
    new, report = apply_changes(data, changes)
    print("PLAN - what this changes file would do:\n")
    print_change_report(report)
    if report["errors"]:
        print("\nBLOCKING problems in the changes file:")
        for e in report["errors"]:
            print("  ERROR   " + e)
    errors, warnings = validate(new)
    print("\nResulting-file validation:")
    print_validation(errors, warnings)
    print("\n(plan only - nothing was written)")
    sys.exit(1 if report["errors"] or errors else 0)


def cmd_apply(args):
    path = discover_config(args.File)
    data, style = load_config(path)
    changes = _load_changes(args.Changes)
    new, report = apply_changes(data, changes)

    print("APPLY - %s" % path)
    print_change_report(report)
    if report["errors"]:
        print("\nRefusing to write — fix these in the changes file first:")
        for e in report["errors"]:
            print("  ERROR   " + e)
        sys.exit(1)

    errors, warnings = validate(new)
    print("\nResulting-file validation:")
    print_validation(errors, warnings)
    if errors:
        print("\nRefusing to write - the result would be invalid (see ERRORs above).")
        sys.exit(1)

    if args.DryRun:
        print("\n(dry run - nothing was written; re-run without -DryRun to write)")
        return
    write_config(path, new, style)
    print("\nWrote %s." % path)
    print("Note: `version` left unchanged - the server bumps it on upload.")
    print("Next: POST validatepermissionsconfiguration for a server dry-run, then PUT to apply.")


def cmd_validate(args):
    data, _ = load_config(discover_config(args.File))
    errors, warnings = validate(data)
    print("VALIDATE - intra-file references and invariants:")
    print_validation(errors, warnings)
    sys.exit(1 if errors else 0)


def build_parser():
    p = argparse.ArgumentParser(description="Deterministic editor for permissionsconfiguration-config.json")
    sub = p.add_subparsers(dest="command", required=True)

    def add_file(sp):
        sp.add_argument("-File", default=None, help="path to the config (default: ./%s)" % DEFAULT_CONFIG)

    sp = sub.add_parser("summary", help="counts + existing reference names")
    add_file(sp)
    sp.set_defaults(func=cmd_summary)

    sp = sub.add_parser("show", help="list or dump entries of one array")
    add_file(sp)
    sp.add_argument("-Array", required=True, help="one of: " + ", ".join(ARRAYS))
    sp.add_argument("-Match", default=None, help="dump the entry where key=value (e.g. shortName=aodb_super_set)")
    sp.add_argument("-Contains", default=None, help="only list names containing this substring")
    sp.set_defaults(func=cmd_show)

    sp = sub.add_parser("plan", help="preview a changes file without writing")
    add_file(sp)
    sp.add_argument("-Changes", required=True, help="path to the small changes JSON file")
    sp.set_defaults(func=cmd_plan)

    sp = sub.add_parser("apply", help="merge a changes file into the config")
    add_file(sp)
    sp.add_argument("-Changes", required=True, help="path to the small changes JSON file")
    sp.add_argument("-DryRun", action="store_true", help="compute + validate but do not write")
    sp.set_defaults(func=cmd_apply)

    sp = sub.add_parser("validate", help="check an existing config for intra-file problems")
    add_file(sp)
    sp.set_defaults(func=cmd_validate)
    return p


def main():
    args = build_parser().parse_args()
    args.func(args)


if __name__ == "__main__":
    main()
