package net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub;

import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BathTubBlockEntity extends AbstractWaterHoldingBlockEntity {

    public BathTubBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.BATHTUB_BLOCK_ENTITY.get(), pos, state);
    }

    /**
     * 浴缸横跨两格，只有后半格（靠水龙头一侧）负责抽水，避免两格各抽一次。
     * 注意 ticker 必须无条件注册：Forge 只在方块实体创建时调用一次 getTicker，
     * 若那时按 TRIGGERED 判断返回 null，之后开关打开也不会有任何 tick。
     */
    public static void tick(Level world, BlockPos pos, BlockState state, BathTubBlockEntity blockEntity) {
        if (state.getValue(BathTubBlock.PART) != DoubleLongPart.BACK) return;
        AbstractWaterHoldingBlockEntity.tick(world, pos, state, blockEntity);
    }
}
