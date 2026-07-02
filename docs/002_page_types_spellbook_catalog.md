# Arcane Pages — Page Types and Spellbook Catalog

This document is the internal wiki for page types and the 35 base Spellbooks.

A Spellbook is created by combining pages with a **Book and Quill** on a **Lectern**.

---

## Spellbook Structure

A valid Spellbook requires:

```txt
1 Essence Page
1 Form Page
0 or 1 Modifier Page
```

The minimal valid structure is:

```txt
Essence + Form
```

The advanced valid structure is:

```txt
Essence + Form + Modifier
```

A Spellbook must never require more than one Modifier Page.

---

## Page Type Overview

| Page Type | Required | Amount | Role |
|---|---:|---:|---|
| Essence Page | Yes | 1 | Defines the magical nature of the spell |
| Form Page | Yes | 1 | Defines how the spell is delivered and targeted |
| Modifier Page | No | 0–1 | Alters power, cost, duration, area or behavior |

---

# 1. Essence Pages

Essence Pages define what the spell does at its core.

| Essence | Page Name | Definitive Ingredient | Identity | Example Effects |
|---|---|---|---|---|
| Fire | Fire Essence Page | Blaze Powder | Heat, ignition, burning | ignite blocks, burn entities, fire bolt, small fireburst |
| Frost | Frost Essence Page | Packed Ice | Cold, slowing, freezing | slow entities, freeze water, create temporary frost |
| Growth | Growth Essence Page | Bone Meal | Living growth, roots, thorns and spores | minor crop support, root entities, grow thorny traps, spread vegetation |
| Light | Light Essence Page | Glow Berries | Light, reveal, safety | temporary light, reveal mobs, counter darkness |
| Ender | Ender Essence Page | Ender Pearl | Space, blink, displacement | short blink, displacement, spatial traps |
| Echo | Echo Essence Page | Echo Shard | Detection, vibration, awareness | reveal nearby entities, pulse scan, vibration-like effects |
| Cleanse | Cleanse Essence Page | Honey Bottle | Purification, removal | remove poison-like effects, extinguish fire, cleanse negative effects |

## Essence Rules

- A Spellbook requires exactly one Essence Page.
- Essence defines the main magical identity of the spell.
- Essence should be readable and intuitive from its ingredient.
- Essence should avoid duplicating potion effects too directly.
- Essence should interact with Minecraft blocks, entities or systems whenever possible.

---

# 2. Form Pages

Form Pages define how the Essence is applied. The Form replaces the need for a separate Target Page.

| Form | Page Name | Definitive Ingredient | Targeting | Gameplay Role |
|---|---|---|---|---|
| Self | Self Form Page | Leather | Player using the Spellbook | Personal utility or defensive effect |
| Touch | Touch Form Page | Copper Ingot | Block or entity directly targeted | Precise short-range interaction |
| Bolt | Bolt Form Page | Arrow | Line of sight or projectile hit | Direct ranged spell |
| Aura | Aura Form Page | Amethyst Shard | Area around the player | Radial effect |
| Sigil | Sigil Form Page | Clay Ball | Area placed on a block | Temporary ground rune, trap or placed spell |

## Form Rules

- A Spellbook requires exactly one Form Page.
- Form defines delivery, range and targeting.
- Form affects charge cost and cooldown.
- Form should stay simple and predictable.
- Form should avoid creating too many edge cases.

---

# 3. Modifier Pages

Modifier Pages are optional pages that alter a spell. They work similarly to vanilla potion modifiers.

| Modifier | Page Name | Definitive Ingredient | Effect | Tradeoff |
|---|---|---|---|---|
| Amplify | Amplify Modifier Page | Glowstone Dust | Stronger effect | Higher charge cost and longer cooldown |
| Extend | Extend Modifier Page | Redstone Dust | Longer duration or range | Higher charge cost |
| Scatter | Scatter Modifier Page | Gunpowder | Area, spread or multi-target effect | Less precision, higher cooldown |
| Invert | Invert Modifier Page | Fermented Spider Eye | Corrupted or reversed effect | Can create risky or unstable results |
| Efficient | Efficient Modifier Page | Nether Quartz | Lower charge cost | Weaker effect or longer cooldown; post-V1 candidate |

## Recommended V1 Modifiers

```txt
Amplify
Extend
Scatter
Invert
```

`Efficient` is defined but can be added later if balance requires a low-cost variant.

---

# 4. Essence + Form Combination Mindmap

This mindmap lists all base Spellbook combinations made from:

```txt
1 Essence Page + 1 Form Page
```

Modifier Pages are not shown here because they create variants of these base Spellbooks.

