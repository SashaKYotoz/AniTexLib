package net.sashakyotoz.anitexlib.api.client.particle.custom;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.sashakyotoz.anitexlib.api.client.particle.options.BurstLikeParticleOption;
import org.jetbrains.annotations.NotNull;

public class BurstLikeParticle extends TextureSheetParticle {
    private final SpriteSet spriteSet;

    public BurstLikeParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet, BurstLikeParticleOption option) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.spriteSet = spriteSet;
        this.lifetime = Math.max(1, option.lifetime());
        this.quadSize = option.size();
        this.friction = 0.85F;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.roll = this.oRoll = this.random.nextFloat() * Mth.TWO_PI;
        this.setColor(option.red(), option.green(), option.blue());
        this.setSpriteFromAge(spriteSet);
    }

    public static Provider provider(SpriteSet spriteSet) {
        return new Provider(spriteSet);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSpriteFromAge(this.spriteSet);
        }
    }

    public static class Provider implements ParticleProvider<BurstLikeParticleOption> {
        private final SpriteSet spriteSet;

        public Provider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(@NotNull BurstLikeParticleOption option, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new BurstLikeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, spriteSet, option);
        }
    }
}
