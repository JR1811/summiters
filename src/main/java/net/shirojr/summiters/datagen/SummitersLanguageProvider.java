package net.shirojr.summiters.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.shirojr.summiters.SummitersCommon;
import net.shirojr.summiters.init.SummitersCreativeModeTabs;
import net.shirojr.summiters.init.SummitersEnchantments;
import net.shirojr.summiters.init.SummitersTags;
import net.shirojr.summiters.init.SummittersItems;

import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class SummitersLanguageProvider extends FabricLanguageProvider {
    public SummitersLanguageProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(packOutput, registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder builder) {
        SummitersTags.ALL_TAGS.forEach(tagKey -> builder.add(tagKey, cleanString(tagKey.location())));
        SummittersItems.CLIMBING_PICKAXES.forEach(holder -> builder.add(holder.entry(), cleanString(holder.key().identifier())));
        SummitersEnchantments.ALL.forEach(key -> builder.add(Util.makeDescriptionId("enchantment", key.identifier()), cleanString(key.identifier())));
        SummitersCreativeModeTabs.ALL.forEach(holder -> builder.addCreativeModeTab(holder.key(), cleanString(holder.key().identifier())));

        try {
            Path existingFilePath = packOutput.getModContainer().findPath("assets/%s/lang/en_us.existing.json".formatted(SummitersCommon.MOD_ID)).orElseThrow();
            builder.add(existingFilePath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add existing language file!", e);
        }
    }

    private static String cleanString(Identifier id) {
        String result = id.getPath();
        if (result.contains("/")) {
            result = result.substring(result.lastIndexOf('/'));
        }
        StringBuilder sb = new StringBuilder();
        String[] words = result.split("_");
        for (int i = 0; i < words.length; i++) {
            if (i > 0) sb.append(" ");
            String word = words[i];
            sb.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }

        return sb.toString();
    }
}
