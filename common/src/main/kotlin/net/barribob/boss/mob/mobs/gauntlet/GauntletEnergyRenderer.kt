package net.barribob.boss.mob.mobs.gauntlet

import com.geckolib.renderer.base.RenderPassInfo
import net.barribob.boss.Mod
import net.barribob.boss.mob.utils.IGeoModelLayer
import net.barribob.boss.mob.utils.SimpleLivingGeoRenderer
import net.barribob.boss.render.IBoneLight
import net.minecraft.client.renderer.OrderedSubmitNodeCollector
import net.barribob.boss.render.BossLivingRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.ARGB
import net.minecraft.util.Mth
import org.joml.Vector3f

/** Red energy shield drawn over the Gauntlet. */
class GauntletEnergyRenderer : IGeoModelLayer<GauntletEntity, BossLivingRenderState> {
    private val armorTexture = Mod.identifier("textures/entity/obsidilith_armor.png")
    private val scale = Vector3f(1.1f, 1.05f, 1.1f)

    override fun submit(
        entity: GauntletEntity,
        partialTicks: Float,
        renderer: SimpleLivingGeoRenderer<GauntletEntity, BossLivingRenderState>,
        renderPassInfo: RenderPassInfo<BossLivingRenderState>,
        collector: OrderedSubmitNodeCollector,
    ) {
        val renderAlpha = entity.energyShieldHandler.getRenderAlpha()
        if (renderAlpha == 0f) return
        val renderAge: Float = entity.tickCount + partialTicks
        val textureOffset = renderAge * 0.01f
        val lerpedAlpha = Mth.lerp(partialTicks, renderAlpha - 0.1f, renderAlpha)
        val color = ARGB.colorFromFloat(lerpedAlpha, 0.8f * lerpedAlpha, 0.2f * lerpedAlpha, 0.2f * lerpedAlpha)
        renderer.submitModel(
            renderPassInfo, collector, RenderTypes.energySwirl(armorTexture, textureOffset, textureOffset),
            IBoneLight.fullbright, OverlayTexture.NO_OVERLAY, color, scale, useBoneLight = false,
        )
    }
}
