# Arcane Pages — Class Diagram and Vanilla Pipeline

This document defines the internal architecture for **Arcane Pages: Spellbooks**.

## Core rule

```txt
Every spell should first try to be implemented as a composition of vanilla primitives.
Custom logic is allowed mainly for targeting, binding, cooldown, charge cost, ownership, cleanup and cosmetics.
```

---

# 1. Package Layout

```txt
io.github.wypsteur.arcane_pages
├── ArcanePagesMod.java
├── ArcanePagesClient.java
├── registry
│   ├── ModItems.java
│   ├── ModComponents.java
│   ├── ModRecipeSerializers.java
│   ├── ModLootInjectors.java
│   └── ModNetworking.java
├── data
│   ├── SpellDefinition.java
│   ├── SpellTargetSpec.java
│   ├── SpellActionSpec.java
│   ├── SpellVisualSpec.java
│   ├── SpellSoundSpec.java
│   ├── SpellConstraintSpec.java
│   ├── SpellPageData.java
│   ├── SpellbookData.java
│   └── KnowledgeUnlockData.java
├── spell
│   ├── SpellRegistry.java
│   ├── SpellValidator.java
│   ├── SpellCastingService.java
│   ├── SpellCastContext.java
│   ├── SpellCastResult.java
│   ├── SpellChargeService.java
│   ├── SpellCooldownService.java
│   └── SpellActionPipeline.java
├── spell/action
│   ├── SpellAction.java
│   ├── ApplyStatusEffectAction.java
│   ├── RemoveStatusEffectAction.java
│   ├── DealVanillaDamageAction.java
│   ├── SetFireTicksAction.java
│   ├── ExtinguishAction.java
│   ├── SpawnVanillaProjectileAction.java
│   ├── RaycastDamageAction.java
│   ├── SafeTeleportAction.java
│   ├── KnockbackAction.java
│   ├── PullOrPushAction.java
│   ├── FreezeTicksAction.java
│   ├── DamageArmorAction.java
│   ├── TryGrowthAction.java
│   ├── PlaceTemporarySigilAction.java
│   ├── PlaceTemporaryTrailAction.java
│   ├── RevealEntitiesAction.java
│   ├── TemporaryLightAction.java
│   ├── PlaySoundAction.java
│   ├── SpawnParticlesAction.java
│   └── EmitGameEventAction.java
├── spell/target
│   ├── TargetResolver.java
│   ├── TargetResolverRegistry.java
│   ├── SelfTargetResolver.java
│   ├── TouchTargetResolver.java
│   ├── BoltTargetResolver.java
│   ├── AuraTargetResolver.java
│   └── SigilTargetResolver.java
├── world
│   ├── PlacedSpellInstance.java
│   ├── PlacedSpellManager.java
│   ├── SigilTriggerHandler.java
│   ├── TemporaryBlockManager.java
│   └── TemporaryTrailManager.java
├── item
│   ├── ArcanePaperItem.java
│   ├── SpellPageItem.java
│   ├── SpellbookItem.java
│   ├── DischargedSpellbookItem.java
│   └── ArcaneKnowledgeBookHandler.java
├── interaction
│   ├── LecternBindingHandler.java
│   ├── EnchantingTableHandler.java
│   └── BookDecraftingHandler.java
├── knowledge
│   └── SpellKnowledgeService.java
├── config
│   └── ArcanePagesConfig.java
└── util
    ├── EntityFilter.java
    ├── SafeTeleport.java
    ├── BlockInteractionRules.java
    ├── VanillaProjectileFactory.java
    ├── ActionCodecRegistry.java
    └── SpellText.java
```

---

# 2. Main Class Diagram

