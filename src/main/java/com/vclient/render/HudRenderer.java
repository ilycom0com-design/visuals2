package com.vclient.render;

import com.vclient.module.HudModule;
import com.vclient.module.Module;
import com.vclient.module.ModuleManager;
import com.vclient.util.Easing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.List;

public final class HudRenderer {
    private static long lastFrame = System.nanoTime();
    private static double fps = 60.0;

    private HudRenderer() {
    }

    public static void render(MatrixStack ms, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.nanoTime();
        double dt = (now - lastFrame) / 1.0e9;
        lastFrame = now;
        if (dt > 0.0 && dt < 1.0) {
            fps += ((1.0 / dt) - fps) * Math.min(1.0, dt * 3.0);
        }

        // keep every module's toggle animation moving, even when the HUD list is hidden
        for (Module m : ModuleManager.all()) {
            m.toggleAnim.update(m.enabled ? 1.0 : 0.0, 10.0);
        }

        if (mc.options.hudHidden || mc.player == null) {
            return;
        }

        int w = mc.getWindow().getScaledWidth();
        int h = mc.getWindow().getScaledHeight();

        SnowRenderer.render(ms, w, h);

        HudModule hud = ModuleManager.hud;
        if (!hud.enabled) {
            return;
        }

        TextRenderer tr = mc.textRenderer;
        double time = now / 1.0e9;
        double drift = hud.animateColors.value ? Math.sin(time * 0.6) * 25.0 : 0.0;

        if (hud.watermark.value) {
            drawWatermark(ms, mc, tr, drift);
        }
        if (hud.arrayList.value) {
            drawModuleList(ms, tr, w, drift);
        }
        if (hud.info.value) {
            drawInfo(ms, mc, tr, w, h);
        }
    }

    private static void drawWatermark(MatrixStack ms, MinecraftClient mc, TextRenderer tr, double drift) {
        String name = "VClient";
        String rest = " | " + Math.round(fps) + " fps";
        int width = tr.getWidth(name) + tr.getWidth(rest) + 10;
        DrawableHelper.fill(ms, 4, 4, 4 + width, 17, RenderUtil.argb(0x0B0D12, 0.62));
        RenderUtil.gradient(ms, 4, 4, 4 + width, 5.5f,
                Theme.accent(drift, 1.0), Theme.accent(drift + 60, 1.0),
                Theme.accent(drift + 60, 1.0), Theme.accent(drift, 1.0));
        gradientText(ms, tr, name, 9, 7, drift, 14.0);
        tr.drawWithShadow(ms, rest, 9 + tr.getWidth(name), 7, 0xFFB9C0CC);
    }

    private static void drawModuleList(MatrixStack ms, TextRenderer tr, int w, double drift) {
        List<Module> list = new ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (m != ModuleManager.hud && m.toggleAnim.get() > 0.01) {
                list.add(m);
            }
        }
        list.sort((a, b) -> Integer.compare(tr.getWidth(b.name), tr.getWidth(a.name)));

        final int rowH = 11;
        double y = 4;
        int idx = 0;
        for (Module m : list) {
            double a = m.toggleAnim.get();
            double e = Easing.outCubic(a);
            int tw = tr.getWidth(m.name);
            int bw = tw + 8;
            int x = (int) Math.round(w - bw * e);
            int top = (int) Math.round(y);

            DrawableHelper.fill(ms, x - 1, top, w, top + rowH, RenderUtil.argb(0x0B0D12, 0.55 * a));
            int col = Theme.accent(drift + idx * 14.0, a);
            DrawableHelper.fill(ms, w - 2, top, w, top + rowH, col);
            if (((col >>> 24) & 255) >= 8) {
                tr.drawWithShadow(ms, m.name, x + 3, top + 2, col);
            }
            y += rowH * a;
            idx++;
        }
    }

    private static void drawInfo(MatrixStack ms, MinecraftClient mc, TextRenderer tr, int w, int h) {
        String xyz = String.format("XYZ  %.1f  %.1f  %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        String net = "";
        if (mc.player.networkHandler != null) {
            PlayerListEntry entry = mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                net = "   " + entry.getLatency() + " ms";
            }
        }
        String line = xyz + net;
        int tw = tr.getWidth(line);
        int x = w - tw - 8;
        int y = h - 14;
        DrawableHelper.fill(ms, x - 3, y - 2, w - 3, y + 10, RenderUtil.argb(0x0B0D12, 0.55));
        tr.drawWithShadow(ms, line, x, y, 0xFFD8DCE4);
    }

    private static void gradientText(MatrixStack ms, TextRenderer tr, String s, float x, float y, double hueStart, double step) {
        for (int i = 0; i < s.length(); i++) {
            String c = String.valueOf(s.charAt(i));
            tr.drawWithShadow(ms, c, x, y, Theme.accent(hueStart + i * step, 1.0));
            x += tr.getWidth(c);
        }
    }
}
