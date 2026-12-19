package net.barribob.boss.render

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.renderer.GeoBlockRenderer
import com.geckolib.renderer.base.GeoRenderState
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.feature.ModelFeatureRenderer
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.resources.Identifier
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.phys.Vec3

/** Fixed-resource GeckoLib model for block entities. */
class SimpleBlockGeoModel<T>(
    private val model: Identifier,
    private val texture: Identifier,
    private val animation: Identifier,
) : com.geckolib.model.GeoModel<T>() where T : BlockEntity, T : GeoAnimatable {
    override fun getModelResource(renderState: GeoRenderState): Identifier = model
    override fun getTextureResource(renderState: GeoRenderState): Identifier = texture
    override fun getAnimationResource(animatable: T): Identifier = animation
}

class ModBlockEntityRenderer<T>(
    context: BlockEntityRendererProvider.Context,
    modelProvider: com.geckolib.model.GeoModel<T>,
    private val fullbright: Boolean = false,
) : GeoBlockRenderer<T, BlockEntityRenderState>(context, modelProvider) where T : BlockEntity, T : GeoAnimatable {
    override fun getRenderType(renderState: BlockEntityRenderState, texture: Identifier): RenderType =
        RenderTypes.entityCutout(texture)

    override fun extractRenderState(
        blockEntity: T,
        renderState: BlockEntityRenderState,
        partialTick: Float,
        cameraPos: Vec3,
        damageOverlayState: ModelFeatureRenderer.CrumblingOverlay?,
    ) {
        super.extractRenderState(blockEntity, renderState, partialTick, cameraPos, damageOverlayState)
        if (fullbright) renderState.lightCoords = IBoneLight.fullbright
    }
}
