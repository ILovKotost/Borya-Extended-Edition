package net.donila.friend.port;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.stream.Stream;
import net.minecraft.class_2487;
import net.minecraft.class_2509;
import net.minecraft.class_11368;
import net.minecraft.class_11372;

/** Keeps pre-1.21.11 entity keys at the root of the Minecraft save record. */
public final class LegacyEntityData {
    private static final MapCodec<class_2487> TAG_FIELDS = new MapCodec<>() {
        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.empty();
        }

        @Override
        public <T> DataResult<class_2487> decode(DynamicOps<T> ops, MapLike<T> input) {
            var tag = new class_2487();
            for (var pair : input.entries().toList()) {
                var key = ops.getStringValue(pair.getFirst()).result();
                if (key.isEmpty()) return DataResult.error(() -> "Expected a string NBT key");
                tag.method_10566(key.get(), ops.convertTo(class_2509.field_11560, pair.getSecond()));
            }
            return DataResult.success(tag);
        }

        @Override
        public <T> RecordBuilder<T> encode(class_2487 tag, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            for (String key : tag.method_10541()) {
                prefix.add(key, class_2509.field_11560.convertTo(ops, tag.method_10580(key)));
            }
            return prefix;
        }
    };

    private LegacyEntityData() {}

    public static class_2487 read(class_11368 input) {
        return input.method_71418(TAG_FIELDS).orElseThrow();
    }

    public static void write(class_11372 output, class_2487 tag) {
        output.method_71460(TAG_FIELDS, tag);
    }
}
