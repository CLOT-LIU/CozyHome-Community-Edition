package net.luckystudio.cozyhome.block.custom.seatable;

import net.luckystudio.cozyhome.block.util.interfaces.DyeableBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * 可放单个坐垫的座椅方块实体。1.20.1 没有 SingleStackInventory，
 * 直接用一个 ItemStack 字段 + NBT 持久化（对应 Fabric 版的 DataComponent 改造点）。
 * 染色对应 Fabric 的 DYED_COLOR 组件，存 NBT "Color"（RGB，-1 未染色）。
 */
public class SeatWithCushionBlockEntity extends BlockEntity implements DyeableBlockEntity {

    private ItemStack stack = ItemStack.EMPTY;
    private int dyeColor = NO_COLOR;
    public float currentOffset;

    public SeatWithCushionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.stack.isEmpty()) {
            tag.put("item", this.stack.save(registries));
        }
        if (this.dyeColor >= 0) {
            tag.putInt("Color", this.dyeColor);
        }
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.stack = tag.contains("item", Tag.TAG_COMPOUND)
                ? ItemStack.parseOptional(registries, tag.getCompound("item"))
                : ItemStack.EMPTY;
        this.dyeColor = tag.contains("Color", Tag.TAG_ANY_NUMERIC) ? tag.getInt("Color") : NO_COLOR;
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

    /**
     * 客户端收到方块实体数据后，强制重建所在 section。
     * 1.20.1 的方块 tint（长椅/灯）是在 section 网格构建时烘焙进顶点色的，必须重建网格才更新。
     * 注意不能用 ClientLevel#setBlocksDirty(pos, state, state)：它会走到
     * LevelRenderer#setBlockDirty，而后者先问 ModelManager#requiresRender(oldState, newState)，
     * 同一 BlockState 实例直接返回 false（ModelManager L212-L214），等于什么都没做。
     * 因此这里直接调用 ClientLevel#setSectionDirtyWithNeighbors，绕过该短路。
     */
    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        super.onDataPacket(net, pkt, registries);
        if (this.level instanceof ClientLevel clientLevel) {
            BlockPos pos = this.worldPosition;
            clientLevel.setSectionDirtyWithNeighbors(
                    SectionPos.blockToSectionCoord(pos.getX()),
                    SectionPos.blockToSectionCoord(pos.getY()),
                    SectionPos.blockToSectionCoord(pos.getZ()));
        }
    }

    public ItemStack getStack() {
        return this.stack;
    }

    public void setStack(ItemStack stack) {
        this.stack = stack;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public boolean isEmpty() {
        return this.stack.isEmpty();
    }

    @Override
    public int getDyeColor() {
        return this.dyeColor;
    }

    @Override
    public void setDyeColor(int rgb) {
        this.dyeColor = rgb;
        this.setChanged();
    }

    /** 1.21：染色以 DYED_COLOR 组件随物品一起掉落/放置。 */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.dyeColor >= 0) {
            components.set(DataComponents.DYED_COLOR, new DyedItemColor(this.dyeColor, true));
        }
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        DyedItemColor color = input.get(DataComponents.DYED_COLOR);
        if (color != null) {
            this.dyeColor = color.rgb();
        }
    }
}
