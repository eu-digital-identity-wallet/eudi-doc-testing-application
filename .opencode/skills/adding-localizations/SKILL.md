---
name: adding-localizations
description: "Add localization entries to the correct .resx resource files (SharedResource or feature-specific) when new translatable text is introduced. Use when adding new translation keys like t('Button.Preview'), translate('Key'), or *transloco=\"let t\" usage in templates."
license: MIT
metadata:
  version: "1.0"
  maintainer: Amplio Lens Team
  last_updated: "2026-07-24"
  categories: localization, i18n
  scope: platform:amplio-lens
---
# Adding Localizations

Add new localization entries to the appropriate .resx resource files (SharedResource for global keys, feature-specific resource files for localized keys) whenever new
translatable text keys are introduced in the codebase.

## When to Trigger

This skill applies when:
- A new translation key is used in Angular templates or TypeScript code (e.g., `t('Button.Preview')`, `translate('Section.Label')`, `this.translocoService.translate('Key')`, `selectTranslate('Key')`)
- A new localization key is referenced in C# backend code via `IStringLocalizer`
- Any `*transloco="let t"` or `*transloco="let translate"` block introduces keys not yet present in the resource files

## What to Do

### 1. Identify All New Translation Keys

Scan the changed or new code for translation key references. Common patterns:
- **Angular templates:** `t('Key')`, `translate('Key')`, `{{ t('Key') }}`
- **Angular TypeScript:** `this.translocoService.translate('Key')`, `this.transloco.translate('Key')`, `translate('Key')` from `@jsverse/transloco`
- **Transloco read shorthand:** `*transloco="let t; read: 'PREFIX'"` — keys inside are prefixed, e.g., `t('Field')` becomes `Prefix.Field`
- **C# backend:** `localizer["Key"]`

### 2. Determine Target Resource File and Check for Existing Keys

**First**, use the `## Decision tree` below to determine which resource file the key belongs in (SharedResource or a feature-specific file).

**Then**, verify whether each key already exists in the chosen file. All resource files are located at:

```
dotnet/src/Resources/Resources/
```

Every resource file has three language variants:
```
{ResourceName}.resx          (English — default)
{ResourceName}.sv-se.resx    (Swedish)
{ResourceName}.da-DK.resx    (Danish)
```

If the key already exists in **all three** variants of the target file, no action is needed for that key.

### 3. Add Missing Entries to ALL Resource Files

For each new key, add a `<data>` entry to **every** relevant Resource file. Use this format:

```xml
<data name="Button.Preview" xml:space="preserve">
  <value>Preview</value>
</data>
```

#### Rules for each language file:

| File suffix | Language | Value guidance |
|---|---|---|
| `.resx` | English (default) | Use the English text |
| `.sv-se.resx` | Swedish | Provide the Swedish translation |
| `.da-DK.resx` | Danish | Provide the Danish translation |

- If you are unsure of the correct Swedish or Danish translation, use the English value as a placeholder and add an XML comment above it: `<!-- TODO: Translate to Swedish/Danish -->`

### 4. Key Naming Conventions

Follow the existing naming patterns in the resource files:
- **Dot-separated PascalCase** for structured keys: `Button.Cancel`, `Common.DataSaved`, `Paginator.NextPage`
- The key in the `.resx` `name` attribute must match the key used in the translation function call

**Feature prefix stripping:** When a key is used in an Angular template with a feature prefix, the `.resx` file stores the key
**without** that prefix. The prefix is resolved automatically by Transloco based on the resource file name. For example:

| HTML template usage | `.resx` key name | Resource file |
|---|---|---|
| `t('Document.Section.AdditionalFiles')` | `Section.AdditionalFiles` | `DocumentResource.resx` |
| `t('Case.Status.Label')` | `Status.Label` | `CaseResource.resx` |

The key in the `.resx` `name` attribute is the **prefix-stripped** version of the key used in the template.

### 5. Verification

After adding entries:
- Ensure the key exists in **all three** relevant resource files
- Ensure the `.resx` XML is well-formed (proper closing tags, `xml:space="preserve"` attribute present)
- Build the .NET solution to confirm no resource errors: `dotnet build` from the `dotnet/` directory

## Decision tree

Use this tree for **every** new key before writing any file.

```
START: Where is the key used?
│
├─ Used in 2+ unrelated features OR is a generic UI pattern
│   (buttons, labels, errors, pagination, breadcrumbs, etc.)
│   └─ SharedResource  (.resx / .sv-se.resx / .da-DK.resx)
│
└─ Used in exactly ONE feature area
    │
    ├─ Give a recommendation where the key should be placed. Ask the developer if the file is correct destination or some other file should be used.
    │
    └─ UNSURE? → ask the developer
```

**Concrete rules derived from the tree:**

1. Keys with prefixes like `Button.`, `Common.`, `Error.`, `Validation.`, `Paginator.`, `Breadcrumb.` → **always SharedResource**.
2. Keys whose prefix clearly matches a feature (e.g. `Case.`, `Activity.`, `Document.`, `Party.`) → **feature-specific file**.
3. When the key is used only inside one Angular feature folder (`angular/src/app/features/{feature}/`) and a matching resource file exists → **feature-specific file**.
4. When in doubt, ask the developer.

## Example

When adding a new button with `translate('Button.Export')` in an Angular template:

**SharedResource.resx** (English):
```xml
<data name="Button.Export" xml:space="preserve">
  <value>Export</value>
</data>
```

**SharedResource.sv-se.resx** (Swedish):
```xml
<data name="Button.Export" xml:space="preserve">
  <value>Exportera</value>
</data>
```

**SharedResource.da-DK.resx** (Danish):
```xml
<data name="Button.Export" xml:space="preserve">
  <value>Eksportér</value>
</data>
```
