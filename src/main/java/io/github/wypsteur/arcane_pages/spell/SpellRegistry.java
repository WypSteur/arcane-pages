package io.github.wypsteur.arcane_pages.spell;

import io.github.wypsteur.arcane_pages.ArcanePagesMod;
import io.github.wypsteur.arcane_pages.data.SpellActionSpec;
import io.github.wypsteur.arcane_pages.data.SpellDefinition;
import net.minecraft.util.Identifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class SpellRegistry {
	public static final Identifier CINDER_SKIN_ID = ArcanePagesMod.id("fire_self");
	public static final Identifier HEATWAVE_ID = ArcanePagesMod.id("fire_aura");
	public static final Identifier INCENDIARY_MINE_ID = ArcanePagesMod.id("fire_sigil");
	public static final Identifier ECHO_WAVES_ID = ArcanePagesMod.id("echo_bolt");
	public static final Identifier RESONANT_SENSE_ID = ArcanePagesMod.id("echo_self");
	public static final Identifier LISTENING_TOUCH_ID = ArcanePagesMod.id("echo_touch");
	public static final Identifier SONAR_PULSE_ID = ArcanePagesMod.id("echo_aura");
	public static final Identifier LISTENING_WARD_ID = ArcanePagesMod.id("echo_sigil");
	public static final Identifier SPORE_SHOT_ID = ArcanePagesMod.id("growth_bolt");
	public static final Identifier BRIARWAKE_ID = ArcanePagesMod.id("growth_self");
	public static final Identifier FLOURISH_ID = ArcanePagesMod.id("growth_touch");
	public static final Identifier BRIAR_BLOOM_ID = ArcanePagesMod.id("growth_aura");
	public static final Identifier SPROUTSNARE_ID = ArcanePagesMod.id("growth_sigil");
	public static final Identifier EMBER_BALL_ID = ArcanePagesMod.id("fire_bolt");
	public static final Identifier ICE_SHARD_ID = ArcanePagesMod.id("frost_bolt");
	public static final Identifier FROSTSTEP_MANTLE_ID = ArcanePagesMod.id("frost_self");
	public static final Identifier FREEZING_TRAP_ID = ArcanePagesMod.id("frost_sigil");
	public static final Identifier LANTERN_SOUL_ID = ArcanePagesMod.id("light_self");
	public static final Identifier LUMINOUS_RAY_ID = ArcanePagesMod.id("light_bolt");
	public static final Identifier LANTERN_RUNE_ID = ArcanePagesMod.id("light_sigil");
	public static final Identifier BLINK_STEP_ID = ArcanePagesMod.id("ender_self");
	public static final Identifier ZERO_GRAVITY_ID = ArcanePagesMod.id("ender_touch");
	public static final Identifier RIFT_REPULSION_ID = ArcanePagesMod.id("ender_bolt");
	public static final Identifier RIFT_PULSE_ID = ArcanePagesMod.id("ender_aura");
	public static final Identifier RIFT_TRIPWIRE_ID = ArcanePagesMod.id("ender_sigil");
	public static final Identifier KINDLE_MARK_ID = ArcanePagesMod.id("fire_touch");
	public static final Identifier CHILL_SEAL_ID = ArcanePagesMod.id("frost_touch");
	public static final Identifier GLIMMER_MARK_ID = ArcanePagesMod.id("light_touch");
	public static final Identifier PURGE_ID = ArcanePagesMod.id("cleanse_self");
	public static final Identifier PURIFY_ID = ArcanePagesMod.id("cleanse_touch");
	public static final Identifier SILVER_JET_ID = ArcanePagesMod.id("cleanse_bolt");
	public static final Identifier COLD_SNAP_ID = ArcanePagesMod.id("frost_aura");
	public static final Identifier RADIANT_PULSE_ID = ArcanePagesMod.id("light_aura");
	public static final Identifier CLEANSING_BREATH_ID = ArcanePagesMod.id("cleanse_aura");
	public static final Identifier PURIFYING_SEAL_ID = ArcanePagesMod.id("cleanse_sigil");

	private static final Map<Identifier, SpellDefinition> SPELLS = createSpells();

	private SpellRegistry() {
	}

	public static void register() {
		ArcanePagesMod.LOGGER.debug("Registered {} internal spell definitions.", SPELLS.size());
	}

	public static Optional<SpellDefinition> get(Identifier id) {
		return Optional.ofNullable(SPELLS.get(id));
	}

	public static Optional<SpellDefinition> find(String essence, String form) {
		return SPELLS.values().stream()
			.filter(spell -> essence.equals(spell.essence()) && form.equals(spell.form()))
			.findFirst();
	}

	public static Iterable<SpellDefinition> all() {
		return SPELLS.values();
	}

	public static SpellDefinition getDebugSpell() {
		return SPELLS.get(GLIMMER_MARK_ID);
	}

	private static Map<Identifier, SpellDefinition> createSpells() {
		Map<Identifier, SpellDefinition> spells = new LinkedHashMap<>();
		put(spells, new SpellDefinition(
			CINDER_SKIN_ID,
			"Cinder Skin",
			"fire",
			"self",
			"self",
			0.0D,
			ArcanePagesMod.id("fire_support"),
			100,
			100,
			10,
			List.of(new SpellActionSpec(
				"apply_status_effect",
				Identifier.ofVanilla("fire_resistance"),
				160,
				0,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			HEATWAVE_ID,
			"Heatwave",
			"fire",
			"aura",
			"aura",
			4.0D,
			ArcanePagesMod.id("fire_combat"),
			120,
			100,
			18,
			List.of(new SpellActionSpec(
				"area_damage",
				Identifier.ofVanilla("in_fire"),
				60,
				0,
				2.0F,
				"nearby_hostiles"
			), new SpellActionSpec(
				"melt_nearby_snow_ice",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"nearby_blocks"
			))
		));
		put(spells, new SpellDefinition(
			INCENDIARY_MINE_ID,
			"Incendiary Mine",
			"fire",
			"sigil",
			"sigil",
			6.0D,
			ArcanePagesMod.id("fire_combat"),
			160,
			100,
			24,
			List.of(new SpellActionSpec(
				"place_sigil",
				Identifier.ofVanilla("fire"),
				400,
				1,
				2.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			ECHO_WAVES_ID,
			"Echo Waves",
			"echo",
			"bolt",
			"raycast",
			16.0D,
			ArcanePagesMod.id("echo_combat"),
			100,
			100,
			16,
			List.of(new SpellActionSpec(
				"raycast_damage",
				Identifier.ofVanilla("empty"),
				0,
				0,
				3.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"spawn_particles",
				Identifier.ofVanilla("sonic_boom"),
				0,
				0,
				0.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"play_sound",
				Identifier.ofVanilla("entity.warden.sonic_boom"),
				0,
				0,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			RESONANT_SENSE_ID,
			"Resonant Sense",
			"echo",
			"self",
			"self",
			0.0D,
			ArcanePagesMod.id("echo_reveal"),
			80,
			100,
			10,
			List.of(new SpellActionSpec(
				"reveal_entities",
				Identifier.ofVanilla("empty"),
				60,
				0,
				8.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			LISTENING_TOUCH_ID,
			"Listening Touch",
			"echo",
			"touch",
			"touch",
			5.0D,
			ArcanePagesMod.id("echo_reveal"),
			60,
			100,
			8,
			List.of(new SpellActionSpec(
				"reveal_entities",
				Identifier.ofVanilla("empty"),
				60,
				0,
				5.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			SONAR_PULSE_ID,
			"Sonar Pulse",
			"echo",
			"aura",
			"aura",
			8.0D,
			ArcanePagesMod.id("echo_reveal"),
			120,
			100,
			18,
			List.of(new SpellActionSpec(
				"apply_nearby_status_effect",
				Identifier.ofVanilla("glowing"),
				80,
				0,
				0.0F,
				"nearby_living"
			), new SpellActionSpec(
				"play_sound",
				Identifier.ofVanilla("block.sculk_sensor.clicking"),
				0,
				0,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			LISTENING_WARD_ID,
			"Listening Ward",
			"echo",
			"sigil",
			"sigil",
			6.0D,
			ArcanePagesMod.id("echo_reveal"),
			160,
			100,
			24,
			List.of(new SpellActionSpec(
				"place_sigil",
				Identifier.ofVanilla("echo"),
				600,
				8,
				2.5F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			SPORE_SHOT_ID,
			"Spore Shot",
			"growth",
			"bolt",
			"self",
			0.0D,
			ArcanePagesMod.id("growth_control"),
			8,
			100,
			2,
			List.of(new SpellActionSpec(
				"spawn_projectile",
				Identifier.ofVanilla("wheat_seeds"),
				0,
				0,
				1.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			BRIARWAKE_ID,
			"Briarwake",
			"growth",
			"self",
			"self",
			0.0D,
			ArcanePagesMod.id("growth_control"),
			80,
			100,
			10,
			List.of(new SpellActionSpec(
				"briarwake",
				Identifier.ofVanilla("empty"),
				100,
				0,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			FLOURISH_ID,
			"Flourish",
			"growth",
			"touch",
			"touch",
			5.0D,
			ArcanePagesMod.id("growth_control"),
			60,
			100,
			8,
			List.of(new SpellActionSpec(
				"try_growth",
				Identifier.ofVanilla("empty"),
				60,
				1,
				0.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			BRIAR_BLOOM_ID,
			"Briar Bloom",
			"growth",
			"aura",
			"aura",
			4.0D,
			ArcanePagesMod.id("growth_control"),
			120,
			100,
			18,
			List.of(new SpellActionSpec(
				"area_damage",
				Identifier.ofVanilla("cactus"),
				0,
				0,
				1.0F,
				"nearby_hostiles"
			), new SpellActionSpec(
				"apply_nearby_status_effect",
				Identifier.ofVanilla("slowness"),
				60,
				0,
				0.0F,
				"nearby_hostiles"
			))
		));
		put(spells, new SpellDefinition(
			SPROUTSNARE_ID,
			"Sproutsnare",
			"growth",
			"sigil",
			"sigil",
			6.0D,
			ArcanePagesMod.id("growth_control"),
			160,
			100,
			24,
			List.of(new SpellActionSpec(
				"place_sigil",
				Identifier.ofVanilla("growth"),
				400,
				1,
				2.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			EMBER_BALL_ID,
			"Ember Ball",
			"fire",
			"bolt",
			"self",
			0.0D,
			ArcanePagesMod.id("fire_combat"),
			80,
			100,
			12,
			List.of(new SpellActionSpec(
				"spawn_projectile",
				Identifier.ofVanilla("fireball"),
				0,
				1,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			ICE_SHARD_ID,
			"Ice Shard",
			"frost",
			"bolt",
			"looked_entity",
			14.0D,
			ArcanePagesMod.id("frost_control"),
			70,
			100,
			9,
			List.of(new SpellActionSpec(
				"deal_freeze_damage",
				Identifier.ofVanilla("empty"),
				0,
				0,
				2.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"apply_status_effect",
				Identifier.ofVanilla("slowness"),
				80,
				0,
				0.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"freeze_ticks",
				Identifier.ofVanilla("empty"),
				80,
				0,
				0.0F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			FROSTSTEP_MANTLE_ID,
			"Froststep Mantle",
			"frost",
			"self",
			"self",
			0.0D,
			ArcanePagesMod.id("frost_control"),
			80,
			100,
			10,
			List.of(new SpellActionSpec(
				"extinguish_nearby",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"caster_and_nearby"
			), new SpellActionSpec(
				"powder_snow_safe_walk",
				Identifier.ofVanilla("empty"),
				100,
				0,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			FREEZING_TRAP_ID,
			"Freezing Trap",
			"frost",
			"sigil",
			"sigil",
			6.0D,
			ArcanePagesMod.id("frost_control"),
			160,
			100,
			24,
			List.of(new SpellActionSpec(
				"place_sigil",
				Identifier.ofVanilla("frost"),
				400,
				1,
				2.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			LANTERN_SOUL_ID,
			"Lantern Soul",
			"light",
			"self",
			"self",
			0.0D,
			ArcanePagesMod.id("light_reveal"),
			100,
			100,
			10,
			List.of(new SpellActionSpec(
				"apply_status_effect",
				Identifier.ofVanilla("night_vision"),
				240,
				0,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			LUMINOUS_RAY_ID,
			"Luminous Ray",
			"light",
			"bolt",
			"looked_entity",
			16.0D,
			ArcanePagesMod.id("light_reveal"),
			80,
			100,
			10,
			List.of(new SpellActionSpec(
				"apply_status_effect",
				Identifier.ofVanilla("glowing"),
				120,
				0,
				0.0F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			LANTERN_RUNE_ID,
			"Lantern Rune",
			"light",
			"sigil",
			"sigil",
			6.0D,
			ArcanePagesMod.id("light_reveal"),
			160,
			100,
			24,
			List.of(new SpellActionSpec(
				"place_sigil",
				Identifier.ofVanilla("light"),
				600,
				6,
				3.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			BLINK_STEP_ID,
			"Blink Step",
			"ender",
			"self",
			"looked_block",
			8.0D,
			ArcanePagesMod.id("ender_mobility"),
			160,
			100,
			22,
			List.of(new SpellActionSpec(
				"safe_teleport",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"resolved_destination"
			))
		));
		put(spells, new SpellDefinition(
			ZERO_GRAVITY_ID,
			"Zero Gravity",
			"ender",
			"touch",
			"touch",
			5.0D,
			ArcanePagesMod.id("ender_control"),
			100,
			100,
			14,
			List.of(new SpellActionSpec(
				"zero_gravity",
				Identifier.ofVanilla("empty"),
				80,
				0,
				1.25F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			RIFT_REPULSION_ID,
			"Rift Repulsion",
			"ender",
			"bolt",
			"looked_entity",
			18.0D,
			ArcanePagesMod.id("ender_control"),
			80,
			100,
			12,
			List.of(new SpellActionSpec(
				"knockback_entity",
				Identifier.ofVanilla("empty"),
				0,
				0,
				1.6F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			RIFT_PULSE_ID,
			"Rift Pulse",
			"ender",
			"aura",
			"aura",
			4.0D,
			ArcanePagesMod.id("ender_control"),
			120,
			100,
			18,
			List.of(new SpellActionSpec(
				"push_nearby_upward",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.75F,
				"nearby_living"
			))
		));
		put(spells, new SpellDefinition(
			RIFT_TRIPWIRE_ID,
			"Rift Tripwire",
			"ender",
			"sigil",
			"sigil",
			6.0D,
			ArcanePagesMod.id("ender_control"),
			160,
			100,
			24,
			List.of(new SpellActionSpec(
				"place_sigil",
				Identifier.ofVanilla("ender"),
				400,
				1,
				2.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			KINDLE_MARK_ID,
			"Kindle Mark",
			"fire",
			"touch",
			"touch",
			5.0D,
			ArcanePagesMod.id("fire_combat"),
			60,
			100,
			8,
			List.of(new SpellActionSpec(
				"set_fire_ticks",
				Identifier.ofVanilla("empty"),
				60,
				0,
				0.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"block_interaction",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"resolved_block"
			))
		));
		put(spells, new SpellDefinition(
			CHILL_SEAL_ID,
			"Chill Seal",
			"frost",
			"touch",
			"touch",
			5.0D,
			ArcanePagesMod.id("frost_control"),
			60,
			100,
			8,
			List.of(new SpellActionSpec(
				"apply_status_effect",
				Identifier.ofVanilla("slowness"),
				100,
				1,
				0.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"apply_status_effect",
				Identifier.ofVanilla("mining_fatigue"),
				100,
				0,
				0.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"deal_freeze_damage",
				Identifier.ofVanilla("empty"),
				0,
				0,
				3.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"freeze_ticks",
				Identifier.ofVanilla("empty"),
				160,
				0,
				0.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"place_temporary_block",
				Identifier.ofVanilla("oak_leaves"),
				100,
				0,
				0.0F,
				"resolved_entity"
			), new SpellActionSpec(
				"lock_movement",
				Identifier.ofVanilla("empty"),
				100,
				0,
				0.0F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			GLIMMER_MARK_ID,
			"Glimmer Mark",
			"light",
			"touch",
			"touch",
			5.0D,
			ArcanePagesMod.id("light_reveal"),
			60,
			100,
			8,
			List.of(new SpellActionSpec(
				"apply_status_effect",
				Identifier.ofVanilla("glowing"),
				100,
				0,
				0.0F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			PURGE_ID,
			"Purge",
			"cleanse",
			"self",
			"self",
			0.0D,
			ArcanePagesMod.id("cleanse_support"),
			80,
			100,
			10,
			List.of(new SpellActionSpec(
				"remove_status_effect",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"caster"
			))
		));
		put(spells, new SpellDefinition(
			PURIFY_ID,
			"Purify",
			"cleanse",
			"touch",
			"touch",
			5.0D,
			ArcanePagesMod.id("cleanse_support"),
			60,
			100,
			8,
			List.of(new SpellActionSpec(
				"remove_status_effect",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			SILVER_JET_ID,
			"Silver Jet",
			"cleanse",
			"bolt",
			"looked_entity",
			14.0D,
			ArcanePagesMod.id("cleanse_support"),
			80,
			100,
			10,
			List.of(new SpellActionSpec(
				"remove_status_effect",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"resolved_entity"
			))
		));
		put(spells, new SpellDefinition(
			COLD_SNAP_ID,
			"Cold Snap",
			"frost",
			"aura",
			"aura",
			5.0D,
			ArcanePagesMod.id("frost_control"),
			100,
			100,
			14,
			List.of(new SpellActionSpec(
				"apply_nearby_status_effect",
				Identifier.ofVanilla("slowness"),
				100,
				0,
				0.0F,
				"nearby_living"
			), new SpellActionSpec(
				"extinguish_nearby",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"nearby_living"
			), new SpellActionSpec(
				"freeze_nearby_ticks",
				Identifier.ofVanilla("empty"),
				100,
				0,
				0.0F,
				"nearby_living"
			))
		));
		put(spells, new SpellDefinition(
			RADIANT_PULSE_ID,
			"Radiant Pulse",
			"light",
			"aura",
			"aura",
			8.0D,
			ArcanePagesMod.id("light_reveal"),
			100,
			100,
			12,
			List.of(new SpellActionSpec(
				"apply_nearby_status_effect",
				Identifier.ofVanilla("glowing"),
				120,
				0,
				0.0F,
				"nearby_living"
			))
		));
		put(spells, new SpellDefinition(
			CLEANSING_BREATH_ID,
			"Cleansing Breath",
			"cleanse",
			"aura",
			"aura",
			5.0D,
			ArcanePagesMod.id("cleanse_support"),
			120,
			100,
			14,
			List.of(new SpellActionSpec(
				"remove_nearby_status_effect",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"caster_and_nearby"
			), new SpellActionSpec(
				"extinguish_nearby",
				Identifier.ofVanilla("empty"),
				0,
				0,
				0.0F,
				"caster_and_nearby"
			))
		));
		put(spells, new SpellDefinition(
			PURIFYING_SEAL_ID,
			"Purifying Seal",
			"cleanse",
			"sigil",
			"sigil",
			6.0D,
			ArcanePagesMod.id("cleanse_support"),
			160,
			100,
			24,
			List.of(new SpellActionSpec(
				"place_sigil",
				Identifier.ofVanilla("cleanse"),
				600,
				3,
				2.0F,
				"resolved_block"
			))
		));
		return spells;
	}

	private static void put(Map<Identifier, SpellDefinition> spells, SpellDefinition spell) {
		spells.put(spell.id(), spell);
	}
}
