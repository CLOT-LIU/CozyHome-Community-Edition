package net.luckystudio.cozyhome.block.custom.seatable.couches;

import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class CouchBlockEntity extends SeatWithCushionBlockEntity {

    public CouchBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.COUCH_BLOCK_ENTITY.get(), pos, state);
    }
}