```mermaid
classDiagram
    direction LR

    class ArcanePagesMod {
        +MOD_ID: String
        +onInitialize()
    }

    class ModItems {
        +ARCANE_PAPER: Item
        +SPELLBOOK: SpellbookItem
        +DISCHARGED_SPELLBOOK: DischargedSpellbookItem
        +register()
    }

    class ModComponents {
        +SPELL_PAGE_DATA: ComponentType~SpellPageData~
        +SPELLBOOK_DATA: ComponentType~SpellbookData~
        +KNOWLEDGE_UNLOCK_DATA: ComponentType~KnowledgeUnlockData~
        +register()
    }

    class SpellRegistry {
        -spells: Map~Identifier, SpellDefinition~
        +load()
        +get(id: Identifier) SpellDefinition
        +find(essence, form, modifier) SpellDefinition
        +all() Collection~SpellDefinition~
    }

    class SpellbookItem {
        +use(world, player, hand) TypedActionResult~ItemStack~
        +appendTooltip(stack, context, tooltip, type)
        +isItemBarVisible(stack) boolean
        +getItemBarStep(stack) int
    }

    class DischargedSpellbookItem {
        +use(world, player, hand) TypedActionResult~ItemStack~
        +appendTooltip(stack, context, tooltip, type)
    }

    class SpellCastingService {
        +cast(player, hand, stack) SpellCastResult
        -buildContext(player, hand, stack, spell) SpellCastContext
    }

    class SpellValidator {
        +validatePages(pages) ValidationResult
        +validateUnlock(player, spell) boolean
        +validateSpellbook(stack) boolean
    }

    class SpellChargeService {
        +canSpend(stack, cost) boolean
        +spend(stack, cost) ItemStack
        +recharge(stack, amount) ItemStack
        +getChargeRatio(stack) float
        +toDischarged(stack) ItemStack
    }

    class SpellCooldownService {
        +isOnCooldown(player, group) boolean
        +apply(player, group, ticks)
    }

    class TargetResolverRegistry {
        +get(type) TargetResolver
    }

    class TargetResolver {
        <<interface>>
        +resolve(context) TargetResult
    }

    class SpellActionPipeline {
        +execute(context, actions) SpellCastResult
    }

    class SpellAction {
        <<interface>>
        +execute(context, spec) ActionResult
    }

    class PlacedSpellManager {
        +add(instance)
        +tick(world)
        +removeExpired(world)
        +onEntityMove(entity)
    }

    class LecternBindingHandler {
        +tryBind(player, lecternPos, inputStacks) ActionResult
    }

    class EnchantingTableHandler {
        +createArcanePaper(player, stack) ActionResult
        +rechargeSpellbook(player, stack) ActionResult
    }

    class SpellKnowledgeService {
        +hasUnlocked(player, unlockId) boolean
        +unlock(player, unlockId)
        +canCraftPage(player, pageId) boolean
        +canBindSpell(player, spellId) boolean
    }

    ArcanePagesMod --> ModItems
    ArcanePagesMod --> ModComponents
    ArcanePagesMod --> SpellRegistry
    SpellbookItem --> SpellCastingService
    DischargedSpellbookItem --> EnchantingTableHandler
    SpellCastingService --> SpellRegistry
    SpellCastingService --> SpellValidator
    SpellCastingService --> SpellChargeService
    SpellCastingService --> SpellCooldownService
    SpellCastingService --> TargetResolverRegistry
    SpellCastingService --> SpellActionPipeline
    TargetResolverRegistry --> TargetResolver
    SpellActionPipeline --> SpellAction
    SpellActionPipeline --> PlacedSpellManager
    LecternBindingHandler --> SpellValidator
    LecternBindingHandler --> SpellKnowledgeService
    EnchantingTableHandler --> SpellChargeService
```

---

# 3. Vanilla Action Pipeline Diagram

```mermaid
classDiagram
    direction TB

    class SpellAction {
        <<interface>>
        +execute(context, spec) ActionResult
    }

    class ApplyStatusEffectAction
    class RemoveStatusEffectAction
    class DealVanillaDamageAction
    class SetFireTicksAction
    class ExtinguishAction
    class SpawnVanillaProjectileAction
    class RaycastDamageAction
    class SafeTeleportAction
    class KnockbackAction
    class PullOrPushAction
    class FreezeTicksAction
    class DamageArmorAction
    class TryGrowthAction
    class PlaceTemporarySigilAction
    class PlaceTemporaryTrailAction
    class RevealEntitiesAction
    class TemporaryLightAction
    class PlaySoundAction
    class SpawnParticlesAction
    class EmitGameEventAction

    SpellAction <|.. ApplyStatusEffectAction
    SpellAction <|.. RemoveStatusEffectAction
    SpellAction <|.. DealVanillaDamageAction
    SpellAction <|.. SetFireTicksAction
    SpellAction <|.. ExtinguishAction
    SpellAction <|.. SpawnVanillaProjectileAction
    SpellAction <|.. RaycastDamageAction
    SpellAction <|.. SafeTeleportAction
    SpellAction <|.. KnockbackAction
    SpellAction <|.. PullOrPushAction
    SpellAction <|.. FreezeTicksAction
    SpellAction <|.. DamageArmorAction
    SpellAction <|.. TryGrowthAction
    SpellAction <|.. PlaceTemporarySigilAction
    SpellAction <|.. PlaceTemporaryTrailAction
    SpellAction <|.. RevealEntitiesAction
    SpellAction <|.. TemporaryLightAction
    SpellAction <|.. PlaySoundAction
    SpellAction <|.. SpawnParticlesAction
    SpellAction <|.. EmitGameEventAction
```

