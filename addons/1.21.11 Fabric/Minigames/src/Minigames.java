package mcfriend.addons.minigames;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.*;

public final class Minigames implements ModInitializer {
    private enum Game { STARE, HIDE }

    private record Round(Game game, class_3218 world, UUID cat, long starts, long ends, int hiddenTicks) {
        Round hidden(boolean hidden) {
            return new Round(game, world, cat, starts, ends, hidden ? hiddenTicks + 1 : 0);
        }
    }

    private static final List<String> MOVES = List.of("камень", "ножницы", "бумага");
    private final Map<UUID, Round> rounds = new HashMap<>();
    private final Map<class_3222, Integer> lastPlay = new WeakHashMap<>();

    @Override public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            var play = class_2170.method_9247("play").executes(c ->
                say(c.getSource().method_9207(),
                    "Игры: rock, scissors, paper, highfive, stare, hide. Отмена: /borya play stop."));
            String[] commands = {"rock", "scissors", "paper"};
            for (int i = 0; i < commands.length; i++) {
                int move = i;
                play.then(class_2170.method_9247(commands[i]).executes(c -> hands(c.getSource().method_9207(), move)));
            }
            play.then(class_2170.method_9247("highfive").executes(c -> highFive(c.getSource().method_9207())));
            play.then(class_2170.method_9247("stare").executes(c -> start(c.getSource().method_9207(), Game.STARE)));
            play.then(class_2170.method_9247("hide").executes(c -> start(c.getSource().method_9207(), Game.HIDE)));
            play.then(class_2170.method_9247("stop").executes(c -> {
                var player = c.getSource().method_9207();
                return say(player, rounds.remove(player.method_5667()) == null ? "Раунд не запущен." : "Раунд отменён.");
            }));
            dispatcher.register(class_2170.method_9247("borya").then(play));
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> tick(server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            rounds.clear();
            lastPlay.clear();
        });
    }

    private BoryaEntity ready(class_3222 player, double distanceSquared) {
        if (rounds.containsKey(player.method_5667())) {
            say(player, "Раунд уже идёт. Для отмены — /borya play stop.");
            return null;
        }
        var world = player.method_51469();
        var cat = world.method_18198(ModEntities.BORYA, b -> eligible(b, player, distanceSquared) && player.method_6057(b))
            .stream().min(java.util.Comparator.comparingDouble(player::method_5858)).orElse(null);
        if (cat == null) {
            say(player, "Подойди к Боре, с которым можешь играть.");
            return null;
        }
        if (rounds.values().stream().anyMatch(round -> round.world() == world && round.cat().equals(cat.method_5667()))) {
            say(player, "Боря уже играет. Подожди конца раунда.");
            return null;
        }
        int tick = world.method_8503().method_3780();
        Integer last = lastPlay.get(player);
        if (last != null && tick - last < 30) return null;
        lastPlay.put(player, tick);
        return cat;
    }

    private static boolean eligible(BoryaEntity cat, class_3222 player, double distanceSquared) {
        return !player.method_7325() && player.method_5805() && cat.method_5805()
            && cat.method_5858(player) <= distanceSquared && cat.allowsCompanionUse(player)
            && !cat.вОбмороке() && !cat.погиб() && !cat.method_6113() && !cat.дерётсяСейчас();
    }

    static int handResult(int yours, int borya) {
        return switch (Math.floorMod(borya - yours, 3)) {
            case 1 -> 1;
            case 2 -> -1;
            default -> 0;
        };
    }

    private int hands(class_3222 player, int move) {
        var cat = ready(player, 16);
        if (cat == null) return 0;
        int choice = cat.method_59922().method_43048(MOVES.size());
        String result = switch (handResult(move, choice)) {
            case 1 -> "Ты выиграл!";
            case -1 -> "Боря выиграл!";
            default -> "Ничья!";
        };
        cat.eyes().смотреть(player);
        cat.method_6104(class_1268.field_5808);
        return say(player, "У тебя — " + MOVES.get(move) + ", у Бори — " + MOVES.get(choice) + ". " + result);
    }

    private int highFive(class_3222 player) {
        var cat = ready(player, 9);
        if (cat == null) return 0;
        player.method_23667(class_1268.field_5808, true);
        cat.method_6104(class_1268.field_5808);
        cat.eyes().смотреть(player);
        cat.method_5783(class_3417.field_14741, 0.4F, 1.15F);
        cat.bubble().сказать("Дай пять!", "радость");
        return 1;
    }

    private int start(class_3222 player, Game game) {
        var cat = ready(player, 16);
        if (cat == null) return 0;
        var world = player.method_51469();
        long now = world.method_75260();
        long starts = now + (game == Game.HIDE ? 60 : 20);
        rounds.put(player.method_5667(),
            new Round(game, world, cat.method_5667(), starts, starts + (game == Game.HIDE ? 240 : 100), 0));
        return say(player, game == Game.HIDE
            ? "Боря считает до трёх. Спрячься из виду на три секунды подряд. Оставайся в пределах 12 блоков."
            : "Гляделки начнутся через секунду. Смотри Боре в глаза пять секунд.");
    }

    private void tick(net.minecraft.server.MinecraftServer server) {
        var iterator = rounds.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            var round = entry.getValue();
            var world = round.world();
            if (world.method_8503() != server) continue;
            if (!(world.method_18470(entry.getKey()) instanceof class_3222 player)) {
                iterator.remove();
                continue;
            }
            double distance = round.game() == Game.HIDE ? 144 : 36;
            if (!(world.method_66347(round.cat()) instanceof BoryaEntity cat) || !eligible(cat, player, distance)) {
                iterator.remove();
                say(player, "Раунд завершён. Боря недоступен или слишком далеко.");
                continue;
            }
            long now = world.method_75260();
            if (now < round.starts()) continue;
            String result = null;
            if (round.game() == Game.STARE) {
                cat.eyes().смотреть(player);
                var toward = cat.method_33571().method_1020(player.method_33571()).method_1029();
                boolean looking = player.method_6057(cat)
                    && player.method_5828(1).method_1026(toward) >= 0.96;
                if (!looking) result = "Ты отвёл взгляд. Боря выиграл!";
                else if (now >= round.ends()) result = "Пять секунд! Ты выиграл в гляделки.";
            } else {
                round = round.hidden(!cat.method_6057(player));
                entry.setValue(round);
                if (round.hiddenTicks() >= 60) result = "Ты спрятался. Боря тебя не нашёл!";
                else if (now >= round.ends()) result = "Время вышло. Боря выиграл!";
            }
            if (result != null) {
                iterator.remove();
                say(player, result);
            }
        }
    }

    private static int say(class_3222 player, String text) {
        player.method_64398(class_2561.method_43470(text));
        return 1;
    }
}

