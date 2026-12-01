package net.luckystudio.cozyhome.block.custom.dye_vat;

import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DyeVatBlockEntity extends AbstractWaterHoldingBlockEntity {
    public DyeVatBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.DYE_VAT_BLOCK_ENTITY.get(), pos, state);
    }
}
