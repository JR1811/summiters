package net.shirojr.summiters.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.shirojr.summiters.SummitersCommon;

import java.util.ArrayList;
import java.util.List;

public interface SummitersTags {
    List<TagKey<?>> ALL_TAGS = new ArrayList<>();

    interface ItemTags {
        List<TagKey<Item>> ALL_ITEM_TAGS = new ArrayList<>();

        TagKey<Item> CLIMBING_PICKS = of("climbing_pickaxes");

        @SuppressWarnings("SameParameterValue")
        private static TagKey<Item> of(String name) {
            TagKey<Item> tagKey = TagKey.create(Registries.ITEM, SummitersCommon.getId(name));
            ALL_ITEM_TAGS.add(tagKey);
            ALL_TAGS.add(tagKey);
            return tagKey;
        }

        static void initialize() {
            // static initialisation
        }
    }

    interface BlockTags {
        List<TagKey<Block>> ALL_BLOCK_TAGS = new ArrayList<>();

        TagKey<Block> ALLOWS_CLIMBING = of("allows_climbing");

        @SuppressWarnings("SameParameterValue")
        private static TagKey<Block> of(String name) {
            TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, SummitersCommon.getId(name));
            ALL_BLOCK_TAGS.add(tagKey);
            ALL_TAGS.add(tagKey);
            return tagKey;
        }

        static void initialize() {
            // static initialisation
        }
    }

    static void initialize() {
        ItemTags.initialize();
        BlockTags.initialize();
    }
}
