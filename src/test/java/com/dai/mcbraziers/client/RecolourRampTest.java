package com.dai.mcbraziers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.function.IntUnaryOperator;
import org.junit.jupiter.api.Test;

/**
 * The colour mapping that recolours vanilla's soul fire into amethyst fire while the game loads (ADR-006,
 * decision 2). Minecraft 1.21.1 keeps a pixel as alpha, blue, green, red, where 26.3 handed over alpha, red,
 * green, blue, so the arithmetic was rewritten for the port and is checked here.
 *
 * <p>Every expected colour is written out from the ramp, by hand, in the pixel's own order: {@code #3b0890} is
 * red 3b, green 08, blue 90, so an opaque pixel of it is {@code 0xFF90083B}.
 */
class RecolourRampTest {

    /** The amethyst ramp, as assets/minecraft/atlases/blocks.json and particles.json give it, dark to bright. */
    private static final List<String> AMETHYST = List.of("#3b0890", "#6006ab", "#8308e4", "#a65cf0", "#cfa0f3", "#fdf1ff");

    private static int grey(int value) {
        return 0xFF000000 | (value << 16) | (value << 8) | value;
    }

    @Test
    void eachStopOfTheRampIsReachedAtItsShareOfTheBrightness() {
        // Six greys a fifth of the range apart: the darkest takes the first colour, the brightest the last,
        // and each one between lands on a stop of the six-colour ramp
        int[] image = {grey(0), grey(51), grey(102), grey(153), grey(204), grey(255)};
        IntUnaryOperator ramp = RecolourRamp.over(image, AMETHYST);

        assertEquals(0xFF90083B, ramp.applyAsInt(grey(0)), "darkest pixel, #3b0890");
        assertEquals(0xFFAB0660, ramp.applyAsInt(grey(51)), "#6006ab");
        assertEquals(0xFFE40883, ramp.applyAsInt(grey(102)), "#8308e4");
        assertEquals(0xFFF05CA6, ramp.applyAsInt(grey(153)), "#a65cf0");
        assertEquals(0xFFF3A0CF, ramp.applyAsInt(grey(204)), "#cfa0f3");
        assertEquals(0xFFFFF1FD, ramp.applyAsInt(grey(255)), "brightest pixel, #fdf1ff");
    }

    @Test
    void aPixelBetweenTwoStopsBlendsThem() {
        // Grey 128 of 0..255 sits 0.502 of the way from #102030 to #506070: each channel is 64 apart, so each
        // rises by 32.1, which rounds to 32: #304050
        IntUnaryOperator ramp = RecolourRamp.over(new int[] {grey(0), grey(128), grey(255)}, List.of("#102030", "#506070"));

        assertEquals(0xFF504030, ramp.applyAsInt(grey(128)));
    }

    @Test
    void brightnessIsReadFromThePixelsOwnByteOrder() {
        // Pure red is brighter than pure blue (0.299 against 0.114 of full). In a 1.21.1 pixel, red is the
        // low byte and blue the third. Read the other way round, the two would swap ends of the ramp.
        int red = 0xFF0000FF;
        int blue = 0xFFFF0000;
        IntUnaryOperator ramp = RecolourRamp.over(new int[] {red, blue}, List.of("#3b0890", "#fdf1ff"));

        assertEquals(0xFF90083B, ramp.applyAsInt(blue), "blue is the darker pixel and takes the dark end, #3b0890");
        assertEquals(0xFFFFF1FD, ramp.applyAsInt(red), "red is the brighter pixel and takes the bright end, #fdf1ff");
    }

    @Test
    void alphaIsKeptAndInvisiblePixelsAreLeftAlone() {
        int invisible = 0x00123456;
        int halfBlack = 0x80000000;
        int halfWhite = 0x80FFFFFF;
        // the invisible pixel is brighter than nothing here, and must not stretch the range either
        IntUnaryOperator ramp = RecolourRamp.over(new int[] {invisible, halfBlack, halfWhite}, List.of("#3b0890", "#fdf1ff"));

        assertEquals(invisible, ramp.applyAsInt(invisible), "an invisible pixel is not touched");
        assertEquals(0x8090083B, ramp.applyAsInt(halfBlack), "half-transparent darkest pixel: #3b0890 at the same alpha");
        assertEquals(0x80FFF1FD, ramp.applyAsInt(halfWhite), "half-transparent brightest pixel: #fdf1ff at the same alpha");
    }
}
