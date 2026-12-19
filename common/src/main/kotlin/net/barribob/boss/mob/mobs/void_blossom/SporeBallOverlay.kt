package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.projectile.SporeBallProjectile
import net.barribob.boss.render.IOverlayOverride
import net.minecraft.client.renderer.texture.OverlayTexture
import kotlin.math.pow

class SporeBallOverlay : IOverlayOverride<SporeBallProjectile> {
    override fun getOverlay(entity: SporeBallProjectile, partialTicks: Float): Int {
        val deathProgress: Float = if (!entity.impacted || entity.isRemoved) 0f
        else (entity.impactedTicks + partialTicks) / SporeBallProjectile.explosionDelay
        return OverlayTexture.pack(OverlayTexture.u(deathProgress.pow(2f)), OverlayTexture.v(false))
    }
}
