package net.shirojr.summiters.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.shirojr.summiters.SummitersCommon;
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
                    .component(SummitersDataComponents.MAX_USAGE_TICKS, 60)
                    .component(SummitersDataComponents.USAGE_TICKS, 0)
                    .component(SummitersDataComponents.PUNISHMENT_TICKS, 5)
                    .component(SummitersDataComponents.MAX_RADIUS, 1.2)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> COPPER_CLIMBING_PICKAXE = registerClimbingPickaxe("copper_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.COPPER, 1.0F, -2.8F)
                    .component(SummitersDataComponents.MAX_USAGE_TICKS, 70)
                    .component(SummitersDataComponents.USAGE_TICKS, 0)
                    .component(SummitersDataComponents.PUNISHMENT_TICKS, 15)
                    .component(SummitersDataComponents.MAX_RADIUS, 1.7)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> GOLDEN_CLIMBING_PICKAXE = registerClimbingPickaxe("golden_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.GOLD, 1.0F, -2.8F)
                    .component(SummitersDataComponents.MAX_USAGE_TICKS, 80)
                    .component(SummitersDataComponents.USAGE_TICKS, 0)
                    .component(SummitersDataComponents.PUNISHMENT_TICKS, 15)
                    .component(SummitersDataComponents.MAX_RADIUS, 2.5)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> IRON_CLIMBING_PICKAXE = registerClimbingPickaxe("iron_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.IRON, 1.0F, -2.8F)
                    .component(SummitersDataComponents.MAX_USAGE_TICKS, 260)
                    .component(SummitersDataComponents.USAGE_TICKS, 0)
                    .component(SummitersDataComponents.PUNISHMENT_TICKS, 20)
                    .component(SummitersDataComponents.MAX_RADIUS, 3.0)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> DIAMOND_CLIMBING_PICKAXE = registerClimbingPickaxe("diamond_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.DIAMOND, 1.0F, -2.8F)
                    .component(SummitersDataComponents.MAX_USAGE_TICKS, 720)
                    .component(SummitersDataComponents.USAGE_TICKS, 0)
                    .component(SummitersDataComponents.PUNISHMENT_TICKS, 20)
                    .component(SummitersDataComponents.MAX_RADIUS, 3.5)
    );
    ResourceKeyHolder<Item, ClimbingPickaxeItem> NETHERITE_CLIMBING_PICKAXE = registerClimbingPickaxe("netherite_climbing_pickaxe", ClimbingPickaxeItem::new,
            new Item.Properties().pickaxe(ToolMaterial.NETHERITE, 1.0F, -2.8F)
                    .component(SummitersDataComponents.MAX_USAGE_TICKS, 940)
                    .component(SummitersDataComponents.USAGE_TICKS, 0)
                    .component(SummitersDataComponents.PUNISHMENT_TICKS, 20)
                    .component(SummitersDataComponents.MAX_RADIUS, 3.5)
                    .fireResistant()
    );


    private static <T extends Item> ResourceKeyHolder<Item, T> register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, SummitersCommon.getId(name));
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
