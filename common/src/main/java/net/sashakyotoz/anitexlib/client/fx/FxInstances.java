package net.sashakyotoz.anitexlib.client.fx;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;

@ApiStatus.Internal
public class FxInstances {
    static final List<Instance> ACTIVE = new ArrayList<>();
    static final int MAX_ACTIVE = 64;

    public static void play(FxDevEffects.DevEffect effect, Vec3 position, long startTick, float radius, int color) {
        if (ACTIVE.size() >= MAX_ACTIVE) {
            ACTIVE.remove(0);
        }
        ACTIVE.add(new Instance(effect, position, startTick, radius, color));
    }

    public static int count() {
        return ACTIVE.size();
    }

    public static void clear() {
        ACTIVE.clear();
    }

    record Instance(FxDevEffects.DevEffect effect, Vec3 position, long startTick, float radius, int color) {
    }
}
