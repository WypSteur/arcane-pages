# Arcane Pages — Internal Design Decisions

This document records the locked design choices before development.

## 1. Progression and recipes

The player finds and consumes **Knowledge Books** in the world.

Using a Knowledge Book must:

```txt
unlock the corresponding magical recipe/knowledge for that player
show or unlock the relevant recipe in the recipe book when possible
consume the Knowledge Book
```

Do not rely on vanilla recipe-book visibility alone to enforce progression. Crafting must still be checked by Arcane Pages through player knowledge state.

Recommended internal service:

```txt
SpellKnowledgeService
```

Responsibilities:

```txt
hasUnlocked(player, unlockId)
unlock(player, unlockId)
canCraftPage(player, pageId)
canBindSpell(player, spellId)
```

## 2. Spell implementation model

Arcane Pages uses a hybrid model:

```txt
35 spell definitions in JSON
+ small set of reusable Java actions
```

Avoid one Java class per spell.

Avoid turning JSON into an unlimited programming language. JSON should compose known action primitives.

## 3. Vanilla-first rule

Spells should use existing Minecraft behavior whenever possible:

```txt
StatusEffects
DamageTypes
fire ticks
entity velocity
vanilla particles
vanilla sounds
projectile patterns
safe teleport checks
block interactions
game events
```

Custom logic is acceptable for:

```txt
target resolution
spellbook binding
knowledge unlocks
cooldowns
charge/durability accounting
safe teleport validation
sigil/trail ownership
expiration and cleanup
client visuals/tooltips
```

## 4. Cooldown policy

Cooldowns are applied by **cooldown group**, not only by individual item stack.

This prevents bypassing cooldown by keeping several identical Spellbooks in the hotbar.

Examples:

```txt
fire_combat
frost_control
growth_control
light_reveal
ender_mobility
ender_control
echo_reveal
cleanse_support
```

## 5. Spellbook durability and discharged state

Spellbooks use durability-like charge display.

Internal rule:

```txt
the spellbook is never destroyed by charge use
when charge reaches zero, it becomes a discharged Spellbook
recharge restores charge at the Enchanting Table using Lapis + XP
```

Implementation preference:

```txt
Charged Spellbook item/state -> Discharged Spellbook item/state
preserve SpellbookData component
never call vanilla break-item behavior for spell charge use
```

The durability bar is a UI representation of `current_charge / max_charge`.

## 6. Server-side gameplay

All gameplay-affecting logic must run server-side:

```txt
cast validation
target resolution
damage
status effects
teleport
block interaction
fire ticks
charge spending
cooldown application
sigil/trail placement and cleanup
knowledge unlock
```

Client-side code is for:

```txt
tooltips
item bar display
particles and sounds when appropriate
item model predicates
optional HUD later
```

## 7. Baseline config

The baseline server config is:

```json
{
  "fire_spells_can_ignite_blocks": false,
  "fire_spells_respect_mob_griefing": true,
  "spells_affect_players": true,
  "armor_damage_affects_players": true,
  "ender_spells_affect_bosses": false,
  "echo_reveal_players": true
}
```

Additional recommended config values:

```json
{
  "spell_sigil_max_per_player": 8,
  "spell_trail_max_segments_per_player": 32,
  "blink_requires_target_block": true,
  "blink_requires_line_of_sight": true,
  "echo_reveal_through_walls": true,
  "echo_reveal_duration_ticks": 60
}
```

## 8. Cleanup policy

Every temporary placed effect must have:

```txt
owner_uuid
spell_id
world_key
position or shape
created_at_tick
expires_at_tick
trigger_count
max_triggers
```

Sigils and trails must be cleaned on expiration, trigger consumption, world unload or chunk unload if relevant.

## 9. First implementation spells

Prototype spells, in recommended order:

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

This sequence tests status effects, self cleanse, block/entity touch, simple control, safe teleport, projectile, rapid projectile and raycast/sonic action.
