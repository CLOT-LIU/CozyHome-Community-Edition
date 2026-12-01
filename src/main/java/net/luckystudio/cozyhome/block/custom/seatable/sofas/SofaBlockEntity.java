package net.luckystudio.cozyhome.block.custom.seatable.sofas;

import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class SofaBlockEntity extends SeatWithCushionBlockEntity {

    public SofaBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.SOFA_BLOCK_ENTITY.get(), pos, state);
    }
}
