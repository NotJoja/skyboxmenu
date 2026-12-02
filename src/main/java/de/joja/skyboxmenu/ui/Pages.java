package de.joja.skyboxmenu.ui;

import de.joja.skyboxmenu.Assets;

import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import de.joja.skyboxmenu.ui.Field.*;

/** Every command of CustomSkyboxes expressed as form fields. */
public final class Pages {
    private Pages() {}

    static final List<String> TYPES = List.of("sky", "day_sky", "night_sky", "stars", "sun", "moon", "custom",
            "clouds", "rain", "snow", "rift");
    static final List<String> DOMES = List.of("sky", "day_sky", "night_sky");
    static final List<String> COMPASS = List.of("NORTH", "NORTH_EAST", "EAST", "SOUTH_EAST", "SOUTH", "SOUTH_WEST",
            "WEST", "NORTH_WEST");
    static final List<String> HEIGHTS = List.of("HIGH", "MIDDLE", "LOW");
    static final List<String> COLORS = List.of("RED", "ORANGE", "YELLOW", "GOLD", "LIME", "GREEN", "TEAL", "CYAN", "BLUE",
            "VIOLET", "PURPLE", "MAGENTA", "PINK", "CRIMSON", "WHITE");
    static final List<String> SHAPES = List.of("crack", "slash", "tear", "eye", "gate", "circle", "oval", "square",
            "diamond", "triangle", "pentagon", "hexagon", "octagon", "star", "star6", "star8", "star4", "star12",
            "sparkle", "burst", "sun", "flower", "clover", "heart", "cross", "gear", "drop", "egg", "blob", "crescent",
            "infinity", "squircle", "keyhole", "hourglass", "arch", "claw", "shatter");
    static final List<String> RIFT_IN = List.of("rift_open", "rift_unzip", "rift_burst", "rift_slash", "rift_flicker",
            "rift_shatter", "rift_vortex", "rift_lightning", "rift_awaken", "rift_bloom", "rift_supernova",
            "rift_glitch", "rift_ignite", "rift_portal");
    static final List<String> RIFT_OUT = List.of("rift_close", "rift_zip", "rift_collapse", "rift_seal", "rift_snuff",
            "rift_unshatter", "rift_implode", "rift_strike", "rift_slumber", "rift_wither", "rift_blackhole",
            "rift_glitch_out", "rift_burnout", "rift_portal_close");
    static final List<String> MOVE = List.of("fade", "zoom", "spin", "drop", "ripple", "curtain", "smoke", "top_merge",
            "bottom_merge", "left_wipe", "right_wipe", "diagonal", "diagonal_reverse", "blinds", "iris", "iris_close",
            "spiral", "vortex", "dissolve", "consume_top", "consume_bottom", "shatter");
    static final List<String> STAR_ONLY = List.of("random_scale", "star_fall", "twinkle");
    static final List<String> SIMPLE = List.of("fade", "zoom", "spin");
    static final List<String> DOME_PRESETS = List.of("pulse", "shockwave", "black_hole", "glitch", "aurora", "flash",
            "ripple", "vortex", "rotation", "nova", "static", "heartbeat");
    static final List<String> CELESTIAL_PRESETS = List.of("circle", "shake", "glitch", "scale", "float", "spin",
            "pulse", "swing", "orbit", "bounce", "wobble", "flicker");
    static final List<String> RIFT_EFFECTS = List.of("explosion", "shatter", "shockwave", "lightning", "pulse",
            "vortex", "tremor", "flare", "collapse", "supernova", "heartbeat", "riptide", "strobe", "siphon",
            "rupture", "warp", "eclipse", "cascade");
    static final List<String> MODIFIERS = List.of("meteors", "shooting_stars", "comet", "twinkle", "aurora",
            "fireflies", "flashes", "satellites", "rainbow", "embers", "all");
    static final List<String> OVERCOME = List.of("sun", "moon", "custom", "stars", "clouds", "all");
    static final List<String> BOOL = List.of("true", "false");

    private static List<String> suffixed(List<String> base, String suffix) {
        List<String> out = new ArrayList<>();
        for (String s : base) out.add(s + suffix);
        return out;
    }

    static BooleanSupplier in(Supplier<String> v, String... any) {
        Set<String> set = Set.of(any);
        return () -> set.contains(v.get());
    }

