package net.barribob.boss.mob.mobs.void_blossom.hitbox

import net.barribob.boss.multipart.common.entity.EntityBounds

interface ICompoundHitbox {
    fun updatePosition()
    fun getBounds(): EntityBounds
    fun setNextDamagedPart(part: String?)
}