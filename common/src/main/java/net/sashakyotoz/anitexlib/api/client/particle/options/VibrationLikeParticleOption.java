package net.sashakyotoz.anitexlib.api.client.particle.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.gameevent.PositionSource;
import net.sashakyotoz.anitexlib.api.common.AniTexLibRegs;

public record VibrationLikeParticleOption(PositionSource destination, int arrivalInTicks, float red, float green, float blue,
                                          float size, boolean hueCycle) implements ParticleOptions {
    public static final float LIGHT_SIZE = 0.75F;
    public static final float WIND_SIZE = 0.55F;

    public static final MapCodec<VibrationLikeParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            PositionSource.CODEC.fieldOf("destination").forGetter(VibrationLikeParticleOption::destination),
            Codec.INT.fieldOf("arrival_in_ticks").forGetter(VibrationLikeParticleOption::arrivalInTicks),
            Codec.FLOAT.fieldOf("red").forGetter(VibrationLikeParticleOption::red),
            Codec.FLOAT.fieldOf("green").forGetter(VibrationLikeParticleOption::green),
            Codec.FLOAT.fieldOf("blue").forGetter(VibrationLikeParticleOption::blue),
            Codec.FLOAT.fieldOf("size").forGetter(VibrationLikeParticleOption::size),
            Codec.BOOL.fieldOf("hue_cycle").forGetter(VibrationLikeParticleOption::hueCycle)
    ).apply(instance, VibrationLikeParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, VibrationLikeParticleOption> STREAM_CODEC = StreamCodec.of(
            (buffer, option) -> {
                PositionSource.STREAM_CODEC.encode(buffer, option.destination());
                buffer.writeVarInt(option.arrivalInTicks());
                buffer.writeFloat(option.red());
                buffer.writeFloat(option.green());
                buffer.writeFloat(option.blue());
                buffer.writeFloat(option.size());
                buffer.writeBoolean(option.hueCycle());
            },
            buffer -> new VibrationLikeParticleOption(PositionSource.STREAM_CODEC.decode(buffer), buffer.readVarInt(),
                    buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readBoolean())
    );

    public static VibrationLikeParticleOption of(PositionSource destination, int arrivalInTicks, int rgb, float size) {
        return new VibrationLikeParticleOption(destination, arrivalInTicks, ((rgb >> 16) & 0xFF) / 255.0F, ((rgb >> 8) & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F, size, false);
    }

    public static VibrationLikeParticleOption rainbow(PositionSource destination, int arrivalInTicks, float size) {
        return new VibrationLikeParticleOption(destination, arrivalInTicks, 1.0F, 1.0F, 1.0F, size, true);
    }

    @Override
    public ParticleType<VibrationLikeParticleOption> getType() {
        return AniTexLibRegs.Particles.VIBRATION_LIKE_PARTICLE;
    }
}
