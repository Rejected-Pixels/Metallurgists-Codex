package com.rejectedpixels.metallurgistscodex.client;

import com.rejectedpixels.metallurgistscodex.ModLang;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.MaterialStats;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.hephaestus_tools.registry.ModItems;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * A searchable list of every material Hephaestus Tools has loaded (synced from the server),
 * with per-part stats and traits for the selected one.
 */
public class MaterialsBookScreen extends Screen {

    private static final int ROW_H = 18;
    private static final int LIST_W = 132;
    private static final int HEADER_H = 46;

    // Colors (ARGB)
    private static final int C_BORDER = 0xFF8B6B3D;
    private static final int C_PANEL = 0xF01A1612;
    private static final int C_INSET = 0xFF0E0B08;
    private static final int C_ROW_HOVER = 0x30FFFFFF;
    private static final int C_ROW_SELECTED = 0x60C9A060;
    private static final int C_SCROLLBAR = 0xFF8B6B3D;
    private static final int C_TITLE = 0xFFE8C77A;
    private static final int C_HEADING = 0xFFE8C77A;
    private static final int C_MUTED = 0xFF8A8A8A;

    private record Entry(Material material, Component name, ItemStack icon, String search, int tier) {}

    private record Line(FormattedCharSequence text, int indent) {}

    private final List<Entry> all = new ArrayList<>();
    private final List<Entry> filtered = new ArrayList<>();
    private final List<Line> detailLines = new ArrayList<>();

    private EditBox searchBox;
    private String query = "";
    private MaterialId selected;
    private int listScroll;
    private int detailScroll;

    // Layout, computed in init()
    private int left, top, panelW, panelH;
    private int listX, listY, listH;
    private int detailX, detailY, detailW, detailH;

    public MaterialsBookScreen() {
        super(Component.translatable(ModLang.TITLE));
    }

    // ------------------------------------------------------------------ setup

    @Override
    protected void init() {
        panelW = Math.min(width - 16, 400);
        panelH = Math.min(height - 16, 250);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;

        listX = left + 7;
        int searchY = top + 20;
        listY = searchY + 18;
        listH = top + panelH - 7 - listY;

        detailX = listX + LIST_W + 8;
        detailW = left + panelW - 7 - detailX;
        detailY = top + 7;
        detailH = top + panelH - 7 - detailY;

        searchBox = new EditBox(font, listX, searchY, LIST_W, 14, Component.translatable(ModLang.SEARCH));
        searchBox.setHint(Component.translatable(ModLang.SEARCH).withStyle(ChatFormatting.DARK_GRAY));
        searchBox.setValue(query);
        searchBox.setResponder(text -> {
            query = text;
            applyFilter();
        });
        addRenderableWidget(searchBox);
        setInitialFocus(searchBox);

        collectMaterials();
        applyFilter();
        rebuildDetail();
    }

    private void collectMaterials() {
        all.clear();
        for (Material material : MaterialManager.getInstance().getAllMaterials()) {
            MaterialId id = material.id();
            Component name = materialName(id);
            StringBuilder search = new StringBuilder()
                    .append(name.getString()).append(' ')
                    .append(id.id()).append(' ');
            for (int slot = 0; slot < 3; slot++) {
                for (ToolTraits.TraitInstance trait : ToolTraits.ofPart(id, slot)) {
                    search.append(Component.translatable(ToolTraits.nameKey(trait.id())).getString()).append(' ');
                }
            }
            all.add(new Entry(material, name, iconFor(material), search.toString().toLowerCase(Locale.ROOT),
                    material.headStats().tier().miningLevel()));
        }
        all.sort(Comparator.comparingInt(Entry::tier)
                .thenComparing(e -> e.name().getString(), String.CASE_INSENSITIVE_ORDER));
    }

    private void applyFilter() {
        String q = query.trim().toLowerCase(Locale.ROOT);
        filtered.clear();
        for (Entry e : all) {
            if (q.isEmpty() || e.search().contains(q)) filtered.add(e);
        }
        if (selectedIndex() < 0) {
            selected = filtered.isEmpty() ? null : filtered.getFirst().material().id();
            detailScroll = 0;
            rebuildDetail();
        }
        listScroll = clamp(listScroll, 0, maxListScroll());
    }

