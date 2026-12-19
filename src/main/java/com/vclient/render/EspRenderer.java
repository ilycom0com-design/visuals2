package com.vclient.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.vclient.module.EspModule;
import com.vclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Box ESP whose own shape shimmers: a brightness wave travels up the edges and faces while it also
 * drifts around the perimeter. The colour itself never changes.
 */
public final class EspRenderer {
    private static final long T0 = System.nanoTime();
    private static final int SEG = 14;   // vertical subdivisions
    private static final int HSEG = 4;   // horizontal subdivisions per ring edge

    private EspRenderer() {
    }

    // shared per-frame parameters
    private static double time;
    private static double speed;
    private static double bands;
    private static float cr, cg, cb;

    public static void render(WorldRenderContext ctx) {
        EspModule esp = ModuleManager.esp;
        if (esp == null || !esp.enabled) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null || ctx.matrixStack() == null) {
            return;
        }

        float td = ctx.tickDelta();
        time = (System.nanoTime() - T0) / 1.0e9;
        speed = esp.shimmerSpeed.get();
        bands = esp.shimmerBands.get();
        double r2 = esp.range.get() * esp.range.get();
        double grow = esp.breathing.value ? 0.03 + 0.025 * Math.sin(time * 1.7) : 0.02;

        int rgb = esp.rgb();
        cr = ((rgb >> 16) & 255) / 255.0f;
        cg = ((rgb >> 8) & 255) / 255.0f;
        cb = (rgb & 255) / 255.0f;

        List<Box> boxes = new ArrayList<>();
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !esp.accepts(e)) {
                continue;
            }
            if (mc.player.squaredDistanceTo(e) > r2) {
                continue;
            }
            double dx = MathHelper.lerp(td, e.lastRenderX, e.getX()) - e.getX();
            double dy = MathHelper.lerp(td, e.lastRenderY, e.getY()) - e.getY();
            double dz = MathHelper.lerp(td, e.lastRenderZ, e.getZ()) - e.getZ();
            boxes.add(e.getBoundingBox().offset(dx, dy, dz).expand(grow));
        }
        if (boxes.isEmpty()) {
            return;
        }

        MatrixStack ms = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        ms.push();
        ms.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ms.peek().getModel();

        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.disableAlphaTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        if (esp.walls.value) {
            RenderSystem.disableDepthTest();
        } else {
            RenderSystem.enableDepthTest();
        }

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder bb = tess.getBuffer();

        if (esp.fill.value && esp.fillAlpha.get() > 0) {
            float fa = (float) (esp.fillAlpha.get() / 100.0);
            bb.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);
            for (Box b : boxes) {
                fillBox(bb, m, b, fa);
            }
            tess.draw();
        }

        RenderSystem.lineWidth((float) esp.lineWidth.get());
        bb.begin(GL11.GL_LINES, VertexFormats.POSITION_COLOR);
        for (Box b : boxes) {
            outlineBox(bb, m, b);
        }
        tess.draw();

        RenderSystem.lineWidth(1.0f);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.disableBlend();
        RenderSystem.enableAlphaTest();
        RenderSystem.enableTexture();
        ms.pop();
    }

    /** Brightness multiplier 0.2..1.0 - a slow wave over height and around the perimeter. */
    private static float shimmer(double yFrac, double perimeter) {
        double v = Math.sin((yFrac * bands - time * speed + perimeter) * Math.PI * 2.0);
        return (float) (0.6 + 0.4 * v);
    }

    private static void v(BufferBuilder bb, Matrix4f m, double x, double y, double z, float a) {
        bb.vertex(m, (float) x, (float) y, (float) z).color(cr, cg, cb, a).next();
    }

    private static void outlineBox(BufferBuilder bb, Matrix4f m, Box b) {
        double[] cx = {b.minX, b.maxX, b.maxX, b.minX};
        double[] cz = {b.minZ, b.minZ, b.maxZ, b.maxZ};
        double h = b.maxY - b.minY;

        // vertical edges
        for (int i = 0; i < 4; i++) {
            double p = i / 4.0;
            for (int s = 0; s < SEG; s++) {
                double f0 = s / (double) SEG;
                double f1 = (s + 1) / (double) SEG;
                v(bb, m, cx[i], b.minY + h * f0, cz[i], shimmer(f0, p));
                v(bb, m, cx[i], b.minY + h * f1, cz[i], shimmer(f1, p));
            }
        }

        // bottom (f = 0) and top (f = 1) rings
        for (int ring = 0; ring < 2; ring++) {
            double f = ring;
            double y = ring == 0 ? b.minY : b.maxY;
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                for (int s = 0; s < HSEG; s++) {
                    double t0 = s / (double) HSEG;
                    double t1 = (s + 1) / (double) HSEG;
                    double x0 = cx[i] + (cx[j] - cx[i]) * t0;
                    double z0 = cz[i] + (cz[j] - cz[i]) * t0;
                    double x1 = cx[i] + (cx[j] - cx[i]) * t1;
                    double z1 = cz[i] + (cz[j] - cz[i]) * t1;
                    v(bb, m, x0, y, z0, shimmer(f, (i + t0) / 4.0));
                    v(bb, m, x1, y, z1, shimmer(f, (i + t1) / 4.0));
                }
            }
        }
    }

    private static void fillBox(BufferBuilder bb, Matrix4f m, Box b, float fillAlpha) {
        double[] cx = {b.minX, b.maxX, b.maxX, b.minX};
        double[] cz = {b.minZ, b.minZ, b.maxZ, b.maxZ};
        double h = b.maxY - b.minY;

        // side faces, strip by strip
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            double pi = i / 4.0;
            double pj = (i + 1) / 4.0;
            for (int s = 0; s < SEG; s++) {
                double f0 = s / (double) SEG;
                double f1 = (s + 1) / (double) SEG;
                double y0 = b.minY + h * f0;
                double y1 = b.minY + h * f1;
                v(bb, m, cx[i], y0, cz[i], fillAlpha * shimmer(f0, pi));
                v(bb, m, cx[j], y0, cz[j], fillAlpha * shimmer(f0, pj));
                v(bb, m, cx[j], y1, cz[j], fillAlpha * shimmer(f1, pj));
                v(bb, m, cx[i], y1, cz[i], fillAlpha * shimmer(f1, pi));
            }
        }

        // bottom and top caps
        for (int cap = 0; cap < 2; cap++) {
            double y = cap == 0 ? b.minY : b.maxY;
            double f = cap;
            for (int i = 0; i < 4; i++) {
                v(bb, m, cx[i], y, cz[i], fillAlpha * 0.7f * shimmer(f, i / 4.0));
            }
        }
    }
}
