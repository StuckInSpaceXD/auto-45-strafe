package com.example.camerayaw;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

/** The settings screen: title, credit and one "Direction to look at" button. */
public class StrafeGui extends GuiScreen {

    private static final int PANEL_W = 260;
    private static final int PANEL_H = 100;
    private static final int PANEL_RADIUS = 10;
    private static final int BUTTON_RADIUS = 6;
    private static final int PADDING = 14;

    private static final int WHITE = 0xFFFFFFFF;
    private static final int PANEL_FILL = 0xB8101216;
    private static final int PANEL_OUTLINE = 0x55FFFFFF;
    private static final int DIVIDER = 0x26FFFFFF;
    private static final int CREDIT = 0xB3FFFFFF;
    private static final int BUTTON_FILL = 0x14FFFFFF;
    private static final int BUTTON_FILL_HOVER = 0x26FFFFFF;
    private static final int BUTTON_OUTLINE = 0x5CFFFFFF;

    private int panelX, panelY;
    private int buttonX, buttonY, buttonW, buttonH;

    @Override
    public void initGui() {
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;
        buttonX = panelX + PADDING;
        buttonY = panelY + 60;
        buttonW = PANEL_W - PADDING * 2;
        buttonH = 26;
        BlurHelper.enable();
    }

    private boolean isOverButton(int mouseX, int mouseY) {
        return mouseX >= buttonX && mouseX < buttonX + buttonW
            && mouseY >= buttonY && mouseY < buttonY + buttonH;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        SmoothFont.setScale(new ScaledResolution(mc).getScaleFactor());
        float cx = width / 2.0F;

        // panel
        RenderUtil.roundedRect(panelX, panelY, PANEL_W, PANEL_H, PANEL_RADIUS, PANEL_FILL);
        RenderUtil.roundedOutline(panelX, panelY, PANEL_W, PANEL_H, PANEL_RADIUS, PANEL_OUTLINE);

        // header
        SmoothFont.drawCentered("45 Strafe Mod", cx, panelY + 9, 17.0F, true, WHITE);
        SmoothFont.drawCentered("By StuckInSpace", cx, panelY + 31, 9.0F, false, CREDIT);

        // divider
        RenderUtil.rect(panelX + PADDING, panelY + 50, PANEL_W - PADDING * 2, 1, DIVIDER);

        // button
        boolean hover = isOverButton(mouseX, mouseY);
        RenderUtil.roundedRect(buttonX, buttonY, buttonW, buttonH, BUTTON_RADIUS, hover ? BUTTON_FILL_HOVER : BUTTON_FILL);
        RenderUtil.roundedOutline(buttonX, buttonY, buttonW, buttonH, BUTTON_RADIUS, BUTTON_OUTLINE);

        String label = "Direction to look at: ";
        String value = CameraYawMod.getDirection().getLabel();
        float size = 10.5F;
        float labelW = SmoothFont.width(label, size, false);
        float valueW = SmoothFont.width(value, size, true);
        float textX = buttonX + (buttonW - (labelW + valueW)) / 2.0F;
        float textY = buttonY + (buttonH - SmoothFont.lineHeight(size, false)) / 2.0F;
        SmoothFont.draw(label, textX, textY, size, false, WHITE);
        SmoothFont.draw(value, textX + labelW, textY, size, true, WHITE);

        // arrow indicator
        int arrowColor = hover ? 0xFFFFFFFF : 0xB3FFFFFF;
        if (CameraYawMod.getDirection() == Direction.LEFT) {
            RenderUtil.triangleLeft(buttonX + buttonW - 14, buttonY + buttonH / 2.0F, 8.0F, arrowColor);
        } else {
            RenderUtil.triangleRight(buttonX + buttonW - 14, buttonY + buttonH / 2.0F, 8.0F, arrowColor);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && isOverButton(mouseX, mouseY)) {
            // takes effect immediately: the next K press reads the new direction
            CameraYawMod.setDirection(CameraYawMod.getDirection().toggle());
            mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0F));
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == CameraYawMod.getOpenGuiKeyCode()) {
            CameraYawMod.swallowOpenKeyPress();
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode); // ESC closes the screen
    }

    @Override
    public void onGuiClosed() {
        SmoothFont.clear();
        BlurHelper.disable();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
