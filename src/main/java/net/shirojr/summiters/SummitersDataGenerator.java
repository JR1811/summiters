package net.shirojr.summiters;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.shirojr.summiters.datagen.SummitersLanguageProvider;
import net.shirojr.summiters.datagen.SummitersModelProvider;
import net.shirojr.summiters.datagen.SummitersSoundsProvider;
import net.shirojr.summiters.datagen.SummitersTagProvider;

public class SummitersDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generators) {
		FabricDataGenerator.Pack pack = generators.createPack();
		pack.addProvider(SummitersModelProvider::new);
		pack.addProvider(SummitersLanguageProvider::new);
		pack.addProvider(SummitersSoundsProvider::new);
		SummitersTagProvider.registerAll(pack);
	}
}
