package net.sashakyotoz.anitexlib.api.client.fx.trail;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class EntityTrails {
    public static final int MAX_ARCS_PER_ENTITY = 8;

    private static final Map<Entity, Trails> ACTIVE = new IdentityHashMap<>();

    public static void play(Entity entity, SwingArc arc, TrailStyle style) {
        play(entity, arc, style, false, 0);
    }

    public static void play(Entity entity, SwingArc arc, TrailStyle style, boolean mirrored) {
        play(entity, arc, style, mirrored, 0);
    }

    public static void play(Entity entity, SwingArc arc, TrailStyle style, boolean mirrored, int delayTicks) {
        if (!entity.level().isClientSide()) {
            return;
        }
        Trails trails = ACTIVE.computeIfAbsent(entity, key -> new Trails());
        if (trails.arcs.size() >= MAX_ARCS_PER_ENTITY) {
            trails.arcs.remove(0);
        }
        TrailGeometry.Basis basis = TrailGeometry.basis(entity.getYRot(), arc, mirrored);
        trails.arcs.add(new ActiveArc(arc, style, basis, entity.level().getGameTime() + Math.max(0, delayTicks)));
    }

    public static RibbonTrail ribbon(Entity entity, ResourceLocation key, int samples, float lifetimeTicks, TrailStyle style) {
        Trails trails = ACTIVE.computeIfAbsent(entity, k -> new Trails());
        return trails.ribbons.computeIfAbsent(key, k -> new RibbonTrail(samples, lifetimeTicks, style));
    }

    public static void clear(Entity entity) {
        ACTIVE.remove(entity);
    }

    @ApiStatus.Internal
    public static void clearAll() {
        ACTIVE.clear();
    }

    @ApiStatus.Internal
    public static boolean hasActive() {
        return !ACTIVE.isEmpty();
    }

    @ApiStatus.Internal
    public static void render(PoseStack poseStack, Vec3 camera, float partialTick, Level level, VertexConsumer glow, VertexConsumer translucent) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        boolean firstPerson = minecraft.options.getCameraType().isFirstPerson();
        Entity cameraEntity = minecraft.getCameraEntity();
        float now = level.getGameTime() + partialTick;
        Matrix4f matrix = poseStack.last().pose();
        Iterator<Map.Entry<Entity, Trails>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Entity, Trails> entry = iterator.next();
            Entity entity = entry.getKey();
            Trails trails = entry.getValue();
            if (entity.isRemoved() || entity.level() != level) {
                iterator.remove();
                continue;
            }
            trails.arcs.removeIf(active -> now - active.startTick() > active.arc().totalTicks());
            if (trails.arcs.isEmpty() && trails.ribbons.isEmpty()) {
                iterator.remove();
                continue;
            }
            if (entity.isInvisible()) {
                continue;
            }
            boolean ownView = firstPerson && entity == cameraEntity;
            Vec3 position = entity.getPosition(partialTick);
            for (ActiveArc active : trails.arcs) {
                float age = now - active.startTick();
                TrailGeometry.Basis basis = active.basis();
                float alphaMultiplier = ownView ? active.style().firstPersonAlpha() : 1.0F;
                TrailGeometry.renderArc(consumerFor(active.style(), glow, translucent), matrix,
                        position.x + basis.ox() - camera.x, position.y + basis.oy() - camera.y, position.z + basis.oz() - camera.z,
                        basis, active.arc(), active.style(), age, alphaMultiplier);
            }
            for (RibbonTrail ribbon : trails.ribbons.values()) {
                if (ribbon.isExpired(now)) {
                    continue;
                }
                ribbon.render(consumerFor(ribbon.style(), glow, translucent), matrix, camera, now, ownView ? ribbon.style().firstPersonAlpha() : 1.0F);
            }
        }
    }

    private static VertexConsumer consumerFor(TrailStyle style, VertexConsumer glow, VertexConsumer translucent) {
        return style.blend() == TrailStyle.Blend.GLOW ? glow : translucent;
    }

    private static class Trails {
        final List<ActiveArc> arcs = new ArrayList<>(2);
        final Map<ResourceLocation, RibbonTrail> ribbons = new HashMap<>(2);
    }

    private record ActiveArc(SwingArc arc, TrailStyle style, TrailGeometry.Basis basis, long startTick) {
    }
}
