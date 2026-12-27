package net.shirojr.summiters.init;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.phys.Vec3;
import net.shirojr.summiters.SummitersCommon;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public interface SummitersDataComponents {
    List<DataComponentType<?>> ALL = new ArrayList<>();

    DataComponentType<Integer> USAGE_TICKS = register("usage_ticks", builder -> builder
            .persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    DataComponentType<Integer> PUNISHMENT_TICKS = register("punishment_ticks", builder -> builder
            .persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    DataComponentType<Integer> MAX_USAGE_TICKS = register("max_usage_ticks", builder -> builder
            .persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    DataComponentType<Double> MAX_RADIUS = register("max_radius", builder -> builder
            .persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE).build());
    DataComponentType<Double> RADIUS = register("radius", builder -> builder
            .persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE).build());
    DataComponentType<Vec3> POS = register("pos", builder -> builder
            .persistent(Vec3.CODEC).networkSynchronized(Vec3.STREAM_CODEC).build());

    private static <T> DataComponentType<T> register(String name, Function<DataComponentType.Builder<T>, DataComponentType<T>> builder) {
        DataComponentType<T> entry = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, SummitersCommon.getId(name), builder.apply(DataComponentType.builder()));
        ALL.add(entry);
        return entry;
    }

    static void initialize() {
        // static initialisation
    }
}
