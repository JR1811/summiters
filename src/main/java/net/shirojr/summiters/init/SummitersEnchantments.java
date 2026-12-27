package net.shirojr.summiters.init;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.AddValue;
import net.shirojr.summiters.SummitersCommon;

import java.util.ArrayList;
import java.util.List;

/**
 * Parts of the of Enchantment registration are inspired by the
 * {@link <a href="https://modrinth.com/mod/enchancement">Enchancement Mod</a>}<br>
 *
 * It's listed with an "All Rights Reserved" License but permission has been given:
 * <a href="https://discord.com/channels/574032445570154497/970377914543652925/1586807932291391500">Discord Message</a>
 */
public interface SummitersEnchantments {
    List<ResourceKey<Enchantment>> ALL = new ArrayList<>();

    ResourceKey<Enchantment> ALPINIST = createKey("alpinist");
    ResourceKey<Enchantment> SOARING = createKey("soaring");

    private static ResourceKey<Enchantment> createKey(String name) {
        ResourceKey<Enchantment> entry = ResourceKey.create(Registries.ENCHANTMENT, SummitersCommon.getId(name));
        ALL.add(entry);
        return entry;
    }

    @SuppressWarnings("SameParameterValue")
    private static Enchantment create(Identifier id, EquipmentSlotGroup group, HolderSet<Item> supportedItems, int maxLevel, EffectsAdder effectsAdder) {
        List<EquipmentSlotGroup> groups = new ArrayList<>();
        groups.add(group);
        if (group == EquipmentSlotGroup.ARMOR) {
            groups.add(EquipmentSlotGroup.SADDLE);
            groups.add(EquipmentSlotGroup.BODY);
        }
        Enchantment.Builder builder = Enchantment.enchantment(
                Enchantment.definition(
                        supportedItems,
                        5,
                        maxLevel,
                        Enchantment.dynamicCost(10, 10),
                        Enchantment.dynamicCost(40, 10),
                        2,
                        groups.toArray(new EquipmentSlotGroup[0])
                )
        );
        effectsAdder.addEffects(builder);
        return builder.build(id);
    }

    static void bootstrap(BootstrapContext<Enchantment> registry) {
        HolderGetter<Enchantment> enchantments = registry.lookup(Registries.ENCHANTMENT);
        HolderGetter<Item> items = registry.lookup(Registries.ITEM);
        registry.register(
                ALPINIST,
                create(
                        ALPINIST.identifier(),
                        EquipmentSlotGroup.MAINHAND,
                        items.getOrThrow(SummitersTags.ItemTags.CLIMBING_PICKS), 255, builder -> builder
                                .exclusiveWith(enchantments.getOrThrow(SummitersTags.EnchantmentTags.EXCLUDE_ALPINIST))
                                .withSpecialEffect(SummitersDataComponents.ALPINE, new AddValue(LevelBasedValue.perLevel(0.5f, 0.1f)))
                )
        );
        registry.register(
                SOARING,
                create(
                        SOARING.identifier(),
                        EquipmentSlotGroup.MAINHAND,
                        items.getOrThrow(SummitersTags.ItemTags.CLIMBING_PICKS), 10, builder -> builder
                                .exclusiveWith(enchantments.getOrThrow(SummitersTags.EnchantmentTags.EXCLUDE_SOARING))
                                .withSpecialEffect(SummitersDataComponents.SOAR, new AddValue(LevelBasedValue.perLevel(0.1f)))
                )
        );
    }

    interface EffectsAdder {
        void addEffects(Enchantment.Builder builder);
    }

    static void initialize() {
        // static initialisation
    }
}
