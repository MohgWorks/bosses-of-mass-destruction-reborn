package net.barribob.boss.mixin;

import net.barribob.boss.cardinalComponents.ModComponents;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ServerLevel.class)
public abstract class LevelTickMixin {
    /** Runs the per-level event scheduler, which Cardinal Components ticked in the original mod. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void bomd$tick(BooleanSupplier haveTime, CallbackInfo ci) {
        ModComponents.tickLevel((ServerLevel) (Object) this);
    }
}
