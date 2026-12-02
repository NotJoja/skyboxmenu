package de.joja.skyboxmenu.ui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** One row of the form. Holds its own state so it survives the screen being rebuilt or closed. */
public abstract class Field {
    public final String key;
    public final String label;
    public String argName;          // name used in name=value
    public boolean positional;      // part of the command shape, not a name=value
    public String tip;
    public BooleanSupplier visible = () -> true;

    protected Field(String key, String label) {
        this.key = key;
        this.label = label;
        this.argName = key;
    }

    public Field tip(String t) { this.tip = t; return this; }
    public Field arg(String name) { this.argName = name; return this; }
    public Field pos() { this.positional = true; return this; }
    public Field when(BooleanSupplier v) { this.visible = v; return this; }
    public Field and(BooleanSupplier v) {
        BooleanSupplier old = this.visible;
        this.visible = () -> old.getAsBoolean() && v.getAsBoolean();
        return this;
    }

    public boolean isHeader() { return false; }
    public boolean resettable() { return true; }
    public abstract List<AbstractWidget> create(MenuScreen s, int x, int w);
    /** Current value or null when it should be left out of the command. */
    public abstract String value();
    public abstract void reset();
    public void validate() {}
    /** Raw state for saving between sessions; null = nothing to save. */
    public String saveState() { return null; }
    public void loadState(String v) {}

    public String asArg() {
        String v = value();
        return v == null || positional ? null : argName + "=" + v;
    }

    protected <T extends AbstractWidget> T withTip(T w) {
        if (tip != null) w.setTooltip(Tooltip.create(Component.literal(tip)));
        return w;
    }

