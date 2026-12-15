package com.ezsurvival;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class EzSurvivalClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ezsurvival.esp", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.ezsurvival"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                Config.INSTANCE.esp = !Config.INSTANCE.esp;
                Config.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("ESP Ore: " + (Config.INSTANCE.esp ? "NYALA" : "MATI")), true);
                }
            }
            OreEsp.tick(client);
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(OreEsp::render);
    }
}
