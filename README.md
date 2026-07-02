# Arcane Pages: Spellbooks

**Arcane Pages: Spellbooks** is a Fabric magic mod built around discovery, page crafting, spellbook binding, and vanilla-friendly spellcasting.

Instead of handing you a spell menu, the mod asks you to build magic physically: discover knowledge, craft arcane pages, bind them in a lectern, cast from charged spellbooks, and recharge them through the enchanting table.

> Current release: **0.5Beta**  
> Minecraft: **1.21.11**  
> Mod loader: **Fabric**  
> Status: **Playable beta, ready for public testing**

[Download 0.5Beta](https://github.com/WypSteur/arcane-pages/releases/tag/v0.5Beta)  
[Source Code](https://github.com/WypSteur/arcane-pages)

---

## Preview

[placeholder img: A player standing at an Arcane Lectern with a Book and Quill, Essence Page, Form Page, and a newly bound Spellbook glowing in the output slot]

[placeholder gif: Crafting Arcane Paper at an enchanting table, consuming Knowledge Books, then binding Fire Essence + Bolt Form into an Ember Ball Spellbook]

[placeholder gif: A rapid showcase of Ember Ball, Zero Gravity, Froststep Mantle, Briarwake, and Resonant Sense in survival gameplay]

---

## What Makes It Different

Arcane Pages is designed to feel like it belongs in Minecraft:

- **No spell menu**
- **No abstract skill tree**
- **No free magic button**
- **No creative-only progression shortcuts**

Magic is item-based, world-facing, and tied into vanilla systems:

- Knowledge Books unlock page recipes.
- Paper becomes Arcane Paper through the enchanting table.
- Essence and Form Pages are crafted from meaningful vanilla ingredients.
- Spellbooks are bound through a custom lectern interface.
- Spellbooks use charge and become discharged.
- Discharged Spellbooks are recharged through the enchanting table with lapis and XP.

---

## Core Gameplay Loop

```txt
Find Knowledge Book
-> Unlock page knowledge
-> Enchant Paper into Arcane Paper
-> Craft Essence and Form Pages
-> Place Book and Quill in the Arcane Lectern
-> Bind pages into a Spellbook
-> Cast until discharged
-> Recharge at the Enchanting Table
```

[placeholder img: A clean flow diagram showing Knowledge Book -> Arcane Paper -> Pages -> Lectern Binding -> Spellbook -> Recharge]

---

## 35 Base Spellbooks

Version **0.5Beta** includes the full base spell matrix:

| Essence | Self | Touch | Bolt | Aura | Sigil |
|---|---|---|---|---|---|
| **Fire** | Cinder Skin | Kindle Mark | Ember Ball | Heatwave | Incendiary Mine |
| **Frost** | Froststep Mantle | Chill Seal | Ice Shard | Cold Snap | Freezing Trap |
| **Growth** | Briarwake | Flourish | Spore Shot | Briar Bloom | Sproutsnare |
| **Light** | Lantern Soul | Glimmer Mark | Luminous Ray | Radiant Pulse | Lantern Rune |
| **Ender** | Blink Step | Zero Gravity | Rift Repulsion | Rift Pulse | Rift Tripwire |
| **Echo** | Resonant Sense | Listening Touch | Echo Waves | Sonar Pulse | Listening Ward |
| **Cleanse** | Purge | Purify | Silver Jet | Cleansing Breath | Purifying Seal |

Each Spellbook is made from:

```txt
1 Essence Page + 1 Form Page + 1 Book and Quill
```

Modifiers are planned for a later release.

---

## Essence Pages

Essence Pages define what the spell is made of.

| Essence | Identity | Example Gameplay |
|---|---|---|
| **Fire** | Heat, ignition, burning | fireballs, burning marks, heat pulses |
| **Frost** | Cold, freezing, slowing | freeze pressure, powder snow safety, ice traps |
| **Growth** | Roots, spores, thorns | seed shots, bramble trails, controlled growth |
| **Light** | Reveal, safety, vision | glowing marks, radiant pulses, temporary detection |
| **Ender** | Space, displacement, rifts | blink movement, gravity disruption, knockback |
| **Echo** | Vibration, sound, awareness | sonar pulses, entity reveal, sonic waves |
| **Cleanse** | Purification and removal | extinguish, purge, cleanse harmful effects |

[placeholder img: Seven Essence Pages arranged around a Spellbook, each with its ingredient theme]

---

## Form Pages

Form Pages define how the spell is delivered.

| Form | Targeting Style | Role |
|---|---|---|
| **Self** | The caster | defensive or utility effects |
| **Touch** | Direct block or entity interaction | precise short-range magic |
| **Bolt** | Line of sight or projectile style | ranged spellcasting |
| **Aura** | Area around the caster | radial pressure or support |
| **Sigil** | Placed rune | traps, wards, delayed effects |

[placeholder gif: Switching between Self, Touch, Bolt, Aura, and Sigil spell behavior in game]

---

## Arcane Lectern Binding

The custom lectern GUI is where pages become spellbooks.

Place:

- **Book and Quill**
- **Essence Page**
- **Form Page**

Then bind them into a charged Spellbook.

If the required page knowledge is not unlocked, the binding is blocked. If a player somehow obtains and uses a Spellbook without knowing the required pages, the magic backfires.

[placeholder img: Arcane Lectern GUI with page slots, output spellbook, and player inventory]

---

## Knowledge and Progression

Knowledge Books are part of the progression system.

They unlock page recipes for the player who consumes them. Recipe book visibility alone is not trusted; the mod also checks knowledge directly when crafting, binding, and casting.

This means:

- You cannot craft page recipes by guessing.
- You cannot bind unknown pages into a valid Spellbook.
- You cannot safely cast a Spellbook if you do not know its Essence and Form knowledge.

Unknown magic can backfire.

[placeholder gif: A player tries to use a forbidden spellbook, the spellbook vanishes, and a non-griefing creeper-like explosion triggers in front of them]

---

## Recharge Through Enchanting

Spellbooks have charge. When a Spellbook reaches zero charge, it becomes a **Discharged Spellbook**.

Recharge it at the enchanting table using:

- Discharged Spellbook
- Lapis
- XP

Arcane Paper is also made through the enchanting table by enchanting regular paper with lapis.

[placeholder gif: Recharging a Discharged Spellbook in the enchanting table using lapis and XP]

---

## Installation

1. Install **Fabric Loader** for Minecraft **1.21.11**.
2. Install **Fabric API**.
3. Download the latest Arcane Pages jar from [GitHub Releases](https://github.com/WypSteur/arcane-pages/releases).
4. Place the jar into your `mods` folder.
5. Launch the game.

Required:

```txt
Minecraft 1.21.11
Fabric Loader 0.19.3+
Fabric API 0.141.4+1.21.11
Java 21+
```

---

## Beta Notes

This is a **0.5Beta** release.

The full spell matrix is implemented, but balance and edge-case testing are still in progress. Expect some spells to be adjusted before RC1.

Good things to test:

- All 35 Spellbooks bind correctly.
- Touch spells behave correctly on entities and blocks.
- Sigils trigger reliably.
- Enchanting table recharge consumes the right resources.
- Knowledge Books properly unlock and forget recipes in debug workflows.
- Spellbook cooldowns and charge costs feel fair.
- Multiplayer behavior, especially support and entity-targeted spells.

Please report:

- Crashes
- Desyncs
- Missing textures
- Spells that feel too strong or too weak
- Vanilla interaction issues
- Weird GUI slot behavior

---

## For Developers

Build locally:

```bash
./gradlew build
```

Run the dev client:

```bash
./gradlew runClient
```

The mod currently keeps internal design docs in [`docs/`](docs/), including the spell matrix, page system, and development plan.

---

## Roadmap

Planned next steps:

- Beta testing pass for all 35 base Spellbooks
- Balance pass for charge costs and cooldowns
- Better spell VFX and SFX polish
- Modifier Pages
- More polished release assets
- First RC after beta stabilization

---

## License

This project currently uses the repository license included in [`LICENSE`](LICENSE).

---

## Credits

Created by **WypSteur**.

Built with Fabric for Minecraft 1.21.11.
