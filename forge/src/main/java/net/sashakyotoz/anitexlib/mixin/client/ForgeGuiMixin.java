package net.sashakyotoz.anitexlib.mixin.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.sashakyotoz.anitexlib.api.client.gui.ScreenOverlays;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class ForgeGuiMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void anitexlib$renderScreenOverlays(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        ScreenOverlays.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false));
    }
}
