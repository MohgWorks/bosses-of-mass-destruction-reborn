package net.barribob.boss.utils

import kotlin.math.sqrt
import net.barribob.boss.utils.setBlock

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.DoublePlantBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.resources.ResourceKey
import net.minecraft.core.registries.Registries
import net.minecraft.tags.BlockTags
import net.minecraft.world.phys.HitResult
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.gamerules.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid

object VanillaCopies {

    fun create(world: Level, key: ResourceKey<DamageType>, attacker: Entity?): DamageSource {
        return DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key), attacker)
    }

    /**
     * FlyingMob.travel (removed in 26.x)
     */
    fun travel(movementInput: Vec3, entity: LivingEntity, baseFrictionCoefficient: Float = 0.91f) {
        when {
            entity.isInWater -> {
                entity.moveRelative(0.02f, movementInput)
                entity.move(MoverType.SELF, entity.deltaMovement)
                entity.deltaMovement = entity.deltaMovement.scale(0.800000011920929)
            }
            entity.isInLava -> {
                entity.moveRelative(0.02f, movementInput)
                entity.move(MoverType.SELF, entity.deltaMovement)
                entity.deltaMovement = entity.deltaMovement.scale(0.5)
            }
            else -> {
                val friction = if (entity.onGround()) {
                    entity.level().getBlockState(BlockPos.containing(entity.x, entity.y - 1.0, entity.z)).block
                        .friction * baseFrictionCoefficient
                } else {
                    baseFrictionCoefficient
                }
                val g = 0.16277137f / (friction * friction * friction)

                entity.moveRelative(if (entity.onGround()) 0.1f * g else 0.02f, movementInput)
                entity.move(MoverType.SELF, entity.deltaMovement)
                entity.deltaMovement = entity.deltaMovement.scale(friction.toDouble())
            }
        }
        entity.calculateEntityAnimation(false)
    }

    /**
     * Adapted from [Mob.lookAt]
     */
    fun Mob.lookAtTarget(target: Vec3, maxYawChange: Float, maxPitchChange: Float) {
        val d: Double = target.x - this.x
        val e: Double = target.z - this.z
        val g: Double = target.y - this.eyeY

        val h = sqrt(d * d + e * e)
        val i = (Mth.atan2(e, d) * 57.2957763671875).toFloat() - 90.0f
        val j = (-(Mth.atan2(g, h) * 57.2957763671875)).toFloat()
        this.xRot = changeAngle(this.xRot, j, maxPitchChange)
        this.yRot = changeAngle(this.yRot, i, maxYawChange)
    }

    /**
     * [Mob.rotlerp]
     */
    private fun changeAngle(oldAngle: Float, newAngle: Float, maxChangeInAngle: Float): Float {
        var f = Mth.wrapDegrees(newAngle - oldAngle)
        if (f > maxChangeInAngle) {
            f = maxChangeInAngle
        }
        if (f < -maxChangeInAngle) {
            f = -maxChangeInAngle
        }
        return oldAngle + f
    }

    /**
     * [LivingEntity.hasLineOfSight]
     */
    fun hasDirectLineOfSight(to: Vec3, from: Vec3, world: BlockGetter, entity: Entity): Boolean {
        return world.clip(
            ClipContext(
                to,
                from,
                ClipContext.Block.COLLIDER,
                Fluid.NONE,
                entity
            )
        ).type == HitResult.Type.MISS
    }

    /**
     * Adapted from [EnderDragon.awardExperience]
     *
     * No longer is present perhaps changed to [EnderDragon.updatePostDeath]?
     */
    fun awardExperience(amount: Int, pos: Vec3, world: Level) {
        var amt = amount
        while (amt > 0) {
            val i = ExperienceOrb.getExperienceValue(amt)
            amt -= i
            world.addFreshEntity(ExperienceOrb(world, pos.x, pos.y, pos.z, i))
        }
    }

    /**
     * [EnderDragon.checkWalls]
     */
    fun Entity.checkWalls(box: AABB): Boolean {
        val i = Mth.floor(box.minX)
        val j = Mth.floor(box.minY)
        val k = Mth.floor(box.minZ)
        val l = Mth.floor(box.maxX)
        val m = Mth.floor(box.maxY)
        val n = Mth.floor(box.maxZ)
        var bl = false
        var bl2 = false
        for (o in i..l) {
            for (p in j..m) {
                for (q in k..n) {
                    val blockPos = BlockPos(o, p, q)
                    val blockState: BlockState = this.level().getBlockState(blockPos)
                    if (!blockState.isAir && blockState.block != Blocks.FIRE) {
                        if ((this.level() as? net.minecraft.server.level.ServerLevel)?.gameRules?.get(GameRules.MOB_GRIEFING) == true
                            && !blockState.`is`(BlockTags.WITHER_IMMUNE)
                        ) {
                            bl2 = this.level().destroyBlock(blockPos, false) || bl2
                        } else {
                            bl = true
                        }
                    }
                }
            }
        }
        return bl
    }

    /**
     * [GuardianRenderer.getPosition]
     */
    fun fromLerpedPosition(entity: LivingEntity, yOffset: Double, delta: Float): Vec3 {
        val d = Mth.lerp(delta.toDouble(), entity.xOld, entity.x)
        val e = Mth.lerp(delta.toDouble(), entity.yOld, entity.y) + yOffset
        val f = Mth.lerp(delta.toDouble(), entity.zOld, entity.z)
        return Vec3(d, e, f)
    }

    /**
     * [DoublePlantBlock.onBreakInCreative]
     */
    fun onBreakInCreative(world: Level, pos: BlockPos, state: BlockState, player: Player?) {
        val doubleBlockHalf = state.getValue(DoublePlantBlock.HALF) as DoubleBlockHalf
        if (doubleBlockHalf == DoubleBlockHalf.UPPER) {
            val blockPos = pos.below()
            val blockState = world.getBlockState(blockPos)
            if (blockState.block === state.block && blockState.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
                world.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 35)
                world.levelEvent(player, 2001, blockPos, Block.getId(blockState))
            }
        }
    }
}