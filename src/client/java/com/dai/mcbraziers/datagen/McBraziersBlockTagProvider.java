package com.dai.mcbraziers.datagen;

import com.dai.mcbraziers.McBraziers;
import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.block.ModBlocks;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class McBraziersBlockTagProvider extends BlockTagsProvider {

    public static final TagKey<Block> BRAZIERS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(McBraziers.MOD_ID, "braziers"));

    public McBraziersBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFiles) {
        super(output, registries, McBraziers.MOD_ID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        // Campfire tag membership is what lets flint and steel light braziers and the mod's campfires
        var campfires = this.tag(BlockTags.CAMPFIRES);
        var braziers = this.tag(BRAZIERS);
        // Mining (PRD: Tiers, Bars): pickaxes for every brazier and bar block; stone or better except copper
        var pickaxe = this.tag(BlockTags.MINEABLE_WITH_PICKAXE);
        var stoneTool = this.tag(BlockTags.NEEDS_STONE_TOOL);
        // Both of a brazier's blocks: the floor-and-wall blocks first, then the hanging ones
        for (Map<BrazierVariant, DeferredBlock<BrazierBlock>> blocks : List.of(ModBlocks.BRAZIERS, ModBlocks.HANGING_BRAZIERS)) {
            for (Map.Entry<BrazierVariant, DeferredBlock<BrazierBlock>> entry : blocks.entrySet()) {
                Block block = entry.getValue().get();
                campfires.add(block);
                braziers.add(block);
                pickaxe.add(block);
                if (entry.getKey().tier().needsStoneTool()) {
                    stoneTool.add(block);
                }
            }
        }
        for (Block bars : List.of(ModBlocks.DIAMOND_BARS.get(), ModBlocks.OBSIDIAN_BARS.get(), ModBlocks.CRYING_OBSIDIAN_BARS.get(),
                ModBlocks.PRISMARINE_BARS.get(), ModBlocks.NETHERITE_BARS.get())) {
            pickaxe.add(bars);
            stoneTool.add(bars);
        }
        // The mod's campfires mine like vanilla's: best with an axe, no tool needed to drop
        var axe = this.tag(BlockTags.MINEABLE_WITH_AXE);
        for (Block campfire : List.of(ModBlocks.COPPER_CAMPFIRE.get(), ModBlocks.AMETHYST_CAMPFIRE.get())) {
            campfires.add(campfire);
            axe.add(campfire);
        }
    }
}
