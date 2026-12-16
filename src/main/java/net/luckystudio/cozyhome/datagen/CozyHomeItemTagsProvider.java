package net.luckystudio.cozyhome.datagen;

import net.luckystudio.cozyhome.CozyHomeMod;
import net.luckystudio.cozyhome.init.CozyHomeItems;
import net.luckystudio.cozyhome.item.custom.DyedBlockItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * 物品标签。1.21 起“可被染料染色”由 {@code minecraft:dyeable} 标签判定，
 * 取代了 1.20 的 DyeableLeatherItem 接口，因此可染色家具必须显式入标签。
 */
public class CozyHomeItemTagsProvider extends ItemTagsProvider {

    public CozyHomeItemTagsProvider(PackOutput output,
                                    CompletableFuture<HolderLookup.Provider> lookupProvider,
                                    CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                                    ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, CozyHomeMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> dyeable = this.tag(ItemTags.DYEABLE);
        dyeable.add(CozyHomeItems.CUSHION.get());
        for (var holder : CozyHomeItems.COUCH_ITEMS) {
            if (holder.get() instanceof DyedBlockItem) dyeable.add(holder.get());
        }
        for (var holder : CozyHomeItems.LAMP_ITEMS) {
            if (holder.get() instanceof DyedBlockItem) dyeable.add(holder.get());
        }
    }
}
