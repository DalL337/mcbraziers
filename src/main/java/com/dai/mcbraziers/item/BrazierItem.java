package com.dai.mcbraziers.item;

import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.ModBlocks;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** A brazier item for one fire type: it places its block with that fire. */
public class BrazierItem extends BlockItem {

    private final BrazierFire fire;

    public BrazierItem(Block block, BrazierFire fire, Item.Properties properties) {
        super(block, properties);
        this.fire = fire;
    }

    public BrazierFire fire() {
        return this.fire;
    }

    /** The brazier's hanging block is this item too, as vanilla's wall torch is the torch item. */
    @Override
    public void registerBlocks(Map<Block, Item> map, Item item) {
        super.registerBlocks(map, item);
        map.put(ModBlocks.hanging(this.getBlock()), item);
    }

    /** A click on a wall brazier's front grows its run from the nearer end (or nowhere, if that spot is taken). */
    @Override
    public @Nullable BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        return BrazierBlock.alongRun(context);
    }

    @Override
    protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        return state == null ? null : state.setValue(BrazierBlock.FIRE, this.fire);
    }
}
