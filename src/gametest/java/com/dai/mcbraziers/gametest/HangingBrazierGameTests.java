package com.dai.mcbraziers.gametest;

import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierPlacement;
import com.dai.mcbraziers.block.BrazierTier;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.block.ModBlocks;
import com.dai.mcbraziers.block.WeatheringCopperBrazierBlock;
import com.dai.mcbraziers.item.BrazierItem;
import com.dai.mcbraziers.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The hanging brazier as a block of its own ({@code docs/adrs/012-block-state-diet.md}, decision 2). It is the
 * same brazier as before: the PRD's rules for hanging braziers are the expected values here, and the item, the
 * drops and the name are the brazier's own. Tests of what a hanging brazier does that predate the split
 * (cooking, shape, food layout) stay in their classes and build this block.
 */
@GameTestHolder(ModGameTests.NAMESPACE)
@PrefixGameTestTemplate(false)
public class HangingBrazierGameTests {

    private static final BrazierVariant IRON = new BrazierVariant(BrazierTier.IRON, "");

    /** The chains tag vanilla has from Minecraft 1.21.9 on. On 1.21.1 it exists only where a mod's data defines it. */
    private static final TagKey<Block> MINECRAFT_CHAINS = TagKey.create(Registries.BLOCK, ResourceLocation.withDefaultNamespace("chains"));

    private static Block hanging(BrazierTier tier, String prefix) {
        return ModBlocks.HANGING_BRAZIERS.get(new BrazierVariant(tier, prefix)).get();
    }

    private static Block hangingCopper(String agingPrefix) {
        return hanging(BrazierTier.COPPER, agingPrefix);
    }

    /** A block's blast resistance, asked the way the game asks on NeoForge: of the state, at a position. */
    private static float blastResistance(GameTestHelper helper, Block block, BlockPos at) {
        return block.defaultBlockState().getExplosionResistance(helper.getLevel(), at, null);
    }

