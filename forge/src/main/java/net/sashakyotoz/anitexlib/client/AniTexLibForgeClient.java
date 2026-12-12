package net.sashakyotoz.anitexlib.client;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.sashakyotoz.anitexlib.api.client.AniTexLibClientRegs;
import net.sashakyotoz.anitexlib.api.client.fx.FxRenderTypes;
import net.sashakyotoz.anitexlib.api.client.gui.ScreenOverlays;
import net.sashakyotoz.anitexlib.api.client.particle.ParticleModelRegistry;
import net.sashakyotoz.anitexlib.api.client.particle.custom.*;
import net.sashakyotoz.anitexlib.api.client.render.shader.ShaderHandler;
import net.sashakyotoz.anitexlib.api.common.AniTexLibRegs;
import net.sashakyotoz.anitexlib.client.fx.FxDevSamples;
import net.sashakyotoz.anitexlib.platform.ForgeRenderTypeRegistrar;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class AniTexLibForgeClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            AniTexLibClientRegs.Types.registerTypes(new ForgeRenderTypeRegistrar());
            FxRenderTypes.registerTypes(new ForgeRenderTypeRegistrar());
        });
        FxDevSamples.registerIfDevelopment();
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        LivingEntityRenderer<Zombie, ZombieModel<Zombie>> renderer = event.getRenderer(EntityType.ZOMBIE);
        if (renderer != null) {
            FxDevSamples.zombieLayers(renderer).forEach(renderer::addLayer);
        }
    }

    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("screen_overlays", (gui, graphics, partialTick, width, height) -> ScreenOverlays.render(graphics, partialTick));
    }

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) {
        ShaderHandler.registerShaders(
                (id, vertexFormat, onLoaded) -> event.registerShader(
                        new net.minecraft.client.renderer.ShaderInstance(event.getResourceProvider(), id, vertexFormat),
                        onLoaded
                )
        );
    }

    @SubscribeEvent
    public static void onModelRegister(ModelEvent.RegisterAdditional event) {
        ParticleModelRegistry.getAllModelLocations().forEach(event::register);
    }

    @SubscribeEvent
    public static void onParticleSetup(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(AniTexLibRegs.Particles.SPARK_LIKE_PARTICLE, SparkleLikeParticle::provider);
        event.registerSpriteSet(AniTexLibRegs.Particles.WISP_LIKE_PARTICLE, WispLikeParticle::provider);
        event.registerSpriteSet(AniTexLibRegs.Particles.WAVE_LIKE_PARTICLE, WaveLikeParticle::provider);
        event.registerSpriteSet(AniTexLibRegs.Particles.CIRCLE_LIKE_PARTICLE, CircleLikeParticle::provider);
        event.registerSpriteSet(AniTexLibRegs.Particles.CUBE_LIKE_PARTICLE, CubeLikeParticle::provider);
        event.registerSpriteSet(AniTexLibRegs.Particles.GROUND_FLASH_PARTICLE, GroundFlashParticle::provider);
        event.registerSpriteSet(AniTexLibRegs.Particles.VIBRATION_LIKE_PARTICLE, VibrationLikeParticle::provider);
        event.registerSpriteSet(AniTexLibRegs.Particles.BURST_LIKE_PARTICLE, BurstLikeParticle::provider);
    }
}