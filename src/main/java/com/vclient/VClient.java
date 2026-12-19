package com.vclient;

import com.vclient.config.ConfigManager;
import com.vclient.gui.ClickGuiScreen;
import com.vclient.module.Module;
import com.vclient.module.ModuleManager;
import com.vclient.render.EspRenderer;
import com.vclient.render.HudRenderer;
import com.vclient.render.SnowRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class VClient implements ClientModInitializer {
    public static KeyBinding guiKey;
    public static KeyBinding zoomKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vclient.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.vclient"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.vclient"));

        ClientTickEvents.END_CLIENT_TICK.register(VClient::tick);
        HudRenderCallback.EVENT.register(HudRenderer::render);
        WorldRenderEvents.LAST.register(EspRenderer::render);

        // snow on the title screen and other menus that are shown without a world
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
                ScreenEvents.afterRender(screen).register((s, matrices, mouseX, mouseY, tickDelta) -> {
                    if (client.world == null && ModuleManager.snow.menus.value) {
                        SnowRenderer.render(matrices, s.width, s.height);
                    }
                }));

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ModuleManager.fullbright.restore();
            ConfigManager.save();
        });
    }

    private static void tick(MinecraftClient mc) {
        while (guiKey.wasPressed()) {
            if (mc.currentScreen == null) {
                mc.openScreen(new ClickGuiScreen());
            }
        }
        if (mc.world == null) {
            return;
        }
        for (Module m : ModuleManager.all()) {
            if (m.enabled) {
                m.onTick(mc);
            }
        }
    }
}
