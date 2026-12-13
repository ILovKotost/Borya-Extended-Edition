package net.donila.friend.port;

import java.util.Optional;
import net.minecraft.class_1277;
import net.minecraft.class_1799;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2509;
import net.minecraft.class_2520;
import net.minecraft.class_7225;

/** Keeps the existing bag layout while using the current item-stack codec. */
public final class LegacyStacks {
    private LegacyStacks() {}

    public static class_2520 encode(class_1799 stack, class_7225.class_7874 registries, class_2487 prefix) {
        return class_1799.field_24671.encode(stack, registries.method_57093(class_2509.field_11560), prefix)
            .getOrThrow();
    }

    public static Optional<class_1799> decode(class_7225.class_7874 registries, class_2487 tag) {
        return class_1799.field_24671.parse(registries.method_57093(class_2509.field_11560), tag).result();
    }

    public static class_2499 pack(class_1277 bag, class_7225.class_7874 registries) {
        var saved = new class_2499();
        for (int slot = 0; slot < bag.method_5439(); slot++) {
            var stack = bag.method_5438(slot);
            if (!stack.method_7960()) saved.add(encode(stack, registries, new class_2487()));
        }
        return saved;
    }

    public static void unpack(class_1277 bag, class_2499 saved, class_7225.class_7874 registries) {
        bag.method_5448();
        for (int slot = 0; slot < saved.size(); slot++) {
            decode(registries, saved.method_68582(slot)).ifPresent(bag::method_5491);
        }
    }
}
