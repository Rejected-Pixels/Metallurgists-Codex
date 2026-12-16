package com.rejectedpixels.metallurgistscodex.datagen;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGenerators {

    private ModDataGenerators() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ModDataGenerators::onClientData);
        modBus.addListener(ModDataGenerators::onServerData);
    }

    private static void onClientData(GatherDataEvent.Client event) {
        event.createProvider(ModItemModelProvider::new);
        event.createProvider(ModLanguageProvider::new);
    }

    private static void onServerData(GatherDataEvent.Server event) {
        event.createProvider(ModItemTagProvider::new);
        event.createProvider(ModRecipeProvider::new);
    }
}
