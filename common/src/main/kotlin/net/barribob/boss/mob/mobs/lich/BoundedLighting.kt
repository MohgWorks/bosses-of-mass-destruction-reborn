package net.barribob.boss.mob.mobs.lich

import net.barribob.boss.render.IRenderLight
import net.barribob.boss.utils.ClientVanillaCopies
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity

class BoundedLighting<T : Entity>(private val minimumValue: Int) : IRenderLight<T> {
    override fun getBlockLight(entity: T, blockPos: BlockPos): Int =
        ClientVanillaCopies.getBlockLight(entity, blockPos).coerceAtLeast(minimumValue)
}