    // ------------------------------------------------------------------ header
    public static class Header extends Field {
        public Header(String label) { super("hdr:" + label, label); }
        @Override public boolean isHeader() { return true; }
        @Override public boolean resettable() { return false; }
        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) { return List.of(); }
        @Override public String value() { return null; }
        @Override public void reset() {}
    }

    // ------------------------------------------------------------------ immediate action button
    public static class Action extends Field {
        private final Supplier<String> command;
        public Action(String label, Supplier<String> command) { super("act:" + label, label); this.command = command; }
        @Override public boolean resettable() { return false; }
        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) {
            Button b = Button.builder(Component.literal(label), btn -> {
                String c = command.get();
                if (c != null) s.run(c);
            }).bounds(x, 0, w, 20).build();
            return List.of(withTip(b));
        }
        @Override public String value() { return null; }
        @Override public void reset() {}
    }

    // ------------------------------------------------------------------ choice (cycle or picker)
    public static class Choice extends Field {
        private final Supplier<List<String>> options;
        private final boolean required;
        private String value;

        public Choice(String key, String label, Supplier<List<String>> options, String initial) {
            super(key, label);
            this.options = options;
            this.required = initial != null;
            this.value = initial;
            this.initial = initial;
        }
        private final String initial;

        public static Choice of(String key, String label, String initial, String... opts) {
            List<String> l = List.of(opts);
            return new Choice(key, label, () -> l, initial);
        }

        public String get() { return value; }
        public void set(String v) { value = v; }

        @Override public String value() { return value; }
        @Override public void reset() { value = initial; }
        @Override public boolean resettable() { return !required; }
        @Override public String saveState() { return value; }
        @Override public void loadState(String v) { value = v; }
        @Override public void validate() {
            if (value != null && !options.get().contains(value)) {
                List<String> o = options.get();
                value = required && !o.isEmpty() ? o.get(0) : null;
            }
        }

        private String text() { return value == null ? "Default" : value; }

        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) {
            Button b = Button.builder(Component.literal(text()), btn -> {
                List<String> o = options.get();
                if (o.size() <= 6) {
                    List<String> seq = new ArrayList<>();
                    if (!required) seq.add(null);
                    seq.addAll(o);
                    int i = seq.indexOf(value);
                    value = seq.get((i + 1) % seq.size());
                    btn.setMessage(Component.literal(text()));
                    s.changed();
                } else {
                    s.pick(label, o, value == null ? List.of() : List.of(value), false, false, !required, sel -> {
                        value = sel.isEmpty() ? null : sel.get(0);
                        s.changed();
                    });
                }
            }).bounds(x, 0, w, 20).build();
            return List.of(withTip(b));
        }
    }

    // ------------------------------------------------------------------ texture / model picker with free text
    public static class Texture extends Field {
        private final Supplier<List<String>> options;
        private final String initial;
        private String value;
        private final boolean allowVanilla;
        private String emptyText = "Default";
        public Texture empty(String t) { emptyText = t; return this; }

        public Texture(String key, String label, Supplier<List<String>> options, String initial, boolean allowVanilla) {
            super(key, label);
            this.options = options;
            this.initial = initial;
            this.value = initial;
            this.allowVanilla = allowVanilla;
        }
        public String get() { return value; }

        @Override public String value() { return value; }
        @Override public void reset() { value = initial; }
        @Override public boolean resettable() { return initial == null; }
        @Override public String saveState() { return value; }
        @Override public void loadState(String v) { value = v; }

        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) {
            Button b = Button.builder(Component.literal(value == null ? emptyText : value), btn -> {
                List<String> o = new ArrayList<>();
                if (allowVanilla) o.add("vanilla");
                o.addAll(options.get());
                s.pick(label, o, value == null ? List.of() : List.of(value), false, true, initial == null, sel -> {
                    value = sel.isEmpty() ? initial : sel.get(0);
                    s.changed();
                });
            }).bounds(x, 0, w, 20).build();
            return List.of(withTip(b));
        }
    }

    // ------------------------------------------------------------------ multi select
    public static class Multi extends Field {
        private final List<String> options;
        private final Set<String> value = new LinkedHashSet<>();
        public Multi(String key, String label, List<String> options) { super(key, label); this.options = options; }

        @Override public String value() { return value.isEmpty() ? null : String.join(",", value); }
        @Override public void reset() { value.clear(); }
        @Override public String saveState() { return value(); }
        @Override public void loadState(String v) { value.clear(); if (v != null && !v.isEmpty()) value.addAll(Arrays.asList(v.split(","))); }

        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) {
            Button b = Button.builder(Component.literal(value.isEmpty() ? "Default" : String.join(",", value)), btn ->
                    s.pick(label, options, new ArrayList<>(value), true, false, false, sel -> {
                        value.clear();
                        value.addAll(sel);
                        s.changed();
                    })).bounds(x, 0, w, 20).build();
            return List.of(withTip(b));
        }
    }

    // ------------------------------------------------------------------ number slider
    public static class Num extends Field {
        private final double min, max, step;
        private Double value;
        private Double def;
        private final int decimals;

        /** Start at this value and leave it out of the command while it is unchanged. */
        public Num def(double d) { def = d; value = d; return this; }

        public Num(String key, String label, double min, double max, double step) {
            super(key, label);
            this.min = min;
            this.max = max;
            this.step = step;
            this.decimals = step >= 1 ? 0 : step >= 0.1 ? 1 : 2;
        }
        public Double get() { return value; }

        @Override public String value() {
            if (value == null || (def != null && value.equals(def))) return null;
            return fmt();
        }
        private String fmt() {
            return decimals == 0 ? String.valueOf(Math.round(value)) : String.format(Locale.ROOT, "%." + decimals + "f", value);
        }
        @Override public void reset() { value = def; }
        @Override public String saveState() { return value == null ? null : String.valueOf(value); }
        @Override public void loadState(String v) { try { value = Double.valueOf(v); } catch (Exception e) { value = def; } }

        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) {
            double start = value == null ? 0 : (value - min) / (max - min);
            AbstractSliderButton sl = new AbstractSliderButton(x, 0, w, 20, Component.literal(""), start) {
                { updateMessage(); }
                @Override protected void updateMessage() { setMessage(Component.literal(Num.this.value == null ? "Default (drag to set)" : fmt())); }
                @Override protected void applyValue() {
                    double v = min + this.value * (max - min);
                    v = Math.round(v / step) * step;
                    Num.this.value = Math.max(min, Math.min(max, v));
                    s.changed();
                }
            };
            return List.of(withTip(sl));
        }
    }

    // ------------------------------------------------------------------ free text
    public static class Text extends Field {
        private final String hint;
        private String value = "";
        private boolean digits;
        public Text digits() { digits = true; return this; }
        public Text(String key, String label, String hint) { super(key, label); this.hint = hint; }
        @Override public String value() { return value.isBlank() ? null : value.trim(); }
        @Override public void reset() { value = ""; }
        @Override public String saveState() { return value.isBlank() ? null : value; }
        @Override public void loadState(String v) { value = v == null ? "" : v; }
        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) {
            EditBox e = new EditBox(s.font(), x, 0, w, 20, Component.literal(label));
            e.setMaxLength(128);
            e.setHint(Component.literal(hint));
            if (digits) e.setFilter(t -> t.matches("[0-9]{0,7}"));
            e.setValue(value);
            e.setResponder(v -> { value = v; s.changed(); });
            return List.of(withTip(e));
        }
    }

    // ------------------------------------------------------------------ text + preset dropdown
    public static class Combo extends Field {
        private final String hint;
        private final Supplier<List<String>> presets;
        private String value = "";
        public Combo(String key, String label, String hint, Supplier<List<String>> presets) {
            super(key, label);
            this.hint = hint;
            this.presets = presets;
        }
        @Override public String value() { return value.isBlank() ? null : value.trim(); }
        @Override public void reset() { value = ""; }
        @Override public String saveState() { return value.isBlank() ? null : value; }
        @Override public void loadState(String v) { value = v == null ? "" : v; }
        @Override public List<AbstractWidget> create(MenuScreen s, int x, int w) {
            EditBox e = new EditBox(s.font(), x, 0, w - 22, 20, Component.literal(label));
            e.setMaxLength(128);
            e.setHint(Component.literal(hint));
            e.setValue(value);
            e.setResponder(v -> { value = v; s.changed(); });
            Button b = Button.builder(Component.literal("v"), btn ->
                    s.pick(label, presets.get(), List.of(), false, true, false, sel -> {
                        if (!sel.isEmpty()) value = sel.get(0);
                        s.changed();
                    })).bounds(x + w - 20, 0, 20, 20).build();
            withTip(e);
            return List.of(e, b);
        }
    }
}
