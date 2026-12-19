package net.barribob.boss.cardinalComponents

import net.barribob.maelstrom.general.data.HistoricalData
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

class PlayerMoveHistory(val player: Player) {
    private val positionalHistory = HistoricalData<Vec3>(Vec3.ZERO, 10)

    fun serverTick() {
        val previousPosition = positionalHistory.get()
        val newPosition = player.position()

        // Extremely fast movement in one tick is a sign of teleportation or dimension hopping, and thus we should clear history to avoid undefined behavior
        if (previousPosition.distanceToSqr(newPosition) > 5) {
            positionalHistory.clear()
        }

        positionalHistory.set(newPosition)
    }

    fun getHistoricalPositions(): List<Vec3> = positionalHistory.getAll()

}