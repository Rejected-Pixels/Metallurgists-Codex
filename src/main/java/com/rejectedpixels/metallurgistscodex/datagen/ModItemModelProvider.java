package com.rejectedpixels.metallurgistscodex.datagen;

import com.rejectedpixels.metallurgistscodex.MetallurgistsCodex;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.Map;

public class ModItemModelProvider extends JsonProvider {

    public ModItemModelProvider(PackOutput output) {
        super(output, MetallurgistsCodex.MOD_ID, "Metallurgist's Codex - Item Models");
    }

    @Override
    protected void gather() {
        generated(MetallurgistsCodex.MATERIALS_BOOK.getId().getPath());
    }

    /** A flat item: models/item/{name}.json using textures/item/{name}.png, plus its items/{name}.json definition. */
    private void generated(String name) {
        assets("models/item", name, DataJson.model("minecraft:item/generated", Map.of("layer0", ref("item/" + name))));
        assets("items", name, DataJson.clientModel(ref("item/" + name)));
    }
}
