package net.luckystudio.cozyhome.item.custom;

import net.luckystudio.cozyhome.item.renderer.BathtubItemRenderer;
import net.luckystudio.cozyhome.item.renderer.ChairItemRenderer;
import net.luckystudio.cozyhome.item.renderer.SofaItemRenderer;
import net.luckystudio.cozyhome.item.renderer.WallClockItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 带自定义物品渲染器（BEWLR）的方块物品。
 * Forge 在 Item 父类构造器内就会调用 initializeClient()，所以具体渲染器由子类在
 * initializeClient() 中直接提供，不能依赖 super() 之后才赋值的实例字段。
 */
public class RenderedBlockItem extends BlockItem {

    public RenderedBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static Item chair(Block block) {
        return new ChairRenderedBlockItem(block, new Item.Properties());
    }

    public static Item sofa(Block block) {
        return new SofaRenderedDyedBlockItem(block, new Item.Properties());
    }

    public static Item wallClock(Block block) {
        return new WallClockRenderedBlockItem(block, new Item.Properties());
    }

    public static Item bathtub(Block block) {
        return new BathtubRenderedBlockItem(block, new Item.Properties());
    }

    /** 唯一的 BEWLR 接线点；只在客户端调用 initializeClient 时才会实例化。 */
    static final class ClientExtensions implements IClientItemExtensions {
        private final Supplier<BlockEntityWithoutLevelRenderer> rendererSupplier;
        private BlockEntityWithoutLevelRenderer renderer;

        ClientExtensions(Supplier<BlockEntityWithoutLevelRenderer> rendererSupplier) {
            this.rendererSupplier = rendererSupplier;
        }

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
                this.renderer = rendererSupplier.get();
            }
            return this.renderer;
        }
    }
}

final class ChairRenderedBlockItem extends RenderedBlockItem {
    ChairRenderedBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new ClientExtensions(ChairItemRenderer::new));
    }
}

final class WallClockRenderedBlockItem extends RenderedBlockItem {
    WallClockRenderedBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new ClientExtensions(WallClockItemRenderer::new));
    }
}

final class BathtubRenderedBlockItem extends RenderedBlockItem {
    BathtubRenderedBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new ClientExtensions(BathtubItemRenderer::new));
    }
}

final class SofaRenderedDyedBlockItem extends DyedBlockItem {
    SofaRenderedDyedBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new RenderedBlockItem.ClientExtensions(SofaItemRenderer::new));
    }
}
