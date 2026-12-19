package net.barribob.boss.mob.mobs.obsidilith

import com.geckolib.cache.model.GeoBone
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.utils.ModColors
import net.minecraft.world.phys.Vec3
import org.joml.Vector4f

class ObsidilithBoneLight : IBoneLight<ObsidilithEntity> {
    private val defaultBoneColor = Vector4f(0.5f, 0.5f, 0.5f, 1f)

    override fun getLightForBone(entity: ObsidilithEntity, partialTicks: Float, bone: GeoBone, packedLight: Int): Int {
        return if (bone.name() == "middle_runes" && entity.currentAttack > 0) IBoneLight.fullbright else packedLight
    }

    override fun getColorForBone(entity: ObsidilithEntity, partialTicks: Float, bone: GeoBone, rgbaColor: Vector4f): Vector4f {
        if (bone.name() == "middle_runes") {
            return when (entity.currentAttack) {
                ObsidilithUtils.burstAttackStatus -> colorToVec4(ModColors.ORANGE)
                ObsidilithUtils.waveAttackStatus -> colorToVec4(ModColors.RED)
                ObsidilithUtils.spikeAttackStatus -> colorToVec4(ModColors.COMET_BLUE)
                ObsidilithUtils.anvilAttackStatus -> colorToVec4(ModColors.ENDER_PURPLE)
                ObsidilithUtils.pillarDefenseStatus -> colorToVec4(ModColors.WHITE)
                else -> defaultBoneColor
            }
        }
        return rgbaColor
    }

    private fun colorToVec4(color: Vec3): Vector4f = Vector4f(color.x.toFloat(), color.y.toFloat(), color.z.toFloat(), 1.0f)
}
