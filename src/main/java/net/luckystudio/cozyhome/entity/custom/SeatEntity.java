package net.luckystudio.cozyhome.entity.custom;

import com.mojang.logging.LogUtils;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntity;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlock;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * 座椅实体：Fabric SeatEntity 的 Forge 1.20.1 移植。
 *
 * 生命周期：方块被右键时由 {@link SeatBlock#sitDown} 在服务端 spawn，
 * 玩家 startRiding 后成为坐骑，下骑时 remove 并还原方块 TRIGGERED 状态。
 * 临时实体（不写入存档）。
 *
 * 骑行位置：Forge Entity.positionRider 默认位置 (seatY + 0.75)，
 * 再叠加 Fabric getPassengerAttachmentPos 的 yOffset-1 规则，
 * 最终 playerY = seatY + yOffset - 0.25。
 */
public class SeatEntity extends Entity {

    private static final Logger LOG = LogUtils.getLogger();

    public SeatEntity(EntityType<? extends Entity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true; // 不受活塞推动、无碰撞物理（与 Fabric adjustMovementForPiston 等价）
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    /** Forge 1.20.1 Entity.isVehicle() 默认 false；Fabric 1.21 Entity 默认 true。
     *  startRiding 会前置检查 vehicle.isVehicle()，必须显式覆写。 */
    @Override
    public boolean isVehicle() {
        return true;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        Level world = this.level();
        Entity passenger = this.getFirstPassenger();
        BlockPos pos = this.blockPosition();
        BlockState state = world.getBlockState(pos);

        if (world.isClientSide) return;

        if (passenger instanceof LivingEntity livingEntity) {
            // 岩浆块加热的浴缸给予再生效果（60 tick = 3 秒，等级 1）
            if (state.getBlock() instanceof BathTubBlock
                    && world.getBlockState(pos.below()).getBlock() == Blocks.MAGMA_BLOCK) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
            }
            // 望远镜瞄准（Fabric SeatEntity 对应逻辑）；setYaw/setPitch 内部按需节流发包。
            if (state.getBlock() == CozyHomeBlocks.TELESCOPE.get()
                    && world.getBlockEntity(pos) instanceof TelescopeBlockEntity telescope) {
                telescope.setYaw(livingEntity.getYRot() + 90.0F);
                telescope.setPitch(-livingEntity.getXRot());
            }
        }
    }

    @Override
    protected void addPassenger(Entity passenger) {
        LOG.debug("[cozyhome][seat] addPassenger seatYaw={} seatPos=({}) passenger={}",
                this.getYRot(), this.blockPosition(), passenger.getName().getString());
        BlockPos pos = this.blockPosition();
        BlockState state = this.level().getBlockState(pos);
        if (state.getBlock() instanceof SeatBlock) {
            float yaw = this.getYRot();
            passenger.setYRot(yaw);
            LOG.debug("[cozyhome][seat] addPassenger OK -> calling super.addPassenger");
            super.addPassenger(passenger);
        } else {
            LOG.error("[cozyhome][seat] addPassenger BLOCK FAIL! block@{} is {} (expected SeatBlock)", pos, state.getBlock());
        }
    }

    /** 乘客下马（对应 Fabric updatePassengerForDismount）：返回默认下马位置并移除座椅实体。 */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        LOG.debug("[cozyhome][seat] dismount passenger={}", passenger.getName().getString());
        Vec3 loc = super.getDismountLocationForPassenger(passenger);
        this.remove(RemovalReason.DISCARDED);
        return loc;
    }

    @Override
    public void remove(RemovalReason reason) {
        LOG.debug("[cozyhome][seat] remove reason={} seatPos={}", reason, this.blockPosition());
        Level level = this.level();
        BlockPos pos = this.blockPosition();
        if (level.isLoaded(pos)) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof SeatBlock) {
                level.setBlock(pos, state.setValue(BlockStateProperties.TRIGGERED, false), 3);
                LOG.debug("[cozyhome][seat] removed TRIGGERED=false at {}", pos);
            } else {
                LOG.warn("[cozyhome][seat] remove: block@{} not SeatBlock, cannot clear TRIGGERED. block={}", pos, state.getBlock());
            }
        }
        super.remove(reason);
    }

    /**
     * Forge positionRider → Fabric getPassengerAttachmentPos 的移植。
     *
     * Forge 默认：accept(passenger, seatX, seatY + ridingOffset(=0.75) + passengerOffset(=0), seatZ)
     * Fabric：    attachmentPoint = super(0, 0.75, 0);
     *             accept(..., seatX + attachmentPoint.x + dx,
     *                       seatY + attachmentPoint.y + yOffset - 1,
     *                       seatZ + attachmentPoint.z + dz)
     *
     * 最终 playerY = seatY + 0.75 + yOffset - 1 = seatY + yOffset - 0.25。
     */
    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        double defaultX = this.getX();
        double defaultY = this.getY() + 0.75;
        double defaultZ = this.getZ();

        if (!(passenger instanceof Player player)) {
            moveFunction.accept(passenger, defaultX, defaultY, defaultZ);
            return;
        }

        BlockPos pos = this.blockPosition();
        BlockState state = this.level().getBlockState(pos);

        // Y 偏移：所有座椅都有
        double yOffset = 0;
        if (state.getBlock() instanceof SeatBlock seatBlock) {
            yOffset = seatBlock.getSeatHeight(state);
        } else {
            LOG.warn("[cozyhome][seat] positionRider: block@{} not SeatBlock, yOffset=0. block={}", pos, state.getBlock());
        }

        // 望远镜座位要把玩家挪到镜筒后方（Fabric getPassengerAttachmentPos 的 isOffsettingBlock 分支）
        double dx = 0, dz = 0;
        if (state.getBlock() == CozyHomeBlocks.TELESCOPE.get()) {
            float riderYaw = player.getYRot();
            if (Float.isNaN(riderYaw)) riderYaw = 0.0F;
            double radians = Math.toRadians(riderYaw + 180.0F);
            dx = -Math.sin(radians);
            dz = Math.cos(radians);
        }

        moveFunction.accept(player, defaultX + dx, defaultY + yOffset - 1, defaultZ + dz);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
