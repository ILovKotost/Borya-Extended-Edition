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
public final class Minigames implements ModInitializer {
    private enum Game { STARE, HIDE }

    private record Round(Game game, net.minecraft.server.level.ServerLevel world, UUID cat, long starts, long ends, int hiddenTicks) {
        Round hidden(boolean hidden) {
            return new Round(game, world, cat, starts, ends, hidden ? hiddenTicks + 1 : 0);
        }
    }

    private static final List<String> MOVES = List.of("камень", "ножницы", "бумага");
    private final Map<UUID, Round> rounds = new HashMap<>();
    private final Map<net.minecraft.server.level.ServerPlayer, Integer> lastPlay = new WeakHashMap<>();

    @Override public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            var play = net.minecraft.commands.Commands.literal("play").executes(c ->
                say(c.getSource().getPlayerOrException(),
                    "Игры: rock, scissors, paper, highfive, stare, hide. Отмена: /borya play stop."));
            String[] commands = {"rock", "scissors", "paper"};
            for (int i = 0; i < commands.length; i++) {
                int move = i;
                play.then(net.minecraft.commands.Commands.literal(commands[i]).executes(c -> hands(c.getSource().getPlayerOrException(), move)));
            }
            play.then(net.minecraft.commands.Commands.literal("highfive").executes(c -> highFive(c.getSource().getPlayerOrException())));
            play.then(net.minecraft.commands.Commands.literal("stare").executes(c -> start(c.getSource().getPlayerOrException(), Game.STARE)));
            play.then(net.minecraft.commands.Commands.literal("hide").executes(c -> start(c.getSource().getPlayerOrException(), Game.HIDE)));
            play.then(net.minecraft.commands.Commands.literal("stop").executes(c -> {
                var player = c.getSource().getPlayerOrException();
                return say(player, rounds.remove(player.getUUID()) == null ? "Раунд не запущен." : "Раунд отменён.");
            }));
            dispatcher.register(net.minecraft.commands.Commands.literal("borya").then(play));
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> tick(server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            rounds.clear();
            lastPlay.clear();
        });
    }

    private BoryaEntity ready(net.minecraft.server.level.ServerPlayer player, double distanceSquared) {
        if (rounds.containsKey(player.getUUID())) {
            say(player, "Раунд уже идёт. Для отмены — /borya play stop.");
            return null;
        }
        var world = player.level();
        var cat = world.getEntities(ModEntities.BORYA, b -> eligible(b, player, distanceSquared) && player.hasLineOfSight(b))
            .stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        if (cat == null) {
            say(player, "Подойди к Боре, с которым можешь играть.");
            return null;
        }
        if (rounds.values().stream().anyMatch(round -> round.world() == world && round.cat().equals(cat.getUUID()))) {
            say(player, "Боря уже играет. Подожди конца раунда.");
            return null;
        }
        int tick = world.getServer().getTickCount();
        Integer last = lastPlay.get(player);
        if (last != null && tick - last < 30) return null;
        lastPlay.put(player, tick);
        return cat;
    }

    private static boolean eligible(BoryaEntity cat, net.minecraft.server.level.ServerPlayer player, double distanceSquared) {
        return !player.isSpectator() && player.isAlive() && cat.isAlive()
            && cat.distanceToSqr(player) <= distanceSquared && cat.allowsCompanionUse(player)
            && !cat.вОбмороке() && !cat.погиб() && !cat.isSleeping() && !cat.дерётсяСейчас();
    }

    static int handResult(int yours, int borya) {
        return switch (Math.floorMod(borya - yours, 3)) {
            case 1 -> 1;
            case 2 -> -1;
            default -> 0;
        };
    }

    private int hands(net.minecraft.server.level.ServerPlayer player, int move) {
        var cat = ready(player, 16);
        if (cat == null) return 0;
        int choice = cat.getRandom().nextInt(MOVES.size());
        String result = switch (handResult(move, choice)) {
            case 1 -> "Ты выиграл!";
            case -1 -> "Боря выиграл!";
            default -> "Ничья!";
        };
        cat.eyes().смотреть(player);
        cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        return say(player, "У тебя — " + MOVES.get(move) + ", у Бори — " + MOVES.get(choice) + ". " + result);
    }

    private int highFive(net.minecraft.server.level.ServerPlayer player) {
        var cat = ready(player, 9);
        if (cat == null) return 0;
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        cat.eyes().смотреть(player);
        cat.playSound(net.minecraft.sounds.SoundEvents.CAT_SOUNDS.get(net.minecraft.world.entity.animal.feline.CatSoundVariants.SoundSet.CLASSIC).adultSounds().purrSound().value(), 0.4F, 1.15F);
        cat.bubble().сказать("Дай пять!", "радость");
        return 1;
    }

    private int start(net.minecraft.server.level.ServerPlayer player, Game game) {
        var cat = ready(player, 16);
        if (cat == null) return 0;
        var world = player.level();
        long now = world.getGameTime();
        long starts = now + (game == Game.HIDE ? 60 : 20);
        rounds.put(player.getUUID(),
            new Round(game, world, cat.getUUID(), starts, starts + (game == Game.HIDE ? 240 : 100), 0));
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
            if (world.getServer() != server) continue;
            if (!(world.getPlayerByUUID(entry.getKey()) instanceof net.minecraft.server.level.ServerPlayer player)) {
                iterator.remove();
                continue;
            }
            double distance = round.game() == Game.HIDE ? 144 : 36;
            if (!(world.getEntity(round.cat()) instanceof BoryaEntity cat) || !eligible(cat, player, distance)) {
                iterator.remove();
                say(player, "Раунд завершён. Боря недоступен или слишком далеко.");
                continue;
            }
            long now = world.getGameTime();
            if (now < round.starts()) continue;
            String result = null;
            if (round.game() == Game.STARE) {
                cat.eyes().смотреть(player);
                var toward = cat.getEyePosition().subtract(player.getEyePosition()).normalize();
                boolean looking = player.hasLineOfSight(cat)
                    && player.getViewVector(1).dot(toward) >= 0.96;
                if (!looking) result = "Ты отвёл взгляд. Боря выиграл!";
                else if (now >= round.ends()) result = "Пять секунд! Ты выиграл в гляделки.";
            } else {
                round = round.hidden(!cat.hasLineOfSight(player));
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

    private static int say(net.minecraft.server.level.ServerPlayer player, String text) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(text));
        return 1;
    }
}