    // ------------------------------------------------------------------ helpers

    private static Component materialName(MaterialId id) {
        return Component.translatableWithFallback(id.translationKey(), prettify(id.id().getPath()));
    }

    private static String prettify(String path) {
        StringBuilder out = new StringBuilder();
        for (String word : path.split("_")) {
            if (word.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return out.toString();
    }

    private static boolean hasHead(Material material) {
        return material.headStats() != null && !material.headStats().equals(MaterialStats.EMPTY);
    }

    /** Same rule Hephaestus Tools uses for its creative tab: a part slot is usable if the head is, or the slot has its own stats. */
    private static boolean usableFor(Material material, int slot) {
        if (hasHead(material)) return true;
        MaterialStats own = material.getStatsForSlot(slot);
        return own != null && !own.equals(MaterialStats.emptyFor(slot));
    }

    private static ItemStack iconFor(Material material) {
        ToolPartItem part = usableFor(material, 0) ? ModItems.PICK_HEAD.get()
                : usableFor(material, 2) ? ModItems.TOOL_BINDING.get()
                : ModItems.TOOL_HANDLE.get();
        return part.withMaterial(material.id());
    }

    private static List<ItemStack> ingredientItems(Material.MaterialIngredient ingredient) {
        List<ItemStack> out = new ArrayList<>();
        if (ingredient.tag()) {
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, ingredient.id()))) {
                out.add(new ItemStack(holder.value()));
            }
        } else {
            Item item = BuiltInRegistries.ITEM.getValue(ingredient.id());
            if (item != Items.AIR) out.add(new ItemStack(item));
        }
        return out;
    }

    private Entry selectedEntry() {
        int i = selectedIndex();
        return i < 0 ? null : filtered.get(i);
    }

    private int selectedIndex() {
        if (selected == null) return -1;
        for (int i = 0; i < filtered.size(); i++) {
            if (filtered.get(i).material().id().equals(selected)) return i;
        }
        return -1;
    }

    private void select(int index) {
        if (index < 0 || index >= filtered.size()) return;
        selected = filtered.get(index).material().id();
        detailScroll = 0;
        rebuildDetail();
        int visible = Math.max(1, listH / ROW_H);
        if (index < listScroll) listScroll = index;
        else if (index >= listScroll + visible) listScroll = index - visible + 1;
        listScroll = clamp(listScroll, 0, maxListScroll());
    }

    private int maxListScroll() {
        return Math.max(0, filtered.size() - listH / ROW_H);
    }

    private int bodyY() {
        return detailY + HEADER_H;
    }

    private int bodyH() {
        return detailY + detailH - bodyY();
    }

    private int maxDetailScroll() {
        return Math.max(0, detailLines.size() * (font.lineHeight + 1) - bodyH() + 4);
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    // ------------------------------------------------------------------ detail text

    private void rebuildDetail() {
        detailLines.clear();
        Entry entry = selectedEntry();
        if (entry == null || detailW <= 0) return;
        Material material = entry.material();
        MaterialId id = material.id();
        int wrap = detailW - 12;
        int accent = 0xFF000000 | material.color();

        for (int slot = 0; slot < 3; slot++) {
            if (!usableFor(material, slot)) continue;

            add(Component.translatable(ModLang.PARTS[slot])
                    .withStyle(s -> s.withColor(C_HEADING & 0xFFFFFF).withBold(true).withUnderlined(true)), 0, wrap);

            for (Component stat : ToolTooltipBuilder.partStats(id, slot)) add(stat, 4, wrap);

            List<ToolTraits.TraitInstance> traits = ToolTraits.ofPart(id, slot);
            if (!traits.isEmpty()) {
                add(Component.translatable(ModLang.TRAITS).withStyle(ChatFormatting.GRAY), 4, wrap);
                for (ToolTraits.TraitInstance trait : traits) {
                    MutableComponent name = ToolTooltipBuilder.traitName(trait).withStyle(s -> s.withColor(accent & 0xFFFFFF));
                    add(Component.literal("◆ ").withStyle(ChatFormatting.DARK_GRAY).append(name), 8, wrap);
                    String descKey = ToolTraits.descriptionKey(trait.id());
                    if (I18n.exists(descKey)) {
                        add(Component.translatable(descKey).withStyle(ChatFormatting.DARK_GRAY), 16, wrap);
                    }
                }
            }
            detailLines.add(new Line(FormattedCharSequence.EMPTY, 0));
        }
        if (detailLines.isEmpty()) {
            add(Component.translatable(ModLang.NO_PARTS).withStyle(ChatFormatting.GRAY), 0, wrap);
        }
    }

    private void add(Component text, int indent, int wrap) {
        for (FormattedCharSequence line : font.split(text, Math.max(20, wrap - indent))) {
            detailLines.add(new Line(line, indent));
        }
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float tick) {
        super.extractBackground(g, mx, my, tick);
        // Frame
        g.fill(left - 1, top - 1, left + panelW + 1, top + panelH + 1, C_BORDER);
        g.fill(left, top, left + panelW, top + panelH, C_PANEL);
        // List and detail insets
        g.fill(listX - 1, listY - 1, listX + LIST_W + 1, listY + listH + 1, C_BORDER);
        g.fill(listX, listY, listX + LIST_W, listY + listH, C_INSET);
        g.fill(detailX - 1, detailY - 1, detailX + detailW + 1, detailY + detailH + 1, C_BORDER);
        g.fill(detailX, detailY, detailX + detailW, detailY + detailH, C_INSET);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float tick) {
        super.extractRenderState(g, mx, my, tick);

        Component count = Component.translatable(ModLang.COUNT, filtered.size(), all.size());
        g.text(font, title, listX, top + 7, C_TITLE, true);
        g.text(font, count, listX + LIST_W - font.width(count), top + 7, C_MUTED, false);

        renderList(g, mx, my);
        renderDetail(g, mx, my);
    }

    private void renderList(GuiGraphicsExtractor g, int mx, int my) {
        if (all.isEmpty()) {
            for (FormattedCharSequence line : font.split(Component.translatable(ModLang.EMPTY), LIST_W - 8)) {
                g.text(font, line, listX + 4, listY + 4, C_MUTED, false);
                break;
            }
            return;
        }

        g.enableScissor(listX, listY, listX + LIST_W, listY + listH);
        int visible = listH / ROW_H + 1;
        for (int i = 0; i < visible; i++) {
            int index = listScroll + i;
            if (index >= filtered.size()) break;
            Entry e = filtered.get(index);
            int y = listY + i * ROW_H;
            boolean isSelected = e.material().id().equals(selected);
            boolean hovered = mx >= listX && mx < listX + LIST_W - 4 && my >= y && my < y + ROW_H && my < listY + listH;
            if (isSelected) g.fill(listX, y, listX + LIST_W, y + ROW_H, C_ROW_SELECTED);
            else if (hovered) g.fill(listX, y, listX + LIST_W, y + ROW_H, C_ROW_HOVER);

            g.item(e.icon(), listX + 2, y + 1);
            String name = font.plainSubstrByWidth(e.name().getString(), LIST_W - 26);
            g.text(font, name, listX + 21, y + 5, 0xFF000000 | e.material().color(), true);
        }
        g.disableScissor();

        drawScrollbar(g, listX + LIST_W - 3, listY, listH, listScroll, maxListScroll(), filtered.size() * ROW_H);
    }

    private void renderDetail(GuiGraphicsExtractor g, int mx, int my) {
        Entry entry = selectedEntry();
        if (entry == null) {
            Component msg = Component.translatable(all.isEmpty() ? ModLang.EMPTY : ModLang.NO_MATCH);
            g.text(font, msg, detailX + 6, detailY + 6, C_MUTED, false);
            return;
        }
        Material material = entry.material();
        int x = detailX + 6;
        int y = detailY + 5;

        // Header: icon, name, id
        g.item(entry.icon(), x, y);
        g.text(font, entry.name().copy().withStyle(ChatFormatting.BOLD), x + 20, y, 0xFF000000 | material.color(), true);
        g.text(font, material.id().toString(), x + 20, y + 10, C_MUTED, false);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) {
            g.setTooltipForNextFrame(font, entry.icon(), mx, my);
        }

        int iy = y + 22;
        Component label = Component.translatable(ModLang.MADE_FROM);
        g.text(font, label, x, iy + 4, 0xFFAAAAAA, false);
        int ix = x + font.width(label) + 4;
        List<ItemStack> items = ingredientItems(material.ingredient());
        if (items.isEmpty()) {
            Component none = material.ingredient().tag()
                    ? Component.literal("#" + material.ingredient().id())
                    : Component.translatable(ModLang.NONE);
            g.text(font, none, ix, iy + 4, C_MUTED, false);
        } else {
            ItemStack shown = items.get((int) ((System.currentTimeMillis() / 1000) % items.size()));
            g.item(shown, ix, iy);
            Component itemName = material.ingredient().tag()
                    ? Component.literal("#" + material.ingredient().id())
                    : shown.getHoverName();
            String text = font.plainSubstrByWidth(itemName.getString(), detailX + detailW - (ix + 20) - 4);
            g.text(font, text, ix + 20, iy + 4, 0xFFFFFFFF, false);
            if (mx >= ix && mx < ix + 16 && my >= iy && my < iy + 16) {
                g.setTooltipForNextFrame(font, shown, mx, my);
            }
        }
        g.fill(detailX + 4, bodyY() - 3, detailX + detailW - 4, bodyY() - 2, C_BORDER);

        // Scrollable body
        int top = bodyY();
        g.enableScissor(detailX, top, detailX + detailW, top + bodyH());
        int lineH = font.lineHeight + 1;
        int ly = top + 2 - detailScroll;
        for (Line line : detailLines) {
            if (ly + lineH >= top && ly < top + bodyH()) {
                g.text(font, line.text(), x + line.indent(), ly, 0xFFFFFFFF, false);
            }
            ly += lineH;
        }
        g.disableScissor();

        drawScrollbar(g, detailX + detailW - 3, top, bodyH(), detailScroll, maxDetailScroll(),
                detailLines.size() * lineH + 4);
    }

    private void drawScrollbar(GuiGraphicsExtractor g, int x, int y, int h, int scroll, int maxScroll, int contentH) {
        if (maxScroll <= 0 || contentH <= h) return;
        int thumb = Math.max(10, h * h / contentH);
        int ty = y + (int) ((h - thumb) * (scroll / (float) maxScroll));
        g.fill(x, ty, x + 2, ty + thumb, C_SCROLLBAR);
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0 && mx >= listX && mx < listX + LIST_W && my >= listY && my < listY + listH) {
            int index = listScroll + (int) ((my - listY) / ROW_H);
            if (index < filtered.size()) {
                select(index);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int dir = vertical > 0 ? -1 : vertical < 0 ? 1 : 0;
        if (mx >= listX && mx < listX + LIST_W && my >= listY && my < listY + listH) {
            listScroll = clamp(listScroll + dir * 2, 0, maxListScroll());
            return true;
        }
        if (mx >= detailX && mx < detailX + detailW && my >= detailY && my < detailY + detailH) {
            detailScroll = clamp(detailScroll + dir * (font.lineHeight + 1) * 3, 0, maxDetailScroll());
            return true;
        }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_UP) {
            int index = selectedIndex();
            select(index < 0 ? 0 : clamp(index + (key == GLFW.GLFW_KEY_DOWN ? 1 : -1), 0, filtered.size() - 1));
            return true;
        }
        if (key == GLFW.GLFW_KEY_PAGE_DOWN || key == GLFW.GLFW_KEY_PAGE_UP) {
            int step = (bodyH() / 2) * (key == GLFW.GLFW_KEY_PAGE_DOWN ? 1 : -1);
            detailScroll = clamp(detailScroll + step, 0, maxDetailScroll());
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
