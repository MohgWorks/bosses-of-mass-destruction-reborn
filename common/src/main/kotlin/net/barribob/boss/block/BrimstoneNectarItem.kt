package net.barribob.boss.block
import net.barribob.boss.utils.forward
import net.barribob.boss.utils.IHoverText

import net.barribob.boss.Mod
import net.barribob.boss.block.structure_repair.StructureRepair
import net.barribob.boss.cardinalComponents.ModComponents
import net.barribob.boss.utils.ModUtils.randomPitch
import net.barribob.boss.utils.Vec3dNetworkHandler.Companion.sendVec3dPacket
import net.barribob.boss.utils.VecId
import net.barribob.maelstrom.general.event.TimedEvent
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level

class BrimstoneNectarItem(settings: Properties, private val structureRepairs: List<StructureRepair>) : Item(settings), IHoverText {
    override fun appendHoverText(
        stack: ItemStack, context: Item.TooltipContext, display: net.minecraft.world.item.component.TooltipDisplay,
        builder: java.util.function.Consumer<Component>, options: TooltipFlag
    ) {
        super.appendHoverText(stack, context, display, builder, options)
        forward(stack, context, builder, options)
    }

    override fun appendTooltip(
        stack: ItemStack,
        context: TooltipContext,
        tooltip: MutableList<Component>,
        type: TooltipFlag
    ) {
        tooltip.add(Component.translatable("item.bosses_of_mass_destruction.brimstone_nectar.tooltip").withStyle(ChatFormatting.DARK_GRAY))
    }

    override fun use(world: Level, user: Player, hand: InteractionHand): InteractionResult {
        val itemStack = user.getItemInHand(hand)
        if (!world.isClientSide && world is ServerLevel) {
            val usePos = user.blockPosition()
            val structuresToRepair = findStructuresToRepair(world, usePos)

            if(structuresToRepair.isNotEmpty()) {
                scheduleStructureRepair(world, structuresToRepair, usePos)
                playSound(world, user)
                user.cooldowns.addCooldown(itemStack, 80)
                world.sendVec3dPacket(user.position(), VecId.BrimstoneParticleEffect)

                if (!user.abilities.instabuild) {
                    itemStack.shrink(1)
                }

                user.awardStat(Stats.ITEM_USED.get(this))
                return InteractionResult.SUCCESS
            }
        }

        return InteractionResult.PASS
    }

    private fun findStructuresToRepair(
        world: ServerLevel,
        usePos: BlockPos
    ) = structureRepairs
        .filter {
            val structureStart = getStructureStart(world, usePos, it)
            structureStart != null && structureStart.pieces.isNotEmpty() && it.shouldRepairStructure(world, structureStart)
        }

    private fun scheduleStructureRepair(
        world: ServerLevel,
        structuresToRepair: List<StructureRepair>,
        usePos: BlockPos
    ) {
        ModComponents.getWorldEventScheduler(world).addEvent(TimedEvent({
            structuresToRepair.forEach { repair -> getStructureStart(world, usePos, repair)?.let { repair.repairStructure(world, it) } }
        }, 30))
    }

    private fun getStructureStart(
        world: ServerLevel,
        blockPos: BlockPos,
        it: StructureRepair
    ): net.minecraft.world.level.levelgen.structure.StructureStart? {
        val structure = world.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(it.associatedStructure())
            ?: return null
        return world.structureManager().getStructureAt(blockPos, structure)
    }

    private fun playSound(world: Level, user: Player) {
        world.playSound(
            null as Player?,
            user.x,
            user.y,
            user.z,
            Mod.sounds.brimstone,
            SoundSource.NEUTRAL,
            1.0f,
            world.getRandom().randomPitch()
        )
    }
}