package net.sashakyotoz.anitexlib.api.client.particle.options;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.PositionSourceType;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.common.AniTexLibRegs;

import java.util.Locale;

public record VibrationLikeParticleOption(PositionSource destination, int arrivalInTicks, float red, float green, float blue,
                                          float size, boolean hueCycle) implements ParticleOptions {
    public static final float LIGHT_SIZE = 0.75F;
    public static final float WIND_SIZE = 0.55F;

    public static final Codec<VibrationLikeParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PositionSource.CODEC.fieldOf("destination").forGetter(VibrationLikeParticleOption::destination),
            Codec.INT.fieldOf("arrival_in_ticks").forGetter(VibrationLikeParticleOption::arrivalInTicks),
            Codec.FLOAT.fieldOf("red").forGetter(VibrationLikeParticleOption::red),
            Codec.FLOAT.fieldOf("green").forGetter(VibrationLikeParticleOption::green),
            Codec.FLOAT.fieldOf("blue").forGetter(VibrationLikeParticleOption::blue),
            Codec.FLOAT.fieldOf("size").forGetter(VibrationLikeParticleOption::size),
            Codec.BOOL.fieldOf("hue_cycle").forGetter(VibrationLikeParticleOption::hueCycle)
    ).apply(instance, VibrationLikeParticleOption::new));

    public static final ParticleOptions.Deserializer<VibrationLikeParticleOption> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        public VibrationLikeParticleOption fromCommand(ParticleType<VibrationLikeParticleOption> type, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            double x = reader.readDouble();
            reader.expect(' ');
            double y = reader.readDouble();
            reader.expect(' ');
            double z = reader.readDouble();
            reader.expect(' ');
            int arrival = reader.readInt();
            reader.expect(' ');
            float red = reader.readFloat();
            reader.expect(' ');
            float green = reader.readFloat();
            reader.expect(' ');
            float blue = reader.readFloat();
            reader.expect(' ');
            float size = reader.readFloat();
            reader.expect(' ');
            boolean hueCycle = reader.readBoolean();
            return new VibrationLikeParticleOption(new BlockPositionSource(BlockPos.containing(x, y, z)), arrival, red, green, blue, size, hueCycle);
        }

        public VibrationLikeParticleOption fromNetwork(ParticleType<VibrationLikeParticleOption> type, FriendlyByteBuf buffer) {
            PositionSource destination = PositionSourceType.fromNetwork(buffer);
            return new VibrationLikeParticleOption(destination, buffer.readVarInt(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readBoolean());
        }
    };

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

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        PositionSourceType.toNetwork(destination, buffer);
        buffer.writeVarInt(arrivalInTicks);
        buffer.writeFloat(red);
        buffer.writeFloat(green);
        buffer.writeFloat(blue);
        buffer.writeFloat(size);
        buffer.writeBoolean(hueCycle);
    }

    @Override
    public String writeToString() {
        Vec3 target = destination instanceof BlockPositionSource ? destination.getPosition(null).orElse(Vec3.ZERO) : Vec3.ZERO;
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %d %.2f %.2f %.2f %.2f %s", BuiltInRegistries.PARTICLE_TYPE.getKey(getType()),
                target.x, target.y, target.z, arrivalInTicks, red, green, blue, size, hueCycle);
    }
}
