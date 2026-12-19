package net.barribob.boss.render

import com.mojang.blaze3d.vertex.PoseStack
import net.barribob.boss.utils.ClientVanillaCopies
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.world.entity.Entity

class BillboardRenderer<T : Entity>(
    private val renderLayer: RenderType,
    private val scale: (T) -> Float,
) : IRenderer<T> {
    override fun render(entity: T, yaw: Float, partialTicks: Float, poseStack: PoseStack, collector: SubmitNodeCollector, light: Int) {
        val scale = scale(entity)
        poseStack.pushPose()
        poseStack.scale(scale, scale, scale)
        val camera = Minecraft.getInstance().gameRenderer.mainCamera()
        ClientVanillaCopies.renderBillboard(poseStack, collector, light, camera.rotation(), renderLayer)
        poseStack.popPose()
    }
}
