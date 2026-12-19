package net.barribob.boss.particle

import net.barribob.boss.Mod
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.Registry

object Particles {
    val DISAPPEARING_SWIRL: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("disappearing_swirl"),
        ModParticleType(true)
    )

    val SOUL_FLAME: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("soul_flame"),
        ModParticleType(true)
    )

    val LICH_MAGIC_CIRCLE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("magic_circle"),
        ModParticleType(true)
    )

    val OBSIDILITH_BURST: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("obsidilith_burst"),
        ModParticleType(true)
    )

    val ENCHANT: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("enchant"),
        ModParticleType(true)
    )

    val OBSIDILITH_BURST_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("obsidilith_burst_indicator"),
        ModParticleType(true)
    )

    val OBSIDILITH_WAVE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("obsidilith_wave"),
        ModParticleType(true)
    )

    val OBSIDILITH_WAVE_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("obsidilith_wave_indicator"),
        ModParticleType(true)
    )

    val DOWNSPARKLE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("downsparkle"),
        ModParticleType(true)
    )

    val OBSIDILITH_SPIKE_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("obsidilith_spike_indicator"),
        ModParticleType(true)
    )

    val OBSIDILITH_SPIKE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("obsidilith_spike"),
        ModParticleType(true)
    )

    val PILLAR_RUNE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("pillar_rune"),
        ModParticleType(true)
    )

    val PILLAR_SPAWN_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("pillar_spawn_indicator"),
        ModParticleType(true)
    )

    val PILLAR_SPAWN_INDICATOR_2: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("pillar_spawn_indicator_2"),
        ModParticleType(true)
    )

    val OBSIDILITH_ANVIL_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("obsidilith_anvil_indicator"),
        ModParticleType(true)
    )

    val SPARKLES: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("sparkles"),
        ModParticleType(true)
    )

    val GAUNTLET_REVIVE_SPARKLES: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("gauntlet_revive_sparkles"),
        ModParticleType(true)
    )

    val EYE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("eye_open"),
        ModParticleType(true)
    )

    val LINE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("line"),
        ModParticleType(true)
    )

    val VOID_BLOSSOM_SPIKE_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("void_blossom_spike_indicator"),
        ModParticleType(true)
    )

    val VOID_BLOSSOM_SPIKE_WAVE_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("void_blossom_spike_wave_indicator"),
        ModParticleType(true)
    )

    val PETAL: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("petal"),
        ModParticleType(true)
    )

    val SPORE: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("spore"),
        ModParticleType(true)
    )

    val SPORE_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("spore_indicator"),
        ModParticleType(true)
    )

    val FLUFF: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("fluff"),
        ModParticleType(false)
    )

    val POLLEN: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("pollen"),
        ModParticleType(true)
    )

    val EARTHDIVE_INDICATOR: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("earthdive_indicator"),
        ModParticleType(false)
    )

    val ROD: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("rod"),
        ModParticleType(false)
    )

    val HORIZONTAL_ROD: SimpleParticleType = Registry.register(
        BuiltInRegistries.PARTICLE_TYPE,
        Mod.identifier("ground_rod"),
        ModParticleType(false)
    )

    const val FULL_BRIGHT = 15728880

    /** Forces the particle types to register. */
    fun init() {}
}
