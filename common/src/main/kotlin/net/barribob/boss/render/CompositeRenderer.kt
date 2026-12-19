package net.barribob.boss.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.world.entity.Entity

class CompositeRenderer<T : Entity>(vararg renderers: IRenderer<T>) : IRenderer<T> {
    var rendererList = renderers.toList()

    override fun render(entity: T, yaw: Float, partialTicks: Float, poseStack: PoseStack, collector: SubmitNodeCollector, light: Int) {
        rendererList.forEach { it.render(entity, yaw, partialTicks, poseStack, collector, light) }
    }
}
