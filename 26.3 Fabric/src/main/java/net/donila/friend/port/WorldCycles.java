package net.donila.friend.port;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClocks;

public final class WorldCycles {
    private WorldCycles() {}

    public static void setDayTime(ServerLevel world, long ticks) {
        var clock = world.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        world.clockManager().setTotalTicks(clock, ticks);
    }

    public static void setWeather(ServerLevel world, int clearTime, int weatherTime, boolean rain, boolean thunder) {
        var data = world.getWeatherData();
        data.setClearWeatherTime(clearTime);
        data.setRainTime(weatherTime);
        data.setThunderTime(weatherTime);
        data.setRaining(rain);
        data.setThundering(thunder);
    }
}
