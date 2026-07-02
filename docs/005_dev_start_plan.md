# Arcane Pages — Development Start Plan

This document defines the first implementation steps.

## First gameplay commit target

```txt
Add base spellbook component and debug Glimmer Mark cast
```

The goal is not to implement the full page/lectern system first. The goal is to validate the core runtime pipeline with one debug Spellbook.

## Milestone 0 — Project sanity

```txt
[ ] runClient works
[ ] mod id stable: arcane_pages
[ ] package stable: io.github.wypsteur.arcane_pages
[ ] datagen enabled
[ ] docs copied into repository under /docs/internal
```

## Milestone 1 — Base registrations

```txt
[ ] ModItems
[ ] ModComponents
[ ] SpellbookData component
[ ] SpellPageData component
[ ] KnowledgeUnlockData component
[ ] Charged/Discharged Spellbook item or state
```

## Milestone 2 — Runtime spell core

```txt
[ ] SpellDefinition model
[ ] SpellRegistry with one hardcoded or internal JSON spell
[ ] SpellCastContext
[ ] SpellCastingService
[ ] SpellChargeService
[ ] SpellCooldownService
[ ] TargetResolverRegistry
[ ] SpellActionPipeline
```

## Milestone 3 — First action and spell

Implement:

```txt
Glimmer Mark
```

Needed pieces:

```txt
TouchTargetResolver
ApplyStatusEffectAction
server-side cast only
cooldown group: light_reveal
charge cost
item bar display
charged → discharged transition
```

## Milestone 4 — First prototype expansion

Recommended order:

```txt
1. Glimmer Mark
2. Purge
3. Kindle Mark
4. Chill Seal
5. Blink Step
6. Ember Ball
7. Spore Shot
8. Echo Waves
```

## Milestone 5 — Pages and binding

After the runtime works:

```txt
[ ] Arcane Paper item
[ ] Essence Page items
[ ] Form Page items
[ ] Modifier Page items
[ ] LecternBindingHandler
[ ] page validation
[ ] bind Book and Quill + pages into Spellbook
```

## Milestone 6 — Knowledge unlocks

```txt
[ ] Knowledge Book handling
[ ] consume Knowledge Book
[ ] unlock page/spell knowledge
[ ] show recipes when possible
[ ] prevent crafting/binding without unlock
```

## Milestone 7 — Recharge

```txt
[ ] EnchantingTableHandler
[ ] discharged Spellbook + lapis + XP → charged Spellbook
[ ] Arcane Paper creation via Enchanting Table
```

## Commit sequence suggestion

```txt
Initialize internal docs
Add base item and component registrations
Add SpellbookData and charge display
Add spell definition model and registry
Add spell casting service and action pipeline
Add Glimmer Mark debug spell
Add cooldown group and discharge behavior
Add Purge and Kindle Mark prototype spells
```