---

# 4. Spell Cast Sequence

```mermaid
sequenceDiagram
    participant Player
    participant SpellbookItem
    participant Casting as SpellCastingService
    participant Charge as SpellChargeService
    participant Cooldown as SpellCooldownService
    participant Target as TargetResolver
    participant Pipeline as SpellActionPipeline
    participant Actions as VanillaAction[]

    Player->>SpellbookItem: use()
    SpellbookItem->>Casting: cast(player, hand, stack)
    Casting->>Charge: canSpend(stack, cost)
    Casting->>Cooldown: isOnCooldown(player, group)
    Casting->>Target: resolve(context)
    Target-->>Casting: TargetResult
    Casting->>Pipeline: execute(context, actions)
    Pipeline->>Actions: execute each action
    Actions-->>Pipeline: ActionResult
    Pipeline-->>Casting: SpellCastResult
    Casting->>Charge: spend(stack, cost)
    alt charge <= 0
        Charge-->>Casting: discharged spellbook stack
    end
    Casting->>Cooldown: apply(player, group, ticks)
    Casting-->>SpellbookItem: result
```

---

# 5. Lectern Binding Sequence

```mermaid
sequenceDiagram
    participant Player
    participant Lectern as LecternBindingHandler
    participant Validator as SpellValidator
    participant Knowledge as SpellKnowledgeService
    participant Registry as SpellRegistry
    participant Output as SpellbookData

    Player->>Lectern: use lectern with Book and Quill + pages
    Lectern->>Validator: validatePages(pages)
    Validator-->>Lectern: Essence + Form + optional Modifier
    Lectern->>Registry: find(essence, form, modifier)
    Registry-->>Lectern: SpellDefinition
    Lectern->>Knowledge: canBindSpell(player, spellId)
    Knowledge-->>Lectern: true/false
    alt valid
        Lectern->>Output: create charged SpellbookData
        Lectern-->>Player: charged Spellbook
    else invalid
        Lectern-->>Player: return pages safely
    end
```

---

# 6. Spellbook State Diagram

```mermaid
stateDiagram-v2
    [*] --> ChargedSpellbook: lectern binding
    ChargedSpellbook --> ChargedSpellbook: cast and charge remains
    ChargedSpellbook --> DischargedSpellbook: charge reaches 0
    DischargedSpellbook --> ChargedSpellbook: recharge at enchanting table
    ChargedSpellbook --> [*]: item removed by player action only
    DischargedSpellbook --> [*]: item removed by player action only
```

---

# 7. Temporary Placed Spell Model

```mermaid
classDiagram
    class PlacedSpellInstance {
        +UUID ownerUuid
        +Identifier spellId
        +RegistryKey worldKey
        +BlockPos origin
        +long createdAtTick
        +long expiresAtTick
        +int triggerCount
        +int maxTriggers
        +PlacedSpellShape shape
        +List~SpellActionSpec~ triggerActions
    }

    class PlacedSpellManager {
        -instancesByChunk: Map~ChunkPos, List~PlacedSpellInstance~~
        +add(instance)
        +tick(world)
        +queryNearby(world, box)
        +removeExpired(world)
        +removeByOwner(ownerUuid)
    }

    class SigilTriggerHandler {
        +onEntityMove(entity)
        +tryTrigger(instance, entity)
    }

    PlacedSpellManager --> PlacedSpellInstance
    SigilTriggerHandler --> PlacedSpellManager
```

Implementation notes:

- Avoid BlockEntity for temporary sigils unless a visible/block-based implementation becomes necessary.
- Prefer manager-owned server instances with cleanup.
- Key placed instances by chunk for performance.
- Store owner UUID and max triggers.

---

# 8. Data Components

```mermaid
classDiagram
    class SpellbookData {
        +Identifier spellId
        +int currentCharge
        +int maxCharge
        +boolean discharged
        +Optional~Identifier~ modifierId
    }

    class SpellPageData {
        +PageType type
        +Identifier pageId
        +EssenceType essence
        +FormType form
        +ModifierType modifier
    }

    class KnowledgeUnlockData {
        +Set~Identifier~ unlocks
    }

    class SpellDefinition {
        +Identifier id
        +String spellName
        +EssenceType essence
        +FormType form
        +ModifierType modifier
        +SpellTargetSpec target
        +CooldownSpec cooldown
        +ChargeSpec charge
        +List~SpellActionSpec~ actions
        +SpellConstraintSpec constraints
    }

    SpellbookData --> SpellDefinition
    SpellPageData --> SpellDefinition
    KnowledgeUnlockData --> SpellDefinition
```
