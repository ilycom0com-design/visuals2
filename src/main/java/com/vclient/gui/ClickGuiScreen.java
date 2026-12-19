package com.vclient.gui;

import com.vclient.VClient;
import com.vclient.config.ConfigManager;
import com.vclient.module.Category;
import com.vclient.module.Module;
import com.vclient.module.ModuleManager;
import com.vclient.render.RenderUtil;
import com.vclient.render.Theme;
import com.vclient.setting.Setting;
import com.vclient.util.Anim;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    private static final int PW = 128;
    private static final int HEADER = 20;
    private static final int ROW = 17;
    private static final int ROW_BOOL = 16;
    private static final int ROW_NUM = 22;

    private static final int HIT_HEADER = 0;
    private static final int HIT_MODULE = 1;
    private static final int HIT_SETTING = 2;

    /** Panel positions survive closing and re-opening the GUI. */
    private static final Map<Category, int[]> POSITIONS = new EnumMap<>(Category.class);

    private static final class Panel {
        final Category category;
        final int[] pos;

        Panel(Category category, int[] pos) {
            this.category = category;
            this.pos = pos;
        }
    }

    private static final class Hit {
        final int type;
        final int x;
        final int y;
        final int w;
        final int h;
        final Object ref;
        final Panel panel;

        Hit(int type, int x, int y, int w, int h, Object ref, Panel panel) {
            this.type = type;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.ref = ref;
            this.panel = panel;
        }

        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Panel> panels = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private final Anim open = new Anim();
    private final Anim scrollAnim = new Anim();
    private double scrollTarget;
    private double maxBottom;

    private Panel dragPanel;
    private int dragDX;
    private int dragDY;
    private Setting.Num slider;
    private int sliderX;
    private int sliderW;

    public ClickGuiScreen() {
        super(new LiteralText("VClient"));
        for (Category c : Category.values()) {
            int[] pos = POSITIONS.computeIfAbsent(c, k -> new int[]{24 + k.ordinal() * (PW + 12), 24});
            panels.add(new Panel(c, pos));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        ConfigManager.save();
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float delta) {
        hits.clear();
        double o = open.update(1.0, 9.0);
        double sc = scrollAnim.update(scrollTarget, 14.0);

        RenderUtil.gradient(ms, 0, 0, width, height,
                RenderUtil.argb(0x000000, 0.30 * o), RenderUtil.argb(0x000000, 0.30 * o),
                Theme.accent(60, 0.22 * o), Theme.accent(0, 0.22 * o));

        Module hovered = null;
        double bottom = 0;

        for (Panel p : panels) {
            List<Module> mods = ModuleManager.byCategory(p.category);
            int px = p.pos[0];
            int py = (int) Math.round(p.pos[1] + sc + (1.0 - o) * 14.0);

            double content = 0;
            for (Module m : mods) {
                m.expandAnim.update(m.expanded ? 1.0 : 0.0, 12.0);
                content += ROW + settingsHeight(m) * m.expandAnim.get();
            }
            int panelH = HEADER + (int) Math.round(content) + 2;
            bottom = Math.max(bottom, p.pos[1] + panelH + 4);

            // body
            DrawableHelper.fill(ms, px, py, px + PW, py + panelH, RenderUtil.argb(0x101319, 0.88 * o));
            // header
            DrawableHelper.fill(ms, px, py, px + PW, py + HEADER, RenderUtil.argb(0x0A0C10, 0.96 * o));
            RenderUtil.gradient(ms, px, py + HEADER - 2, px + PW, py + HEADER,
                    Theme.accent(0, o), Theme.accent(60, o), Theme.accent(60, o), Theme.accent(0, o));
            String title = p.category.label;
            text(ms, title, px + (PW - textRenderer.getWidth(title)) / 2.0f, py + 6, RenderUtil.argb(0xFFFFFF, o));
            hits.add(new Hit(HIT_HEADER, px, py, PW, HEADER, p, p));

            int cy = py + HEADER;
            for (Module m : mods) {
                double tg = m.toggleAnim.get();
                boolean over = mouseX >= px && mouseX < px + PW && mouseY >= cy && mouseY < cy + ROW;
                if (over) {
                    hovered = m;
                    DrawableHelper.fill(ms, px, cy, px + PW, cy + ROW, RenderUtil.argb(0xFFFFFF, 0.06 * o));
                }
                if (tg > 0.01) {
                    RenderUtil.gradient(ms, px, cy, px + PW, cy + ROW,
                            Theme.accent(0, 0.50 * tg * o), Theme.accent(50, 0.20 * tg * o),
                            Theme.accent(50, 0.20 * tg * o), Theme.accent(0, 0.50 * tg * o));
                    DrawableHelper.fill(ms, px, cy, px + 2, cy + ROW, Theme.accent(0, tg * o));
                }
                int nameCol = RenderUtil.lerp(0xFF98A0AC, 0xFFFFFFFF, tg);
                text(ms, m.name, px + 7, cy + 5, RenderUtil.mulAlpha(nameCol, o));
                if (!m.settings.isEmpty()) {
                    String mark = m.expanded ? "-" : "+";
                    text(ms, mark, px + PW - 11, cy + 5, RenderUtil.argb(0x8A93A0, o));
                }
                hits.add(new Hit(HIT_MODULE, px, cy, PW, ROW, m, p));
                cy += ROW;

                double sh = settingsHeight(m) * m.expandAnim.get();
                if (sh > 0.5 && !m.settings.isEmpty()) {
                    int clipTop = cy;
                    int clipBot = cy + (int) Math.ceil(sh);
                    scissor(px, clipTop, PW, clipBot - clipTop);
                    int sy = cy;
                    for (Setting s : m.settings) {
                        int rh = rowHeight(s);
                        drawSetting(ms, s, p, px, sy, rh, o, clipBot);
                        sy += rh;
                    }
                    GL11.glDisable(GL11.GL_SCISSOR_TEST);
                    cy += (int) Math.round(sh);
                }
            }
        }
        maxBottom = bottom;

        if (hovered != null && o > 0.9) {
            drawTooltip(ms, hovered.description, mouseX + 10, mouseY + 8);
        }
    }

    private void drawSetting(MatrixStack ms, Setting s, Panel p, int x, int y, int h, double o, int clipBot) {
        DrawableHelper.fill(ms, x, y, x + PW, y + h, RenderUtil.argb(0x000000, 0.28 * o));
        int textCol = RenderUtil.argb(0xD0D5DD, o);

        if (s instanceof Setting.Bool) {
            Setting.Bool b = (Setting.Bool) s;
            double a = s.anim.update(b.value ? 1.0 : 0.0, 14.0);
            text(ms, s.name, x + 8, y + (h - 8) / 2.0f, textCol);
            int sx = x + PW - 28;
            int sy = y + (h - 9) / 2;
            int track = RenderUtil.lerp(0xFF3A404B, Theme.accent(0, 1.0), a);
            DrawableHelper.fill(ms, sx, sy, sx + 19, sy + 9, RenderUtil.mulAlpha(track, o));
            int kx = sx + 1 + (int) Math.round(a * 10.0);
            DrawableHelper.fill(ms, kx, sy + 1, kx + 7, sy + 8, RenderUtil.argb(0xFFFFFF, o));
        } else if (s instanceof Setting.Num) {
            Setting.Num n = (Setting.Num) s;
            double frac = (n.get() - n.min) / (n.max - n.min);
            double f = s.anim.update(frac, 16.0);
            text(ms, s.name, x + 8, y + 3, textCol);
            String val = n.display();
            text(ms, val, x + PW - 8 - textRenderer.getWidth(val), y + 3, RenderUtil.mulAlpha(Theme.accent(0, 1.0), o));
            int bx = x + 8;
            int bw = PW - 16;
            int by = y + h - 7;
            DrawableHelper.fill(ms, bx, by, bx + bw, by + 3, RenderUtil.argb(0xFFFFFF, 0.14 * o));
            int fw = (int) Math.round(bw * f);
            if (fw > 0) {
                RenderUtil.gradient(ms, bx, by, bx + fw, by + 3,
                        Theme.accent(0, o), Theme.accent(50, o), Theme.accent(50, o), Theme.accent(0, o));
            }
            DrawableHelper.fill(ms, bx + fw - 1, by - 1, bx + fw + 2, by + 4, RenderUtil.argb(0xFFFFFF, o));
        } else if (s instanceof Setting.Mode) {
            Setting.Mode md = (Setting.Mode) s;
            text(ms, s.name, x + 8, y + (h - 8) / 2.0f, textCol);
            String val = md.get();
            text(ms, val, x + PW - 8 - textRenderer.getWidth(val), y + (h - 8) / 2.0f,
                    RenderUtil.mulAlpha(Theme.accent(0, 1.0), o));
        }

        // only rows that are fully revealed can be clicked
        if (y + h <= clipBot + 1) {
            hits.add(new Hit(HIT_SETTING, x, y, PW, h, s, p));
        }
    }

    private void drawTooltip(MatrixStack ms, String text, int x, int y) {
        int w = textRenderer.getWidth(text) + 8;
        if (x + w > width - 4) {
            x = width - w - 4;
        }
        DrawableHelper.fill(ms, x, y, x + w, y + 14, RenderUtil.argb(0x0A0C10, 0.94));
        DrawableHelper.fill(ms, x, y, x + 2, y + 14, Theme.accent(0, 1.0));
        text(ms, text, x + 5, y + 3, 0xFFD8DCE4);
    }

    private void text(MatrixStack ms, String s, float x, float y, int argb) {
        if (((argb >>> 24) & 255) < 8) {
            return; // vanilla would render alpha < 4 as fully opaque
        }
        textRenderer.drawWithShadow(ms, s, x, y, argb);
    }

    private void scissor(int x, int y, int w, int h) {
        double scale = client.getWindow().getScaleFactor();
        int fbh = client.getWindow().getFramebufferHeight();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * scale), (int) (fbh - (y + h) * scale), Math.max(0, (int) (w * scale)), Math.max(0, (int) (h * scale)));
    }

    private static int rowHeight(Setting s) {
        return s instanceof Setting.Num ? ROW_NUM : ROW_BOOL;
    }

    private static int settingsHeight(Module m) {
        int h = 0;
        for (Setting s : m.settings) {
            h += rowHeight(s);
        }
        return h;
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!h.contains(mx, my)) {
                continue;
            }
            switch (h.type) {
                case HIT_HEADER:
                    if (button == 0) {
                        dragPanel = h.panel;
                        dragDX = (int) mx - h.panel.pos[0];
                        dragDY = (int) (my - (h.panel.pos[1] + scrollAnim.get()));
                    }
                    return true;
                case HIT_MODULE: {
                    Module m = (Module) h.ref;
                    if (button == 0) {
                        m.toggle();
                    } else if (button == 1 && !m.settings.isEmpty()) {
                        m.expanded = !m.expanded;
                    }
                    return true;
                }
                case HIT_SETTING: {
                    Setting s = (Setting) h.ref;
                    if (s instanceof Setting.Bool && button == 0) {
                        ((Setting.Bool) s).toggle();
                    } else if (s instanceof Setting.Mode) {
                        if (button == 0) {
                            ((Setting.Mode) s).next();
                        } else if (button == 1) {
                            ((Setting.Mode) s).prev();
                        }
                    } else if (s instanceof Setting.Num && button == 0) {
                        slider = (Setting.Num) s;
                        sliderX = h.x + 8;
                        sliderW = PW - 16;
                        updateSlider(mx);
                    }
                    return true;
                }
                default:
                    break;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragPanel != null) {
            dragPanel.pos[0] = (int) mx - dragDX;
            dragPanel.pos[1] = (int) (my - dragDY - scrollAnim.get());
            return true;
        }
        if (slider != null) {
            updateSlider(mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragPanel = null;
        slider = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        double limit = Math.max(0.0, maxBottom - height + 30.0);
        scrollTarget = MathHelper.clamp(scrollTarget + amount * 26.0, -limit, 0.0);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (VClient.guiKey != null && VClient.guiKey.matchesKey(keyCode, scanCode)) {
            onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void updateSlider(double mx) {
        double t = MathHelper.clamp((mx - sliderX) / sliderW, 0.0, 1.0);
        slider.set(slider.min + (slider.max - slider.min) * t);
    }
}
