package com.dai.mcbraziers.standins;

import java.util.List;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Bare items under the ids of the copper content Minecraft got in 1.21.9: the eight copper bars and the copper
 * nugget. On 1.21.1 a mod such as Vanilla Backport supplies them under these same ids, and MC Braziers' copper
 * recipes are written for that (ADR-008). Nothing here is the real thing: an item of this mod has no block, no
 * model and no recipe. It only has to exist, for the data run to name it and for a game test to craft with it.
 *
 * <p>The copper nugget is also put in {@code c:nuggets/copper} by this mod's data, as such a mod does.
 */
@Mod(StandIns.MOD_ID)
public class StandIns {

    public static final String MOD_ID = "mcbraziers_standins";

    /** Vanilla's ids, in vanilla's namespace: that is where the other mod puts them. */
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("minecraft");

    static {
        for (String state : List.of("", "exposed_", "weathered_", "oxidized_",
                "waxed_", "waxed_exposed_", "waxed_weathered_", "waxed_oxidized_")) {
            ITEMS.registerSimpleItem(state + "copper_bars");
        }
        ITEMS.registerSimpleItem("copper_nugget");
    }

    public StandIns(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
