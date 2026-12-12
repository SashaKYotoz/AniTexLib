package net.sashakyotoz.anitexlib.api.client.fx.trail;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import org.joml.Matrix4f;

class TrailGeometry {
    static Basis basis(float yawDegrees, SwingArc arc, boolean mirrored) {
        double yaw = Math.toRadians(yawDegrees);
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double lx = fz;
        double lz = -fx;
        double pitch = Math.toRadians(arc.pitch());
        double roll = Math.toRadians(arc.roll());
        double cosP = Math.cos(pitch);
        double sinP = Math.sin(pitch);
        double ux = fx * cosP;
        double uy = sinP;
        double uz = fz * cosP;
        double nx = -fx * sinP;
        double ny = cosP;
        double nz = -fz * sinP;
        double cosR = Math.cos(roll);
        double sinR = Math.sin(roll);
        double side = mirrored ? -1.0D : 1.0D;
        double vx = (lx * cosR + nx * sinR) * side;
        double vy = ny * sinR * side;
        double vz = (lz * cosR + nz * sinR) * side;
        double right = arc.pivotRight() * (mirrored ? -1.0D : 1.0D);
        double ox = -lx * right + fx * arc.pivotForward();
        double oy = arc.pivotUp();
        double oz = -lz * right + fz * arc.pivotForward();
        return new Basis(ux, uy, uz, vx, vy, vz, ox, oy, oz);
    }

    static void renderArc(VertexConsumer consumer, Matrix4f matrix, double px, double py, double pz, Basis basis,
                          SwingArc arc, TrailStyle style, float age, float alphaMultiplier) {
        if (age < 0.0F || age > arc.totalTicks()) {
            return;
        }
        float progress = arc.durationTicks() <= 0 ? 1.0F : age / arc.durationTicks();
        float eased = arc.easing().apply(progress);
        float fade = age <= arc.durationTicks() ? 1.0F : 1.0F - (age - arc.durationTicks()) / Math.max(1, arc.fadeTicks());
        float alpha = style.alpha() * fade * alphaMultiplier;
        if (alpha <= 0.0F) {
            return;
        }
        if (arc.sweep() == 0.0F) {
            renderThrust(consumer, matrix, px, py, pz, basis, arc, style, eased, alpha);
            return;
        }
        float head = arc.startAngle() + arc.sweep() * eased;
        float tail = Math.min(arc.tailAngle(), Math.abs(head - arc.startAngle()));
        if (tail <= 0.01F) {
            return;
        }
        float tailEnd = head - Math.signum(arc.sweep()) * tail;
        int segments = Math.max(2, Mth.ceil(arc.segmentsPerTurn() * tail / 360.0F));
        for (int i = 0; i < segments; i++) {
            float f0 = (float) i / segments;
            float f1 = (float) (i + 1) / segments;
            double a0 = Math.toRadians(tailEnd + (head - tailEnd) * f0);
            double a1 = Math.toRadians(tailEnd + (head - tailEnd) * f1);
            band(consumer, matrix, px, py, pz, basis, a0, a1, arc.innerRadius(), arc.outerRadius(), f0, f1, style, alpha);
        }
    }

    static void ribbonQuad(VertexConsumer consumer, Matrix4f matrix,
                           double b0x, double b0y, double b0z, double t0x, double t0y, double t0z,
                           double b1x, double b1y, double b1z, double t1x, double t1y, double t1z,
                           float f0, float f1, TrailStyle style, float alpha) {
        int base0 = color(style, f0, alpha * f0 * 0.15F);
        int base1 = color(style, f1, alpha * f1 * 0.15F);
        int tip0 = color(style, f0, alpha * f0);
        int tip1 = color(style, f1, alpha * f1);
        quad(consumer, matrix, b0x, b0y, b0z, t0x, t0y, t0z, t1x, t1y, t1z, b1x, b1y, b1z, base0, tip0, tip1, base1);
    }

