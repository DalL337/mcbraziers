package com.dai.mcbraziers.gametest;

/** Names the game-test classes share. */
public final class ModGameTests {

    /** The game-test mod's id, which is also the namespace its structures are stored under. */
    public static final String NAMESPACE = "mcbraziers_gametest";

    /**
     * The structure every test starts from: an empty 8 x 8 x 8 box of air, as Fabric's game-test API gave the
     * Fabric build's tests. Written by {@code tools/gametest/empty-structure.mjs}.
     */
    public static final String EMPTY = "empty";

    private ModGameTests() {
    }
}
