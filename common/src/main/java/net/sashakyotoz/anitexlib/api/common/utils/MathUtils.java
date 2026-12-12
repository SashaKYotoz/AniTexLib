package net.sashakyotoz.anitexlib.api.common.utils;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class MathUtils {
    public static double getOscillatingValue(int tickCount,int periodInSeconds) {
        double phase = (2 * Math.PI * (tickCount % (periodInSeconds*20))) / (periodInSeconds*20);
        return 0.5 * (1 + Math.sin(phase));
    }
    public static float simpleAlphaFunction(float intensity, float pAgeInTicks) {
        intensity = intensity <= 0 ? 0.1F : intensity;
        return Math.max(0.0F, Mth.cos(pAgeInTicks * intensity) * 0.5F);
    }

    public static float oscillate(int tickCount, int periodInSeconds) {
        return (float) (0.5F * (1 + Math.sin(oscillationPhase(tickCount, periodInSeconds))));
    }

    public static float oscillateCos(int tickCount, int periodInSeconds) {
        return (float) (0.5F * (1 + Math.cos(oscillationPhase(tickCount, periodInSeconds))));
    }

    public static float oscillateSigned(int tickCount, int periodInSeconds) {
        return (float) (0.5F * Math.sin(oscillationPhase(tickCount, periodInSeconds)));
    }

    public static float pulse(float time, float speed, float min, float max) {
        return min + (max - min) * (0.5F + 0.5F * Mth.sin(time * speed));
    }

    public static float inverseClamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, 1.0F - value));
    }

    public static float easeOutQuad(float progress) {
        return 1.0F - (1.0F - progress) * (1.0F - progress);
    }

    public static float fadeInOut(float ticks, float duration, float fadeInTicks, float fadeOutTicks) {
        return Mth.clamp(ticks / fadeInTicks, 0.0F, 1.0F) * Mth.clamp((duration - ticks) / fadeOutTicks, 0.0F, 1.0F);
    }

    public static Vec3 randomUnit(RandomSource random) {
        double theta = random.nextDouble() * Math.PI * 2.0D;
        double z = random.nextDouble() * 2.0D - 1.0D;
        double r = Math.sqrt(1.0D - z * z);
        return new Vec3(r * Math.cos(theta), z, r * Math.sin(theta));
    }

    private static double oscillationPhase(int tickCount, int periodInSeconds) {
        int periodInTicks = periodInSeconds * 20;
        return (2 * Math.PI * (tickCount % periodInTicks)) / periodInTicks;
    }
}