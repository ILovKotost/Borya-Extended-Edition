package net.donila.friend.port;

import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_5134;
import net.minecraft.class_9334;

/** Reads wearable properties from the equipment and attribute components. */
public final class ArmorKinds {
    private enum Material {
        LEATHER(1, "кожаная"), CHAIN(1, "кольчужная"), TURTLE(1, ""), COPPER(2, "медная"),
        IRON(2, "железная"), GOLD(2, "золотая"), DIAMOND(3, "алмазная"),
        NETHERITE(4, "незеритовая"), CUSTOM(4, ""), NONE(0, "");

        private final int tier;
        private final String name;

        Material(int tier, String name) {
            this.tier = tier;
            this.name = name;
        }
    }

    private ArmorKinds() {}

    public static class_1304 slot(class_1799 item) {
        var wearable = item.method_58694(class_9334.field_54196);
        return wearable == null ? null : wearable.comp_3174();
    }

    public static boolean isArmor(class_1799 item) {
        var slot = slot(item);
        return slot != null && slot.method_46643() && defense(item, slot) > 0;
    }

    public static double defense(class_1799 item, class_1304 slot) {
        final double[] value = {0};
        item.method_57354(slot, (type, modifier) -> {
            if (type.equals(class_5134.field_23724) || type.equals(class_5134.field_23725)) {
                value[0] += modifier.comp_2449();
            }
        });
        return value[0];
    }

    private static Material material(class_1799 item) {
        if (!isArmor(item)) return Material.NONE;
        var equipment = item.method_58694(class_9334.field_54196);
        var asset = equipment.comp_3176().orElse(null);
        if (asset == null || !asset.method_29177().method_12836().equals("minecraft")) return Material.CUSTOM;
        return switch (asset.method_29177().method_12832()) {
            case "leather" -> Material.LEATHER;
            case "chainmail" -> Material.CHAIN;
            case "turtle_scute", "turtle" -> Material.TURTLE;
            case "copper" -> Material.COPPER;
            case "iron" -> Material.IRON;
            case "gold" -> Material.GOLD;
            case "diamond" -> Material.DIAMOND;
            case "netherite" -> Material.NETHERITE;
            default -> Material.CUSTOM;
        };
    }

    public static int tier(class_1799 item) { return material(item).tier; }
    public static String name(class_1799 item) { return material(item).name; }
}

