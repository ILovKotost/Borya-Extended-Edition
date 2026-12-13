package net.donila.friend.port;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_1923;
import net.minecraft.class_3215;
import net.minecraft.class_3230;

/** Counts overlapping companion requests after ticket keys stopped accepting an owner. */
public final class CompanionTickets {
    private static final int FLAGS = class_3230.field_61097 | class_3230.field_61098;
    private static final Map<class_3215, Map<Ticket, Integer>> HELD = new WeakHashMap<>();

    private record Ticket(class_3230 type, class_1923 chunk, int radius) {}

    private CompanionTickets() {}

    public static class_3230 type(long expiryTicks) {
        return new class_3230(expiryTicks, FLAGS);
    }

    public static void acquire(class_3215 chunks, class_3230 type, class_1923 chunk, int radius) {
        HELD.computeIfAbsent(chunks, ignored -> new HashMap<>()).merge(new Ticket(type, chunk, radius), 1, Integer::sum);
        chunks.method_66009(type, chunk, radius);
    }

    public static void release(class_3215 chunks, class_3230 type, class_1923 chunk, int radius) {
        var counts = HELD.get(chunks);
        if (counts == null) return;
        var ticket = new Ticket(type, chunk, radius);
        var references = counts.get(ticket);
        if (references == null) return;
        if (references == 1) {
            counts.remove(ticket);
            chunks.method_66010(type, chunk, radius);
            if (counts.isEmpty()) HELD.remove(chunks);
        } else {
            counts.put(ticket, references - 1);
        }
    }
}
