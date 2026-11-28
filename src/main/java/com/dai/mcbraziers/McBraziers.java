package com.dai.mcbraziers;

import com.dai.mcbraziers.block.ModBlocks;
import com.dai.mcbraziers.block.entity.ModBlockEntities;
import com.dai.mcbraziers.command.BrazierCommand;
import com.dai.mcbraziers.item.ModItems;
import com.dai.mcbraziers.particle.ModParticles;
import com.dai.mcbraziers.registry.ModItemGroups;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The mod's entry point on NeoForge, built once when the game loads the mod, on a client and on a dedicated server. */
@Mod(McBraziers.MOD_ID)
public class McBraziers {
    public static final String MOD_ID = "mcbraziers";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public McBraziers(IEventBus modBus) {
        // NeoForge takes registrations only during its registry events; each of these hands its entries over then
        ModParticles.PARTICLES.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModItemGroups.TABS.register(modBus);
        modBus.addListener(ModBlockEntities::addCampfireBlocks);
        NeoForge.EVENT_BUS.addListener(BrazierCommand::register);
        LOGGER.info("MC Braziers loaded!");
    }
}
