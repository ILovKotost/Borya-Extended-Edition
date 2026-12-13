package net.donila.friend.port;

import net.minecraft.class_2487;
import net.minecraft.class_2941;
import net.minecraft.class_2943;
import net.minecraft.class_9129;
import net.minecraft.class_9135;
import net.minecraft.class_9139;

/** Replaces the vanilla compound tracker removed after 1.21.1. */
public final class CompoundTracker {
    public static final class_2941<class_2487> TYPE = new class_2941<>() {
        @Override public class_9139<? super class_9129, class_2487> codec() {
            return class_9135.field_48556;
        }

        @Override public class_2487 method_12714(class_2487 value) {
            return value.method_10553();
        }
    };

    static {
        class_2943.method_12720(TYPE);
    }

    private CompoundTracker() {}
}
