package com.dai.mcbraziers.gametest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-world half of the recipe contract ({@code docs/plans/recipes/brief-recipe-contract.md}, with its amendment
 * of 2026-11-28 for this branch): the server loads the recipes the contract gives this game, and sample grids
 * craft the expected item. The file-level rules are checked by {@code RecipeContractTest}.
 *
 * <p>Minecraft 1.21.1 has no copper bars and no copper nugget, so which copper recipes exist depends on the game
 * (ADR-008). These tests run in both: {@code runGameTestServer} is a game where no mod supplies them, and
 * {@code runGameTestServerWithCopper} one where a stand-in mod registers them under vanilla's ids. Each run says
 * which it is ({@link ModGameTests#copperContentIsPresent}), and the tests check that the game agrees before
 * they check anything else.
 */
@GameTestHolder(ModGameTests.NAMESPACE)
@PrefixGameTestTemplate(false)
public class RecipeGameTests {

    /** Contract R2, amendment: with all eight copper bars and a copper nugget, the Fabric build's 79 recipes. */
    private static final int RECIPES_WITH_COPPER_CONTENT = 79;
    /** Contract R2, amendment: with neither, the 46 unconditional recipes, 4 ingot braziers and the ingot campfire. */
    private static final int RECIPES_WITHOUT_COPPER_CONTENT = 51;

    /** Contract R5: vanilla copper's 8 aging and wax states, as prefixes of the bars and of the brazier. */
    private static final List<String> COPPER_STATES = List.of(
            "", "exposed_", "weathered_", "oxidized_", "waxed_", "waxed_exposed_", "waxed_weathered_", "waxed_oxidized_");
    /** Contract R4: fire prefix in item ids, and the campfire that gives that fire. */
    private static final Map<String, String> FIRES = fires();

    private static Map<String, String> fires() {
        Map<String, String> fires = new LinkedHashMap<>();
        fires.put("", "minecraft:campfire");
        fires.put("soul_", "minecraft:soul_campfire");
        fires.put("copper_fire_", "mcbraziers:copper_campfire");
        fires.put("amethyst_fire_", "mcbraziers:amethyst_campfire");
        return fires;
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void theServerLoadsTheRecipesOfThisGame(GameTestHelper helper) {
        boolean copperContent = copperContent(helper);
        int expected = copperContent ? RECIPES_WITH_COPPER_CONTENT : RECIPES_WITHOUT_COPPER_CONTENT;
        long loaded = helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.id().getNamespace().equals("mcbraziers"))
                .count();
        helper.assertTrue(loaded == expected, "in a game " + (copperContent ? "with" : "without") + " copper bars and a copper nugget, expected "
                + expected + " mcbraziers recipes; the server loaded " + loaded);
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void sampleGridsCraftTheContractItem(GameTestHelper helper) {
        // The recipes that are the same in every game.
        // R3-R5: 8 bars around a campfire; bars set tier, campfire sets fire
        assertCrafts(helper, surround("minecraft:iron_bars", "minecraft:campfire"), "mcbraziers:iron_brazier");
        assertCrafts(helper, surround("mcbraziers:diamond_bars", "minecraft:soul_campfire"), "mcbraziers:soul_diamond_brazier");
        assertCrafts(helper, surround("mcbraziers:crying_obsidian_bars", "mcbraziers:amethyst_campfire"),
                "mcbraziers:crying_amethyst_fire_obsidian_brazier");
        // R6: 8 bars around 1 material make 8 bars
        assertCrafts(helper, surround("mcbraziers:diamond_bars", "minecraft:netherite_ingot"), 8, "mcbraziers:netherite_bars");
        assertCrafts(helper, surround("minecraft:iron_bars", "minecraft:crying_obsidian"), 8, "mcbraziers:crying_obsidian_bars");
        // R7 amendment of 2026-10-18: an amethyst shard in place of the coal
        assertCrafts(helper, campfireGrid("minecraft:amethyst_shard", "minecraft:birch_log"), "mcbraziers:amethyst_campfire");
        // R8: waxing
        assertCrafts(helper, CraftingInput.of(2, 1, List.of(stack("mcbraziers:exposed_soul_copper_brazier"), stack("minecraft:honeycomb"))),
                "mcbraziers:waxed_exposed_soul_copper_brazier");
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void copperBraziersAreCraftedFromBarsWhereBarsExistAndFromIngotsWhereNot(GameTestHelper helper) {
        // ADR-008, decisions 1 and 2; contract R5 and R5a
        MinecraftServer server = helper.getLevel().getServer();
        if (copperContent(helper)) {
            // every copper brazier from 8 bars of its own aging and wax state, in each fire: 32 grids
            for (String state : COPPER_STATES) {
                FIRES.forEach((fire, campfire) -> assertCrafts(helper, surround("minecraft:" + state + "copper_bars", campfire),
                        "mcbraziers:" + state + fire + "copper_brazier"));
            }
            // and the ingot recipes are not in this game
            FIRES.forEach((fire, campfire) -> {
                assertCraftsNothing(helper, surround("minecraft:copper_ingot", campfire), "8 copper ingots around " + campfire);
                assertNoRecipe(helper, server, fire + "copper_brazier_from_copper_ingots");
            });
        } else {
            // 8 copper ingots make the plain copper brazier of each fire
            FIRES.forEach((fire, campfire) -> assertCrafts(helper, surround("minecraft:copper_ingot", campfire),
                    "mcbraziers:" + fire + "copper_brazier"));
            // and none of the 32 bars recipes is in this game
            for (String state : COPPER_STATES) {
                for (String fire : FIRES.keySet()) {
                    assertNoRecipe(helper, server, state + fire + "copper_brazier");
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void theCopperCampfireTakesANuggetWhereOneExistsAndAnIngotWhereNot(GameTestHelper helper) {
        // ADR-008, decision 3; contract R7 as amended: the vanilla campfire recipe with a copper nugget in place
        // of the coal, or with a copper ingot in a game that has no copper nugget
        MinecraftServer server = helper.getLevel().getServer();
        if (copperContent(helper)) {
            assertCrafts(helper, campfireGrid("minecraft:copper_nugget", "minecraft:oak_log"), "mcbraziers:copper_campfire");
            assertCraftsNothing(helper, campfireGrid("minecraft:copper_ingot", "minecraft:oak_log"), "a campfire grid with a copper ingot");
            assertNoRecipe(helper, server, "copper_campfire_from_copper_ingot");
        } else {
            assertCrafts(helper, campfireGrid("minecraft:copper_ingot", "minecraft:oak_log"), "mcbraziers:copper_campfire");
            assertNoRecipe(helper, server, "copper_campfire");
        }
        helper.succeed();
    }

    /**
     * Whether this run is the game with copper bars and a copper nugget. The run says so, and the game has to
     * agree: all nine items registered, or none of them. A run set up wrongly fails here.
     */
    private static boolean copperContent(GameTestHelper helper) {
        boolean expected = ModGameTests.copperContentIsPresent();
        List<String> ids = new ArrayList<>();
        COPPER_STATES.forEach(state -> ids.add("minecraft:" + state + "copper_bars"));
        ids.add("minecraft:copper_nugget");
        for (String id : ids) {
            boolean registered = BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id));
            helper.assertTrue(registered == expected, "this run is the game " + (expected ? "with" : "without")
                    + " copper bars and a copper nugget, but " + id + (registered ? " is registered" : " is not registered"));
        }
        return expected;
    }

    /** The grid crafts one of the item: every recipe of the contract but the bars makes 1. */
    private static void assertCrafts(GameTestHelper helper, CraftingInput input, String expectedResult) {
        assertCrafts(helper, input, 1, expectedResult);
    }

    private static void assertCrafts(GameTestHelper helper, CraftingInput input, int expectedCount, String expectedResult) {
        Optional<RecipeHolder<CraftingRecipe>> recipe = helper.getLevel().getServer().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "no recipe matched the grid for " + expectedResult);
        ItemStack result = recipe.orElseThrow().value().assemble(input, helper.getLevel().registryAccess());
        String actual = BuiltInRegistries.ITEM.getKey(result.getItem()).toString();
        helper.assertTrue(actual.equals(expectedResult) && result.getCount() == expectedCount,
                "grid crafted " + result.getCount() + " " + actual + ", expected " + expectedCount + " " + expectedResult);
    }

    private static void assertCraftsNothing(GameTestHelper helper, CraftingInput input, String what) {
        Optional<RecipeHolder<CraftingRecipe>> recipe = helper.getLevel().getServer().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
        helper.assertTrue(recipe.isEmpty(), what + " should craft nothing in this game, but matched "
                + recipe.map(holder -> holder.id().toString()).orElse(""));
    }

    /** Neither the recipe nor its recipe-book unlock is in this game. */
    private static void assertNoRecipe(GameTestHelper helper, MinecraftServer server, String path) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("mcbraziers", path);
        helper.assertTrue(server.getRecipeManager().byKey(id).isEmpty(), "the recipe " + id + " should not be in this game");
        ResourceLocation unlock = ResourceLocation.fromNamespaceAndPath("mcbraziers", "recipes/decorations/" + path);
        helper.assertTrue(server.getAdvancements().get(unlock) == null, "the unlock " + unlock + " should not be in this game");
    }

    private static CraftingInput surround(String outer, String center) {
        return grid(outer, outer, outer, outer, center, outer, outer, outer, outer);
    }

    /** Vanilla's campfire grid, sticks over logs, with something else in the coal's place. */
    private static CraftingInput campfireGrid(String middle, String log) {
        return grid(
                "", "minecraft:stick", "",
                "minecraft:stick", middle, "minecraft:stick",
                log, log, log);
    }

    private static CraftingInput grid(String... cells) {
        List<ItemStack> stacks = new ArrayList<>(Collections.nCopies(9, ItemStack.EMPTY));
        for (int i = 0; i < cells.length; i++) {
            if (!cells[i].isEmpty()) {
                stacks.set(i, stack(cells[i]));
            }
        }
        return CraftingInput.of(3, 3, stacks);
    }

    private static ItemStack stack(String id) {
        Item item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id))
                .orElseThrow(() -> new IllegalStateException("unknown item " + id));
        return new ItemStack(item);
    }
}
