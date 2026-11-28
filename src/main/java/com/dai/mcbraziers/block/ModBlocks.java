package com.dai.mcbraziers.block;

import com.dai.mcbraziers.McBraziers;
import com.google.common.base.Suppliers;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

/**
 * The mod's blocks. Each field holds a deferred block: NeoForge builds the block during its registry event, so
 * code asks the holder for the block when it needs it, never while classes load.
 *
 * <p>Copper aging order and wax pairs are not here: they are NeoForge data maps
 * ({@code data/neoforge/data_maps/block/oxidizables.json} and {@code waxables.json}), which vanilla aging,
 * honeycomb and axes all read. The hanging blocks age among themselves, so a hanging brazier stays hanging.
 */
public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(McBraziers.MOD_ID);

    /** The 14 floor-and-wall brazier blocks, in {@link BrazierVariant#ALL} order. */
    public static final Map<BrazierVariant, DeferredBlock<BrazierBlock>> BRAZIERS = registerBraziers(false);

    /**
     * The same 14 braziers hung from a ceiling or chain, each a block of its own with far fewer block states
     * (ADR-012). They have no items: a brazier's item places either of its blocks.
     */
    public static final Map<BrazierVariant, DeferredBlock<BrazierBlock>> HANGING_BRAZIERS = registerBraziers(true);

    // Built on first use, which is after the blocks are registered
    private static final Supplier<Map<Block, BrazierVariant>> VARIANT_BY_BLOCK = Suppliers.memoize(ModBlocks::variantsByBlock);

    public static final DeferredBlock<IronBarsBlock> DIAMOND_BARS = BLOCKS.registerBlock("diamond_bars", IronBarsBlock::new,
            createBarsProperties(MapColor.DIAMOND));
    public static final DeferredBlock<IronBarsBlock> OBSIDIAN_BARS = BLOCKS.registerBlock("obsidian_bars", IronBarsBlock::new,
            createBarsProperties(MapColor.COLOR_BLACK));
    public static final DeferredBlock<IronBarsBlock> PRISMARINE_BARS = BLOCKS.registerBlock("prismarine_bars", IronBarsBlock::new,
            createBarsProperties(MapColor.COLOR_CYAN));
    public static final DeferredBlock<IronBarsBlock> NETHERITE_BARS = BLOCKS.registerBlock("netherite_bars", IronBarsBlock::new,
            createBarsProperties(MapColor.COLOR_BLACK));
    public static final DeferredBlock<CryingObsidianBarsBlock> CRYING_OBSIDIAN_BARS = BLOCKS.registerBlock("crying_obsidian_bars",
            CryingObsidianBarsBlock::new, createBarsProperties(MapColor.COLOR_BLACK));

    /**
     * A campfire with green copper-fire flames (PRD: Copper Campfire). Properties mirror vanilla's campfire;
     * like the soul campfire, it gives no lava pops.
     */
    public static final DeferredBlock<CampfireBlock> COPPER_CAMPFIRE = registerCampfire("copper_campfire", BrazierFire.COPPER);

    /** A campfire with purple amethyst-fire flames (PRD Content addendum), made like the Copper Campfire. */
    public static final DeferredBlock<CampfireBlock> AMETHYST_CAMPFIRE = registerCampfire("amethyst_campfire", BrazierFire.AMETHYST);

    private static DeferredBlock<CampfireBlock> registerCampfire(String name, BrazierFire fire) {
        return BLOCKS.registerBlock(name,
                properties -> new CampfireBlock(false, 1, properties),
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.PODZOL)
                        .instrument(NoteBlockInstrument.BASS)
                        .strength(2.0f)
                        .sound(SoundType.WOOD)
                        .lightLevel(state -> state.getValue(CampfireBlock.LIT) ? fire.lightLevel() : 0)
                        .noOcclusion()
                        .ignitedByLava());
    }

    // A hanging brazier is the same brazier under a second id. It takes the first block's name, as vanilla's
    // wall torch takes the torch's (BrazierBlock.getDescriptionId); its drops are its own loot table, which
    // matches its own states.
    private static Map<BrazierVariant, DeferredBlock<BrazierBlock>> registerBraziers(boolean hanging) {
        Map<BrazierVariant, DeferredBlock<BrazierBlock>> braziers = new LinkedHashMap<>();
        for (BrazierVariant variant : BrazierVariant.ALL) {
            braziers.put(variant, BLOCKS.registerBlock(hanging ? variant.hangingBlockId() : variant.blockId(),
                    brazierFactory(variant, hanging), createBrazierProperties(variant.tier())));
        }
        return Collections.unmodifiableMap(braziers);
    }

    // Unwaxed copper ages like vanilla copper and crying obsidian cries; the rest are plain braziers
    private static Function<BlockBehaviour.Properties, BrazierBlock> brazierFactory(BrazierVariant variant, boolean hanging) {
        if (variant.tier() == BrazierTier.COPPER && !variant.waxed()) {
            return hanging
                    ? p -> new HangingWeatheringCopperBrazierBlock(variant.weatherState(), p)
                    : p -> new WeatheringCopperBrazierBlock(variant.weatherState(), p);
        }
        if (variant.crying()) {
            return hanging ? HangingCryingObsidianBrazierBlock::new : CryingObsidianBrazierBlock::new;
        }
        return hanging ? p -> new HangingBrazierBlock(variant.tier(), p) : p -> new BrazierBlock(variant.tier(), p);
    }

    private static Map<Block, BrazierVariant> variantsByBlock() {
        Map<Block, BrazierVariant> variants = new IdentityHashMap<>();
        BRAZIERS.forEach((variant, block) -> variants.put(block.get(), variant));
        HANGING_BRAZIERS.forEach((variant, block) -> variants.put(block.get(), variant));
        return variants;
    }

    /** Every brazier block: the 14 floor-and-wall blocks, then the 14 hanging ones. */
    public static List<Block> allBraziers() {
        List<Block> all = new ArrayList<>();
        BRAZIERS.values().forEach(block -> all.add(block.get()));
        HANGING_BRAZIERS.values().forEach(block -> all.add(block.get()));
        return all;
    }

    /** The brazier a block belongs to, whichever of its two blocks it is; null for any other block. */
    public static @Nullable BrazierVariant variantOf(Block block) {
        return VARIANT_BY_BLOCK.get().get(block);
    }

    /** A brazier's hanging block, given either of its blocks. */
    public static Block hanging(Block brazier) {
        return HANGING_BRAZIERS.get(requireVariant(brazier)).get();
    }

    /** A brazier's floor-and-wall block, given either of its blocks. */
    public static Block standing(Block brazier) {
        return BRAZIERS.get(requireVariant(brazier)).get();
    }

    private static BrazierVariant requireVariant(Block block) {
        BrazierVariant variant = variantOf(block);
        if (variant == null) {
            throw new IllegalArgumentException("Not a brazier block: " + block);
        }
        return variant;
    }

    // Every brazier mines like a campfire (hardness 2.0) but needs a pickaxe to drop (behaviors plan,
    // decisions 2 and 3); the pickaxe tier comes from the generated mining tags.
    private static BlockBehaviour.Properties createBrazierProperties(BrazierTier tier) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .mapColor(tier.mapColor())
                .strength(2.0f)
                .requiresCorrectToolForDrops()
                .noOcclusion()
                .lightLevel(state -> state.getValue(CampfireBlock.LIT) ? state.getValue(BrazierBlock.FIRE).lightLevel() : 0)
                .sound(SoundType.METAL);
        if (tier.explosionProof()) {
            // Obsidian's blast resistance; pistons already refuse blocks with block entities, this states it outright
            properties = properties.explosionResistance(1200.0f).pushReaction(PushReaction.BLOCK);
        }
        return properties;
    }

    // Vanilla iron bars' properties; mining needs a stone pickaxe or better (generated tags)
    private static BlockBehaviour.Properties createBarsProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .requiresCorrectToolForDrops()
                .strength(5.0f, 6.0f)
                .sound(SoundType.METAL)
                .noOcclusion();
    }
}
