package net.barribob.boss.client

import com.mojang.blaze3d.Blaze3D
import net.barribob.boss.Mod
import net.barribob.boss.animation.PauseAnimationTimer
import net.barribob.boss.block.LevitationBlockEntity
import net.barribob.boss.block.ModBlocks
import net.barribob.boss.mob.Entities
import net.barribob.boss.mob.GeoModel
import net.barribob.boss.mob.mobs.gauntlet.*
import net.barribob.boss.mob.mobs.lich.BoundedLighting
import net.barribob.boss.mob.mobs.lich.LichBoneLight
import net.barribob.boss.mob.mobs.lich.LichCodeAnimations
import net.barribob.boss.mob.mobs.obsidilith.ObsidilithArmorRenderer
import net.barribob.boss.mob.mobs.obsidilith.ObsidilithBoneLight
import net.barribob.boss.mob.mobs.obsidilith.ObsidilithEntity
import net.barribob.boss.mob.mobs.void_blossom.*
import net.barribob.boss.mob.utils.SimpleLivingGeoRenderer
import net.barribob.boss.particle.ClientParticleBuilder
import net.barribob.boss.particle.ClientParticleSpawner
import net.barribob.boss.particle.ClientParticles
import net.barribob.boss.particle.IParticleSpawner
import net.barribob.boss.particle.ParticleFactories
import net.barribob.boss.particle.Particles
import net.barribob.boss.projectile.MagicMissileProjectile
import net.barribob.boss.projectile.PetalBladeParticleRenderer
import net.barribob.boss.projectile.PetalBladeRenderer
import net.barribob.boss.projectile.comet.CometCodeAnimations
import net.barribob.boss.render.*
import net.barribob.boss.utils.ModColors
import net.barribob.maelstrom.general.data.WeakHashPredicate
import net.barribob.maelstrom.static_utilities.RandomUtils
import net.barribob.maelstrom.static_utilities.VecUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.ThrownItemRenderer
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType

/** Client setup shared by both loaders. */
object BossClient {
    interface EntityRendererRegistrar {
        fun <T : Entity> register(type: EntityType<T>, provider: EntityRendererProvider<T>)
    }

    interface BlockEntityRendererRegistrar {
        fun <T : BlockEntity> register(type: BlockEntityType<T>, provider: BlockEntityRendererProvider<T, *>)
    }

    /** Runs once on client start, after common init. */
    fun init() {
        IParticleSpawner.impl = ClientParticleSpawner
        ClientNetworkHandlers.init()
    }

    fun registerParticles(registrar: ClientParticles.Registrar) = ClientParticles.register(registrar)

    fun registerBlockEntityRenderers(registrar: BlockEntityRendererRegistrar) {
        registrar.register(ModBlocks.levitationBlockEntityType, BlockEntityRendererProvider<LevitationBlockEntity, net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> { context ->
            ModBlockEntityRenderer(
                context,
                SimpleBlockGeoModel(
                    Mod.identifier("levitation_block"),
                    Mod.identifier("textures/block/levitation_block.png"),
                    Mod.identifier("levitation_block"),
                ),
                fullbright = true,
            )
        })
    }

