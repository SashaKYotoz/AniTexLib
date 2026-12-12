package net.sashakyotoz.anitexlib.api.client.render.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class GlowingPartsLayer<T extends Entity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public static final int EMISSIVE_LIGHT = 15728640;

    private final ResourceLocation texture;
    private final Optional<AlphaFunction<T>> alphaFunction;

    public GlowingPartsLayer(RenderLayerParent<T, M> parent, ResourceLocation texture, @Nullable AlphaFunction<T> alphaFunction) {
        super(parent);
        this.texture = texture;
        this.alphaFunction = Optional.ofNullable(alphaFunction);
    }

    public GlowingPartsLayer(RenderLayerParent<T, M> parent, ResourceLocation texture) {
        this(parent, texture, null);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(texture));
        float alpha = alphaFunction.map(function -> function.apply(entity, partialTick, ageInTicks)).orElse(1.0F);
        getParentModel().renderToBuffer(poseStack, consumer, EMISSIVE_LIGHT, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F));
    }

    @FunctionalInterface
    public interface AlphaFunction<T extends Entity> {
        float apply(T entity, float partialTick, float ageInTicks);
    }
}
