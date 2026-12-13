package net.donila.friend.port;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.component.DataComponents;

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

    public static net.minecraft.world.entity.EquipmentSlot slot(net.minecraft.world.item.ItemStack item) {
        var wearable = item.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        return wearable == null ? null : wearable.slot();
    }

    public static boolean isArmor(net.minecraft.world.item.ItemStack item) {
        var slot = slot(item);
        return slot != null && slot.isArmor() && defense(item, slot) > 0;
    }

    public static double defense(net.minecraft.world.item.ItemStack item, net.minecraft.world.entity.EquipmentSlot slot) {
        final double[] value = {0};
        item.forEachModifier(slot, (type, modifier) -> {
            if (type.equals(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) || type.equals(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS)) {
                value[0] += modifier.amount();
            }
        });
        return value[0];
    }

    private static Material material(net.minecraft.world.item.ItemStack item) {
        if (!isArmor(item)) return Material.NONE;
        var equipment = item.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        var asset = equipment.assetId().orElse(null);
        if (asset == null || !asset.identifier().getNamespace().equals("minecraft")) return Material.CUSTOM;
        return switch (asset.identifier().getPath()) {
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

    public static int tier(net.minecraft.world.item.ItemStack item) { return material(item).tier; }
    public static String name(net.minecraft.world.item.ItemStack item) { return material(item).name; }
}

