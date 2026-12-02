package de.joja.skyboxmenu.ui;

import de.joja.skyboxmenu.Cmd;
import de.joja.skyboxmenu.SkyboxMenuClient;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MenuScreen extends Screen {
    private static final int ROW = 24, HEADER = 20;

    // state that survives closing the menu
    static int pageIndex = 0;
    private static final double[] scrollOf = new double[16];
    static String target = "";

    private static final class Row {
        final Field field;
        final List<AbstractWidget> widgets = new ArrayList<>();
        AbstractWidget reset;
        int y;
        Row(Field f) { field = f; }
        int height() { return field.isHeader() ? HEADER : ROW; }
    }

    private final List<Row> rows = new ArrayList<>();
    private final List<Row> shown = new ArrayList<>();
    private Button applyBtn;
    private EditBox targetBox;
    private double scrollCur, scrollTgt;
    private int px, pw, top, bottom, labelW, widgetX, widgetW;
    private AbstractWidget dragging;
    private String status = "";
    private long statusUntil;

    public MenuScreen() {
        super(Component.literal("Skybox Menu"));
        scrollCur = scrollTgt = scrollOf[pageIndex];
    }

    public Font font() { return font; }

    private Page page() { return Pages.all().get(pageIndex); }

    // ------------------------------------------------------------------ build
    @Override
    protected void init() {
        pw = Math.min(width - 16, 400);
        px = 8;
        top = 34;
        bottom = height - 64;
        labelW = Math.min(150, pw / 3);
        widgetX = px + 6 + labelW;
        widgetW = pw - 12 - labelW - 24;

        List<Page> pages = Pages.all();
        int tw = (pw - (pages.size() - 1) * 3) / pages.size();
        for (int i = 0; i < pages.size(); i++) {
            final int idx = i;
            Button b = Button.builder(Component.literal(pages.get(i).title()), btn -> switchPage(idx))
                    .bounds(px + i * (tw + 3), 8, tw, 20).build();
            b.active = i != pageIndex;
            addRenderableWidget(b);
        }

        rows.clear();
        for (Field f : page().fields()) {
            Row r = new Row(f);
            if (!f.isHeader()) {
                r.widgets.addAll(f.create(this, widgetX, widgetW));
                if (f.resettable()) {
                    r.reset = Button.builder(Component.literal("x"), b -> { f.reset(); rebuildWidgets(); })
                            .bounds(px + pw - 26, 0, 20, 20).build();
                    r.reset.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Back to default")));
                }
            }
            rows.add(r);
        }

        int by = height - 26;
        targetBox = new EditBox(font, px + 50, by, 70, 20, Component.literal("Target"));
        targetBox.setHint(Component.literal("@a"));
        targetBox.setValue(target);
        targetBox.setMaxLength(48);
        targetBox.setResponder(v -> target = v);
        targetBox.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(
                "Optional: only if CustomSkyboxes is installed on the server too. @a = everyone, or a player name.")));
        addRenderableWidget(targetBox);
        applyBtn = addRenderableWidget(Button.builder(Component.literal("Apply"), b -> apply())
                .bounds(px + 126, by, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Copy"), b -> {
            String c = page().command().get();
            if (c != null) { Cmd.copy(Cmd.full(c, target)); flash("Copied to clipboard"); }
        }).bounds(px + 220, by, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
                .bounds(px + 274, by, Math.min(60, pw - 274), 20).build());

        changed();
    }

    private void switchPage(int idx) {
        scrollOf[pageIndex] = scrollTgt;
        pageIndex = idx;
        scrollCur = scrollTgt = scrollOf[idx];
        rebuildWidgets();
    }

    /** Called by fields whenever a value changed. */
    public void changed() {
        for (Row r : rows) r.field.validate();
        shown.clear();
        for (Row r : rows) if (r.field.visible.getAsBoolean()) shown.add(r);
    }

    public void pick(String title, List<String> options, java.util.Collection<String> selected, boolean multi,
                     boolean custom, boolean allowDefault, Consumer<List<String>> done) {
        minecraft.setScreen(new PickerScreen(this, title, options, selected, multi, custom, allowDefault, done));
    }

    public void run(String tail) {
        String full = Cmd.full(tail, target);
        Cmd.send(full);
        flash("Sent /" + full);
        MenuState.save();
    }

    private void apply() {
        String c = page().command().get();
        if (c != null) run(c);
    }

    private void flash(String s) {
        status = s;
        statusUntil = System.currentTimeMillis() + 3000;
    }

    // ------------------------------------------------------------------ layout & render
    private int contentHeight() {
        int h = 0;
        for (Row r : shown) h += r.height();
        return h;
    }

    private double maxScroll() { return Math.max(0, contentHeight() - (bottom - top) + 4); }

    private void layout() {
        scrollTgt = Math.max(0, Math.min(scrollTgt, maxScroll()));
        scrollCur += (scrollTgt - scrollCur) * 0.3;
        if (Math.abs(scrollTgt - scrollCur) < 0.2) scrollCur = scrollTgt;

        for (Row r : rows) setRowVisible(r, false);
        int y = top - (int) Math.round(scrollCur) + 2;
        for (Row r : shown) {
            r.y = y;
            boolean vis = y + r.height() > top && y < bottom;
            for (AbstractWidget w : r.widgets) w.setY(y + 2);
            if (r.reset != null) r.reset.setY(y + 2);
            setRowVisible(r, vis);
            y += r.height();
        }
    }

    private void setRowVisible(Row r, boolean v) {
        for (AbstractWidget w : r.widgets) w.visible = v;
        if (r.reset != null) r.reset.visible = v;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(px - 8, 0, px + pw + 8, height, 0xC0101018);
        g.fill(px + pw + 8, 0, px + pw + 9, height, 0x60FFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        layout();
        String cmd = page().command().get();
        applyBtn.active = cmd != null;

        super.render(g, mx, my, pt);
        g.drawString(font, "Target", px, height - 20, 0xFFAAAAAA);

        g.enableScissor(px, top, px + pw + 6, bottom);
        for (Row r : shown) {
            if (r.y + r.height() <= top || r.y >= bottom) continue;
            if (r.field.isHeader()) {
                g.fill(px + 2, r.y + 14, px + pw - 2, r.y + 15, 0x40FFFFFF);
                g.drawString(font, r.field.label, px + 4, r.y + 4, 0xFFFFD27F);
                continue;
            }
            g.drawString(font, font.plainSubstrByWidth(r.field.label, labelW - 4), px + 6, r.y + 8, 0xFFE0E0E0);
            for (AbstractWidget w : r.widgets) w.render(g, mx, my, pt);
            if (r.reset != null) {
                r.reset.visible = r.field.value() != null && !(r.field instanceof Field.Choice c && !c.resettable());
                r.reset.render(g, mx, my, pt);
            }
        }
        g.disableScissor();

        // scrollbar
        double max = maxScroll();
        if (max > 0) {
            int trackH = bottom - top;
            int barH = Math.max(16, (int) (trackH * (trackH / (double) (trackH + max))));
            int barY = top + (int) ((trackH - barH) * (scrollCur / max));
            g.fill(px + pw + 2, top, px + pw + 5, bottom, 0x40FFFFFF);
            g.fill(px + pw + 2, barY, px + pw + 5, barY + barH, 0xC0FFFFFF);
        }

        // command preview
        g.fill(px, bottom + 2, px + pw, height - 30, 0x80000000);
        boolean fresh = System.currentTimeMillis() < statusUntil;
        String line = fresh ? status : (cmd == null ? "Fill in the required fields" : "/" + Cmd.full(cmd, target));
        int color = fresh ? 0xFF7FFF7F : cmd == null ? 0xFFFF9090 : 0xFFCCCCCC;
        List<net.minecraft.util.FormattedCharSequence> lines = font.split(Component.literal(line), pw - 8);
        for (int i = 0; i < Math.min(2, lines.size()); i++) g.drawString(font, lines.get(i), px + 4, bottom + 6 + i * 11, color);
    }

    // ------------------------------------------------------------------ input
    private boolean inViewport(double x, double y) {
        return x >= px && x <= px + pw && y >= top && y < bottom;
    }

    private void unfocusEdits() {
        for (Row r : rows) for (AbstractWidget w : r.widgets) if (w instanceof EditBox e) e.setFocused(false);
    }

    private EditBox focusedEdit() {
        for (Row r : shown) for (AbstractWidget w : r.widgets) if (w instanceof EditBox e && e.isFocused()) return e;
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent ev, boolean dbl) {
        unfocusEdits();
        if (inViewport(ev.x(), ev.y())) {
            setFocused(null);
            for (Row r : shown) {
                if (!r.widgets.isEmpty() && r.y + r.height() > top && r.y < bottom) {
                    List<AbstractWidget> all = new ArrayList<>(r.widgets);
                    if (r.reset != null && r.reset.visible) all.add(r.reset);
                    for (AbstractWidget w : all) {
                        if (w.mouseClicked(ev, dbl)) {
                            dragging = w;
                            if (w instanceof EditBox e) e.setFocused(true);
                            return true;
                        }
                    }
                }
            }
            return true;
        }
        return super.mouseClicked(ev, dbl);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent ev, double dx, double dy) {
        if (dragging != null) return dragging.mouseDragged(ev, dx, dy);
        return super.mouseDragged(ev, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent ev) {
        if (dragging != null) {
            AbstractWidget d = dragging;
            dragging = null;
            return d.mouseReleased(ev);
        }
        return super.mouseReleased(ev);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (inViewport(mx, my)) {
            scrollTgt = Math.max(0, Math.min(maxScroll(), scrollTgt - sy * 36));
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent ev) {
        EditBox e = focusedEdit();
        if (e != null) {
            if (ev.key() == 256) { e.setFocused(false); return true; }
            return e.keyPressed(ev) || true;
        }
        if (targetBox != null && targetBox.isFocused()) return super.keyPressed(ev);
        if (SkyboxMenuClient.OPEN_KEY.matches(ev)) { onClose(); return true; }
        if (ev.key() == 257 || ev.key() == 335) { apply(); return true; }
        return super.keyPressed(ev);
    }

    @Override
    public boolean charTyped(CharacterEvent ev) {
        EditBox e = focusedEdit();
        if (e != null) return e.charTyped(ev);
        return super.charTyped(ev);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        scrollOf[pageIndex] = scrollTgt;
        MenuState.save();
        super.onClose();
    }
}
