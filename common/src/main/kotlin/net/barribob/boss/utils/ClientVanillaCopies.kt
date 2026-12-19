package net.barribob.boss.utils

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.barribob.maelstrom.static_utilities.MathUtils
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.LightLayer
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import kotlin.math.acos
import kotlin.math.atan2

/** Client-only copies of vanilla rendering code, adapted to the 26.x submit pipeline. */
object ClientVanillaCopies {

    /** DragonFireballRenderer.submit */
    fun renderBillboard(
        poseStack: PoseStack,
        collector: SubmitNodeCollector,
        light: Int,
        cameraOrientation: Quaternionf,
        layer: RenderType,
        rotation: Quaternionf = Quaternionf(),
    ) {
        poseStack.pushPose()
        poseStack.rotate(cameraOrientation)
        poseStack.rotate(Axis.YP.rotationDegrees(180.0f))
        poseStack.rotate(rotation)
        collector.submitCustomGeometry(poseStack, layer) { pose, buffer ->
            billboardVertex(buffer, pose, light, 0.0f, 0, 0, 1)
            billboardVertex(buffer, pose, light, 1.0f, 0, 1, 1)
            billboardVertex(buffer, pose, light, 1.0f, 1, 1, 0)
            billboardVertex(buffer, pose, light, 0.0f, 1, 0, 0)
        }
        poseStack.popPose()
    }

    private fun billboardVertex(buffer: VertexConsumer, pose: PoseStack.Pose, light: Int, x: Float, y: Int, u: Int, v: Int) {
        buffer.addVertex(pose, x - 0.5f, y.toFloat() - 0.25f, 0.0f)
            .setColor(255, 255, 255, 255)
            .setUv(u.toFloat(), v.toFloat())
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(pose, 0.0f, 1.0f, 0.0f)
    }

    /** EntityRenderer.getBlockLightLevel */
    fun getBlockLight(entity: Entity, blockPos: BlockPos): Int {
        return if (entity.isOnFire) 15 else entity.level().getBrightness(LightLayer.BLOCK, blockPos)
    }

    /** GuardianRenderer beam, adapted. Positions are relative to the actor's render origin. */
    fun renderBeam(
        actor: LivingEntity,
        target: Vec3,
        prevTarget: Vec3,
        tickDelta: Float,
        color: Vec3,
        poseStack: PoseStack,
        collector: SubmitNodeCollector,
        layer: RenderType,
    ) {
        val j: Float = actor.level().gameTime.toFloat() + tickDelta
        val k = j % 1.0f
        val l: Float = actor.eyeHeight
        poseStack.pushPose()
        poseStack.translate(0.0, l.toDouble(), 0.0)
        val vec3d: Vec3 = MathUtils.lerpVec(tickDelta, prevTarget, target)
        val vec3d2: Vec3 = VanillaCopies.fromLerpedPosition(actor, l.toDouble(), tickDelta)
        var vec3d3 = vec3d.subtract(vec3d2)
        val m = vec3d3.length().toFloat()
        vec3d3 = vec3d3.normalize()
        val n = acos(vec3d3.y).toFloat()
        val o = atan2(vec3d3.z, vec3d3.x).toFloat()
        poseStack.rotate(Axis.YP.rotationDegrees((1.5707964f - o) * 57.295776f))
        poseStack.rotate(Axis.XP.rotationDegrees(n * 57.295776f))
        val q = j * 0.05f * -1.5f
        val red = (color.x * 255).toInt()
        val green = (color.y * 255).toInt()
        val blue = (color.z * 255).toInt()
        val x = kotlin.math.cos(q + 2.3561945f) * 0.282f
        val y = kotlin.math.sin(q + 2.3561945f) * 0.282f
        val z = kotlin.math.cos(q + 0.7853982f) * 0.282f
        val aa = kotlin.math.sin(q + 0.7853982f) * 0.282f
        val ab = kotlin.math.cos(q + 3.926991f) * 0.282f
        val ac = kotlin.math.sin(q + 3.926991f) * 0.282f
        val ad = kotlin.math.cos(q + 5.4977875f) * 0.282f
        val ae = kotlin.math.sin(q + 5.4977875f) * 0.282f
        val af = kotlin.math.cos(q + 3.1415927f) * 0.2f
        val ag = kotlin.math.sin(q + 3.1415927f) * 0.2f
        val ah = kotlin.math.cos(q + 0.0f) * 0.2f
        val ai = kotlin.math.sin(q + 0.0f) * 0.2f
        val aj = kotlin.math.cos(q + 1.5707964f) * 0.2f
        val ak = kotlin.math.sin(q + 1.5707964f) * 0.2f
        val al = kotlin.math.cos(q + 4.712389f) * 0.2f
        val am = kotlin.math.sin(q + 4.712389f) * 0.2f
        val aq = -1.0f - k // reversed laser direction
        val ar = m * 2.5f + aq
        val vBase = if (actor.tickCount % 2 == 0) 0.5f else 0.0f
        collector.submitCustomGeometry(poseStack, layer) { pose, vc ->
            beamVertex(vc, pose, af, m, ag, red, green, blue, 0.4999f, ar)
            beamVertex(vc, pose, af, 0.0f, ag, red, green, blue, 0.4999f, aq)
            beamVertex(vc, pose, ah, 0.0f, ai, red, green, blue, 0.0f, aq)
            beamVertex(vc, pose, ah, m, ai, red, green, blue, 0.0f, ar)
            beamVertex(vc, pose, aj, m, ak, red, green, blue, 0.4999f, ar)
            beamVertex(vc, pose, aj, 0.0f, ak, red, green, blue, 0.4999f, aq)
            beamVertex(vc, pose, al, 0.0f, am, red, green, blue, 0.0f, aq)
            beamVertex(vc, pose, al, m, am, red, green, blue, 0.0f, ar)
            beamVertex(vc, pose, x, m, y, red, green, blue, 0.5f, vBase + 0.5f)
            beamVertex(vc, pose, z, m, aa, red, green, blue, 1.0f, vBase + 0.5f)
            beamVertex(vc, pose, ad, m, ae, red, green, blue, 1.0f, vBase)
            beamVertex(vc, pose, ab, m, ac, red, green, blue, 0.5f, vBase)
        }
        poseStack.popPose()
    }

    fun beamVertex(
        vc: VertexConsumer, pose: PoseStack.Pose, x: Float, y: Float, z: Float,
        r: Int, g: Int, b: Int, u: Float, v: Float,
    ) {
        vc.addVertex(pose, x, y, z)
            .setColor(r, g, b, 255)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(pose, 0.0f, 0.0f, -1.0f)
    }
}
