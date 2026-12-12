package net.sashakyotoz.anitexlib.api.common.particle;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

@FunctionalInterface
public interface ParticleSink {
    void add(ParticleOptions options, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed);

    static ParticleSink of(Level level) {
        return level::addParticle;
    }

    static ParticleSink broadcast(ServerLevel level) {
        return (options, x, y, z, xSpeed, ySpeed, zSpeed) -> level.sendParticles(options, x, y, z, 0, xSpeed, ySpeed, zSpeed, 1.0D);
    }
}
