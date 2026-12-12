package net.sashakyotoz.anitexlib.client;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sashakyotoz.anitexlib.Constants;
import net.sashakyotoz.anitexlib.client.fx.FxDevCommand;
import net.sashakyotoz.anitexlib.client.fx.FxRenderDispatcher;
import net.sashakyotoz.anitexlib.platform.Services;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ForgeFxEvents {
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            FxRenderDispatcher.onEntityLoad(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            FxRenderDispatcher.onEntityUnload(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            FxRenderDispatcher.render(event.getPoseStack(), event.getCamera(), event.getPartialTick());
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        FxRenderDispatcher.clear();
    }

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        if (!Services.PLATFORM.isDevelopmentEnvironment()) {
            return;
        }
        event.getDispatcher().register(devCommand());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> devCommand() {
        RequiredArgumentBuilder<CommandSourceStack, String> color = Commands.argument("color", StringArgumentType.word())
                .executes(context -> send(context, FxDevCommand.play(StringArgumentType.getString(context, "effect"), FloatArgumentType.getFloat(context, "radius"), StringArgumentType.getString(context, "color"))));
        RequiredArgumentBuilder<CommandSourceStack, Float> radius = Commands.argument("radius", FloatArgumentType.floatArg(0.05F, 64.0F))
                .executes(context -> send(context, FxDevCommand.play(StringArgumentType.getString(context, "effect"), FloatArgumentType.getFloat(context, "radius"), null)))
                .then(color);
        RequiredArgumentBuilder<CommandSourceStack, String> effect = Commands.argument("effect", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(FxDevCommand.effectNames(), builder))
                .executes(context -> send(context, FxDevCommand.play(StringArgumentType.getString(context, "effect"), Float.NaN, null)))
                .then(radius);
        LiteralArgumentBuilder<CommandSourceStack> fx = Commands.literal("fx")
                .then(Commands.literal("clear").executes(context -> send(context, FxDevCommand.clear())))
                .then(Commands.literal("stats").executes(context -> send(context, FxDevCommand.stats())))
                .then(effect);
        RequiredArgumentBuilder<CommandSourceStack, String> trailBlend = Commands.argument("blend", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(new String[]{"tint", "glow"}, builder))
                .executes(context -> send(context, FxDevCommand.playTrail(StringArgumentType.getString(context, "preset"), StringArgumentType.getString(context, "color"), StringArgumentType.getString(context, "blend"))));
        RequiredArgumentBuilder<CommandSourceStack, String> trailColor = Commands.argument("color", StringArgumentType.word())
                .executes(context -> send(context, FxDevCommand.playTrail(StringArgumentType.getString(context, "preset"), StringArgumentType.getString(context, "color"), null)))
                .then(trailBlend);
        RequiredArgumentBuilder<CommandSourceStack, String> trailPreset = Commands.argument("preset", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(FxDevCommand.trailNames(), builder))
                .executes(context -> send(context, FxDevCommand.playTrail(StringArgumentType.getString(context, "preset"), null, null)))
                .then(trailColor);
        RequiredArgumentBuilder<CommandSourceStack, String> particleDemo = Commands.argument("demo", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(FxDevCommand.particleNames(), builder))
                .executes(context -> send(context, FxDevCommand.playParticles(StringArgumentType.getString(context, "demo"), null)))
                .then(Commands.argument("color", StringArgumentType.word())
                        .executes(context -> send(context, FxDevCommand.playParticles(StringArgumentType.getString(context, "demo"), StringArgumentType.getString(context, "color")))));
        return Commands.literal("anitexlib").then(fx).then(Commands.literal("trail").then(trailPreset)).then(Commands.literal("particles").then(particleDemo));
    }

    private static int send(CommandContext<CommandSourceStack> context, FxDevCommand.Result result) {
        if (result.success()) {
            context.getSource().sendSuccess(result::message, false);
            return 1;
        }
        context.getSource().sendFailure(result.message());
        return 0;
    }
}
