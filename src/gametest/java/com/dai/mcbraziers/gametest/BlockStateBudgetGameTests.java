package com.dai.mcbraziers.gametest;

import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierMount;
import com.dai.mcbraziers.block.BrazierTier;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.block.ModBlocks;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * The brazier blocks' state count and saved form ({@code docs/adrs/012-block-state-diet.md}). The game builds
 * a block state for every combination of a block's properties, so one more property doubles the count. The
 * numbers here are the ADR's: change the ADR first, then the test.
 */
@GameTestHolder(ModGameTests.NAMESPACE)
@PrefixGameTestTemplate(false)
public class BlockStateBudgetGameTests {

    /** ADR-012, decision 2: the campfire's 32 states x 4 fire types x 3 placements (floor, floor closed, wall) x 16 joins. */
    private static final int STATES_PER_BRAZIER = 6_144;
    /** ADR-012, decision 2: the campfire's 32 states x 4 fire types. */
    private static final int STATES_PER_HANGING_BRAZIER = 128;
    /** PRD: 8 copper aging and wax states, then iron, diamond, obsidian, crying obsidian, prismarine, netherite. */
    private static final int BRAZIERS = 14;

    @GameTest(template = ModGameTests.EMPTY)
    public void eachBrazierBlockKeepsToItsStateCount(GameTestHelper helper) {
        List<String> problems = new ArrayList<>();
        countStates(ModBlocks.BRAZIERS, STATES_PER_BRAZIER, problems);
        countStates(ModBlocks.HANGING_BRAZIERS, STATES_PER_HANGING_BRAZIER, problems);
        helper.assertTrue(problems.isEmpty(), "ADR-012 gives each brazier " + STATES_PER_BRAZIER + " block states and each hanging one "
                + STATES_PER_HANGING_BRAZIER + ", but " + String.join(", ", problems));
        helper.assertTrue(ModBlocks.BRAZIERS.size() == BRAZIERS && ModBlocks.HANGING_BRAZIERS.size() == BRAZIERS,
                "expected " + BRAZIERS + " braziers with a hanging block each, found " + ModBlocks.BRAZIERS.size() + " and "
                        + ModBlocks.HANGING_BRAZIERS.size());
        helper.succeed();
    }

    private static void countStates(Map<BrazierVariant, DeferredBlock<BrazierBlock>> blocks, int expected, List<String> problems) {
        blocks.forEach((variant, block) -> {
            int states = block.get().getStateDefinition().getPossibleStates().size();
            if (states != expected) {
                problems.add(block.get() + " has " + states);
            }
        });
    }

    /**
     * ADR-012, decision 5: worlds saved before the cut stored the grate as its own {@code closed} property and
     * a hanging brazier as {@code placement=ceiling} of the one block. The game ignores a saved property the
     * block no longer has and falls back to the default for a value it no longer has. So a wall brazier reads
     * back as it was, a closed floor brazier reads back open, and a hanging brazier reads back as an open
     * floor brazier, keeping its fire and lit state.
     */
    @GameTest(template = ModGameTests.EMPTY)
    public void statesSavedBeforeTheCutReadBackAsTheAdrSays(GameTestHelper helper) {
        BlockState lit = ModBlocks.BRAZIERS.get(new BrazierVariant(BrazierTier.IRON, "")).get().defaultBlockState()
                .setValue(BrazierBlock.FIRE, BrazierFire.SOUL).setValue(CampfireBlock.LIT, true);

        BlockState wall = lit.setValue(BrazierBlock.MOUNT, BrazierMount.WALL).setValue(CampfireBlock.FACING, Direction.SOUTH);
        assertReadsBack(helper, wall, "wall", "true", wall, "a wall brazier");
        BlockState open = lit.setValue(BrazierBlock.MOUNT, BrazierMount.FLOOR);
        assertReadsBack(helper, open, "floor", "false", open, "an open floor brazier");
        assertReadsBack(helper, open, "floor", "true", open, "a closed floor brazier, which loads open");
        assertReadsBack(helper, open, "ceiling", "true", open, "a hanging brazier, which loads as an open floor brazier");
        helper.succeed();
    }

    /** Saves {@code state}, rewrites its placement and grate the way the old two properties stored them, and reads it back. */
    private static void assertReadsBack(GameTestHelper helper, BlockState state, String oldPlacement, String oldClosed,
            BlockState expected, String what) {
        JsonElement saved = BlockState.CODEC.encodeStart(JsonOps.INSTANCE, state).getOrThrow();
        JsonObject properties = savedProperties(saved);
        properties.addProperty("placement", oldPlacement);
        properties.addProperty("closed", oldClosed);
        BlockState loaded = BlockState.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
        helper.assertTrue(loaded == expected, what + " saved as " + saved + " read back as " + loaded + ", expected " + expected);
    }

    /** The part of a saved block state that holds its properties. */
    private static JsonObject savedProperties(JsonElement saved) {
        for (JsonElement member : saved.getAsJsonObject().asMap().values()) {
            if (member.isJsonObject() && member.getAsJsonObject().has("placement")) {
                return member.getAsJsonObject();
            }
        }
        throw new IllegalStateException("a saved brazier should store its placement: " + saved);
    }
}
