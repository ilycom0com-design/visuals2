package com.vclient.util;

public final class Easing {
    private Easing() {
    }

    public static double outCubic(double t) {
        double u = 1.0 - t;
        return 1.0 - u * u * u;
    }

    public static double inOutSine(double t) {
        return 0.5 - 0.5 * Math.cos(Math.PI * t);
    }

    public static double outBack(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1.0;
        double u = t - 1.0;
        return 1.0 + c3 * u * u * u + c1 * u * u;
    }
}
