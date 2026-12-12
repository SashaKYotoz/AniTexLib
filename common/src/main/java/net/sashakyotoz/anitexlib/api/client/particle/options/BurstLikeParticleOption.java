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

public record BurstLikeParticleOption(float red, float green, float blue, float size, int lifetime) implements ParticleOptions {
    public static final float DEFAULT_SIZE = 0.5F;
    public static final int DEFAULT_LIFETIME = 10;

    public static final MapCodec<BurstLikeParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(BurstLikeParticleOption::red),
            Codec.FLOAT.fieldOf("green").forGetter(BurstLikeParticleOption::green),
            Codec.FLOAT.fieldOf("blue").forGetter(BurstLikeParticleOption::blue),
            Codec.FLOAT.fieldOf("size").forGetter(BurstLikeParticleOption::size),
            Codec.INT.fieldOf("lifetime").forGetter(BurstLikeParticleOption::lifetime)
    ).apply(instance, BurstLikeParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BurstLikeParticleOption> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, BurstLikeParticleOption::red,
            ByteBufCodecs.FLOAT, BurstLikeParticleOption::green,
            ByteBufCodecs.FLOAT, BurstLikeParticleOption::blue,
            ByteBufCodecs.FLOAT, BurstLikeParticleOption::size,
            ByteBufCodecs.VAR_INT, BurstLikeParticleOption::lifetime,
            BurstLikeParticleOption::new
    );

    public static BurstLikeParticleOption of(int rgb) {
        return of(rgb, DEFAULT_SIZE, DEFAULT_LIFETIME);
    }

    public static BurstLikeParticleOption of(int rgb, float size, int lifetime) {
        return new BurstLikeParticleOption(((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, size, lifetime);
    }

    @Override
    public ParticleType<BurstLikeParticleOption> getType() {
        return AniTexLibRegs.Particles.BURST_LIKE_PARTICLE;
    }
}
