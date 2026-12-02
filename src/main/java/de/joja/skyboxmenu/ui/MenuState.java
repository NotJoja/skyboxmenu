package de.joja.skyboxmenu.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Remembers every menu setting in config/skyboxmenu.json so it survives a game restart. */
public final class MenuState {
    private MenuState() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("skyboxmenu.json");
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            root.addProperty("page", MenuScreen.pageIndex);
            root.addProperty("target", MenuScreen.target);
            JsonObject values = new JsonObject();
            for (Page p : Pages.all()) {
                List<Field> fs = p.fields();
                for (int i = 0; i < fs.size(); i++) {
                    String v = fs.get(i).saveState();
                    if (v != null) values.addProperty(p.title() + "#" + i, v);
                }
            }
            root.add("values", values);
            Files.writeString(file(), GSON.toJson(root));
        } catch (Exception ignored) {
        }
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonObject root = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            JsonObject values = root.getAsJsonObject("values");
            for (Page p : Pages.all()) {
                List<Field> fs = p.fields();
                for (int i = 0; i < fs.size(); i++) {
                    String k = p.title() + "#" + i;
                    if (values != null && values.has(k)) fs.get(i).loadState(values.get(k).getAsString());
                }
            }
            if (root.has("page")) {
                int pi = root.get("page").getAsInt();
                if (pi >= 0 && pi < Pages.all().size()) MenuScreen.pageIndex = pi;
            }
            if (root.has("target")) MenuScreen.target = root.get("target").getAsString();
        } catch (Exception ignored) {
        }
    }
}
