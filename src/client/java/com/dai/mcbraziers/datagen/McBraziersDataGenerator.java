package com.dai.mcbraziers.datagen;

import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Generates the mod's recipes and their recipe-book unlock files into {@code src/generated/resources}. Run with
 * {@code ./gradlew runData}; the output is committed. Recipes follow the recipe contract
 * ({@code docs/plans/recipes/brief-recipe-contract.md}) and are never edited by hand.
 *
 * <p>The loot tables, tags and English names are carried as files on this branch until their generators are
 * ported; the models stay carried (ADR-009).
 */
public final class McBraziersDataGenerator {

    private McBraziersDataGenerator() {
    }

    public static void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(event.includeServer(),
                new McBraziersRecipeProvider(event.getGenerator().getPackOutput(), event.getLookupProvider()));
    }
}
