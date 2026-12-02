package de.joja.skyboxmenu;

import net.minecraft.client.Minecraft;

/** Sends /customskyboxes commands the same way typing them in chat would. */
public final class Cmd {
    private Cmd() {}

    public static String full(String tail, String target) {
        String t = target == null ? "" : target.trim();
        if (!t.isEmpty()) {
            int sp = tail.indexOf(' ');
            tail = sp < 0 ? tail + " " + t : tail.substring(0, sp) + " " + t + tail.substring(sp);
        }
        return "customskyboxes " + tail;
    }

    public static void send(String commandWithoutSlash) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.connection != null) {
            mc.player.connection.sendCommand(commandWithoutSlash);
        }
    }

    public static void copy(String commandWithoutSlash) {
        Minecraft.getInstance().keyboardHandler.setClipboard("/" + commandWithoutSlash);
    }
}
