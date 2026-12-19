package net.barribob.boss.render

import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import net.minecraft.world.entity.Entity
import com.geckolib.renderer.base.GeoRenderState

/**
 * The original renderers read the entity while drawing. 26.4 splits rendering into extract and submit,
 * so the render state carries the entity and partial tick into the submit and deferred geometry stages.
 */
interface HasEntity {
    var entity: Entity?
    var bossPartialTick: Float
}

class BossEntityRenderState : EntityRenderState(), HasEntity, GeoRenderState {
    override var entity: Entity? = null
    override var bossPartialTick: Float = 0f
}

class BossLivingRenderState : LivingEntityRenderState(), HasEntity, GeoRenderState {
    override var entity: Entity? = null
    override var bossPartialTick: Float = 0f
}

@Suppress("UNCHECKED_CAST")
fun <T : Entity> Any.boundEntity(): T? = (this as? HasEntity)?.entity as T?
fun Any.boundPartialTick(): Float = (this as? HasEntity)?.bossPartialTick ?: 0f
