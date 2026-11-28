package com.dai.mcbraziers.block;

/**
 * A brazier hung from a ceiling or a chain: the second block of its {@link BrazierVariant} (ADR-012). It is the
 * same brazier as the floor-and-wall block, placed by the same item and dropping the same item, but it has
 * only the campfire's properties and its fire type. A hanging brazier never joins a neighbour and its grate is
 * always closed, so it carries no placement and no connection flags.
 */
public class HangingBrazierBlock extends BrazierBlock {

    public HangingBrazierBlock(BrazierTier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hangs() {
        return true;
    }
}
