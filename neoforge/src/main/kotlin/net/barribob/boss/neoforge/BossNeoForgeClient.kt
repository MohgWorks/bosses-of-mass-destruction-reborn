package net.barribob.boss.neoforge

import me.shedaniel.autoconfig.AutoConfigClient
import net.barribob.boss.Mod as BossMod
import net.barribob.boss.client.BossClient
import net.barribob.boss.config.ModConfig
import net.minecraft.client.core.registries.ClientRegistries
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.ParticleResources
import net.minecraft.core.particles.SimpleParticleType
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(value = BossMod.MODID, dist = [Dist.CLIENT])
class BossNeoForgeClient(modBus: IEventBus, container: ModContainer) {
    init {
        modBus.addListener { event: RegisterEvent ->
            if (event.registryKey == ClientRegistries.ENTITY_RENDERER) {
                BossClient.registerEntityRenderers(object : BossClient.EntityRendererRegistrar {
                    override fun <T : Entity> register(type: EntityType<T>, provider: EntityRendererProvider<T>) {
                        event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type)) { provider }
                    }
                })
            }
            if (event.registryKey == ClientRegistries.BLOCK_ENTITY_RENDERER) {
                BossClient.registerBlockEntityRenderers(object : BossClient.BlockEntityRendererRegistrar {
                    override fun <T : BlockEntity> register(type: BlockEntityType<T>, provider: BlockEntityRendererProvider<T, *>) {
                        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)!!) { provider }
                    }
                })
            }
            if (event.registryKey == ClientRegistries.PARTICLE_PROVIDER) {
                BossClient.registerParticles { type, factory ->
                    event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type)!!) {
                        ParticleResources.instantiateSpriteParticleRegistration(type, ParticleResources.SpriteParticleRegistration<SimpleParticleType> { sprites -> factory(sprites) })
                    }
                }
            }
        }
        modBus.addListener { _: FMLClientSetupEvent -> BossClient.init() }
        container.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { _, parent ->
            AutoConfigClient.getConfigScreen(ModConfig::class.java, parent).get()
        })
    }
}
