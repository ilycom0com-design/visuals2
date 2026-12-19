package com.vclient.module;

import com.vclient.setting.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public final class EspModule extends Module {
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Hostile mobs", false));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Bool items = add(new Setting.Bool("Items", false));

    public final Setting.Bool fill = add(new Setting.Bool("Fill", true));
    public final Setting.Num fillAlpha = add(new Setting.Num("Fill alpha", 14, 0, 60, 1));
    public final Setting.Num lineWidth = add(new Setting.Num("Line width", 2.0, 1.0, 4.0, 0.5));

    /** The shimmer is a brightness wave travelling over the ESP shape itself - the colour stays fixed. */
    public final Setting.Num shimmerSpeed = add(new Setting.Num("Shimmer speed", 0.25, 0.05, 1.5, 0.05));
    public final Setting.Num shimmerBands = add(new Setting.Num("Shimmer bands", 1.0, 0.5, 3.0, 0.1));
    public final Setting.Bool breathing = add(new Setting.Bool("Breathing", true));

    public final Setting.Bool walls = add(new Setting.Bool("Through walls", true));
    public final Setting.Num range = add(new Setting.Num("Range", 128, 16, 256, 8));
    public final Setting.Num hue = add(new Setting.Num("Hue", 195, 0, 360, 1));
    public final Setting.Num saturation = add(new Setting.Num("Saturation", 60, 0, 100, 1));

    public EspModule() {
        super("ESP", "Box ESP with a slowly shimmering outline", Category.VISUALS);
    }

    public boolean accepts(Entity e) {
        if (e instanceof PlayerEntity) {
            return players.value;
        }
        if (e instanceof ItemEntity) {
            return items.value;
        }
        if (e instanceof ArmorStandEntity) {
            return false;
        }
        if (e instanceof Monster) {
            return mobs.value;
        }
        if (e instanceof LivingEntity) {
            return animals.value;
        }
        return false;
    }

    public int rgb() {
        return MathHelper.hsvToRgb((float) (hue.get() / 360.0), (float) (saturation.get() / 100.0), 1.0f);
    }
}
