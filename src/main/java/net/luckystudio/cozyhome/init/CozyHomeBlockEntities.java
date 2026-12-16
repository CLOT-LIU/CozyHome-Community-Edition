package net.luckystudio.cozyhome.init;
import net.minecraft.core.registries.Registries;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.chimneys.ChimneyBlockEntity;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlockEntity;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlockEntity;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterBlockEntity;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerBlockEntity;
import net.luckystudio.cozyhome.block.custom.dye_vat.DyeVatBlockEntity;import net.luckystudio.cozyhome.block.custom.lamps.LampBlockEntity;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlockEntity;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlockEntity;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlockEntity;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntity;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.bathtub.BathTubBlockEntity;
import net.luckystudio.cozyhome.block.custom.water_holding_blocks.sink.SinkBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

/** 方块实体注册：每个类型挂同家族全部变体方块。 */
public final class CozyHomeBlockEntities {
    private CozyHomeBlockEntities() {}

    public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CozyHomeMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChairBlockEntity>> CHAIR_BLOCK_ENTITY =
            REGISTRY.register("chair_block_entity",
                    () -> BlockEntityType.Builder.of(ChairBlockEntity::new, blocksOf(CozyHomeBlocks.CHAIRS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrawerBlockEntity>> DRAWER_BLOCK_ENTITY =
            REGISTRY.register("drawer_block_entity",
                    () -> BlockEntityType.Builder.of(DrawerBlockEntity::new, blocksOf(CozyHomeBlocks.DRAWERS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageCounterBlockEntity>> STORAGE_COUNTER_BLOCK_ENTITY =
            REGISTRY.register("storage_counter_block_entity",
                    () -> BlockEntityType.Builder.of(StorageCounterBlockEntity::new, blocksOf(CozyHomeBlocks.STORAGE_COUNTERS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SinkBlockEntity>> SINK_BLOCK_ENTITY =
            REGISTRY.register("sink_block_entity",
                    () -> BlockEntityType.Builder.of(SinkBlockEntity::new, blocksOf(
                                    CozyHomeBlocks.SINK_COUNTERS, CozyHomeBlocks.SINKS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BathTubBlockEntity>> BATHTUB_BLOCK_ENTITY =
            REGISTRY.register("bathtub_block_entity",
                    () -> BlockEntityType.Builder.of(BathTubBlockEntity::new, blocksOf(CozyHomeBlocks.BATHTUBS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DyeVatBlockEntity>> DYE_VAT_BLOCK_ENTITY =
            REGISTRY.register("dye_vat_block_entity",
                    () -> BlockEntityType.Builder.of(DyeVatBlockEntity::new, CozyHomeBlocks.DYE_VAT.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WallClockBlockEntity>> WALL_CLOCK_BLOCK_ENTITY =
            REGISTRY.register("wall_clock_block_entity",
                    () -> BlockEntityType.Builder.of(WallClockBlockEntity::new, blocksOf(CozyHomeBlocks.WALL_CLOCKS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrandfatherClockBlockEntity>> GRANDFATHER_CLOCK_BLOCK_ENTITY =
            REGISTRY.register("grandfather_clock_block_entity",
                    () -> BlockEntityType.Builder.of(GrandfatherClockBlockEntity::new, blocksOf(CozyHomeBlocks.GRANDFATHER_CLOCKS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TelescopeBlockEntity>> TELESCOPE_BLOCK_ENTITY =
            REGISTRY.register("telescope_block_entity",
                    () -> BlockEntityType.Builder.of(TelescopeBlockEntity::new, CozyHomeBlocks.TELESCOPE.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SofaBlockEntity>> SOFA_BLOCK_ENTITY =
            REGISTRY.register("sofa_block_entity",
                    () -> BlockEntityType.Builder.of(SofaBlockEntity::new, blocksOf(CozyHomeBlocks.SOFAS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CouchBlockEntity>> COUCH_BLOCK_ENTITY =
            REGISTRY.register("couch_block_entity",
                    () -> BlockEntityType.Builder.of(CouchBlockEntity::new, blocksOf(CozyHomeBlocks.COUCHES))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChimneyBlockEntity>> CHIMNEY_BLOCK_ENTITY =
            REGISTRY.register("chimney_block_entity",
                    () -> BlockEntityType.Builder.of(ChimneyBlockEntity::new, blocksOf(CozyHomeBlocks.CHIMNEYS))
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LampBlockEntity>> LAMP_BLOCK_ENTITY =
            REGISTRY.register("lamp_block_entity",
                    () -> BlockEntityType.Builder.of(LampBlockEntity::new, blocksOf(CozyHomeBlocks.LAMPS))
                            .build(null));

    @SafeVarargs
    private static Block[] blocksOf(List<DeferredHolder<Block, Block>>... families) {
        List<Block> blocks = new ArrayList<>();
        for (List<DeferredHolder<Block, Block>> family : families) {
            for (DeferredHolder<Block, Block> block : family) {
                blocks.add(block.get());
            }
        }
        return blocks.toArray(new Block[0]);
    }
}
