package net.sashakyotoz.anitexlib.api.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.common.utils.MathUtils;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class FxEffects {
    public static final int WHITE = 0xFFFFFF;
    private static final Vec3 AXIS_U = new Vec3(1.0D, 0.0D, 0.0D);
    private static final Vec3 AXIS_V = new Vec3(0.0D, 0.0D, 1.0D);

    public static void shockwave(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float ageTicks, ShockwaveStyle style) {
        if (ageTicks < 0.0F || ageTicks > style.durationTicks()) {
            return;
        }
        float progress = ageTicks / style.durationTicks();
        float radius = style.easeOut()
                ? style.startRadius() + style.maxRadius() * MathUtils.easeOutQuad(progress)
                : style.startRadius() + progress * style.maxRadius();
        float alpha = (1.0F - progress) * style.peakAlpha();
        FxDraw.flatRing(consumer, matrix, center, Math.max(0.0F, radius - style.band()), radius, style.segments(), FxColor.argb(style.color(), 0.0F), FxColor.argb(style.color(), alpha), 0.0F);
        if (style.edgeWidth() > 0.0F) {
            FxDraw.flatRing(consumer, matrix, center, radius, radius + style.edgeWidth(), style.segments(), FxColor.argb(style.edgeColor(), alpha * style.edgeAlpha()), FxColor.argb(style.color(), 0.0F), 0.0F);
        }
    }

    public static void deathRays(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float progress, long seed, float time, DeathRaysStyle style) {
        int count = style.minCount() + (int) (progress * style.countGain());
        float fade = progress > 0.9F ? (1.0F - progress) * 10.0F : 1.0F;
        FxDraw.rays(consumer, matrix, center, count, (1.0F + progress * style.lengthGain()) * style.scale(), 1.0F, FxColor.argb(style.color(), style.alpha() * fade), seed, time * style.spin());
    }

    public static void summoningCircle(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float alpha, float time, SummoningCircleStyle style) {
        float k = style.radius() / 3.0F;
        float spin = time * style.spin();
        FxDraw.flatRing(consumer, matrix, center, 2.75F * k, 3.0F * k, 64, FxColor.argb(style.primary(), 0.9F * alpha), FxColor.argb(style.secondary(), 0.2F * alpha), spin);
        FxDraw.flatRing(consumer, matrix, center, 1.6F * k, 1.72F * k, 48, FxColor.argb(style.highlight(), 0.8F * alpha), FxColor.argb(style.primary(), 0.4F * alpha), -spin);
        FxDraw.runes(consumer, matrix, center, 2.2F * k, style.runeCount(), 0.28F * k, FxColor.argb(style.highlight(), 0.85F * alpha), -spin * 1.5F);
        FxDraw.spokes(consumer, matrix, center, AXIS_U, AXIS_V, style.spokeCount(), 1.75F * k, 2.7F * k, 0.04F * k, FxColor.argb(style.primary(), 0.5F * alpha), FxColor.argb(style.primary(), 0.0F), spin * 0.5F);
    }

    public static void pillarFlash(VertexConsumer consumer, Matrix4f matrix, Vec3 base, float progress, PillarStyle style) {
        float pillar = 1.0F - progress;
        if (pillar <= 0.0F) {
            return;
        }
        FxDraw.beam(consumer, matrix, base, base.add(0.0D, style.height(), 0.0D), style.radius() * pillar, FxColor.argb(style.color(), style.alpha() * pillar), FxColor.argb(style.fadeColor(), 0.0F));
    }

    public static void chargeOrb(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float charge, float time, long seed, ChargeOrbStyle style) {
        FxDraw.sphere(consumer, matrix, center, style.minRadius() + style.radiusGain() * charge, style.latitudeBands(), style.longitudeBands(),
                FxColor.argb(style.color(), style.minAlpha() + style.alphaGain() * charge), time * style.shimmerSpeed(), false);
        int rays = style.minRays() + (int) (charge * style.rayGain());
        if (rays > 0) {
            FxDraw.rays(consumer, matrix, center, rays, style.minRayLength() + style.rayLengthGain() * charge, 1.0F,
                    FxColor.argb(style.rayColor(), style.minRayAlpha() + style.rayAlphaGain() * charge), seed, time * style.raySpin());
        }
    }

    public static void layeredBeam(VertexConsumer consumer, Matrix4f matrix, Vec3 origin, Vec3 end, @Nullable Vec3 secondEnd, float time, long impactSeed, LayeredBeamStyle style) {
        float pulse = MathUtils.pulse(time, 1.7F, 0.8F, 1.0F);
        float w = style.widthScale();
        FxDraw.beam(consumer, matrix, origin, end, 0.09F * w * pulse, FxColor.argb(style.core(), 0.95F), FxColor.argb(style.corona(), 0.9F));
        FxDraw.beam(consumer, matrix, origin, end, 0.28F * w * pulse, FxColor.argb(style.corona(), 0.55F), FxColor.argb(style.shade(), 0.5F));
        FxDraw.beam(consumer, matrix, origin, end, 0.6F * w * pulse, FxColor.argb(style.shade(), 0.22F), FxColor.argb(style.shade(), 0.15F));
        FxDraw.sphere(consumer, matrix, end, 0.45F * w * pulse, 8, 12, FxColor.argb(style.corona(), 0.5F), time, false);
        FxDraw.rays(consumer, matrix, end, 8, 1.4F * w, 1.0F, FxColor.argb(style.corona(), 0.6F), impactSeed, 0.0F);
        if (secondEnd != null) {
            FxDraw.beam(consumer, matrix, origin, secondEnd, 0.09F * w * pulse, FxColor.argb(style.core(), 0.95F), FxColor.argb(style.corona(), 0.9F));
            FxDraw.beam(consumer, matrix, origin, secondEnd, 0.28F * w * pulse, FxColor.argb(style.corona(), 0.55F), FxColor.argb(style.shade(), 0.5F));
            FxDraw.sphere(consumer, matrix, secondEnd, 0.45F * w * pulse, 8, 12, FxColor.argb(style.corona(), 0.5F), time, false);
        }
    }

    public static float ringTrainRadius(RingTrainStyle style, int ring, float elapsedTicks) {
        float elapsed = elapsedTicks - style.startTicks()[ring];
        if (elapsed < 0.0F) {
            return -1.0F;
        }
        double radius = style.minRadius() + elapsed * style.speed();
        return radius > style.maxRadius() ? -1.0F : (float) radius;
    }

    public static void ringTrain(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float elapsedTicks, RingTrainStyle style) {
        for (int ring = 0; ring < style.startTicks().length; ring++) {
            float radius = ringTrainRadius(style, ring, elapsedTicks);
            if (radius > 0.0F) {
                float fade = 1.0F - radius / (float) style.maxRadius() * 0.6F;
                FxDraw.flatRing(consumer, matrix, center, Math.max(0.0F, radius - 0.7F), radius, 64, FxColor.argb(style.shade(), 0.0F), FxColor.argb(style.color(), 0.85F * fade), 0.0F);
                FxDraw.flatRing(consumer, matrix, center, radius, radius + 0.25F, 64, FxColor.argb(style.edge(), 0.7F * fade), FxColor.argb(style.shade(), 0.0F), 0.0F);
            }
        }
    }

    public static void landingTelegraph(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float progress, float time, TelegraphStyle style) {
        float r = style.radius();
        float shrinking = r * (1.0F - progress);
        FxDraw.flatRing(consumer, matrix, center, r - 0.25F, r, 64, FxColor.argb(style.shade(), 0.85F), FxColor.argb(style.color(), 0.85F), time * 0.02F);
        FxDraw.flatRing(consumer, matrix, center, Math.max(0.0F, shrinking - 0.35F), shrinking, 64, FxColor.argb(style.color(), 0.0F), FxColor.argb(style.color(), 0.7F), 0.0F);
        FxDraw.flatRing(consumer, matrix, center, 0.0F, r, 64, FxColor.argb(style.shade(), 0.12F * progress), FxColor.argb(style.shade(), 0.04F), 0.0F);
    }

    public static void areaTelegraph(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float charge, float time, TelegraphStyle style) {
        float r = style.radius();
        FxDraw.flatRing(consumer, matrix, center, r - 0.3F, r, 64, FxColor.argb(style.shade(), 0.8F * charge), FxColor.argb(style.color(), 0.9F * charge), time * 0.04F);
        FxDraw.flatRing(consumer, matrix, center, 0.0F, r * charge, 64, FxColor.argb(style.color(), 0.05F), FxColor.argb(style.color(), 0.3F * charge), 0.0F);
        FxDraw.runes(consumer, matrix, center, r - 1.1F, 12, 0.35F, FxColor.argb(style.color(), 0.75F * charge), -time * 0.04F);
    }

    public static void shieldDome(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float radius, float appear, float time, Vec3 eye, ShieldStyle style) {
        FxDraw.rimDome(consumer, matrix, center, radius * (0.9F + 0.1F * appear), 8, 24, eye, FxColor.argb(style.color(), 0.55F * appear), time * 0.4F);
        FxDraw.flatRing(consumer, matrix, center.add(0.0D, 0.08D, 0.0D), radius - 0.15F, radius + 0.1F, 48, FxColor.argb(style.color(), 0.8F * appear), FxColor.argb(style.shade(), 0.0F), time * 0.05F);
    }

    public static void tether(VertexConsumer consumer, Matrix4f matrix, Vec3 from, Vec3 to, float time, float phase, TetherStyle style) {
        float flicker = MathUtils.pulse(time + phase, 0.45F, 0.3F, 0.65F);
        FxDraw.beam(consumer, matrix, from, to, 0.035F, FxColor.argb(style.highlight(), flicker), FxColor.argb(style.primary(), flicker * 0.6F));
        FxDraw.beam(consumer, matrix, from, to, 0.12F, FxColor.argb(style.primary(), flicker * 0.25F), FxColor.argb(style.secondary(), 0.05F));
    }

    public record ShockwaveStyle(int color, int edgeColor, float startRadius, float maxRadius, float durationTicks, float band,
                                 float edgeWidth, float peakAlpha, float edgeAlpha, boolean easeOut, int segments) {
        public static ShockwaveStyle of(float maxRadius, int color) {
            return new ShockwaveStyle(color, WHITE, 0.5F, maxRadius, 12.0F, 0.9F, 0.25F, 0.85F, 0.8F, true, 48);
        }

        public static ShockwaveStyle expandingRing(float distance, int color) {
            return new ShockwaveStyle(color, WHITE, 1.0F, distance, 12.0F, 0.8F, 0.0F, 0.8F, 0.0F, false, 48);
        }
    }

    public record DeathRaysStyle(int color, float scale, int minCount, float countGain, float lengthGain, float alpha, float spin) {
        public static DeathRaysStyle of(int color, float scale) {
            return new DeathRaysStyle(color, scale, 6, 22.0F, 6.0F, 0.9F, 0.01F);
        }
    }

    public record SummoningCircleStyle(int primary, int secondary, int highlight, float radius, int runeCount, int spokeCount, float spin) {
        public static SummoningCircleStyle of(int primary, int secondary, int highlight) {
            return new SummoningCircleStyle(primary, secondary, highlight, 3.0F, 8, 16, 0.03F);
        }
    }

    public record PillarStyle(int color, int fadeColor, float height, float radius, float alpha) {
        public static PillarStyle of(int color, int fadeColor) {
            return new PillarStyle(color, fadeColor, 4.0F, 0.35F, 0.7F);
        }
    }

    public record ChargeOrbStyle(int color, float minRadius, float radiusGain, int latitudeBands, int longitudeBands,
                                 float minAlpha, float alphaGain, float shimmerSpeed,
                                 int rayColor, int minRays, float rayGain, float minRayLength, float rayLengthGain,
                                 float minRayAlpha, float rayAlphaGain, float raySpin) {
        public static ChargeOrbStyle orb(int color, float minRadius, float radiusGain, float minAlpha, float alphaGain, float shimmerSpeed) {
            return new ChargeOrbStyle(color, minRadius, radiusGain, 8, 12, minAlpha, alphaGain, shimmerSpeed, color, 0, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        }

        public ChargeOrbStyle withBands(int latitude, int longitude) {
            return new ChargeOrbStyle(color, minRadius, radiusGain, latitude, longitude, minAlpha, alphaGain, shimmerSpeed, rayColor, minRays, rayGain, minRayLength, rayLengthGain, minRayAlpha, rayAlphaGain, raySpin);
        }

        public ChargeOrbStyle withRays(int color, int minRays, float rayGain, float minLength, float lengthGain, float minAlpha, float alphaGain, float spin) {
            return new ChargeOrbStyle(this.color, minRadius, radiusGain, latitudeBands, longitudeBands, this.minAlpha, this.alphaGain, shimmerSpeed, color, minRays, rayGain, minLength, lengthGain, minAlpha, alphaGain, spin);
        }
    }

    public record LayeredBeamStyle(int core, int corona, int shade, float widthScale) {
        public static LayeredBeamStyle of(int corona, int shade) {
            return new LayeredBeamStyle(WHITE, corona, shade, 1.0F);
        }
    }

    public record RingTrainStyle(int color, int edge, int shade, int[] startTicks, double speed, double minRadius, double maxRadius) {
        public static RingTrainStyle of(int color, int shade) {
            return new RingTrainStyle(color, WHITE, shade, new int[]{20, 34}, 0.45D, 1.5D, 16.0D);
        }
    }

    public record TelegraphStyle(int color, int shade, float radius) {
        public static TelegraphStyle of(int color, int shade, float radius) {
            return new TelegraphStyle(color, shade, radius);
        }
    }

    public record ShieldStyle(int color, int shade) {
    }

    public record TetherStyle(int primary, int secondary, int highlight) {
    }
}
