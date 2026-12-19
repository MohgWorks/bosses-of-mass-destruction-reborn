package net.barribob.boss.mob.mobs.void_blossom

import com.geckolib.cache.model.GeoBone
import net.barribob.boss.render.IBoneLight
import net.barribob.maelstrom.static_utilities.MathUtils
import org.joml.Vector4f

class VoidBlossomBoneLight : IBoneLight<VoidBlossomEntity> {
    override fun getLightForBone(entity: VoidBlossomEntity, partialTicks: Float, bone: GeoBone, packedLight: Int): Int {
        val name = bone.name()
        return if (name.contains("Spike") || name.contains("Thorn") || name.contains("FlowerCenter")) IBoneLight.fullbright else packedLight
    }

    override fun getColorForBone(entity: VoidBlossomEntity, partialTicks: Float, bone: GeoBone, rgbaColor: Vector4f): Vector4f {
        val newColor = Vector4f(rgbaColor.x, rgbaColor.y, rgbaColor.z, rgbaColor.w)
        if (entity.isDeadOrDying) {
            val interceptedTime = MathUtils.ratioLerp(entity.deathTime.toFloat(), 0.5f, LightBlockRemover.deathMaxAge, partialTicks)
            newColor.mul(1f - interceptedTime * 0.5f)
        }
        return newColor
    }
}
