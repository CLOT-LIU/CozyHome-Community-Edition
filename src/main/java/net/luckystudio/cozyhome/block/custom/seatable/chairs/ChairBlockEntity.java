package net.luckystudio.cozyhome.block.custom.seatable.chairs;

import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

// 参考原版饰纹陶罐的做法
public class ChairBlockEntity extends SeatWithCushionBlockEntity {

    public ChairBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.CHAIR_BLOCK_ENTITY.get(), pos, state);
    }
}
