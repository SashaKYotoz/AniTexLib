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

public record GroundFlashParticleOption(float red, float green, float blue, float size, int lifetime) implements ParticleOptions {
    public static final float DEFAULT_SIZE = 1.25F;
    public static final int DEFAULT_LIFETIME = 20;

    public static final Codec<GroundFlashParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("red").forGetter(GroundFlashParticleOption::red),
            Codec.FLOAT.fieldOf("green").forGetter(GroundFlashParticleOption::green),
            Codec.FLOAT.fieldOf("blue").forGetter(GroundFlashParticleOption::blue),
            Codec.FLOAT.fieldOf("size").forGetter(GroundFlashParticleOption::size),
            Codec.INT.fieldOf("lifetime").forGetter(GroundFlashParticleOption::lifetime)
    ).apply(instance, GroundFlashParticleOption::new));

    public static final ParticleOptions.Deserializer<GroundFlashParticleOption> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        public GroundFlashParticleOption fromCommand(ParticleType<GroundFlashParticleOption> type, StringReader reader) throws CommandSyntaxException {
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
            return new GroundFlashParticleOption(red, green, blue, size, lifetime);
        }

        public GroundFlashParticleOption fromNetwork(ParticleType<GroundFlashParticleOption> type, FriendlyByteBuf buffer) {
            return new GroundFlashParticleOption(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readVarInt());
        }
    };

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
