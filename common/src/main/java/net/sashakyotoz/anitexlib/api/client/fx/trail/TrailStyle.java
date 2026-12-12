package net.sashakyotoz.anitexlib.api.client.fx.trail;

import net.sashakyotoz.anitexlib.api.client.fx.FxColor;

public record TrailStyle(int headColor, int tailColor, float alpha, int edgeColor, float edgeWidth, float edgeAlpha,
                         Blend blend, float firstPersonAlpha) {
    public static final float DEFAULT_FIRST_PERSON_ALPHA = 0.6F;

    public static TrailStyle tint(int color) {
        return new TrailStyle(color, color, 0.5F, lighten(color), 0.08F, 0.8F, Blend.TINT, DEFAULT_FIRST_PERSON_ALPHA);
    }

    public static TrailStyle glow(int color) {
        return new TrailStyle(color, color, 0.5F, lighten(color), 0.08F, 0.8F, Blend.GLOW, DEFAULT_FIRST_PERSON_ALPHA);
    }

    public TrailStyle withColors(int head, int tail) {
        return new TrailStyle(head, tail, alpha, edgeColor, edgeWidth, edgeAlpha, blend, firstPersonAlpha);
    }

    public TrailStyle withAlpha(float alpha) {
        return new TrailStyle(headColor, tailColor, alpha, edgeColor, edgeWidth, edgeAlpha, blend, firstPersonAlpha);
    }

    public TrailStyle withEdge(int color, float width, float alpha) {
        return new TrailStyle(headColor, tailColor, this.alpha, color, width, alpha, blend, firstPersonAlpha);
    }

    public TrailStyle withFirstPersonAlpha(float firstPersonAlpha) {
        return new TrailStyle(headColor, tailColor, alpha, edgeColor, edgeWidth, edgeAlpha, blend, firstPersonAlpha);
    }

    private static int lighten(int color) {
        return FxColor.mix(0xFF000000 | color, 0xFFFFFFFF, 0.6F) & 0xFFFFFF;
    }

    public enum Blend {
        GLOW,
        TINT
    }
}
