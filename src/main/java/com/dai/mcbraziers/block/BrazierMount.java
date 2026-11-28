package com.dai.mcbraziers.block;

import net.minecraft.util.StringRepresentable;

/**
 * Where a floor-and-wall brazier is mounted and, on the floor, whether its grate is closed: one block-state
 * property for both, saved as {@code placement} (ADR-012). A wall brazier always has a closed grate, so only
 * the floor has two values. As two properties, the game built an open and a closed state for every wall
 * brazier too. A hanging brazier is a block of its own ({@link HangingBrazierBlock}) and has no mount.
 *
 * <p>{@code floor} and {@code wall} are the names the old {@code placement} property saved, so worlds from
 * before the merge read them back unchanged. The old {@code ceiling} is no longer a value: a brazier saved
 * with it reads back as a floor brazier (ADR-012, decision 5).
 */
public enum BrazierMount implements StringRepresentable {
    FLOOR("floor", BrazierPlacement.FLOOR, false),
    FLOOR_CLOSED("floor_closed", BrazierPlacement.FLOOR, true),
    WALL("wall", BrazierPlacement.WALL, true);

    private final String name;
    private final BrazierPlacement placement;
    private final boolean closed;

    BrazierMount(String name, BrazierPlacement placement, boolean closed) {
        this.name = name;
        this.placement = placement;
        this.closed = closed;
    }

    /** A floor brazier with its grate open or closed. */
    public static BrazierMount floor(boolean closed) {
        return closed ? FLOOR_CLOSED : FLOOR;
    }

    public BrazierPlacement placement() {
        return this.placement;
    }

    /** Whether the grate over the fire is closed. Only closed braziers cook (PRD: Cooking). */
    public boolean closed() {
        return this.closed;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
