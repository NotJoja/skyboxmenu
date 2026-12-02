package de.joja.skyboxmenu;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.BufferedReader;
import java.util.*;

/** Finds the textures, models and animations the active resource packs provide for CustomSkyboxes. */
public final class Assets {
    private Assets() {}

    private static final String NS = "customskyboxes";

    private static boolean isImage(String p) {
        return p.endsWith(".png") || p.endsWith(".gif");
    }

    /** Textures for a skybox type (sky, sun, rain, rift, ...). Names are exactly what the command expects. */
    public static List<String> textures(String type) {
        TreeSet<String> out = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        scan(rm, out, type, NS, true, Assets::isImage);
        scan(rm, out, NS + "/" + type, null, false, Assets::isImage);
        scan(rm, out, "textures/" + NS + "/" + type, null, false, Assets::isImage);
        return new ArrayList<>(out);
    }

    private static void scan(ResourceManager rm, Set<String> out, String folder, String onlyNs, boolean bare,
                             java.util.function.Predicate<String> ext) {
        Map<Identifier, Resource> found = rm.listResources(folder, id -> {
            if (!ext.test(id.getPath())) return false;
            return onlyNs == null ? !id.getNamespace().equals(NS) || !bare : id.getNamespace().equals(onlyNs);
        });
        for (Identifier id : found.keySet()) {
            String rel = id.getPath().substring(folder.length() + 1);
            boolean plain = onlyNs != null && id.getNamespace().equals(NS);
            out.add(plain ? rel : id.getNamespace() + ":" + rel);
        }
    }

    /** GeckoLib models (*.geo.json). */
    public static List<String> models() {
        TreeSet<String> out = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        for (String folder : new String[]{"geo", NS + "/geo"}) {
            for (Identifier id : rm.listResources(folder, i -> i.getPath().endsWith(".geo.json")).keySet()) {
                String name = id.getPath().substring(folder.length() + 1, id.getPath().length() - ".geo.json".length());
                out.add(id.getNamespace().equals(NS) ? name : id.getNamespace() + ":" + name);
            }
        }
        return new ArrayList<>(out);
    }

    /** Model textures from textures/geo. */
    public static List<String> modelTextures() {
        TreeSet<String> out = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        for (Identifier id : rm.listResources("textures/geo", i -> i.getPath().endsWith(".png")).keySet()) {
            String name = id.getPath().substring("textures/geo/".length());
            name = name.substring(0, name.length() - 4);
            out.add(id.getNamespace().equals(NS) || id.getNamespace().equals("minecraft") ? name : id.getNamespace() + ":" + name);
        }
        return new ArrayList<>(out);
    }

    /** Animation names found inside every *.animation.json of the loaded packs. */
    public static List<String> modelAnimations() {
        TreeSet<String> out = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        for (String folder : new String[]{"animations", NS + "/animations"}) {
            for (Map.Entry<Identifier, Resource> e : rm.listResources(folder, i -> i.getPath().endsWith(".animation.json")).entrySet()) {
                try (BufferedReader r = e.getValue().openAsReader()) {
                    JsonElement root = JsonParser.parseReader(r);
                    if (root.isJsonObject() && root.getAsJsonObject().get("animations") instanceof JsonObject anims) {
                        out.addAll(anims.keySet());
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return new ArrayList<>(out);
    }

    private static final String[] VANILLA_BIOMES = {
            "plains", "sunflower_plains", "desert", "swamp", "mangrove_swamp", "forest", "flower_forest", "birch_forest",
            "dark_forest", "pale_garden", "cherry_grove", "taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga",
            "snowy_taiga", "snowy_plains", "ice_spikes", "snowy_slopes", "grove", "frozen_peaks", "jagged_peaks",
            "stony_peaks", "meadow", "savanna", "savanna_plateau", "windswept_hills", "windswept_forest",
            "windswept_savanna", "jungle", "sparse_jungle", "bamboo_jungle", "badlands", "eroded_badlands",
            "wooded_badlands", "river", "frozen_river", "beach", "snowy_beach", "stony_shore", "ocean", "deep_ocean",
            "cold_ocean", "deep_cold_ocean", "frozen_ocean", "deep_frozen_ocean", "lukewarm_ocean",
            "deep_lukewarm_ocean", "warm_ocean", "mushroom_fields", "dripstone_caves", "lush_caves", "deep_dark",
            "nether_wastes", "soul_sand_valley", "crimson_forest", "warped_forest", "basalt_deltas", "the_end",
            "end_highlands", "end_midlands", "small_end_islands", "end_barrens", "the_void"};

    public static List<String> biomes() {
        TreeSet<String> out = new TreeSet<>();
        for (String b : VANILLA_BIOMES) out.add("minecraft:" + b);
        try {
            var level = Minecraft.getInstance().level;
            if (level != null) {
                level.registryAccess().lookupOrThrow(Registries.BIOME).keySet().forEach(id -> out.add(id.toString()));
            }
        } catch (Throwable ignored) {
        }
        return new ArrayList<>(out);
    }
}
