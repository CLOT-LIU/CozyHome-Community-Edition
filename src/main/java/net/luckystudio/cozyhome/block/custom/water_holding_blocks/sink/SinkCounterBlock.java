package net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink;
import net.minecraft.world.level.block.BaseEntityBlock;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SinkCounterBlock extends AbstractSinkBlock implements WaterHoldingBlock {
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SinkCounterBlock::new);
    }

    public SinkCounterBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SinkBlockEntity(pos, state);
    }

    /**
     * 选择/轮廓箱用完整外形。槽心是空的，若选择箱也掏空，玩家对着槽心右键时射线会直接穿过，
     * use() 根本不会被调用（表现就是"怎么点都没反应"）。
     */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return getFullShape(state);
    }

    /** 碰撞箱保持掏空，维持原来的站立/放置行为。 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.join(getFullShape(state), Block.box(3, 2, 3, 13, 16, 13), BooleanOp.ONLY_FIRST);
    }

    private static VoxelShape getFullShape(BlockState state) {
        Direction direction = state.getValue(FACING);

        VoxelShape topShape = Block.box(0, 12, 0, 16, 16, 16);

        VoxelShape bottom = switch (direction) {
            case NORTH -> Block.box(0, 0, 0, 16, 12, 14);
            case SOUTH -> Block.box(0, 0, 2, 16, 12, 16);
            case EAST -> Block.box(2, 0, 0, 16, 12, 16);
            case WEST -> Block.box(0, 0, 0, 14, 12, 16);
            default -> Shapes.empty();
        };

        return Shapes.or(topShape, bottom);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.cozyhome.pulls_water_from").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.behind")));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.below")));
    }

    @Override
    public List<Direction> getDirectionsToPull(BlockState state) {
        List<Direction> directions = new ArrayList<>(super.getDirectionsToPull(state));
        directions.add(Direction.DOWN);
        return directions;
    }
}
