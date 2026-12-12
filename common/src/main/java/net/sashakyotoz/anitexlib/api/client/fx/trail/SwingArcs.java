package net.sashakyotoz.anitexlib.api.client.fx.trail;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class SwingArcs {
    public static final SwingArc HORIZONTAL = new SwingArc(0.0F, 1.2F, 0.1F, 0.9F, 2.4F, -75.0F, 150.0F, 90.0F, 0.0F, 0.0F, 6, 4, SwingArc.Easing.EASE_OUT_QUAD, 48);
    public static final SwingArc BACKHAND = HORIZONTAL.withSweep(75.0F, -150.0F, 90.0F);
    public static final SwingArc CIRCULAR = new SwingArc(0.0F, 1.1F, 0.0F, 0.9F, 2.4F, -90.0F, 360.0F, 150.0F, 0.0F, 0.0F, 8, 4, SwingArc.Easing.EASE_OUT_QUAD, 64);
    public static final SwingArc SPIN_CCW = new SwingArc(0.0F, 1.1F, 0.0F, 0.6F, 2.7F, -90.0F, 360.0F, 220.0F, 0.0F, 0.0F, 10, 5, SwingArc.Easing.EASE_IN_OUT_QUAD, 64);
    public static final SwingArc SPIN_CW = SPIN_CCW.withSweep(90.0F, -360.0F, 220.0F);
    public static final SwingArc OVERHEAD = new SwingArc(0.0F, 1.4F, 0.1F, 0.8F, 2.4F, 120.0F, -160.0F, 100.0F, 0.0F, 90.0F, 7, 4, SwingArc.Easing.EASE_OUT_QUAD, 48);
    public static final SwingArc SOMERSAULT = new SwingArc(0.0F, 0.9F, 0.0F, 0.6F, 2.2F, 90.0F, -360.0F, 200.0F, 0.0F, 90.0F, 12, 5, SwingArc.Easing.EASE_IN_OUT_QUAD, 64);
    public static final SwingArc THRUST = new SwingArc(0.0F, 1.3F, 0.2F, 0.6F, 3.2F, 0.0F, 0.0F, 7.0F, 0.0F, 0.0F, 5, 4, SwingArc.Easing.EASE_OUT_QUAD, 8);
    public static final SwingArc CYCLONE = new SwingArc(0.0F, 1.0F, 0.0F, 0.8F, 2.6F, -90.0F, 1080.0F, 300.0F, 0.0F, 0.0F, 30, 6, SwingArc.Easing.EASE_IN_OUT_QUAD, 64);

    private static final Map<String, SwingArc> BY_NAME = new LinkedHashMap<>();

    static {
        BY_NAME.put("horizontal", HORIZONTAL);
        BY_NAME.put("backhand", BACKHAND);
        BY_NAME.put("circular", CIRCULAR);
        BY_NAME.put("spin_ccw", SPIN_CCW);
        BY_NAME.put("spin_cw", SPIN_CW);
        BY_NAME.put("overhead", OVERHEAD);
        BY_NAME.put("somersault", SOMERSAULT);
        BY_NAME.put("thrust", THRUST);
        BY_NAME.put("cyclone", CYCLONE);
    }

    public static Map<String, SwingArc> byName() {
        return Collections.unmodifiableMap(BY_NAME);
    }
}
