package net.barribob.boss.mob.mobs.gauntlet

import net.barribob.boss.render.IOverlayOverride
import net.minecraft.client.renderer.texture.OverlayTexture
import kotlin.math.sin

class GauntletOverlay : IOverlayOverride<GauntletEntity> {
    override fun getOverlay(entity: GauntletEntity, partialTicks: Float): Int {
        val deathProgress: Float = if (entity.deathTime == 0) 0f
        else (entity.deathTime + partialTicks) / ServerGauntletDeathHandler.deathAnimationTime
        val flash = sin(deathProgress.toDouble() * 50).toFloat() * 0.1f + deathProgress * 0.9f
        return OverlayTexture.pack(OverlayTexture.u(flash), OverlayTexture.v(entity.hurtTime > 0))
    }
}
