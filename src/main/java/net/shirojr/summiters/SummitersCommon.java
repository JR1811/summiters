package net.shirojr.summiters;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;
import net.shirojr.summiters.init.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SummitersCommon implements ModInitializer {
	public static final String MOD_ID = "summiters";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		SummittersItems.initialize();
		SummitersCreativeModeTabs.initialize();
		SummitersDataComponents.initialize();
		SummitersTags.initialize();
		SummitersEvents.registerCommon();
		SummitersSounds.initialize();
		SummitersEnchantments.initialize();

		LOGGER.info("Are we there yet?");
	}

	public static Identifier getId(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
