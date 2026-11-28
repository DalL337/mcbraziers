package com.dai.mcbraziers.datagen;

import com.dai.mcbraziers.McBraziers;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierTier;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.item.ModItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ItemExistsCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;

/**
 * The recipes of the recipe contract ({@code docs/plans/recipes/brief-recipe-contract.md}), as amended for this
 * branch: the 79 of the Fabric build and the 5 fallbacks of ADR-008.
 *
 * <p>Minecraft 1.21.1 has no copper bars and no copper nugget. The copper recipes name them all the same, under
 * vanilla's later ids, and each carries a condition: it loads only in a game where another mod supplies its
 * ingredient. Where none does, the fallback recipes load in their place. The data run registers stand-ins for
 * those items ({@code src/standins}), since a recipe can only be written with an item that exists.
 */
public class McBraziersRecipeProvider extends RecipeProvider {

    private static final List<String> COPPER_STAGES = List.of("", "exposed_", "weathered_", "oxidized_");

    /** Any mod's copper nugget (ADR-008, decision 3). */
    private static final TagKey<Item> COPPER_NUGGETS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "nuggets/copper"));
    /** The bars whose absence brings in the ingot recipes (ADR-008, decision 2). */
    private static final ResourceLocation COPPER_BARS = ResourceLocation.withDefaultNamespace("copper_bars");

    public McBraziersRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        buildBraziers(output);
        buildCopperBraziersFromIngots(output);
        buildBars(output);
        buildModCampfires(output);
        buildWaxing(output);
    }

    // R3-R5: 8 bars around a campfire; bars set tier (and copper aging), campfire sets fire. A copper brazier's
    // recipe loads only where its bars exist.
    private void buildBraziers(RecipeOutput output) {
        for (BrazierVariant variant : BrazierVariant.ALL) {
            ResourceLocation barsId = ResourceLocation.parse(variant.barsId());
            Item bars = item(barsId);
            RecipeOutput to = variant.tier() == BrazierTier.COPPER ? output.withConditions(new ItemExistsCondition(barsId)) : output;
            for (BrazierFire fire : BrazierFire.values()) {
                ring(ModItems.brazierItem(variant, fire), bars, campfire(fire))
                        .group(variant.itemId(BrazierFire.NORMAL))
                        .unlockedBy(getHasName(bars), has(bars))
                        .save(to, key(variant.itemId(fire)));
            }
        }
    }

    // ADR-008, decision 2: in a game without copper bars, 8 copper ingots make the plain copper brazier. Aged
    // ones then come from aging in the world, waxed ones from the honeycomb recipes.
    private void buildCopperBraziersFromIngots(RecipeOutput output) {
        BrazierVariant copper = new BrazierVariant(BrazierTier.COPPER, "");
        RecipeOutput withoutBars = output.withConditions(new NotCondition(new ItemExistsCondition(COPPER_BARS)));
        for (BrazierFire fire : BrazierFire.values()) {
            ring(ModItems.brazierItem(copper, fire), Items.COPPER_INGOT, campfire(fire))
                    .group(copper.itemId(BrazierFire.NORMAL))
                    .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                    .save(withoutBars, key(copper.itemId(fire) + "_from_copper_ingots"));
        }
    }

    private static ShapedRecipeBuilder ring(ItemLike result, ItemLike around, ItemLike campfire) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, result)
                .pattern("BBB")
                .pattern("BCB")
                .pattern("BBB")
                .define('B', around)
                .define('C', campfire);
    }

    // R6: 8 bars around 1 material make 8 bars
    private void buildBars(RecipeOutput output) {
        bars(output, ModItems.DIAMOND_BARS, Items.IRON_BARS, Items.DIAMOND);
        bars(output, ModItems.OBSIDIAN_BARS, Items.IRON_BARS, Items.OBSIDIAN);
        bars(output, ModItems.CRYING_OBSIDIAN_BARS, Items.IRON_BARS, Items.CRYING_OBSIDIAN);
        bars(output, ModItems.PRISMARINE_BARS, Items.IRON_BARS, Items.PRISMARINE_CRYSTALS);
        bars(output, ModItems.NETHERITE_BARS, ModItems.DIAMOND_BARS, Items.NETHERITE_INGOT);
    }

    private void bars(RecipeOutput output, ItemLike result, ItemLike surround, ItemLike center) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, result, 8)
                .pattern("XXX")
                .pattern("XYX")
                .pattern("XXX")
                .define('X', surround)
                .define('Y', center)
                .unlockedBy(getHasName(surround), has(surround))
                .unlockedBy(getHasName(center), has(center))
                .save(output, key(getItemName(result)));
    }

    // R7: the vanilla campfire recipe with a copper nugget, or an amethyst shard, in place of the coal. The copper
    // nugget is any mod's, by tag; where no mod has one, a copper ingot takes its place (ADR-008, decision 3).
    private void buildModCampfires(RecipeOutput output) {
        ICondition noNugget = new TagEmptyCondition(COPPER_NUGGETS);
        campfire(ModItems.COPPER_CAMPFIRE, 'N')
                .define('N', COPPER_NUGGETS)
                .unlockedBy("has_copper_nugget", has(COPPER_NUGGETS))
                .save(output.withConditions(new NotCondition(noNugget)), key("copper_campfire"));
        campfire(ModItems.COPPER_CAMPFIRE, 'N')
                .define('N', Items.COPPER_INGOT)
                .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                .save(output.withConditions(noNugget), key("copper_campfire_from_copper_ingot"));
        campfire(ModItems.AMETHYST_CAMPFIRE, 'A')
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy(getHasName(Items.AMETHYST_SHARD), has(Items.AMETHYST_SHARD))
                .save(output, key("amethyst_campfire"));
    }

    /** A campfire recipe, all but its middle ingredient. */
    private static ShapedRecipeBuilder campfire(ItemLike result, char middle) {
        return ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, result)
                .pattern(" S ")
                .pattern("S" + middle + "S")
                .pattern("LLL")
                .define('S', Items.STICK)
                .define('L', ItemTags.LOGS);
    }

    // R8: unwaxed copper brazier + honeycomb make the waxed brazier, vanilla's waxing convention
    private void buildWaxing(RecipeOutput output) {
        for (String stage : COPPER_STAGES) {
            BrazierVariant unwaxed = new BrazierVariant(BrazierTier.COPPER, stage);
            BrazierVariant waxed = new BrazierVariant(BrazierTier.COPPER, "waxed_" + stage);
            for (BrazierFire fire : BrazierFire.values()) {
                Item from = ModItems.brazierItem(unwaxed, fire);
                ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.brazierItem(waxed, fire))
                        .requires(from)
                        .requires(Items.HONEYCOMB)
                        .group("waxed_" + fire.idPrefix() + "copper_brazier")
                        .unlockedBy(getHasName(from), has(from))
                        .unlockedBy(getHasName(Items.HONEYCOMB), has(Items.HONEYCOMB))
                        .save(output, key(waxed.itemId(fire) + "_from_honeycomb"));
            }
        }
    }

    private static ItemLike campfire(BrazierFire fire) {
        return switch (fire) {
            case NORMAL -> Items.CAMPFIRE;
            case SOUL -> Items.SOUL_CAMPFIRE;
            case COPPER -> ModItems.COPPER_CAMPFIRE;
            case AMETHYST -> ModItems.AMETHYST_CAMPFIRE;
        };
    }

    private static Item item(ResourceLocation id) {
        return BuiltInRegistries.ITEM.getOptional(id).orElseThrow(() -> new IllegalStateException("No item " + id
                + ". The copper bars come from the stand-in mod, which ./gradlew runData loads (src/standins)."));
    }

    private static ResourceLocation key(String path) {
        return ResourceLocation.fromNamespaceAndPath(McBraziers.MOD_ID, path);
    }
}
