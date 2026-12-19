package net.barribob.boss.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.world.entity.Entity

/** Runs while an entity is submitted for rendering. Geometry goes through [SubmitNodeCollector]. */
interface IRenderer<T : Entity> {
    fun render(
        entity: T,
        yaw: Float,
        partialTicks: Float,
        poseStack: PoseStack,
        collector: SubmitNodeCollector,
        light: Int,
    )
}
