package com.dai.mcbraziers.block;

/** The crying obsidian brazier's hanging block ({@link HangingBrazierBlock}): it cries like the one on the floor. */
public class HangingCryingObsidianBrazierBlock extends CryingObsidianBrazierBlock {

    public HangingCryingObsidianBrazierBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hangs() {
        return true;
    }
}
