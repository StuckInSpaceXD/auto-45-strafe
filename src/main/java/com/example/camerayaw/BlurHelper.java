package com.example.camerayaw;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.util.List;

/**
 * Blurs the world behind the GUI using Minecraft's built-in blur post-processing shader.
 * Kept separate from the GUI code: enable() on open, disable() on close.
 */
public final class BlurHelper {

    private static final ResourceLocation BLUR = new ResourceLocation("shaders/post/blur.json");
    /** Blur strength. Vanilla's default is 5; lower is subtler. */
    private static final float RADIUS = 3.0F;

    private static boolean startedByUs = false;

    private BlurHelper() {}

    public static void enable() {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            // don't touch it if blur is already on, or if the player already uses another shader
            if (startedByUs || !OpenGlHelper.shadersSupported || mc.entityRenderer.isShaderActive()) return;

            mc.entityRenderer.loadShader(BLUR);
            startedByUs = mc.entityRenderer.isShaderActive();
            if (startedByUs) {
                applyRadius(mc.entityRenderer.getShaderGroup());
            }
        } catch (Throwable ignored) {
            // blur is purely cosmetic; never break the GUI over it
        }
    }

    public static void disable() {
        if (!startedByUs) return;
        startedByUs = false;
        try {
            Minecraft.getMinecraft().entityRenderer.stopUseShader();
        } catch (Throwable ignored) {
            // ignore
        }
    }

    private static void applyRadius(ShaderGroup group) {
        try {
            List<Shader> shaders = ReflectionHelper.getPrivateValue(ShaderGroup.class, group, "listShaders", "field_148031_d");
            for (Shader shader : shaders) {
                ShaderUniform radius = shader.getShaderManager().getShaderUniform("Radius");
                if (radius != null) {
                    radius.set(RADIUS);
                }
            }
        } catch (Throwable ignored) {
            // keep the shader's default strength if reflection fails
        }
    }
}
