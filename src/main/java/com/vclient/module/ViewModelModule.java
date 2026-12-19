package com.vclient.module;

import com.vclient.setting.Setting;

/** Position / rotation / scale of one first-person hand. Values glide smoothly when changed. */
public final class ViewModelModule extends Module {
    public final boolean main;

    public final Setting.Num x = add(new Setting.Num("X", 0, -1.5, 1.5, 0.01));
    public final Setting.Num y = add(new Setting.Num("Y", 0, -1.5, 1.5, 0.01));
    public final Setting.Num z = add(new Setting.Num("Z", 0, -1.5, 1.5, 0.01));
    public final Setting.Num rotX = add(new Setting.Num("Rotate X", 0, -180, 180, 1));
    public final Setting.Num rotY = add(new Setting.Num("Rotate Y", 0, -180, 180, 1));
    public final Setting.Num rotZ = add(new Setting.Num("Rotate Z", 0, -180, 180, 1));
    public final Setting.Num scale = add(new Setting.Num("Scale", 1.0, 0.3, 2.0, 0.01));

    public ViewModelModule(String name, boolean main) {
        super(name, main ? "Move / rotate / scale your main hand" : "Move / rotate / scale your off hand", Category.HANDS);
        this.main = main;
    }
}
