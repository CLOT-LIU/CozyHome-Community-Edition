package net.luckystudio.cozyhome.block.custom.lamps;

import net.luckystudio.cozyhome.block.util.interfaces.DyeableBlockEntity;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class LampBlockEntity extends BlockEntity implements DyeableBlockEntity {

    public float currentOffset;
    private int dyeColor = NO_COLOR;

    public LampBlockEntity(BlockPos pos, BlockState state) {
        super(CozyHomeBlockEntities.LAMP_BLOCK_ENTITY.get(), pos, state);
        this.currentOffset = 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.dyeColor >= 0) {
            tag.putInt("Color", this.dyeColor);
        }
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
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

    /** 同 SeatWithCushionBlockEntity：收到染料数据后绕过 requiresRender 短路，强制重建 section。 */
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
