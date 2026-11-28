package com.dai.mcbraziers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;
import org.junit.jupiter.api.Test;

/**
 * The colours copper gets on a game that has no copper flame and no copper chains (ADR-008, decisions 6 and 7).
 * The mod recolours vanilla's soul flame and vanilla's chain while the game loads, with the ramps its two atlas
 * files carry. This test reads those files as they ship.
 *
 * <p>The expected colours are the ones the Fabric build draws: the copper flame particle and the four copper
 * chain textures of Minecraft 26.3, read from that game's files on 2026-11-28. Each of them is the 1.21.1
 * texture's own shape in other colours, so a recolour can land every colour exactly. Two of them carry single
 * pixels of a fourth colour, one on the exposed chain and two on the weathered one; a recolour cannot place
 * those, and they are left out.
 */
class CopperRecolourTest {

    /** Vanilla 1.21.1's soul fire flame particle: its four colours, dark to bright. */
    private static final List<String> SOUL_FLAME = List.of("#018e93", "#01a7ac", "#60f5fa", "#ffffff");
    /** Vanilla 1.21.1's chain: its three colours, dark to bright. */
    private static final List<String> CHAIN = List.of("#252c3d", "#3e4453", "#495065");

    @Test
    void theSoulFlameTakesTheCopperFlamesColours() throws IOException {
        assertRecolours("particles", "mcbraziers:copper_fire_flame", "minecraft:particle/soul_fire_flame", SOUL_FLAME,
                List.of("#46824d", "#69b26e", "#99eb99", "#ffffff"));
    }

    @Test
    void theChainTakesEachAgingStagesColours() throws IOException {
        assertRecolours("blocks", "mcbraziers:block/copper_chain", "minecraft:block/chain", CHAIN,
                List.of("#84412b", "#a75a40", "#b26247"));
        assertRecolours("blocks", "mcbraziers:block/exposed_copper_chain", "minecraft:block/chain", CHAIN,
                List.of("#665849", "#8f705b", "#a87762"));
        assertRecolours("blocks", "mcbraziers:block/weathered_copper_chain", "minecraft:block/chain", CHAIN,
                List.of("#3e5e54", "#497164", "#6c975c"));
        assertRecolours("blocks", "mcbraziers:block/oxidized_copper_chain", "minecraft:block/chain", CHAIN,
                List.of("#3b6655", "#3e816b", "#4c9484"));
    }

    /**
     * The atlas file must make {@code sprite} from {@code source}, and its ramp must turn each colour of the
     * vanilla texture into the colour at the same place in {@code expected}.
     */
    private static void assertRecolours(String atlas, String sprite, String source, List<String> vanilla, List<String> expected)
            throws IOException {
        JsonObject entry = recolourOf(atlas, sprite);
        assertNotNull(entry, "assets/minecraft/atlases/" + atlas + ".json has no mcbraziers:recolor source that makes " + sprite);
        assertEquals(source, entry.get("source").getAsString(), sprite + " should be made from vanilla's own texture");

        List<String> ramp = new ArrayList<>();
        entry.getAsJsonArray("ramp").forEach(colour -> ramp.add(colour.getAsString()));
        int[] image = vanilla.stream().mapToInt(CopperRecolourTest::pixel).toArray();
        IntUnaryOperator recolour = RecolourRamp.over(image, ramp);
        for (int i = 0; i < vanilla.size(); i++) {
            assertEquals(expected.get(i), hex(recolour.applyAsInt(image[i])),
                    sprite + ": vanilla's " + vanilla.get(i) + " should become " + expected.get(i));
        }
    }

    private static JsonObject recolourOf(String atlas, String sprite) throws IOException {
        String path = "/assets/minecraft/atlases/" + atlas + ".json";
        try (InputStream in = CopperRecolourTest.class.getResourceAsStream(path)) {
            assertNotNull(in, path + " should be on the class path");
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                for (JsonElement element : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("sources")) {
                    JsonObject entry = element.getAsJsonObject();
                    if ("mcbraziers:recolor".equals(entry.get("type").getAsString()) && sprite.equals(entry.get("sprite").getAsString())) {
                        return entry;
                    }
                }
            }
        }
        return null;
    }

    /** An opaque pixel of {@code #rrggbb} as Minecraft 1.21.1 keeps it: alpha, blue, green, red. */
    private static int pixel(String hex) {
        int rgb = Integer.parseInt(hex.substring(1), 16);
        return 0xFF000000 | ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF);
    }

    /** A pixel written {@code #rrggbb}, its alpha left out. */
    private static String hex(int pixel) {
        return String.format("#%02x%02x%02x", pixel & 0xFF, (pixel >> 8) & 0xFF, (pixel >> 16) & 0xFF);
    }
}
