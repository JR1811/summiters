package net.shirojr.summiters.util;

import net.minecraft.resources.ResourceKey;

public record ResourceKeyHolder<T, S extends T>(ResourceKey<T> key, S entry) {
}
