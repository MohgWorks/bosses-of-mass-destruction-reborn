package net.barribob.boss.mixin;

import net.barribob.boss.Mod;
import net.barribob.boss.mob.Entities;
import net.barribob.boss.mob.mobs.lich.LichUtils;
import net.barribob.boss.mob.mobs.obsidilith.ObsidilithUtils;
import net.barribob.boss.mob.mobs.void_blossom.VoidBlossomEntity;
import net.barribob.boss.render.NodeBossBarRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public abstract class BossBarHudMixin {
    @Unique
    private static NodeBossBarRenderer bomd$lichBar;
    @Unique
    private static NodeBossBarRenderer bomd$voidBlossomBar;
    @Unique
    private static NodeBossBarRenderer bomd$obsidilithBar;

    @Inject(
            method = "extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void bomd$extractCustomBossBar(GuiGraphicsExtractor graphics, int x, int y, BossEvent bossBar, CallbackInfo ci) {
        if (bomd$lichBar == null) {
            bomd$lichBar = new NodeBossBarRenderer(Entities.INSTANCE.getLICH().getDescriptionId(),
                    LichUtils.INSTANCE.getHpPercentRageModes(),
                    Mod.INSTANCE.identifier("textures/gui/lich_boss_bar_dividers.png"),
                    LichUtils.textureSize);
            bomd$voidBlossomBar = new NodeBossBarRenderer(Entities.INSTANCE.getVOID_BLOSSOM().getDescriptionId(),
                    VoidBlossomEntity.Companion.getHpMilestones(),
                    Mod.INSTANCE.identifier("textures/gui/void_blossom_boss_bar_dividers.png"),
                    LichUtils.textureSize);
            bomd$obsidilithBar = new NodeBossBarRenderer(Entities.INSTANCE.getOBSIDILITH().getDescriptionId(),
                    ObsidilithUtils.INSTANCE.getHpPillarShieldMilestones(),
                    ObsidilithUtils.INSTANCE.getBossBarDividerTexture(),
                    ObsidilithUtils.textureSize);
        }
        if (bomd$lichBar.drawBar(graphics, x, y, bossBar)
                || bomd$voidBlossomBar.drawBar(graphics, x, y, bossBar)
                || bomd$obsidilithBar.drawBar(graphics, x, y, bossBar)) {
            ci.cancel();
        }
    }
}