    // ==================================================================== SET (sky tab + biome set)
    static final class SetGroup {
        final Choice type = (Choice) new Choice("type", "Type", () -> TYPES, "sky").pos()
                .tip("What to change: a dome (sky/day/night), stars, sun, moon, custom layer, clouds, rain, snow or a rift.");
        final Texture texture;
        final List<Field> fields = new ArrayList<>();

        SetGroup(BooleanSupplier gate) {
            Supplier<String> t = type::get;
            texture = (Texture) new Texture("texture", "Texture", () -> Assets.textures(type.get()), "vanilla", true).pos()
                    .tip("Texture from your resource packs, 'vanilla', or type a #rrggbb colour / file name yourself.");
            add(gate, type);
            add(gate, texture);

            add(gate, new Header("Look"));
            add(gate, new Num("opacity", "Opacity", 0, 1, 0.05).def(1).tip("0 = invisible, 1 = solid"));
            add(gate, new Num("fadein", "Fade in (ticks)", 0, 400, 5).tip("20 ticks = 1 second"));
            add(gate, new Num("fadeout", "Fade out (ticks)", 0, 400, 5));
            add(gate, new Num("gif_speed", "GIF speed", 0.1, 5, 0.1).tip("Playback speed of animated GIFs").and(() -> !t.get().equals("rift")));
            add(gate, new Num("speed", "Fall speed", 0, 1, 0.05).tip("0 stops the fall").and(in(t, "rain", "snow")));
            add(gate, new Num("speed", "Cloud speed", 0, 5, 0.1).and(in(t, "clouds")));
            add(gate, new Choice("skycolor", "Tint with time of day", () -> BOOL, null).and(in(t, "clouds")));

            add(gate, new Header("Size & placement").and(in(t, "sun", "moon", "custom", "stars", "sky", "day_sky", "night_sky", "rift")));
            add(gate, new Num("scale", "Scale", 0.1, 20, 0.1).and(in(t, "sun", "moon", "custom", "stars")));
            add(gate, new Num("rotation", "Fixed angle (rotation)", 0, 360, 1).tip("A fixed angle, not a speed. For a spinning sky use \"Spin the sky\" above.").and(in(t, "sky", "day_sky", "night_sky", "sun", "moon", "custom", "rift")));
            add(gate, new Num("layer", "Layer", 1, 8, 1).tip("Up to 8 layers at once, each with its own settings").and(in(t, "sun", "moon", "custom", "rift")));
            add(gate, new Combo("posX", "Direction (posX)", "EAST or degrees", () -> COMPASS).tip("Compass name or degrees").and(in(t, "sun", "moon", "custom", "rift")));
            add(gate, new Combo("posY", "Height (posY)", "HIGH or degrees", () -> HEIGHTS).and(in(t, "sun", "moon", "custom", "rift")));

            add(gate, new Header("Weather").and(in(t, "rain", "snow")));
            add(gate, new Combo("direction", "Lean direction", "EAST or degrees", () -> COMPASS).and(in(t, "rain", "snow")));
            add(gate, new Text("tilt", "Lean amount", "number").and(in(t, "rain", "snow")));

            add(gate, new Header("Stars").and(in(t, "stars")));
            add(gate, new Text("amount", "Star amount", "number").and(in(t, "stars")));
            add(gate, new Choice("daycycle", "Only at night", () -> BOOL, null).and(in(t, "stars")));

            add(gate, new Header("Rift").and(in(t, "rift")));
            add(gate, new Choice("shape", "Shape", () -> SHAPES, null).arg("type").and(in(t, "rift")));
            add(gate, new Combo("color", "Colour", "NAME or #rrggbb", () -> COLORS).and(in(t, "rift")));
            add(gate, new Num("radius", "Radius", 1, 100, 1).and(in(t, "rift")));
            add(gate, new Texture("background", "Sky inside rift", () -> {
                TreeSet<String> s = new TreeSet<>(Assets.textures("rift"));
                s.addAll(Assets.textures("sky"));
                return new ArrayList<>(s);
            }, null, false).tip("Another sky seen through the rift").and(in(t, "rift")));
            add(gate, new Num("rift_length", "Edge thickness", 0.1, 6, 0.1).and(in(t, "rift")));
            add(gate, new Num("rift_rays", "Rays", 0, 4, 0.1).tip("0 removes the rays").and(in(t, "rift")));

            add(gate, new Header("3D model (GeckoLib)").and(in(t, "sun", "moon", "custom", "rift")));
            add(gate, new Texture("model", "Model", Assets::models, null, false).and(in(t, "sun", "moon", "custom", "rift")));
            add(gate, new Texture("model_texture", "Model texture", Assets::modelTextures, null, false).and(in(t, "sun", "moon", "custom", "rift")));

            add(gate, new Header("Looping animation").and(in(t, "sun", "moon", "custom")));
            add(gate, new Choice("animation_preset", "Preset", () -> CELESTIAL_PRESETS, null).and(in(t, "sun", "moon", "custom")));
            add(gate, new Text("animation_time", "Loop length (ticks)", "e.g. 2000").digits().and(in(t, "sun", "moon", "custom")));

            BooleanSupplier animates = in(t, "sky", "day_sky", "night_sky", "sun", "moon", "custom", "stars", "rift");
            add(gate, new Header("Entrance / exit animation").and(animates));
            add(gate, new Choice("anim_in", "Entrance", () -> animOptions(type.get(), true), null).and(animates));
            add(gate, new Num("anim_in_time", "Entrance time", 0, 400, 5).and(animates));
            add(gate, new Choice("anim_out", "Exit", () -> animOptions(type.get(), false), null).and(animates));
            add(gate, new Num("anim_out_time", "Exit time", 0, 400, 5).and(animates));

            BooleanSupplier dome = in(t, "sky", "day_sky", "night_sky");
            add(gate, new Header("Dome extras").and(dome));
            add(gate, new Multi("force_overcome", "Cover other layers", OVERCOME).tip("Draw the dome over these, so entrance animations swallow them").and(dome));
            add(gate, new Multi("sky_modifiers", "Sky modifiers", MODIFIERS).tip("Meteors, comets, shooting stars... on top of the dome").and(dome));
            add(gate, new Combo("modifier_color", "Modifier colour", "NAME or #rrggbb", () -> COLORS).and(dome));
            add(gate, new Num("modifier_amount", "Modifier amount", 0.1, 5, 0.1).and(dome));
            add(gate, new Num("modifier_speed", "Modifier speed", 0, 10, 0.1).and(dome));
        }