```mermaid
mindmap
  root((Essence + Form Combinations))
    Fire Essence Page
      Fire Self - Cinder Skin
      Fire Touch - Kindle Mark
      Fire Bolt - Ember Ball
      Fire Aura - Heatwave
      Fire Sigil - Incendiary Mine
    Frost Essence Page
      Frost Self - Froststep Mantle
      Frost Touch - Chill Seal
      Frost Bolt - Ice Shard
      Frost Aura - Cold Snap
      Frost Sigil - Freezing Trap
    Growth Essence Page
      Growth Self - Briarwake
      Growth Touch - Flourish
      Growth Bolt - Spore Shot
      Growth Aura - Briar Bloom
      Growth Sigil - Sproutsnare
    Light Essence Page
      Light Self - Lantern Soul
      Light Touch - Glimmer Mark
      Light Bolt - Luminous Ray
      Light Aura - Radiant Pulse
      Light Sigil - Lantern Rune
    Ender Essence Page
      Ender Self - Blink Step
      Ender Touch - Zero Gravity
      Ender Bolt - Rift Repulsion
      Ender Aura - Rift Pulse
      Ender Sigil - Rift Tripwire
    Echo Essence Page
      Echo Self - Resonant Sense
      Echo Touch - Listening Touch
      Echo Bolt - Echo Waves
      Echo Aura - Sonar Pulse
      Echo Sigil - Listening Ward
    Cleanse Essence Page
      Cleanse Self - Purge
      Cleanse Touch - Purify
      Cleanse Bolt - Silver Jet
      Cleanse Aura - Cleansing Breath
      Cleanse Sigil - Purifying Seal
```

---

# 5. Essence + Form Combination Matrix

| Essence \ Form | Self | Touch | Bolt | Aura | Sigil |
|---|---|---|---|---|---|
| Fire | Cinder Skin | Kindle Mark | Ember Ball | Heatwave | Incendiary Mine |
| Frost | Froststep Mantle | Chill Seal | Ice Shard | Cold Snap | Freezing Trap |
| Growth | Briarwake | Flourish | Spore Shot | Briar Bloom | Sproutsnare |
| Light | Lantern Soul | Glimmer Mark | Luminous Ray | Radiant Pulse | Lantern Rune |
| Ender | Blink Step | Zero Gravity | Rift Repulsion | Rift Pulse | Rift Tripwire |
| Echo | Resonant Sense | Listening Touch | Echo Waves | Sonar Pulse | Listening Ward |
| Cleanse | Purge | Purify | Silver Jet | Cleansing Breath | Purifying Seal |

---

# 6. Base Spellbook Descriptions

These descriptions are internal implementation concepts. They are flavorful but must remain subordinate to balance, performance and vanilla-first implementation constraints.

## Fire Spellbooks

| Spellbook | Description |
|---|---|
| Fire Self - Cinder Skin | Wraps the caster in a brief ember veil. Melee attackers are burned for a short time, and the caster can briefly walk on magma blocks without taking magma damage. |
| Fire Touch - Kindle Mark | Ignites the targeted block when allowed, relights campfires and candles, or scorches a touched entity. Block ignition must respect server config and griefing rules. |
| Fire Bolt - Ember Ball | Launches a vanilla-first fireball-like projectile that burns the first entity it hits. Block ignition is disabled by default unless configured. |
| Fire Aura - Heatwave | Releases a hot pulse around the caster, singeing nearby hostile mobs and melting or clearing nearby snow and ice within a small radius. |
| Fire Sigil - Incendiary Mine | Places a hidden ember rune on the ground. The first entity that steps on it triggers a short fireburst, then the rune is consumed. |

## Frost Spellbooks

| Spellbook | Description |
|---|---|
| Frost Self - Froststep Mantle | Coats the caster in cold mist, extinguishing them and allowing brief safe movement through powder snow. |
| Frost Touch - Chill Seal | Applies a short frost seal to the touched entity, slowing it and using powder-snow-like freezing pressure without creating long hard crowd control. |
| Frost Bolt - Ice Shard | Fires a sharp shard of frost that deals light damage and applies a short Slowness effect. |
| Frost Aura - Cold Snap | Emits a freezing pulse around the caster, slowing nearby mobs and extinguishing burning entities or small fires. |
| Frost Sigil - Freezing Trap | Places an icy trap that bursts into frost when stepped on, briefly freezing or heavily slowing the target. |

## Growth Spellbooks

| Spellbook | Description |
|---|---|
| Growth Self - Briarwake | Leaves a short-lived trail of roots and brambles behind the caster. Hostile mobs crossing the trail are slowed. The spell does not grow crops and does not replace bone meal. |
| Growth Touch - Flourish | Gives a single targeted plant a controlled growth nudge, weaker and more limited than bone meal. On entities, it briefly roots the target with invasive growth. |
| Growth Bolt - Spore Shot | Fires a fast seed-like projectile that bursts into spores. It is designed as a rapid-fire low-impact projectile with low damage or brief poison/slow pressure. |
| Growth Aura - Briar Bloom | Unleashes a bloom of roots and thorns around the caster. It briefly slows and deals very low magic/cactus-like pressure to nearby hostile entities without area farming. |
| Growth Sigil - Sproutsnare | Places a living rune that erupts into invasive roots when triggered. The target is briefly rooted or heavily slowed. If it wears armor, the roots deal minor durability damage, but the spell deals no direct health damage. |

