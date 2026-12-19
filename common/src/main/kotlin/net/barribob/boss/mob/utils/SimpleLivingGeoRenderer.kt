package net.barribob.boss.mob.utils

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.cache.model.GeoBone
import com.geckolib.cache.model.cuboid.CuboidGeoBone
import com.geckolib.model.GeoModel
import com.geckolib.renderer.GeoEntityRenderer
import com.geckolib.renderer.base.BoneSnapshots
import com.geckolib.renderer.base.GeoRenderState
import com.geckolib.renderer.base.RenderPassInfo
import com.geckolib.util.RenderUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.barribob.boss.render.BossEntityRenderState
import net.barribob.boss.render.BossLivingRenderState
import net.barribob.boss.render.HasEntity
import net.barribob.boss.render.IBoneLight
import net.barribob.boss.render.IOverlayOverride
import net.barribob.boss.render.IRenderLight
import net.barribob.boss.render.IRenderer
import net.barribob.boss.render.boundEntity
import net.barribob.boss.render.boundPartialTick
import net.minecraft.client.renderer.OrderedSubmitNodeCollector
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.core.BlockPos
import net.minecraft.util.ARGB
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import org.joml.Vector3f
import org.joml.Vector4f

/** An extra pass over the same posed model, such as an energy shield. */
fun interface IGeoModelLayer<T, R> where T : GeoAnimatable, T : Entity, R : EntityRenderState, R : GeoRenderState, R : HasEntity {
    fun submit(entity: T, partialTicks: Float, renderer: SimpleLivingGeoRenderer<T, R>, renderPassInfo: RenderPassInfo<R>, collector: OrderedSubmitNodeCollector)
}

/**
 * GeckoLib 5 renderer for the bosses. [R] is the render state type: it carries the entity into the deferred
 * geometry stage so bone lights, overlays, code animations and model layers can read it.
 */
