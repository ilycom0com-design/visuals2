package com.vclient.module;

import com.vclient.setting.Setting;

public final class HudModule extends Module {
    public final Setting.Bool watermark = add(new Setting.Bool("Watermark", true));
    public final Setting.Bool arrayList = add(new Setting.Bool("Module list", true));
    public final Setting.Bool info = add(new Setting.Bool("Info (XYZ / FPS)", true));
    public final Setting.Bool animateColors = add(new Setting.Bool("Animated colors", true));
    public final Setting.Num hue = add(new Setting.Num("Accent hue", 215, 0, 360, 1));

    public HudModule() {
        super("HUD", "Watermark, module list, info and the GUI accent colour", Category.INTERFACE);
    }
}
