package net.luckystudio.cozyhome.block.custom.fountains;

import net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks.AbstractHorizontalConnectingBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FountainBlock extends AbstractHorizontalConnectingBlock {

    public static final EnumProperty<ContainsBlock> CONTAINS = ModProperties.CONTAINS;

    public static final VoxelShape TOP_PIECE = Block.box(0, 10, 0, 16, 16, 16);
    public static final VoxelShape TOP_PIECE_VOID = Block.box(2, 14, 2, 14, 16, 14);
    public static final VoxelShape TOP = Shapes.join(TOP_PIECE, TOP_PIECE_VOID, BooleanOp.ONLY_FIRST);
    public static final VoxelShape MIDDLE = Block.box(4, 2, 4, 12, 10, 12);
    public static final VoxelShape BASE = Block.box(2, 0, 2, 14, 2, 14);
    public static final VoxelShape SHAPE = Shapes.or(TOP, MIDDLE, BASE);

    public FountainBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(CONTAINS, ContainsBlock.NONE));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CONTAINS);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        ContainsBlock contents = state.getValue(CONTAINS);
        if (stack.is(Items.WATER_BUCKET)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            return changeState(state, ContainsBlock.WATER, SoundEvents.BUCKET_EMPTY, level, pos, player);
        } else if (stack.is(Items.LAVA_BUCKET)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
            return changeState(state, ContainsBlock.LAVA, SoundEvents.BUCKET_EMPTY_LAVA, level, pos, player);
        } else if (contents != ContainsBlock.NONE && stack.is(Items.BUCKET)) {
            if (contents == ContainsBlock.WATER) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
                return changeState(state, ContainsBlock.NONE, SoundEvents.BUCKET_FILL, level, pos, player);
            } else if (contents == ContainsBlock.LAVA) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.LAVA_BUCKET)));
                return changeState(state, ContainsBlock.NONE, SoundEvents.BUCKET_FILL_LAVA, level, pos, player);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static ItemInteractionResult changeState(BlockState state, ContainsBlock newContains, SoundEvent soundEvent, Level level, BlockPos pos, Player player) {
        if (state.getValue(CONTAINS) != newContains) {
            level.setBlock(pos, state.setValue(CONTAINS, newContains), Block.UPDATE_ALL);
            level.playSound(player, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    // 含岩浆时用岩浆流体的环境粒子逻辑
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
            Fluids.LAVA.defaultFluidState().animateTick(level, pos, random);
        }
    }

    // 岩浆烫伤站在上面的生物
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (state.getValue(CONTAINS) == ContainsBlock.LAVA && entity instanceof LivingEntity) {
            entity.hurt(level.damageSources().hotFloor(), 4.0F);
            entity.igniteForSeconds(3);
        }
        super.stepOn(level, pos, state, entity);
    }

    // 阻止生物寻路踩上去
    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    // 玩家破坏与爆炸破坏时把内容物洒出（对应 Fabric onBreak/onBroken）
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        spillLiquid(level, pos, state);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        spillLiquid(level, pos, state);
        super.onBlockExploded(state, level, pos, explosion);
    }

    private static void spillLiquid(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(CONTAINS) == ContainsBlock.WATER) {
            level.setBlock(pos, Fluids.FLOWING_WATER.defaultFluidState()
                    .setValue(FlowingFluid.LEVEL, 4).createLegacyBlock(), Block.UPDATE_ALL);
        }
        if (state.getValue(CONTAINS) == ContainsBlock.LAVA) {
            level.setBlock(pos, Fluids.FLOWING_LAVA.defaultFluidState()
                    .setValue(FlowingFluid.LEVEL, 4).createLegacyBlock(), Block.UPDATE_ALL);
        }
    }

    @Override
    public boolean isMatchingBlock(BlockState state, BlockState targetState) {
        return targetState.getBlock() instanceof FountainBlock
                && targetState.hasProperty(CONTAINS) && state.hasProperty(CONTAINS)
                && targetState.getValue(CONTAINS) == state.getValue(CONTAINS);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(CommonComponents.EMPTY);
        tooltip.add(Component.translatable("tooltip.cozyhome.block.can_hold").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("block.minecraft.water")));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("block.minecraft.lava")));
    }
}
