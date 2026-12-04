---
name: report-auto-discovery-merge
description: >
  Automatically discover every Serenity report folder (EUDI_Wallet_Version_*) under
  target/site/reports — including nested wrappers like android-serenity-report(N) — and
  merge them all into a single report folder ready for delivery. Triggers on "merge all
  reports", "combine all reports", "merge everything", "auto discover and merge", "one
  report for delivery", "merge all into one".
version: 1.0.0
tags: [serenity, reports, merge, auto-discovery, combine, delivery]
---

# Skill: Auto-Discover and Merge All Reports

> **Purpose:** Automatically find every report folder under `target/site/reports/`
> and merge all of them into a single combined folder — no need to list report paths
> by hand.
>
> **When to use:** When `target/site/reports/` contains several report folders (possibly
> nested inside `android-serenity-report(N)` wrappers) and you want all their content in
> one place, ready for delivery.

---

## What It Does

1. **Discovers** every folder matching `EUDI_Wallet_Version_*` anywhere under the
   reports root (recursively). This picks up both layouts:
   - `target/site/reports/EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android
   - `target/site/reports/android-serenity-report(2)/EUDI_Wallet_Version_2025.10.31-Demo`
   - `target/site/reports/android-serenity-report(2)/reports/EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android`
2. **Validates** each candidate is a real Serenity report (must contain `index.html`).
3. **Merges** all discovered reports into one output folder:
   - Every file is copied (subfolders included, so asset folders like `bootstrap/`,
     `css/`, `chartjs/` merge together).
   - If the same filename appears in more than one report, the later one overwrites.
4. Optionally copies the merged result into a `-CopyTo` folder (e.g. the "current"
   report folder), overwriting its files.

The output defaults to `target/site/reports/Merged_Report`.

---

## Implementation

Use the included PowerShell script: `scripts/auto-discover-merge-reports.ps1`

```powershell
[CmdletBinding()]
param(
    [Parameter(Position = 0)]
    [string]$ReportsRoot = "target\site\reports",

    [Parameter(Position = 1)]
    [string]$NamePattern = "EUDI_Wallet_Version_*",

    [Parameter(Position = 2)]
    [string]$OutputDir = "target\site\reports\Merged_Report",

    [Parameter(Position = 3)]
    [string]$CopyTo
)
```

### Discovery logic (inside the script)

```powershell
$candidates = Get-ChildItem -LiteralPath $rootFull -Recurse -Directory -Filter $NamePattern

$reports = @()
foreach ($candidate in $candidates) {
    $index = Join-Path $candidate.FullName "index.html"
    if (Test-Path -LiteralPath $index) {
        $reports += $candidate.FullName
    }
}

if ($reports.Count -lt 1) {
    throw "No report folders matching '$NamePattern' with index.html found under $rootFull"
}
```

Merging is done with `robocopy /E` per report into the output folder, which naturally
overwrites same-named files with later reports' versions.

---

## Usage

### Windows PowerShell:

```powershell
# Discover all reports under target/site/reports and merge into target/site/reports/Merged_Report
.\scripts\auto-discover-merge-reports.ps1

# Custom root and output
.\scripts\auto-discover-merge-reports.ps1 -ReportsRoot "C:\reports" -OutputDir "C:\reports\All_In_One"

# Merge AND copy the result into the "current" report folder (overwrites its files)
.\scripts\auto-discover-merge-reports.ps1 -OutputDir "target\site\reports\Merged_Report" -CopyTo "target\site\reports\EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android"
```

> **Note for automation / agents:** when calling the script through a nested
> `powershell -Command` (instead of `powershell -File`), use the call operator:

```powershell
powershell -Command "& 'skills\test-automation-workflow\07-results-and-defects\14-report-auto-discovery-merge\scripts\auto-discover-merge-reports.ps1' -ReportsRoot 'target\site\reports' -OutputDir 'target\site\reports\Merged_Report'"
```

### Notes on the arguments:

| Argument | Purpose |
|----------|---------|
| `-ReportsRoot` | Root directory searched for report folders. Defaults to `target/site/reports`. |
| `-NamePattern` | Folder name pattern to match. Defaults to `EUDI_Wallet_Version_*`. |
| `-OutputDir` | Destination folder for the combined report. Defaults to `target/site/reports/Merged_Report`. |
| `-CopyTo` | Optional existing folder (e.g. the current report `EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android`) that receives all merged files, overwriting existing ones. |

---

## Example Run (8 reports found)

```
============================================
  Report Auto-Discovery + Merger
============================================
  Root:    ...\target\site\reports
  Pattern: EUDI_Wallet_Version_*
  Output:  ...\target\site\reports\Merged_Report

  Discovered reports: 8
    1. ...\android-serenity-report(2)\EUDI_Wallet_Version_2025.10.31-Demo
    2. ...\android-serenity-report(2)\reports\EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android
    3. ...\android-serenity-report(7)\EUDI_Wallet_Version_2025.12.34-Demo
    4. ...\android-serenity-report(7)\reports\EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android
    5. ...\android-serenity-report(8)\EUDI_Wallet_Version_2025.12.34-Demo
    6. ...\android-serenity-report(8)\reports\EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android
    7. ...\android-serenity-report(9)\EUDI_Wallet_Version_2025.12.34-Demo
    8. ...\android-serenity-report(9)\reports\EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android

============================================
  Complete! 8 reports merged into:
  ...\target\site\reports\Merged_Report
============================================
```

---

## Verification Checklist

After the merge, verify the output:

1. [ ] `target/site/reports/Merged_Report/index.html` exists
2. [ ] Opening `index.html` in a browser shows the report
3. [ ] Test `.html` / `.json` / `.csv` files from ALL discovered reports are present
4. [ ] Asset folders (`bootstrap/`, `css/`, `chartjs/`) exist
5. [ ] If `-CopyTo` was used, the target report folder has the same file count as the merged folder
6. [ ] No copy errors in the output

---

## Troubleshooting

### "No report folders matching ... found"

The recursive search found no folder matching the pattern that contains `index.html`.
Check the reports root path and confirm the report folders exist and were generated
(run `mvn verify` first).

### Report folders are not picked up

Make sure the folder name matches `-NamePattern` (default `EUDI_Wallet_Version_*`).
Folders without an `index.html` are skipped — they are not valid Serenity reports.

### Output folder already exists

Files are merged in. Existing files with the same name as an incoming file are replaced.

### The merge takes a long time

Serenity reports contain thousands of files. The copy is done with `robocopy /E`,
which is fast, but on a slow disk allow a few minutes. Set a generous command timeout.

### `-CopyTo` folder not found

The folder must already exist (the script does not create it). Point it at an existing
report folder such as `target/site/reports/EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android`.

---

## Relation to Other Skills

| Skill | Folder | Purpose |
|-------|--------|---------|
| `report-auto-discovery-merge` | `14-report-auto-discovery-merge` | Discover + merge all reports into one folder (this skill). |
| `merge-serenity-reports` | `13-report-merger` | Merge specific, hand-listed report folders. |
| `optimize-report-packaging` | `10-report-slimmer` | Slim + 7z the merged report for fast sharing. |

**Tip:** chain this skill with `optimize-report-packaging` to produce a delivery-ready
archive: first auto-discover + merge into `Merged_Report`, then slim + package it.

---

## Target

> **Goal:** Discover every report folder under a root and merge them all into one
> combined folder with zero manual path listing.
