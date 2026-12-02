package de.joja.skyboxmenu.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.*;
import java.util.function.Consumer;

/** Searchable, paged list used for textures, models, biomes, presets and multi-selects. */
public class PickerScreen extends Screen {
    private final Screen parent;
    private final List<String> options;
    private final boolean multi, allowCustom, allowDefault;
    private final Set<String> selected;
    private final Consumer<List<String>> done;
    private EditBox search;
    private String query = "";
    private int page = 0;
    private int cols, rows;
    private final List<Button> entryButtons = new ArrayList<>();
    private List<String> filtered = List.of();
    private Button prev, next, ok;

    public PickerScreen(Screen parent, String title, List<String> options, Collection<String> selected,
                        boolean multi, boolean allowCustom, boolean allowDefault, Consumer<List<String>> done) {
        super(Component.literal(title));
        this.parent = parent;
        this.options = options;
        this.multi = multi;
        this.allowCustom = allowCustom;
        this.allowDefault = allowDefault;
        this.selected = new LinkedHashSet<>(selected);
        this.done = done;
    }

    @Override
    protected void init() {
        int w = Math.min(width - 20, 420);
        int x = (width - w) / 2;
        search = new EditBox(font, x, 28, w, 20, Component.literal("Search"));
        search.setHint(Component.literal(allowCustom ? "Search, or type your own value..." : "Search..."));
        search.setValue(query);
        search.setResponder(v -> { query = v; page = 0; refresh(); });
        addRenderableWidget(search);
        setInitialFocus(search);

        cols = w >= 300 ? 2 : 1;
        rows = Math.max(3, (height - 28 - 24 - 60) / 22);

        prev = addRenderableWidget(Button.builder(Component.literal("<"), b -> { page--; refresh(); })
                .bounds(x, height - 28, 30, 20).build());
        next = addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; refresh(); })
                .bounds(x + 34, height - 28, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(x + w - (multi ? 164 : 80), height - 28, 80, 20).build());
        if (multi) {
            ok = addRenderableWidget(Button.builder(Component.literal("Done"), b -> {
                done.accept(new ArrayList<>(selected));
                minecraft.setScreen(parent);
            }).bounds(x + w - 80, height - 28, 80, 20).build());
        }
        refresh();
    }

    private void refresh() {
        for (Button b : entryButtons) removeWidget(b);
        entryButtons.clear();

        String q = query.toLowerCase(Locale.ROOT).trim();
        List<String> list = new ArrayList<>();
        if (!multi && allowDefault && q.isEmpty()) list.add(null);
        if (allowCustom && !q.isEmpty() && !options.contains(query.trim())) list.add("\u0000" + query.trim());
        for (String o : options) if (q.isEmpty() || o.toLowerCase(Locale.ROOT).contains(q)) list.add(o);
        filtered = list;

        int per = cols * rows;
        int pages = Math.max(1, (list.size() + per - 1) / per);
        page = Math.max(0, Math.min(page, pages - 1));
        prev.active = page > 0;
        next.active = page < pages - 1;

        int w = Math.min(width - 20, 420);
        int x0 = (width - w) / 2;
        int bw = (w - (cols - 1) * 4) / cols;
        for (int i = 0; i < per; i++) {
            int idx = page * per + i;
            if (idx >= list.size()) break;
            String v = list.get(idx);
            String shown;
            if (v == null) shown = "(Default)";
            else if (v.startsWith("\u0000")) shown = "Use: " + v.substring(1);
            else shown = (multi ? (selected.contains(v) ? "[x] " : "[ ] ") : "") + v;
            shown = font.plainSubstrByWidth(shown, bw - 8);
            int bx = x0 + (i % cols) * (bw + 4);
            int by = 56 + (i / cols) * 22;
            Button b = Button.builder(Component.literal(shown), btn -> choose(v)).bounds(bx, by, bw, 20).build();
            entryButtons.add(addRenderableWidget(b));
        }
    }

    private void choose(String v) {
        if (multi) {
            if (v == null) return;
            if (v.startsWith("\u0000")) v = v.substring(1);
            if (!selected.remove(v)) {
                if (v.equals("all")) selected.clear();
                else selected.remove("all");
                selected.add(v);
            }
            refresh();
        } else {
            String out = v == null ? null : v.startsWith("\u0000") ? v.substring(1) : v;
            done.accept(out == null ? List.of() : List.of(out));
            minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int per = cols * rows;
        int pages = Math.max(1, (filtered.size() + per - 1) / per);
        int np = Math.max(0, Math.min(pages - 1, page + (sy < 0 ? 1 : -1)));
        if (np != page) { page = np; refresh(); }
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        g.drawCenteredString(font, title, width / 2, 10, 0xFFFFFFFF);
        int per = cols * rows;
        int pages = Math.max(1, (filtered.size() + per - 1) / per);
        int w = Math.min(width - 20, 420);
        g.drawString(font, (page + 1) + "/" + pages + "  (" + filtered.size() + ")", (width - w) / 2 + 72, height - 22, 0xFFAAAAAA);
        if (filtered.isEmpty()) g.drawCenteredString(font, "Nothing found. Is the resource pack enabled?", width / 2, 70, 0xFFFF8888);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
