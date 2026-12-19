package com.vclient.module;

import net.minecraft.client.MinecraftClient;

public final class FullbrightModule extends Module {
    private double oldGamma = -1.0;

    public FullbrightModule() {
        super("Fullbright", "Maximum brightness everywhere", Category.VISUALS);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.options.gamma < 15.0) {
            if (oldGamma < 0) {
                oldGamma = mc.options.gamma;
            }
            mc.options.gamma = 16.0;
        }
    }

    @Override
    public void onDisable() {
        restore();
    }

    public void restore() {
        if (oldGamma >= 0) {
            MinecraftClient.getInstance().options.gamma = oldGamma;
            oldGamma = -1.0;
        }
    }
}
