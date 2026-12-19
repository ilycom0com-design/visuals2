package com.vclient.module;

import com.vclient.setting.Setting;
import com.vclient.util.Anim;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();

    public boolean enabled;
    public boolean expanded;

    /** 0..1, driven by the HUD every frame; read by the GUI and the arraylist. */
    public final Anim toggleAnim = new Anim();
    /** 0..1, driven by the GUI. */
    public final Anim expandAnim = new Anim();

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean value) {
        if (enabled == value) {
            return;
        }
        enabled = value;
        if (value) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public void onTick(MinecraftClient mc) {
    }
}
