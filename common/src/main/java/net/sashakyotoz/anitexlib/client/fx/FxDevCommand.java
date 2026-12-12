package net.sashakyotoz.anitexlib.client.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.particle.options.BurstLikeParticleOption;
import net.sashakyotoz.anitexlib.api.client.particle.options.GroundFlashParticleOption;
import net.sashakyotoz.anitexlib.api.client.particle.options.VibrationLikeParticleOption;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArc;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArcs;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.anitexlib.api.common.particle.ParticleColors;
import net.sashakyotoz.anitexlib.api.common.particle.ParticleShapes;
import net.sashakyotoz.anitexlib.api.common.particle.ParticleSink;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collection;
import java.util.List;

@ApiStatus.Internal
public class FxDevCommand {
    public static final int DEFAULT_TRAIL_COLOR = 0xC8102E;
    private static final List<String> PARTICLE_DEMOS = List.of("ring", "vertical_ring", "line", "converge", "burst", "helix", "column", "dome", "motes", "ground_flash", "vibration_like", "vibration_rainbow", "burst_like", "burst_ring");

    public static Collection<String> effectNames() {
        return FxDevEffects.EFFECTS.keySet();
    }

    public static Result play(String name, float radius, String color) {
        FxDevEffects.DevEffect effect = FxDevEffects.EFFECTS.get(name);
        if (effect == null) {
            return Result.failure(Component.literal("Unknown effect '" + name + "'. Known: " + String.join(", ", effectNames())));
        }
        int rgb = effect.defaultColor();
        if (color != null) {
            try {
                rgb = Integer.parseInt(color.startsWith("#") ? color.substring(1) : color, 16) & 0xFFFFFF;
            } catch (NumberFormatException exception) {
                return Result.failure(Component.literal("Colour must be hex RGB, for example 9B4DFF"));
            }
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return Result.failure(Component.literal("No level loaded"));
        }
        float effectRadius = Float.isNaN(radius) ? effect.defaultRadius() : radius;
        Vec3 position = targetPosition(minecraft);
        FxInstances.play(effect, position, minecraft.level.getGameTime(), effectRadius, rgb);
        return Result.success(Component.literal("Playing " + name + " for " + effect.durationTicks() + " ticks, radius " + effectRadius + ", colour " + String.format("%06X", rgb)));
    }

    public static Collection<String> trailNames() {
        return SwingArcs.byName().keySet();
    }

    public static Result playTrail(String name, String color, String blend) {
        SwingArc arc = SwingArcs.byName().get(name);
        if (arc == null) {
            return Result.failure(Component.literal("Unknown trail '" + name + "'. Known: " + String.join(", ", trailNames())));
        }
        int rgb = DEFAULT_TRAIL_COLOR;
        if (color != null) {
            try {
                rgb = Integer.parseInt(color.startsWith("#") ? color.substring(1) : color, 16) & 0xFFFFFF;
            } catch (NumberFormatException exception) {
                return Result.failure(Component.literal("Colour must be hex RGB, for example C8102E"));
            }
        }
        boolean glow = "glow".equalsIgnoreCase(blend);
        if (blend != null && !glow && !"tint".equalsIgnoreCase(blend)) {
            return Result.failure(Component.literal("Blend must be glow or tint"));
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return Result.failure(Component.literal("No player"));
        }
        EntityTrails.play(minecraft.player, arc, glow ? TrailStyle.glow(rgb) : TrailStyle.tint(rgb), minecraft.player.getMainArm() == HumanoidArm.LEFT);
        return Result.success(Component.literal("Playing trail " + name + " (" + (glow ? "glow" : "tint") + ", " + String.format("%06X", rgb) + "); press F5 to watch it in third person"));
    }

    public static Collection<String> particleNames() {
        return PARTICLE_DEMOS;
    }

