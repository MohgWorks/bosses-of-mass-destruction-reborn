package net.barribob.boss.particle

import net.minecraft.client.Camera
import org.joml.Quaternionf

/** How a [SimpleParticle] quad faces. Replaces the old per-vertex geometry builders. */
fun interface ParticleGeometry {
    fun rotation(camera: Camera, partialTick: Float, rotationDegrees: Float): Quaternionf

    companion object {
        /** Faces the camera, spun around the view axis by the particle rotation. */
        val BILLBOARD = ParticleGeometry { camera, _, rotation ->
            Quaternionf(camera.rotation()).rotateZ(Math.toRadians(rotation.toDouble()).toFloat())
        }

        /** Lies flat on the ground, spun around the Y axis. Matches the original flat quad corners and UVs. */
        private val FLAT_BASE = Quaternionf(0f, 0.70710677f, 0.70710677f, 0f)
        val FLAT = ParticleGeometry { _, _, rotation ->
            Quaternionf().rotateY(Math.toRadians(rotation.toDouble()).toFloat()).mul(FLAT_BASE)
        }
    }
}
