package com.dai.mcbraziers.registry;

import com.dai.mcbraziers.McBraziers;
import com.dai.mcbraziers.block.BrazierFire;
import com.dai.mcbraziers.block.BrazierTier;
import com.dai.mcbraziers.block.BrazierVariant;
import com.dai.mcbraziers.item.BrazierItem;
import com.dai.mcbraziers.item.ModItems;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItemGroups {

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, McBraziers.MOD_ID);

    // The tab is built during the registry event, and its icon and item list are asked for later still, so the
    // items exist by the time either is read
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MC_BRAZIERS_GROUP = TABS.register("mcbraziers",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.brazierItem(new BrazierVariant(BrazierTier.COPPER, ""), BrazierFire.NORMAL)))
                    .title(Component.translatable("itemGroup.mcbraziers"))
                    .displayItems((parameters, output) -> {
                        // Braziers grouped by block, each block's fire types together
                        for (Map<BrazierFire, DeferredItem<BrazierItem>> byFire : ModItems.BRAZIERS.values()) {
                            for (DeferredItem<BrazierItem> item : byFire.values()) {
                                output.accept(item);
                            }
                        }
                        output.accept(ModItems.DIAMOND_BARS);
                        output.accept(ModItems.OBSIDIAN_BARS);
                        output.accept(ModItems.CRYING_OBSIDIAN_BARS);
                        output.accept(ModItems.PRISMARINE_BARS);
                        output.accept(ModItems.NETHERITE_BARS);
                        output.accept(ModItems.COPPER_CAMPFIRE);
                        output.accept(ModItems.AMETHYST_CAMPFIRE);
                    })
                    .build());
}
