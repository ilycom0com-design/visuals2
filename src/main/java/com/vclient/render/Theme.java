package com.vclient.render;

import com.vclient.module.ModuleManager;
import net.minecraft.util.math.MathHelper;

public final class Theme {
    private Theme() {
    }

    public static int accentRgb(double hueOffsetDeg) {
        double h = ((ModuleManager.hud.hue.get() + hueOffsetDeg) % 360.0 + 360.0) % 360.0;
        return MathHelper.hsvToRgb((float) (h / 360.0), 0.55f, 1.0f);
    }

    public static int accent(double hueOffsetDeg, double alpha) {
        return RenderUtil.argb(accentRgb(hueOffsetDeg), alpha);
    }
}
