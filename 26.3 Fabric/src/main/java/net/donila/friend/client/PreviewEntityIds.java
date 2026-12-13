package net.donila.friend.client;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.world.entity.Entity;

public final class PreviewEntityIds {
    private static final AtomicInteger NEXT = new AtomicInteger(-1);

    private PreviewEntityIds() {}

    public static void assign(Entity preview) {
        preview.setId(NEXT.getAndDecrement());
    }
}
