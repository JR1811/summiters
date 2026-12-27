package net.shirojr.summiters.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.shirojr.summiters.SummitersCommon;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public interface SummitersSounds {
    List<SoundEvent> ALL = new ArrayList<>();

    SoundEvent METAL_RELEASE = register("metal_release");
    SoundEvent METAL_STRIKE = register("metal_strike");

    private static SoundEvent register(String name) {
        Identifier id = SummitersCommon.getId(name);
        SoundEvent entry = Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
        ALL.add(entry);
        return entry;
    }

    static void initialize() {
        // static initialisation
    }
}
