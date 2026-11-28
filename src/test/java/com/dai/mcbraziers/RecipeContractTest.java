package com.dai.mcbraziers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * File-level half of the recipe contract ({@code docs/plans/recipes/brief-recipe-contract.md}), as amended for
 * the NeoForge 1.21.1 branch (ADR-008): the Fabric build's 79 recipes, the conditions on the copper ones, and
 * the 5 fallbacks.
 *
 * <p>The expected recipes are re-derived here from the contract's rules, independently of the data generator,
 * and compared with the committed files in {@code src/generated/resources}. A hand edit or a generator change
 * that breaks a rule fails the build. The in-world half (which recipes exist in a game with and without copper
 * bars, and that sample grids craft) is {@code RecipeGameTests} in the game test source set.
 */
class RecipeContractTest {

    private static final Path GENERATED = Path.of("src/generated/resources/data/mcbraziers");
    private static final String MOD = "mcbraziers:";

    private static final List<String> COPPER_AGING = List.of(
            "", "exposed_", "weathered_", "oxidized_", "waxed_", "waxed_exposed_", "waxed_weathered_", "waxed_oxidized_");
    private static final List<String> COPPER_STAGES = List.of("", "exposed_", "weathered_", "oxidized_");
    /** R5: the bars of the other tiers, as (look prefix, tier, bars). Crying obsidian is obsidian with the prefix {@code crying_}. */
    private static final List<List<String>> OTHER_TIER_BARS = List.of(
            List.of("", "iron", "minecraft:iron_bars"),
            List.of("", "diamond", MOD + "diamond_bars"),
            List.of("", "obsidian", MOD + "obsidian_bars"),
            List.of("crying_", "obsidian", MOD + "crying_obsidian_bars"),
            List.of("", "prismarine", MOD + "prismarine_bars"),
            List.of("", "netherite", MOD + "netherite_bars"));
    /** R4: fire prefix in item IDs → campfire ingredient. */
    private static final Map<String, String> FIRES = orderedMap(
            "", "minecraft:campfire",
            "soul_", "minecraft:soul_campfire",
            "copper_fire_", MOD + "copper_campfire",
            "amethyst_fire_", MOD + "amethyst_campfire");

    private static final List<String> RING = List.of("BBB", "BCB", "BBB");
    /** The amendment's conditions, as {@link #conditionText} writes them. */
    private static final String WITHOUT_COPPER_BARS = "not(item_exists(minecraft:copper_bars))";
    private static final String WITH_A_COPPER_NUGGET = "not(tag_empty(c:nuggets/copper))";
    private static final String WITHOUT_A_COPPER_NUGGET = "tag_empty(c:nuggets/copper)";

    /**
     * One recipe, reduced to the fields the contract governs. Absent category means "misc". An ingredient is an
     * item id, or a tag written with a leading {@code #}. {@code condition} is null for a recipe that always loads.
     */
    record Recipe(String type, List<String> pattern, Map<String, String> key, List<String> ingredients,
                  String result, int count, String group, String category, String condition) {
    }

    record Expected(Recipe recipe, Set<String> unlockedBy) {
    }

    // --- the contract, derived from its rules ---

