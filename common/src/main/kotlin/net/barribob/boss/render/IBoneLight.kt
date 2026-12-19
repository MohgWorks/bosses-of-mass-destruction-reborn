package net.barribob.boss.render

import com.geckolib.cache.model.GeoBone
import net.minecraft.world.entity.Entity
import org.joml.Vector4f

/** Per-bone light and tint. Called while the model's vertices are built, with the entity being drawn. */
interface IBoneLight<T : Entity> {
    fun getLightForBone(entity: T, partialTicks: Float, bone: GeoBone, packedLight: Int): Int
    fun getColorForBone(entity: T, partialTicks: Float, bone: GeoBone, rgbaColor: Vector4f): Vector4f = rgbaColor

    companion object {
        const val fullbright: Int = 15728880
    }
}
