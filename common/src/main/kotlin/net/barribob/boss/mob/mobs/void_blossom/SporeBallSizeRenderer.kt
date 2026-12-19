package net.barribob.boss.mob.mobs.void_blossom

import com.mojang.blaze3d.vertex.PoseStack
import net.barribob.boss.projectile.SporeBallProjectile
import net.barribob.boss.render.IRenderer
import net.minecraft.client.renderer.SubmitNodeCollector
import kotlin.math.pow

class SporeBallSizeRenderer : IRenderer<SporeBallProjectile> {
    override fun render(entity: SporeBallProjectile, yaw: Float, partialTicks: Float, poseStack: PoseStack, collector: SubmitNodeCollector, light: Int) {
        val deathProgress: Float = if (!entity.impacted || entity.isRemoved) 0f
        else ((entity.impactedTicks + partialTicks) / SporeBallProjectile.explosionDelay) * 0.5f
        val scaled = deathProgress.pow(2f) + 1
        poseStack.scale(scaled, scaled, scaled)
    }
}
