package com.dai.mcbraziers.datagen;

import com.dai.mcbraziers.McBraziers;
import com.dai.mcbraziers.block.BrazierBlock;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.block.ModBlocks;
import com.dai.mcbraziers.item.ModItems;
import java.util.Arrays;
import java.util.stream.Collectors;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** English names. Names follow the IDs word for word, the way vanilla names copper blocks (recipe contract, Item IDs). */
public class McBraziersLanguageProvider extends LanguageProvider {

    public McBraziersLanguageProvider(PackOutput output) {
        super(output, McBraziers.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        for (BrazierVariant variant : BrazierVariant.ALL) {
            // Named once: the hanging block takes this name too (ModBlocks)
            add(ModBlocks.BRAZIERS.get(variant).get(), titleCase(variant.blockId()));
            for (BrazierFire fire : BrazierFire.values()) {
                add(ModItems.brazierItem(variant, fire), titleCase(variant.itemId(fire)));
            }
        }
        add(ModBlocks.DIAMOND_BARS.get(), "Diamond Bars");
        add(ModBlocks.OBSIDIAN_BARS.get(), "Obsidian Bars");
        add(ModBlocks.CRYING_OBSIDIAN_BARS.get(), "Crying Obsidian Bars");
        add(ModBlocks.PRISMARINE_BARS.get(), "Prismarine Bars");
        add(ModBlocks.NETHERITE_BARS.get(), "Netherite Bars");
        add(ModBlocks.COPPER_CAMPFIRE.get(), "Copper Campfire");
        add(ModBlocks.AMETHYST_CAMPFIRE.get(), "Amethyst Campfire");
        add("itemGroup.mcbraziers", "MC Braziers");
        add(BrazierBlock.GRATE_HAS_FOOD, "The grate can't open while food is cooking.");
    }

    /** {@code waxed_weathered_soul_copper_brazier} → {@code Waxed Weathered Soul Copper Brazier}. */
    static String titleCase(String id) {
        return Arrays.stream(id.split("_"))
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
