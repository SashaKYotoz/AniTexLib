package net.sashakyotoz.anitexlib.api.client.particle.custom;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.particle.options.VibrationLikeParticleOption;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.function.Consumer;

public class VibrationLikeParticle extends TextureSheetParticle {
    public static final int HUE_CYCLE_TICKS = 100;

    private final PositionSource destination;
    private final SpriteSet spriteSet;
    private final boolean hueCycle;
    private float yRot;
    private float yRotO;
    private float xRot;
    private float xRotO;

    public VibrationLikeParticle(ClientLevel level, double x, double y, double z, VibrationLikeParticleOption option, SpriteSet spriteSet) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.spriteSet = spriteSet;
        this.quadSize = option.size();
        this.destination = option.destination();
        this.lifetime = option.arrivalInTicks();
        this.hueCycle = option.hueCycle();
        this.setColor(option.red(), option.green(), option.blue());
        Optional<Vec3> target = destination.getPosition(level);
        if (target.isPresent()) {
            Vec3 position = target.get();
            double dx = x - position.x();
            double dy = y - position.y();
            double dz = z - position.z();
            this.yRotO = this.yRot = (float) Mth.atan2(dx, dz);
            this.xRotO = this.xRot = (float) Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz));
        }
        if (hueCycle) {
            applyHue();
        }
        this.setSpriteFromAge(spriteSet);
    }

    public static Provider provider(SpriteSet spriteSet) {
        return new Provider(spriteSet);
    }

    @Override
    public void render(@NotNull VertexConsumer consumer, @NotNull Camera camera, float partialTicks) {
        float spin = Mth.sin(((float) this.age + partialTicks - (float) (Math.PI * 2)) * 0.05F) * 2.0F;
        float yaw = Mth.lerp(partialTicks, this.yRotO, this.yRot);
        float pitch = Mth.lerp(partialTicks, this.xRotO, this.xRot) + (float) (Math.PI / 2);
        renderQuad(consumer, camera, partialTicks, rotation -> rotation.rotateY(yaw).rotateX(-pitch).rotateY(spin));
        renderQuad(consumer, camera, partialTicks, rotation -> rotation.rotateY((float) -Math.PI + yaw).rotateX(pitch).rotateY(spin));
    }

    private void renderQuad(VertexConsumer consumer, Camera camera, float partialTicks, Consumer<Quaternionf> transforms) {
        Vec3 cameraPos = camera.getPosition();
        float px = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x());
        float py = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y());
        float pz = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z());
        Vector3f axis = new Vector3f(0.5F, 0.5F, 0.5F).normalize();
        Quaternionf rotation = new Quaternionf().setAngleAxis(0.0F, axis.x(), axis.y(), axis.z());
        transforms.accept(rotation);
        Vector3f[] corners = new Vector3f[]{
                new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
        };
        float size = this.getQuadSize(partialTicks);
        for (Vector3f corner : corners) {
            corner.rotate(rotation);
            corner.mul(size);
            corner.add(px, py, pz);
        }
        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int light = this.getLightColor(partialTicks);
        consumer.addVertex(corners[0].x(), corners[0].y(), corners[0].z()).setUv(u1, v1).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
        consumer.addVertex(corners[1].x(), corners[1].y(), corners[1].z()).setUv(u1, v0).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
        consumer.addVertex(corners[2].x(), corners[2].y(), corners[2].z()).setUv(u0, v0).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
        consumer.addVertex(corners[3].x(), corners[3].y(), corners[3].z()).setUv(u0, v1).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
    }

    @Override
    public int getLightColor(float partialTick) {
        return 240;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        Optional<Vec3> target = destination.getPosition(this.level);
        if (target.isEmpty()) {
            this.remove();
            return;
        }
        int remaining = this.lifetime - this.age;
        double step = 1.0D / (double) remaining;
        Vec3 position = target.get();
        this.x = Mth.lerp(step, this.x, position.x());
        this.y = Mth.lerp(step, this.y, position.y());
        this.z = Mth.lerp(step, this.z, position.z());
        double dx = this.x - position.x();
        double dy = this.y - position.y();
        double dz = this.z - position.z();
        this.yRotO = this.yRot;
        this.yRot = (float) Mth.atan2(dx, dz);
        this.xRotO = this.xRot;
        this.xRot = (float) Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz));
        this.setSpriteFromAge(spriteSet);
        if (hueCycle) {
            applyHue();
        }
    }

    private void applyHue() {
        int color = Mth.hsvToRgb((this.level.getGameTime() % HUE_CYCLE_TICKS) / (float) HUE_CYCLE_TICKS, 1.0F, 1.0F);
        this.rCol = ((color >> 16) & 0xFF) / 255.0F;
        this.gCol = ((color >> 8) & 0xFF) / 255.0F;
        this.bCol = (color & 0xFF) / 255.0F;
    }

    public static class Provider implements ParticleProvider<VibrationLikeParticleOption> {
        private final SpriteSet spriteSet;

        public Provider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(@NotNull VibrationLikeParticleOption option, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            VibrationLikeParticle particle = new VibrationLikeParticle(level, x, y, z, option, spriteSet);
            particle.setAlpha(1.0F);
            return particle;
        }
    }
}
