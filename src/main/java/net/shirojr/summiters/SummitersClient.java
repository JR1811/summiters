package net.shirojr.summiters;

import net.fabricmc.api.ClientModInitializer;
import net.shirojr.summiters.init.SummitersEvents;

public class SummitersClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SummitersEvents.registerClient();
    }
}
