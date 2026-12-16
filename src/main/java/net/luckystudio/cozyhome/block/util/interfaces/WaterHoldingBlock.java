package net.luckystudio.cozyhome.block.util.interfaces;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.AbstractWaterHoldingBlockEntity;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface WaterHoldingBlock {

    float getLiquidLevelHeight(BlockState state);

    List<Direction> getDirectionsToPull(BlockState state);

    boolean isFull(BlockState state);

    void addLiquid(BlockState state, Level world, BlockPos pos, BlockPos liquidPos);

    void removeLiquid(BlockState state, Level world, BlockPos pos);

    /**
     * 直接比较 Fluid 实例，不要用 FluidTags.WATER/LAVA：
     * 只要整合包里任意一个模组引用了不存在的流体（例如 manors_bounty 的 tutorial_mod:sewage），
     * 1.20.1 的 TagLoader 会让整条 minecraft:water 标签加载失败，之后所有 is(FluidTags.WATER)
     * 对真正的水方块也返回 false，表现为"一滴水都吸不上"。
     */
    static boolean isWater(FluidState fluid) {
        return fluid.getType() == Fluids.WATER || fluid.getType() == Fluids.FLOWING_WATER;
    }

    static boolean isLava(FluidState fluid) {
        return fluid.getType() == Fluids.LAVA || fluid.getType() == Fluids.FLOWING_LAVA;
    }

    static boolean isLiquidSource(BlockState state) {
        return isWater(state.getFluidState())
                || isLava(state.getFluidState())
                || state.getBlock() == Blocks.WATER_CAULDRON
                || state.getBlock() == Blocks.LAVA_CAULDRON;
    }

    /**
     * 按 getDirectionsToPull 的顺序检查紧邻的那一格是否有液体源（与 Fabric 版 pullingDirection 一致，只看 1 格）。
     * 找到返回其位置，否则返回 null。
     */
    @Nullable
    static BlockPos findLiquid(BlockState state, Level world, BlockPos pos) {
        if (!(state.getBlock() instanceof WaterHoldingBlock waterHoldingBlock)) return null;
        for (Direction direction : waterHoldingBlock.getDirectionsToPull(state)) {
            BlockPos liquidPos = pos.relative(direction);
            if (isLiquidSource(world.getBlockState(liquidPos))) return liquidPos;
        }
        return null;
    }

    static boolean trySoup(Item item, Level world, BlockPos pos, Player player, InteractionHand hand, ContainsBlock contents) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        if (id == null) return false;
        boolean isSupplementariesSoap = id.toString().equals("supplementaries:soap");
        if (isSupplementariesSoap) {
            if (world.getBlockEntity(pos) instanceof AbstractWaterHoldingBlockEntity blockEntity && contents == ContainsBlock.WATER) {
                blockEntity.soupTime = blockEntity.soupTime + 200;
                if (!player.getAbilities().instabuild) {
                    player.getItemInHand(hand).shrink(1);
                }
                return true;
            } else {
                player.displayClientMessage(Component.translatable("message.cozyhome.needs_liquid"), true);
            }
        }
        return false;
    }

    static ItemInteractionResult toggleSwitch(BlockState state, Level world, BlockPos pos, Player player) {
        if (!(state.getBlock() instanceof WaterHoldingBlock waterHoldingBlock)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!player.isShiftKeyDown()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!world.isClientSide) {
            CozyHomeMod.LOGGER.info("[cozyhome] toggle attempt pos={} triggered={} state={}",
                    pos, state.getValue(BlockStateProperties.TRIGGERED), state);
        }

        // 已经开着：随时可以关掉
        if (state.getValue(BlockStateProperties.TRIGGERED)) {
            world.setBlock(pos, state.setValue(BlockStateProperties.TRIGGERED, false), Block.UPDATE_ALL);
            playSwitchSound(world, pos, false);
            return ItemInteractionResult.SUCCESS;
        }

        // 打开前必须能取到液体
        BlockPos liquidPos = findLiquid(state, world, pos);
        if (!world.isClientSide) {
            CozyHomeMod.LOGGER.info("[cozyhome] toggle liquid={} full={}",
                    liquidPos, waterHoldingBlock.isFull(state));
        }
        if (liquidPos == null) {
            if (!world.isClientSide) {
                player.displayClientMessage(Component.translatable("message.cozyhome.needs_liquid"), true);
            }
            return ItemInteractionResult.SUCCESS;
        }

        if (waterHoldingBlock.isFull(state)) {
            if (!world.isClientSide) {
                player.displayClientMessage(Component.translatable("message.cozyhome.full"), true);
            }
            return ItemInteractionResult.SUCCESS;
        }

        world.setBlock(pos, state.setValue(BlockStateProperties.TRIGGERED, true), Block.UPDATE_ALL);
        playSwitchSound(world, pos, true);
        if (!world.isClientSide) {
            CozyHomeMod.LOGGER.info("[cozyhome] toggle ON pos={} liquid={}", pos, liquidPos);
        }
        return ItemInteractionResult.SUCCESS;
    }

    private static void playSwitchSound(Level world, BlockPos pos, boolean on) {
        if (world.isClientSide) return;
        world.playSound(null, pos, net.minecraft.sounds.SoundEvents.LEVER_CLICK,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.35F, on ? 1.4F : 0.8F);
    }
}
