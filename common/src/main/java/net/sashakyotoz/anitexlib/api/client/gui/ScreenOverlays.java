package net.sashakyotoz.anitexlib.api.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ScreenOverlays {
    private static final List<Overlay> OVERLAYS = new CopyOnWriteArrayList<>();

    public static void register(ResourceLocation texture, OverlayAlpha alpha) {
        OVERLAYS.add(new Overlay(texture, alpha));
    }

    @ApiStatus.Internal
    public static void render(GuiGraphics graphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (OVERLAYS.isEmpty() || minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        for (Overlay overlay : OVERLAYS) {
            float alpha = Math.min(1.0F, overlay.alpha().alpha(minecraft, partialTick));
            if (alpha <= 0.0F) {
                continue;
            }
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
            graphics.blit(overlay.texture(), 0, 0, -90, 0.0F, 0.0F, width, height, width, height);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @FunctionalInterface
    public interface OverlayAlpha {
        float alpha(Minecraft minecraft, float partialTick);
    }

    private record Overlay(ResourceLocation texture, OverlayAlpha alpha) {
    }
}