    static Map<String, Expected> contract() {
        Map<String, Expected> recipes = new TreeMap<>();
        // R3-R5: braziers, 8 bars around a campfire; each entry is (look prefix, tier, bars). A copper brazier's
        // recipe loads only where its bars exist (amendment of 2026-11-28).
        List<List<String>> allBars = new ArrayList<>();
        for (String aging : COPPER_AGING) {
            allBars.add(List.of(aging, "copper", "minecraft:" + aging + "copper_bars"));
        }
        allBars.addAll(OTHER_TIER_BARS);
        allBars.forEach(entry -> {
            // the look prefix goes before the fire prefix: weathered_soul_copper_brazier, crying_soul_obsidian_brazier
            String aging = entry.get(0);
            String tier = entry.get(1);
            String bars = entry.get(2);
            String condition = tier.equals("copper") ? "item_exists(" + bars + ")" : null;
            FIRES.forEach((fire, campfire) -> {
                String id = aging + fire + tier + "_brazier";
                recipes.put(id, new Expected(new Recipe("minecraft:crafting_shaped", RING,
                        orderedMap("B", bars, "C", campfire), null, MOD + id, 1, aging + tier + "_brazier", "misc", condition),
                        Set.of(bars)));
            });
        });
        // R5a: without copper bars, 8 copper ingots make the plain copper brazier of each fire
        FIRES.forEach((fire, campfire) -> {
            String result = fire + "copper_brazier";
            recipes.put(result + "_from_copper_ingots", new Expected(new Recipe("minecraft:crafting_shaped", RING,
                    orderedMap("B", "minecraft:copper_ingot", "C", campfire), null, MOD + result, 1, "copper_brazier", "misc",
                    WITHOUT_COPPER_BARS), Set.of("minecraft:copper_ingot")));
        });
        // R6: bars, 8 + 1 → 8
        bars(recipes, "diamond_bars", "minecraft:iron_bars", "minecraft:diamond");
        bars(recipes, "obsidian_bars", "minecraft:iron_bars", "minecraft:obsidian");
        bars(recipes, "crying_obsidian_bars", "minecraft:iron_bars", "minecraft:crying_obsidian");
        bars(recipes, "prismarine_bars", "minecraft:iron_bars", "minecraft:prismarine_crystals");
        bars(recipes, "netherite_bars", MOD + "diamond_bars", "minecraft:netherite_ingot");
        // R7: Copper Campfire, from any mod's copper nugget or, where there is none, from a copper ingot; and
        // the Amethyst Campfire
        recipes.put("copper_campfire", new Expected(new Recipe("minecraft:crafting_shaped", List.of(" S ", "SNS", "LLL"),
                orderedMap("L", "#minecraft:logs", "N", "#c:nuggets/copper", "S", "minecraft:stick"),
                null, MOD + "copper_campfire", 1, null, "misc", WITH_A_COPPER_NUGGET), Set.of("#c:nuggets/copper")));
        recipes.put("copper_campfire_from_copper_ingot", new Expected(new Recipe("minecraft:crafting_shaped", List.of(" S ", "SNS", "LLL"),
                orderedMap("L", "#minecraft:logs", "N", "minecraft:copper_ingot", "S", "minecraft:stick"),
                null, MOD + "copper_campfire", 1, null, "misc", WITHOUT_A_COPPER_NUGGET), Set.of("minecraft:copper_ingot")));
        recipes.put("amethyst_campfire", new Expected(new Recipe("minecraft:crafting_shaped", List.of(" S ", "SAS", "LLL"),
                orderedMap("A", "minecraft:amethyst_shard", "L", "#minecraft:logs", "S", "minecraft:stick"),
                null, MOD + "amethyst_campfire", 1, null, "misc", null), Set.of("minecraft:amethyst_shard")));
        // R8: waxing
        for (String stage : COPPER_STAGES) {
            for (String fire : FIRES.keySet()) {
                String unwaxed = MOD + stage + fire + "copper_brazier";
                String waxed = "waxed_" + stage + fire + "copper_brazier";
                recipes.put(waxed + "_from_honeycomb", new Expected(new Recipe("minecraft:crafting_shapeless", null, null,
                        List.of(unwaxed, "minecraft:honeycomb"), MOD + waxed, 1, "waxed_" + fire + "copper_brazier", "building", null),
                        Set.of(unwaxed, "minecraft:honeycomb")));
            }
        }
        return recipes;
    }

    private static void bars(Map<String, Expected> recipes, String id, String surround, String center) {
        recipes.put(id, new Expected(new Recipe("minecraft:crafting_shaped", List.of("XXX", "XYX", "XXX"),
                orderedMap("X", surround, "Y", center), null, MOD + id, 8, null, "misc", null), Set.of(surround, center)));
    }

    // --- tests ---

    @Test
    void theContractHas84Recipes() {
        assertEquals(84, contract().size(), "the contract's recipe count (brief: R2, amendment of 2026-11-28)");
    }

    /**
     * R2's table in the amendment of 2026-11-28, counted in the committed files: how many recipes load under
     * which condition. The numbers are the table's.
     */
    @Test
    void theRecipeFilesLoadWhenTheContractSays() {
        int itsBarsExist = 0;
        int noCopperBars = 0;
        int aNugget = 0;
        int noNugget = 0;
        int always = 0;
        List<String> other = new ArrayList<>();
        for (Map.Entry<String, Recipe> entry : generatedRecipes().entrySet()) {
            String condition = entry.getValue().condition();
            if (condition == null) {
                always++;
            } else if (condition.equals(WITHOUT_COPPER_BARS)) {
                noCopperBars++;
            } else if (condition.equals(WITH_A_COPPER_NUGGET)) {
                aNugget++;
            } else if (condition.equals(WITHOUT_A_COPPER_NUGGET)) {
                noNugget++;
            } else if (condition.matches("item_exists\\(minecraft:[a-z_]*copper_bars\\)")) {
                itsBarsExist++;
            } else {
                other.add(entry.getKey() + ": " + condition);
            }
        }
        assertTrue(other.isEmpty(), "conditions the contract does not have: " + other);
        assertEquals(32, itsBarsExist, "copper braziers, each loading when its bars item exists");
        assertEquals(4, noCopperBars, "plain copper braziers from ingots, loading when minecraft:copper_bars does not exist");
        assertEquals(1, aNugget, "the Copper Campfire, loading when c:nuggets/copper is not empty");
        assertEquals(1, noNugget, "the Copper Campfire from an ingot, loading when c:nuggets/copper is empty");
        assertEquals(46, always, "every other recipe, with no condition");
    }

