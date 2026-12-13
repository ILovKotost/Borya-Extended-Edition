package net.donila.friend.port;

import net.minecraft.class_10124;
import net.minecraft.class_10132;
import net.minecraft.class_1799;
import net.minecraft.class_9334;

public final class FoodEffects {
    private FoodEffects() {}

    public static boolean hasAdverseEffect(class_1799 stack) {
        if (!stack.method_57826(class_9334.field_50075)) return false;
        class_10124 consumable = stack.method_58694(class_9334.field_53964);
        if (consumable == null) return false;
        for (var effect : consumable.comp_3089()) {
            if (effect instanceof class_10132 applied && applied.comp_3095() > 0) {
                for (var status : applied.comp_3094()) {
                    if (!status.method_5579().comp_349().method_5573()) return true;
                }
            }
        }
        return false;
    }

    public static int chewTicks(class_1799 stack) {
        if (!stack.method_57826(class_9334.field_50075)) return 0;
        class_10124 consumable = stack.method_58694(class_9334.field_53964);
        return consumable == null ? 0 : Math.max(1, consumable.method_62841());
    }
}
