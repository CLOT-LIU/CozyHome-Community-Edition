package net.luckystudio.cozyhome.block.custom.water_holding_blocks;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.AbstractSinkBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.ContainsBlock;
import net.luckystudio.cozyhome.block.util.interfaces.WaterHoldingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 持水方块实体基类。timer/soupTime 对应 Fabric 版同名字段，1.20.1 下用 NBT 持久化。
 * tick 逻辑与 Fabric 版 AbstractWaterHoldingBlockEntity.tick 逐行对齐。
 */
public abstract class AbstractWaterHoldingBlockEntity extends BlockEntity {

    public int timer;
    public int soupTime;

    public AbstractWaterHoldingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.timer = 0;
        this.soupTime = 0;
    }

    public static void tick(Level world, BlockPos blockPos, BlockState state, AbstractWaterHoldingBlockEntity blockEntity) {

        // Handle soup time
        if (blockEntity.soupTime > 0) {
            if (state.getValue(ModProperties.CONTAINS) != ContainsBlock.WATER) blockEntity.soupTime = 0;
            blockEntity.soupTime--;
        }

        // 未开启或不是持水方块时不抽水
        if (!state.getValue(BlockStateProperties.TRIGGERED) || !(state.getBlock() instanceof WaterHoldingBlock)) return;

        WaterHoldingBlock waterHoldingBlock = (WaterHoldingBlock) state.getBlock();

        BlockPos liquidPos = WaterHoldingBlock.findLiquid(state, world, blockPos);

        // 取不到液体或已装满时自动关掉开关（只由服务端决定权威状态）
        if (liquidPos == null || waterHoldingBlock.isFull(state)) {
            if (!world.isClientSide) {
                CozyHomeMod.LOGGER.info("[cozyhome] auto stop pos={} liquid={} full={}",
                        blockPos, liquidPos, waterHoldingBlock.isFull(state));
                world.setBlock(blockPos, state.setValue(BlockStateProperties.TRIGGERED, false), 3);
            }
            return;
        }

        // Determine the liquid we should be pulling（用 Fluid 实例判断，避免整合包把流体标签搞坏）
        BlockState pullState = world.getBlockState(liquidPos);
        ContainsBlock pullingLiquid;
        if (WaterHoldingBlock.isWater(pullState.getFluidState())
                || pullState.hasProperty(BlockStateProperties.WATERLOGGED) && pullState.getValue(BlockStateProperties.WATERLOGGED)
                || pullState.getBlock() == Blocks.WATER_CAULDRON) {
            pullingLiquid = ContainsBlock.WATER;
        } else if (WaterHoldingBlock.isLava(pullState.getFluidState()) || pullState.getBlock() == Blocks.LAVA_CAULDRON) {
            pullingLiquid = ContainsBlock.LAVA;
        } else {
            pullingLiquid = ContainsBlock.NONE;
        }

        // Choose the correct particles
        ParticleOptions dripParticle;
        ParticleOptions splashParticle;

        if (pullingLiquid == ContainsBlock.WATER) {
            dripParticle = ParticleTypes.FALLING_DRIPSTONE_WATER;
            splashParticle = ParticleTypes.SPLASH;
        } else {
            dripParticle = ParticleTypes.FALLING_LAVA;
            splashParticle = ParticleTypes.LANDING_LAVA;
        }

        // Particle positions
        double faucetHeight = state.getBlock() instanceof AbstractSinkBlock ? 0.6 : 0.4875;
        Vec3 centerTop = Vec3.atCenterOf(blockPos).add(0.0, faucetHeight, 0.0);
        Vec3 center = Vec3.atCenterOf(blockPos).add(0.0, waterHoldingBlock.getLiquidLevelHeight(state), 0.0);

        // Spawn particles
        world.addParticle(dripParticle, centerTop.x, centerTop.y, centerTop.z, 0.0, 0.0, 0.0);
        world.addParticle(splashParticle, center.x, center.y, center.z, 0.0, 0.0, 0.0);

        // 客户端到此为止，方块状态的变化完全交给服务端，避免两端各自 setBlock 打架
        if (world.isClientSide) return;

        // Update timer and level
        blockEntity.timer++;

        if (blockEntity.timer < 20) return;
        waterHoldingBlock.addLiquid(state, world, blockPos, liquidPos);
        blockEntity.timer = 0;
        CozyHomeMod.LOGGER.info("[cozyhome] pulled pos={} from={} before={} after={}",
                blockPos, liquidPos, state, world.getBlockState(blockPos));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("timer", this.timer);
        tag.putInt("soupTime", this.soupTime);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.timer = tag.getInt("timer");
        this.soupTime = tag.getInt("soupTime");
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }
}
