package net.shirojr.summiters.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.shirojr.summiters.Summiters;
import net.shirojr.summiters.item.ClimbingPickaxeItem;
import net.shirojr.summiters.util.ResourceKeyHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@SuppressWarnings("unused")
public interface SummittersItems {
    List<ResourceKeyHolder<Item, ? extends Item>> ALL = new ArrayList<>();
    List<ResourceKeyHolder<Item, ? extends Item>> CLIMBING_PICKAXES = new ArrayList<>();

    ResourceKeyHolder<Item, ClimbingPickaxeItem> STONE_CLIMBING_PICKAXE = registerClimbingPickaxe("stone_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.COPPER, 1.0F, -2.8F)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> COPPER_CLIMBING_PICKAXE = registerClimbingPickaxe("copper_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.COPPER, 1.0F, -2.8F)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> GOLDEN_CLIMBING_PICKAXE = registerClimbingPickaxe("golden_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.GOLD, 1.0F, -2.8F)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> IRON_CLIMBING_PICKAXE = registerClimbingPickaxe("iron_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.IRON, 1.0F, -2.8F)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> DIAMOND_CLIMBING_PICKAXE = registerClimbingPickaxe("diamond_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.DIAMOND, 1.0F, -2.8F)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> NETHERITE_CLIMBING_PICKAXE = registerClimbingPickaxe("netherite_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.NETHERITE, 1.0F, -2.8F).fireResistant()
    );

    private static <T extends Item> ResourceKeyHolder<Item, T> register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Summiters.getId(name));
        T entry = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ResourceKeyHolder<Item, T> holder = new ResourceKeyHolder<>(key, entry);
        ALL.add(holder);
        return holder;
    }

    private static <T extends Item> ResourceKeyHolder<Item, T> registerClimbingPickaxe(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKeyHolder<Item, T> holder = register(name, factory, properties);
        CLIMBING_PICKAXES.add(holder);
        return holder;
    }

    static void initialize() {
        // static initialisation
    }
}
