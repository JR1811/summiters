package net.shirojr.summiters.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.builder.SoundTypeBuilder;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricSoundsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.shirojr.summiters.SummitersCommon;
import net.shirojr.summiters.init.SummitersSounds;

import java.util.concurrent.CompletableFuture;

public class SummitersSoundsProvider extends FabricSoundsProvider {
    public SummitersSoundsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure(HolderLookup.Provider registryLookup, SoundExporter exporter) {
        for (SoundEvent soundEvent : SummitersSounds.ALL) {
            Identifier id = soundEvent.location();
            String subtitle = "sound.%s.%s".formatted(SummitersCommon.MOD_ID, id.getPath());
            exporter.add(soundEvent, SoundTypeBuilder.of(soundEvent)
                    .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id))
                    .subtitle(subtitle)
            );
        }
    }

    @Override
    public String getName() {
        return "Summiters Sounds";
    }
}
