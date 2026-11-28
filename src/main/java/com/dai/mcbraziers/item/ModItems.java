package com.dai.mcbraziers.item;

import com.dai.mcbraziers.McBraziers;
import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.block.ModBlocks;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's items, each a deferred item that NeoForge builds during its registry event (see {@link ModBlocks}). */
public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(McBraziers.MOD_ID);

    /** The 56 brazier items: for each brazier block (in {@link BrazierVariant#ALL} order), one item per fire. */
    public static final Map<BrazierVariant, Map<BrazierFire, DeferredItem<BrazierItem>>> BRAZIERS = registerBraziers();

    // Placeable bars (copper and iron bars are vanilla's own)
    public static final DeferredItem<BlockItem> DIAMOND_BARS = ITEMS.registerSimpleBlockItem("diamond_bars", ModBlocks.DIAMOND_BARS);
    public static final DeferredItem<BlockItem> OBSIDIAN_BARS = ITEMS.registerSimpleBlockItem("obsidian_bars", ModBlocks.OBSIDIAN_BARS);
    public static final DeferredItem<BlockItem> PRISMARINE_BARS = ITEMS.registerSimpleBlockItem("prismarine_bars", ModBlocks.PRISMARINE_BARS);
    public static final DeferredItem<BlockItem> NETHERITE_BARS = ITEMS.registerSimpleBlockItem("netherite_bars", ModBlocks.NETHERITE_BARS,
            new Item.Properties().fireResistant());
    public static final DeferredItem<BlockItem> CRYING_OBSIDIAN_BARS = ITEMS.registerSimpleBlockItem("crying_obsidian_bars",
            ModBlocks.CRYING_OBSIDIAN_BARS);

    public static final DeferredItem<BlockItem> COPPER_CAMPFIRE = ITEMS.registerSimpleBlockItem("copper_campfire", ModBlocks.COPPER_CAMPFIRE);
    public static final DeferredItem<BlockItem> AMETHYST_CAMPFIRE = ITEMS.registerSimpleBlockItem("amethyst_campfire", ModBlocks.AMETHYST_CAMPFIRE);

    public static Item brazierItem(BrazierVariant variant, BrazierFire fire) {
        return BRAZIERS.get(variant).get(fire).get();
    }

    /** The item for a placed brazier block and fire (pick-block, loot); a brazier's two blocks share its items. */
    public static Item brazierItem(Block block, BrazierFire fire) {
        BrazierVariant variant = ModBlocks.variantOf(block);
        if (variant == null) {
            throw new IllegalArgumentException("Not a brazier block: " + block);
        }
        return brazierItem(variant, fire);
    }

    private static Map<BrazierVariant, Map<BrazierFire, DeferredItem<BrazierItem>>> registerBraziers() {
        Map<BrazierVariant, Map<BrazierFire, DeferredItem<BrazierItem>>> braziers = new LinkedHashMap<>();
        for (BrazierVariant variant : BrazierVariant.ALL) {
            DeferredBlock<BrazierBlock> block = ModBlocks.BRAZIERS.get(variant);
            Map<BrazierFire, DeferredItem<BrazierItem>> byFire = new EnumMap<>(BrazierFire.class);
            for (BrazierFire fire : BrazierFire.values()) {
                byFire.put(fire, ITEMS.register(variant.itemId(fire), () -> {
                    Item.Properties properties = new Item.Properties();
                    if (variant.tier().fireResistant()) {
                        properties = properties.fireResistant();
                    }
                    return new BrazierItem(block.get(), fire, properties);
                }));
            }
            braziers.put(variant, Collections.unmodifiableMap(byFire));
        }
        return Collections.unmodifiableMap(braziers);
    }
}
