package com.example.camerayaw;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Mod(modid = CameraYawMod.MODID,
     name = CameraYawMod.NAME,
     version = CameraYawMod.VERSION,
     clientSideOnly = true,
     acceptedMinecraftVersions = "[1.8.9]")
public class CameraYawMod {

    public static final String MODID = "camerayaw";
    public static final String NAME = "Auto 45 Strafe";
    public static final String VERSION = "2.0";

    private static KeyBinding setYawKey;
    private static KeyBinding openGuiKey;

    /** Selected mode. Always starts as LEFT each launch. Changes apply on the very next K press. */
    private static volatile Direction direction = Direction.LEFT;

    /** Edge detection for the GUI key (see onClientTick). */
    private static boolean openKeyWasDown = false;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // Load the saved direction (defaults to Left if nothing was saved yet).
        direction = DirectionConfig.load(event.getSuggestedConfigurationFile());
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        setYawKey = new KeyBinding("Set Camera Yaw", Keyboard.KEY_K, "key.categories.misc");
        openGuiKey = new KeyBinding("Open 45 Strafe GUI", Keyboard.KEY_RSHIFT, "key.categories.misc");
        ClientRegistry.registerKeyBinding(setYawKey);
        ClientRegistry.registerKeyBinding(openGuiKey);

        MinecraftForge.EVENT_BUS.register(this);
    }

    public static Direction getDirection() {
        return direction;
    }

    public static void setDirection(Direction newDirection) {
        direction = newDirection;
        DirectionConfig.save(newDirection);
    }

    public static int getOpenGuiKeyCode() {
        return openGuiKey.getKeyCode();
    }

    /** Called by the GUI when it was closed with the GUI key, so that same press can't re-open it. */
    public static void swallowOpenKeyPress() {
        openKeyWasDown = true;
    }

    private static boolean isRawDown(int code) {
        if (code > 0) return Keyboard.isKeyDown(code);
        if (code < 0) return Mouse.isButtonDown(code + 100);
        return false;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.thePlayer;

        // --- Open the GUI (edge-triggered: once per physical key press) ---
        boolean openDown = isRawDown(openGuiKey.getKeyCode());
        if (openDown && !openKeyWasDown && player != null && mc.currentScreen == null) {
            mc.displayGuiScreen(new StrafeGui());
        }
        openKeyWasDown = openDown;

        // --- 45 strafe key ---
        // isPressed() is true once per press. Presses made while a screen is open
        // (e.g. typing a "k" in chat) are drained here and ignored, so they can't fire later.
        while (setYawKey.isPressed()) {
            if (player == null || mc.currentScreen != null) continue;

            Direction d = direction;

            // Only yaw is touched. Pitch is never read or written.
            player.rotationYaw = d.getYaw();
            // Sync the previous-tick value so the render interpolation
            // doesn't visibly sweep from the old yaw to the new one.
            player.prevRotationYaw = d.getYaw();

            // Hold the strafe key for this direction (D for Left, A for Right). Set once;
            // vanilla releases all held keys whenever a menu/chat/GUI opens, so it stops by itself.
            KeyBinding.setKeyBindState(d.getStrafeKey(mc.gameSettings).getKeyCode(), true);
        }
    }
}
