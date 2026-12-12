package net.sashakyotoz.anitexlib.api.client.render;

public record BeamStyle(Shape shape, float bodyRadius, float spinRate, float capRadius, float vRepeatPerBlock,
                        float scrollSpeed, float lengthPadding, float uMax) {
    public static final BeamStyle GUARDIAN = new BeamStyle(Shape.SPINNING, 0.4F, -1.5F, 0.6F, 2.5F, 0.5F, 1.0F, 0.4999F);
    public static final BeamStyle TONGUE = new BeamStyle(Shape.CROSS, 0.1F, 0.0F, 0.0F, 0.5F, 0.2F, 0.0F, 0.499F);

    public BeamStyle withRadii(float bodyRadius, float capRadius) {
        return new BeamStyle(shape, bodyRadius, spinRate, capRadius, vRepeatPerBlock, scrollSpeed, lengthPadding, uMax);
    }

    public BeamStyle withScroll(float vRepeatPerBlock, float scrollSpeed) {
        return new BeamStyle(shape, bodyRadius, spinRate, capRadius, vRepeatPerBlock, scrollSpeed, lengthPadding, uMax);
    }

    public BeamStyle withSpinRate(float spinRate) {
        return new BeamStyle(shape, bodyRadius, spinRate, capRadius, vRepeatPerBlock, scrollSpeed, lengthPadding, uMax);
    }

    public enum Shape {
        SPINNING,
        CROSS
    }
}
