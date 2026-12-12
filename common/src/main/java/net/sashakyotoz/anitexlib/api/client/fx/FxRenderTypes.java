package net.sashakyotoz.anitexlib.api.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.anitexlib.Constants;
import net.sashakyotoz.anitexlib.api.client.render.type.IRenderTypeRegistrar;
import org.jetbrains.annotations.ApiStatus;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.function.Function;

public class FxRenderTypes {
    private static final int FX_BUFFER_SIZE = 1536;

    private static RenderType fxGlow;
    private static RenderType fxGlowFabulous;
    private static RenderType fxTranslucent;
    private static RenderType fxTranslucentFabulous;
    private static IRenderTypeRegistrar registrar;
    private static final Function<ResourceLocation, RenderType> OUTLINE = Util.memoize(texture -> registrar.create(
            Constants.MOD_ID + ":outline",
            DefaultVertexFormat.POSITION_COLOR_TEX,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            States.outline(texture)
    ));

    public static RenderType fxGlow() {
        return Minecraft.useShaderTransparency() ? fxGlowFabulous : fxGlow;
    }

    public static RenderType fxTranslucent() {
        return Minecraft.useShaderTransparency() ? fxTranslucentFabulous : fxTranslucent;
    }

    public static RenderType outline(ResourceLocation texture) {
        return OUTLINE.apply(texture);
    }

    @ApiStatus.Internal
    public static void registerTypes(IRenderTypeRegistrar factory) {
        registrar = factory;
        fxGlow = factory.create(
                Constants.MOD_ID + ":fx_glow",
                DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.QUADS,
                FX_BUFFER_SIZE,
                false,
                false,
                States.glow(false)
        );
        fxGlowFabulous = factory.create(
                Constants.MOD_ID + ":fx_glow_fabulous",
                DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.QUADS,
                FX_BUFFER_SIZE,
                false,
                true,
                States.glow(true)
        );
        fxTranslucent = factory.create(
                Constants.MOD_ID + ":fx_translucent",
                DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.QUADS,
                FX_BUFFER_SIZE,
                false,
                true,
                States.translucent(false)
        );
        fxTranslucentFabulous = factory.create(
                Constants.MOD_ID + ":fx_translucent_fabulous",
                DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.QUADS,
                FX_BUFFER_SIZE,
                false,
                true,
                States.translucent(true)
        );
    }

    @ApiStatus.Internal
    public static boolean isRegistered() {
        return fxGlow != null && fxTranslucent != null;
    }

    @ApiStatus.Internal
    public static List<RenderType> allTypes() {
        return List.of(fxGlow, fxGlowFabulous, fxTranslucent, fxTranslucentFabulous);
    }

    private abstract static class States extends RenderStateShard {
        States(String name, Runnable setupState, Runnable clearState) {
            super(name, setupState, clearState);
        }

        private static RenderType.CompositeState glow(boolean writeDepth) {
            return RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(writeDepth ? COLOR_DEPTH_WRITE : COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(WEATHER_TARGET)
                    .createCompositeState(false);
        }

        private static final LayeringStateShard FRONT_FACE_CULLING = new LayeringStateShard(
                Constants.MOD_ID + "_front_face_culling",
                () -> {
                    RenderSystem.enableCull();
                    GL11.glCullFace(GL11.GL_FRONT);
                },
                () -> GL11.glCullFace(GL11.GL_BACK)
        );

        private static RenderType.CompositeState outline(ResourceLocation texture) {
            return RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_OUTLINE_SHADER)
                    .setTextureState(new TextureStateShard(texture, false, false))
                    .setCullState(CULL)
                    .setLayeringState(FRONT_FACE_CULLING)
                    .createCompositeState(false);
        }

        private static RenderType.CompositeState translucent(boolean writeDepth) {
            return RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setWriteMaskState(writeDepth ? COLOR_DEPTH_WRITE : COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(WEATHER_TARGET)
                    .createCompositeState(false);
        }
    }
}
