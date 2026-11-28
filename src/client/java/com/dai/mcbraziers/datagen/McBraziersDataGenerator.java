package com.dai.mcbraziers.datagen;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Generates the mod's data (recipes, loot tables, tags, English names) into {@code src/generated/resources}. Run
 * with {@code ./gradlew runData}; the output is committed. Recipes follow the recipe contract
 * ({@code docs/plans/recipes/brief-recipe-contract.md}) and are never edited by hand.
 *
 * <p>The blockstates and models are not generated on this branch: they are carried as files in
 * {@code src/main/generated} and edited by a script (ADR-009, decision 3).
 */
public final class McBraziersDataGenerator {

    private McBraziersDataGenerator() {
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        generator.addProvider(event.includeServer(), new McBraziersRecipeProvider(output, registries));
        generator.addProvider(event.includeServer(), McBraziersLootProvider.create(output, registries));
        generator.addProvider(event.includeServer(), new McBraziersBlockTagProvider(output, registries, event.getExistingFileHelper()));
        generator.addProvider(event.includeClient(), new McBraziersLanguageProvider(output));
    }
}
