package net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink;

import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class SinkBlockEntity extends AbstractWaterHoldingBlockEntity {
    public SinkBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.SINK_BLOCK_ENTITY.get(), pos, state);
    }
}
