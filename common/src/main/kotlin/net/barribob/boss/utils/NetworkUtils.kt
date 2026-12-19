package net.barribob.boss.utils

import net.barribob.boss.mob.mobs.gauntlet.GauntletEntity
import net.barribob.boss.mob.mobs.void_blossom.VoidBlossomEntity
import net.barribob.boss.packets.*
import net.barribob.boss.platform.Net
import net.barribob.boss.platform.S2CPayload
import net.barribob.maelstrom.static_utilities.asVec3d
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

class NetworkUtils {
    companion object {
        val PLAYER_VELOCITY = S2CPayload(PlayerVelocityPacket.ID, PlayerVelocityPacket.CODEC)
        val GAUNTLET_HITBOX = S2CPayload(GauntletChangeHitboxPacket.ID, GauntletChangeHitboxPacket.CODEC)
        val GAUNTLET_BLINDNESS = S2CPayload(GauntletBlindnessPacket.ID, GauntletBlindnessPacket.CODEC)
        val VOID_BLOSSOM_SPIKES = S2CPayload(VoidBlossomSpikesPacket.ID, VoidBlossomSpikesPacket.CODEC)
        val VOID_BLOSSOM_HEAL = S2CPayload(VoidBlossomHealPacket.ID, VoidBlossomHealPacket.CODEC)
        val VOID_BLOSSOM_PLACE = S2CPayload(VoidBlossomPlacePacket.ID, VoidBlossomPlacePacket.CODEC)
        val VOID_LILY_PARTICLES = S2CPayload(VoidLilyParticlePacket.ID, VoidLilyParticlePacket.CODEC)
        val PEARL_IMPACT = S2CPayload(ChargedEnderPearlImpactPacket.ID, ChargedEnderPearlImpactPacket.CODEC)
        val VOID_BLOSSOM_REVIVE = S2CPayload(VoidBlossomRevivePacket.ID, VoidBlossomRevivePacket.CODEC)
        val OBSIDILITH_REVIVE = S2CPayload(ObsidilithRevivePacket.ID, ObsidilithRevivePacket.CODEC)
        val VEC3D = S2CPayload(Vec3dPacket.ID, Vec3dPacket.CODEC)

        /** Every server to client packet. Each loader registers these. */
        val S2C: List<S2CPayload<*>> = listOf(
            PLAYER_VELOCITY, GAUNTLET_HITBOX, GAUNTLET_BLINDNESS, VOID_BLOSSOM_SPIKES, VOID_BLOSSOM_HEAL,
            VOID_BLOSSOM_PLACE, VOID_LILY_PARTICLES, PEARL_IMPACT, VOID_BLOSSOM_REVIVE, OBSIDILITH_REVIVE, VEC3D
        )

        fun LivingEntity.sendVelocity(velocity: Vec3) {
            this.deltaMovement = velocity
            if (this is ServerPlayer) {
                Net.send(this, PlayerVelocityPacket(velocity))
            }
        }

        fun GauntletEntity.changeHitbox(open: Boolean) {
            Net.sendToTracking(this, GauntletChangeHitboxPacket(this.id, open))
        }

        fun GauntletEntity.sendBlindnessPacket(players: List<Player>) {
            Net.sendToTracking(this, GauntletBlindnessPacket(this.id, players.map { it.id }))
        }

        fun VoidBlossomEntity.sendSpikePacket(spikesPositions: List<BlockPos>) {
            for (spikePos in spikesPositions) {
                Net.sendToTracking(this, VoidBlossomSpikesPacket(this.id, spikePos))
            }
        }

        fun VoidBlossomEntity.sendHealPacket(source: Vec3, dest: Vec3) {
            Net.sendToTracking(this, VoidBlossomHealPacket(source, dest))
        }

        fun VoidBlossomEntity.sendPlacePacket(pos: Vec3) {
            Net.sendToTracking(this, VoidBlossomPlacePacket(pos))
        }

        fun sendVoidBlossomRevivePacket(world: ServerLevel, pos: Vec3) {
            Net.sendToTracking(world, pos, VoidBlossomRevivePacket(pos))
        }

        fun sendObsidilithRevivePacket(world: ServerLevel, pos: Vec3) {
            Net.sendToTracking(world, pos, ObsidilithRevivePacket(pos))
        }

        fun sendParticlePacket(world: ServerLevel, pos: BlockPos, dir: Vec3) {
            Net.sendToTracking(world, pos.asVec3d(), VoidLilyParticlePacket(pos.asVec3d(), dir))
        }

        fun sendImpactPacket(world: ServerLevel, pos: Vec3) {
            Net.sendToTracking(world, pos, ChargedEnderPearlImpactPacket(pos))
        }
    }
}
