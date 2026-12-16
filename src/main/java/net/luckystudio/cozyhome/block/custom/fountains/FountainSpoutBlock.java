package net.luckystudio.cozyhome.block.custom.fountains;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.luckystudio.cozyhome.init.CozyHomeSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FountainSpoutBlock extends FaceAttachedHorizontalDirectionalBlock {

    public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
    public static final BooleanProperty HAS_UNDER = ModProperties.HAS_UNDER;

    protected static final VoxelShape NORTH_WALL_SHAPE = Block.box(5, 10, 10, 11, 16, 16);
    protected static final VoxelShape SOUTH_WALL_SHAPE = Block.box(5, 10, 0, 11, 16, 6);
    protected static final VoxelShape WEST_WALL_SHAPE = Block.box(10, 10, 5, 16, 16, 11);
    protected static final VoxelShape EAST_WALL_SHAPE = Block.box(0, 10, 5, 6, 16, 11);
    protected static final VoxelShape FLOOR_SHAPE = Block.box(5, 0, 5, 11, 6, 11);
    protected static final VoxelShape CEILING_SHAPE = Block.box(5, 10, 5, 11, 16, 11);
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return simpleCodec(FountainSpoutBlock::new);
    }

    public FountainSpoutBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HAS_UNDER, false)
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTAINS, ContainsBlock.NONE)
                .setValue(FACE, AttachFace.WALL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        // 1.20.1 的 FaceAttachedHorizontalDirectionalBlock 未 override 本方法，FACING/FACE 需自行添加
        builder.add(FACING, FACE, CONTAINS, HAS_UNDER);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACE)) {
            case WALL -> switch (state.getValue(FACING)) {
                case EAST -> EAST_WALL_SHAPE;
                case WEST -> WEST_WALL_SHAPE;
                case SOUTH -> SOUTH_WALL_SHAPE;
                default -> NORTH_WALL_SHAPE;
            };
            case CEILING -> CEILING_SHAPE;
            default -> FLOOR_SHAPE;
        };
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        level.setBlock(pos, state
                .setValue(CONTAINS, determineContains(state, level, pos))
                .setValue(HAS_UNDER, hasUnder(state, level, pos)), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, 10);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canStay(level, pos, getConnectedDirection(state).getOpposite());
    }

    public static boolean canStay(LevelReader level, BlockPos pos, Direction direction) {
        BlockPos targetPos = pos.relative(direction);
        BlockState targetState = level.getBlockState(targetPos);
        return targetState.is(Blocks.WATER_CAULDRON)
                || targetState.is(Blocks.LAVA_CAULDRON)
                || targetState.is(Blocks.CAULDRON)
                || targetState.isFaceSturdy(level, targetPos, direction.getOpposite())
                || targetState.getBlock() instanceof FountainBlock;
    }

    private void elongate(Level level, BlockPos pos) {
        if (level.getBlockState(pos.below()).isAir()) {
            level.setBlock(pos.below(), CozyHomeBlocks.FALLING_LIQUID.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        level.scheduleTick(pos, this, 20);
        if (getConnectedDirection(state).getOpposite() == direction && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state
                .setValue(CONTAINS, determineContains(state, level, pos))
                .setValue(HAS_UNDER, hasUnder(state, level, pos));
    }

    private ContainsBlock determineContains(BlockState state, LevelAccessor level, BlockPos pos) {
        BlockPos targetPos = pos.relative(getConnectedDirection(state).getOpposite());
        BlockState targetState = level.getBlockState(targetPos);
        if (targetState.getBlock() instanceof FountainBlock) {
            if (targetState.getValue(CONTAINS) == ContainsBlock.WATER) return ContainsBlock.WATER;
            if (targetState.getValue(CONTAINS) == ContainsBlock.LAVA) return ContainsBlock.LAVA;
        } else if (targetState.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)) {
            if (targetState.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED)) {
                return ContainsBlock.WATER;
            }
        } else if (targetState.is(Blocks.WATER_CAULDRON)) {
            return ContainsBlock.WATER;
        } else if (targetState.is(Blocks.LAVA_CAULDRON)) {
            return ContainsBlock.LAVA;
        }
        return ContainsBlock.NONE;
    }

    private boolean hasUnder(BlockState state, LevelAccessor level, BlockPos pos) {
        BlockState stateBelow = level.getBlockState(pos.below());
        return state.getValue(FACE) != AttachFace.FLOOR
                && (stateBelow.isFaceSturdy(level, pos, Direction.UP) || stateBelow.getBlock() instanceof FountainBlock);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        ContainsBlock contents = state.getValue(CONTAINS);
        boolean isFloor = state.getValue(FACE) == AttachFace.FLOOR;
        boolean hasUnder = state.getValue(HAS_UNDER);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.1;
        double z = pos.getZ() + 0.5;

        if (isFloor) {
            switch (contents) {
                case LAVA -> level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
                case WATER -> {
                    level.addParticle(ParticleTypes.CLOUD, x, y, z, 0, 0.1, 0);
                    level.addParticle(ParticleTypes.SPLASH, x, pos.getY() + 2.1, z, 0, 0.1, 0);
                }
                default -> {
                }
            }
        } else if (hasUnder) {
            switch (contents) {
                case LAVA -> level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0, 0);
                case WATER -> {
                    level.playSound(null, pos, CozyHomeSounds.LIGHT_WATER_FLOW.get(), SoundSource.AMBIENT, 0.1f, 1);
                    level.addParticle(ParticleTypes.CLOUD, x, y, z, 0, 0, 0);
                    level.addParticle(ParticleTypes.SPLASH, x, y, z, 0, 0, 0);
                }
                default -> {
                }
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos posBehind = pos.relative(getConnectedDirection(state).getOpposite());
        BlockState stateBehind = level.getBlockState(posBehind);

        BlockPos posBelow = pos.below();
        BlockState stateBelow = level.getBlockState(posBelow);

        ContainsBlock contains = state.getValue(CONTAINS);

        // 尝试把液体从背后方块转移到下方方块
        if (contains != ContainsBlock.NONE && canPullLiquid(stateBehind) && canPourLiquidBelow(stateBelow)) {
            if (stateBelow.getBlock() instanceof FountainBlock) {
                level.setBlock(posBelow, stateBelow.setValue(CONTAINS, contains), Block.UPDATE_ALL);
            } else if (stateBelow.is(Blocks.CAULDRON)) {
                BlockState filledCauldron = contains == ContainsBlock.WATER
                        ? Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3)
                        : Blocks.LAVA_CAULDRON.defaultBlockState();
                level.setBlock(posBelow, filledCauldron, Block.UPDATE_ALL);
            }

            if (stateBehind.getBlock() instanceof FountainBlock) {
                level.setBlock(posBehind, stateBehind.setValue(CONTAINS, ContainsBlock.NONE), Block.UPDATE_ALL);
            } else if (stateBehind.is(Blocks.WATER_CAULDRON) || stateBehind.is(Blocks.LAVA_CAULDRON)) {
                level.setBlock(posBehind, Blocks.CAULDRON.defaultBlockState(), Block.UPDATE_ALL);
            }
        } else if (!ModBlockUtilities.isEntityObstructing(level, pos)
                && ModBlockUtilities.canPlaceBelow(level, pos)
                && contains != ContainsBlock.NONE) {
            elongate(level, pos);
        }
    }

    private boolean canPullLiquid(BlockState state) {
        Block block = state.getBlock();
        return block instanceof FountainBlock
                || (block == Blocks.WATER_CAULDRON && state.getValue(LayeredCauldronBlock.LEVEL) == 3)
                || block == Blocks.LAVA_CAULDRON;
    }

    private boolean canPourLiquidBelow(BlockState state) {
        Block block = state.getBlock();
        return (block instanceof FountainBlock && state.getValue(CONTAINS) == ContainsBlock.NONE)
                || block == Blocks.CAULDRON;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof LivingEntity) || level.getBlockState(entity.blockPosition()).is(this)) {
            if (state.getValue(CONTAINS) == ContainsBlock.WATER && entity.isOnFire()) {
                entity.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F,
                        1.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.4F);
                entity.extinguishFire();
            }
            if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
                entity.hurt(level.damageSources().lava(), 4.0F);
                entity.igniteForSeconds(3);
            }
        }
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.cozyhome.pours_liquid_from_liquid_holding_blocks_into_others").withStyle(ChatFormatting.GRAY));
    }
}
