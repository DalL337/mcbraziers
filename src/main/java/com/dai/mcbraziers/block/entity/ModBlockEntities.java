package com.dai.mcbraziers.block.entity;

import com.dai.mcbraziers.block.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

public class ModBlockEntities {

    /**
     * Braziers, in both of their blocks, and the mod's campfires use the vanilla campfire block entity, which
     * gives them campfire cooking, the items-on-top renderer, and cooking smoke. The campfire block entity type
     * only accepts campfires by default, so each of these blocks is added as a valid block when NeoForge asks.
     */
    public static void addCampfireBlocks(BlockEntityTypeAddBlocksEvent event) {
        for (Block brazier : ModBlocks.allBraziers()) {
            event.modify(BlockEntityType.CAMPFIRE, brazier);
        }
        event.modify(BlockEntityType.CAMPFIRE, ModBlocks.COPPER_CAMPFIRE.get(), ModBlocks.AMETHYST_CAMPFIRE.get());
    }
}
