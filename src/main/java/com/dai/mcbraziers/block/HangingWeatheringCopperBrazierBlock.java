package com.dai.mcbraziers.block;

import net.minecraft.world.level.block.WeatheringCopper;

/** An unwaxed copper brazier's hanging block ({@link HangingBrazierBlock}): it ages like the one on the floor. */
public class HangingWeatheringCopperBrazierBlock extends WeatheringCopperBrazierBlock {

    public HangingWeatheringCopperBrazierBlock(WeatheringCopper.WeatherState weatherState, Properties properties) {
        super(weatherState, properties);
    }

    @Override
    public boolean hangs() {
        return true;
    }
}
