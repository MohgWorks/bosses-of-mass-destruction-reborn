package net.barribob.boss.mob.mobs.obsidilith

import com.geckolib.renderer.base.RenderPassInfo
import net.barribob.boss.Mod
import net.barribob.boss.mob.utils.IGeoModelLayer
import net.barribob.boss.mob.utils.SimpleLivingGeoRenderer
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.utils.ModColors
import net.barribob.maelstrom.static_utilities.VecUtils
import net.minecraft.client.renderer.OrderedSubmitNodeCollector
import net.barribob.boss.render.BossLivingRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.ARGB
import org.joml.Vector3f
import kotlin.random.Random

/** Shield shell drawn over the Obsidilith while it is shielded. */
class ObsidilithArmorRenderer : IGeoModelLayer<ObsidilithEntity, BossLivingRenderState> {
    private val armorTexture = Mod.identifier("textures/entity/obsidilith_armor.png")
    private val scale = Vector3f(1.08f, 1.05f, 1.08f)

    override fun submit(
        entity: ObsidilithEntity,
        partialTicks: Float,
        renderer: SimpleLivingGeoRenderer<ObsidilithEntity, BossLivingRenderState>,
        renderPassInfo: RenderPassInfo<BossLivingRenderState>,
        collector: OrderedSubmitNodeCollector,
    ) {
        if (!entity.isShielded()) return
        val renderAge: Float = entity.tickCount + partialTicks
        val textureOffset = renderAge * Random.nextFloat()
        val color = when (entity.currentAttack) {
            ObsidilithUtils.burstAttackStatus -> ModColors.ORANGE
            ObsidilithUtils.waveAttackStatus -> ModColors.RED
            ObsidilithUtils.spikeAttackStatus -> ModColors.COMET_BLUE
            ObsidilithUtils.anvilAttackStatus -> ModColors.ENDER_PURPLE
            ObsidilithUtils.pillarDefenseStatus -> ModColors.WHITE
            else -> ModColors.WHITE
        }.add(VecUtils.unit).normalize().scale(0.6)
        val c = ARGB.colorFromFloat(1.0f, color.x.toFloat(), color.y.toFloat(), color.z.toFloat())
        renderer.submitModel(
            renderPassInfo, collector, RenderTypes.energySwirl(armorTexture, textureOffset, textureOffset),
            IBoneLight.fullbright, OverlayTexture.NO_OVERLAY, c, scale, useBoneLight = false,
        )
    }
}
