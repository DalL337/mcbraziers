package com.dai.mcbraziers.gametest;

import com.dai.mcbraziers.block.BrazierFire;
import com.mojang.brigadier.tree.CommandNode;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Everything MC Braziers registers keeps the id it has in the Fabric build (ADR-003, decision 6): a world, a
 * recipe or a shader pack made for one build names the same things in the other. The ids below are written out
 * from MC Braziers 1.2.0 for Fabric, one per blockstate file and one per item definition of that build. They
 * are not read from the mod's code, so a renamed, missing or extra registration fails here.
 */
@GameTestHolder(ModGameTests.NAMESPACE)
@PrefixGameTestTemplate(false)
public class RegisteredIdsGameTests {

    private static final String MOD = "mcbraziers";

    /** 35 blocks: 14 braziers, the hanging block of each, 5 bars and 2 campfires. */
    private static final Set<String> BLOCKS = ids("""
            amethyst_campfire
            copper_brazier
            copper_campfire
            copper_hanging_brazier
            crying_obsidian_bars
            crying_obsidian_brazier
            crying_obsidian_hanging_brazier
            diamond_bars
            diamond_brazier
            diamond_hanging_brazier
            exposed_copper_brazier
            exposed_copper_hanging_brazier
            iron_brazier
            iron_hanging_brazier
            netherite_bars
            netherite_brazier
            netherite_hanging_brazier
            obsidian_bars
            obsidian_brazier
            obsidian_hanging_brazier
            oxidized_copper_brazier
            oxidized_copper_hanging_brazier
            prismarine_bars
            prismarine_brazier
            prismarine_hanging_brazier
            waxed_copper_brazier
            waxed_copper_hanging_brazier
            waxed_exposed_copper_brazier
            waxed_exposed_copper_hanging_brazier
            waxed_oxidized_copper_brazier
            waxed_oxidized_copper_hanging_brazier
            waxed_weathered_copper_brazier
            waxed_weathered_copper_hanging_brazier
            weathered_copper_brazier
            weathered_copper_hanging_brazier
            """);

    /** 63 items: 14 braziers in 4 fire types each, 5 bars and 2 campfires. A hanging block has no item of its own. */
    private static final Set<String> ITEMS = ids("""
            amethyst_campfire
            amethyst_fire_copper_brazier
            amethyst_fire_diamond_brazier
            amethyst_fire_iron_brazier
            amethyst_fire_netherite_brazier
            amethyst_fire_obsidian_brazier
            amethyst_fire_prismarine_brazier
            copper_brazier
            copper_campfire
            copper_fire_copper_brazier
            copper_fire_diamond_brazier
            copper_fire_iron_brazier
            copper_fire_netherite_brazier
            copper_fire_obsidian_brazier
            copper_fire_prismarine_brazier
            crying_amethyst_fire_obsidian_brazier
            crying_copper_fire_obsidian_brazier
            crying_obsidian_bars
            crying_obsidian_brazier
            crying_soul_obsidian_brazier
            diamond_bars
            diamond_brazier
            exposed_amethyst_fire_copper_brazier
            exposed_copper_brazier
            exposed_copper_fire_copper_brazier
            exposed_soul_copper_brazier
            iron_brazier
            netherite_bars
            netherite_brazier
            obsidian_bars
            obsidian_brazier
            oxidized_amethyst_fire_copper_brazier
            oxidized_copper_brazier
            oxidized_copper_fire_copper_brazier
            oxidized_soul_copper_brazier
            prismarine_bars
            prismarine_brazier
            soul_copper_brazier
            soul_diamond_brazier
            soul_iron_brazier
            soul_netherite_brazier
            soul_obsidian_brazier
            soul_prismarine_brazier
            waxed_amethyst_fire_copper_brazier
            waxed_copper_brazier
            waxed_copper_fire_copper_brazier
            waxed_exposed_amethyst_fire_copper_brazier
            waxed_exposed_copper_brazier
            waxed_exposed_copper_fire_copper_brazier
            waxed_exposed_soul_copper_brazier
            waxed_oxidized_amethyst_fire_copper_brazier
            waxed_oxidized_copper_brazier
            waxed_oxidized_copper_fire_copper_brazier
            waxed_oxidized_soul_copper_brazier
            waxed_soul_copper_brazier
            waxed_weathered_amethyst_fire_copper_brazier
            waxed_weathered_copper_brazier
            waxed_weathered_copper_fire_copper_brazier
            waxed_weathered_soul_copper_brazier
            weathered_amethyst_fire_copper_brazier
            weathered_copper_brazier
            weathered_copper_fire_copper_brazier
            weathered_soul_copper_brazier
            """);

