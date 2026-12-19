package net.barribob.boss.utils

import net.barribob.boss.packets.Vec3dPacket
import net.barribob.boss.platform.Net
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.Vec3

class Vec3dNetworkHandler {
    fun sendVec3dPacket(world: ServerLevel, pos: Vec3, id: VecId) {
        Net.sendToTracking(world, pos, Vec3dPacket(id.ordinal, pos))
    }

    companion object {
        fun ServerLevel.sendVec3dPacket(pos: Vec3, id: VecId) {
            net.barribob.boss.Mod.vec3dNetwork.sendVec3dPacket(this, pos, id)
        }
    }
}