    public static Result playParticles(String name, String color) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return Result.failure(Component.literal("No level loaded"));
        }
        int rgb = DEFAULT_TRAIL_COLOR;
        if (color != null) {
            try {
                rgb = Integer.parseInt(color.startsWith("#") ? color.substring(1) : color, 16) & 0xFFFFFF;
            } catch (NumberFormatException exception) {
                return Result.failure(Component.literal("Colour must be hex RGB, for example C8102E"));
            }
        }
        ClientLevel level = minecraft.level;
        ParticleSink sink = ParticleSink.of(level);
        RandomSource random = level.getRandom();
        Vec3 center = targetPosition(minecraft).add(0.0D, 0.1D, 0.0D);
        ParticleOptions dust = ParticleColors.dust(rgb, 1.0F);
        Vec3 chest = minecraft.player.position().add(0.0D, 1.0D, 0.0D);
        switch (name) {
            case "ring" -> ParticleShapes.ring(sink, dust, center, 3.0D, 48, 0.05D, 0.0D);
            case "vertical_ring" -> ParticleShapes.verticalRing(sink, dust, center.add(0.0D, 2.0D, 0.0D), minecraft.player.getLookAngle(), 2.0D, 32, 0.0D);
            case "line" -> ParticleShapes.line(sink, dust, center, chest, 0.25D, 0.0D);
            case "converge" -> ParticleShapes.converge(sink, random, ParticleTypes.PORTAL, center.add(0.0D, 1.0D, 0.0D), 2.0D, 48);
            case "burst" -> ParticleShapes.burst(sink, random, ParticleColors.fade(rgb, 0xFFFFFF, 1.2F), center.add(0.0D, 1.0D, 0.0D), 48, 0.4D);
            case "helix" -> {
                for (int tick = 0; tick < 40; tick++) {
                    ParticleShapes.helix(sink, dust, center, 1.2D, 3.0D, tick, 3, 40);
                }
            }
            case "column" -> ParticleShapes.column(sink, random, dust, center, 1.5D, 48, 0.15D);
            case "dome" -> ParticleShapes.dome(sink, random, dust, center, 3.0D, 96);
            case "motes" -> ParticleShapes.motes(sink, random, dust, center, 3.0D, 2.0D, 48, 0.02D);
            case "ground_flash" -> sink.add(GroundFlashParticleOption.of(rgb), center.x, center.y, center.z, 0.0D, 0.0D, 0.0D);
            case "vibration_like" -> sink.add(VibrationLikeParticleOption.of(new BlockPositionSource(minecraft.player.blockPosition().above()), 20, rgb, VibrationLikeParticleOption.LIGHT_SIZE),
                    center.x, center.y + 1.0D, center.z, 0.0D, 0.0D, 0.0D);
            case "vibration_rainbow" -> sink.add(VibrationLikeParticleOption.rainbow(new BlockPositionSource(minecraft.player.blockPosition().above()), 20, VibrationLikeParticleOption.LIGHT_SIZE),
                    center.x, center.y + 1.0D, center.z, 0.0D, 0.0D, 0.0D);
            case "burst_like" -> sink.add(BurstLikeParticleOption.of(rgb, 1.0F, BurstLikeParticleOption.DEFAULT_LIFETIME), center.x, center.y + 1.0D, center.z, 0.0D, 0.0D, 0.0D);
            case "burst_ring" -> ParticleShapes.ring(sink, BurstLikeParticleOption.of(rgb), center.add(0.0D, 0.5D, 0.0D), 0.5D, 16, 0.35D, 0.05D);
            default -> {
                return Result.failure(Component.literal("Unknown particle demo '" + name + "'. Known: " + String.join(", ", PARTICLE_DEMOS)));
            }
        }
        return Result.success(Component.literal("Spawned " + name));
    }

    public static Result clear() {
        FxInstances.clear();
        EntityTrails.clearAll();
        return Result.success(Component.literal("Cleared FX instances"));
    }

    public static Result stats() {
        return Result.success(Component.literal(FxRenderDispatcher.stats()));
    }

    private static Vec3 targetPosition(Minecraft minecraft) {
        HitResult hit = minecraft.hitResult;
        if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            return Vec3.atBottomCenterOf(blockHit.getBlockPos().above());
        }
        Vec3 look = minecraft.player.getLookAngle();
        return minecraft.player.position().add(look.x * 8.0D, 0.0D, look.z * 8.0D);
    }

    public record Result(boolean success, Component message) {
        static Result success(Component message) {
            return new Result(true, message);
        }

        static Result failure(Component message) {
            return new Result(false, message);
        }
    }
}
