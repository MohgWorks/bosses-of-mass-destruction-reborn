package net.barribob.boss.mob.mobs.void_blossom

import net.barribob.boss.render.IOverlayOverride
import net.minecraft.client.renderer.texture.OverlayTexture

class NoRedOnDeathOverlay : IOverlayOverride<VoidBlossomEntity> {
    override fun getOverlay(entity: VoidBlossomEntity, partialTicks: Float): Int =
        OverlayTexture.pack(OverlayTexture.u(0f), OverlayTexture.v(entity.hurtTime > 0 && !entity.isDeadOrDying))
}
