package net.donila.friend.port;

import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;

public final class FoodEffects {
    private FoodEffects() {}

    public static boolean hasAdverseEffect(net.minecraft.world.item.ItemStack stack) {
        if (!stack.has(net.minecraft.core.component.DataComponents.FOOD)) return false;
        net.minecraft.world.item.component.Consumable consumable = stack.get(net.minecraft.core.component.DataComponents.CONSUMABLE);
        if (consumable == null) return false;
        for (var effect : consumable.onConsumeEffects()) {
            if (effect instanceof net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect applied && applied.probability() > 0) {
                for (var status : applied.effects()) {
                    if (!status.getEffect().value().isBeneficial()) return true;
                }
            }
        }
        return false;
    }

    public static int chewTicks(net.minecraft.world.item.ItemStack stack) {
        if (!stack.has(net.minecraft.core.component.DataComponents.FOOD)) return 0;
        net.minecraft.world.item.component.Consumable consumable = stack.get(net.minecraft.core.component.DataComponents.CONSUMABLE);
        return consumable == null ? 0 : Math.max(1, consumable.consumeTicks());
    }
}
