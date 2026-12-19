package net.barribob.boss.platform

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.Vec3

/**
 * The few things that differ between Fabric and NeoForge. Each loader sets [impl] before the mod initializes.
 */
interface IPlatform {
    val isDevelopmentEnvironment: Boolean
    val isClient: Boolean
    fun isModLoaded(modId: String): Boolean

    /** Fabric and NeoForge each build creative tabs their own way. */
    fun creativeTab(
        icon: () -> net.minecraft.world.item.ItemStack,
        title: net.minecraft.network.chat.Component,
        items: () -> List<net.minecraft.world.item.Item>
    ): net.minecraft.world.item.CreativeModeTab
}

object Platform {
    lateinit var impl: IPlatform
    val isDevelopmentEnvironment get() = impl.isDevelopmentEnvironment
    val isClient get() = impl.isClient
}

/** A server to client packet. The client handler runs on the client main thread. */
class S2CPayload<T : CustomPacketPayload>(
    val type: CustomPacketPayload.Type<T>,
    val codec: StreamCodec<RegistryFriendlyByteBuf, T>,
) {
    /** Set by client init, so the dedicated server never loads client classes. */
    var clientHandler: ((T) -> Unit)? = null

    fun handle(payload: T) {
        clientHandler?.invoke(payload)
    }
}

object Net {
    fun send(player: ServerPlayer, payload: CustomPacketPayload) {
        player.connection.send(ClientboundCustomPayloadPacket(payload))
    }

    fun sendToTracking(entity: Entity, payload: CustomPacketPayload) {
        val level = entity.level()
        if (level is ServerLevel) level.chunkSource.sendToTrackingPlayers(entity, ClientboundCustomPayloadPacket(payload))
    }

    fun sendToTracking(level: ServerLevel, pos: Vec3, payload: CustomPacketPayload) {
        val packet = ClientboundCustomPayloadPacket(payload)
        for (player in level.chunkSource.chunkMap.getPlayers(ChunkPos.containing(net.minecraft.core.BlockPos.containing(pos)), false)) {
            player.connection.send(packet)
        }
    }
}
