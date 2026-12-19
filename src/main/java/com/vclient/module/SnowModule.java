package com.vclient.module;

import com.vclient.setting.Setting;

public final class SnowModule extends Module {
    public final Setting.Num amount = add(new Setting.Num("Amount", 250, 20, 800, 10));
    public final Setting.Num speed = add(new Setting.Num("Speed", 1.0, 0.2, 4.0, 0.1));
    public final Setting.Num size = add(new Setting.Num("Size", 1.0, 0.5, 3.0, 0.1));
    public final Setting.Num wind = add(new Setting.Num("Wind", 0.3, -2.0, 2.0, 0.1));
    public final Setting.Bool menus = add(new Setting.Bool("In menus", true));

    public SnowModule() {
        super("Snow", "Animated falling snow overlay", Category.VISUALS);
    }
}
