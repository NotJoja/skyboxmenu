package de.joja.skyboxmenu;

import com.mojang.blaze3d.platform.InputConstants;
import de.joja.skyboxmenu.ui.MenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class SkyboxMenuClient implements ClientModInitializer {
    public static KeyMapping OPEN_KEY;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("skyboxmenu", "main"));
        OPEN_KEY = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.skyboxmenu.open", InputConstants.Type.KEYSYM, com.mojang.blaze3d.platform.InputConstants.KEY_K, category));

        de.joja.skyboxmenu.ui.MenuState.load();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN_KEY.consumeClick()) {
                if (mc.screen == null && mc.player != null) {
                    mc.setScreen(new MenuScreen());
                }
            }
        });
    }
}
