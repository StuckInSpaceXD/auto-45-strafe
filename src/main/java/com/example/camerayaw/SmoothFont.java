package com.example.camerayaw;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.lwjgl.opengl.GL11;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Smooth, anti-aliased text. Strings are rasterised with Java2D (using the bundled Poppins font)
 * at the real pixel size for the current GUI scale and drawn as textured quads.
 * All sizes/positions are in scaled GUI units.
 */
public final class SmoothFont {

    private static final String REGULAR_PATH = "/assets/camerayaw/fonts/Poppins-Regular.ttf";
    private static final String BOLD_PATH = "/assets/camerayaw/fonts/Poppins-SemiBold.ttf";
    private static final int PAD = 2;
    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    private static final Map<String, Entry> CACHE = new HashMap<String, Entry>();
    private static Font regular;
    private static Font bold;
    private static boolean loaded = false;
    private static int scale = 1;

    private static final class Entry {
        DynamicTexture texture;
        int pxWidth;
        int pxHeight;
        float advance;
    }

    private SmoothFont() {}

    /** Set once per frame to the current GUI scale factor (ScaledResolution#getScaleFactor). */
    public static void setScale(int guiScale) {
        scale = Math.max(1, guiScale);
    }

    private static Font loadFont(String path) {
        try {
            InputStream in = SmoothFont.class.getResourceAsStream(path);
            if (in == null) return null;
            try {
                return Font.createFont(Font.TRUETYPE_FONT, in);
            } finally {
                in.close();
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        regular = loadFont(REGULAR_PATH);
        bold = loadFont(BOLD_PATH);
        if (regular == null) regular = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        if (bold == null) bold = regular.deriveFont(Font.BOLD);
    }

    private static Font font(float size, boolean useBold) {
        load();
        return (useBold ? bold : regular).deriveFont(size * scale);
    }

    /** Text width in GUI units. */
    public static float width(String text, float size, boolean useBold) {
        return (float) font(size, useBold).getStringBounds(text, FRC).getWidth() / scale;
    }

    /** Height of one text line in GUI units. */
    public static float lineHeight(float size, boolean useBold) {
        return font(size, useBold).getLineMetrics("Ag", FRC).getHeight() / scale;
    }

    private static Entry get(String text, float size, boolean useBold) {
        String key = text + '\u0000' + size + '\u0000' + useBold + '\u0000' + scale;
        Entry e = CACHE.get(key);
        if (e != null) return e;

        Font f = font(size, useBold);
        LineMetrics lm = f.getLineMetrics(text, FRC);
        float adv = (float) f.getStringBounds(text, FRC).getWidth();
        int w = (int) Math.ceil(adv) + PAD * 2;
        int h = (int) Math.ceil(lm.getHeight()) + PAD * 2;

        BufferedImage img = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setFont(f);
        g.setColor(java.awt.Color.WHITE);
        g.drawString(text, (float) PAD, PAD + lm.getAscent());
        g.dispose();

        e = new Entry();
        e.texture = new DynamicTexture(img);
        e.pxWidth = img.getWidth();
        e.pxHeight = img.getHeight();
        e.advance = adv;

        GlStateManager.bindTexture(e.texture.getGlTextureId());
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);

        CACHE.put(key, e);
        return e;
    }

    /** Draws text with its top-left at (x, y). Colour is ARGB. */
    public static void draw(String text, float x, float y, float size, boolean useBold, int argb) {
        if (text == null || text.isEmpty()) return;
        Entry e = get(text, size, useBold);

        // snap to whole screen pixels so glyphs stay crisp
        float left = (Math.round(x * scale) - PAD) / (float) scale;
        float top = (Math.round(y * scale) - PAD) / (float) scale;
        float right = left + e.pxWidth / (float) scale;
        float bottom = top + e.pxHeight / (float) scale;

        float a = (argb >>> 24 & 255) / 255.0F;
        float r = (argb >> 16 & 255) / 255.0F;
        float gr = (argb >> 8 & 255) / 255.0F;
        float b = (argb & 255) / 255.0F;

        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(r, gr, b, a);
        GlStateManager.bindTexture(e.texture.getGlTextureId());

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex2f(left, top);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex2f(left, bottom);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex2f(right, bottom);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex2f(right, top);
        GL11.glEnd();

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    /** Draws text horizontally centred on centerX. */
    public static void drawCentered(String text, float centerX, float y, float size, boolean useBold, int argb) {
        draw(text, centerX - width(text, size, useBold) / 2.0F, y, size, useBold, argb);
    }

    /** Frees all GPU textures. Call when the GUI closes. */
    public static void clear() {
        for (Entry e : CACHE.values()) {
            e.texture.deleteGlTexture();
        }
        CACHE.clear();
    }
}