        private void add(BooleanSupplier gate, Field f) {
            f.and(gate);
            fields.add(f);
        }

        /** "<type> <texture> name=value ..." */
        String body() {
            StringBuilder sb = new StringBuilder(type.get()).append(' ').append(texture.get());
            for (Field f : fields) {
                if (f.visible.getAsBoolean()) {
                    String a = f.asArg();
                    if (a != null) sb.append(' ').append(a);
                }
            }
            return sb.toString();
        }
    }

    static List<String> animOptions(String type, boolean in) {
        String suf = in ? "_in" : "_out";
        return switch (type) {
            case "rift" -> in ? RIFT_IN : RIFT_OUT;
            case "sun", "moon", "custom" -> suffixed(SIMPLE, suf);
            case "stars" -> {
                List<String> l = new ArrayList<>(suffixed(MOVE, suf));
                l.addAll(suffixed(STAR_ONLY, suf));
                yield l;
            }
            default -> suffixed(MOVE, suf);
        };
    }

    // ==================================================================== ANIMATE (live effects)
    static final class AnimGroup {
        final Choice target = (Choice) new Choice("target", "Target", () -> List.of("sky", "day_sky", "night_sky", "sun", "moon", "custom", "rift"), "sky").pos();
        final Choice preset;
        final Text time = (Text) new Text("time", "Time / speed (ticks)", "e.g. 2000").digits().pos().tip("For rotation this is how long one full turn takes: bigger = slower. 20 ticks = 1 second.");
        final List<Field> fields = new ArrayList<>();

        AnimGroup(BooleanSupplier gate) {
            Supplier<String> t = target::get;
            preset = (Choice) new Choice("preset", "Effect", () -> switch (target.get()) {
                case "rift" -> RIFT_EFFECTS;
                case "sun", "moon", "custom" -> CELESTIAL_PRESETS;
                default -> DOME_PRESETS;
            }, "pulse").pos();
            BooleanSupplier rift = in(t, "rift");
            add(gate, target);
            add(gate, preset);
            add(gate, time);
            add(gate, new Choice("loop", "Loop until stopped", () -> BOOL, null).tip("A looping effect becomes part of the sky and is restored on rejoin"));
            add(gate, new Combo("color", "Colour", "NAME or #rrggbb", () -> COLORS));
            add(gate, new Num("strength", "Strength", 0, 10, 0.1));
            add(gate, new Num("size", "Size", 0, 10, 0.1));
            add(gate, new Num("scale", "Grow to scale", 0, 100, 0.5).tip("For the 'scale' effect of sun, moon and custom").and(() -> in(t, "sun", "moon", "custom").getAsBoolean() && "scale".equals(preset.get())));
            add(gate, new Header("Rift effect settings").and(rift));
            add(gate, new Num("layer", "Rift layer", 1, 8, 1).and(rift));
            add(gate, new Num("delay", "Delay (ticks)", 0, 200, 1).and(rift));
            add(gate, new Num("spin", "Spin (degrees)", 0, 720, 5).and(rift));
            add(gate, new Num("shake", "Shake", 0, 5, 0.1).and(rift));
            add(gate, new Num("glow", "Glow", 0, 5, 0.1).and(rift));
            add(gate, new Num("flash", "Flash", 0, 5, 0.1).and(rift));
        }

