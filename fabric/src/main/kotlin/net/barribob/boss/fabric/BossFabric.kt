package net.barribob.boss.fabric

import net.barribob.boss.Mod
import net.barribob.boss.mob.Entities
import net.barribob.boss.platform.IPlatform
import net.barribob.boss.platform.Platform
import net.barribob.boss.utils.NetworkUtils
import net.fabricmc.api.EnvType
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

class FabricPlatform : IPlatform {
    override val isDevelopmentEnvironment: Boolean get() = FabricLoader.getInstance().isDevelopmentEnvironment
    override val isClient: Boolean get() = FabricLoader.getInstance().environmentType == EnvType.CLIENT
    override fun isModLoaded(modId: String): Boolean = FabricLoader.getInstance().isModLoaded(modId)

    override fun creativeTab(icon: () -> ItemStack, title: Component, items: () -> List<Item>): CreativeModeTab =
        FabricCreativeModeTab.builder()
            .title(title)
            .icon { icon() }
            .displayItems { _, output -> items().forEach { output.accept(it) } }
            .build()
}

class BossFabric : ModInitializer {
    override fun onInitialize() {
        Platform.impl = FabricPlatform()
        Mod.init()
        for ((type, attributes) in Entities.createAttributes()) FabricDefaultAttributeRegistry.register(type, attributes)
        for (payload in NetworkUtils.S2C) registerPayload(payload)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : CustomPacketPayload> registerPayload(payload: net.barribob.boss.platform.S2CPayload<T>) {
        PayloadTypeRegistry.clientboundPlay().register(payload.type, payload.codec as StreamCodec<in RegistryFriendlyByteBuf, T>)
    }
}
