package com.vclient.util;

/** Time-based exponential smoothing: frame-rate independent, never overshoots. */
public final class Anim {
    private double value;
    private long last = System.nanoTime();

    public Anim() {
    }

    public Anim(double start) {
        this.value = start;
    }

    public double update(double target, double speed) {
        long now = System.nanoTime();
        double dt = Math.min(0.25, (now - last) / 1.0e9);
        last = now;
        value += (target - value) * (1.0 - Math.exp(-speed * dt));
        if (Math.abs(target - value) < 0.0005) {
            value = target;
        }
        return value;
    }

    public double get() {
        return value;
    }

    public void set(double v) {
        this.value = v;
    }
}
