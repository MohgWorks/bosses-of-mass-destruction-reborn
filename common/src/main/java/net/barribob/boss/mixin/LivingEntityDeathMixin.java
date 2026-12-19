package net.barribob.boss.mixin;

import net.barribob.boss.mob.Entities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDeathMixin {
    /** Counts undead kills for the Lich summon mechanic (was a Fabric API event). */
    @Inject(method = "die", at = @At("TAIL"))
    private void bomd$afterDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        Entity killer = source.getEntity();
        if (killer != null && self.level() instanceof ServerLevel level) {
            Entities.INSTANCE.onEntityKilled(level, killer, self);
        }
    }
}
