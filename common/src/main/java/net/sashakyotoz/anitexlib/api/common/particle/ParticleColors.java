package net.sashakyotoz.anitexlib.api.common.particle;

import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;

public class ParticleColors {
    public static Vector3f rgb(int color) {
        return new Vector3f(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F);
    }

    public static DustParticleOptions dust(int color, float scale) {
        return new DustParticleOptions(rgb(color), scale);
    }

    public static DustColorTransitionOptions fade(int from, int to, float scale) {
        return new DustColorTransitionOptions(rgb(from), rgb(to), scale);
    }
}
