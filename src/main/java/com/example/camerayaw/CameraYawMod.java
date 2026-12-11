package com.example.camerayaw;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = CameraYawMod.MODID,
     name = CameraYawMod.NAME,
     version = CameraYawMod.VERSION,
     clientSideOnly = true,
     acceptedMinecraftVersions = "[1.8.9]")
public class CameraYawMod {

    public static final String MODID = "camerayaw";
    public static final String NAME = "Camera Yaw";
    public static final String VERSION = "1.0";

    private static final float TARGET_YAW = -45.0F;

    private static KeyBinding setYawKey;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        setYawKey = new KeyBinding("Set Camera Yaw", Keyboard.KEY_K, "key.categories.misc");
        ClientRegistry.registerKeyBinding(setYawKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.thePlayer;
        if (player == null || mc.currentScreen != null) return;

        while (setYawKey.isPressed()) {
            player.rotationYaw = TARGET_YAW;
            player.prevRotationYaw = TARGET_YAW;

            // Hold the "strafe right" key (D by default) from now on. This is set once;
            // vanilla releases all held keys whenever a menu/chat/GUI opens, so it stops by itself.
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindRight.getKeyCode(), true);
        }
    }
}
