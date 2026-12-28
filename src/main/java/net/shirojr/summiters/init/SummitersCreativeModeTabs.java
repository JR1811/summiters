package net.shirojr.summiters.init;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.shirojr.summiters.SummitersCommon;
import net.shirojr.summiters.util.ResourceKeyHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

@SuppressWarnings("unused")
public interface SummitersCreativeModeTabs {
    List<ResourceKeyHolder<CreativeModeTab, CreativeModeTab>> ALL = new ArrayList<>();

    ResourceKeyHolder<CreativeModeTab, CreativeModeTab> SUMMITERS = register("summiters", builder -> builder
            .icon(() -> SummittersItems.NETHERITE_CLIMBING_PICKAXE.entry().getDefaultInstance())
            .title(Component.translatable("creativeTab.summiters.summiters"))
            .displayItems((parameters, output) ->
                    SummittersItems.ALL.forEach(holder -> output.accept(holder.entry()))
            )
    );

    @SuppressWarnings("SameParameterValue")
    private static ResourceKeyHolder<CreativeModeTab, CreativeModeTab> register(String name, UnaryOperator<CreativeModeTab.Builder> builder) {
        ResourceKey<CreativeModeTab> key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, SummitersCommon.getId(name));
        CreativeModeTab entry = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key, builder.apply(FabricCreativeModeTab.builder()).build());
        ResourceKeyHolder<CreativeModeTab, CreativeModeTab> holder = new ResourceKeyHolder<>(key, entry);
        ALL.add(holder);
        return holder;
    }

    static void initialize() {
        // static initialisation
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
                SummittersItems.ALL.forEach(holder -> output.accept(holder.entry()))
        );
    }
}
