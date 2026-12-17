package com.rejectedpixels.metallurgistscodex.item;

import com.rejectedpixels.metallurgistscodex.client.ClientHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public class MaterialsBookItem extends Item {

    public MaterialsBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            ClientHooks.openMaterialsBook();
        }
        return InteractionResult.SUCCESS;
    }
}
