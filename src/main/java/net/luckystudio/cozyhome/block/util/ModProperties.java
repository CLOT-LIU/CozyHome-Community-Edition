package net.luckystudio.cozyhome.block.util;

import net.luckystudio.cozyhome.block.util.enums.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

public class ModProperties {

    public static final EnumProperty<HorizontalLinearConnectionBlock> HORIZONTAL_CONNECTION = EnumProperty.create("horizontal_connection", HorizontalLinearConnectionBlock.class);
    public static final EnumProperty<AdvancedHorizontalLinearConnectionBlock> ADVANCED_HORIZONTAL_CONNECTION = EnumProperty.create("advanced_horizontal_connection", AdvancedHorizontalLinearConnectionBlock.class);
    public static final EnumProperty<VerticalLinearConnectionBlock> VERTICAL_CONNECTION = EnumProperty.create("vertical_connection", VerticalLinearConnectionBlock.class);
    public static final EnumProperty<VerticalWithExtraConnectionBlock> VERTICAL_WITH_EXTRA_CONNECTION = EnumProperty.create("vertical_with_extra_connection", VerticalWithExtraConnectionBlock.class);
    public static final EnumProperty<TripleTallBlock> TRIPLE_TALL_BLOCK = EnumProperty.create("part", TripleTallBlock.class);
    public static final EnumProperty<ContainsBlock> CONTAINS = EnumProperty.create("contains", ContainsBlock.class);

    public static final BooleanProperty HAS_UNDER = BooleanProperty.create("has_under");
    public static final BooleanProperty NORTH_EAST = BooleanProperty.create("north_east");
    public static final BooleanProperty NORTH_WEST = BooleanProperty.create("north_west");
    public static final BooleanProperty SOUTH_EAST = BooleanProperty.create("south_east");
    public static final BooleanProperty SOUTH_WEST = BooleanProperty.create("south_west");
    public static final BooleanProperty TUCKED = BooleanProperty.create("tucked");

    /** 灯笼的四个水平朝向（0~3），对应 4 套旋转模型。 */
    public static final IntegerProperty OMNI_ROTATION = IntegerProperty.create("omni_rotation", 0, 3);

    public static final IntegerProperty FILLED_LEVEL_0_2 = IntegerProperty.create("level", 0, 2);
    public static final IntegerProperty FILLED_LEVEL_0_3 = IntegerProperty.create("level", 0, 3);
    public static final IntegerProperty FILLED_LEVEL_0_5 = IntegerProperty.create("level", 0, 5);
    public static final EnumProperty<DoubleLongPart> DOUBLE_LONG_PART = EnumProperty.create("part", DoubleLongPart.class);

    public static float setSeatRotationFromFacing(BlockState state) {
        net.minecraft.core.Direction facing = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        return switch (facing) {
            case NORTH -> 180;
            case EAST -> 270;
            case WEST -> 90;
            default -> 0;
        };
    }

    public static float setSeatRotationFromShape(BlockState state) {
        net.minecraft.world.level.block.state.properties.StairsShape stairShape = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.STAIRS_SHAPE);
        net.minecraft.core.Direction facing = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        return switch (stairShape) {
            case INNER_LEFT, OUTER_LEFT -> switch (facing) {
                case NORTH -> 135;
                case EAST -> 225;
                case WEST -> 45;
                default -> 315;
            };
            case INNER_RIGHT, OUTER_RIGHT -> switch (facing) {
                case NORTH -> 225;
                case EAST -> 315;
                case WEST -> 135;
                default -> 45;
            };
            default -> setSeatRotationFromFacing(state);
        };
    }

    public static float setSeatRotationFromRotation(BlockState state) {
        int rotation = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16);
        return net.minecraft.util.Mth.wrapDegrees(rotation * 22.5f) + 180;
    }

    /** 对应 Fabric setStairShapeNoFlip：只按朝向算楼梯形状，不翻转左右。 */
    public static net.minecraft.world.level.block.state.properties.StairsShape setStairShapeNoFlip(
            BlockState state, net.minecraft.world.level.BlockGetter world, net.minecraft.core.BlockPos pos) {
        net.minecraft.core.Direction direction = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockState blockState = world.getBlockState(pos.relative(direction));
        if (state.getBlock() instanceof net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock connectingBlock) {
            if (connectingBlock.isMatchingBlock(blockState)) {
                net.minecraft.core.Direction direction2 = blockState.getValue(BlockStateProperties.HORIZONTAL_FACING);
                if (direction2.getAxis() != state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis()) {
                    if (direction2 == direction.getCounterClockWise()) {
                        return net.minecraft.world.level.block.state.properties.StairsShape.OUTER_LEFT;
                    }
                    return net.minecraft.world.level.block.state.properties.StairsShape.OUTER_RIGHT;
                }
            }
            BlockState blockState2 = world.getBlockState(pos.relative(direction.getOpposite()));
            if (connectingBlock.isMatchingBlock(blockState2)) {
                net.minecraft.core.Direction direction3 = blockState2.getValue(BlockStateProperties.HORIZONTAL_FACING);
                if (direction3.getAxis() != state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis()) {
                    if (direction3 == direction.getCounterClockWise()) {
                        return net.minecraft.world.level.block.state.properties.StairsShape.INNER_LEFT;
                    }
                    return net.minecraft.world.level.block.state.properties.StairsShape.INNER_RIGHT;
                }
            }
        }
        return net.minecraft.world.level.block.state.properties.StairsShape.STRAIGHT;
    }
}
