package net.barribob.boss.particle

import net.barribob.boss.mob.mobs.obsidilith.BurstAction
import net.barribob.boss.mob.mobs.obsidilith.PillarAction
import net.barribob.boss.mob.mobs.obsidilith.WaveAction
import net.barribob.boss.mob.mobs.void_blossom.SpikeAction.Companion.indicatorDelay
import net.barribob.boss.mob.mobs.void_blossom.SpikeWaveAction
import net.barribob.boss.projectile.SporeBallProjectile
import net.barribob.boss.utils.ModColors
import net.barribob.maelstrom.static_utilities.MathUtils
import net.barribob.maelstrom.static_utilities.RandomUtils
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.world.phys.Vec3
import kotlin.math.sin

/** Client-only particle providers. Each loader passes its own registrar. */
object ClientParticles {
    fun interface Registrar {
        fun register(type: SimpleParticleType, factory: (SpriteSet) -> ParticleProvider<SimpleParticleType>)
    }

    fun register(particleFactory: Registrar) {

        particleFactory.register(Particles.DISAPPEARING_SWIRL) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD)
            }
        }

        particleFactory.register(Particles.SOUL_FLAME) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD)
                particle.setColorOverride { ModColors.COMET_BLUE }
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle
            }
        }

        particleFactory.register(Particles.LICH_MAGIC_CIRCLE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, 40, ParticleGeometry.BILLBOARD)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.scale(4f)
                particle
            }
        }

        particleFactory.register(Particles.OBSIDILITH_BURST) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, RandomUtils.range(7, 15), ParticleGeometry.BILLBOARD)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.scale(4f)
                particle.setColorOverride { age -> MathUtils.lerpVec(age, ModColors.ORANGE, ModColors.RUNIC_BROWN) }
                particle
            }
        }

        particleFactory.register(Particles.ENCHANT) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle =
                    SimpleParticle(context, RandomUtils.range(30, 50), ParticleGeometry.BILLBOARD, false)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (sin(it.toDouble() * Math.PI) + 1f).toFloat() * 0.1f }
                particle
            }
        }

        particleFactory.register(Particles.OBSIDILITH_BURST_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(
                    context,
                    BurstAction.burstDelay + RandomUtils.range(-1, 2),
                    ParticleGeometry.FLAT
                )
                particle.setColorOverride { ModColors.ORANGE }
                particle.setColorVariation(0.3)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 + it) * 0.25f }
                particle
            }
        }

        particleFactory.register(Particles.OBSIDILITH_WAVE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, RandomUtils.range(7, 15), ParticleGeometry.BILLBOARD)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.scale(4f)
                particle.setColorVariation(0.25)
                particle.setColorOverride { age -> MathUtils.lerpVec(age, ModColors.RED, ModColors.DARK_RED) }
                particle
            }
        }

        particleFactory.register(Particles.OBSIDILITH_WAVE_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(
                    context,
                    WaveAction.waveDelay + RandomUtils.range(-1, 2),
                    ParticleGeometry.FLAT
                )
                particle.setColorOverride { ModColors.RED }
                particle.setColorVariation(0.3)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 + it) * 0.25f }
                particle
            }
        }

        particleFactory.register(Particles.DOWNSPARKLE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD)
            }
        }

        particleFactory.register(Particles.OBSIDILITH_SPIKE_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(
                    context,
                    WaveAction.waveDelay + RandomUtils.range(-1, 2),
                    ParticleGeometry.FLAT
                )
                particle.setColorOverride { ModColors.COMET_BLUE }
                particle.setColorVariation(0.3)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 + it) * 0.25f }
                particle
            }
        }

        particleFactory.register(Particles.OBSIDILITH_SPIKE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD)
                particle.setColorOverride { age -> MathUtils.lerpVec(age, ModColors.WHITE, ModColors.COMET_BLUE) }
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setColorVariation(0.25)
                particle
            }
        }

        particleFactory.register(Particles.PILLAR_RUNE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(context, 10, ParticleGeometry.BILLBOARD, false)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (sin(it.toDouble() * Math.PI) + 1f).toFloat() * 0.1f }
                particle.setColorOverride { age -> MathUtils.lerpVec(age, ModColors.WHITE, ModColors.ENDER_PURPLE) }
                particle.setColorVariation(0.2)
                particle
            }
        }

        particleFactory.register(Particles.PILLAR_SPAWN_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, PillarAction.pillarDelay, ParticleGeometry.BILLBOARD)
                particle.setColorOverride { ModColors.ENDER_PURPLE }
                particle.scale(2.0f)
                particle.setColorVariation(0.25)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle
            }
        }

        particleFactory.register(Particles.PILLAR_SPAWN_INDICATOR_2) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(context, PillarAction.pillarDelay, ParticleGeometry.BILLBOARD, false)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (sin(it.toDouble() * Math.PI) + 1f).toFloat() * 0.1f }
                particle.setColorOverride { age -> MathUtils.lerpVec(age, ModColors.WHITE, ModColors.ENDER_PURPLE) }
                particle.setColorVariation(0.2)
                particle
            }
        }

        particleFactory.register(Particles.OBSIDILITH_ANVIL_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(
                    context,
                    RandomUtils.range(25, 27),
                    ParticleGeometry.FLAT
                )
                particle.setColorOverride { ModColors.ENDER_PURPLE }
                particle.setColorVariation(0.3)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 + it) * 0.25f }
                particle
            }
        }

        particleFactory.register(Particles.SPARKLES) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD)
            }
        }

        particleFactory.register(Particles.GAUNTLET_REVIVE_SPARKLES) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD)
                particle.setColorOverride { ModColors.LASER_RED }
                particle.setColorVariation(0.25)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle
            }
        }

        particleFactory.register(Particles.EYE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(60, 70), ParticleGeometry.BILLBOARD)
            }
        }

        particleFactory.register(Particles.LINE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(20, 30), ParticleGeometry.BILLBOARD)
            }
        }

        particleFactory.register(Particles.ROD) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(8, 10), ParticleGeometry.BILLBOARD)
            }
        }

        particleFactory.register(Particles.HORIZONTAL_ROD) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(8, 10), ParticleGeometry.FLAT)
            }
        }

        particleFactory.register(Particles.VOID_BLOSSOM_SPIKE_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(
                    context,
                    indicatorDelay + RandomUtils.range(-1, 2),
                    ParticleGeometry.FLAT
                )
                particle.setColorOverride { ModColors.ENDER_PURPLE }
                particle.setColorVariation(0.2)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 + it) * 0.25f }
                particle
            }
        }

        particleFactory.register(Particles.VOID_BLOSSOM_SPIKE_WAVE_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(
                    context,
                    SpikeWaveAction.indicatorDelay + RandomUtils.range(-1, 2),
                    ParticleGeometry.FLAT
                )
                particle.setColorOverride { ModColors.ENDER_PURPLE }
                particle.setColorVariation(0.2)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 + it) * 0.25f }
                particle
            }
        }

        particleFactory.register(Particles.PETAL) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD, false)
            }
        }

        particleFactory.register(Particles.POLLEN) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { c ->
                val particle = SimpleParticle(c, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD, false)
                particle.setColorOverride { Vec3(1.0, 0.9, 0.4) }
                particle.setColorVariation(0.15)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { 0.05f * (1 - it * 0.25f) }
                val randomRot = RandomUtils.range(0, 360)
                val angularMomentum = RandomUtils.randSign() * 4f
                particle.setRotationOverride { randomRot + it.getAge() * angularMomentum }
                particle
            }
        }

        particleFactory.register(Particles.SPORE) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                val particle = SimpleParticle(it, RandomUtils.range(7, 15), ParticleGeometry.BILLBOARD)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.scale(4f)
                particle.setColorOverride { age -> MathUtils.lerpVec(age, ModColors.GREEN, ModColors.DARK_GREEN) }
                particle.setColorVariation(0.25)
                particle
            }
        }

        particleFactory.register(Particles.SPORE_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(
                    context,
                    SporeBallProjectile.explosionDelay + RandomUtils.range(-1, 2),
                    ParticleGeometry.FLAT
                )
                particle.setColorOverride { ModColors.GREEN }
                particle.setColorVariation(0.35)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 + it) * 0.25f }
                particle
            }
        }

        particleFactory.register(Particles.FLUFF) { provider: SpriteSet ->
            SimpleParticleFactory(provider) {
                SimpleParticle(it, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD)
            }
        }

        particleFactory.register(Particles.EARTHDIVE_INDICATOR) { provider: SpriteSet ->
            SimpleParticleFactory(provider) { context ->
                val particle = SimpleParticle(context, RandomUtils.range(15, 20), ParticleGeometry.BILLBOARD, doCollision = false)
                particle.setColorOverride { ModColors.RUNIC_BROWN }
                particle.setColorVariation(0.25)
                particle.setBrightnessOverride { Particles.FULL_BRIGHT }
                particle.setScaleOverride { (1 - (it * 0.25f)) * 0.35f }
                particle
            }
        }
    }
}
