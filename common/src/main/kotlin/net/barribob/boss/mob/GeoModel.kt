package net.barribob.boss.mob

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.renderer.base.GeoRenderState
import net.barribob.boss.mob.utils.animation.ICodeAnimations
import net.barribob.boss.render.ITextureProvider
import net.barribob.boss.render.boundEntity
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.Entity

/**
 * GeckoLib 5 model whose model and texture come from the entity bound to the render state
 * (see [net.barribob.boss.render.HasEntity]).
 */
class GeoModel<T>(
    private val modelLocation: (T) -> Identifier,
    private val textureProvider: ITextureProvider<T>,
    private val animationLocation: Identifier,
    val codeAnimations: ICodeAnimations<T> = ICodeAnimations { _, _, _ -> },
    val renderLayer: (Identifier) -> RenderType = { RenderTypes.entityCutout(it) },
) : com.geckolib.model.GeoModel<T>() where T : GeoAnimatable, T : Entity {

    override fun getModelResource(renderState: GeoRenderState): Identifier {
        val entity = renderState.boundEntity<T>() ?: return MissingTextureAtlasSprite.getLocation()
        return modelLocation(entity)
    }

    override fun getTextureResource(renderState: GeoRenderState): Identifier {
        val entity = renderState.boundEntity<T>() ?: return MissingTextureAtlasSprite.getLocation()
        return textureProvider.getTexture(entity)
    }

    override fun getAnimationResource(animatable: T): Identifier = animationLocation
}
