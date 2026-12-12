package net.sashakyotoz.anitexlib.client.fx;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.EntityFxRegistry;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import net.sashakyotoz.anitexlib.api.client.gui.ScreenOverlays;
import net.sashakyotoz.anitexlib.api.client.render.layer.GlowingPartsLayer;
import net.sashakyotoz.anitexlib.api.client.render.layer.OutlineLayer;
import net.sashakyotoz.anitexlib.platform.Services;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

@ApiStatus.Internal
public class FxDevSamples {
    private static final int PURPLE = 0x9B4DFF;
    private static final int CORONA = 0xD7B8FF;
    private static final int SHADOW = 0x1A0B2E;
    private static final ResourceLocation ZOMBIE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");
    private static final ResourceLocation OVERLAY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/pumpkinblur.png");

    public static void registerIfDevelopment() {
        if (Services.PLATFORM.isDevelopmentEnvironment()) {
            EntityFxRegistry.register(EntityType.ARMOR_STAND, FxDevSamples::render);
            ScreenOverlays.register(OVERLAY_TEXTURE, (minecraft, partialTick) -> minecraft.player != null && minecraft.player.isShiftKeyDown() ? 0.6F : 0.0F);
        }
    }

    public static List<RenderLayer<Zombie, ZombieModel<Zombie>>> zombieLayers(RenderLayerParent<Zombie, ZombieModel<Zombie>> parent) {
        if (!Services.PLATFORM.isDevelopmentEnvironment()) {
            return List.of();
        }
        return List.of(
                new GlowingPartsLayer<>(parent, ZOMBIE_TEXTURE, (zombie, partialTick, ageInTicks) -> isNamed(zombie, "glow") ? 0.5F + 0.5F * Mth.sin(ageInTicks * 0.2F) : 0.0F),
                new OutlineLayer<>(parent, zombie -> isNamed(zombie, "outline"), zombie -> 0xFF3030)
        );
    }

    private static boolean isNamed(Zombie zombie, String name) {
        return zombie.hasCustomName() && name.equals(zombie.getCustomName().getString());
    }

    private static void render(FxContext context, ArmorStand stand) {
        Vec3 ground = new Vec3(0.0D, 0.06D, 0.0D);
        FxDraw.flatRing(context.consumer(), context.pose(), ground, 1.2F, 1.5F, 48, FxColor.argb(PURPLE, 0.0F), FxColor.argb(CORONA, 0.85F), context.time() * 0.03F);
        FxDraw.beam(context.consumer(), context.pose(), ground, new Vec3(0.0D, 3.0D, 0.0D), 0.12F, FxColor.argb(0xFFFFFF, 0.9F), FxColor.argb(PURPLE, 0.0F));
        FxDraw.flatRing(context.translucentConsumer(), context.pose(), ground.add(0.0D, 0.01D, 0.0D), 1.6F, 2.2F, 48, FxColor.argb(SHADOW, 0.45F), FxColor.argb(SHADOW, 0.0F), 0.0F);
    }
}
