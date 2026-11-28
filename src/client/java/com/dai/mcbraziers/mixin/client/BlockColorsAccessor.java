package com.dai.mcbraziers.mixin.client;

import java.util.Set;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * Opens the game's list of properties that change how a block is drawn without changing its model. The game
 * keeps that list for its own blocks (redstone wire's power, a stem's age) and offers no way to add to it.
 * The braziers need it because all of a brazier's states share one model (SharedMultipartLoader).
 */
@Mixin(BlockColors.class)
public interface BlockColorsAccessor {

    @Invoker("addColoringStates")
    void mcbraziers$addColoringStates(Set<Property<?>> properties, Block... blocks);
}
