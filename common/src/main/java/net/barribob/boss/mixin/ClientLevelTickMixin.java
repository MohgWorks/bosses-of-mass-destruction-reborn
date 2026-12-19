package net.barribob.boss.mixin;

import net.barribob.boss.cardinalComponents.ModComponents;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ClientLevel.class)
public abstract class ClientLevelTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void bomd$tick(BooleanSupplier haveTime, CallbackInfo ci) {
        ModComponents.tickLevel((ClientLevel) (Object) this);
    }
}
