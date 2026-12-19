package net.barribob.boss.projectile

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.barribob.boss.render.IRenderer
import net.barribob.boss.utils.ClientVanillaCopies
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.rendertype.RenderType

class PetalBladeRenderer(private val renderLayer: RenderType) : IRenderer<PetalBladeProjectile> {
    override fun render(entity: PetalBladeProjectile, yaw: Float, partialTicks: Float, poseStack: PoseStack, collector: SubmitNodeCollector, light: Int) {
        val scale = 0.5f
        poseStack.pushPose()
        poseStack.scale(scale, scale, scale)
        val camera = Minecraft.getInstance().gameRenderer.mainCamera()
        ClientVanillaCopies.renderBillboard(
            poseStack, collector, light, camera.rotation(), renderLayer,
            Axis.ZP.rotationDegrees(-entity.entityData.get(PetalBladeProjectile.renderRotation)),
        )
        poseStack.popPose()
    }
}
