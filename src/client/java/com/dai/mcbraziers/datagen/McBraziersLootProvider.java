package com.dai.mcbraziers.datagen;

import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.block.ModBlocks;
import com.dai.mcbraziers.item.ModItems;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Every brazier drops its own item for its fire type; bars drop themselves; the mod's campfires drop like vanilla's. */
public class McBraziersLootProvider extends BlockLootSubProvider {

    private McBraziersLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    /** The provider a data run takes: the mod's block loot tables, checked as block tables. */
    public static LootTableProvider create(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        return new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(McBraziersLootProvider::new, LootContextParamSets.BLOCK)), registries);
    }

    /** The mod's own blocks: each of them must get a table here, and no other block is looked at. */
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(Holder::value).toList();
    }

    @Override
    protected void generate() {
        // A brazier's two blocks drop the same items; each has its own table, which matches its own states
        for (Map<BrazierVariant, DeferredBlock<BrazierBlock>> braziers : List.of(ModBlocks.BRAZIERS, ModBlocks.HANGING_BRAZIERS)) {
            for (Map.Entry<BrazierVariant, DeferredBlock<BrazierBlock>> entry : braziers.entrySet()) {
                Block block = entry.getValue().get();
                LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
                for (BrazierFire fire : BrazierFire.values()) {
                    pool.add(LootItem.lootTableItem(ModItems.brazierItem(entry.getKey(), fire))
                            .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                                    StatePropertiesPredicate.Builder.properties().hasProperty(BrazierBlock.FIRE, fire))));
                }
                this.add(block, LootTable.lootTable().withPool(this.applyExplosionCondition(block, pool)));
            }
        }

        this.dropSelf(ModBlocks.DIAMOND_BARS.get());
        this.dropSelf(ModBlocks.OBSIDIAN_BARS.get());
        this.dropSelf(ModBlocks.CRYING_OBSIDIAN_BARS.get());
        this.dropSelf(ModBlocks.PRISMARINE_BARS.get());
        this.dropSelf(ModBlocks.NETHERITE_BARS.get());

        // Same as vanilla's campfire: itself with silk touch, otherwise 2 charcoal
        for (Block campfire : List.of(ModBlocks.COPPER_CAMPFIRE.get(), ModBlocks.AMETHYST_CAMPFIRE.get())) {
            this.add(campfire, block -> this.createSilkTouchDispatchTable(block,
                    this.applyExplosionCondition(block,
                            LootItem.lootTableItem(Items.CHARCOAL).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2))))));
        }
    }
}