    private static Player holding(GameTestHelper helper, Item item) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        return player;
    }

    /** A hanging brazier under a stone block, which holds it. */
    private static void hang(GameTestHelper helper, BlockPos pos, BlockState state) {
        helper.setBlock(pos.above(), Blocks.STONE);
        helper.setBlock(pos, state);
    }

    private static boolean hasBeef(GameTestHelper helper, BlockPos pos) {
        return ModGameTests.campfire(helper, pos).getItems().stream().anyMatch(stack -> stack.is(Items.BEEF));
    }

    private static void addBeef(GameTestHelper helper, BlockPos pos) {
        ModGameTests.placeFood(helper, pos, new ItemStack(Items.BEEF));
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void theItemHangsItsBrazierUnderACeilingOrAChain(GameTestHelper helper) {
        // PRD Placement: braziers hang from chains and ceilings; a hanging brazier's grate is always closed
        BlockPos ceiling = new BlockPos(1, 3, 1);
        BlockPos chain = new BlockPos(4, 3, 1);
        helper.setBlock(ceiling, Blocks.STONE);
        helper.setBlock(chain.above(), Blocks.STONE);
        helper.setBlock(chain, Blocks.CHAIN);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        for (BlockPos support : List.of(ceiling, chain)) {
            ModGameTests.placeAt(helper, player, new ItemStack(ModItems.brazierItem(IRON, BrazierFire.SOUL)), support, Direction.DOWN);
            BlockPos pos = support.below();
            BlockState placed = helper.getBlockState(pos);
            helper.assertTrue(placed.getBlock() == hanging(BrazierTier.IRON, ""), "under " + helper.getBlockState(support).getBlock()
                    + " the item should place the hanging iron brazier, got " + placed);
            helper.assertTrue(placed.getValue(BrazierBlock.FIRE) == BrazierFire.SOUL, "a hung brazier keeps its item's fire, got " + placed);
            helper.assertTrue(BrazierBlock.placementOf(placed) == BrazierPlacement.CEILING, "it should be hanging, got " + placed);
            helper.assertTrue(BrazierBlock.isClosed(placed), "a hanging brazier's grate is closed");
        }
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void aHangingBrazierHoldsUnderABlockInEitherChainsTag(GameTestHelper helper) {
        // ADR-008, decision 5: a hanging brazier hangs from a block in c:chains or in minecraft:chains.
        // Vanilla's chain is in c:chains only. The end rod stands in for another mod's copper chain: the test
        // mod's data puts it in minecraft:chains (src/gametest/resources/data/minecraft/tags/block/chains.json).
        // Neither has an underside a block can hang from, so only the tags can be holding the brazier.
        BlockState chain = Blocks.CHAIN.defaultBlockState();
        BlockState chainTurned = chain.setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        BlockState standIn = Blocks.END_ROD.defaultBlockState();
        BlockState standInTurned = standIn.setValue(BlockStateProperties.FACING, Direction.DOWN);
        helper.assertTrue(chain.is(Tags.Blocks.CHAINS) && !chain.is(MINECRAFT_CHAINS), "vanilla's chain should be in c:chains only");
        helper.assertTrue(standIn.is(MINECRAFT_CHAINS) && !standIn.is(Tags.Blocks.CHAINS), "the end rod should be in minecraft:chains only");

        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        List<List<BlockState>> supports = List.of(List.of(chain, chainTurned), List.of(standIn, standInTurned));
        for (int i = 0; i < supports.size(); i++) {
            BlockPos above = new BlockPos(1 + 3 * i, 3, 1);
            BlockPos pos = above.below();
            BlockState support = supports.get(i).get(0);
            helper.setBlock(above, support);
            helper.assertFalse(support.isFaceSturdy(helper.getLevel(), helper.absolutePos(above), Direction.DOWN),
                    support.getBlock() + " should have no underside to hang from");

            ModGameTests.placeAt(helper, player, new ItemStack(ModItems.brazierItem(IRON, BrazierFire.NORMAL)), above, Direction.DOWN);
            helper.assertTrue(helper.getBlockState(pos).getBlock() == hanging(BrazierTier.IRON, ""),
                    "the item should hang a brazier under " + support.getBlock() + ", got " + helper.getBlockState(pos));

            // the block above changes to another state of itself: the brazier is asked again and is still held
            helper.setBlock(above, supports.get(i).get(1));
            helper.assertTrue(helper.getBlockState(pos).getBlock() == hanging(BrazierTier.IRON, ""),
                    "the brazier should still hang under " + support.getBlock() + ", got " + helper.getBlockState(pos));
        }
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void aHangingBrazierFallsUnderABlockInNeitherChainsTag(GameTestHelper helper) {
        // ADR-008, decision 5, the other way round. An oak fence is in neither tag and has no underside to hang
        // from, so a brazier whose chain becomes a fence falls.
        BlockPos above = new BlockPos(1, 3, 1);
        BlockPos pos = above.below();
        BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        helper.assertTrue(!fence.is(Tags.Blocks.CHAINS) && !fence.is(MINECRAFT_CHAINS), "an oak fence should be in neither chains tag");

        helper.setBlock(above, Blocks.CHAIN);
        helper.setBlock(pos, hanging(BrazierTier.IRON, "").defaultBlockState());
        helper.assertBlockPresent(hanging(BrazierTier.IRON, ""), pos);

        helper.setBlock(above, fence);
        helper.assertFalse(fence.isFaceSturdy(helper.getLevel(), helper.absolutePos(above), Direction.DOWN),
                "an oak fence should have no underside to hang from");
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void aHangingBrazierFallsWhenItsSupportGoes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        hang(helper, pos, hanging(BrazierTier.IRON, "").defaultBlockState());
        helper.setBlock(pos.above(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void aHangingBrazierIsItsBraziersItem(GameTestHelper helper) {
        // Build plan, slice 2: pick-block and drops give the same item the brazier always gave
        BlockPos pos = new BlockPos(1, 2, 1);
        Block block = hanging(BrazierTier.IRON, "");
        BlockState state = block.defaultBlockState().setValue(BrazierBlock.FIRE, BrazierFire.SOUL);
        hang(helper, pos, state);
        Item soulIron = ModItems.brazierItem(IRON, BrazierFire.SOUL);

        List<ItemStack> drops = Block.getDrops(state, helper.getLevel(), helper.absolutePos(pos), null, null, new ItemStack(Items.STONE_PICKAXE));
        helper.assertTrue(drops.size() == 1 && drops.getFirst().is(soulIron), "expected one soul iron brazier, got " + drops);
        // pick-block the way the game asks for it on NeoForge: with the hit and the player
        BlockPos absolute = helper.absolutePos(pos);
        ItemStack picked = state.getCloneItemStack(new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false),
                helper.getLevel(), absolute, helper.makeMockPlayer(GameType.CREATIVE));
        helper.assertTrue(picked.is(soulIron), "pick-block should give the soul iron brazier, got " + picked);
        helper.assertTrue(block.asItem() instanceof BrazierItem item && item.getBlock() == ModBlocks.BRAZIERS.get(IRON).get(),
                "the hanging block's item should be the iron brazier's, got " + block.asItem());
        helper.assertTrue(block.getName().equals(ModBlocks.BRAZIERS.get(IRON).get().getName()),
                "the hanging block should carry the iron brazier's name, got " + block.getName());
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void hangingBraziersMineAndResistLikeTheirTier(GameTestHelper helper) {
        // PRD Tiers: copper with any pickaxe, wood included; every other tier needs stone or better; bare hands
        // drop nothing. Obsidian, crying obsidian and netherite survive explosions like obsidian.
        List<String> wrong = new ArrayList<>();
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        Item[] tools = {Items.AIR, Items.WOODEN_PICKAXE, Items.STONE_PICKAXE};
        boolean[] anyPickaxe = {false, true, true};
        boolean[] stoneOrBetter = {false, false, true};
        ModBlocks.HANGING_BRAZIERS.forEach((variant, holder) -> {
            Block block = holder.get();
            boolean[] expected = variant.tier() == BrazierTier.COPPER ? anyPickaxe : stoneOrBetter;
            for (int i = 0; i < tools.length; i++) {
                boolean drops = holding(helper, tools[i]).hasCorrectToolForDrops(block.defaultBlockState(), helper.getLevel(), origin);
                if (drops != expected[i]) {
                    wrong.add(variant.hangingBlockId() + " with " + tools[i] + ": drops=" + drops);
                }
            }
            boolean likeObsidian = blastResistance(helper, block, origin) == blastResistance(helper, Blocks.OBSIDIAN, origin);
            boolean explosionProof = variant.tier() == BrazierTier.OBSIDIAN || variant.tier() == BrazierTier.NETHERITE;
            if (likeObsidian != explosionProof) {
                wrong.add(variant.hangingBlockId() + " blast resistance " + blastResistance(helper, block, origin));
            }
            if (!block.defaultBlockState().is(BlockTags.CAMPFIRES)) {
                wrong.add(variant.hangingBlockId() + " is not in the campfires tag");
            }
        });
        helper.assertTrue(wrong.isEmpty(), "hanging braziers differ from the PRD: " + wrong);
        helper.assertTrue(ModBlocks.HANGING_BRAZIERS.size() == 14, "expected 14 hanging braziers, found " + ModBlocks.HANGING_BRAZIERS.size());
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void aHangingBrazierLightsAndIsPutOutLikeAnyOther(GameTestHelper helper) {
        // PRD Lighting and Putting Out: flint and steel lights it; sneak + empty hand turns it off
        BlockPos pos = new BlockPos(1, 2, 1);
        hang(helper, pos, hanging(BrazierTier.IRON, "").defaultBlockState().setValue(CampfireBlock.LIT, false));
        helper.useBlock(pos, holding(helper, Items.FLINT_AND_STEEL));
        helper.assertBlockProperty(pos, CampfireBlock.LIT, true);
        Player sneaking = holding(helper, Items.AIR);
        sneaking.setShiftKeyDown(true);
        helper.useBlock(pos, sneaking);
        helper.assertBlockProperty(pos, CampfireBlock.LIT, false);
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void aHangingCopperBrazierAgesKeepingItsFireAndFood(GameTestHelper helper) {
        // Behaviors plan, decision 5: the food keeps cooking through aging. PRD Variants: aging is cosmetic.
        BlockPos pos = new BlockPos(1, 2, 1);
        hang(helper, pos, hangingCopper("").defaultBlockState()
                .setValue(BrazierBlock.FIRE, BrazierFire.SOUL).setValue(CampfireBlock.LIT, true));
        addBeef(helper, pos);

        // Vanilla's own aging roll, repeated with a fixed seed until it ages
        RandomSource random = RandomSource.create(42);
        BlockPos absolute = helper.absolutePos(pos);
        for (int roll = 0; roll < 100_000 && helper.getBlockState(pos).getBlock() == hangingCopper(""); roll++) {
            ((WeatheringCopperBrazierBlock) hangingCopper("")).changeOverTime(helper.getBlockState(pos), helper.getLevel(), absolute, random);
        }

        BlockState after = helper.getBlockState(pos);
        helper.assertTrue(after.getBlock() == hangingCopper("exposed_"),
                "the hanging copper brazier should have aged into the hanging exposed one, got " + after.getBlock());
        helper.assertTrue(after.getValue(BrazierBlock.FIRE) == BrazierFire.SOUL, "fire type should carry over");
        helper.assertTrue(after.getValue(CampfireBlock.LIT), "lit should carry over");
        helper.assertTrue(hasBeef(helper, pos), "the food should keep cooking through aging (decision 5)");
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void honeycombAndAxesWorkOnAHangingCopperBrazierAndKeepItsFood(GameTestHelper helper) {
        // PRD Variants: honeycomb waxes, an axe takes wax off and scrapes a stage back; the brazier stays hanging
        BlockPos unwaxed = new BlockPos(1, 2, 1);
        BlockPos waxedExposed = new BlockPos(3, 2, 1);
        BlockPos exposed = new BlockPos(5, 2, 1);
        hang(helper, unwaxed, hangingCopper("").defaultBlockState().setValue(BrazierBlock.FIRE, BrazierFire.COPPER));
        hang(helper, waxedExposed, hangingCopper("waxed_exposed_").defaultBlockState());
        hang(helper, exposed, hangingCopper("exposed_").defaultBlockState());
        for (BlockPos pos : List.of(unwaxed, waxedExposed, exposed)) {
            addBeef(helper, pos);
        }

        helper.useBlock(unwaxed, holding(helper, Items.HONEYCOMB));
        helper.useBlock(waxedExposed, holding(helper, Items.IRON_AXE));
        helper.useBlock(exposed, holding(helper, Items.IRON_AXE));

        helper.assertTrue(helper.getBlockState(unwaxed).getBlock() == hangingCopper("waxed_"),
                "honeycomb should wax the hanging copper brazier, got " + helper.getBlockState(unwaxed).getBlock());
        helper.assertTrue(helper.getBlockState(unwaxed).getValue(BrazierBlock.FIRE) == BrazierFire.COPPER, "waxing keeps the fire type");
        helper.assertTrue(helper.getBlockState(waxedExposed).getBlock() == hangingCopper("exposed_"),
                "an axe should take the wax off, got " + helper.getBlockState(waxedExposed).getBlock());
        helper.assertTrue(helper.getBlockState(exposed).getBlock() == hangingCopper(""),
                "an axe should scrape exposed back to unaffected, got " + helper.getBlockState(exposed).getBlock());
        for (BlockPos pos : List.of(unwaxed, waxedExposed, exposed)) {
            helper.assertTrue(hasBeef(helper, pos), "the food should stay on the brazier at " + pos);
        }
        helper.succeed();
    }
}
