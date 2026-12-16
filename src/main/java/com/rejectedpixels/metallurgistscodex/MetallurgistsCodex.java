package com.rejectedpixels.metallurgistscodex;

import com.rejectedpixels.metallurgistscodex.datagen.ModDataGenerators;
import com.rejectedpixels.metallurgistscodex.item.MaterialsBookItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(MetallurgistsCodex.MOD_ID)
public class MetallurgistsCodex {

    public static final String MOD_ID = "metallurgists_codex";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<MaterialsBookItem> MATERIALS_BOOK = ITEMS.register("materials_book",
            key -> new MaterialsBookItem(new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, key))
                    .stacksTo(1)));

    /** Hephaestus Tools' own creative tab. */
    private static final ResourceKey<CreativeModeTab> HEPHAESTUS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("hephaestus_tools", "tools"));

    public MetallurgistsCodex(IEventBus modBus) {
        ITEMS.register(modBus);
        ModDataGenerators.register(modBus);
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, MetallurgistsCodex::addToTabs);
    }

    private static void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(HEPHAESTUS_TAB) || event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(MATERIALS_BOOK.get());
        }
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
