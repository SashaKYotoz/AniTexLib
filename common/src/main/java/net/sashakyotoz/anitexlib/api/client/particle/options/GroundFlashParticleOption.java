package net.sashakyotoz.anitexlib.api.client.particle.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.sashakyotoz.anitexlib.api.common.AniTexLibRegs;

public record GroundFlashParticleOption(float red, float green, float blue, float size, int lifetime) implements ParticleOptions {
    public static final float DEFAULT_SIZE = 1.25F;
    public static final int DEFAULT_LIFETIME = 20;

    public static final MapCodec<GroundFlashParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(GroundFlashParticleOption::red),
            Codec.FLOAT.fieldOf("green").forGetter(GroundFlashParticleOption::green),
            Codec.FLOAT.fieldOf("blue").forGetter(GroundFlashParticleOption::blue),
            Codec.FLOAT.fieldOf("size").forGetter(GroundFlashParticleOption::size),
            Codec.INT.fieldOf("lifetime").forGetter(GroundFlashParticleOption::lifetime)
    ).apply(instance, GroundFlashParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GroundFlashParticleOption> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, GroundFlashParticleOption::red,
            ByteBufCodecs.FLOAT, GroundFlashParticleOption::green,
            ByteBufCodecs.FLOAT, GroundFlashParticleOption::blue,
            ByteBufCodecs.FLOAT, GroundFlashParticleOption::size,
            ByteBufCodecs.VAR_INT, GroundFlashParticleOption::lifetime,
            GroundFlashParticleOption::new
    );

    public static GroundFlashParticleOption of(int rgb) {
        return of(rgb, DEFAULT_SIZE, DEFAULT_LIFETIME);
    }

    public static GroundFlashParticleOption of(int rgb, float size, int lifetime) {
        return new GroundFlashParticleOption(((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, size, lifetime);
    }

    @Override
    public ParticleType<GroundFlashParticleOption> getType() {
        return AniTexLibRegs.Particles.GROUND_FLASH_PARTICLE;
    }
}