class SimpleLivingGeoRenderer<T, R>(
    context: EntityRendererProvider.Context,
    modelProvider: GeoModel<T>,
    private val stateFactory: () -> R,
    private val brightness: IRenderLight<T>? = null,
    private val iBoneLight: IBoneLight<T>? = null,
    private val renderer: IRenderer<T>? = null,
    private val modelLayers: List<IGeoModelLayer<T, R>> = listOf(),
    private val overlayOverride: IOverlayOverride<T>? = null,
    private val deathRotation: Boolean = true,
) : GeoEntityRenderer<T, R>(context, modelProvider) where T : GeoAnimatable, T : Entity, R : EntityRenderState, R : GeoRenderState, R : HasEntity {

    override fun createRenderState(animatable: T, relatedObject: Void?): R = stateFactory()

    override fun extractRenderState(entity: T, entityRenderState: R, partialTick: Float) {
        entityRenderState.entity = entity
        entityRenderState.bossPartialTick = partialTick
        super.extractRenderState(entity, entityRenderState, partialTick)
    }

    override fun getBlockLightLevel(entity: T, blockPos: BlockPos): Int {
        return brightness?.getBlockLight(entity, blockPos) ?: super.getBlockLightLevel(entity, blockPos)
    }

    override fun getPackedOverlay(animatable: T, relatedObject: Void?, u: Float, partialTick: Float): Int {
        return overlayOverride?.getOverlay(animatable, partialTick) ?: super.getPackedOverlay(animatable, relatedObject, u, partialTick)
    }

    override fun getDeathMaxRotation(renderState: GeoRenderState): Float = if (deathRotation) 90f else 0f

    override fun getRenderType(renderState: R, texture: net.minecraft.resources.Identifier): RenderType? {
        val bossModel = geoModel as? net.barribob.boss.mob.GeoModel<T>
        if (bossModel != null && !renderState.isInvisible) return bossModel.renderLayer(texture)
        return super.getRenderType(renderState, texture)
    }

    override fun adjustModelBonesForRender(renderPassInfo: RenderPassInfo<R>, snapshots: BoneSnapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots)
        val state = renderPassInfo.renderState()
        val entity = state.boundEntity<T>() ?: return
        (geoModel as? net.barribob.boss.mob.GeoModel<T>)?.codeAnimations?.animate(entity, state.boundPartialTick(), snapshots)
    }

    override fun submit(renderState: R, poseStack: PoseStack, renderTasks: SubmitNodeCollector, cameraState: CameraRenderState) {
        val entity = renderState.boundEntity<T>()
        if (entity != null && renderer != null) {
            renderer.render(entity, entity.yRot, renderState.boundPartialTick(), poseStack, renderTasks, renderState.lightCoords)
        }
        super.submit(renderState, poseStack, renderTasks, cameraState)
    }

    override fun submitRenderTasks(renderPassInfo: RenderPassInfo<R>, renderTasks: OrderedSubmitNodeCollector, renderType: RenderType?) {
        val entity = renderPassInfo.renderState().boundEntity<T>()
        if (renderType == null || entity == null || renderPassInfo.model().isMissingno) {
            super.submitRenderTasks(renderPassInfo, renderTasks, renderType)
            return
        }
        submitModel(
            renderPassInfo, renderTasks, renderType,
            renderPassInfo.packedLight(), renderPassInfo.packedOverlay(), renderPassInfo.renderColor(),
            cubeScale = null, useBoneLight = true,
        )
        val partialTick = renderPassInfo.renderState().boundPartialTick()
        for (layer in modelLayers) layer.submit(entity, partialTick, this, renderPassInfo, renderTasks)
    }

    /**
     * Submits the posed model with [renderType]. With [cubeScale] each cube is scaled (used for shells),
     * and with [useBoneLight] the per-bone light and tint of [IBoneLight] apply.
     */
    fun submitModel(
        renderPassInfo: RenderPassInfo<R>,
        collector: OrderedSubmitNodeCollector,
        renderType: RenderType,
        packedLight: Int,
        packedOverlay: Int,
        renderColor: Int,
        cubeScale: Vector3f?,
        useBoneLight: Boolean,
    ) {
        val state = renderPassInfo.renderState()
        val entity = state.boundEntity<T>()
        val partialTick = state.boundPartialTick()
        collector.submitCustomGeometry(renderPassInfo.poseStack(), renderType) { pose, vertexConsumer ->
            val poseStack = renderPassInfo.poseStack()
            poseStack.pushPose()
            poseStack.last().set(pose)
            renderPassInfo.renderPosed {
                for (bone in renderPassInfo.model().topLevelBones()) {
                    renderBone(renderPassInfo, poseStack, bone, vertexConsumer, packedLight, packedOverlay, renderColor,
                        entity, partialTick, cubeScale, if (useBoneLight) iBoneLight else null)
                }
            }
            poseStack.popPose()
        }
    }

    private fun renderBone(
        renderPassInfo: RenderPassInfo<R>,
        poseStack: PoseStack,
        bone: GeoBone,
        vertexConsumer: VertexConsumer,
        packedLightIn: Int,
        packedOverlay: Int,
        colorIn: Int,
        entity: T?,
        partialTick: Float,
        cubeScale: Vector3f?,
        boneLight: IBoneLight<T>?,
    ) {
        poseStack.pushPose()
        RenderUtil.prepMatrixForBoneAndUpdateListeners(poseStack, bone, renderPassInfo)
        var light = packedLightIn
        var color = colorIn
        if (boneLight != null && entity != null) {
            light = boneLight.getLightForBone(entity, partialTick, bone, packedLightIn)
            val rgba = Vector4f(ARGB.red(colorIn).toFloat(), ARGB.green(colorIn).toFloat(), ARGB.blue(colorIn).toFloat(), ARGB.alpha(colorIn).toFloat()).mul(1 / 255f)
            val newColor = boneLight.getColorForBone(entity, partialTick, bone, rgba).mul(255f)
            color = ARGB.color(newColor.w.toInt(), newColor.x.toInt(), newColor.y.toInt(), newColor.z.toInt())
        }
        val snapshot = bone.frameSnapshot
        if (bone is CuboidGeoBone) {
            if (snapshot == null || !snapshot.isHidden) {
                for (cube in bone.cubes) {
                    poseStack.pushPose()
                    if (cubeScale != null) poseStack.scale(cubeScale.x, cubeScale.y, cubeScale.z)
                    cube.render(poseStack, vertexConsumer, light, packedOverlay, color)
                    poseStack.popPose()
                }
            }
        } else {
            bone.render(renderPassInfo, poseStack, vertexConsumer, light, packedOverlay, color)
        }
        if (snapshot == null || !snapshot.areChildrenHidden()) {
            for (child in bone.children()) {
                renderBone(renderPassInfo, poseStack, child, vertexConsumer, light, packedOverlay, color, entity, partialTick, cubeScale, boneLight)
            }
        }
        poseStack.popPose()
    }
}
