package net.barribob.boss.particle

import net.barribob.maelstrom.static_utilities.RandomUtils
import net.barribob.maelstrom.static_utilities.VecUtils
import net.barribob.maelstrom.static_utilities.coerceAtLeast
import net.barribob.maelstrom.static_utilities.coerceAtMost
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.client.particle.SpriteSet
import net.minecraft.client.renderer.state.level.QuadParticleRenderState
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3

class SimpleParticle(
    level: ClientLevel,
    pos: Vec3,
    vel: Vec3,
    private val sprites: SpriteSet,
    particleAge: Int,
    private val particleGeometry: ParticleGeometry,
    private val cycleSprites: Boolean = true,
    doCollision: Boolean = true
) : SingleQuadParticle(level, pos.x, pos.y, pos.z, sprites.first()), IParticleState {

    private var brightnessOverride: ((Float) -> Int)? = null
    private var colorOverride: ((Float) -> Vec3)? = null
    private var scaleOverride: ((Float) -> Float)? = null
    private var colorVariation: Vec3 = Vec3.ZERO
    private var velocityOverride: ((IParticleState) -> Vec3)? = null
    private var positionOverride: ((IParticleState) -> Vec3)? = null
    private var rotationOverride: ((IParticleState) -> Float)? = null

    private var rotation = 0f
    private var prevRotation = 0f
    override var ageRatio = 1f
        private set

    override fun getLayer(): Layer = Layer.OPAQUE

    override fun getPos(): Vec3 = Vec3(x, y, z)

    override fun getAge(): Int = age

    fun setMaxAge(maxAge: Int) {
        lifetime = maxAge
    }

    override fun tick() {
        super.tick()
        if (isAlive) {
            if (cycleSprites) setSpriteFromAge(sprites)
            ageRatio = age / lifetime.toFloat()
            setColorFromOverride(colorOverride, ageRatio)
            setScaleFromOverride(scaleOverride, ageRatio)
            setVelocityFromOverride(velocityOverride)
            setPositionFromOverride(positionOverride)
            setRotationFromOverride(rotationOverride)
        }
    }

    private fun setRotationFromOverride(rotationOverride: ((IParticleState) -> Float)?) {
        if (rotationOverride != null) {
            val rot = rotationOverride(this)
            prevRotation = rotation
            rotation = rot
        }
    }

    private fun setVelocityFromOverride(velocityOverride: ((IParticleState) -> Vec3)?) {
        if (velocityOverride != null) {
            val velocity = velocityOverride(this)
            xd = velocity.x
            yd = velocity.y
            zd = velocity.z
        }
    }

    private fun setPositionFromOverride(positionOverride: ((IParticleState) -> Vec3)?) {
        if (positionOverride != null) {
            val pos = positionOverride(this)
            setPos(pos.x, pos.y, pos.z)
        }
    }

    private fun setScaleFromOverride(scaleOverride: ((Float) -> Float)?, ageRatio: Float) {
        if (scaleOverride != null) {
            quadSize = scaleOverride(ageRatio)
            setSize(0.2f * quadSize, 0.2f * quadSize)
        }
    }

    private fun setColorFromOverride(colorOverride: ((Float) -> Vec3)?, ageRatio: Float) {
        if (colorOverride != null) {
            val color = colorOverride(ageRatio)
            val variedColor = color.add(colorVariation).coerceAtLeast(Vec3.ZERO).coerceAtMost(VecUtils.unit)
            setColor(variedColor.x.toFloat(), variedColor.y.toFloat(), variedColor.z.toFloat())
        }
    }

    fun setBrightnessOverride(override: ((Float) -> Int)?) {
        brightnessOverride = override
    }

    fun setColorOverride(override: ((Float) -> Vec3)?) {
        colorOverride = override
        setColorFromOverride(override, 0f)
    }

    fun setScaleOverride(override: ((Float) -> Float)?) {
        scaleOverride = override
        setScaleFromOverride(override, 0f)
    }

    fun setColorVariation(variation: Double) {
        colorVariation = RandomUtils.randVec().scale(variation)
        setColorFromOverride(colorOverride, 0f)
    }

    fun setVelocityOverride(override: ((IParticleState) -> Vec3)?) {
        velocityOverride = override
    }

    fun setPositionOverride(override: ((IParticleState) -> Vec3)?) {
        positionOverride = override
    }

    fun setRotationOverride(override: ((IParticleState) -> Float)?) {
        rotationOverride = override
        rotationOverride?.let {
            rotation = it(this)
            prevRotation = it(this)
        }
    }

    override fun getLightCoords(a: Float): Int =
        brightnessOverride?.invoke(ageRatio) ?: super.getLightCoords(a)

    override fun extract(particleTypeRenderState: QuadParticleRenderState, camera: Camera, partialTickTime: Float) {
        val quaternion = particleGeometry.rotation(camera, partialTickTime, Mth.lerp(partialTickTime, prevRotation, rotation))
        extractRotatedQuad(particleTypeRenderState, camera, quaternion, partialTickTime)
    }

    init {
        this.lifetime = particleAge
        if (cycleSprites) setSpriteFromAge(sprites) else setSprite(sprites.get(random))
        xd = vel.x
        yd = vel.y
        zd = vel.z
        hasPhysics = doCollision
    }
}
