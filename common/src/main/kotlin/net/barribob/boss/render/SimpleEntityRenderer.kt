package net.barribob.boss.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity

class SimpleEntityRenderer<T : Entity>(
    context: EntityRendererProvider.Context,
    private val renderer: IRenderer<T>,
    private val brightness: IRenderLight<T>? = null,
) : EntityRenderer<T, BossEntityRenderState>(context) {
    override fun createRenderState(): BossEntityRenderState = BossEntityRenderState()

    override fun extractRenderState(entity: T, state: BossEntityRenderState, partialTicks: Float) {
        super.extractRenderState(entity, state, partialTicks)
        state.entity = entity
        state.bossPartialTick = partialTicks
    }

    override fun submit(state: BossEntityRenderState, poseStack: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState) {
        val entity = state.boundEntity<T>()
        if (entity != null) renderer.render(entity, entity.yRot, state.bossPartialTick, poseStack, collector, state.lightCoords)
        super.submit(state, poseStack, collector, camera)
    }

    override fun getBlockLightLevel(entity: T, blockPos: BlockPos): Int =
        brightness?.getBlockLight(entity, blockPos) ?: super.getBlockLightLevel(entity, blockPos)
}
