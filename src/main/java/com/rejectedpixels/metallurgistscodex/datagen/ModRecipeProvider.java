package com.rejectedpixels.metallurgistscodex.datagen;

import com.rejectedpixels.metallurgistscodex.MetallurgistsCodex;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.List;

public class ModRecipeProvider extends JsonProvider {

    public ModRecipeProvider(PackOutput output) {
        super(output, MetallurgistsCodex.MOD_ID, "Metallurgist's Codex - Recipes");
    }

    @Override
    protected void gather() {
        String book = MetallurgistsCodex.MATERIALS_BOOK.getId().getPath();
        data("recipe", book, DataJson.shapeless(
                List.of("minecraft:book", "#" + ref(ModItemTagProvider.TOOL_PARTS)),
                DataJson.item(ref(book), 1)));
    }
}
