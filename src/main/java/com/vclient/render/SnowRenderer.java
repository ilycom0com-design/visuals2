package com.vclient.render;

import com.vclient.module.ModuleManager;
import com.vclient.module.SnowModule;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Screen-space snow with depth layers: far flakes are small, dim and slow; near ones are big and fast. */
public final class SnowRenderer {
    private static final List<Flake> FLAKES = new ArrayList<>();
    private static final Random RNG = new Random();
    private static long last = System.nanoTime();

    private SnowRenderer() {
    }

    private static final class Flake {
        float x;      // 0..1 of screen width
        float y;      // 0..1 of screen height
        float z;      // 0..1 depth layer (1 = closest)
        float size;
        float speed;  // screen heights per second
        float phase;
        float sway;
    }

    private static Flake spawn(boolean anywhere) {
        Flake f = new Flake();
        f.x = RNG.nextFloat();
        f.y = anywhere ? RNG.nextFloat() : -0.05f - RNG.nextFloat() * 0.1f;
        f.z = RNG.nextFloat();
        f.size = 0.9f + RNG.nextFloat() * 1.3f;
        f.speed = 0.08f + RNG.nextFloat() * 0.12f;
        f.phase = RNG.nextFloat() * 6.2831f;
        f.sway = 0.5f + RNG.nextFloat() * 1.2f;
        return f;
    }

    public static void render(MatrixStack ms, int w, int h) {
        SnowModule snow = ModuleManager.snow;
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1.0e9f);
        last = now;
        if (snow == null || !snow.enabled || w <= 0 || h <= 0) {
            return;
        }

        int target = (int) snow.amount.get();
        while (FLAKES.size() < target) {
            FLAKES.add(spawn(true));
        }
        while (FLAKES.size() > target) {
            FLAKES.remove(FLAKES.size() - 1);
        }

        double time = now / 1.0e9;
        float speed = snow.speed.f();
        float size = snow.size.f();
        float wind = snow.wind.f();

        Matrix4f m = ms.peek().getModel();
        RenderUtil.begin2D();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder bb = tess.getBuffer();
        bb.begin(GL11.GL_TRIANGLES, VertexFormats.POSITION_COLOR);

        for (Flake f : FLAKES) {
            f.y += f.speed * speed * dt * (0.35f + 0.65f * f.z);
            f.x += wind * 0.04f * (0.3f + f.z) * dt;
            if (f.x > 1.05f) {
                f.x -= 1.1f;
            } else if (f.x < -0.05f) {
                f.x += 1.1f;
            }
            if (f.y > 1.05f) {
                f.y = -0.05f - RNG.nextFloat() * 0.1f;
                f.x = RNG.nextFloat();
            }

            float cx = (f.x + (float) Math.sin(time * f.sway + f.phase) * 0.012f * f.z) * w;
            float cy = f.y * h;
            float r = f.size * size * (0.5f + f.z);
            float a = 0.35f + 0.6f * f.z;
            addFlake(bb, m, cx, cy, r * 1.6f, a);
        }

        tess.draw();
        RenderUtil.end2D();
    }

    /** Soft hexagonal flake: opaque centre, faded rim. */
    private static void addFlake(BufferBuilder bb, Matrix4f m, float cx, float cy, float r, float a) {
        for (int k = 0; k < 6; k++) {
            double a0 = k * Math.PI / 3.0;
            double a1 = (k + 1) * Math.PI / 3.0;
            float x0 = cx + (float) Math.cos(a0) * r;
            float y0 = cy + (float) Math.sin(a0) * r;
            float x1 = cx + (float) Math.cos(a1) * r;
            float y1 = cy + (float) Math.sin(a1) * r;
            // counter-clockwise on screen (y points down): centre, next, current
            bb.vertex(m, cx, cy, 0.0f).color(0.93f, 0.97f, 1.0f, a).next();
            bb.vertex(m, x1, y1, 0.0f).color(0.93f, 0.97f, 1.0f, a * 0.3f).next();
            bb.vertex(m, x0, y0, 0.0f).color(0.93f, 0.97f, 1.0f, a * 0.3f).next();
        }
    }
}
