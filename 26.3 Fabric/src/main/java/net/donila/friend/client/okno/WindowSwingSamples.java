package net.donila.friend.client.okno;

import java.util.Map;
import java.util.Collections;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;

public final class WindowSwingSamples {
    private static final Map<LivingEntity, Sample> SWINGS = Collections.synchronizedMap(new WeakHashMap<>());

    private WindowSwingSamples() {}

    public static void apply(LivingEntity puppet, float progress, boolean mainHand, boolean fresh) {
        SWINGS.compute(puppet, (entity, previous) ->
            new Sample(fresh || previous == null ? progress : previous.progress, progress,
                mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND));
    }

    public static Float progress(LivingEntity puppet, float partialTick) {
        Sample swing = SWINGS.get(puppet);
        if (swing == null) return null;
        float delta = swing.progress - swing.previous;
        if (delta < 0) delta++;
        return swing.previous + Mth.clamp(partialTick, 0, 1) * delta;
    }

    public static LivingEntity.SwingDescription description(LivingEntity puppet) {
        Sample swing = SWINGS.get(puppet);
        return swing == null || swing.progress <= 0 ? null
            : new LivingEntity.SwingDescription(swing.hand, SwingAnimation.DEFAULT, 6);
    }

    private record Sample(float previous, float progress, InteractionHand hand) {}
}
