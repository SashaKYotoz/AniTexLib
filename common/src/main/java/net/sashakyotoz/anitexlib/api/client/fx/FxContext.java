package net.sashakyotoz.anitexlib.api.client.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public record FxContext(VertexConsumer consumer, Matrix4f pose, Vec3 camera, Vec3 base, float partialTick, float time,
                        VertexConsumer translucentConsumer) {
    public Vec3 eye() {
        return camera.subtract(base);
    }

    public Vec3 local(Vec3 worldPosition) {
        return worldPosition.subtract(base);
    }

    public Vec3 local(Entity entity) {
        return entity.getPosition(partialTick).subtract(base);
    }

    public Vec3 bodyForward(LivingEntity entity) {
        float yaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot) * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }

    public static Vec3 left(Vec3 forward) {
        return new Vec3(forward.z, 0.0D, -forward.x);
    }
}
