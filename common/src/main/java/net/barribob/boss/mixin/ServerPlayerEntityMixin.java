package net.barribob.boss.mixin;

import net.barribob.boss.block.LevitationBlockEntity;
import net.barribob.boss.cardinalComponents.ModComponents;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void bomd$tick(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        LevitationBlockEntity.Companion.tickFlight(player);
        ModComponents.tickPlayer(player);
    }
}
