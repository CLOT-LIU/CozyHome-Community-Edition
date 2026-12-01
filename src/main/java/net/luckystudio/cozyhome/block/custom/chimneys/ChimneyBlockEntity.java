package net.luckystudio.cozyhome.block.custom.chimneys;

import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ChimneyBlockEntity extends BlockEntity {

    public ChimneyBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.CHIMNEY_BLOCK_ENTITY.get(), pos, state);
    }

    /** 客户端冒烟（对应 Fabric ChimneyBlockEntity.clientTick）。 */
    public static void clientTick(Level level, BlockPos pos, BlockState state, ChimneyBlockEntity blockEntity) {
        RandomSource random = level.getRandom();
        if (random.nextFloat() < 0.11F) {
            for (int i = 0; i < random.nextInt(2) + 2; i++) {
                level.addAlwaysVisibleParticle(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        true,
                        (double) pos.getX() + 0.5 + random.nextDouble() / 3.0 * (double) (random.nextBoolean() ? 1 : -1),
                        (double) pos.getY() + random.nextDouble() + random.nextDouble(),
                        (double) pos.getZ() + 0.5 + random.nextDouble() / 3.0 * (double) (random.nextBoolean() ? 1 : -1),
                        0.0,
                        0.07,
                        0.0
                );
            }
        }
    }
}
