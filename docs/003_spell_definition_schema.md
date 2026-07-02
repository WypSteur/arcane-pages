# Arcane Pages — Spell Definition Schema

Spell definitions are data-driven. Each base Spellbook is defined by a JSON entry that describes target resolution, cooldown, charge cost and a list of vanilla-first actions.

## Goals

- Avoid one Java class per spell.
- Keep balancing values in JSON.
- Compose spells from a small set of reusable action primitives.
- Allow future datapackability if desired.

## Top-level structure

```json
{
  "id": "light_touch",
  "spell_name": "Glimmer Mark",
  "essence": "light",
  "form": "touch",
  "modifier": null,
  "target": {
    "type": "touch",
    "range_blocks": 5,
    "radius_blocks": 0.0,
    "requires_line_of_sight": true
  },
  "cooldown": {
    "group": "light_reveal",
    "ticks": 60
  },
  "charge": {
    "max_charge": 100,
    "durability_cost": 6
  },
  "actions": [
    {
      "type": "apply_status_effect",
      "effect": "minecraft:glowing",
      "duration_ticks": 100,
      "amplifier": 0,
      "target": "resolved_entity"
    }
  ],
  "visuals": [],
  "sounds": [],
  "constraints": {
    "server_side_only": true,
    "affect_players": true,
    "affect_bosses": true,
    "respect_mob_griefing": true
  }
}
```

## Required fields

| Field | Required | Purpose |
|---|---:|---|
| `id` | Yes | Stable internal ID. |
| `spell_name` | Yes | Human-readable name. |
| `essence` | Yes | Essence ID. |
| `form` | Yes | Form ID. |
| `modifier` | Yes | `null` for base spells. |
| `target` | Yes | Targeting rules. |
| `cooldown` | Yes | Cooldown group and duration. |
| `charge` | Yes | Charge cost and max charge assumptions. |
| `actions` | Yes | Vanilla-first action pipeline. |
| `constraints` | Yes | Safety, PvP, boss and griefing rules. |

## Target types

```txt
self
touch
raycast
projectile_hit
aura
sigil
trail
```

## Action primitives

The initial Java action set should include:

```txt
apply_status_effect
remove_status_effect
deal_vanilla_damage
set_fire_ticks
extinguish
spawn_projectile
raycast_damage
safe_teleport
knockback
pull_or_push
freeze_ticks
damage_armor
try_growth
place_temporary_sigil
place_temporary_trail
reveal_entities
temporary_light
play_sound
spawn_particles
emit_game_event
```

## Cooldown groups

Recommended groups:

```txt
fire_combat
frost_control
growth_control
light_reveal
ender_mobility
ender_control
echo_reveal
echo_combat
cleanse_support
```

Cooldowns must be applied by group to avoid hotbar bypass.

## Spellbook charge state

Spellbook charge is not true breakable item durability.

```txt
current_charge <= 0
→ convert to discharged Spellbook state/item
→ preserve SpellbookData
→ disable casting
→ allow recharge at Enchanting Table
```

## Example: Blink Step

```json
{
  "id": "ender_self",
  "spell_name": "Blink Step",
  "essence": "ender",
  "form": "self",
  "modifier": null,
  "target": {
    "type": "looked_block",
    "range_blocks": 8,
    "requires_line_of_sight": true,
    "requires_safe_destination": true
  },
  "cooldown": {
    "group": "ender_mobility",
    "ticks": 160
  },
  "charge": {
    "max_charge": 100,
    "durability_cost": 22
  },
  "actions": [
    {
      "type": "safe_teleport",
      "mode": "ender_pearl_like",
      "can_cross_walls": false,
      "requires_target_block": true,
      "play_ender_effects": true
    }
  ],
  "constraints": {
    "server_side_only": true,
    "affect_players": true,
    "affect_bosses": false
  }
}
```

## Example: Echo Waves

```json
{
  "id": "echo_bolt",
  "spell_name": "Echo Waves",
  "essence": "echo",
  "form": "bolt",
  "modifier": null,
  "target": {
    "type": "raycast",
    "range_blocks": 16,
    "radius_blocks": 0.4,
    "requires_line_of_sight": true
  },
  "cooldown": {
    "group": "echo_combat",
    "ticks": 100
  },
  "charge": {
    "max_charge": 100,
    "durability_cost": 16
  },
  "actions": [
    {
      "type": "raycast_damage",
      "damage": 3.0,
      "damage_type": "arcane_pages:echo",
      "ignore_armor": false
    },
    {
      "type": "spawn_particles",
      "particle": "minecraft:sonic_boom"
    },
    {
      "type": "play_sound",
      "sound": "minecraft:entity.warden.sonic_boom"
    }
  ],
  "constraints": {
    "server_side_only": true,
    "affect_players": true,
    "affect_bosses": true
  }
}
```
