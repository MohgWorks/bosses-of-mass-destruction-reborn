package net.barribob.boss.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.Vec3

data class ParticleContext(val spriteProvider: SpriteSet, val world: ClientLevel, val pos: Vec3, val vel: Vec3)

class SimpleParticleFactory(
    private val spriteProvider: SpriteSet,
    private val particleFactory: (ParticleContext) -> Particle
) : ParticleProvider<SimpleParticleType> {
    override fun createParticle(
        options: SimpleParticleType,
        level: ClientLevel,
        x: Double, y: Double, z: Double,
        xAux: Double, yAux: Double, zAux: Double,
        random: RandomSource
    ): Particle = particleFactory(ParticleContext(spriteProvider, level, Vec3(x, y, z), Vec3(xAux, yAux, zAux)))
}

fun SimpleParticle(
    context: ParticleContext,
    particleAge: Int,
    particleGeometry: ParticleGeometry,
    cycleSprites: Boolean = true,
    doCollision: Boolean = true
) = SimpleParticle(context.world, context.pos, context.vel, context.spriteProvider, particleAge, particleGeometry, cycleSprites, doCollision)

/** Client side of [ClientParticleBuilder]. */
object ClientParticleSpawner : IParticleSpawner {
    override fun spawn(builder: ClientParticleBuilder, pos: Vec3, vel: Vec3) {
        val client = net.minecraft.client.Minecraft.getInstance()
        if (client.level == null) return
        val particle = client.particleEngine.createParticle(builder.effect, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z) ?: return

        builder.scale?.let { particle.scale(it(0f)) }
        builder.age?.let { particle.lifetime = it() }

        if (particle is SimpleParticle) {
            builder.color?.let {
                val clr = it(0f)
                particle.setColor(clr.x.toFloat(), clr.y.toFloat(), clr.z.toFloat())
            }
            builder.brightness?.let { particle.setBrightnessOverride(it) }
            builder.color?.let { particle.setColorOverride(it) }
            builder.scale?.let { particle.setScaleOverride(it) }
            builder.getVel?.let { particle.setVelocityOverride(it) }
            builder.continuousPos?.let { particle.setPositionOverride(it) }
            builder.colorVariation?.let { particle.setColorVariation(it) }
            builder.getRotation?.let { particle.setRotationOverride(it) }
        }
    }
}
