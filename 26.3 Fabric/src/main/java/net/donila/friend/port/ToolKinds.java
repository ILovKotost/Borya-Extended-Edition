package net.donila.friend.port;

import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;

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

    public static boolean miningTool(net.minecraft.world.item.ItemStack stack) {
        return stack.is(net.minecraft.tags.ItemTags.AXES) || stack.is(net.minecraft.tags.ItemTags.HOES)
            || stack.is(net.minecraft.tags.ItemTags.PICKAXES) || stack.is(net.minecraft.tags.ItemTags.SHOVELS);
    }

    public static Material material(net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty()) return Material.NONE;
        boolean taggedTool = miningTool(stack) || stack.is(net.minecraft.tags.ItemTags.SWORDS);
        var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (taggedTool && id != null && id.getNamespace().equals("minecraft")) {
            var path = id.getPath();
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
        var tool = stack.get(net.minecraft.core.component.DataComponents.TOOL);
        if (tool == null) return taggedTool ? Material.NETHERITE : Material.NONE;
        for (var rule : tool.rules()) {
            if (rule.correctForDrops().orElse(true)) continue;
            var tag = rule.blocks().unwrapKey().orElse(null);
            if (net.minecraft.tags.BlockTags.INCORRECT_FOR_WOODEN_TOOL.equals(tag)) return Material.WOOD;
            if (net.minecraft.tags.BlockTags.INCORRECT_FOR_STONE_TOOL.equals(tag)) return Material.STONE;
            if (net.minecraft.tags.BlockTags.INCORRECT_FOR_COPPER_TOOL.equals(tag)) return Material.COPPER;
            if (net.minecraft.tags.BlockTags.INCORRECT_FOR_GOLD_TOOL.equals(tag)) return Material.GOLD;
            if (net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL.equals(tag)) return Material.IRON;
            if (net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL.equals(tag)) return Material.DIAMOND;
            if (net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL.equals(tag)) return Material.NETHERITE;
        }
        return taggedTool ? Material.NETHERITE : Material.NONE;
    }
}

