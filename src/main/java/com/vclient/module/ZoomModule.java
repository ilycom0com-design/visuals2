package com.vclient.module;

import com.vclient.VClient;
import com.vclient.setting.Setting;
import com.vclient.util.Anim;

public final class ZoomModule extends Module {
    public final Setting.Num amount = add(new Setting.Num("Zoom", 4.0, 1.5, 10.0, 0.5));
    public final Setting.Num smoothness = add(new Setting.Num("Smoothness", 9, 3, 20, 1));

    private final Anim factor = new Anim(1.0);

    public ZoomModule() {
        super("Zoom", "Hold C to zoom smoothly", Category.VISUALS);
    }

    /** Called once per frame from the FOV hook. */
    public double currentFactor() {
        boolean held = enabled && VClient.zoomKey != null && VClient.zoomKey.isPressed();
        return factor.update(held ? amount.get() : 1.0, smoothness.get());
    }
}
