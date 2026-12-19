package net.barribob.boss.neoforge

import net.barribob.boss.Mod as BossMod
import net.barribob.boss.mob.Entities
import net.barribob.boss.platform.IPlatform
import net.barribob.boss.platform.Platform
import net.barribob.boss.platform.S2CPayload
import net.barribob.boss.utils.NetworkUtils
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.registration.PayloadRegistrar
import net.neoforged.neoforge.registries.RegisterEvent

class NeoForgePlatform : IPlatform {
    override val isDevelopmentEnvironment: Boolean get() = !FMLEnvironment.isProduction()
    override val isClient: Boolean get() = FMLEnvironment.getDist().isClient
    override fun isModLoaded(modId: String): Boolean = ModList.get().isLoaded(modId)

    override fun creativeTab(icon: () -> ItemStack, title: Component, items: () -> List<Item>): CreativeModeTab =
        CreativeModeTab.builder()
            .title(title)
            .icon { icon() }
            .displayItems { _, output -> items().forEach { output.accept(it) } }
            .build()
}

@Mod(BossMod.MODID)
class BossNeoForge(modBus: IEventBus) {
    private var initialized = false

    init {
        Platform.impl = NeoForgePlatform()
        // The shared code registers straight into the vanilla registries, which are open while RegisterEvent runs.
        modBus.addListener(EventPriority.HIGHEST) { _: RegisterEvent ->
            if (!initialized) {
                initialized = true
                BossMod.init()
            }
        }
        modBus.addListener { event: EntityAttributeCreationEvent ->
            for ((type, attributes) in Entities.createAttributes()) event.put(type, attributes)
        }
        modBus.addListener { event: RegisterPayloadHandlersEvent ->
            val registrar = event.registrar("1")
            for (payload in NetworkUtils.S2C) register(registrar, payload)
        }
    }

    private fun <T : CustomPacketPayload> register(registrar: PayloadRegistrar, payload: S2CPayload<T>) {
        registrar.playToClient(payload.type, payload.codec) { packet, _ -> payload.handle(packet) }
    }
}
