package net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.enums.DoubleLongPart;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// 移植自 Fabric 版 BathTubBlock（参考 BedBlock 的双格结构）
public class BathTubBlock extends BaseEntityBlock implements SimpleWaterloggedBlock, SeatBlock, WaterHoldingBlock {

    public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;
    public static final EnumProperty<DoubleLongPart> PART = ModProperties.DOUBLE_LONG_PART;
    public static final IntegerProperty LEVEL = ModProperties.FILLED_LEVEL_0_2;

    // 共 8 种组合：4 个朝向 * 2 个部分
    private static final VoxelShape[] SHAPES = new VoxelShape[8];
    private static final VoxelShape[] FULL_SHAPES = new VoxelShape[8];

    static {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (DoubleLongPart part : DoubleLongPart.values()) {
                int index = getShapeIndex(direction, part);
                SHAPES[index] = createShape(direction, part);
                FULL_SHAPES[index] = createBaseShape(direction, part);
            }
        }
    }
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(BathTubBlock::new);
    }

    public BathTubBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(TRIGGERED, false)
                .setValue(WATERLOGGED, false)
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTAINS, ContainsBlock.NONE)
                .setValue(PART, DoubleLongPart.FRONT)
                .setValue(LEVEL, 0));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BathTubBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRIGGERED, WATERLOGGED, FACING, CONTAINS, PART, LEVEL);
    }

    /**
     * 选择/轮廓箱用完整外形。缸内是空的，若选择箱也掏空，玩家对着缸内右键（最自然的取水/倒水位置）
     * 射线会直接穿过，use() 根本不会被调用。
     */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return FULL_SHAPES[getShapeIndex(state.getValue(FACING), state.getValue(PART))];
    }

    /** 碰撞箱保持掏空，维持原来的站立/放置行为。 */
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPES[getShapeIndex(state.getValue(FACING), state.getValue(PART))];
    }

    private static int getShapeIndex(Direction facing, DoubleLongPart part) {
        return facing.get2DDataValue() + (part == DoubleLongPart.BACK ? 4 : 0);
    }

    private static VoxelShape createBaseShape(Direction facing, DoubleLongPart part) {
        boolean front = part == DoubleLongPart.FRONT;

        VoxelShape topShape = Block.box(0, 10, 0, 16, 12, 16);

        int minX = 1, maxX = 15, minZ = 1, maxZ = 15;
        switch (facing) {
            case WEST -> {
                if (front) minX = 0;
                else maxX = 16;
            }
            case EAST -> {
                if (front) maxX = 16;
                else minX = 0;
            }
            case NORTH -> {
                if (front) minZ = 0;
                else maxZ = 16;
            }
            case SOUTH -> {
                if (front) maxZ = 16;
                else minZ = 0;
            }
        }

        return Shapes.or(
                topShape,
                Block.box(minX, 1, minZ, maxX, 10, maxZ)
        );
    }

    private static VoxelShape createShape(Direction facing, DoubleLongPart part) {
        boolean front = part == DoubleLongPart.FRONT;

        VoxelShape baseShape = createBaseShape(facing, part);

        int holeMinX = 2, holeMaxX = 14, holeMinZ = 2, holeMaxZ = 14;
        switch (facing) {
            case WEST -> {
                if (front) holeMinX = 0;
                else holeMaxX = 16;
            }
            case EAST -> {
                if (front) holeMaxX = 16;
                else holeMinX = 0;
            }
            case NORTH -> {
                if (front) holeMinZ = 0;
                else holeMaxZ = 16;
            }
            case SOUTH -> {
                if (front) holeMaxZ = 16;
                else holeMinZ = 0;
            }
        }

        VoxelShape holeShape = Block.box(holeMinX, 2, holeMinZ, holeMaxX, 12, holeMaxZ);
        return Shapes.join(baseShape, holeShape, BooleanOp.ONLY_FIRST);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (direction == getDirectionTowardsOtherPart(state.getValue(PART), state.getValue(FACING))) {
            return neighborState.is(this) && neighborState.getValue(PART) != state.getValue(PART)
                    ? state
                    : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    private static Direction getDirectionTowardsOtherPart(DoubleLongPart part, Direction direction) {
        return part == DoubleLongPart.FRONT ? direction : direction.getOpposite();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Item item = stack.getItem();
        ContainsBlock contents = state.getValue(CONTAINS);
        int level = state.getValue(LEVEL);

        // 潜行时对后半部分（水龙头）切换抽水开关
        if (player.isShiftKeyDown()) {
            BlockState stateToRun = state.getValue(PART) == DoubleLongPart.BACK ? state : getOtherPartState(state, world, pos);
            BlockPos posToRun = state.getValue(PART) == DoubleLongPart.BACK ? pos : getOtherPartPos(state, pos);
            return WaterHoldingBlock.toggleSwitch(stateToRun, world, posToRun, player);
        }

        // --- 0. Supplementaries 肥皂联动 ---
        if (WaterHoldingBlock.trySoup(item, world, pos, player, hand, contents)) {
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        }

        // --- 1. 用空桶从浴缸取液体 ---
        if (item == Items.BUCKET && level >= 1) {
            ItemStack filledBucket = contents == ContainsBlock.WATER ? new ItemStack(Items.WATER_BUCKET) : new ItemStack(Items.LAVA_BUCKET);
            SoundEvent soundEvent = contents == ContainsBlock.WATER ? SoundEvents.BUCKET_FILL : SoundEvents.BUCKET_FILL_LAVA;
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filledBucket));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (level - 1 == 0) {
                world.setBlock(pos, state.setValue(LEVEL, 0).setValue(CONTAINS, ContainsBlock.NONE), 3);
                world.setBlock(getOtherPartPos(state, pos), getOtherPartState(state, world, pos).setValue(LEVEL, 0).setValue(CONTAINS, ContainsBlock.NONE), 3);
            } else {
                world.setBlock(pos, state.setValue(LEVEL, level - 1), 3);
                world.setBlock(getOtherPartPos(state, pos), getOtherPartState(state, world, pos).setValue(LEVEL, level - 1), 3);
            }
            world.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        }

        // --- 2. 向浴缸倒入水/岩浆桶 ---
        if ((item == Items.WATER_BUCKET || item == Items.LAVA_BUCKET) && level < 2) {
            ContainsBlock newContents = item == Items.WATER_BUCKET ? ContainsBlock.WATER : ContainsBlock.LAVA;

            // 禁止混合液体，改为坐下
            if (contents != ContainsBlock.NONE && contents != newContents) {
                return SeatBlock.sitDown(state, world, pos, player);
            }

            SoundEvent soundEvent = newContents == ContainsBlock.WATER ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_EMPTY_LAVA;
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlock(pos, state.setValue(LEVEL, level + 1).setValue(CONTAINS, newContents), 3);
            world.setBlock(getOtherPartPos(state, pos), getOtherPartState(state, world, pos).setValue(LEVEL, level + 1).setValue(CONTAINS, newContents), 3);
            world.playSound(null, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            world.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        }
        return SeatBlock.sitDown(state, world, pos, player);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        // 不能在这里按 TRIGGERED 过滤：Forge 只在方块实体创建时调用一次 getTicker，
        // 那时开关必然是关的，返回 null 会导致之后打开开关也永远不 tick。
        return createTickerHelper(type, CozyHomeBlockEntities.BATHTUB_BLOCK_ENTITY.get(), BathTubBlockEntity::tick);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        super.animateTick(state, world, pos, random);
        if (state.getValue(CONTAINS) == ContainsBlock.WATER && state.getValue(LEVEL) > 0) {
            if (world.getBlockState(pos.below()).getBlock() == Blocks.MAGMA_BLOCK) {
                float randomOffset = (float) (Math.random() * 0.5 - 0.25);
                world.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5 + randomOffset, pos.getY() + getLiquidLevelHeight(state), pos.getZ() + 0.5 + randomOffset, 0.0, 0.0, 0.0);
                world.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, pos.getX() + 0.5 + randomOffset, pos.getY() + getLiquidLevelHeight(state), pos.getZ() + 0.5 + randomOffset, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            SeatBlock.removeSeatEntities(level, pos);
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    /** 创造模式挖掘一律不掉落：双半方块会连带破坏另一半，容易产生误掉。 */
    @Override
    public java.util.List<net.minecraft.world.item.ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        net.minecraft.world.entity.Entity entity =
                params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY);
        if (entity instanceof Player player && player.isCreative()) {
            return java.util.List.of();
        }
        return super.getDrops(state, params);
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        // 创造模式：无论挖的是哪一半，都先静默移除另一半，否则它会经 updateShape 掉落物品
        if (!world.isClientSide && (player == null || player.isCreative())) {
            DoubleLongPart tubPart = state.getValue(PART);
            BlockPos blockPos = pos.relative(getDirectionTowardsOtherPart(tubPart, state.getValue(FACING)));
            BlockState blockState = world.getBlockState(blockPos);
            // 两次移除都带 UPDATE_KNOWN_SHAPE：跳过邻居形状更新，
            // 从而不触发任何 updateShape → destroyBlock(true) 掉落路径（该路径 entity 为 null，getDrops 拦不住）
            int silentRemove = Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE;
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), silentRemove);
            if (blockState.is(this) && blockState.getValue(PART) != tubPart) {
                world.setBlock(blockPos, Blocks.AIR.defaultBlockState(), silentRemove);
                world.levelEvent(player, 2001, blockPos, Block.getId(blockState));
            }
        }
        return super.playerWillDestroy(world, pos, state, player);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction direction = ctx.getHorizontalDirection();
        BlockPos blockPos = ctx.getClickedPos();
        BlockPos blockPos2 = blockPos.relative(direction);
        Level world = ctx.getLevel();
        return world.getBlockState(blockPos2).canBeReplaced(ctx) && world.getWorldBorder().isWithinBounds(blockPos2)
                ? this.defaultBlockState().setValue(FACING, direction)
                : null;
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);
        if (!world.isClientSide) {
            BlockPos backPos = pos.relative(state.getValue(FACING));
            // 检查后半格是否为水源
            FluidState backFluid = world.getFluidState(backPos);
            boolean isWater = backFluid.getType() == Fluids.WATER && backFluid.isSource();
            BlockState backState = state
                    .setValue(PART, DoubleLongPart.BACK)
                    .setValue(WATERLOGGED, isWater);
            world.setBlock(backPos, backState, Block.UPDATE_ALL);
            world.updateNeighborsAt(pos, Blocks.AIR);
            state.updateNeighbourShapes(world, pos, Block.UPDATE_ALL);
        }
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
        return ModProperties.setSeatRotationFromFacing(state) + (state.getValue(PART) == DoubleLongPart.FRONT ? 0 : 180);
    }

    @Override
    public float getSeatHeight(BlockState state) {
        return 0.2f;
    }

    public static BlockPos getOtherPartPos(BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return state.getValue(PART) == DoubleLongPart.FRONT ? pos.relative(facing) : pos.relative(facing.getOpposite());
    }

    public static BlockState getOtherPartState(BlockState state, Level world, BlockPos pos) {
        return world.getBlockState(getOtherPartPos(state, pos));
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand_while_sneaking").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.toggle_switch")));
        tooltip.add(Component.translatable("tooltip.cozyhome.pulls_water_from").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.behind")));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public float getLiquidLevelHeight(BlockState state) {
        int level = state.getValue(LEVEL);
        return switch (level) {
            case 0 -> 0.125f;
            case 1 -> 0.5f;
            case 2 -> 0.6875f;
            default -> throw new IllegalStateException("Unexpected value: " + level);
        };
    }

    @Override
    public List<Direction> getDirectionsToPull(BlockState state) {
        Direction behind = state.getValue(FACING);
        return List.of(behind);
    }

    @Override
    public boolean isFull(BlockState state) {
        return state.getValue(LEVEL) == 2;
    }

    @Override
    public void addLiquid(BlockState state, Level world, BlockPos pos, BlockPos liquidPos) {
        int level = state.getValue(LEVEL);
        int newLevel = Math.min(2, level + 1); // 保证 level 不超过 2

        BlockState pullState = world.getBlockState(liquidPos);
        ContainsBlock contains = ContainsBlock.NONE;

        // 抽入 1 格水，不消耗水源（用 Fluid 实例判断，避免整合包把流体标签搞坏）
        if (WaterHoldingBlock.isWater(pullState.getFluidState())
                || pullState.hasProperty(BlockStateProperties.WATERLOGGED) && pullState.getValue(BlockStateProperties.WATERLOGGED)) {
            contains = ContainsBlock.WATER;
        }

        // 抽入 1 格岩浆并消耗岩浆源
        if (WaterHoldingBlock.isLava(pullState.getFluidState())) {
            world.setBlock(liquidPos, Blocks.AIR.defaultBlockState(), 3);
            contains = ContainsBlock.LAVA;
        }

        // 从炼药锅抽水并降低锅水位
        if (pullState.getBlock() == Blocks.WATER_CAULDRON) {
            world.setBlock(liquidPos, Blocks.CAULDRON.defaultBlockState(), 3);
            contains = ContainsBlock.WATER;
        }

        // 从炼药锅抽岩浆并清空锅
        if (pullState.getBlock() == Blocks.LAVA_CAULDRON) {
            world.setBlock(liquidPos, Blocks.CAULDRON.defaultBlockState(), 3);
            contains = ContainsBlock.LAVA;
        }
        world.setBlock(pos, state.setValue(LEVEL, newLevel).setValue(CONTAINS, contains), 3);
        world.setBlock(getOtherPartPos(state, pos), getOtherPartState(state, world, pos).setValue(LEVEL, newLevel).setValue(CONTAINS, contains), 3);
    }

    @Override
    public void removeLiquid(BlockState state, Level world, BlockPos pos) {
        int level = state.getValue(LEVEL);
        int newLevel = Math.max(0, level - 1); // 保证 level 不低于 0
        ContainsBlock contains = newLevel == 0 ? ContainsBlock.NONE : state.getValue(CONTAINS);
        world.setBlock(pos, state.setValue(LEVEL, newLevel).setValue(CONTAINS, contains), 3);
        world.setBlock(getOtherPartPos(state, pos), getOtherPartState(state, world, pos).setValue(LEVEL, newLevel).setValue(CONTAINS, contains), 3);
        world.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        world.gameEvent(null, GameEvent.BLOCK_CHANGE, getOtherPartPos(state, pos));
    }

    @Override
    public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        if (entity instanceof LivingEntity) {
            if (!world.isClientSide && (entity.xOld != entity.getX() || entity.zOld != entity.getZ())) {
                if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
                    entity.makeStuckInBlock(state, new Vec3(0.8F, 0.75, 0.8F));
                    entity.hurt(entity.damageSources().lava(), 3.0F);
                    entity.igniteForSeconds(2);
                } else if (state.getValue(CONTAINS) == ContainsBlock.WATER && entity.isOnFire()) {
                    entity.clearFire();
                    if (entity.mayInteract(world, pos)) {
                        removeLiquid(state, world, pos);
                    }
                }
            }
        }
    }
}
