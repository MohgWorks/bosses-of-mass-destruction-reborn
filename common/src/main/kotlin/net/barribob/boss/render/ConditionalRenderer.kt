package net.barribob.boss.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.world.entity.Entity
import java.util.function.Predicate

class ConditionalRenderer<T : Entity>(private val predicate: Predicate<T>, private val renderer: IRenderer<T>) : IRenderer<T> {
    override fun render(entity: T, yaw: Float, partialTicks: Float, poseStack: PoseStack, collector: SubmitNodeCollector, light: Int) {
        if (predicate.test(entity)) {
            renderer.render(entity, yaw, partialTicks, poseStack, collector, light)
        }
    }
}
