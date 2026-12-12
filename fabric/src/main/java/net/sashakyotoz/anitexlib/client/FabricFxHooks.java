package net.sashakyotoz.anitexlib.client;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.entity.EntityType;
import net.sashakyotoz.anitexlib.api.client.gui.ScreenOverlays;
import net.sashakyotoz.anitexlib.client.fx.FxDevCommand;
import net.sashakyotoz.anitexlib.client.fx.FxDevSamples;
import net.sashakyotoz.anitexlib.client.fx.FxRenderDispatcher;
import net.sashakyotoz.anitexlib.platform.Services;

public class FabricFxHooks {
    public static void register() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> FxRenderDispatcher.onEntityLoad(entity));
        ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> FxRenderDispatcher.onEntityUnload(entity));
        WorldRenderEvents.AFTER_ENTITIES.register(context -> FxRenderDispatcher.render(context.camera(), context.tickCounter().getGameTimeDeltaPartialTick(false)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FxRenderDispatcher.clear());
        HudRenderCallback.EVENT.register((graphics, deltaTracker) -> ScreenOverlays.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(false)));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (entityType == EntityType.ZOMBIE && renderer instanceof ZombieRenderer zombieRenderer) {
                FxDevSamples.zombieLayers(zombieRenderer).forEach(helper::register);
            }
        });
        if (Services.PLATFORM.isDevelopmentEnvironment()) {
            ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(devCommand()));
        }
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> devCommand() {
        RequiredArgumentBuilder<FabricClientCommandSource, String> color = ClientCommandManager.argument("color", StringArgumentType.word())
                .executes(context -> send(context, FxDevCommand.play(StringArgumentType.getString(context, "effect"), FloatArgumentType.getFloat(context, "radius"), StringArgumentType.getString(context, "color"))));
        RequiredArgumentBuilder<FabricClientCommandSource, Float> radius = ClientCommandManager.argument("radius", FloatArgumentType.floatArg(0.05F, 64.0F))
                .executes(context -> send(context, FxDevCommand.play(StringArgumentType.getString(context, "effect"), FloatArgumentType.getFloat(context, "radius"), null)))
                .then(color);
        RequiredArgumentBuilder<FabricClientCommandSource, String> effect = ClientCommandManager.argument("effect", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(FxDevCommand.effectNames(), builder))
                .executes(context -> send(context, FxDevCommand.play(StringArgumentType.getString(context, "effect"), Float.NaN, null)))
                .then(radius);
        LiteralArgumentBuilder<FabricClientCommandSource> fx = ClientCommandManager.literal("fx")
                .then(ClientCommandManager.literal("clear").executes(context -> send(context, FxDevCommand.clear())))
                .then(ClientCommandManager.literal("stats").executes(context -> send(context, FxDevCommand.stats())))
                .then(effect);
        RequiredArgumentBuilder<FabricClientCommandSource, String> trailBlend = ClientCommandManager.argument("blend", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(new String[]{"tint", "glow"}, builder))
                .executes(context -> send(context, FxDevCommand.playTrail(StringArgumentType.getString(context, "preset"), StringArgumentType.getString(context, "color"), StringArgumentType.getString(context, "blend"))));
        RequiredArgumentBuilder<FabricClientCommandSource, String> trailColor = ClientCommandManager.argument("color", StringArgumentType.word())
                .executes(context -> send(context, FxDevCommand.playTrail(StringArgumentType.getString(context, "preset"), StringArgumentType.getString(context, "color"), null)))
                .then(trailBlend);
        RequiredArgumentBuilder<FabricClientCommandSource, String> trailPreset = ClientCommandManager.argument("preset", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(FxDevCommand.trailNames(), builder))
                .executes(context -> send(context, FxDevCommand.playTrail(StringArgumentType.getString(context, "preset"), null, null)))
                .then(trailColor);
        RequiredArgumentBuilder<FabricClientCommandSource, String> particleDemo = ClientCommandManager.argument("demo", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(FxDevCommand.particleNames(), builder))
                .executes(context -> send(context, FxDevCommand.playParticles(StringArgumentType.getString(context, "demo"), null)))
                .then(ClientCommandManager.argument("color", StringArgumentType.word())
                        .executes(context -> send(context, FxDevCommand.playParticles(StringArgumentType.getString(context, "demo"), StringArgumentType.getString(context, "color")))));
        return ClientCommandManager.literal("anitexlib").then(fx).then(ClientCommandManager.literal("trail").then(trailPreset)).then(ClientCommandManager.literal("particles").then(particleDemo));
    }

    private static int send(CommandContext<FabricClientCommandSource> context, FxDevCommand.Result result) {
        if (result.success()) {
            context.getSource().sendFeedback(result.message());
            return 1;
        }
        context.getSource().sendError(result.message());
        return 0;
    }
}
