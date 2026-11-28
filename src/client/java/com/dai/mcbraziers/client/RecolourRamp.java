package com.dai.mcbraziers.client;

import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * The colour mapping behind {@link RecoloredSprite}. Each visible pixel's brightness, scaled over the image's
 * darkest to brightest visible pixel, picks a colour from a ramp that runs dark to bright. Alpha is kept, and
 * an invisible pixel is left as it is.
 *
 * <p>Pixels are in the order Minecraft 1.21.1 keeps an image's pixels in: alpha in the top byte, then blue,
 * green and red. (Minecraft 26.3 hands them over as alpha, red, green, blue.) This class uses none of the game's
 * classes, so a unit test can run it without starting the game.
 */
public final class RecolourRamp {

    private RecolourRamp() {
    }

    /**
     * The mapping for an image.
     *
     * @param pixels every pixel of the image, to find its darkest and brightest visible ones
     * @param ramp   two or more colours written {@code #rrggbb}, dark to bright
     */
    public static IntUnaryOperator over(int[] pixels, List<String> ramp) {
        float darkest = Float.MAX_VALUE;
        float brightest = -Float.MAX_VALUE;
        for (int pixel : pixels) {
            if ((pixel >>> 24) != 0) {
                darkest = Math.min(darkest, brightness(pixel));
                brightest = Math.max(brightest, brightness(pixel));
            }
        }
        int[] colours = ramp.stream().mapToInt(hex -> Integer.parseInt(hex.substring(1), 16)).toArray();
        float low = darkest;
        float range = Math.max(brightest - darkest, 1e-3f);
        return pixel -> {
            if ((pixel >>> 24) == 0) {
                return pixel;
            }
            float position = (brightness(pixel) - low) / range * (colours.length - 1);
            int index = Math.min((int) position, colours.length - 2);
            return (pixel & 0xFF000000) | inImageOrder(lerp(colours[index], colours[index + 1], position - index));
        };
    }

    // red is the low byte of a pixel, blue the third
    private static float brightness(int pixel) {
        return 0.299f * (pixel & 0xFF) + 0.587f * ((pixel >> 8) & 0xFF) + 0.114f * ((pixel >> 16) & 0xFF);
    }

    /** Blends two {@code 0xRRGGBB} colours of the ramp. */
    private static int lerp(int from, int to, float t) {
        int rgb = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int a = (from >> shift) & 0xFF;
            int b = (to >> shift) & 0xFF;
            rgb |= Math.round(a + (b - a) * t) << shift;
        }
        return rgb;
    }

    /** A ramp colour, {@code 0xRRGGBB}, with red and blue swapped into a pixel's order. */
    private static int inImageOrder(int rgb) {
        return ((rgb & 0xFF) << 16) | (rgb & 0xFF00) | ((rgb >> 16) & 0xFF);
    }
}
