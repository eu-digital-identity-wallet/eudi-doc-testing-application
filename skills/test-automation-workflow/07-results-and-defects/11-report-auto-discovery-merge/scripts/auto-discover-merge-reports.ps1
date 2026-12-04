<#
.SYNOPSIS
    Automatically discovers all report folders (matching a name pattern) under a root
    directory and merges them into a single output folder.

.DESCRIPTION
    Recursively finds every folder under -ReportsRoot whose name matches -NamePattern
    (default "EUDI_Wallet_Version_*"). Each folder is validated as a Serenity report
    (must contain index.html). All discovered reports are then copied into -OutputDir;
    if the same filename appears in more than one report, the later report's file
    replaces (overwrites) the earlier one. This handles nested wrapper structures such
    as android-serenity-report(2)/EUDI_Wallet_Version_2025.10.31-Demo and
    android-serenity-report(2)/reports/EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android.

.PARAMETER ReportsRoot
    Root directory to search for report folders. Default: target\site\reports

.PARAMETER NamePattern
    Folder name pattern to match. Default: EUDI_Wallet_Version_*

.PARAMETER OutputDir
    Destination folder for the combined report. Default: target/site/reports/Merged_Report

.PARAMETER CopyTo
    Optional folder (e.g. a "current" report folder) that receives all merged files,
    overwriting existing ones.

.EXAMPLE
    .\auto-discover-merge-reports.ps1

.EXAMPLE
    .\auto-discover-merge-reports.ps1 -ReportsRoot "C:\reports" -OutputDir "C:\reports\All_In_One"

.EXAMPLE
    .\auto-discover-merge-reports.ps1 -OutputDir "target\site\reports\Merged_Report" -CopyTo "target\site\reports\EUDI_Wallet_Version_2026.12.221_iOS_2026.12.172_android"
#>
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

$ErrorActionPreference = "Stop"

function Resolve-PathFull {
    param([string]$Path)
    if ([System.IO.Path]::IsPathRooted($Path)) {
        return [System.IO.Path]::GetFullPath($Path)
    }
    return [System.IO.Path]::GetFullPath((Join-Path (Get-Location) $Path))
}

$rootFull = Resolve-PathFull $ReportsRoot
$outFull  = Resolve-PathFull $OutputDir

if (-not (Test-Path -LiteralPath $rootFull -PathType Container)) {
    throw "Reports root not found: $rootFull"
}

Write-Host ""
Write-Host "============================================"
Write-Host "  Report Auto-Discovery + Merger"
Write-Host "============================================"
Write-Host "  Root:    $rootFull"
Write-Host "  Pattern: $NamePattern"
Write-Host "  Output:  $outFull"

$copyToFull = $null
if ($CopyTo) {
    $copyToFull = Resolve-PathFull $CopyTo
    if (-not (Test-Path -LiteralPath $copyToFull -PathType Container)) {
        throw "CopyTo folder not found: $copyToFull"
    }
    Write-Host "  CopyTo:  $copyToFull"
}
Write-Host ""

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

Write-Host "  Discovered reports: $($reports.Count)"
for ($i = 0; $i -lt $reports.Count; $i++) {
    Write-Host "    $($i + 1). $($reports[$i])"
}
Write-Host ""

if (-not (Test-Path -LiteralPath $outFull)) {
    New-Item -ItemType Directory -Path $outFull -Force | Out-Null
}

foreach ($dir in $reports) {
    Write-Host "Copying: $dir"
    robocopy $dir $outFull /E /NFL /NDL /NJH /NJS /R:1 /W:1 | Out-Null
}

if ($copyToFull) {
    Write-Host ""
    Write-Host "Copying merged files into target folder: $copyToFull"
    robocopy $outFull $copyToFull /E /NFL /NDL /NJH /NJS /R:1 /W:1 | Out-Null
}

Write-Host ""
Write-Host "============================================"
Write-Host "  Complete! $($reports.Count) reports merged into:"
Write-Host "  $outFull"
if ($copyToFull) {
    Write-Host "  and into: $copyToFull"
}
Write-Host "  (same-name files were overwritten by later reports)"
Write-Host ""
