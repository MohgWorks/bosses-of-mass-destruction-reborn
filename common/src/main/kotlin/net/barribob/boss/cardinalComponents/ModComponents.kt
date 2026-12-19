package net.barribob.boss.cardinalComponents

import net.barribob.maelstrom.general.event.EventScheduler
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import java.util.*

/**
 * Per-level and per-player state that the original mod kept in Cardinal Components.
 * None of it was saved to disk, so plain weak maps do the same job on both loaders.
 * Ticked by LevelTickMixin / ServerPlayerMixin.
 */
object ModComponents {
    private val schedulers = WeakHashMap<Level, EventScheduler>()
    private val blockCaches = WeakHashMap<Level, ChunkBlockCacheComponent>()
    private val moveHistories = WeakHashMap<ServerPlayer, PlayerMoveHistory>()

    @JvmStatic
    fun getWorldEventScheduler(world: Level): EventScheduler = synchronized(schedulers) {
        schedulers.getOrPut(world) { EventScheduler() }
    }

    @JvmStatic
    fun getPlayerPositions(serverPlayerEntity: ServerPlayer): List<Vec3> =
        moveHistory(serverPlayerEntity).getHistoricalPositions()

    @JvmStatic
    fun getChunkBlockCache(world: Level): Optional<ChunkBlockCacheComponent> = synchronized(blockCaches) {
        Optional.of(blockCaches.getOrPut(world) { ChunkBlockCacheComponent(world) })
    }

    private fun moveHistory(player: ServerPlayer) = synchronized(moveHistories) {
        moveHistories.getOrPut(player) { PlayerMoveHistory(player) }
    }

    @JvmStatic
    fun tickLevel(world: Level) {
        val scheduler = synchronized(schedulers) { schedulers[world] } ?: return
        scheduler.updateEvents()
    }

    @JvmStatic
    fun tickPlayer(player: ServerPlayer) {
        moveHistory(player).serverTick()
    }
}
