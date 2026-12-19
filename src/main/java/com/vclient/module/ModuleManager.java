package com.vclient.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static EspModule esp;
    public static SnowModule snow;
    public static FullbrightModule fullbright;
    public static ZoomModule zoom;
    public static ViewModelModule mainHand;
    public static ViewModelModule offHand;
    public static AnimationsModule animations;
    public static HudModule hud;

    private ModuleManager() {
    }

    public static void init() {
        esp = register(new EspModule());
        snow = register(new SnowModule());
        fullbright = register(new FullbrightModule());
        zoom = register(new ZoomModule());
        mainHand = register(new ViewModelModule("Main Hand", true));
        offHand = register(new ViewModelModule("Off Hand", false));
        animations = register(new AnimationsModule());
        hud = register(new HudModule());

        // sensible defaults for a first launch
        esp.enabled = true;
        snow.enabled = true;
        hud.enabled = true;
        animations.enabled = true;
    }

    private static <T extends Module> T register(T module) {
        MODULES.add(module);
        return module;
    }

    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> byCategory(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) {
            if (m.category == category) {
                out.add(m);
            }
        }
        return out;
    }
}
