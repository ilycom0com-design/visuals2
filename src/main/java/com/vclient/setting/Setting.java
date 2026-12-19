package com.vclient.setting;

import com.vclient.util.Anim;

import java.util.Locale;

public abstract class Setting {
    public final String name;
    /** Used by the GUI for smooth knob / slider animation. */
    public final Anim anim = new Anim();

    protected Setting(String name) {
        this.name = name;
    }

    public static final class Bool extends Setting {
        public boolean value;

        public Bool(String name, boolean def) {
            super(name);
            this.value = def;
            this.anim.set(def ? 1 : 0);
        }

        public void toggle() {
            value = !value;
        }
    }

    public static final class Num extends Setting {
        public final double min;
        public final double max;
        public final double step;
        private double target;
        private double current;
        private long last = System.nanoTime();

        public Num(String name, double def, double min, double max, double step) {
            super(name);
            this.min = min;
            this.max = max;
            this.step = step;
            this.target = def;
            this.current = def;
            this.anim.set((def - min) / (max - min));
        }

        public double get() {
            return target;
        }

        public float f() {
            return (float) target;
        }

        public void set(double v) {
            v = Math.max(min, Math.min(max, v));
            if (step > 0) {
                v = Math.round((v - min) / step) * step + min;
            }
            v = Math.round(v * 10000.0) / 10000.0;
            this.target = Math.max(min, Math.min(max, v));
        }

        public void setInstant(double v) {
            set(v);
            this.current = this.target;
            this.anim.set((target - min) / (max - min));
        }

        /** Smoothed value: glides towards the target, so slider changes animate in the world. */
        public double smooth() {
            long now = System.nanoTime();
            double dt = Math.min(0.25, (now - last) / 1.0e9);
            last = now;
            current += (target - current) * (1.0 - Math.exp(-14.0 * dt));
            return current;
        }

        public String display() {
            if (step >= 1.0) {
                return String.valueOf((int) Math.round(target));
            }
            return String.format(Locale.ROOT, step < 0.1 ? "%.2f" : "%.1f", target);
        }
    }

    public static final class Mode extends Setting {
        public final String[] modes;
        public int index;

        public Mode(String name, int def, String... modes) {
            super(name);
            this.modes = modes;
            this.index = def;
        }

        public String get() {
            return modes[index];
        }

        public void next() {
            index = (index + 1) % modes.length;
        }

        public void prev() {
            index = (index + modes.length - 1) % modes.length;
        }

        public void set(String v) {
            for (int i = 0; i < modes.length; i++) {
                if (modes[i].equalsIgnoreCase(v)) {
                    index = i;
                    return;
                }
            }
        }
    }
}
