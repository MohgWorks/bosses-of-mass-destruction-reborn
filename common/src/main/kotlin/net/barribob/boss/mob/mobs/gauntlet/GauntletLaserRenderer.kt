package net.barribob.boss.mob.mobs.gauntlet

import com.mojang.blaze3d.vertex.PoseStack
import net.barribob.boss.Mod
import net.barribob.boss.render.IRenderer
import net.barribob.boss.utils.ClientVanillaCopies
import net.barribob.boss.utils.ModColors
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes

class GauntletLaserRenderer : IRenderer<GauntletEntity> {
    private val laserTexture = Mod.identifier("textures/entity/gauntlet_beam.png")
    private val layer: RenderType = RenderTypes.entityCutout(laserTexture)

    override fun render(entity: GauntletEntity, yaw: Float, partialTicks: Float, poseStack: PoseStack, collector: SubmitNodeCollector, light: Int) {
        if (entity.laserHandler.shouldRenderLaser()) {
            val beamPos = entity.laserHandler.getLaserRenderPos()
            ClientVanillaCopies.renderBeam(entity, beamPos.first, beamPos.second, partialTicks, ModColors.LASER_RED, poseStack, collector, layer)
        }
    }
}
