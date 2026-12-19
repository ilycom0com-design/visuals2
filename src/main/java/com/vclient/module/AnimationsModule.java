package com.vclient.module;

import com.vclient.setting.Setting;

public final class AnimationsModule extends Module {
    public final Setting.Mode mode = add(new Setting.Mode("Swing", 1, "Vanilla", "Smooth", "Whip", "Spin", "Poke"));
    public final Setting.Num duration = add(new Setting.Num("Swing duration", 1.0, 0.5, 3.0, 0.1));
    public final Setting.Bool noEquip = add(new Setting.Bool("No equip anim", false));

    public AnimationsModule() {
        super("Animations", "Smooth / custom swing animations", Category.HANDS);
    }
}
