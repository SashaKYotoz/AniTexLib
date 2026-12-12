package net.sashakyotoz.anitexlib.api.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.common.utils.MathUtils;
import org.joml.Matrix4f;

public class FxDraw {
    private static final Vec3 UP = new Vec3(0.0D, 1.0D, 0.0D);
    private static final Vec3 EAST = new Vec3(1.0D, 0.0D, 0.0D);
    private static final Vec3 SOUTH = new Vec3(0.0D, 0.0D, 1.0D);
    private static final int SINGLE_WINDING_MAX_ALPHA = 127;
    private static final LegacyRandomSource RAY_RANDOM = new LegacyRandomSource(0L);

    public static void quad(VertexConsumer consumer, Matrix4f matrix, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int colorA, int colorB, int colorC, int colorD) {
        quad(consumer, matrix, a.x, a.y, a.z, b.x, b.y, b.z, c.x, c.y, c.z, d.x, d.y, d.z, colorA, colorB, colorC, colorD);
    }

    public static void ring(VertexConsumer consumer, Matrix4f matrix, Vec3 center, Vec3 axisU, Vec3 axisV, float innerRadius, float outerRadius, int segments, int innerColor, int outerColor, float rotation) {
        double step = Math.PI * 2.0D / segments;
        double cos0 = Math.cos(rotation);
        double sin0 = Math.sin(rotation);
        for (int i = 0; i < segments; i++) {
            double a1 = rotation + (i + 1) * step;
            double cos1 = Math.cos(a1);
            double sin1 = Math.sin(a1);
            double d0x = axisU.x * cos0 + axisV.x * sin0;
            double d0y = axisU.y * cos0 + axisV.y * sin0;
            double d0z = axisU.z * cos0 + axisV.z * sin0;
            double d1x = axisU.x * cos1 + axisV.x * sin1;
            double d1y = axisU.y * cos1 + axisV.y * sin1;
            double d1z = axisU.z * cos1 + axisV.z * sin1;
            quad(consumer, matrix,
                    center.x + d0x * innerRadius, center.y + d0y * innerRadius, center.z + d0z * innerRadius,
                    center.x + d0x * outerRadius, center.y + d0y * outerRadius, center.z + d0z * outerRadius,
                    center.x + d1x * outerRadius, center.y + d1y * outerRadius, center.z + d1z * outerRadius,
                    center.x + d1x * innerRadius, center.y + d1y * innerRadius, center.z + d1z * innerRadius,
                    innerColor, outerColor, outerColor, innerColor);
            cos0 = cos1;
            sin0 = sin1;
        }
    }

    public static void flatRing(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float innerRadius, float outerRadius, int segments, int innerColor, int outerColor, float rotation) {
        ring(consumer, matrix, center, EAST, SOUTH, innerRadius, outerRadius, segments, innerColor, outerColor, rotation);
    }

    public static void runes(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float radius, int count, float size, int color, float rotation) {
        double halfWidth = size * 0.45D;
        for (int i = 0; i < count; i++) {
            double angle = rotation + i * (Math.PI * 2.0D / count);
            double rx = Math.cos(angle);
            double rz = Math.sin(angle);
            double tx = -rz;
            double tz = rx;
            double mx = center.x + rx * radius;
            double my = center.y;
            double mz = center.z + rz * radius;
            quad(consumer, matrix,
                    mx - rx * size, my, mz - rz * size,
                    mx + tx * halfWidth, my, mz + tz * halfWidth,
                    mx + rx * size, my, mz + rz * size,
                    mx - tx * halfWidth, my, mz - tz * halfWidth,
                    color, color, color, color);
        }
    }

    public static void spokes(VertexConsumer consumer, Matrix4f matrix, Vec3 center, Vec3 axisU, Vec3 axisV, int count, float innerRadius, float outerRadius, float width, int innerColor, int outerColor, float rotation) {
        for (int i = 0; i < count; i++) {
            double angle = rotation + i * (Math.PI * 2.0D / count);
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double rx = axisU.x * cos + axisV.x * sin;
            double ry = axisU.y * cos + axisV.y * sin;
            double rz = axisU.z * cos + axisV.z * sin;
            double tx = axisU.x * -sin + axisV.x * cos;
            double ty = axisU.y * -sin + axisV.y * cos;
            double tz = axisU.z * -sin + axisV.z * cos;
            float reach = (i % 2 == 0) ? outerRadius : innerRadius + (outerRadius - innerRadius) * 0.6F;
            double bx = center.x + rx * innerRadius;
            double by = center.y + ry * innerRadius;
            double bz = center.z + rz * innerRadius;
            double tipX = center.x + rx * reach;
            double tipY = center.y + ry * reach;
            double tipZ = center.z + rz * reach;
            quad(consumer, matrix,
                    bx + tx * width, by + ty * width, bz + tz * width,
                    tipX, tipY, tipZ,
                    tipX, tipY, tipZ,
                    bx - tx * width, by - ty * width, bz - tz * width,
                    innerColor, outerColor, outerColor, innerColor);
        }
    }

