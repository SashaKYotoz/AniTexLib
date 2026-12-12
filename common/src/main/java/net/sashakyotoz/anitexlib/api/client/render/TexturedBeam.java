package net.sashakyotoz.anitexlib.api.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class TexturedBeam {
    public static final int FULL_BRIGHT = 15728880;
    public static final int DEFAULT_ALPHA = 200;

    public static void render(PoseStack poseStack, MultiBufferSource buffer, RenderType type, Vec3 localStart, Vec3 worldStart, Vec3 worldEnd,
                              float gameTime, int tickCount, int argb, float scale, BeamStyle style) {
        float timeMod = gameTime * style.scrollSpeed() % 1.0F;
        poseStack.pushPose();
        poseStack.translate((float) localStart.x, (float) localStart.y, (float) localStart.z);

        Vec3 delta = worldEnd.subtract(worldStart);
        float length = (float) (delta.length() + style.lengthPadding());
        delta = delta.normalize();
        float pitch = (float) Math.acos(delta.y);
        float yaw = (float) Math.atan2(delta.z, delta.x);

        if (scale != 1.0F) {
            poseStack.scale(scale, scale, scale);
        }
        float radToDeg = 180.0F / (float) Math.PI;
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F - yaw * radToDeg));
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch * radToDeg));

        float vOffset = -1.0F + timeMod;
        float vLength = length * style.vRepeatPerBlock() + vOffset;
        int red = (argb >> 16) & 0xFF;
        int green = (argb >> 8) & 0xFF;
        int blue = argb & 0xFF;
        int alpha = (argb >>> 24) & 0xFF;

        VertexConsumer consumer = buffer.getBuffer(type);
        PoseStack.Pose last = poseStack.last();
        Matrix4f pose = last.pose();
        Matrix3f normal = last.normal();

        if (style.shape() == BeamStyle.Shape.CROSS) {
            float w = style.bodyRadius();
            float u = style.uMax();
            vertex(consumer, pose, normal, -w, length, -w, red, green, blue, alpha, u, vLength);
            vertex(consumer, pose, normal, -w, 0.0F, -w, red, green, blue, alpha, u, vOffset);
            vertex(consumer, pose, normal, w, 0.0F, w, red, green, blue, alpha, 0.0F, vOffset);
            vertex(consumer, pose, normal, w, length, w, red, green, blue, alpha, 0.0F, vLength);
            vertex(consumer, pose, normal, -w, length, w, red, green, blue, alpha, u, vLength);
            vertex(consumer, pose, normal, -w, 0.0F, w, red, green, blue, alpha, u, vOffset);
            vertex(consumer, pose, normal, w, 0.0F, -w, red, green, blue, alpha, 0.0F, vOffset);
            vertex(consumer, pose, normal, w, length, -w, red, green, blue, alpha, 0.0F, vLength);
            poseStack.popPose();
            return;
        }

        float animationTime = gameTime * 0.05F * style.spinRate();
        float pi = (float) Math.PI;
        float r = style.bodyRadius();
        float u = style.uMax();
        float cos5 = Mth.cos(animationTime + pi) * r;
        float sin5 = Mth.sin(animationTime + pi) * r;
        float cos6 = Mth.cos(animationTime) * r;
        float sin6 = Mth.sin(animationTime) * r;
        float cos7 = Mth.cos(animationTime + pi * 0.5F) * r;
        float sin7 = Mth.sin(animationTime + pi * 0.5F) * r;
        float cos8 = Mth.cos(animationTime + pi * 1.5F) * r;
        float sin8 = Mth.sin(animationTime + pi * 1.5F) * r;
        vertex(consumer, pose, normal, cos5, length, sin5, red, green, blue, alpha, u, vLength);
        vertex(consumer, pose, normal, cos5, 0.0F, sin5, red, green, blue, alpha, u, vOffset);
        vertex(consumer, pose, normal, cos6, 0.0F, sin6, red, green, blue, alpha, 0.0F, vOffset);
        vertex(consumer, pose, normal, cos6, length, sin6, red, green, blue, alpha, 0.0F, vLength);
        vertex(consumer, pose, normal, cos7, length, sin7, red, green, blue, alpha, u, vLength);
        vertex(consumer, pose, normal, cos7, 0.0F, sin7, red, green, blue, alpha, u, vOffset);
        vertex(consumer, pose, normal, cos8, 0.0F, sin8, red, green, blue, alpha, 0.0F, vOffset);
        vertex(consumer, pose, normal, cos8, length, sin8, red, green, blue, alpha, 0.0F, vLength);

        if (style.capRadius() > 0.0F) {
            float c = style.capRadius();
            float cos1 = Mth.cos(animationTime + pi * 0.75F) * c;
            float sin1 = Mth.sin(animationTime + pi * 0.75F) * c;
            float cos2 = Mth.cos(animationTime + pi * 0.25F) * c;
            float sin2 = Mth.sin(animationTime + pi * 0.25F) * c;
            float cos3 = Mth.cos(animationTime + pi * 1.25F) * c;
            float sin3 = Mth.sin(animationTime + pi * 1.25F) * c;
            float cos4 = Mth.cos(animationTime + pi * 1.75F) * c;
            float sin4 = Mth.sin(animationTime + pi * 1.75F) * c;
            float uvTickOffset = (tickCount % 2 == 0) ? 0.5F : 0.0F;
            vertex(consumer, pose, normal, cos1, length, sin1, red, green, blue, alpha, 0.5F, uvTickOffset + 0.5F);
            vertex(consumer, pose, normal, cos2, length, sin2, red, green, blue, alpha, 1.0F, uvTickOffset + 0.5F);
            vertex(consumer, pose, normal, cos4, length, sin4, red, green, blue, alpha, 1.0F, uvTickOffset);
            vertex(consumer, pose, normal, cos3, length, sin3, red, green, blue, alpha, 0.5F, uvTickOffset);
        }
        poseStack.popPose();
    }

    public static Vec3 position(LivingEntity entity, double yOffset, float partialTick) {
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY()) + yOffset;
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        return new Vec3(x, y, z);
    }

    public static Vec3 lookTarget(LivingEntity entity, double sideOffset, double range) {
        double yaw = entity.getYRot();
        Vec3 start = entity.getEyePosition(1.0F).add(
                sideOffset * Math.cos((yaw + 90) * (Math.PI / 180)),
                0.0D,
                sideOffset * Math.sin((yaw + 90) * (Math.PI / 180)));
        Vec3 end = start.add(entity.getViewVector(1.0F).scale(range));
        BlockPos pos = entity.level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity)).getBlockPos();
        return new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, float x, float y, float z,
                               int red, int green, int blue, int alpha, float u, float v) {
        consumer.vertex(pose, x, y, z)
                .color(red, green, blue, alpha)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
