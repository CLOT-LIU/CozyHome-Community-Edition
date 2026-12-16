package net.luckystudio.cozyhome.block.custom.horizontal_connecting_blocks;

import net.luckystudio.cozyhome.block.util.interfaces.Strippable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LargeStumpBlock extends AbstractHorizontalConnectingBlock implements Strippable {

    public static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 14, 16),
            Block.box(1, 14, 1, 15, 16, 15));

    public LargeStumpBlock(Properties settings) {
        super(settings);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        InteractionResult result = Strippable.onUseWithItem(stack, state, world, pos, player, hand);
        if (result.consumesAction()) return ItemInteractionResult.sidedSuccess(world.isClientSide);
        return super.useItemOn(stack, state, world, pos, player, hand, hit);
    }
}
