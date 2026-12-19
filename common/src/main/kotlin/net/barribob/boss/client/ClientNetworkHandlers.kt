package net.barribob.boss.client

import net.barribob.boss.block.VoidBlossomBlock
import net.barribob.boss.block.VoidLilyBlockEntity
import net.barribob.boss.block.structure_repair.ObsidilithStructureRepair
import net.barribob.boss.block.structure_repair.VoidBlossomStructureRepair
import net.barribob.boss.item.ChargedEnderPearlEntity
import net.barribob.boss.mob.mobs.gauntlet.GauntletEntity
import net.barribob.boss.mob.mobs.void_blossom.VoidBlossomEntity
import net.barribob.boss.utils.NetworkUtils
import net.barribob.boss.utils.VecId
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.player.Player

/** Client side packet handlers. Only loaded on the client. */
object ClientNetworkHandlers {
    fun init() {
        val client = Minecraft.getInstance()
        NetworkUtils.PLAYER_VELOCITY.clientHandler = { packet -> client.player?.deltaMovement = packet.velocity }
        NetworkUtils.GAUNTLET_HITBOX.clientHandler = { packet ->
            val entity = client.level?.getEntity(packet.entityId)
            if (entity is GauntletEntity) {
                if (packet.open) entity.hitboxHelper.setOpenHandHitbox() else entity.hitboxHelper.setClosedFistHitbox()
            }
        }
        NetworkUtils.GAUNTLET_BLINDNESS.clientHandler = { packet ->
            val entity = client.level?.getEntity(packet.id)
            val players: List<Player> = packet.players.map { client.level?.getEntity(it) }.filterIsInstance<Player>()
            if (entity is GauntletEntity) entity.clientBlindnessHandler.handlePlayerEffects(players)
        }
        NetworkUtils.VOID_BLOSSOM_SPIKES.clientHandler = { packet ->
            val entity = client.level?.getEntity(packet.id)
            if (entity is VoidBlossomEntity) entity.clientSpikeHandler.addSpike(packet.pos)
        }
        NetworkUtils.VOID_BLOSSOM_HEAL.clientHandler = { packet ->
            client.level?.let { VoidBlossomBlock.handleVoidBlossomHeal(it, packet.source, packet.dest) }
        }
        NetworkUtils.VOID_BLOSSOM_PLACE.clientHandler = { packet -> VoidBlossomBlock.handleVoidBlossomPlace(packet.pos) }
        NetworkUtils.VOID_LILY_PARTICLES.clientHandler = { packet ->
            client.level?.let { VoidLilyBlockEntity.spawnVoidLilyParticles(it, packet.pos, packet.dir) }
        }
        NetworkUtils.PEARL_IMPACT.clientHandler = { packet ->
            if (client.level != null) ChargedEnderPearlEntity.handlePearlImpact(packet.pos)
        }
        NetworkUtils.VOID_BLOSSOM_REVIVE.clientHandler = { packet ->
            client.level?.let { VoidBlossomStructureRepair.handleVoidBlossomRevivePacket(packet.pos, it) }
        }
        NetworkUtils.OBSIDILITH_REVIVE.clientHandler = { packet ->
            client.level?.let { ObsidilithStructureRepair.handleObsidilithRevivePacket(packet.pos, it) }
        }
        NetworkUtils.VEC3D.clientHandler = { packet ->
            val world = client.level
            if (world != null) VecId.fromInt(packet.id)?.effectHandler?.invoke()?.clientHandler(world, packet.pos)
        }
    }
}
