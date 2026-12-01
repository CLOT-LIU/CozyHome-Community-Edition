package net.luckystudio.cozyhome.block.util.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public interface Strippable {

    static Block getStrippedVersion(BlockState state) {
        ResourceLocation originalBlockId = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (originalBlockId == null) return Blocks.AIR;
        @SuppressWarnings("removal")
        ResourceLocation strippedBlockId = ResourceLocation.fromNamespaceAndPath(originalBlockId.getNamespace(), "stripped_" + originalBlockId.getPath());
        Block strippedBlock = ForgeRegistries.BLOCKS.getValue(strippedBlockId);
        return strippedBlock == null ? Blocks.AIR : strippedBlock;
    }

    static InteractionResult onUseWithItem(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand) {
        Block strippedBlock = getStrippedVersion(state);
        if (strippedBlock != Blocks.AIR) {
            ItemStack itemStack = player.getItemInHand(hand);
            if (itemStack.getItem() instanceof AxeItem) {
                if (!world.isClientSide) {
                    world.setBlock(pos, strippedBlock.withPropertiesOf(state), 11);
                    world.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1, 1);
                    itemStack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