    public static void rays(VertexConsumer consumer, Matrix4f matrix, Vec3 center, int count, float length, float width, int coreColor, long seed, float spin) {
        RenderSystem.assertOnRenderThread();
        RAY_RANDOM.setSeed(seed);
        int tipColor = coreColor & 0x00FFFFFF;
        for (int i = 0; i < count; i++) {
            Vec3 direction = MathUtils.randomUnit(RAY_RANDOM).yRot(spin * (0.5F + RAY_RANDOM.nextFloat())).xRot(spin * 0.3F);
            float rayLength = length * (0.55F + RAY_RANDOM.nextFloat() * 0.45F);
            Vec3 side = direction.cross(Math.abs(direction.y) > 0.9D ? EAST : UP).normalize().scale(width * rayLength * 0.12F);
            Vec3 tip = center.add(direction.scale(rayLength));
            Vec3 shoulder = center.add(direction.scale(rayLength * 0.75D));
            quad(consumer, matrix, center, shoulder.add(side), tip, shoulder.subtract(side), coreColor, tipColor, tipColor, tipColor);
        }
    }

    public static void beam(VertexConsumer consumer, Matrix4f matrix, Vec3 from, Vec3 to, float radius, int startColor, int endColor) {
        Vec3 axis = to.subtract(from);
        if (axis.lengthSqr() < 1.0E-6D) {
            return;
        }
        Vec3 direction = axis.normalize();
        Vec3 sideA = direction.cross(Math.abs(direction.y) > 0.95D ? EAST : UP).normalize().scale(radius);
        Vec3 sideB = direction.cross(sideA).normalize().scale(radius);
        quad(consumer, matrix, from.add(sideA), to.add(sideA), to.subtract(sideA), from.subtract(sideA), startColor, endColor, endColor, startColor);
        quad(consumer, matrix, from.add(sideB), to.add(sideB), to.subtract(sideB), from.subtract(sideB), startColor, endColor, endColor, startColor);
    }

    public static void sphere(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float radius, int latitudeBands, int longitudeBands, int color, float shimmer, boolean upperHalfOnly) {
        int bands = upperHalfOnly ? latitudeBands / 2 : latitudeBands;
        float colorAlpha = ((color >>> 24) & 0xFF) / 255.0F;
        for (int lat = 0; lat < bands; lat++) {
            double theta0 = Math.PI * lat / latitudeBands;
            double theta1 = Math.PI * (lat + 1) / latitudeBands;
            double sinT0 = Math.sin(theta0);
            double cosT0 = Math.cos(theta0);
            double sinT1 = Math.sin(theta1);
            double cosT1 = Math.cos(theta1);
            float wave = 0.65F + 0.35F * Mth.sin(shimmer + lat * 0.9F);
            int bandColor = FxColor.argb(color, colorAlpha * wave);
            double cosP0 = 1.0D;
            double sinP0 = 0.0D;
            for (int lon = 0; lon < longitudeBands; lon++) {
                double phi1 = Math.PI * 2.0D * (lon + 1) / longitudeBands;
                double cosP1 = Math.cos(phi1);
                double sinP1 = Math.sin(phi1);
                quad(consumer, matrix,
                        center.x + sinT0 * cosP0 * radius, center.y + cosT0 * radius, center.z + sinT0 * sinP0 * radius,
                        center.x + sinT1 * cosP0 * radius, center.y + cosT1 * radius, center.z + sinT1 * sinP0 * radius,
                        center.x + sinT1 * cosP1 * radius, center.y + cosT1 * radius, center.z + sinT1 * sinP1 * radius,
                        center.x + sinT0 * cosP1 * radius, center.y + cosT0 * radius, center.z + sinT0 * sinP1 * radius,
                        bandColor, bandColor, bandColor, bandColor);
                cosP0 = cosP1;
                sinP0 = sinP1;
            }
        }
    }

