package net.sashakyotoz.anitexlib.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.EntityFxRegistry;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxRenderTypes;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.platform.Services;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;

@ApiStatus.Internal
public class FxRenderDispatcher {
    private static final Map<Entity, List<EntityFxRegistry.Registration>> TRACKED = new IdentityHashMap<>();
    private static final CountingVertexConsumer GLOW_COUNTER = new CountingVertexConsumer();
    private static final CountingVertexConsumer TRANSLUCENT_COUNTER = new CountingVertexConsumer();
    private static Level trackedLevel;
    private static MultiBufferSource.BufferSource buffers;
    private static int lastGlowVertices;
    private static int lastTranslucentVertices;
    private static int peakGlowVertices;
    private static int peakTranslucentVertices;

    public static void onEntityLoad(Entity entity) {
        Level level = entity.level();
        if (!level.isClientSide()) {
            return;
        }
        if (level != trackedLevel) {
            TRACKED.clear();
            FxInstances.clear();
            EntityTrails.clearAll();
            trackedLevel = level;
        }
        List<EntityFxRegistry.Registration> registrations = EntityFxRegistry.resolve(entity);
        if (!registrations.isEmpty()) {
            TRACKED.put(entity, registrations);
        }
    }

    public static void onEntityUnload(Entity entity) {
        TRACKED.remove(entity);
    }

    public static void clear() {
        TRACKED.clear();
        FxInstances.clear();
        EntityTrails.clearAll();
        trackedLevel = null;
    }

    public static int trackedCount() {
        return TRACKED.size();
    }

    public static String stats() {
        String text = "tracked " + TRACKED.size() + ", instances " + FxInstances.count()
                + ", glow vertices " + lastGlowVertices + " (peak " + peakGlowVertices + ")"
                + ", translucent vertices " + lastTranslucentVertices + " (peak " + peakTranslucentVertices + ")";
        peakGlowVertices = 0;
        peakTranslucentVertices = 0;
        return text;
    }

    public static void render(Camera camera, float partialTick) {
        if ((TRACKED.isEmpty() && FxInstances.ACTIVE.isEmpty() && !EntityTrails.hasActive()) || !FxRenderTypes.isRegistered()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.level != trackedLevel) {
            clear();
            return;
        }
        boolean counting = Services.PLATFORM.isDevelopmentEnvironment();
        MultiBufferSource.BufferSource source = buffers();
        RenderType glowType = FxRenderTypes.fxGlow();
        RenderType translucentType = FxRenderTypes.fxTranslucent();
        VertexConsumer glow = source.getBuffer(glowType);
        VertexConsumer translucent = source.getBuffer(translucentType);
        if (counting) {
            glow = GLOW_COUNTER.wrap(glow);
            translucent = TRANSLUCENT_COUNTER.wrap(translucent);
        }
        Vec3 cameraPosition = camera.getPosition();
        PoseStack poseStack = new PoseStack();

        renderEntities(poseStack, cameraPosition, partialTick, minecraft.level, glow, translucent);
        renderInstances(poseStack, cameraPosition, partialTick, minecraft.level.getGameTime(), glow, translucent);
        EntityTrails.render(poseStack, cameraPosition, partialTick, minecraft.level, glow, translucent);

        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.identity();
        modelView.rotate(camera.rotation().conjugate(new Quaternionf()));
        RenderSystem.applyModelViewMatrix();
        source.endBatch(translucentType);
        source.endBatch(glowType);
        modelView.popMatrix();
        RenderSystem.applyModelViewMatrix();
        if (counting) {
            lastGlowVertices = GLOW_COUNTER.vertices();
            lastTranslucentVertices = TRANSLUCENT_COUNTER.vertices();
            peakGlowVertices = Math.max(peakGlowVertices, lastGlowVertices);
            peakTranslucentVertices = Math.max(peakTranslucentVertices, lastTranslucentVertices);
        }
    }

    private static void renderEntities(PoseStack poseStack, Vec3 camera, float partialTick, Level level, VertexConsumer glow, VertexConsumer translucent) {
        Iterator<Map.Entry<Entity, List<EntityFxRegistry.Registration>>> iterator = TRACKED.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Entity, List<EntityFxRegistry.Registration>> entry = iterator.next();
            Entity entity = entry.getKey();
            if (entity.isRemoved() || entity.level() != level) {
                iterator.remove();
                continue;
            }
            if (entity.isInvisible()) {
                continue;
            }
            double distanceSqr = entity.distanceToSqr(camera);
            FxContext context = null;
            for (EntityFxRegistry.Registration registration : entry.getValue()) {
                if (distanceSqr > registration.maxDistanceSqr()) {
                    continue;
                }
                if (context == null) {
                    Vec3 base = entity.getPosition(partialTick);
                    poseStack.pushPose();
                    poseStack.translate(base.x - camera.x, base.y - camera.y, base.z - camera.z);
                    context = new FxContext(glow, poseStack.last().pose(), camera, base, partialTick, entity.tickCount + partialTick, translucent);
                }
                registration.renderer().render(context, entity);
            }
            if (context != null) {
                poseStack.popPose();
            }
        }
    }

    private static void renderInstances(PoseStack poseStack, Vec3 camera, float partialTick, long gameTime, VertexConsumer glow, VertexConsumer translucent) {
        Iterator<FxInstances.Instance> iterator = FxInstances.ACTIVE.iterator();
        while (iterator.hasNext()) {
            FxInstances.Instance instance = iterator.next();
            float age = gameTime - instance.startTick() + partialTick;
            if (age > instance.effect().durationTicks()) {
                iterator.remove();
                continue;
            }
            if (age < 0.0F) {
                continue;
            }
            Vec3 base = instance.position();
            poseStack.pushPose();
            poseStack.translate(base.x - camera.x, base.y - camera.y, base.z - camera.z);
            FxContext context = new FxContext(glow, poseStack.last().pose(), camera, base, partialTick, age, translucent);
            instance.effect().renderer().render(context, age, instance.radius(), instance.color());
            poseStack.popPose();
        }
    }

    private static MultiBufferSource.BufferSource buffers() {
        if (buffers == null) {
            SequencedMap<RenderType, ByteBufferBuilder> fixed = new LinkedHashMap<>();
            for (RenderType type : FxRenderTypes.allTypes()) {
                fixed.put(type, new ByteBufferBuilder(type.bufferSize()));
            }
            buffers = MultiBufferSource.immediateWithBuffers(fixed, new ByteBufferBuilder(256));
        }
        return buffers;
    }
}
