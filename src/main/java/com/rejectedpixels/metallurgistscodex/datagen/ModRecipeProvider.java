package com.rejectedpixels.metallurgistscodex.datagen;

import com.rejectedpixels.metallurgistscodex.MetallurgistsCodex;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;

import java.util.List;

public class ModRecipeProvider extends JsonProvider {

    public ModRecipeProvider(PackOutput output) {
        super(output, MetallurgistsCodex.MOD_ID, "Metallurgist's Codex - Recipes");
    }

    @Override
    protected void gather() {
        String book = MetallurgistsCodex.MATERIALS_BOOK.getId().getPath();
        data("recipe", book, DataJson.shapeless(
                List.of(BuiltInRegistries.ITEM.getKey(Items.BOOK).toString(), "#" + ref(ModItemTagProvider.TOOL_PARTS)),
                DataJson.item(ref(book), 1)));
    }
}
