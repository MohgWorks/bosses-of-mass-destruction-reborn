package net.barribob.boss.mixin;

import net.barribob.boss.block.MonolithBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerLevel.class)
public abstract class ExplosionMixin {
    /** Monoliths make nearby explosions stronger. */
    @ModifyVariable(method = "explode", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float bomd$explosionPower(float power, @org.spongepowered.asm.mixin.injection.Coerce Object source, @org.spongepowered.asm.mixin.injection.Coerce Object damageSource, @org.spongepowered.asm.mixin.injection.Coerce Object calculator, double x, double y, double z) {
        ServerLevel level = (ServerLevel) (Object) this;
        return MonolithBlock.Companion.getExplosionPower(level, BlockPos.containing(x, y, z), power);
    }
}
