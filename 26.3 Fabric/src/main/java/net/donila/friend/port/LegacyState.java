package net.donila.friend.port;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Keeps the old compound representation and save IDs on the new codec API. */
public abstract class LegacyState extends net.minecraft.world.level.saveddata.SavedData {
    public abstract net.minecraft.nbt.CompoundTag method_75(net.minecraft.nbt.CompoundTag tag);

    public static final class Factory<T extends LegacyState> {
        private final Supplier<T> create;
        private final net.minecraft.util.datafix.DataFixTypes dataFixType;
        private final com.mojang.serialization.Codec<T> codec;
        private final ConcurrentHashMap<String, net.minecraft.world.level.saveddata.SavedDataType<T>> types = new ConcurrentHashMap<>();

        public Factory(Supplier<T> create, Function<net.minecraft.nbt.CompoundTag, T> load, net.minecraft.util.datafix.DataFixTypes dataFixType) {
            this.create = create;
            this.dataFixType = dataFixType;
            this.codec = net.minecraft.nbt.CompoundTag.CODEC.xmap(load, state -> state.method_75(new net.minecraft.nbt.CompoundTag()));
        }

        public net.minecraft.world.level.saveddata.SavedDataType<T> type(String originalId) {
            return types.computeIfAbsent(originalId, id -> new net.minecraft.world.level.saveddata.SavedDataType<>(net.minecraft.resources.Identifier.withDefaultNamespace(id), create, codec, dataFixType));
        }
    }
}

