package net.shirojr.summiters.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.shirojr.summiters.init.SummittersItems;

public class SummitersModelProvider extends FabricModelProvider {
    public SummitersModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {

    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        SummittersItems.CLIMBING_PICKAXES.forEach(holder ->
                generators.generateFlatItem(holder.entry(), ModelTemplates.FLAT_HANDHELD_ITEM)
        );
    }
}
