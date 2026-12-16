package net.luckystudio.cozyhome.block.custom.telescope;

import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class TelescopeBlockEntity extends BlockEntity {
    /** 视角变化小于该阈值（度）时不发包：坐姿下每 tick 都会赋值，逐度同步足够平滑。 */
    private static final float SYNC_ANGLE_THRESHOLD = 1.0F;

    public float yaw;
    public float pitch;
    float maxPitchAngle = 60;
    private float lastSyncedYaw;
    private float lastSyncedPitch;

    public TelescopeBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.TELESCOPE_BLOCK_ENTITY.get(), pos, state);
        this.yaw = 0;
        this.pitch = 45;
        this.lastSyncedYaw = this.yaw;
        this.lastSyncedPitch = this.pitch;
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float yaw) {
        if (Math.abs(yaw - this.yaw) < 0.01F) return;
        this.yaw = yaw;
        if (this.level != null && !this.level.isClientSide
                && Math.abs(yaw - this.lastSyncedYaw) >= SYNC_ANGLE_THRESHOLD) {
            this.lastSyncedYaw = yaw;
            updateListeners();
        }
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float pitch) {
        float clamped = Mth.clamp(pitch, -maxPitchAngle, maxPitchAngle);
        if (Math.abs(clamped - this.pitch) < 0.01F) return;
        this.pitch = clamped;
        if (this.level != null && !this.level.isClientSide
                && Math.abs(clamped - this.lastSyncedPitch) >= SYNC_ANGLE_THRESHOLD) {
            this.lastSyncedPitch = clamped;
            updateListeners();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("yaw", this.yaw);
        tag.putFloat("pitch", this.pitch);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.yaw = tag.getFloat("yaw");
        this.pitch = tag.getFloat("pitch");
        this.lastSyncedYaw = this.yaw;
        this.lastSyncedPitch = this.pitch;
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

    private void updateListeners() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }
}
