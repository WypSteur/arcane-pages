# Arcane Pages — Internal Documentation

This folder contains the internal design and implementation documentation for **Arcane Pages: Spellbooks**.

The documentation is intended for development, not public release copy. It includes gameplay definitions, class diagrams, schema decisions, spell matrices and first-sprint implementation notes.

## Files

| File | Purpose |
|---|---|
| `001_design_decisions.md` | Locked internal design choices before implementation. |
| `002_page_types_spellbook_catalog.md` | Full Essence/Form/Modifier page documentation, mindmap, matrix and spell descriptions. |
| `003_spell_definition_schema.md` | Data-driven spell definition schema and examples. |
| `004_class_diagram_vanilla_pipeline.md` | Complete vanilla-first architecture and Mermaid diagrams. |
| `005_dev_start_plan.md` | First implementation plan and commit sequence. |
| `arcane_pages_config_baseline.json` | Baseline config values. |
| `spell_definitions_baseline_35.json` | Technical baseline for the 35 base spell definitions. |

## Core implementation rule

```txt
Every spell should first try to be implemented as a composition of vanilla primitives.
Custom logic is allowed mainly for targeting, binding, cooldown, charge cost, ownership, cleanup and cosmetics.
```

## Current locked gameplay structure

```txt
Knowledge Book consumed
→ recipe/knowledge unlock
→ Arcane Paper
→ Essence Page + Form Page (+ optional Modifier Page)
→ Lectern binding with Book and Quill
→ charged Spellbook
→ server-side cast
→ cooldown group + durability/charge cost
→ discharged Spellbook when empty
→ recharge at Enchanting Table with Lapis + XP
```
