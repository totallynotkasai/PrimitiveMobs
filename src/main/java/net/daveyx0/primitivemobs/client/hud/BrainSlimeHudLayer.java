package net.daveyx0.primitivemobs.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.entity.monster.BrainSlimeEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;

/**
 * Brain Slime vision overlay rendered when a Brain Slime is latched onto the player's head.
 * Respects F1 hideGui, client opacity config, and reduced-obstruction mode.
 */
public final class BrainSlimeHudLayer implements LayeredDraw.Layer {
    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) {
            return;
        }
        double opacity = PMConfig.BRAIN_SLIME_OVERLAY_OPACITY.get();
        if (opacity <= 0.01D) {
            return;
        }
        boolean latched = false;
        for (Entity passenger : mc.player.getPassengers()) {
            if (passenger instanceof BrainSlimeEntity) {
                latched = true;
                break;
            }
        }
        if (!latched) {
            return;
        }
        int w = guiGraphics.guiWidth();
        int h = guiGraphics.guiHeight();
        boolean reduced = PMConfig.BRAIN_SLIME_REDUCED_OBSTRUCTION.get();
        int alpha = (int) (opacity * (reduced ? 95 : 155));
        int tint = FastColor.ARGB32.color(alpha, 198, 130, 168);

        RenderSystem.enableBlend();
        if (reduced) {
            int band = Math.max(18, h / 6);
            guiGraphics.fill(0, 0, w, band, tint);
            guiGraphics.fill(0, h - band, w, h, tint);
            guiGraphics.fill(0, band, band, h - band, tint);
            guiGraphics.fill(w - band, band, w, h - band, tint);
        } else {
            guiGraphics.fill(0, 0, w, h, tint);
            int dripAlpha = (int) (opacity * 190);
            int drip = FastColor.ARGB32.color(dripAlpha, 165, 92, 135);
            for (int i = 0; i < 8; i++) {
                int x = (i * w) / 8;
                int dripH = 24 + ((i * 37) % 48);
                guiGraphics.fill(x, 0, x + (w / 10), dripH, drip);
            }
        }
        RenderSystem.disableBlend();
    }
}