## Light Spellbooks

| Spellbook | Description |
|---|---|
| Light Self - Lantern Soul | Ignites a calm light within the caster, briefly revealing nearby threats and weakening Darkness-like effects without becoming permanent wallhack vision. |
| Light Touch - Glimmer Mark | Marks the targeted block or entity with a soft glow. Entities receive Glowing for a short time; marked blocks can emit temporary visual glow only. |
| Light Bolt - Luminous Ray | Fires a focused ray of light that reveals the target and briefly disrupts darkness-based effects. It should have a high cooldown if it carries strong reveal or damage. |
| Light Aura - Radiant Pulse | Emits a flash around the caster that reveals nearby entities and weakens darkness effects for a short duration. |
| Light Sigil - Lantern Rune | Places a temporary glowing rune that lights a small area like a magical lantern, then expires cleanly. |

## Ender Spellbooks

| Spellbook | Description |
|---|---|
| Ender Self - Blink Step | Teleports the caster a short distance toward the looked block, without crossing solid walls. If the block cannot be validly targeted or the destination is unsafe, the spell fails. |
| Ender Touch - Zero Gravity | Suspends the touched entity in a short-lived gravity rift. The target is lifted slightly, then held in place for a brief duration and cannot freely move through the air. |
| Ender Bolt - Rift Repulsion | Fires a gravity wave that knocks targets back based on knockback resistance. It must not ignore boss or heavy-entity resistance. |
| Ender Aura - Rift Pulse | Sends a warped pulse around the caster, pushing nearby mobs upward over a short height. Lift height and fall-damage abuse must be limited. |
| Ender Sigil - Rift Tripwire | Places a temporary rift line on the ground. When an entity crosses it, the tripwire snaps and pulls the target slightly back toward the side it came from, briefly interrupting movement without teleporting the caster. |

## Echo Spellbooks

| Spellbook | Description |
|---|---|
| Echo Self - Resonant Sense | Tunes the caster to nearby vibrations, briefly revealing moving or living entities through sound-like pulses. |
| Echo Touch - Listening Touch | Sends a pulse through the touched block, revealing movement or entities on the other side in a small radius and for a short duration. |
| Echo Bolt - Echo Waves | Fires a warden-inspired sonic pulse using vanilla-like raycast damage, sonic particles and warden-style sound. It should be low damage and not copy Warden power. |
| Echo Aura - Sonar Pulse | Emits a circular detection wave around the caster, revealing nearby entities for a short time. |
| Echo Sigil - Listening Ward | Places a temporary listening rune that pulses when an entity walks nearby, acting like a non-damaging magical sensor. |

## Cleanse Spellbooks

| Spellbook | Description |
|---|---|
| Cleanse Self - Purge | Cleanses the caster by removing one negative status effect. It must not become a full reusable milk bucket. |
| Cleanse Touch - Purify | Purifies a touched entity by clearing one negative effect. Useful as support, especially in multiplayer. |
| Cleanse Bolt - Silver Jet | Fires a cleansing shot that purges a target. Rules must clarify whether it only helps allies or can strip enemy effects. |
| Cleanse Aura - Cleansing Breath | Releases a soft purifying wave around the caster, extinguishing nearby burning entities and clearing frost-like or minor harmful effects. |
| Cleanse Sigil - Purifying Seal | Places a safe rune that periodically cleanses the first player or allied entity stepping on it, then expires or consumes charges. |

---

# 7. Growth Balance Rule

Growth spells must not replace Bone Meal as the main farming item.

Direct crop growth should stay:

```txt
single-target
weaker than bone meal
cooldown-bound
charge-expensive
```

Self and Aura forms should focus on movement, roots, thorns, spores and terrain interaction rather than passive area farming.

---

# 8. Invalid Spellbook Rules

A Spellbook is invalid if:

```txt
It has no Essence Page.
It has no Form Page.
It has more than one Essence Page.
It has more than one Form Page.
It has more than one Modifier Page.
The player has not unlocked the required recipe knowledge.
```

Invalid combinations should not destroy the pages.

---

# 9. Naming Convention

Display names:

```txt
Fire Essence Page
Bolt Form Page
Amplify Modifier Page
Fire Bolt Spellbook
Amplified Fire Bolt Spellbook
```

Internal IDs:

```txt
fire_essence_page
bolt_form_page
amplify_modifier_page
fire_bolt
growth_aura_extend
```
