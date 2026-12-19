package net.barribob.boss.item
import net.barribob.boss.utils.forward
import net.barribob.boss.utils.IHoverText

import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
import net.minecraft.ChatFormatting

class MaterialItem(settings: Properties) : Item(settings), IHoverText {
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
        tooltip.add(Component.translatable("item.bosses_of_mass_destruction.crafting_material.tooltip").withStyle(ChatFormatting.DARK_GRAY))
    }
}