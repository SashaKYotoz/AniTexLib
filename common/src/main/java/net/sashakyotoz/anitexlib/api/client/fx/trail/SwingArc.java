package net.sashakyotoz.anitexlib.api.client.fx.trail;

import net.minecraft.util.Mth;

public record SwingArc(float pivotRight, float pivotUp, float pivotForward,
                       float innerRadius, float outerRadius,
                       float startAngle, float sweep, float tailAngle,
                       float pitch, float roll,
                       int durationTicks, int fadeTicks, Easing easing, int segmentsPerTurn) {
    public SwingArc withPivot(float right, float up, float forward) {
        return new SwingArc(right, up, forward, innerRadius, outerRadius, startAngle, sweep, tailAngle, pitch, roll, durationTicks, fadeTicks, easing, segmentsPerTurn);
    }

    public SwingArc withRadii(float inner, float outer) {
        return new SwingArc(pivotRight, pivotUp, pivotForward, inner, outer, startAngle, sweep, tailAngle, pitch, roll, durationTicks, fadeTicks, easing, segmentsPerTurn);
    }

    public SwingArc withSweep(float start, float sweep, float tail) {
        return new SwingArc(pivotRight, pivotUp, pivotForward, innerRadius, outerRadius, start, sweep, tail, pitch, roll, durationTicks, fadeTicks, easing, segmentsPerTurn);
    }

    public SwingArc withTilt(float pitch, float roll) {
        return new SwingArc(pivotRight, pivotUp, pivotForward, innerRadius, outerRadius, startAngle, sweep, tailAngle, pitch, roll, durationTicks, fadeTicks, easing, segmentsPerTurn);
    }

    public SwingArc withTiming(int durationTicks, int fadeTicks, Easing easing) {
        return new SwingArc(pivotRight, pivotUp, pivotForward, innerRadius, outerRadius, startAngle, sweep, tailAngle, pitch, roll, durationTicks, fadeTicks, easing, segmentsPerTurn);
    }

    public int totalTicks() {
        return durationTicks + fadeTicks;
    }

    public enum Easing {
        LINEAR,
        EASE_OUT_QUAD,
        EASE_IN_OUT_QUAD,
        EASE_IN_OUT_CIRC;

        public float apply(float t) {
            float x = Mth.clamp(t, 0.0F, 1.0F);
            return switch (this) {
                case LINEAR -> x;
                case EASE_OUT_QUAD -> 1.0F - (1.0F - x) * (1.0F - x);
                case EASE_IN_OUT_QUAD -> x < 0.5F ? 2.0F * x * x : 1.0F - (-2.0F * x + 2.0F) * (-2.0F * x + 2.0F) / 2.0F;
                case EASE_IN_OUT_CIRC -> x < 0.5F
                        ? (1.0F - Mth.sqrt(1.0F - (2.0F * x) * (2.0F * x))) / 2.0F
                        : (Mth.sqrt(1.0F - (-2.0F * x + 2.0F) * (-2.0F * x + 2.0F)) + 1.0F) / 2.0F;
            };
        }
    }
}
