package net.luckystudio.cozyhome.block.custom;

import net.luckystudio.cozyhome.block.custom.fountains.FountainSpoutBlock;
import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 喷泉下落液体的临时方块（对应 Fabric FallingLiquidBlock）。 */
public class FallingLiquidBlock extends Block {

    public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
    public static final BooleanProperty HAS_UNDER = ModProperties.HAS_UNDER;

    public FallingLiquidBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(CONTAINS, ContainsBlock.NONE)
                .setValue(HAS_UNDER, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONTAINS, HAS_UNDER);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.setBlock(pos, state
                .setValue(CONTAINS, determineContains(level, pos))
                .setValue(HAS_UNDER, hasUnder(level, pos)), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, 10);
        super.onPlace(state, level, pos, oldState, movedByPiston);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        level.scheduleTick(pos, this, 10);
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (!canStay(state, level, pos)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        } else if (!ModBlockUtilities.isEntityObstructing(level, pos) && ModBlockUtilities.canPlaceBelow(level, pos)) {
            level.setBlock(pos.below(), CozyHomeBlocks.FALLING_LIQUID.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(CONTAINS, determineContains(level, pos))
                .setValue(HAS_UNDER, hasUnder(level, pos));
    }

    private static boolean canStay(BlockState state, Level level, BlockPos pos) {
        BlockPos posAbove = pos.above();
        BlockState stateAbove = level.getBlockState(posAbove);
        return (stateAbove.getBlock() instanceof FountainSpoutBlock || stateAbove.getBlock() instanceof FallingLiquidBlock)
                && stateAbove.getValue(CONTAINS) == state.getValue(CONTAINS);
    }

    private ContainsBlock determineContains(LevelAccessor level, BlockPos pos) {
        BlockPos posAbove = pos.above();
        BlockState stateAbove = level.getBlockState(posAbove);
        if (stateAbove.hasProperty(CONTAINS)) {
            ContainsBlock containsAbove = stateAbove.getValue(CONTAINS);
            if (containsAbove == ContainsBlock.LAVA) return ContainsBlock.LAVA;
            if (containsAbove == ContainsBlock.WATER) return ContainsBlock.WATER;
        }
        return ContainsBlock.NONE;
    }

    private boolean hasUnder(LevelAccessor level, BlockPos pos) {
        BlockState stateBelow = level.getBlockState(pos.below());
        return stateBelow.isFaceSturdy(level, pos, Direction.UP);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(HAS_UNDER)) {
            if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
                level.addParticle(ParticleTypes.SMOKE,
                        pos.getX() + 0.5,
                        pos.getY() + 0.1,
                        pos.getZ() + 0.5,
                        0, 0, 0);
                return;
            }
            if (state.getValue(CONTAINS) == ContainsBlock.WATER) {
                level.addParticle(ParticleTypes.CLOUD,
                        pos.getX() + 0.5,
                        pos.getY() + 0.1,
                        pos.getZ() + 0.5,
                        0, 0, 0);
                level.addParticle(ParticleTypes.SPLASH,
                        pos.getX() + 0.5,
                        pos.getY() + 0.1,
                        pos.getZ() + 0.5,
                        0, 0, 0);
            }
        }
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        float aboveEntity = ((float) entity.getY()) + entity.getBbHeight();
        if (!(entity instanceof LivingEntity) || level.getBlockState(entity.blockPosition()).is(this)) {
            if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
                entity.hurt(level.damageSources().lava(), 4.0F);
                entity.setSecondsOnFire(3);
                level.addParticle(ParticleTypes.SMOKE,
                        pos.getX() + 0.5,
                        aboveEntity,
                        pos.getZ() + 0.5,
                        0, 0, 0);
            }
            if (state.getValue(CONTAINS) == ContainsBlock.WATER) {
                if (entity.isOnFire()) {
                    entity.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F,
                            1.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.4F);
                    entity.extinguishFire();
                }
                level.addParticle(ParticleTypes.SPLASH,
                        pos.getX() + 0.5,
                        aboveEntity,
                        pos.getZ() + 0.5,
                        0, 0, 0);
            }
        }
        super.entityInside(state, level, pos, entity);
    }
}
