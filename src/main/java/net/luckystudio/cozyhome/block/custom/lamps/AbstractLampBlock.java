package net.luckystudio.cozyhome.block.custom.lamps;

import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.VerticalLinearConnectionBlock;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.luckystudio.cozyhome.config.CozyHomeConfig;
import net.luckystudio.cozyhome.init.CozyHomeSounds;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class AbstractLampBlock extends BaseEntityBlock implements ConnectingBlock {

    public static final EnumProperty<VerticalLinearConnectionBlock> CONNECTION = ModProperties.VERTICAL_CONNECTION;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    protected AbstractLampBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(CONNECTION, VerticalLinearConnectionBlock.SINGLE)
                .setValue(FACING, Direction.NORTH)
                .setValue(LIT, false));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LampBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTION, FACING, LIT);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (level.getBlockState(pos.below()).getBlock() == this) {
            if (level.getBlockState(pos.below(2)).getBlock() == this) {
                return level.getBlockState(pos.below(2)).getValue(CONNECTION) != VerticalLinearConnectionBlock.MIDDLE;
            }
            return true;
        }
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        if (this.canSurvive(this.defaultBlockState(), level, pos)) {
            if (level.getBlockState(pos.below()).getBlock() == this) {
                BlockState below = level.getBlockState(pos.below());
                return this.defaultBlockState()
                        .setValue(CONNECTION, VerticalLinearConnectionBlock.HEAD)
                        .setValue(FACING, below.getValue(FACING))
                        .setValue(LIT, below.getValue(LIT));
            }
        }
        BlockState state = super.getStateForPlacement(ctx);
        return state == null ? null : state.setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        ModColorHandler.prefillClientBlockEntity(level, pos, state, stack);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof LampBlockEntity lampBlockEntity) {
            VerticalLinearConnectionBlock connection = state.getValue(CONNECTION);
            if (stack.getItem() instanceof DyeItem && CozyHomeConfig.allowDirectDye(player)) {
                return ModColorHandler.tryDye(lampBlockEntity, stack, player, level, pos, state)
                        ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            } else if (stack.is(this.asItem()) && hit.getDirection() == Direction.UP) {
                // 对着顶面手持同类灯 = 往上叠放，走默认放置流程
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            } else {
                state = state.cycle(LIT);
                float pitch = state.getValue(LIT) ? 1.0F : 0.8F;
                if (connection == VerticalLinearConnectionBlock.HEAD) {
                    level.setBlock(pos.below(), state, Block.UPDATE_ALL);
                    if (level.getBlockState(pos.below(2)).getBlock() == this) {
                        level.setBlock(pos.below(2), state, Block.UPDATE_ALL);
                    }
                } else if (connection == VerticalLinearConnectionBlock.MIDDLE) {
                    level.setBlock(pos.above(), state, Block.UPDATE_ALL);
                    level.setBlock(pos.below(), state, Block.UPDATE_ALL);
                } else if (connection == VerticalLinearConnectionBlock.TAIL) {
                    level.setBlock(pos.above(), state, Block.UPDATE_ALL);
                    if (level.getBlockState(pos.above(2)).getBlock() == this) {
                        level.setBlock(pos.above(2), state, Block.UPDATE_ALL);
                    }
                }
                level.setBlock(pos, state, Block.UPDATE_ALL);
                level.playSound(player, pos, CozyHomeSounds.LAMP_TOGGLE.get(), SoundSource.BLOCKS, 0.3F, pitch);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return this.canSurvive(state, level, pos)
                ? state.setValue(CONNECTION, VerticalLinearConnectionBlock.setVerticalConnection(state, level, pos))
                : Blocks.AIR.defaultBlockState();
    }

    @Override
    public boolean isMatchingBlock(BlockState targetState) {
        return targetState.getBlock() == this;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY));
        tooltip.add(CommonComponents.EMPTY);
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_hand").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.toggle_light")));
        tooltip.add(Component.translatable("tooltip.cozyhome.interact_with_dye").withStyle(ChatFormatting.GRAY));
        tooltip.add(ModScreenTexts.entry().append(Component.translatable("tooltip.cozyhome.sets_block_color")));
    }
}
