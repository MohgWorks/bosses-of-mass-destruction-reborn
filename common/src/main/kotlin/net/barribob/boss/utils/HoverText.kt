package net.barribob.boss.utils

import net.minecraft.network.chat.Component
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.level.block.Block
import java.util.function.Consumer

/** Old-style tooltip hook, kept so the original item and block code reads the same. */
interface IHoverText {
    fun appendTooltip(stack: ItemStack, context: Item.TooltipContext, tooltip: MutableList<Component>, options: TooltipFlag)
}

fun IHoverText.forward(stack: ItemStack, context: Item.TooltipContext, builder: Consumer<Component>, options: TooltipFlag) {
    val list = mutableListOf<Component>()
    appendTooltip(stack, context, list, options)
    list.forEach(builder)
}

/** Block item that shows the tooltip of a block implementing [IHoverText]. */
class TooltipBlockItem(block: Block, properties: Properties) : BlockItem(block, properties) {
    override fun appendHoverText(
        itemStack: ItemStack, context: TooltipContext, display: TooltipDisplay, builder: Consumer<Component>, tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag)
        (block as? IHoverText)?.forward(itemStack, context, builder, tooltipFlag)
    }
}
