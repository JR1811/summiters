package net.shirojr.summiters.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.shirojr.summiters.init.SummitersTags;
import net.shirojr.summiters.init.SummittersItems;
import net.shirojr.summiters.util.ResourceKeyHolder;

import java.util.concurrent.CompletableFuture;

public class SummitersTagProvider {
    public static void registerAll(FabricDataGenerator.Pack generator) {
        generator.addProvider(ItemTagProvider::new);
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
}
