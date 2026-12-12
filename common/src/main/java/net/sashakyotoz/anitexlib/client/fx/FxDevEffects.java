package net.sashakyotoz.anitexlib.client.fx;

import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.anitexlib.api.common.utils.MathUtils;
import org.jetbrains.annotations.ApiStatus;

import java.util.LinkedHashMap;
import java.util.Map;

@ApiStatus.Internal
public class FxDevEffects {
    public static final int GOLD = 0xFFC83D;
    public static final int PALE_GOLD = 0xFFEFB0;
    public static final int AMBER = 0xE0861E;
    public static final int ECLIPSE_PURPLE = 0x9B4DFF;
    public static final int CORONA = 0xD7B8FF;
    public static final int ABYSS_VIOLET = 0x5B1E8C;
    public static final int GRIP_GLOW = 0xB86BFF;

    public static final Map<String, DevEffect> EFFECTS = new LinkedHashMap<>();

    static {
        add("shockwave", 12, 2.5F, ECLIPSE_PURPLE, (c, age, r, color) ->
                FxEffects.shockwave(c.consumer(), c.pose(), new Vec3(0.0D, 0.08D, 0.0D), age, FxEffects.ShockwaveStyle.of(r, color)));
        add("expanding_ring", 13, 8.0F, PALE_GOLD, (c, age, r, color) ->
                FxEffects.shockwave(c.consumer(), c.pose(), new Vec3(0.0D, 0.1D, 0.0D), age, FxEffects.ShockwaveStyle.expandingRing(r, color)));
        add("death_rays", 60, 1.0F, GOLD, (c, age, r, color) ->
                FxEffects.deathRays(c.consumer(), c.pose(), new Vec3(0.0D, 1.5D, 0.0D), Math.min(1.0F, age / 60.0F), 432L, age, FxEffects.DeathRaysStyle.of(color, r)));
        add("summoning_circle", 70, 3.0F, GOLD, (c, age, r, color) ->
                FxEffects.summoningCircle(c.consumer(), c.pose(), new Vec3(0.0D, 0.06D, 0.0D), MathUtils.fadeInOut(age, 70.0F, 10.0F, 15.0F), age,
                        new FxEffects.SummoningCircleStyle(color, AMBER, PALE_GOLD, r, 8, 16, 0.03F)));
        add("pillar_flash", 20, 4.0F, PALE_GOLD, (c, age, r, color) -> {
            for (int i = 0; i < 4; i++) {
                FxEffects.pillarFlash(c.consumer(), c.pose(), new Vec3(i + 1.0D, 0.05D, 0.0D), age / 20.0F, new FxEffects.PillarStyle(color, GOLD, r, 0.35F, 0.7F));
            }
        });
        add("sudden_orb", 40, 1.0F, PALE_GOLD, (c, age, r, color) ->
                FxEffects.chargeOrb(c.consumer(), c.pose(), new Vec3(0.0D, 1.5D, 0.0D), age / 40.0F, age, 0L,
                        FxEffects.ChargeOrbStyle.orb(color, 0.1F * r, 0.3F * r, 0.35F, 0.4F, 0.5F)));
        add("sunburst_orb", 80, 1.0F, PALE_GOLD, (c, age, r, color) ->
                FxEffects.chargeOrb(c.consumer(), c.pose(), new Vec3(0.0D, 3.0D, 0.0D), age / 80.0F, age, 13L,
                        FxEffects.ChargeOrbStyle.orb(color, 0.3F * r, 1.4F * r, 0.35F, 0.5F, 0.6F).withBands(10, 16)
                                .withRays(GOLD, 6, 18.0F, 1.0F * r, 3.0F * r, 0.0F, 0.7F, 0.03F)));
        add("hammer_orb", 40, 1.0F, GRIP_GLOW, (c, age, r, color) ->
                FxEffects.chargeOrb(c.consumer(), c.pose(), new Vec3(0.0D, 3.0D, 0.0D), age / 40.0F, age, 17L,
                        FxEffects.ChargeOrbStyle.orb(color, 0.25F * r, 0.55F * r, 0.3F, 0.4F, 0.9F)
                                .withRays(color, 6, 10.0F, 0.8F * r, 1.6F * r, 0.0F, 0.6F, 0.05F)));
        add("thrown_orb", 40, 1.0F, GRIP_GLOW, (c, age, r, color) ->
                FxEffects.chargeOrb(c.consumer(), c.pose(), new Vec3(0.0D, 1.0D, 0.0D), 0.0F, age, 7L,
                        FxEffects.ChargeOrbStyle.orb(color, 0.45F * r, 0.0F, 0.55F, 0.0F, 0.9F)
                                .withRays(color, 8, 0.0F, 1.2F * r, 0.0F, 0.6F, 0.0F, 0.2F)));
        add("layered_beam", 60, 8.0F, CORONA, (c, age, r, color) ->
                FxEffects.layeredBeam(c.consumer(), c.pose(), new Vec3(0.0D, 2.4D, 0.0D), new Vec3(r, 0.1D, 0.0D), null, age, 31L + (long) age,
                        FxEffects.LayeredBeamStyle.of(color, ECLIPSE_PURPLE)));
        add("split_beam", 60, 8.0F, CORONA, (c, age, r, color) ->
                FxEffects.layeredBeam(c.consumer(), c.pose(), new Vec3(0.0D, 2.4D, 0.0D), new Vec3(r, 0.1D, r * 0.4D), new Vec3(r, 0.1D, -r * 0.4D), age, 31L + (long) age,
                        FxEffects.LayeredBeamStyle.of(color, ECLIPSE_PURPLE)));
        add("ring_train", 70, 16.0F, CORONA, (c, age, r, color) ->
                FxEffects.ringTrain(c.consumer(), c.pose(), new Vec3(0.0D, 0.08D, 0.0D), age,
                        new FxEffects.RingTrainStyle(color, FxEffects.WHITE, ECLIPSE_PURPLE, new int[]{0, 14}, 0.45D, 1.5D, r)));
        add("landing_telegraph", 34, 7.0F, CORONA, (c, age, r, color) ->
                FxEffects.landingTelegraph(c.consumer(), c.pose(), new Vec3(0.0D, 0.07D, 0.0D), Math.min(1.0F, age / 34.0F), age,
                        FxEffects.TelegraphStyle.of(color, ECLIPSE_PURPLE, r)));
        add("area_telegraph", 40, 7.0F, GRIP_GLOW, (c, age, r, color) ->
                FxEffects.areaTelegraph(c.consumer(), c.pose(), new Vec3(0.0D, 0.07D, 0.0D), Math.min(1.0F, age / 40.0F), age,
                        FxEffects.TelegraphStyle.of(color, ABYSS_VIOLET, r)));
        add("shield_dome", 60, 2.0F, GRIP_GLOW, (c, age, r, color) ->
                FxEffects.shieldDome(c.consumer(), c.pose(), Vec3.ZERO, r, MathUtils.fadeInOut(age, 60.0F, 5.0F, 6.0F), age, c.eye(),
                        new FxEffects.ShieldStyle(color, ABYSS_VIOLET)));
        add("tether", 60, 6.0F, GOLD, (c, age, r, color) ->
                FxEffects.tether(c.consumer(), c.pose(), new Vec3(0.0D, 1.0D, 0.0D), new Vec3(r, 2.0D, 0.0D), age, 0.0F,
                        new FxEffects.TetherStyle(color, AMBER, PALE_GOLD)));
    }

    private static void add(String name, int durationTicks, float defaultRadius, int defaultColor, DevRenderer renderer) {
        EFFECTS.put(name, new DevEffect(name, durationTicks, defaultRadius, defaultColor, renderer));
    }

    @FunctionalInterface
    public interface DevRenderer {
        void render(FxContext context, float ageTicks, float radius, int color);
    }

    public record DevEffect(String name, int durationTicks, float defaultRadius, int defaultColor, DevRenderer renderer) {
    }
}
