package net.sashakyotoz.anitexlib.api.client.particle.options;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.sashakyotoz.anitexlib.api.common.AniTexLibRegs;

import java.util.Locale;

public record BurstLikeParticleOption(float red, float green, float blue, float size, int lifetime) implements ParticleOptions {
    public static final float DEFAULT_SIZE = 0.5F;
    public static final int DEFAULT_LIFETIME = 10;

    public static final Codec<BurstLikeParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(BurstLikeParticleOption::red),
            Codec.FLOAT.fieldOf("green").forGetter(BurstLikeParticleOption::green),
            Codec.FLOAT.fieldOf("blue").forGetter(BurstLikeParticleOption::blue),
            Codec.FLOAT.fieldOf("size").forGetter(BurstLikeParticleOption::size),
            Codec.INT.fieldOf("lifetime").forGetter(BurstLikeParticleOption::lifetime)
    ).apply(instance, BurstLikeParticleOption::new));

    public static final ParticleOptions.Deserializer<BurstLikeParticleOption> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        public BurstLikeParticleOption fromCommand(ParticleType<BurstLikeParticleOption> type, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float red = reader.readFloat();
            reader.expect(' ');
            float green = reader.readFloat();
            reader.expect(' ');
            float blue = reader.readFloat();
            reader.expect(' ');
            float size = reader.readFloat();
            reader.expect(' ');
            int lifetime = reader.readInt();
            return new BurstLikeParticleOption(red, green, blue, size, lifetime);
        }

        public BurstLikeParticleOption fromNetwork(ParticleType<BurstLikeParticleOption> type, FriendlyByteBuf buffer) {
            return new BurstLikeParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readVarInt());
        }
    };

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

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(red);
        buffer.writeFloat(green);
        buffer.writeFloat(blue);
        buffer.writeFloat(size);
        buffer.writeVarInt(lifetime);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %d", BuiltInRegistries.PARTICLE_TYPE.getKey(getType()), red, green, blue, size, lifetime);
    }
}
