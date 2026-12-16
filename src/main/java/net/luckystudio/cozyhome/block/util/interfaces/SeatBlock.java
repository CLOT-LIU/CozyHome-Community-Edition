package net.luckystudio.cozyhome.block.util.interfaces;

import com.mojang.logging.LogUtils;
import net.luckystudio.cozyhome.entity.custom.SeatEntity;
import net.luckystudio.cozyhome.init.CozyHomeEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

/**
 * 座椅方块通用接口：提供 getSeatHeight / getSeatRotation 抽象和
 * 共用的 sitDown 静态方法（服务端生成 SeatEntity + startRiding）。
 * 仅服务端生效；TRIGGERED 属性防止同位置重复 spawn。
 */
public interface SeatBlock {

    Logger LOG = LogUtils.getLogger();

    static void removeSeatEntities(Level level, BlockPos pos) {
        if (level.isClientSide) return;
        for (SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, new AABB(pos))) {
            seat.ejectPassengers();
            seat.discard();
        }
    }

    float getSeatRotation(BlockState state, Level world, BlockPos pos);

    float getSeatHeight(BlockState state);

    static ItemInteractionResult sitDown(BlockState state, Level world, BlockPos pos, Player player) {
        if (world.isClientSide) return ItemInteractionResult.SUCCESS;
        if (state.getBlock() instanceof SeatBlock seatBlock) {
            LOG.debug("[cozyhome][seat] sitDown called block={} pos={} player={} TRIGGERED={}",
                    state.getBlock(), pos, player.getName().getString(), state.getValue(BlockStateProperties.TRIGGERED));
            if (!state.getValue(BlockStateProperties.TRIGGERED)) {
                world.setBlock(pos, state.setValue(BlockStateProperties.TRIGGERED, true), 3);
                SeatEntity seat = new SeatEntity(CozyHomeEntities.SEAT_ENTITY.get(), world);
                seat.setPos(pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f);
                float rotation = seatBlock.getSeatRotation(state, world, pos);
                seat.setYRot(rotation);
                seat.setXRot(0);
                world.addFreshEntity(seat);
                LOG.debug("[cozyhome][seat] seat spawned pos=({}) rotation={}", seat.blockPosition(), rotation);
                boolean riding = player.startRiding(seat);
                LOG.debug("[cozyhome][seat] startRiding returned={}, isPassenger={}", riding, seat.getFirstPassenger() != null);
                return ItemInteractionResult.SUCCESS;
            } else {
                LOG.debug("[cozyhome][seat] sitDown blocked: TRIGGERED=true (seat already occupied at {})", pos);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