    public static void rimDome(VertexConsumer consumer, Matrix4f matrix, Vec3 center, float radius, int bands, int segments, Vec3 eye, int color, float shimmer) {
        float baseAlpha = ((color >>> 24) & 0xFF) / 255.0F;
        for (int lat = 0; lat < bands; lat++) {
            double theta0 = Math.PI * 0.5D * lat / bands;
            double theta1 = Math.PI * 0.5D * (lat + 1) / bands;
            double sinT0 = Math.sin(theta0);
            double cosT0 = Math.cos(theta0);
            double sinT1 = Math.sin(theta1);
            double cosT1 = Math.cos(theta1);
            float alpha = baseAlpha * (0.75F + 0.25F * Mth.sin(shimmer + lat * 0.9F));
            double cosP0 = 1.0D;
            double sinP0 = 0.0D;
            for (int lon = 0; lon < segments; lon++) {
                double phi1 = Math.PI * 2.0D * (lon + 1) / segments;
                double cosP1 = Math.cos(phi1);
                double sinP1 = Math.sin(phi1);
                double ax = center.x + sinT0 * cosP0 * radius;
                double ay = center.y + cosT0 * radius;
                double az = center.z + sinT0 * sinP0 * radius;
                double bx = center.x + sinT1 * cosP0 * radius;
                double by = center.y + cosT1 * radius;
                double bz = center.z + sinT1 * sinP0 * radius;
                double cx = center.x + sinT1 * cosP1 * radius;
                double cy = center.y + cosT1 * radius;
                double cz = center.z + sinT1 * sinP1 * radius;
                double dx = center.x + sinT0 * cosP1 * radius;
                double dy = center.y + cosT0 * radius;
                double dz = center.z + sinT0 * sinP1 * radius;
                quad(consumer, matrix, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz,
                        rimColor(color, alpha, ax, ay, az, center, eye),
                        rimColor(color, alpha, bx, by, bz, center, eye),
                        rimColor(color, alpha, cx, cy, cz, center, eye),
                        rimColor(color, alpha, dx, dy, dz, center, eye));
                cosP0 = cosP1;
                sinP0 = sinP1;
            }
        }
    }

    private static int rimColor(int color, float alpha, double px, double py, double pz, Vec3 center, Vec3 eye) {
        double nx = px - center.x;
        double ny = py - center.y;
        double nz = pz - center.z;
        double vx = eye.x - px;
        double vy = eye.y - py;
        double vz = eye.z - pz;
        double lengths = Math.sqrt(nx * nx + ny * ny + nz * nz) * Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (lengths < 1.0E-6D) {
            return FxColor.argb(color, 0.0F);
        }
        float facing = (float) Math.abs((nx * vx + ny * vy + nz * vz) / lengths);
        float rim = 1.0F - facing;
        return FxColor.argb(color, alpha * rim * rim * rim);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             double ax, double ay, double az, double bx, double by, double bz,
                             double cx, double cy, double cz, double dx, double dy, double dz,
                             int colorA, int colorB, int colorC, int colorD) {
        if ((colorA | colorB | colorC | colorD) >>> 24 == 0) {
            return;
        }
        if (alphaOf(colorA) <= SINGLE_WINDING_MAX_ALPHA && alphaOf(colorB) <= SINGLE_WINDING_MAX_ALPHA
                && alphaOf(colorC) <= SINGLE_WINDING_MAX_ALPHA && alphaOf(colorD) <= SINGLE_WINDING_MAX_ALPHA) {
            vertex(consumer, matrix, ax, ay, az, doubled(colorA));
            vertex(consumer, matrix, bx, by, bz, doubled(colorB));
            vertex(consumer, matrix, cx, cy, cz, doubled(colorC));
            vertex(consumer, matrix, dx, dy, dz, doubled(colorD));
            return;
        }
        vertex(consumer, matrix, ax, ay, az, colorA);
        vertex(consumer, matrix, bx, by, bz, colorB);
        vertex(consumer, matrix, cx, cy, cz, colorC);
        vertex(consumer, matrix, dx, dy, dz, colorD);
        vertex(consumer, matrix, dx, dy, dz, colorD);
        vertex(consumer, matrix, cx, cy, cz, colorC);
        vertex(consumer, matrix, bx, by, bz, colorB);
        vertex(consumer, matrix, ax, ay, az, colorA);
    }

    private static int alphaOf(int argb) {
        return (argb >>> 24) & 0xFF;
    }

    private static int doubled(int argb) {
        return (alphaOf(argb) * 2) << 24 | (argb & 0xFFFFFF);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, double x, double y, double z, int argb) {
        consumer.vertex(matrix, (float) x, (float) y, (float) z)
                .color((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, (argb >>> 24) & 0xFF)
                .endVertex();
    }
}
