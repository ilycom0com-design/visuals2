package com.vclient.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class RenderUtil {
    private RenderUtil() {
    }

    /** rgb (0xRRGGBB) + alpha 0..1 -> 0xAARRGGBB */
    public static int argb(int rgb, double alpha) {
        int a = (int) (MathHelper.clamp(alpha, 0.0, 1.0) * 255.0);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    /** multiply the alpha channel of an ARGB colour */
    public static int mulAlpha(int argb, double mul) {
        int a = (int) (((argb >>> 24) & 255) * MathHelper.clamp(mul, 0.0, 1.0));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    public static int lerp(int a, int b, double t) {
        t = MathHelper.clamp(t, 0.0, 1.0);
        int aa = (int) (((a >>> 24) & 255) + (((b >>> 24) & 255) - ((a >>> 24) & 255)) * t);
        int ar = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int ag = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int ab = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    public static void begin2D() {
        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.disableAlphaTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.shadeModel(GL11.GL_SMOOTH);
    }

    public static void end2D() {
        RenderSystem.shadeModel(GL11.GL_FLAT);
        RenderSystem.disableBlend();
        RenderSystem.enableAlphaTest();
        RenderSystem.enableTexture();
    }

    /** Quad with a separate colour in every corner (tl, tr, br, bl) - ARGB ints. */
    public static void gradient(MatrixStack ms, float x1, float y1, float x2, float y2, int tl, int tr, int br, int bl) {
        Matrix4f m = ms.peek().getModel();
        begin2D();
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);
        vertex(bb, m, x1, y1, tl);
        vertex(bb, m, x1, y2, bl);
        vertex(bb, m, x2, y2, br);
        vertex(bb, m, x2, y1, tr);
        Tessellator.getInstance().draw();
        end2D();
    }

    public static void vertex(BufferBuilder bb, Matrix4f m, float x, float y, int argb) {
        bb.vertex(m, x, y, 0.0f)
                .color((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, (argb >>> 24) & 255)
                .next();
    }
}
