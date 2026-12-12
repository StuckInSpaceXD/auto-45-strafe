package com.example.camerayaw;

import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

/** Small 2D drawing helpers (rounded rectangles, outlines, triangles) for the GUI. */
public final class RenderUtil {

    private static final int CORNER_SEGMENTS = 14;

    private RenderUtil() {}

    private static void setColor(int argb) {
        float a = (argb >>> 24 & 255) / 255.0F;
        float r = (argb >> 16 & 255) / 255.0F;
        float g = (argb >> 8 & 255) / 255.0F;
        float b = (argb & 255) / 255.0F;
        GlStateManager.color(r, g, b, a);
    }

    private static void begin2D(int argb) {
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        setColor(argb);
    }

    private static void end2D() {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
    }

    /** Outline path of a rounded rectangle, clockwise on screen, as x,y pairs. */
    private static float[] path(float x, float y, float w, float h, float r) {
        r = Math.max(0.0F, Math.min(r, Math.min(w, h) / 2.0F));
        int n = CORNER_SEGMENTS;
        float[] pts = new float[(n + 1) * 4 * 2];
        // corner centres and the start angle (degrees) of each quarter arc
        float[] cx = { x + r, x + w - r, x + w - r, x + r };
        float[] cy = { y + r, y + r, y + h - r, y + h - r };
        float[] start = { 180.0F, 270.0F, 0.0F, 90.0F };
        int k = 0;
        for (int c = 0; c < 4; c++) {
            for (int i = 0; i <= n; i++) {
                double a = Math.toRadians(start[c] + 90.0 * i / n);
                pts[k++] = (float) (cx[c] + r * Math.cos(a));
                pts[k++] = (float) (cy[c] + r * Math.sin(a));
            }
        }
        return pts;
    }

    public static void roundedRect(float x, float y, float w, float h, float radius, int argb) {
        float[] p = path(x, y, w, h, radius);
        begin2D(argb);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2f(x + w / 2.0F, y + h / 2.0F);
        // counter-clockwise (front-facing) so back-face culling doesn't discard the fill
        for (int i = p.length - 2; i >= 0; i -= 2) {
            GL11.glVertex2f(p[i], p[i + 1]);
        }
        GL11.glVertex2f(p[p.length - 2], p[p.length - 1]);
        GL11.glEnd();
        end2D();
    }

    /** Hairline outline; drawn on the rectangle's edge, anti-aliased. */
    public static void roundedOutline(float x, float y, float w, float h, float radius, int argb) {
        float[] p = path(x + 0.5F, y + 0.5F, w - 1.0F, h - 1.0F, radius);
        begin2D(argb);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GL11.glLineWidth(1.0F);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < p.length; i += 2) {
            GL11.glVertex2f(p[i], p[i + 1]);
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        end2D();
    }

    public static void rect(float x, float y, float w, float h, int argb) {
        begin2D(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x, y + h);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
        end2D();
    }

    /** Small filled triangle pointing left, centred on (cx, cy). Mirror of triangleRight. */
    public static void triangleLeft(float cx, float cy, float size, int argb) {
        float half = size / 2.0F;
        begin2D(argb);
        GL11.glBegin(GL11.GL_TRIANGLES);
        GL11.glVertex2f(cx + half * 0.6F, cy - half);
        GL11.glVertex2f(cx - half * 0.8F, cy);
        GL11.glVertex2f(cx + half * 0.6F, cy + half);
        GL11.glEnd();
        end2D();
    }

    /** Small filled triangle pointing right, centred on (cx, cy). */
    public static void triangleRight(float cx, float cy, float size, int argb) {
        float half = size / 2.0F;
        begin2D(argb);
        GL11.glBegin(GL11.GL_TRIANGLES);
        GL11.glVertex2f(cx - half * 0.6F, cy - half);
        GL11.glVertex2f(cx - half * 0.6F, cy + half);
        GL11.glVertex2f(cx + half * 0.8F, cy);
        GL11.glEnd();
        end2D();
    }
}
