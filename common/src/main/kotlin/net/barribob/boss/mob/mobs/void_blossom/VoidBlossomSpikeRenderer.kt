package net.barribob.boss.mob.mobs.void_blossom

import net.minecraft.client.renderer.rendertype.RenderTypes
import net.barribob.boss.utils.VanillaCopies

import net.barribob.boss.utils.ClientVanillaCopies

import net.minecraft.client.renderer.SubmitNodeCollector

import net.barribob.boss.Mod
import net.barribob.boss.render.IRenderer
import net.barribob.boss.utils.ModColors
import net.minecraft.client.renderer.rendertype.RenderType
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.entity.LivingEntity
import net.minecraft.util.Mth
import com.mojang.math.Axis
import net.minecraft.world.phys.Vec3
import kotlin.math.*

class VoidBlossomSpikeRenderer : IRenderer<VoidBlossomEntity> {
    private val spikeTexture = Mod.identifier("textures/entity/void_blossom_spike.png")
    private val layer: RenderType = RenderTypes.entityCutout(spikeTexture)
    private val textureRatio = 22.0f / 64.0f

    override fun render(entity: VoidBlossomEntity, yaw: Float, partialTicks: Float, poseStack: PoseStack, collector: SubmitNodeCollector, light: Int) {
        for(kv in entity.clientSpikeHandler.getSpikes()) {
            renderBeam(
                entity,
                kv.value,
                partialTicks,
                ModColors.WHITE,
                poseStack,
                collector,
                layer
            )
        }
    }

    private fun renderBeam(actor: LivingEntity, spike: VoidBlossomClientSpikeHandler.Spike, tickDelta: Float, color: Vec3, matrixStack: PoseStack, collector: SubmitNodeCollector, layer: RenderType) {
        val numTextures = 8.0f
        val lifeRatio = 2.0f
        val textureProgress = max(0f, ((spike.age + tickDelta) * lifeRatio / spike.maxAge) - lifeRatio + 1)
        if(textureProgress >= 1) return

        val spikeHeight = spike.height
        val spikeWidth = textureRatio * spikeHeight * 0.5f
        val upProgress = (sin((min((spike.age + tickDelta) / (spike.maxAge * 0.4), 1.0)) * Math.PI * 0.5) - 1) * spikeHeight
        val texTransformer = textureMultiplier(1 / numTextures, floor(textureProgress * numTextures) / numTextures)
        matrixStack.pushPose()
        val offset = VanillaCopies.fromLerpedPosition(actor, 0.0, tickDelta).subtract(spike.pos)
        matrixStack.translate(-offset.x, upProgress - offset.y, -offset.z)
        val bottomPos = spike.offset
        val n = acos(bottomPos.y).toFloat()
        val o = atan2(bottomPos.z, bottomPos.x).toFloat()
        matrixStack.rotate(Axis.YP.rotationDegrees((1.5707964f - o) * 57.295776f))
        matrixStack.rotate(Axis.XP.rotationDegrees(n * 57.295776f))
        val q = 0.0F
        val red = (color.x * 255).toInt()
        val green = (color.y * 255).toInt()
        val blue = (color.z * 255).toInt()
        val af = kotlin.math.cos(q + 3.1415927f) * spikeWidth
        val ag = kotlin.math.sin(q + 3.1415927f) * spikeWidth
        val ah = kotlin.math.cos(q + 0.0f) * spikeWidth
        val ai = kotlin.math.sin(q + 0.0f) * spikeWidth
        val aj = kotlin.math.cos(q + 1.5707964f) * spikeWidth
        val ak = kotlin.math.sin(q + 1.5707964f) * spikeWidth
        val al = kotlin.math.cos(q + 4.712389f) * spikeWidth
        val am = kotlin.math.sin(q + 4.712389f) * spikeWidth
        val c0 = texTransformer(0.4999f)
        val c2 = texTransformer(0.0f)
        val c1 = texTransformer(1.0f)
        collector.submitCustomGeometry(matrixStack, layer) { pose, vc ->
        ClientVanillaCopies.beamVertex(vc, pose, af, spikeHeight, ag, red, green, blue, c0, 0.0f)
        ClientVanillaCopies.beamVertex(vc, pose, af, 0.0f, ag, red, green, blue, c0, 1.0f)
        ClientVanillaCopies.beamVertex(vc, pose, ah, 0.0f, ai, red, green, blue, c2, 1.0f)
        ClientVanillaCopies.beamVertex(vc, pose, ah, spikeHeight, ai, red, green, blue, c2, 0.0f)
        ClientVanillaCopies.beamVertex(vc, pose, aj, spikeHeight, ak, red, green, blue, c1, 0.0f)
        ClientVanillaCopies.beamVertex(vc, pose, aj, 0.0f, ak, red, green, blue, c1, 1.0f)
        ClientVanillaCopies.beamVertex(vc, pose, al, 0.0f, am, red, green, blue, c0, 1.0f)
        ClientVanillaCopies.beamVertex(vc, pose, al, spikeHeight, am, red, green, blue, c0, 0.0f)
        }
        matrixStack.popPose()
    }

    private fun textureMultiplier(multiplier: Float, adjustment: Float): (Float) -> Float = fun(texCoord): Float {
        return (texCoord * multiplier) + adjustment
    }
}