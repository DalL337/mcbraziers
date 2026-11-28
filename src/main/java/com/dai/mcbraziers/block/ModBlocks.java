package com.dai.mcbraziers.block;

import com.dai.mcbraziers.McBraziers;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.jspecify.annotations.Nullable;

public class ModBlocks {

    /** The 14 floor-and-wall brazier blocks, in {@link BrazierVariant#ALL} order. */
    public static final Map<BrazierVariant, Block> BRAZIERS = registerBraziers(false);

    /**
     * The same 14 braziers hung from a ceiling or chain, each a block of its own with far fewer block states
     * (ADR-012). They have no items: a brazier's item places either of its blocks.
     */
    public static final Map<BrazierVariant, Block> HANGING_BRAZIERS = registerBraziers(true);

    private static final Map<Block, BrazierVariant> VARIANT_BY_BLOCK = variantsByBlock();

    public static final Block DIAMOND_BARS = registerBlock("diamond_bars", IronBarsBlock::new, createBarsProperties(MapColor.DIAMOND));
    public static final Block OBSIDIAN_BARS = registerBlock("obsidian_bars", IronBarsBlock::new, createBarsProperties(MapColor.COLOR_BLACK));
    public static final Block PRISMARINE_BARS = registerBlock("prismarine_bars", IronBarsBlock::new, createBarsProperties(MapColor.COLOR_CYAN));
    public static final Block NETHERITE_BARS = registerBlock("netherite_bars", IronBarsBlock::new, createBarsProperties(MapColor.COLOR_BLACK));
    public static final Block CRYING_OBSIDIAN_BARS = registerBlock("crying_obsidian_bars", CryingObsidianBarsBlock::new,
            createBarsProperties(MapColor.COLOR_BLACK));

    /**
     * A campfire with green copper-fire flames (PRD: Copper Campfire). Properties mirror vanilla's campfire;
     * like the soul campfire, it gives no lava pops.
     */
    public static final Block COPPER_CAMPFIRE = registerCampfire("copper_campfire", BrazierFire.COPPER);

    /** A campfire with purple amethyst-fire flames (PRD Content addendum), made like the Copper Campfire. */
    public static final Block AMETHYST_CAMPFIRE = registerCampfire("amethyst_campfire", BrazierFire.AMETHYST);

    private static Block registerCampfire(String name, BrazierFire fire) {
        return registerBlock(name,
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

    private static Map<BrazierVariant, Block> registerBraziers(boolean hanging) {
        Map<BrazierVariant, Block> braziers = new LinkedHashMap<>();
        for (BrazierVariant variant : BrazierVariant.ALL) {
            BlockBehaviour.Properties properties = createBrazierProperties(variant.tier());
            if (hanging) {
                // The same brazier under a second id, so it takes the first block's name (as vanilla's wall
                // torch takes the torch's). Its drops are its own loot table, which matches its own states.
                properties = properties.overrideDescription(BRAZIERS.get(variant).getDescriptionId());
            }
            braziers.put(variant, registerBlock(hanging ? variant.hangingBlockId() : variant.blockId(),
                    brazierFactory(variant, hanging), properties));
        }
        return Collections.unmodifiableMap(braziers);
    }

    // Unwaxed copper ages like vanilla copper and crying obsidian cries; the rest are plain braziers
    private static Function<BlockBehaviour.Properties, Block> brazierFactory(BrazierVariant variant, boolean hanging) {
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
        BRAZIERS.forEach((variant, block) -> variants.put(block, variant));
        HANGING_BRAZIERS.forEach((variant, block) -> variants.put(block, variant));
        return variants;
    }

    /** Every brazier block: the 14 floor-and-wall blocks, then the 14 hanging ones. */
    public static List<Block> allBraziers() {
        List<Block> all = new ArrayList<>(BRAZIERS.values());
        all.addAll(HANGING_BRAZIERS.values());
        return all;
    }

    /** The brazier a block belongs to, whichever of its two blocks it is; null for any other block. */
    public static @Nullable BrazierVariant variantOf(Block block) {
        return VARIANT_BY_BLOCK.get(block);
    }

    /** A brazier's hanging block, given either of its blocks. */
    public static Block hanging(Block brazier) {
        return HANGING_BRAZIERS.get(requireVariant(brazier));
    }

    /** A brazier's floor-and-wall block, given either of its blocks. */
    public static Block standing(Block brazier) {
        return BRAZIERS.get(requireVariant(brazier));
    }

    private static BrazierVariant requireVariant(Block block) {
        BrazierVariant variant = variantOf(block);
        if (variant == null) {
            throw new IllegalArgumentException("Not a brazier block: " + block);
        }
        return variant;
    }

    /**
     * Copper aging order and wax pairs, through Fabric so vanilla aging, honeycomb and axes all see them. The
     * hanging blocks age among themselves, so a hanging brazier stays hanging.
     */
    private static void registerCopperAging() {
        List<String> stages = List.of("", "exposed_", "weathered_", "oxidized_");
        for (Map<BrazierVariant, Block> braziers : List.of(BRAZIERS, HANGING_BRAZIERS)) {
            for (int i = 0; i < stages.size(); i++) {
                Block unwaxed = copperBrazier(braziers, stages.get(i));
                if (i + 1 < stages.size()) {
                    OxidizableBlocksRegistry.registerNextStage(unwaxed, copperBrazier(braziers, stages.get(i + 1)));
                }
                OxidizableBlocksRegistry.registerWaxable(unwaxed, copperBrazier(braziers, "waxed_" + stages.get(i)));
            }
        }
    }

    private static Block copperBrazier(Map<BrazierVariant, Block> braziers, String agingPrefix) {
        return braziers.get(new BrazierVariant(BrazierTier.COPPER, agingPrefix));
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
            properties = properties.explosionResistance(1200.0f).pushReaction(PushReaction.IMMOVEABLE);
        }
        return properties;
    }

    // Vanilla iron bars' properties; mining needs a stone pickaxe or better (generated tags)
    private static BlockBehaviour.Properties createBarsProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .requiresCorrectToolForDrops()
                .strength(5.0f, 6.0f)
                .sound(SoundType.IRON)
                .noOcclusion();
    }

    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory,
            BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(McBraziers.MOD_ID, name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    public static void register() {
        registerCopperAging();
        McBraziers.LOGGER.info("Registering blocks for " + McBraziers.MOD_ID);
    }
}
