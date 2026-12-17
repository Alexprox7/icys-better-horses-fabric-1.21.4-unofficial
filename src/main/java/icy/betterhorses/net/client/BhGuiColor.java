package icy.betterhorses.net.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;

/** 1.21.4 port: GuiGraphics.setColor was removed; this is what it did (flush the batch, then tint). */
public final class BhGuiColor {

    private BhGuiColor() {}

    public static void set(GuiGraphics gfx, float r, float g, float b, float a) {
        gfx.flush();
        RenderSystem.setShaderColor(r, g, b, a);
    }
}
