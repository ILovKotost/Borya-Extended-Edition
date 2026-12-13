package net.donila.friend.port;

import net.minecraft.class_1799;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_7923;
import net.minecraft.class_9334;

/** Tool material and tier from the item ID and effective tool component. */
public final class ToolKinds {
    public enum Material {
        WOOD(1, 0), STONE(2, 1), COPPER(2, 1), GOLD(2, 0),
        IRON(3, 2), DIAMOND(4, 3), NETHERITE(5, 4), NONE(0, -2);

        private final int tier;
        private final int damageBonus;

        Material(int tier, int damageBonus) {
            this.tier = tier;
            this.damageBonus = damageBonus;
        }

        public int tier() { return tier; }
        public float method_8028() { return damageBonus; }
    }

    private ToolKinds() {}

    public static boolean miningTool(class_1799 stack) {
        return stack.method_31573(class_3489.field_42612) || stack.method_31573(class_3489.field_42613)
            || stack.method_31573(class_3489.field_42614) || stack.method_31573(class_3489.field_42615);
    }

    public static Material material(class_1799 stack) {
        if (stack.method_7960()) return Material.NONE;
        boolean taggedTool = miningTool(stack) || stack.method_31573(class_3489.field_42611);
        var id = class_7923.field_41178.method_10221(stack.method_7909());
        if (taggedTool && id != null && id.method_12836().equals("minecraft")) {
            var path = id.method_12832();
            int separator = path.indexOf('_');
            if (separator > 0) {
                var vanilla = switch (path.substring(0, separator)) {
                    case "wooden" -> Material.WOOD;
                    case "stone" -> Material.STONE;
                    case "copper" -> Material.COPPER;
                    case "golden" -> Material.GOLD;
                    case "iron" -> Material.IRON;
                    case "diamond" -> Material.DIAMOND;
                    case "netherite" -> Material.NETHERITE;
                    default -> Material.NONE;
                };
                if (vanilla != Material.NONE) return vanilla;
            }
        }
        var tool = stack.method_58694(class_9334.field_50077);
        if (tool == null) return taggedTool ? Material.NETHERITE : Material.NONE;
        for (var rule : tool.comp_2498()) {
            if (rule.comp_2503().orElse(true)) continue;
            var tag = rule.comp_2501().method_45925().orElse(null);
            if (class_3481.field_49930.equals(tag)) return Material.WOOD;
            if (class_3481.field_49928.equals(tag)) return Material.STONE;
            if (class_3481.field_61210.equals(tag)) return Material.COPPER;
            if (class_3481.field_49929.equals(tag)) return Material.GOLD;
            if (class_3481.field_49927.equals(tag)) return Material.IRON;
            if (class_3481.field_49926.equals(tag)) return Material.DIAMOND;
            if (class_3481.field_49925.equals(tag)) return Material.NETHERITE;
        }
        return taggedTool ? Material.NETHERITE : Material.NONE;
    }
}

