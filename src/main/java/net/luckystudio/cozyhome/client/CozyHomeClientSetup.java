package net.luckystudio.cozyhome.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.clocks.grandfather_clock.GrandfatherClockModel;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.clocks.wall_clock.WallClockModel;
import net.luckystudio.cozyhome.block.custom.counters.StorageCounterScreen;
import net.luckystudio.cozyhome.block.custom.drawers.DrawerScreen;
import net.luckystudio.cozyhome.block.custom.seatable.CushionHitTest;
import net.luckystudio.cozyhome.block.custom.seatable.SeatWithCushionBlockEntity;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.ChairModel;
import net.luckystudio.cozyhome.block.custom.seatable.chairs.CushionModel;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlock;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchCushionModel;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlock;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaCushionModel;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaModel;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeBlockEntityRenderer;
import net.luckystudio.cozyhome.block.custom.telescope.TelescopeModel;
import net.luckystudio.cozyhome.block.custom.wall_mirrors.MirrorScreen;
import net.luckystudio.cozyhome.block.util.ModBlockUtilities;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.init.CozyHomeBlockEntities;
import net.luckystudio.cozyhome.init.CozyHomeBlocks;
import net.luckystudio.cozyhome.init.CozyHomeEntities;
import net.luckystudio.cozyhome.init.CozyHomeItems;
import net.luckystudio.cozyhome.init.CozyHomeMenus;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/** 客户端接线：菜单界面、渲染层、方块实体渲染器、染色等。 */
@Mod.EventBusSubscriber(modid = CozyHomeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CozyHomeClientSetup {

    private static final AABB SEAT_BASE_OUTLINE = new AABB(0.0, 2.0 / 16.0, 0.0, 1.0, 8.0 / 16.0, 1.0);
    private static final double CUSHION_OUTLINE_EXPANSION = 0.003;
    private static final int[][] CUSHION_EDGES = {
            {0, 4}, {1, 5}, {2, 6}, {3, 7},
            {0, 2}, {1, 3}, {4, 6}, {5, 7},
            {0, 1}, {2, 3}, {4, 5}, {6, 7}
    };

    private CozyHomeClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        MinecraftForge.EVENT_BUS.addListener(CozyHomeClientSetup::onRenderBlockHighlight);
        event.enqueueWork(() -> {
            MenuScreens.register(CozyHomeMenus.DRAWER_MENU.get(), DrawerScreen::new);
            MenuScreens.register(CozyHomeMenus.STORAGE_COUNTER_MENU.get(), StorageCounterScreen::new);
            MenuScreens.register(CozyHomeMenus.MIRROR_MENU.get(), MirrorScreen::new);

            // 渲染层（cutout）：透明贴图的方块（对应 Fabric ModRenderLayers）
            List<Block> cutout = new ArrayList<>();
            CozyHomeBlocks.SINK_COUNTERS.forEach(block -> cutout.add(block.get()));
            CozyHomeBlocks.TABLES.forEach(block -> cutout.add(block.get()));
            CozyHomeBlocks.LAMPS.forEach(block -> cutout.add(block.get()));
            CozyHomeBlocks.WALL_MIRRORS.forEach(block -> cutout.add(block.get()));
            // 挂钟仅 11 种木材变体（特殊材质挂钟贴图无透明区）
            for (int i = 0; i < CozyHomeBlocks.WOOD_NAMES.length; i++) {
                cutout.add(CozyHomeBlocks.WALL_CLOCKS.get(i).get());
            }
            cutout.add(CozyHomeBlocks.TELESCOPE.get());
            cutout.add(CozyHomeBlocks.SPRUCE_CHANDELIER.get());
            cutout.add(CozyHomeBlocks.DYE_VAT.get());
            cutout.add(CozyHomeBlocks.MANGROVE_LANTERN.get());
            cutout.forEach(block -> ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout()));
        });
    }

    /** 默认联合框替换为底座框；实际命中靠枕时追加与模型倾角一致的斜框。 */
    private static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        BlockPos pos = event.getTarget().getBlockPos();
        BlockState state = minecraft.level.getBlockState(pos);
        Block block = state.getBlock();
        if (!(block instanceof SofaBlock || block instanceof CouchBlock)) return;
        if (!(minecraft.level.getBlockEntity(pos) instanceof SeatWithCushionBlockEntity seat) || seat.isEmpty()) return;

        event.setCanceled(true);
        float yaw = block instanceof SofaBlock
                ? ModProperties.setSeatRotationFromRotation(state)
                : ModProperties.setSeatRotationFromShape(state) + 180.0F;
        Vec3 camera = event.getCamera().getPosition();
        double x = pos.getX() - camera.x;
        double y = pos.getY() - camera.y;
        double z = pos.getZ() - camera.z;

        event.getPoseStack().pushPose();
        try {
            event.getPoseStack().translate(x + 0.5, 0.0, z + 0.5);
            event.getPoseStack().mulPose(Axis.YP.rotationDegrees(yaw));
            event.getPoseStack().translate(-x - 0.5, 0.0, -z - 0.5);
            LevelRenderer.renderLineBox(event.getPoseStack(), event.getMultiBufferSource().getBuffer(RenderType.lines()),
                    SEAT_BASE_OUTLINE.minX + x, SEAT_BASE_OUTLINE.minY + y, SEAT_BASE_OUTLINE.minZ + z,
                    SEAT_BASE_OUTLINE.maxX + x, SEAT_BASE_OUTLINE.maxY + y, SEAT_BASE_OUTLINE.maxZ + z,
                    0.0F, 0.0F, 0.0F, 0.4F);
        } finally {
            event.getPoseStack().popPose();
        }

        if (CushionHitTest.targetsCushion(seat, event.getTarget())) {
            renderCushionOutline(event, state, pos);
        }
    }

    private static void renderCushionOutline(RenderHighlightEvent.Block event, BlockState state, BlockPos pos) {
        Vec3[] vertices = CushionHitTest.getCushionVertices(state);
        if (vertices.length != 8) return;

        Vec3 center = Vec3.ZERO;
        for (Vec3 vertex : vertices) center = center.add(vertex);
        center = center.scale(1.0 / 8.0);
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = vertices[i].add(vertices[i].subtract(center).normalize().scale(CUSHION_OUTLINE_EXPANSION));
        }

        Vec3 camera = event.getCamera().getPosition();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        RenderType lines = RenderType.lines();
        try {
            lines.setupRenderState();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.lineWidth(2.0F);
            buffer.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
            PoseStack.Pose pose = event.getPoseStack().last();

            for (int[] edge : CUSHION_EDGES) {
                Vec3 direction = vertices[edge[1]].subtract(vertices[edge[0]]).normalize();
                for (int vertexIndex : edge) {
                    Vec3 vertex = vertices[vertexIndex];
                    buffer.vertex(pose.pose(),
                                    (float) (pos.getX() + vertex.x - camera.x),
                                    (float) (pos.getY() + vertex.y - camera.y),
                                    (float) (pos.getZ() + vertex.z - camera.z))
                            .color(0.0F, 0.0F, 0.0F, 0.4F)
                            .normal(pose.normal(), (float) direction.x, (float) direction.y, (float) direction.z)
                            .endVertex();
                }
            }

            tesselator.end();
        } finally {
            try {
                lines.clearRenderState();
            } finally {
                // lines 使用 COLOR_DEPTH_WRITE，其 clear 不会恢复此处手动关闭的深度写入。
                RenderSystem.depthMask(true);
            }
        }
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CozyHomeModelLayers.WALL_CLOCK, WallClockModel::createLayer);
        event.registerLayerDefinition(CozyHomeModelLayers.GRANDFATHER_CLOCK, GrandfatherClockModel::createLayer);
        event.registerLayerDefinition(CozyHomeModelLayers.TELESCOPE, TelescopeModel::createLayer);
        event.registerLayerDefinition(CozyHomeModelLayers.SOFA, SofaModel::createLayer);
        event.registerLayerDefinition(CozyHomeModelLayers.SOFA_CUSHION, SofaCushionModel::createLayer);
        event.registerLayerDefinition(CozyHomeModelLayers.COUCH_CUSHION, CouchCushionModel::createLayer);
        event.registerLayerDefinition(CozyHomeModelLayers.CHAIR, ChairModel::createLayer);
        event.registerLayerDefinition(CozyHomeModelLayers.CUSHION, CushionModel::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CozyHomeBlockEntities.WALL_CLOCK_BLOCK_ENTITY.get(), WallClockBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CozyHomeBlockEntities.GRANDFATHER_CLOCK_BLOCK_ENTITY.get(), GrandfatherClockBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CozyHomeBlockEntities.TELESCOPE_BLOCK_ENTITY.get(), TelescopeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CozyHomeBlockEntities.SOFA_BLOCK_ENTITY.get(), SofaBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CozyHomeBlockEntities.COUCH_BLOCK_ENTITY.get(), CouchBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CozyHomeBlockEntities.CHAIR_BLOCK_ENTITY.get(), ChairBlockEntityRenderer::new);
        // 座椅实体（Fabric 版 SeatRenderer）：不注册会导致坐下时 EntityRenderDispatcher NPE 崩溃。
        event.registerEntityRenderer(CozyHomeEntities.SEAT_ENTITY.get(), SeatEntityRenderer::new);
    }

    /** 方块染色：液体容器按内容物着色；可染色方块按方块实体颜色着色。 */
    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        List<Block> liquidHolders = new ArrayList<>();
        CozyHomeBlocks.SINK_COUNTERS.forEach(block -> liquidHolders.add(block.get()));
        CozyHomeBlocks.SINKS.forEach(block -> liquidHolders.add(block.get()));
        CozyHomeBlocks.BATHTUBS.forEach(block -> liquidHolders.add(block.get()));
        CozyHomeBlocks.FOUNTAINS.forEach(block -> liquidHolders.add(block.get()));
        CozyHomeBlocks.FOUNTAIN_SPOUTS.forEach(block -> liquidHolders.add(block.get()));
        liquidHolders.add(CozyHomeBlocks.FALLING_LIQUID.get());
        liquidHolders.add(CozyHomeBlocks.DYE_VAT.get());
        event.register((state, level, pos, tintIndex) ->
                        level == null || pos == null ? -1 : ModBlockUtilities.getColorFromContainsState(state, level, pos),
                liquidHolders.toArray(new Block[0]));

        List<Block> dyeable = new ArrayList<>();
        CozyHomeBlocks.COUCHES.forEach(block -> dyeable.add(block.get()));
        CozyHomeBlocks.LAMPS.forEach(block -> dyeable.add(block.get()));
        // 无世界/无坐标时不染色（原版约定返回 -1），避免把默认色当作乘算 tint 套到模型面上。
        event.register((state, level, pos, tintIndex) -> level == null || pos == null ? -1
                        : ModColorHandler.getBlockColor(level.getBlockEntity(pos),
                        ModColorHandler.DEFAULT_BLOCK_COLOR),
                dyeable.toArray(new Block[0]));
    }

    /** 物品染色：坐垫 / 可染色方块物品（长椅 + 灯）。 */
    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        List<Item> dyeable = new ArrayList<>();
        dyeable.add(CozyHomeItems.CUSHION.get());
        for (RegistryObject<Item> item : CozyHomeItems.COUCH_ITEMS) dyeable.add(item.get());
        for (RegistryObject<Item> item : CozyHomeItems.LAMP_ITEMS) dyeable.add(item.get());
        event.register((stack, tintIndex) -> ModColorHandler.getStackColor(stack),
                dyeable.toArray(new Item[0]));
    }
}