        private void add(BooleanSupplier gate, Field f) {
            f.and(gate);
            fields.add(f);
        }

        String body() {
            StringBuilder sb = new StringBuilder(target.get()).append(' ').append(preset.get());
            if (time.value() != null) sb.append(' ').append(time.value());
            for (Field f : fields) {
                if (f.visible.getAsBoolean()) {
                    String a = f.asArg();
                    if (a != null) sb.append(' ').append(a);
                }
            }
            return sb.toString();
        }
    }

    // ==================================================================== pages
    private static List<Page> cache;

    public static List<Page> all() {
        if (cache == null) cache = List.of(skyPage(), animatePage(), modelPage(), biomePage(), managePage());
        return cache;
    }

    private static Page skyPage() {
        SetGroup g = new SetGroup(() -> true);
        BooleanSupplier dome = in(g.type::get, "sky", "day_sky", "night_sky");
        Text spin = (Text) new Text("spinSpeed", "Ticks per full turn", "e.g. 2000").digits().pos()
                .tip("Bigger = slower. Same as: /customskyboxes animate sky rotation 2000 loop=true").and(dome);
        List<Field> f = new ArrayList<>(g.fields);
        f.addAll(2, List.of(
                new Header("Spin the sky (rotation speed)").and(dome),
                spin,
                new Action("Start spinning", () -> spin.value() == null ? null
                        : "animate " + g.type.get() + " rotation " + spin.value() + " loop=true").and(dome),
                new Action("Stop spinning", () -> "animate " + g.type.get() + " stop").and(dome)));
        return new Page("Sky", f, () -> "set " + g.body());
    }

    private static Page animatePage() {
        AnimGroup g = new AnimGroup(() -> true);
        List<Field> f = new ArrayList<>(g.fields);
        f.add(new Header("Stop effects"));
        f.add(new Action("Stop every effect", () -> "animate stop"));
        f.add(new Action("Stop this effect everywhere", () -> "animate stop " + g.preset.get()));
        f.add(new Action("Stop all effects on this target", () -> "animate " + g.target.get() + " stop"));
        return new Page("Effects", f, () -> "animate " + g.body());
    }

