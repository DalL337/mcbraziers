package com.dai.mcbraziers.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;

/** Names the game-test classes share. */
public final class ModGameTests {

    /** The game-test mod's id, which is also the namespace its structures are stored under. */
    public static final String NAMESPACE = "mcbraziers_gametest";

    /**
     * The structure every test starts from: an empty 8 x 8 x 8 box of air, as Fabric's game-test API gave the
     * Fabric build's tests. Written by {@code tools/gametest/empty-structure.mjs}.
     */
    public static final String EMPTY = "empty";

    /**
     * The system property by which a game-test run says which game it is: {@code present} for the run in which
     * a stand-in mod registers copper bars and a copper nugget, {@code absent} for the run without them
     * (build.gradle). The tests run in both (ADR-008).
     */
    public static final String COPPER_CONTENT_PROPERTY = "mcbraziers.gametest.copperContent";

    /** Whether this run is the one with copper bars and a copper nugget. A run that does not say fails. */
    public static boolean copperContentIsPresent() {
        String value = System.getProperty(COPPER_CONTENT_PROPERTY);
        if ("present".equals(value)) {
            return true;
        }
        if ("absent".equals(value)) {
            return false;
        }
        throw new IllegalStateException("the game-test run should set -D" + COPPER_CONTENT_PROPERTY + " to present or absent, but it is " + value);
    }

    /** The campfire block entity of the brazier or campfire at {@code pos}. */
    public static CampfireBlockEntity campfire(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos);
    }

    /**
     * Puts {@code food} on the brazier or campfire at {@code pos} the way a player's click does: for as long
     * as the game's own campfire recipe for it says.
     */
    public static void placeFood(GameTestHelper helper, BlockPos pos, ItemStack food) {
        CampfireBlockEntity campfire = campfire(helper, pos);
        int cookingTime = campfire.getCookableRecipe(food).orElseThrow().value().getCookingTime();
        campfire.placeFood(null, food, cookingTime);
    }

    /**
     * Places {@code stack} as {@link GameTestHelper#placeAt} does, with the stack in the player's hand first. On
     * NeoForge the game places the item the player holds, whichever stack the click was made with, so a test
     * player with an empty hand places nothing.
     */
    public static void placeAt(GameTestHelper helper, Player player, ItemStack stack, BlockPos pos, Direction direction) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        helper.placeAt(player, stack, pos, direction);
    }

    private ModGameTests() {
    }
}
