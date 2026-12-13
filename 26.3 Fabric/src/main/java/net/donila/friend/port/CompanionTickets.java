package net.donila.friend.port;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.TicketType;

/** Counts overlapping companion requests after ticket keys stopped accepting an owner. */
public final class CompanionTickets {
    private static final int FLAGS = net.minecraft.server.level.TicketType.FLAG_LOADING | net.minecraft.server.level.TicketType.FLAG_SIMULATION;
    private static final Map<net.minecraft.server.level.ServerChunkCache, Map<Ticket, Integer>> HELD = new WeakHashMap<>();

    private record Ticket(net.minecraft.server.level.TicketType type, net.minecraft.world.level.ChunkPos chunk, int radius) {}

    private CompanionTickets() {}

    public static net.minecraft.server.level.TicketType type(long expiryTicks) {
        return new net.minecraft.server.level.TicketType(expiryTicks, FLAGS);
    }

    public static void acquire(net.minecraft.server.level.ServerChunkCache chunks, net.minecraft.server.level.TicketType type, net.minecraft.world.level.ChunkPos chunk, int radius) {
        HELD.computeIfAbsent(chunks, ignored -> new HashMap<>()).merge(new Ticket(type, chunk, radius), 1, Integer::sum);
        chunks.addTicketWithRadius(type, chunk, radius);
    }

    public static void release(net.minecraft.server.level.ServerChunkCache chunks, net.minecraft.server.level.TicketType type, net.minecraft.world.level.ChunkPos chunk, int radius) {
        var counts = HELD.get(chunks);
        if (counts == null) return;
        var ticket = new Ticket(type, chunk, radius);
        var references = counts.get(ticket);
        if (references == null) return;
        if (references == 1) {
            counts.remove(ticket);
            chunks.removeTicketWithRadius(type, chunk, radius);
            if (counts.isEmpty()) HELD.remove(chunks);
        } else {
            counts.put(ticket, references - 1);
        }
    }
}
