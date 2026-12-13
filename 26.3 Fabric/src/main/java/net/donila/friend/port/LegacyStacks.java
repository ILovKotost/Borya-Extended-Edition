package net.donila.friend.port;

import java.util.Optional;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.core.HolderLookup;

/** Keeps the existing bag layout while using the current item-stack codec. */
public final class LegacyStacks {
    private LegacyStacks() {}

    public static net.minecraft.nbt.Tag encode(net.minecraft.world.item.ItemStack stack, net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.CompoundTag prefix) {
        return net.minecraft.world.item.ItemStack.CODEC.encode(stack, registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), prefix)
            .getOrThrow();
    }

    public static Optional<net.minecraft.world.item.ItemStack> decode(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.CompoundTag tag) {
        return net.minecraft.world.item.ItemStack.CODEC.parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag).result();
    }

    public static net.minecraft.nbt.ListTag pack(net.minecraft.world.SimpleContainer bag, net.minecraft.core.HolderLookup.Provider registries) {
        var saved = new net.minecraft.nbt.ListTag();
        for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            var stack = bag.getItem(slot);
            if (!stack.isEmpty()) saved.add(encode(stack, registries, new net.minecraft.nbt.CompoundTag()));
        }
        return saved;
    }

    public static void unpack(net.minecraft.world.SimpleContainer bag, net.minecraft.nbt.ListTag saved, net.minecraft.core.HolderLookup.Provider registries) {
        bag.clearContent();
        for (int slot = 0; slot < saved.size(); slot++) {
            decode(registries, saved.getCompoundOrEmpty(slot)).ifPresent(bag::addItem);
        }
    }
}
