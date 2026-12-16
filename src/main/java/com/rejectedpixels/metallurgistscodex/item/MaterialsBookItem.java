package com.rejectedpixels.metallurgistscodex.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class MaterialsBookItem extends Item {

    public MaterialsBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            com.rejectedpixels.metallurgistscodex.client.ClientHooks.openMaterialsBook();
        }
        return InteractionResult.SUCCESS;
    }
}
