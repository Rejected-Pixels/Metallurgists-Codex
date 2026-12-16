package com.rejectedpixels.metallurgistscodex.client;

import net.minecraft.client.Minecraft;

public final class ClientHooks {

    private ClientHooks() {}

    public static void openMaterialsBook() {
        Minecraft.getInstance().setScreen(new MaterialsBookScreen());
    }
}
