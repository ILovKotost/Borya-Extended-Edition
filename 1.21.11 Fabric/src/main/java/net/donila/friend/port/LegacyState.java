package net.donila.friend.port;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.class_18;
import net.minecraft.class_2487;
import net.minecraft.class_4284;
import net.minecraft.class_10741;

/** Keeps the old compound representation and save IDs on the new codec API. */
public abstract class LegacyState extends class_18 {
    public abstract class_2487 method_75(class_2487 tag);

    public static final class Factory<T extends LegacyState> {
        private final Supplier<T> create;
        private final class_4284 dataFixType;
        private final com.mojang.serialization.Codec<T> codec;
        private final ConcurrentHashMap<String, class_10741<T>> types = new ConcurrentHashMap<>();

        public Factory(Supplier<T> create, Function<class_2487, T> load, class_4284 dataFixType) {
            this.create = create;
            this.dataFixType = dataFixType;
            this.codec = class_2487.field_25128.xmap(load, state -> state.method_75(new class_2487()));
        }

        public class_10741<T> type(String originalId) {
            return types.computeIfAbsent(originalId, id -> new class_10741<>(id, create, codec, dataFixType));
        }
    }
}