    private static Page modelPage() {
        Choice action = Choice.of("action", "Action", "set", "set", "animate");
        action.pos();
        Supplier<String> a = action::get;
        BooleanSupplier set = () -> "set".equals(a.get());
        BooleanSupplier anim = () -> "animate".equals(a.get());

        Choice tset = (Choice) Choice.of("tset", "Replace", "sun", "sun", "moon", "custom").pos().and(set);
        Texture model = (Texture) new Texture("model", "Model", Assets::models, null, false).empty("Choose model...").pos().and(set);
        Supplier<String> ts = tset::get;
        List<Field> f = new ArrayList<>();
        f.add(action);
        f.add(tset);
        f.add(model);
        List<Field> opt = new ArrayList<>(List.of(
                new Texture("model_texture", "Model texture", Assets::modelTextures, null, false).tip("Only needed if the texture isn't found by name"),
                new Num("scale", "Scale", 0.1, 20, 0.1),
                new Combo("posX", "Direction (posX)", "EAST or degrees", () -> COMPASS),
                new Combo("posY", "Height (posY)", "HIGH or degrees", () -> HEIGHTS),
                new Num("layer", "Layer", 1, 8, 1),
                new Num("rotation", "Rotation", 0, 360, 1),
                new Num("opacity", "Opacity", 0, 1, 0.05).def(1),
                new Num("fadein", "Fade in (ticks)", 0, 400, 5),
                new Num("fadeout", "Fade out (ticks)", 0, 400, 5),
                new Choice("anim_in", "Entrance", () -> suffixed(SIMPLE, "_in"), null),
                new Num("anim_in_time", "Entrance time", 0, 400, 5),
                new Choice("anim_out", "Exit", () -> suffixed(SIMPLE, "_out"), null),
                new Num("anim_out_time", "Exit time", 0, 400, 5),
                new Choice("animation_preset", "Looping preset", () -> CELESTIAL_PRESETS, null),
                new Text("animation_time", "Loop length (ticks)", "e.g. 2000").digits()));
        for (Field o : opt) { o.and(set); f.add(o); }

        Choice tanim = (Choice) Choice.of("tanim", "Target", "sun", "sun", "moon", "custom", "rift").pos().and(anim);
        Combo animation = (Combo) new Combo("animation", "Animation", "name from the model", () -> {
            List<String> l = new ArrayList<>(Assets.modelAnimations());
            l.add(0, "stop");
            return l;
        }).pos().tip("An animation defined in the model's .animation.json. 'stop' ends it.").and(anim);
        Num alayer = (Num) new Num("alayer", "Layer", 1, 8, 1).arg("layer").and(anim);
        f.add(tanim);
        f.add(animation);
        f.add(alayer);
        f.add(new Action("Stop animation", () -> "model animate " + tanim.get() + " stop" + (alayer.get() != null ? " layer=" + alayer.value() : "")).and(anim));

        return new Page("Models", f, () -> {
            if (set.getAsBoolean()) {
                if (model.get() == null) return null;
                StringBuilder sb = new StringBuilder("model set ").append(ts.get()).append(' ').append(model.get());
                for (Field o : opt) {
                    if (o.visible.getAsBoolean()) { String x = o.asArg(); if (x != null) sb.append(' ').append(x); }
                }
                return sb.toString();
            }
            String an = animation.value();
            if (an == null) return null;
            return "model animate " + tanim.get() + " " + an + (alayer.get() != null ? " layer=" + alayer.value() : "");
        });
    }

    private static Page biomePage() {
        Choice action = Choice.of("action", "Action", "set", "set", "animate", "clear", "list");
        action.pos();
        Supplier<String> a = action::get;
        BooleanSupplier set = () -> "set".equals(a.get());
        BooleanSupplier anim = () -> "animate".equals(a.get());
        BooleanSupplier clear = () -> "clear".equals(a.get());
        Texture biome = (Texture) new Texture("biome", "Biome", Assets::biomes, null, false).empty("Choose biome...").pos()
                .tip("Pick one or type any biome id, e.g. minecraft:desert")
                .and(() -> !"list".equals(a.get()));
        List<String> clearTypes = new ArrayList<>(TYPES);
        clearTypes.add(0, "all");
        Choice clearType = (Choice) new Choice("clearType", "Remove", () -> clearTypes, "all").pos().and(clear);

        SetGroup sg = new SetGroup(set);
        AnimGroup ag = new AnimGroup(anim);
        List<Field> f = new ArrayList<>();
        f.add(action);
        f.add(biome);
        f.add(clearType);
        f.addAll(sg.fields);
        f.addAll(ag.fields);
        f.add(new Action("List biomes that have skies", () -> "biome list"));
        return new Page("Biomes", f, () -> switch (a.get()) {
            case "list" -> "biome list";
            case "clear" -> biome.get() == null ? null : "biome clear " + biome.get() + " " + clearType.get();
            case "animate" -> biome.get() == null ? null : "biome animate " + biome.get() + " " + ag.body();
            default -> biome.get() == null ? null : "biome set " + biome.get() + " " + sg.body();
        });
    }

    private static Page managePage() {
        List<String> targets = new ArrayList<>(TYPES);
        targets.add(0, "all");
        Choice target = (Choice) new Choice("clearTarget", "Clear", () -> targets, "all").pos();
        Num layer = (Num) new Num("layer", "Layer", 1, 8, 1).tip("Only clear this layer").and(in(target::get, "sun", "moon", "custom", "rift"));
        List<Field> f = new ArrayList<>();
        f.add(new Header("Clear skyboxes"));
        f.add(target);
        f.add(layer);
        f.add(new Header("Quick actions"));
        f.add(new Action("Reload skyboxes (after adding packs)", () -> "reload"));
        f.add(new Action("Stop every running effect", () -> "animate stop"));
        f.add(new Action("Clear everything", () -> "clear all"));
        return new Page("Manage", f, () -> {
            StringBuilder sb = new StringBuilder("clear ").append(target.get());
            if (layer.visible.getAsBoolean() && layer.get() != null) sb.append(" layer=").append(layer.value());
            return sb.toString();
        });
    }
}
