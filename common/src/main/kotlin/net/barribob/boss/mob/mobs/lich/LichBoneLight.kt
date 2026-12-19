package net.barribob.boss.mob.mobs.lich

import com.geckolib.cache.model.GeoBone
import net.barribob.boss.render.IBoneLight

class LichBoneLight : IBoneLight<LichEntity> {
    private val glowingBones = setOf("crown_crystals", "crystal", "leftEye", "rightEye")

    override fun getLightForBone(entity: LichEntity, partialTicks: Float, bone: GeoBone, packedLight: Int): Int {
        return if (bone.name() in glowingBones) IBoneLight.fullbright else packedLight
    }
}
