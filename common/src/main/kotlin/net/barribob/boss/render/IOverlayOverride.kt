package net.barribob.boss.render

import net.minecraft.world.entity.Entity

interface IOverlayOverride<T : Entity> {
    fun getOverlay(entity: T, partialTicks: Float): Int
}
