package net.donila.friend.port;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Keeps pre-1.21.11 entity keys at the root of the Minecraft save record. */
public final class LegacyEntityData {
    private static final MapCodec<net.minecraft.nbt.CompoundTag> TAG_FIELDS = new MapCodec<>() {
        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.empty();
        }

        @Override
        public <T> DataResult<net.minecraft.nbt.CompoundTag> decode(DynamicOps<T> ops, MapLike<T> input) {
            var tag = new net.minecraft.nbt.CompoundTag();
            for (var pair : input.entries().toList()) {
                var key = ops.getStringValue(pair.getFirst()).result();
                if (key.isEmpty()) return DataResult.error(() -> "Expected a string NBT key");
                tag.put(key.get(), ops.convertTo(net.minecraft.nbt.NbtOps.INSTANCE, pair.getSecond()));
            }
            return DataResult.success(tag);
        }

        @Override
        public <T> RecordBuilder<T> encode(net.minecraft.nbt.CompoundTag tag, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            for (String key : tag.keySet()) {
                prefix.add(key, net.minecraft.nbt.NbtOps.INSTANCE.convertTo(ops, tag.get(key)));
            }
            return prefix;
        }
    };

    private LegacyEntityData() {}

    public static net.minecraft.nbt.CompoundTag read(net.minecraft.world.level.storage.ValueInput input) {
        return input.read(TAG_FIELDS).orElseThrow();
    }

    public static void write(net.minecraft.world.level.storage.ValueOutput output, net.minecraft.nbt.CompoundTag tag) {
        output.store(TAG_FIELDS, tag);
    }
}
