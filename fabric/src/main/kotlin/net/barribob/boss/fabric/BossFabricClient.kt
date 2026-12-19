package net.barribob.boss.fabric

import net.barribob.boss.client.BossClient
import net.barribob.boss.platform.S2CPayload
import net.barribob.boss.utils.NetworkUtils
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.client.core.registries.BuiltInClientRegistries

class BossFabricClient : ClientModInitializer {
    override fun onInitializeClient() {
        BossClient.registerEntityRenderers(object : BossClient.EntityRendererRegistrar {
            override fun <T : Entity> register(type: EntityType<T>, provider: EntityRendererProvider<T>) {
                Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider)
            }
        })
        BossClient.registerBlockEntityRenderers(object : BossClient.BlockEntityRendererRegistrar {
            override fun <T : BlockEntity> register(type: BlockEntityType<T>, provider: BlockEntityRendererProvider<T, *>) {
                Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)!!, provider)
            }
        })
        BossClient.registerParticles { type, factory ->
            ParticleProviderRegistry.getInstance().register(type, ParticleProviderRegistry.PendingParticleProvider { sprites -> factory(sprites) })
        }
        for (payload in NetworkUtils.S2C) registerReceiver(payload)
        BossClient.init()
    }

    private fun <T : CustomPacketPayload> registerReceiver(payload: S2CPayload<T>) {
        ClientPlayNetworking.registerGlobalReceiver(payload.type) { packet, _ -> payload.handle(packet) }
    }
}
