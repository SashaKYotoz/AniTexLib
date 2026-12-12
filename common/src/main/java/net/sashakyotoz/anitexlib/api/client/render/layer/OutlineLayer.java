package net.sashakyotoz.anitexlib.api.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TraceableEntity;
import net.sashakyotoz.anitexlib.api.client.fx.FxRenderTypes;

import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public class OutlineLayer<T extends Entity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public static final float DEFAULT_THICKNESS = 0.045F;
    public static final double LIVING_MODEL_ORIGIN_HEIGHT = 1.501D;

    private final Predicate<T> shouldRender;
    private final ToIntFunction<T> color;
    private final float thickness;
    private final double modelOriginHeight;

    public OutlineLayer(RenderLayerParent<T, M> parent, Predicate<T> shouldRender, ToIntFunction<T> color, float thickness, double modelOriginHeight) {
        super(parent);
        this.shouldRender = shouldRender;
        this.color = color;
        this.thickness = thickness;
        this.modelOriginHeight = modelOriginHeight;
    }

    public OutlineLayer(RenderLayerParent<T, M> parent, Predicate<T> shouldRender, ToIntFunction<T> color) {
        this(parent, shouldRender, color, DEFAULT_THICKNESS, LIVING_MODEL_ORIGIN_HEIGHT);
    }

    public static <T extends Entity & TraceableEntity, M extends EntityModel<T>> OutlineLayer<T, M> owned(RenderLayerParent<T, M> parent, int color) {
        return new OutlineLayer<>(parent, entity -> entity.getOwner() != null, entity -> color);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible() || !shouldRender.test(entity)) {
            return;
        }
        int rgb = color.applyAsInt(entity);
        VertexConsumer consumer = new FlatColorConsumer(buffer.getBuffer(FxRenderTypes.outline(getTextureLocation(entity))), (rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF);
        double pivot = modelOriginHeight - entity.getBbHeight() * 0.5D;
        float scale = 1.0F + thickness / Math.max(0.5F, Math.min(entity.getBbWidth(), entity.getBbHeight()) * 0.5F);
        poseStack.pushPose();
        poseStack.translate(0.0D, pivot, 0.0D);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0.0D, -pivot, 0.0D);
        getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    private record FlatColorConsumer(VertexConsumer delegate, int red, int green, int blue) implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            delegate.color(red, green, blue, 255);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