    fun registerEntityRenderers(registrar: EntityRendererRegistrar) {
        val pauseSecondTimer = PauseAnimationTimer({ Blaze3D.getTime() }, { Minecraft.getInstance().isPaused })

        registrar.register(Entities.LICH, EntityRendererProvider { context ->
            val texture = Mod.identifier("textures/entity/lich.png")
            SimpleLivingGeoRenderer(
                context,
                GeoModel(
                    { Mod.identifier("lich") },
                    { texture },
                    Mod.identifier("lich"),
                    LichCodeAnimations(),
                    { RenderTypes.entityCutout(it) },
                ),
                ::BossLivingRenderState,
                brightness = BoundedLighting(5),
                iBoneLight = LichBoneLight(),
            )
        })

        registrar.register(Entities.OBSIDILITH, EntityRendererProvider { context ->
            SimpleLivingGeoRenderer(
                context,
                GeoModel<ObsidilithEntity>(
                    { Mod.identifier("obsidilith") },
                    { Mod.identifier("textures/entity/obsidilith.png") },
                    Mod.identifier("obsidilith"),
                ),
                ::BossLivingRenderState,
                iBoneLight = ObsidilithBoneLight(),
                modelLayers = listOf(ObsidilithArmorRenderer()),
                deathRotation = false,
            )
        })

        val missileTexture = Mod.identifier("textures/entity/blue_magic_missile.png")
        val magicMissileRenderLayer = RenderTypes.entityCutout(missileTexture)
        registrar.register(Entities.MAGIC_MISSILE, EntityRendererProvider { context ->
            SimpleEntityRenderer(
                context,
                CompositeRenderer(
                    BillboardRenderer(magicMissileRenderLayer) { 0.5f },
                    ConditionalRenderer(
                        WeakHashPredicate<MagicMissileProjectile> { FrameLimiter(20f, pauseSecondTimer)::canDoFrame },
                        LerpedPosRenderer {
                            ParticleFactories.soulFlame().build(it.add(RandomUtils.randVec().scale(0.25)))
                        },
                    ),
                ),
                FullRenderLight(),
            )
        })

        registrar.register(Entities.SOUL_STAR, EntityRendererProvider { context -> ThrownItemRenderer(context, 1.0f, true) })
        registrar.register(Entities.CHARGED_ENDER_PEARL, EntityRendererProvider { context -> ThrownItemRenderer(context, 1.0f, true) })

        registrar.register(Entities.COMET, EntityRendererProvider { context ->
            SimpleLivingGeoRenderer(
                context,
                GeoModel(
                    { Mod.identifier("comet") },
                    { Mod.identifier("textures/entity/comet.png") },
                    Mod.identifier("comet"),
                    CometCodeAnimations(),
                ),
                ::BossEntityRenderState,
                renderer = ConditionalRenderer(
                    WeakHashPredicate { FrameLimiter(60f, pauseSecondTimer)::canDoFrame },
                    LerpedPosRenderer {
                        ParticleFactories.cometTrail().build(it.add(RandomUtils.randVec().scale(0.5)))
                    },
                ),
                brightness = FullRenderLight(),
            )
        })

        registrar.register(Entities.GAUNTLET, EntityRendererProvider { context ->
            SimpleLivingGeoRenderer(
                context,
                GeoModel(
                    { Mod.identifier("gauntlet") },
                    GauntletTextureProvider(),
                    Mod.identifier("gauntlet"),
                    GauntletCodeAnimations(),
                ),
                ::BossLivingRenderState,
                renderer = CompositeRenderer(
                    GauntletLaserRenderer(),
                    ConditionalRenderer(
                        WeakHashPredicate { FrameLimiter(20f, pauseSecondTimer)::canDoFrame },
                        LaserParticleRenderer(),
                    ),
                ),
                modelLayers = listOf(GauntletEnergyRenderer()),
                overlayOverride = GauntletOverlay(),
                deathRotation = false,
            )
        })

        registrar.register(Entities.VOID_BLOSSOM, EntityRendererProvider { context ->
            val texture = Mod.identifier("textures/entity/void_blossom.png")
            SimpleLivingGeoRenderer(
                context,
                GeoModel(
                    { Mod.identifier("void_blossom") },
                    { texture },
                    Mod.identifier("void_blossom"),
                    VoidBlossomCodeAnimations(),
                ),
                ::BossLivingRenderState,
                renderer = VoidBlossomSpikeRenderer(),
                iBoneLight = VoidBlossomBoneLight(),
                overlayOverride = NoRedOnDeathOverlay(),
                deathRotation = false,
            )
        })

        registrar.register(Entities.SPORE_BALL, EntityRendererProvider { context ->
            val projectileParticles = ClientParticleBuilder(Particles.OBSIDILITH_BURST)
                .color(ModColors.GREEN)
                .colorVariation(0.4)
                .scale(0.5f)
                .brightness(Particles.FULL_BRIGHT)
            SimpleLivingGeoRenderer(
                context,
                GeoModel(
                    { Mod.identifier("comet") },
                    { Mod.identifier("textures/entity/spore.png") },
                    Mod.identifier("comet"),
                    SporeCodeAnimations(),
                ),
                ::BossEntityRenderState,
                renderer = CompositeRenderer(
                    ConditionalRenderer(
                        WeakHashPredicate { FrameLimiter(60f, pauseSecondTimer)::canDoFrame },
                        LerpedPosRenderer {
                            projectileParticles.build(it.add(RandomUtils.randVec().scale(0.25)), VecUtils.yAxis.scale(0.1))
                        },
                    ),
                    SporeBallSizeRenderer(),
                ),
                brightness = FullRenderLight(),
                overlayOverride = SporeBallOverlay(),
            )
        })

        val petalTexture = Mod.identifier("textures/entity/petal_blade.png")
        val petalBladeRenderLayer = RenderTypes.entityCutout(petalTexture)
        registrar.register(Entities.PETAL_BLADE, EntityRendererProvider { context ->
            SimpleEntityRenderer(
                context,
                CompositeRenderer(
                    PetalBladeRenderer(petalBladeRenderLayer),
                    ConditionalRenderer(
                        WeakHashPredicate { FrameLimiter(30f, pauseSecondTimer)::canDoFrame },
                        PetalBladeParticleRenderer(),
                    ),
                ),
                FullRenderLight(),
            )
        })
    }
}
