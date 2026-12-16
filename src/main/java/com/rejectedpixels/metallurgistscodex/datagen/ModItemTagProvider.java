package com.rejectedpixels.metallurgistscodex.datagen;

import com.rejectedpixels.metallurgistscodex.MetallurgistsCodex;
import com.titammods.hephaestus_tools.registry.ModItems;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

public class ModItemTagProvider extends JsonProvider {

    public static final String TOOL_PARTS = "tool_parts";

    /** Hephaestus Tools' always-registered part items (compat parts such as Neo Vitae's are left out on purpose). */
    private static final List<DeferredItem<? extends Item>> PARTS = List.of(
            ModItems.PICK_HEAD, ModItems.HAMMER_HEAD, ModItems.SMALL_AXE_HEAD, ModItems.ADZE_HEAD,
            ModItems.LARGE_PLATE, ModItems.BROAD_AXE_HEAD, ModItems.SMALL_BLADE, ModItems.LARGE_BLADE,
            ModItems.TOOL_HANDLE, ModItems.TOUGH_HANDLE, ModItems.TOOL_BINDING, ModItems.TOUGH_BINDING,
            ModItems.MACE_HEAD, ModItems.SPEAR_HEAD, ModItems.BOW_LIMB, ModItems.BOWSTRING);

    public ModItemTagProvider(PackOutput output) {
        super(output, MetallurgistsCodex.MOD_ID, "Metallurgist's Codex - Item Tags");
    }

    @Override
    protected void gather() {
        data("tags/item", TOOL_PARTS, DataJson.tag(PARTS.stream().map(p -> p.getId().toString()).toList()));
    }
}
