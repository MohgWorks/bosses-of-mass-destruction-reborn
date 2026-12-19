package net.barribob.boss.utils

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

/** Server-side damage helper replacing the pre-26 Entity.damage(source, amount). */
fun Entity.damage(source: DamageSource, amount: Float): Boolean {
    val level = this.level()
    return if (level is ServerLevel) this.hurtServer(level, source, amount) else false
}

fun Level.setBlock(pos: BlockPos, state: BlockState): Boolean = this.setBlock(pos, state, 3)
