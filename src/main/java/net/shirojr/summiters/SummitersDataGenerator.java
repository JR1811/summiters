package net.shirojr.summiters;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.shirojr.summiters.datagen.*;
import net.shirojr.summiters.init.SummitersEnchantments;

public class SummitersDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generators) {
		FabricDataGenerator.Pack pack = generators.createPack();
		pack.addProvider(SummitersModelProvider::new);
		pack.addProvider(SummitersLanguageProvider::new);
		pack.addProvider(SummitersSoundsProvider::new);
		pack.addProvider(SummitersDynamicRegistryProvider::new);
		SummitersTagProvider.registerAll(pack);
	}

	@Override
	public void buildRegistry(RegistrySetBuilder registryBuilder) {
		DataGeneratorEntrypoint.super.buildRegistry(registryBuilder);
		registryBuilder.add(Registries.ENCHANTMENT, SummitersEnchantments::bootstrap);
	}
}