    private static void band(VertexConsumer consumer, Matrix4f matrix, double px, double py, double pz, Basis basis,
                             double a0, double a1, float inner, float outer, float f0, float f1, TrailStyle style, float alpha) {
        double d0x = basis.ux() * Math.cos(a0) + basis.vx() * Math.sin(a0);
        double d0y = basis.uy() * Math.cos(a0) + basis.vy() * Math.sin(a0);
        double d0z = basis.uz() * Math.cos(a0) + basis.vz() * Math.sin(a0);
        double d1x = basis.ux() * Math.cos(a1) + basis.vx() * Math.sin(a1);
        double d1y = basis.uy() * Math.cos(a1) + basis.vy() * Math.sin(a1);
        double d1z = basis.uz() * Math.cos(a1) + basis.vz() * Math.sin(a1);
        int inner0 = color(style, f0, alpha * f0 * 0.15F);
        int inner1 = color(style, f1, alpha * f1 * 0.15F);
        int outer0 = color(style, f0, alpha * f0);
        int outer1 = color(style, f1, alpha * f1);
        quad(consumer, matrix,
                px + d0x * inner, py + d0y * inner, pz + d0z * inner,
                px + d0x * outer, py + d0y * outer, pz + d0z * outer,
                px + d1x * outer, py + d1y * outer, pz + d1z * outer,
                px + d1x * inner, py + d1y * inner, pz + d1z * inner,
                inner0, outer0, outer1, inner1);
        if (style.edgeWidth() > 0.0F) {
            float edge = outer + style.edgeWidth();
            int edgeColor0 = FxColor.argb(style.edgeColor(), alpha * f0 * style.edgeAlpha());
            int edgeColor1 = FxColor.argb(style.edgeColor(), alpha * f1 * style.edgeAlpha());
            int clear = FxColor.argb(style.edgeColor(), 0.0F);
            quad(consumer, matrix,
                    px + d0x * outer, py + d0y * outer, pz + d0z * outer,
                    px + d0x * edge, py + d0y * edge, pz + d0z * edge,
                    px + d1x * edge, py + d1y * edge, pz + d1z * edge,
                    px + d1x * outer, py + d1y * outer, pz + d1z * outer,
                    edgeColor0, clear, clear, edgeColor1);
        }
    }

    private static void renderThrust(VertexConsumer consumer, Matrix4f matrix, double px, double py, double pz, Basis basis,
                                     SwingArc arc, TrailStyle style, float eased, float alpha) {
        float reach = arc.innerRadius() + (arc.outerRadius() - arc.innerRadius()) * eased;
        double center = Math.toRadians(arc.startAngle());
        double half = Math.toRadians(arc.tailAngle() * 0.5F);
        double cx = basis.ux() * Math.cos(center) + basis.vx() * Math.sin(center);
        double cy = basis.uy() * Math.cos(center) + basis.vy() * Math.sin(center);
        double cz = basis.uz() * Math.cos(center) + basis.vz() * Math.sin(center);
        int core = color(style, 1.0F, alpha);
        int coreBase = color(style, 0.0F, alpha * 0.15F);
        int clear = FxColor.argb(style.headColor(), 0.0F);
        for (int side = -1; side <= 1; side += 2) {
            double a = center + half * side;
            double sx = basis.ux() * Math.cos(a) + basis.vx() * Math.sin(a);
            double sy = basis.uy() * Math.cos(a) + basis.vy() * Math.sin(a);
            double sz = basis.uz() * Math.cos(a) + basis.vz() * Math.sin(a);
            float inner = arc.innerRadius();
            quad(consumer, matrix,
                    px + cx * inner, py + cy * inner, pz + cz * inner,
                    px + cx * reach, py + cy * reach, pz + cz * reach,
                    px + sx * reach, py + sy * reach, pz + sz * reach,
                    px + sx * inner, py + sy * inner, pz + sz * inner,
                    coreBase, core, clear, clear);
        }
    }

    private static int color(TrailStyle style, float fraction, float alpha) {
        return FxColor.argb(FxColor.mix(0xFF000000 | style.tailColor(), 0xFF000000 | style.headColor(), fraction), alpha);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             double ax, double ay, double az, double bx, double by, double bz,
                             double cx, double cy, double cz, double dx, double dy, double dz,
                             int colorA, int colorB, int colorC, int colorD) {
        if ((colorA | colorB | colorC | colorD) >>> 24 == 0) {
            return;
        }
        vertex(consumer, matrix, ax, ay, az, colorA);
        vertex(consumer, matrix, bx, by, bz, colorB);
        vertex(consumer, matrix, cx, cy, cz, colorC);
        vertex(consumer, matrix, dx, dy, dz, colorD);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, double x, double y, double z, int argb) {
        consumer.vertex(matrix, (float) x, (float) y, (float) z)
                .color((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, (argb >>> 24) & 0xFF)
                .endVertex();
    }

    record Basis(double ux, double uy, double uz, double vx, double vy, double vz, double ox, double oy, double oz) {
    }
}