    // copper_fire_flame is not an id of the Fabric build: there copper fire uses vanilla's copper flame, which
    // Minecraft 1.21.1 does not have (ADR-008, decision 7; the PRD's table of differences forced by 1.21.1)
    private static final Set<String> PARTICLE_TYPES = Set.of("amethyst_fire_flame", "copper_fire_flame");
    private static final Set<String> CREATIVE_TABS = Set.of("mcbraziers");

    @GameTest(template = ModGameTests.EMPTY)
    public void everyIdOfTheFabricBuildIsRegisteredAndNothingElse(GameTestHelper helper) {
        helper.assertTrue(BLOCKS.size() == 35 && ITEMS.size() == 63,
                "the lists in this test should hold 35 blocks and 63 items, but hold " + BLOCKS.size() + " and " + ITEMS.size());
        assertIds(helper, "block", BuiltInRegistries.BLOCK, BLOCKS);
        assertIds(helper, "item", BuiltInRegistries.ITEM, ITEMS);
        assertIds(helper, "particle type", BuiltInRegistries.PARTICLE_TYPE, PARTICLE_TYPES);
        assertIds(helper, "creative tab", BuiltInRegistries.CREATIVE_MODE_TAB, CREATIVE_TABS);
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void theBrazierCommandIsRegistered(GameTestHelper helper) {
        CommandNode<CommandSourceStack> brazier = helper.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("brazier");
        helper.assertTrue(brazier != null, "no /brazier command");
        helper.assertTrue(brazier.getChild("extinguish") != null, "/brazier has no 'extinguish'");
        helper.succeed();
    }

    @GameTest(template = ModGameTests.EMPTY)
    public void eachFiresFlameIsTheParticleOfItsOwn(GameTestHelper helper) {
        // The flame a wall or hanging brazier gives off: vanilla's for ordinary and soul fire, the mod's own for
        // amethyst fire, and for copper fire the mod's own too, since this game has no copper flame (ADR-008,
        // decision 7). What a client then draws for it is on the visual checklist: the game-test server has no
        // client to ask.
        Map<BrazierFire, String> expected = Map.of(
                BrazierFire.NORMAL, "minecraft:flame",
                BrazierFire.SOUL, "minecraft:soul_fire_flame",
                BrazierFire.COPPER, "mcbraziers:copper_fire_flame",
                BrazierFire.AMETHYST, "mcbraziers:amethyst_fire_flame");
        helper.assertTrue(expected.size() == BrazierFire.values().length, "this test should name every fire");
        for (BrazierFire fire : BrazierFire.values()) {
            ResourceLocation id = BuiltInRegistries.PARTICLE_TYPE.getKey(fire.flameParticle());
            helper.assertTrue(id != null && id.toString().equals(expected.get(fire)),
                    fire.getSerializedName() + " fire's flame should be " + expected.get(fire) + ", got " + id);
        }
        helper.succeed();
    }

    private static void assertIds(GameTestHelper helper, String what, Registry<?> registry, Set<String> expected) {
        Set<String> registered = registry.keySet().stream()
                .filter(id -> id.getNamespace().equals(MOD))
                .map(ResourceLocation::getPath)
                .collect(Collectors.toCollection(TreeSet::new));
        Set<String> missing = new TreeSet<>(expected);
        missing.removeAll(registered);
        Set<String> unexpected = new TreeSet<>(registered);
        unexpected.removeAll(expected);
        helper.assertTrue(missing.isEmpty() && unexpected.isEmpty(), "the " + what + " ids differ from MC Braziers 1.2.0 for Fabric:"
                + " missing " + missing + ", not expected " + unexpected);
    }

    private static Set<String> ids(String lines) {
        return lines.lines().map(String::strip).filter(line -> !line.isEmpty()).collect(Collectors.toUnmodifiableSet());
    }
}