    /** R2 and R13: exactly the contract's recipes, named after their results. */
    @Test
    void generatedRecipesAreExactlyTheContract() {
        Set<String> expected = new TreeSet<>(contract().keySet());
        Set<String> actual = new TreeSet<>(generatedRecipes().keySet());
        Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(actual);
        Set<String> extra = new TreeSet<>(actual);
        extra.removeAll(expected);
        assertTrue(missing.isEmpty() && extra.isEmpty(), "missing: " + missing + "; extra: " + extra);
    }

    /** R1, R3-R8, R12, R14 and the conditions: every committed recipe equals its contract entry, field for field. */
    @Test
    void everyRecipeMatchesItsContractEntry() {
        Map<String, Recipe> generated = generatedRecipes();
        List<String> mismatches = new ArrayList<>();
        contract().forEach((id, expected) -> {
            Recipe actual = generated.get(id);
            if (actual != null && !actual.equals(expected.recipe())) {
                mismatches.add(id + "\n  expected " + expected.recipe() + "\n  actual   " + actual);
            }
        });
        assertTrue(mismatches.isEmpty(), String.join("\n", mismatches));
    }

    /** R11: each recipe enters the recipe book when the player first holds its key ingredient. */
    @Test
    void everyRecipeUnlocksFromItsKeyIngredient() {
        Map<String, Unlock> unlocks = generatedUnlocks();
        List<String> problems = new ArrayList<>();
        contract().forEach((id, expected) -> {
            Unlock actual = unlocks.get(MOD + id);
            if (actual == null) {
                problems.add(id + ": no recipe-book unlock");
            } else if (!actual.items().equals(expected.unlockedBy())) {
                problems.add(id + ": unlocked by " + actual.items() + ", expected " + expected.unlockedBy());
            }
        });
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    /** Amendment of 2026-11-28, Conditions: a recipe's unlock file loads exactly when the recipe does. */
    @Test
    void everyUnlockFileCarriesItsRecipesCondition() {
        Map<String, Unlock> unlocks = generatedUnlocks();
        List<String> problems = new ArrayList<>();
        contract().forEach((id, expected) -> {
            Unlock actual = unlocks.get(MOD + id);
            String wanted = expected.recipe().condition();
            if (actual != null && !java.util.Objects.equals(actual.condition(), wanted)) {
                problems.add(id + ": its unlock file loads on " + actual.condition() + ", the recipe on " + wanted);
            }
        });
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    /**
     * R10: no crafting recipe of the game accepts a grid that a mod recipe accepts. The game's recipes are
     * vanilla 1.21.1's with the ones NeoForge replaces, as a NeoForge game loads them.
     */
    @Test
    void noVanillaRecipeAcceptsTheSameGrid() throws IOException {
        Map<String, JsonObject> gameRecipes = new TreeMap<>();
        Map<String, List<JsonObject>> rawTags = new HashMap<>();
        // vanilla's data first, then NeoForge's over it: a recipe is replaced, a tag is added to
        for (Path jar : gameDataJars()) {
            try (FileSystem files = FileSystems.newFileSystem(jar)) {
                gameRecipes.putAll(readJsonTree(files.getPath("data/minecraft/recipe")));
                for (String namespace : List.of("minecraft", "c")) {
                    readJsonTree(files.getPath("data/" + namespace + "/tags/item"))
                            .forEach((name, json) -> rawTags.computeIfAbsent(namespace + ":" + name, tag -> new ArrayList<>()).add(json));
                }
            }
        }
        Map<String, Set<String>> tags = new HashMap<>();
        rawTags.keySet().forEach(tag -> expandTag(tag, rawTags, tags, new HashSet<>()));
        assertTrue(tags.get("c:rods/wooden").contains("minecraft:stick"), "NeoForge's c:rods/wooden should hold the stick");

        List<Grid> game = new ArrayList<>();
        gameRecipes.forEach((name, json) -> {
            Grid grid = Grid.of(json, tags);
            if (grid != null) {
                game.add(grid.named("minecraft:" + name));
            }
        });
        assertTrue(game.size() > 500, "expected the game's crafting recipes, found " + game.size());

        List<String> conflicts = new ArrayList<>();
        readJsonTree(GENERATED.resolve("recipe")).forEach((name, json) -> {
            Grid mod = Grid.of(json, tags);
            for (Grid other : game) {
                if (mod.overlaps(other)) {
                    conflicts.add(MOD + name + " overlaps " + other.name());
                }
            }
        });
        assertTrue(conflicts.isEmpty(), String.join("\n", conflicts));
    }

    // --- reading the generated files ---

    static Map<String, Recipe> generatedRecipes() {
        Map<String, Recipe> recipes = new TreeMap<>();
        readJsonTree(GENERATED.resolve("recipe")).forEach((name, json) -> recipes.put(name, toRecipe(json)));
        return recipes;
    }

    static Recipe toRecipe(JsonObject json) {
        List<String> pattern = null;
        Map<String, String> key = null;
        List<String> ingredients = null;
        if (json.has("pattern")) {
            pattern = new ArrayList<>();
            for (JsonElement row : json.getAsJsonArray("pattern")) {
                pattern.add(row.getAsString());
            }
            key = new TreeMap<>();
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("key").entrySet()) {
                key.put(entry.getKey(), ingredientText(entry.getValue()));
            }
        }
        if (json.has("ingredients")) {
            ingredients = new ArrayList<>();
            for (JsonElement ingredient : json.getAsJsonArray("ingredients")) {
                ingredients.add(ingredientText(ingredient));
            }
        }
        JsonObject result = json.getAsJsonObject("result");
        return new Recipe(json.get("type").getAsString(), pattern, key, ingredients,
                result.get("id").getAsString(), result.has("count") ? result.get("count").getAsInt() : 1,
                json.has("group") ? json.get("group").getAsString() : null,
                json.has("category") ? json.get("category").getAsString() : "misc",
                conditionsText(json));
    }

    /** An ingredient as Minecraft 1.21.1 writes it: {@code {"item": id}}, {@code {"tag": id}}, or a list of those. */
    private static String ingredientText(JsonElement ingredient) {
        if (ingredient.isJsonArray()) {
            List<String> parts = new ArrayList<>();
            ingredient.getAsJsonArray().forEach(part -> parts.add(ingredientText(part)));
            return String.join("|", parts);
        }
        JsonObject object = ingredient.getAsJsonObject();
        if (object.size() == 1 && object.has("item")) {
            return object.get("item").getAsString();
        }
        if (object.size() == 1 && object.has("tag")) {
            return "#" + object.get("tag").getAsString();
        }
        return fail("an ingredient the contract does not know: " + object);
    }

    /** A file's load conditions as one line, or null when it has none. Only the amendment's three kinds are allowed. */
    private static String conditionsText(JsonObject json) {
        if (!json.has("neoforge:conditions")) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        json.getAsJsonArray("neoforge:conditions").forEach(condition -> parts.add(conditionText(condition.getAsJsonObject())));
        return String.join(" and ", parts);
    }

    private static String conditionText(JsonObject condition) {
        String type = condition.get("type").getAsString();
        return switch (type) {
            case "neoforge:item_exists" -> "item_exists(" + condition.get("item").getAsString() + ")";
            case "neoforge:tag_empty" -> "tag_empty(" + condition.get("tag").getAsString() + ")";
            case "neoforge:not" -> "not(" + conditionText(condition.getAsJsonObject("value")) + ")";
            default -> fail("a condition the contract does not allow: " + type);
        };
    }

    /** What unlocks a recipe: the items or tags whose pickup does it, and the unlock file's own load condition. */
    record Unlock(Set<String> items, String condition) {
    }

    /** Recipe ID → its unlock, from the generated recipe advancements. */
    static Map<String, Unlock> generatedUnlocks() {
        Map<String, Unlock> unlocks = new HashMap<>();
        readJsonTree(GENERATED.resolve("advancement")).values().forEach(json -> {
            if (!json.has("rewards") || !json.getAsJsonObject("rewards").has("recipes")) {
                return;
            }
            Set<String> items = new TreeSet<>();
            for (Map.Entry<String, JsonElement> criterion : json.getAsJsonObject("criteria").entrySet()) {
                JsonObject value = criterion.getValue().getAsJsonObject();
                if (!value.get("trigger").getAsString().equals("minecraft:inventory_changed")) {
                    continue;
                }
                for (JsonElement predicate : value.getAsJsonObject("conditions").getAsJsonArray("items")) {
                    JsonElement predicateItems = predicate.getAsJsonObject().get("items");
                    if (predicateItems.isJsonArray()) {
                        predicateItems.getAsJsonArray().forEach(item -> items.add(item.getAsString()));
                    } else {
                        items.add(predicateItems.getAsString());
                    }
                }
            }
            Unlock unlock = new Unlock(items, conditionsText(json));
            for (JsonElement recipe : json.getAsJsonObject("rewards").getAsJsonArray("recipes")) {
                unlocks.put(recipe.getAsString(), unlock);
            }
        });
        return unlocks;
    }

    // --- the game's data ---

    /**
     * The jars on the test class path that hold the game's recipes: Minecraft's own data and NeoForge's, which
     * replaces some 190 of vanilla's recipes with ones that read common tags. Vanilla's jar comes first, so that
     * NeoForge's files are read over it.
     */
    private static List<Path> gameDataJars() throws IOException {
        Set<Path> jars = new LinkedHashSet<>();
        for (String probe : List.of("data/minecraft/recipe/campfire.json", "data/c/tags/item/rods/wooden.json")) {
            for (URL url : Collections.list(RecipeContractTest.class.getClassLoader().getResources(probe))) {
                if (url.openConnection() instanceof JarURLConnection connection) {
                    try {
                        jars.add(Path.of(connection.getJarFileURL().toURI()));
                    } catch (java.net.URISyntaxException e) {
                        throw new IllegalStateException(e);
                    }
                }
            }
        }
        List<Path> ordered = new ArrayList<>(jars);
        ordered.sort(Comparator.comparingInt((Path jar) -> recipeCount(jar)).reversed());
        assertTrue(ordered.size() >= 2 && recipeCount(ordered.get(0)) > 1000,
                "expected Minecraft's data jar and NeoForge's on the test class path, found " + ordered);
        return ordered;
    }

    private static int recipeCount(Path jar) {
        try (FileSystem files = FileSystems.newFileSystem(jar)) {
            return readJsonTree(files.getPath("data/minecraft/recipe")).size();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A tag's items, through the tags it names. Each jar that has the tag's file adds to it. */
    private static Set<String> expandTag(String tag, Map<String, List<JsonObject>> rawTags, Map<String, Set<String>> expanded, Set<String> visiting) {
        if (expanded.containsKey(tag)) {
            return expanded.get(tag);
        }
        Set<String> items = new HashSet<>();
        if (rawTags.containsKey(tag) && visiting.add(tag)) {
            for (JsonObject json : rawTags.get(tag)) {
                for (JsonElement value : json.getAsJsonArray("values")) {
                    String entry = value.isJsonObject() ? value.getAsJsonObject().get("id").getAsString() : value.getAsString();
                    if (entry.startsWith("#")) {
                        items.addAll(expandTag(entry.substring(1), rawTags, expanded, visiting));
                    } else {
                        items.add(entry);
                    }
                }
            }
        }
        expanded.put(tag, items);
        return items;
    }

    /**
     * Reads every JSON file below a folder, keyed by its path without the extension (e.g. {@code blocks/campfire}).
     * A folder that does not exist has no files.
     */
    private static Map<String, JsonObject> readJsonTree(Path root) {
        Map<String, JsonObject> files = new TreeMap<>();
        if (!Files.isDirectory(root)) {
            return files;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : (Iterable<Path>) paths.filter(p -> p.toString().endsWith(".json"))::iterator) {
                String name = root.relativize(path).toString().replace('\\', '/');
                files.put(name.substring(0, name.length() - ".json".length()),
                        JsonParser.parseString(Files.readString(path)).getAsJsonObject());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return files;
    }

    // --- grid overlap (R10) ---

    /**
     * A crafting recipe as the items each slot accepts. Shaped recipes keep their rows (and may be
     * mirrored, as in vanilla); shapeless recipes are a multiset of slots.
     */
    record Grid(String name, boolean shaped, int width, List<Set<String>> slots) {

        static Grid of(JsonObject json, Map<String, Set<String>> tags) {
            String type = json.get("type").getAsString();
            switch (type) {
                case "minecraft:crafting_shaped" -> {
                    JsonArray rows = json.getAsJsonArray("pattern");
                    JsonObject key = json.getAsJsonObject("key");
                    int width = rows.get(0).getAsString().length();
                    List<Set<String>> slots = new ArrayList<>();
                    for (JsonElement row : rows) {
                        for (char symbol : row.getAsString().toCharArray()) {
                            slots.add(symbol == ' ' ? Set.of() : accepted(key.get(String.valueOf(symbol)), tags));
                        }
                    }
                    return new Grid(null, true, width, slots);
                }
                case "minecraft:crafting_shapeless" -> {
                    List<Set<String>> slots = new ArrayList<>();
                    json.getAsJsonArray("ingredients").forEach(ingredient -> slots.add(accepted(ingredient, tags)));
                    return new Grid(null, false, 0, slots);
                }
                default -> {
                    return null; // smelting, smithing, stonecutting and special crafting recipes don't use plain grid ingredients
                }
            }
        }

        Grid named(String newName) {
            return new Grid(newName, this.shaped, this.width, this.slots);
        }

        /**
         * The items a slot takes. A tag no jar fills, as {@code c:nuggets/copper} on this game, stands as itself:
         * the slot is still a filled one, and only a recipe naming the same tag can share it.
         */
        private static Set<String> accepted(JsonElement ingredient, Map<String, Set<String>> tags) {
            Set<String> items = new HashSet<>();
            if (ingredient.isJsonArray()) {
                ingredient.getAsJsonArray().forEach(part -> items.addAll(accepted(part, tags)));
                return items;
            }
            JsonObject object = ingredient.getAsJsonObject();
            if (object.has("type")) {
                // NeoForge's own ingredient in the recipes it replaces: everything in "base" but what "subtracted" takes
                assertEquals("neoforge:difference", object.get("type").getAsString(), "an ingredient type this test does not know");
                items.addAll(accepted(object.get("base"), tags));
                items.removeAll(accepted(object.get("subtracted"), tags));
            } else if (object.has("tag")) {
                String tag = object.get("tag").getAsString();
                Set<String> tagged = tags.getOrDefault(tag, Set.of());
                if (tagged.isEmpty()) {
                    items.add("#" + tag);
                } else {
                    items.addAll(tagged);
                }
            } else {
                items.add(object.get("item").getAsString());
            }
            return items;
        }

        boolean overlaps(Grid other) {
            if (this.shaped && other.shaped) {
                return this.width == other.width && this.slots.size() == other.slots.size()
                        && (slotsMatch(this.slots, other.slots) || slotsMatch(this.slots, other.mirrored()));
            }
            // any shapeless side: some arrangement of the filled slots satisfies both
            List<Set<String>> mine = this.filled();
            List<Set<String>> theirs = other.filled();
            return mine.size() == theirs.size() && assignable(mine, theirs, 0, new boolean[theirs.size()]);
        }

        private List<Set<String>> mirrored() {
            List<Set<String>> mirrored = new ArrayList<>();
            for (int row = 0; row < this.slots.size() / this.width; row++) {
                for (int col = this.width - 1; col >= 0; col--) {
                    mirrored.add(this.slots.get(row * this.width + col));
                }
            }
            return mirrored;
        }

        private List<Set<String>> filled() {
            return this.slots.stream().filter(slot -> !slot.isEmpty()).toList();
        }

        private static boolean slotsMatch(List<Set<String>> a, List<Set<String>> b) {
            for (int i = 0; i < a.size(); i++) {
                if (a.get(i).isEmpty() != b.get(i).isEmpty()) {
                    return false;
                }
                if (!a.get(i).isEmpty() && a.get(i).stream().noneMatch(b.get(i)::contains)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean assignable(List<Set<String>> mine, List<Set<String>> theirs, int index, boolean[] used) {
            if (index == mine.size()) {
                return true;
            }
            for (int j = 0; j < theirs.size(); j++) {
                if (!used[j] && mine.get(index).stream().anyMatch(theirs.get(j)::contains)) {
                    used[j] = true;
                    if (assignable(mine, theirs, index + 1, used)) {
                        return true;
                    }
                    used[j] = false;
                }
            }
            return false;
        }
    }

    // --- helpers ---

    private static Map<String, String> orderedMap(String... keysAndValues) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        if (keysAndValues.length % 2 != 0) {
            fail("orderedMap needs key/value pairs");
        }
        return map;
    }
}
