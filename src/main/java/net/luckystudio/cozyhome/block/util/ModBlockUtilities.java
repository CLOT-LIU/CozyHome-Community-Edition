package net.luckystudio.cozyhome.block.util;

import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.function.ToIntFunction;

public class ModBlockUtilities {

    public static ToIntFunction<BlockState> createLightLevelFromContainsBlockState(int litLevel) {
        return state -> state.getValue(ModProperties.CONTAINS) == ContainsBlock.LAVA ? litLevel : 0;
    }

    public static void tryMelt(BlockState state, Level world, BlockPos pos, BlockState getMeltedState) {
        if (world.getBrightness(LightLayer.BLOCK, pos) > 11 - state.getLightBlock(world, pos)) {
            if (world.dimensionType().ultraWarm()) {
                world.removeBlock(pos, false);
            } else {
                world.setBlockAndUpdate(pos, getMeltedState);
                world.updateNeighborsAt(pos, getMeltedState.getBlock());
            }
        }
    }

    public static void tryFreezeWater(BlockState state, ServerLevel world, BlockPos pos, BlockState getFrozenState) {
        float temperature = world.getBiome(pos).value().getBaseTemperature();
        if (world.getBrightness(LightLayer.BLOCK, pos) <= 11 - state.getLightBlock(world, pos) && temperature <= 0.15f) {
            if (world.dimensionType().ultraWarm()) {
                world.removeBlock(pos, false);
            } else {
                world.setBlockAndUpdate(pos, getFrozenState);
                world.updateNeighborsAt(pos, getFrozenState.getBlock());
            }
        }
    }

    public static boolean isEntityObstructing(Level world, BlockPos pos) {
        AABB box = new AABB(pos);
        List<Entity> entities = world.getEntitiesOfClass(Entity.class, box, entity -> true);
        return !entities.isEmpty();
    }

    public static boolean canPlaceBelow(Level world, BlockPos pos) {
        return pos.below().getY() > world.getMinBuildHeight() + 1 && world.getBlockState(pos.below()).canBeReplaced();
    }

    /**
     * 水槽/浴缸内容物染色（客户端调用，仅在 dist=client 时加载此方法）。
     * 水体颜色取群系平均水色，其余内容物为固定色。
     */
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static int getColorFromContainsState(BlockState state, BlockAndTintGetter world, BlockPos pos) {
        if (state.getValue(ModProperties.CONTAINS) == ContainsBlock.WATER) {
            return net.minecraft.client.renderer.BiomeColors.getAverageWaterColor(world, pos);
        }
        return -17170434;
    }

    public static boolean isWater(BlockState state) {
        return state.getFluidState().getType() == Fluids.WATER || state.getFluidState().getType() == Fluids.FLOWING_WATER;
    }
}
