package net.donila.friend.port;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Replaces the vanilla compound tracker removed after 1.21.1. */
public final class CompoundTracker {
    public static final net.minecraft.network.syncher.EntityDataSerializer<net.minecraft.nbt.CompoundTag> TYPE = new net.minecraft.network.syncher.EntityDataSerializer<>() {
        @Override public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, net.minecraft.nbt.CompoundTag> codec() {
            return net.minecraft.network.codec.ByteBufCodecs.COMPOUND_TAG;
        }

        @Override public net.minecraft.nbt.CompoundTag copy(net.minecraft.nbt.CompoundTag value) {
            return value.copy();
        }
    };

    static {
        net.minecraft.network.syncher.EntityDataSerializers.registerSerializer(TYPE);
    }

    private CompoundTracker() {}
}
