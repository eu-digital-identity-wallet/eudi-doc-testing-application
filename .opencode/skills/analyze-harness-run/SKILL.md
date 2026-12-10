---
name: analyze-harness-run
description: >
  Use when analyzing the output of a harness-testing run to compare subscenario performance.
  Reads scenario configuration, subscenario properties, prompt files, and .output files from
  a run folder. Produces a Harness Run Report ranking subscenarios by output quality, tool
  efficiency, token cost, and elapsed time. Analysis only — no files are modified.
license: MIT
metadata:
  version: "1.0"
  maintainer: Ermis Team
  last_updated: "2026-08-05"
  categories: testing, analysis
  scope: platform:ermis
---

# Analyze Harness Run

Evaluate and compare the subscenarios of a completed harness-testing run. Given a run folder,
read all configuration, prompts, metrics JSON, and output files, then produce a ranked Harness
Run Report. Analysis only — no files are modified.

---

## Required Input

A run folder path must be provided before analysis begins (e.g. `runs/20260615-133350-AddKafkaConsumer`).
Ask the user if not provided.

---

## Run Folder Structure

```
runs/{timestamp}-{ScenarioName}/
  {SubscenarioName}/
    scenario.properties               ← model, commonai-branch, initcommands
    {PromptName}.txt                  ← prompt text (alphabetical order)
    {PromptName}.output               ← single execution: one file per prompt
    {PromptName}-exec{N}.output       ← multiple executions: one file per prompt per execution
    {ScenarioName}-{SubscenarioName}.xlsx  ← ignore
  {ScenarioName}-metrics.json         ← token counts, tool usage, durations (primary metrics source)
  {ScenarioName}-aggregate.xlsx       ← ignore
  {ScenarioName}-aggregate-debug.txt  ← ignore
```

The parent scenario config is at `Scenarios/{ScenarioName}/scenario.properties` relative to
the harness-testing root.

### Multiple Executions

When a scenario is run with `-Executions N` (N > 1), each subscenario still has exactly one
output folder. Output files and metrics keys are suffixed with `-exec{N}`:

- Output files: `{PromptName}-exec1.output`, `{PromptName}-exec2.output`, …
- Metrics JSON prompt keys: `{PromptName}-exec1`, `{PromptName}-exec2`, …

When N = 1, there is no suffix: files are `{PromptName}.output` and keys are `{PromptName}`.

---

## Metrics Sources

### Primary — `{ScenarioName}-metrics.json`

Use this file first. It contains pre-computed per-prompt data for every subscenario:

```json
{
  "scenario": "...",
  "runTimestamp": "...",
  "subscenarios": {
    "<subName>": {
      "prompts": {
        "<promptName>": {
          "durationSeconds": 42.1,
          "tokenUsage": [
            { "modelName": "...", "before": 0, "after": 8500, "diff": 8500 }
          ],
          "toolUsage": [
            { "label": "tool_use", "count": 12 },
            { "label": "  tool: intellij_search_text", "count": 4 }
          ]
        }
      }
    }
  }
}
```

For multiple executions the prompt keys are `{PromptName}-exec1`, `{PromptName}-exec2`, etc.
Each is a fully independent entry with its own `durationSeconds`, `tokenUsage`, and `toolUsage`.

- **`durationSeconds`** — wall-clock seconds for that prompt/execution
- **`tokenUsage[].diff`** — tokens consumed (sum diffs across models for total)
- **`toolUsage`** — tool call counts; entries with `label` starting with `"  tool:"` are per-tool breakdowns

### Secondary — `.output` files

Parse `.output` files only when assessing output **quality** (reading model responses) or when
the metrics JSON is absent. Each file contains newline-delimited JSON. Relevant line types:

| `type`        | Key fields |
|---------------|------------|
| `text`        | `part.text` — model prose response |
| `tool_use`    | `part.tool`, `part.state.status` (`completed` / `error`) |
| `step_finish` | `part.tokens.total`, `part.cost` |

---

## Quality Assessment

Read the text output for each subscenario/execution and assign a rating:

| Rating | Meaning |
|--------|---------|
| ✅ Complete | Task fully completed, output matches prompt intent, no unrecovered errors |
| 🟡 Partial | Partially completed or completed with significant detours/errors |
| 🔴 Failed | Task not completed or output clearly incorrect |

Assess: task completion, correctness, self-correction behaviour, and directness of reasoning path.

For multiple executions, assign a rating per execution and note consistency across runs.

---

## Ranking Criteria (priority order)

1. **Quality Rating** — Complete > Partial > Failed
2. **Tool error rate** — lower is better
3. **Token efficiency** — lower total tokens for equivalent quality
4. **Elapsed time** — lower is better
5. **Step count** — fewer steps suggests a more direct path

For multiple executions, aggregate metrics (average or sum) across all executions of the same
subscenario before ranking.

---

## Step-by-Step Instructions

1. Confirm the run folder path is provided.
2. Read `Scenarios/{ScenarioName}/scenario.properties` for repo/branch context.
3. Read `{ScenarioName}-metrics.json` to extract token, tool, and duration data per subscenario/prompt.
4. Determine whether this was a single-execution or multi-execution run (presence of `-exec{N}` suffixes in prompt keys).
5. Enumerate subscenario folders; read each `scenario.properties` for `model` and `commonai-branch`.
6. Read `.txt` prompt files to understand what each subscenario was asked to do.
7. Read `.output` files (all executions) to assess quality (text responses, tool errors).
8. Assign a Quality Rating per subscenario (and per execution if N > 1) with supporting evidence.
9. Apply ranking criteria and produce the report.

---

## Expected Output

Present in the conversation (write to disk only if the user requests it):

```
## Harness Run Report — {ScenarioName} / {timestamp}

### Scenario Context
- Repository: {repolocation}
- Branch: {branchname}
- Executions per subscenario: {N}

---

### Subscenario Results

#### #{rank}. {SubscenarioName} — ✅ / 🟡 / 🔴

**Configuration:** Model: {model} | Branch: {commonai-branch or "default"}

**Prompt: {PromptName}**  [repeat for each execution if N > 1, labelled Exec 1 / Exec 2 / …]
- Tokens: {diff} | Tool calls: {count} ({errors} errors) | Elapsed: {seconds}s

**Quality Assessment**
{Brief narrative: what the AI did, whether it succeeded, notable issues.
 For multiple executions: note consistency and any variance between runs.}

---

### Rankings Summary

| Rank | Subscenario | Quality | Tokens (avg) | Tool Errors (avg) | Time (avg, s) |
|------|-------------|---------|--------------|-------------------|---------------|

### Verdict
{1-3 sentence summary of which subscenario performed best and why}
```
