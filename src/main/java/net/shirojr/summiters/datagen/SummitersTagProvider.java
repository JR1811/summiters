package net.shirojr.summiters.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.shirojr.summiters.init.SummitersTags;
import net.shirojr.summiters.init.SummittersItems;
import net.shirojr.summiters.util.ResourceKeyHolder;

import java.util.concurrent.CompletableFuture;

public class SummitersTagProvider {
    public static void registerAll(FabricDataGenerator.Pack generator) {
        generator.addProvider(ItemTagProvider::new);
        generator.addProvider(BlockTagProvider::new);
    }

    public static class ItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
        public ItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
            super(output, registryLookupFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            for (ResourceKeyHolder<Item, ? extends Item> entry : SummittersItems.CLIMBING_PICKAXES) {
                builder(SummitersTags.ItemTags.CLIMBING_PICKS).add(entry.key());
            }
        }
    }

    public static class BlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
        public BlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
            super(output, registryLookupFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            builder(SummitersTags.BlockTags.ALLOWS_CLIMBING)
                    .addOptionalTag(BlockTags.STONE_BRICKS)
                    .addOptionalTag(ConventionalBlockTags.STONES)
                    .addOptionalTag(BlockTags.PLANKS)
                    .addOptionalTag(BlockTags.LOGS)
                    .addOptionalTag(BlockTags.WOODEN_FENCES)
                    .addOptionalTag(BlockTags.WOODEN_SLABS)
                    .addOptionalTag(BlockTags.WOODEN_STAIRS)
                    .addOptionalTag(BlockTags.LEAVES)
                    .addOptionalTag(ConventionalBlockTags.BARRELS)
                    .addOptionalTag(ConventionalBlockTags.CHESTS)
                    .addOptionalTag(ConventionalBlockTags.BARS)
                    .addOptionalTag(ConventionalBlockTags.CHAINS)
                    .addOptionalTag(ConventionalBlockTags.COBBLESTONES)
                    .addOptionalTag(ConventionalBlockTags.ORES);
        }
    }
}
