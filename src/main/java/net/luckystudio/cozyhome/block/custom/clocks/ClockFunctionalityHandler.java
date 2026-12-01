package net.luckystudio.cozyhome.block.custom.clocks;

import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlock;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlock;
import net.luckystudio.cozyhome.block.util.interfaces.ClockBlock;
import net.luckystudio.cozyhome.init.CozyHomeSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 时钟通用功能处理器（移植自 Fabric 版 ClockFunctionalityHandler）。
 * 1.20.1 差异：GameRules.DO_DAYLIGHT_CYCLE → GameRules.RULE_DAYLIGHT。
 */
public class ClockFunctionalityHandler {

    public static void handleHandRotations(Level world, BlockPos pos, BlockState state, ClockBlock blockEntity) {
        boolean isNether = world.dimension() == Level.NETHER;
        if (isNether && !isNetherClock(state)) {
            RandomSource random = world.getRandom();

            if (blockEntity.getTicks() % 20 == 0) {
                blockEntity.setCurrentHourHandAngle(random.nextFloat() * 10.0f - 5.0f);
            }

            blockEntity.setLastHourHandAngle(blockEntity.getCurrentHourHandAngle());
            blockEntity.setCurrentHourHandAngle(
                    wrapAngle(blockEntity.getCurrentHourHandAngle() + blockEntity.getCurrentHourHandAngle())
            );

            blockEntity.setLastMinuteHandAngle(blockEntity.getCurrentMinuteHandAngle());
            float targetMinuteHandAngle = wrapAngle(blockEntity.getCurrentHourHandAngle() * 12.0f);
            blockEntity.setCurrentMinuteHandAngle(
                    lerpWrappedAngle(blockEntity.getCurrentMinuteHandAngle(), targetMinuteHandAngle)
            );
        } else {
            long worldTime = blockEntity.getLevel().getDayTime() % 24000;
            float hour = (worldTime / 1000.0f) % 12;
            float minute = (worldTime % 1000) / 16.6667f;

            blockEntity.setLastHourHandAngle(blockEntity.getCurrentHourHandAngle());
            blockEntity.setCurrentHourHandAngle(wrapAngle(hour * 30.0f + 180.0f));

            blockEntity.setLastMinuteHandAngle(blockEntity.getCurrentMinuteHandAngle());
            blockEntity.setCurrentMinuteHandAngle(wrapAngle(minute * 6.0f));
        }
    }

    private static boolean isNetherClock(BlockState state) {
        if (state.getBlock() instanceof WallClockBlock wallClock) {
            return wallClock.getClockType() == WallClockBlock.ClockType.CRIMSON
                    || wallClock.getClockType() == WallClockBlock.ClockType.WARPED;
        }
        if (state.getBlock() instanceof GrandfatherClockBlock grandfatherClock) {
            return grandfatherClock.getGrandfatherClockType() == GrandfatherClockBlock.GrandfatherClockType.CRIMSON
                    || grandfatherClock.getGrandfatherClockType() == GrandfatherClockBlock.GrandfatherClockType.WARPED;
        }
        return false;
    }

    private static float wrapAngle(float angle) {
        return (angle % 360.0f + 360.0f) % 360.0f;
    }

    private static float lerpWrappedAngle(float from, float to) {
        float diff = wrapAngle(to - from);
        if (diff > 180.0f) diff -= 360.0f;
        if (diff < -180.0f) diff += 360.0f;
        float interpolated = from + diff * 0.2f;
        return wrapAngle(interpolated);
    }

    public static void handleGrandfatherClock(Level world, BlockPos pos, BlockState state, ClockBlock blockEntity, float pendulumAmplitude) {
        long worldTime = blockEntity.getLevel().getDayTime() % 24000;

        if (worldTime == 18000 && world.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            world.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.TRIGGERED, true));
            if (state.getBlock() instanceof GrandfatherClockBlock grandfatherClock
                    && grandfatherClock.getGrandfatherClockType() == GrandfatherClockBlock.GrandfatherClockType.OMINOUS) {
                // 1.20.1 无 VAULT_ACTIVATE（1.21 音效），用 SCULK_SHRIEKER_SHRIEK 替代
                world.playSound(null, pos, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 0.25f, 1.0f);
            }
            world.playSound(null, pos, CozyHomeSounds.GRANDFATHER_CLOCK_MIDNIGHT.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
        }

        if (worldTime == 18360) {
            world.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.TRIGGERED, false));
            if (state.getBlock() instanceof GrandfatherClockBlock grandfatherClock
                    && grandfatherClock.getGrandfatherClockType() == GrandfatherClockBlock.GrandfatherClockType.OMINOUS) {
                // 1.20.1 无 VAULT_DEACTIVATE，用 SCULK_SHRIEKER_BREAK 替代
                world.playSound(null, pos, SoundEvents.SCULK_SHRIEKER_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }

        float pendulumCycleDuration = 40.0f;

        blockEntity.setLastPendulumAngle(blockEntity.getCurrentPendulumAngle());

        float pendulumAngle = (float) (Math.sin((blockEntity.getTicks() % pendulumCycleDuration)
                / pendulumCycleDuration * Math.PI * 2) * pendulumAmplitude);
        blockEntity.setCurrentPendulumAngle(pendulumAngle);

        if ((blockEntity.getLastPendulumAngle() > 0 && blockEntity.getCurrentPendulumAngle() <= 0) ||
                (blockEntity.getLastPendulumAngle() < 0 && blockEntity.getCurrentPendulumAngle() >= 0)) {
            world.playSound(null, pos, CozyHomeSounds.GRANDFATHER_CLOCK_TICK.get(), SoundSource.BLOCKS, 0.25f, 1.0f);
        }
    }
}
