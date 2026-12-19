package net.barribob.boss.mob.utils.animation

import com.geckolib.renderer.base.BoneSnapshots

/** Bone rotations computed in code, applied each frame on top of the keyframe animations (radians). */
fun interface ICodeAnimations<T> {
    fun animate(animatable: T, partialTick: Float, bones: BoneSnapshots)
}
