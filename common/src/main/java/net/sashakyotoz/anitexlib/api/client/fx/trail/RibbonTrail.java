package net.sashakyotoz.anitexlib.api.client.fx.trail;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RibbonTrail {
    private final double[] base;
    private final double[] tip;
    private final float[] times;
    private final int capacity;
    private final float lifetimeTicks;
    private final TrailStyle style;
    private int newest = -1;
    private int size;

    public RibbonTrail(int samples, float lifetimeTicks, TrailStyle style) {
        this.capacity = Math.max(2, samples);
        this.base = new double[capacity * 3];
        this.tip = new double[capacity * 3];
        this.times = new float[capacity];
        this.lifetimeTicks = lifetimeTicks;
        this.style = style;
    }

    public void sample(Vec3 basePosition, Vec3 tipPosition, float time) {
        newest = (newest + 1) % capacity;
        base[newest * 3] = basePosition.x;
        base[newest * 3 + 1] = basePosition.y;
        base[newest * 3 + 2] = basePosition.z;
        tip[newest * 3] = tipPosition.x;
        tip[newest * 3 + 1] = tipPosition.y;
        tip[newest * 3 + 2] = tipPosition.z;
        times[newest] = time;
        size = Math.min(size + 1, capacity);
    }

    public void clear() {
        newest = -1;
        size = 0;
    }

    public TrailStyle style() {
        return style;
    }

    boolean isExpired(float now) {
        return size == 0 || now - times[newest] > lifetimeTicks;
    }

    void render(VertexConsumer consumer, Matrix4f matrix, Vec3 camera, float now, float alphaMultiplier) {
        float alpha = style.alpha() * alphaMultiplier;
        for (int n = 0; n < size - 1; n++) {
            int i = Math.floorMod(newest - n, capacity);
            int j = Math.floorMod(newest - n - 1, capacity);
            float f0 = 1.0F - (now - times[i]) / lifetimeTicks;
            float f1 = 1.0F - (now - times[j]) / lifetimeTicks;
            if (f1 <= 0.0F) {
                break;
            }
            TrailGeometry.ribbonQuad(consumer, matrix,
                    base[j * 3] - camera.x, base[j * 3 + 1] - camera.y, base[j * 3 + 2] - camera.z,
                    tip[j * 3] - camera.x, tip[j * 3 + 1] - camera.y, tip[j * 3 + 2] - camera.z,
                    base[i * 3] - camera.x, base[i * 3 + 1] - camera.y, base[i * 3 + 2] - camera.z,
                    tip[i * 3] - camera.x, tip[i * 3 + 1] - camera.y, tip[i * 3 + 2] - camera.z,
                    Math.max(0.0F, f1), Math.min(1.0F, f0), style, alpha);
        }
    }
}
