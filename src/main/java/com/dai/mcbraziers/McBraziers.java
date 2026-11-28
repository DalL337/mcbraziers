package com.dai.mcbraziers;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The mod's entry point on NeoForge, built once when the game loads the mod, on a client and on a dedicated server.
 * The blocks, items, particle, creative tab and command come back with the rest of src/main in slice 3 of the port.
 */
@Mod(McBraziers.MOD_ID)
public class McBraziers {
    public static final String MOD_ID = "mcbraziers";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public McBraziers() {
        LOGGER.info("MC Braziers loaded!");
    }
}
