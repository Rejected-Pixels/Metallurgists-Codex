package com.rejectedpixels.metallurgistscodex.datagen;

import com.rejectedpixels.metallurgistscodex.MetallurgistsCodex;
import com.rejectedpixels.metallurgistscodex.ModLang;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {

    public ModLanguageProvider(PackOutput output) {
        super(output, MetallurgistsCodex.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        addItem(MetallurgistsCodex.MATERIALS_BOOK, "Metallurgist's Codex");

        add(ModLang.TITLE, "Materials");
        add(ModLang.SEARCH, "Search name, id or trait...");
        add(ModLang.COUNT, "%s/%s");
        add(ModLang.EMPTY, "No materials loaded.");
        add(ModLang.NO_MATCH, "No materials match your search.");
        add(ModLang.MADE_FROM, "Made from:");
        add(ModLang.NONE, "Nothing");
        add(ModLang.TRAITS, "Traits:");
        add(ModLang.NO_PARTS, "This material has no tool part stats.");
        add(ModLang.PARTS[0], "Head");
        add(ModLang.PARTS[1], "Handle");
        add(ModLang.PARTS[2], "Binding");
    }
}
