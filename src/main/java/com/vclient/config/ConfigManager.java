package com.vclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.vclient.module.Module;
import com.vclient.module.ModuleManager;
import com.vclient.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("vclient.json");
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            for (Setting s : m.settings) {
                if (s instanceof Setting.Bool) {
                    o.addProperty(s.name, ((Setting.Bool) s).value);
                } else if (s instanceof Setting.Num) {
                    o.addProperty(s.name, ((Setting.Num) s).get());
                } else if (s instanceof Setting.Mode) {
                    o.addProperty(s.name, ((Setting.Mode) s).get());
                }
            }
            root.add(m.name, o);
        }
        try {
            Files.write(file(), GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
            // config is best-effort
        }
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) {
            return;
        }
        try {
            String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            JsonObject root = new JsonParser().parse(text).getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                if (!root.has(m.name)) {
                    continue;
                }
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) {
                    m.setEnabled(o.get("enabled").getAsBoolean());
                }
                for (Setting s : m.settings) {
                    JsonElement e = o.get(s.name);
                    if (e == null || e.isJsonNull()) {
                        continue;
                    }
                    if (s instanceof Setting.Bool) {
                        ((Setting.Bool) s).value = e.getAsBoolean();
                        s.anim.set(((Setting.Bool) s).value ? 1 : 0);
                    } else if (s instanceof Setting.Num) {
                        ((Setting.Num) s).setInstant(e.getAsDouble());
                    } else if (s instanceof Setting.Mode) {
                        ((Setting.Mode) s).set(e.getAsString());
                    }
                }
            }
        } catch (Exception ignored) {
            // corrupted config -> keep defaults
        }
    }
}
