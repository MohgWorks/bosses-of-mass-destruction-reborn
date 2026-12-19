package net.barribob.boss.particle

import net.barribob.maelstrom.static_utilities.RandomUtils
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.world.phys.Vec3

/** What a running particle exposes to the builder's callbacks. Implemented by the client particle. */
interface IParticleState {
    fun getAge(): Int
    fun getPos(): Vec3
    val ageRatio: Float
}

/** Spawns particles on the client. Set by client init only, so the server never touches client classes. */
interface IParticleSpawner {
    fun spawn(builder: ClientParticleBuilder, pos: Vec3, vel: Vec3)

    companion object {
        @JvmStatic
        var impl: IParticleSpawner? = null
    }
}

class ClientParticleBuilder(val effect: ParticleOptions) {
    var getVel: ((IParticleState) -> Vec3)? = null
        private set
    var continuousPos: ((IParticleState) -> Vec3)? = null
        private set
    var color: ((Float) -> Vec3)? = null
        private set
    var brightness: ((Float) -> Int)? = null
        private set
    var scale: ((Float) -> Float)? = null
        private set
    var age: (() -> Int)? = null
        private set
    var colorVariation: Double? = null
        private set
    var getRotation: ((IParticleState) -> Float)? = null
        private set

    fun continuousRotation(rotation: (IParticleState) -> Float): ClientParticleBuilder {
        this.getRotation = rotation
        return this
    }

    fun continuousVelocity(velocity: (IParticleState) -> Vec3): ClientParticleBuilder {
        this.getVel = velocity
        return this
    }

    fun continuousPosition(positionProvider: (IParticleState) -> Vec3): ClientParticleBuilder {
        this.continuousPos = positionProvider
        return this
    }

    fun color(color: ((Float) -> Vec3)?): ClientParticleBuilder {
        this.color = color
        return this
    }

    fun color(color: Vec3): ClientParticleBuilder {
        this.color = { color }
        return this
    }

    fun rotation(rotation: Float): ClientParticleBuilder {
        this.getRotation = { rotation }
        return this
    }

    fun brightness(brightness: Int): ClientParticleBuilder {
        this.brightness = { brightness }
        return this
    }

    fun scale(scale: ((Float) -> Float)?): ClientParticleBuilder {
        this.scale = scale
        return this
    }

    fun scale(scale: Float): ClientParticleBuilder {
        this.scale = { scale }
        return this
    }

    fun age(age: (() -> Int)?): ClientParticleBuilder {
        this.age = age
        return this
    }

    fun age(age: Int): ClientParticleBuilder {
        this.age = { age }
        return this
    }

    fun age(min: Int, max: Int): ClientParticleBuilder {
        this.age = { RandomUtils.range(min, max) }
        return this
    }

    fun colorVariation(variation: Double): ClientParticleBuilder {
        this.colorVariation = variation
        return this
    }

    fun build(pos: Vec3, vel: Vec3 = Vec3.ZERO) {
        IParticleSpawner.impl?.spawn(this, pos, vel)
    }
}
