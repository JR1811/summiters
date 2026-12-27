package net.shirojr.summiters.util;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashSet;

public class PlayerLookupUtil {
    public static HashSet<ServerPlayer> trackingAndSelf(LivingEntity entity) {
        HashSet<ServerPlayer> targets = new HashSet<>(PlayerLookup.tracking(entity));
        if (entity instanceof ServerPlayer serverPlayer) targets.add(serverPlayer);
        return targets;
    }
}
