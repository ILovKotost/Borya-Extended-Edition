package net.donila.friend.item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.debug.Slice;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Route;
import net.donila.friend.move.Router;
import net.donila.friend.move.Terrain;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.ModifyOutput;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.server.MinecraftServer;

public class ModItems {
   public static final net.minecraft.world.item.Item WAND = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("wand"), new ModItems.Wand(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("wand"))).stacksTo(1))
   );
   private static final net.minecraft.resources.ResourceKey<net.minecraft.world.item.CreativeModeTab> TOOLS = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, net.minecraft.resources.Identifier.withDefaultNamespace("tools_and_utilities"));
   public static final net.minecraft.world.item.Item MARKER = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("marker"), new Marker(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("marker"))).stacksTo(1))
   );
   public static final net.minecraft.world.item.Item GAUGE = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("gauge"), new Gauge(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("gauge"))).stacksTo(1))
   );
   public static final net.minecraft.world.item.Item CHISEL = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("chisel"), new Chisel(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("chisel"))).stacksTo(1))
   );
   public static final net.minecraft.world.item.Item FRAME = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("frame"), new Frame(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("frame"))).stacksTo(1))
   );
   public static final net.minecraft.world.item.Item STAMP = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("stamp"), new Stamp(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("stamp"))).stacksTo(1))
   );
   public static final net.minecraft.world.item.Item CALL = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("call"), new Call(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("call"))).stacksTo(1))
   );
   public static final net.minecraft.world.item.Item EXIT = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("exit"), new Exit(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("exit"))).stacksTo(1))
   );
   public static final net.minecraft.world.item.Item RECORDER = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("recorder"), new Recorder(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("recorder"))).stacksTo(1))
   );

   public static void register() {
      CreativeModeTabEvents.modifyOutputEvent(TOOLS).register((ModifyOutput)entries -> {
         entries.accept(WAND);
         entries.accept(MARKER);
         entries.accept(GAUGE);
         entries.accept(CHISEL);
         entries.accept(CALL);
         entries.accept(EXIT);
         entries.accept(RECORDER);
         entries.accept(STAMP);
         entries.accept(FRAME);
      });
   }

   public static class Wand extends net.minecraft.world.item.Item {
      private static final double SEARCH = 256.0;
      private static final int LOG_MOVES = 80;
      private static final Map<UUID, net.minecraft.core.BlockPos> STARTS = new HashMap<>();
      private static final Map<UUID, ModItems.Wand.Plan> PLANS = new HashMap<>();
      private static float millis;
      private static int cells;

      public static net.minecraft.core.BlockPos[] lastPair(net.minecraft.world.entity.player.Player player) {
         ModItems.Wand.Plan plan = PLANS.get(player.getUUID());
         return plan == null ? null : new net.minecraft.core.BlockPos[]{plan.from(), plan.to()};
      }

      public static void watchTools(MinecraftServer server) {
         for (net.minecraft.server.level.ServerPlayer player : server.getPlayerList().getPlayers()) {
            ModItems.Wand.Plan plan = PLANS.get(player.getUUID());
            if (plan != null) {
               net.minecraft.world.item.ItemStack now = player.getOffhandItem();
               double mining = player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MINING_EFFICIENCY);
               if (now.getItem() != plan.tool() || !(Math.abs(mining - plan.mining()) < 1.0E-6)) {
                  replan(player, plan.from(), plan.to());
               }
            }
         }
      }

      private static void replan(net.minecraft.server.level.ServerPlayer player, net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to) {
         long began = System.nanoTime();
         ModItems.Wand.Found found = plan(player, from, to);
         double ms = (System.nanoTime() - began) / 1000000.0;
         Route route = found.route();
         remember(player, from, to);
         draw(player, from, to, route);
         net.minecraft.world.item.ItemStack tool = player.getOffhandItem();
         player.sendOverlayMessage(
            net.minecraft.network.chat.Component.literal(
               String.format(
                  "[%s · %s] %d ходов, цена %.0f тиков",
                  tool.isEmpty() ? "рукой" : tool.getHoverName().getString(),
                  found.run() ? "бегом" : "шагом",
                  route.size(),
                  route.cost()
               )
            ));
         McFriend.LOGGER
            .info(
               "Указка: переложила маршрут под «{}» {} — {} ходов, цена {}, {} мс",
               new Object[]{
                  tool.isEmpty() ? "рукой" : tool.getHoverName().getString(),
                  found.run() ? "БЕГОМ" : "ШАГОМ",
                  route.size(),
                  String.format("%.1f", route.cost()),
                  String.format("%.1f", ms)
               }
            );
      }

      private static void remember(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to) {
         PLANS.put(player.getUUID(), new ModItems.Wand.Plan(from, to, player.getOffhandItem().getItem(), player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MINING_EFFICIENCY)));
      }

      public Wand(net.minecraft.world.item.Item.Properties properties) {
         super(properties);
      }

      public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
         net.minecraft.world.level.Level level = context.getLevel();
         if (level.isClientSide()) {
            return net.minecraft.world.InteractionResult.SUCCESS;
         } else {
            net.minecraft.world.entity.player.Player player = context.getPlayer();
            net.minecraft.core.BlockPos spot = Terrain.footing(level, context.getClickedPos().relative(context.getClickedFace()), 1.8);
            return player != null && player.isShiftKeyDown() ? this.plan(context, player, spot) : this.send(context, player, spot);
         }
      }

      public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
         net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
         if (level.isClientSide()) {
            return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
         } else if (!player.isShiftKeyDown()) {
            return net.minecraft.world.InteractionResult.PASS;
         } else {
            List<WalkerEntity> walkers = level.getEntitiesOfClass(WalkerEntity.class, player.getBoundingBox().inflate(256.0));
            if (walkers.isEmpty()) {
               player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[ходок] Ходока рядом нет"));
               return net.minecraft.world.InteractionResult.FAIL;
            } else {
               walkers.sort(Comparator.comparingDouble(player::distanceToSqr));
               WalkerEntity.Mode became = walkers.get(0).flipMode();
               player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[ходок] Поиск: " + became.label()));
               return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
            }
         }
      }

      private net.minecraft.world.InteractionResult plan(net.minecraft.world.item.context.UseOnContext context, net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos spot) {
         net.minecraft.core.BlockPos start = STARTS.remove(player.getUUID());
         if (start == null) {
            STARTS.put(player.getUUID(), spot);
            say(context, "Начало: " + spot.toShortString() + ". Ткни с шифтом ещё раз — конец");
            clear(player);
            return net.minecraft.world.InteractionResult.CONSUME;
         } else {
            long began = System.nanoTime();
            ModItems.Wand.Found found = plan(player, start, spot);
            double ms = (System.nanoTime() - began) / 1000000.0;
            Route route = found.route();
            describe(context.getLevel(), start, spot, route, found.body(), ms);
            remember(player, start, spot);
            draw(player, start, spot, route);
            say(
               context,
               route.reached()
                  ? String.format("Маршрут %s: %d ходов, цена %.1f", found.run() ? "бегом" : "шагом", route.size(), route.cost())
                  : "До конца дороги нет. Дотянулся на " + route.size() + " ходов"
            );
            return net.minecraft.world.InteractionResult.CONSUME;
         }
      }

      private static void describe(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos start, net.minecraft.core.BlockPos goal, Route route, Moves.Body body, double ms) {
         McFriend.LOGGER.info("=== МАРШРУТ {} -> {} ===", start.toShortString(), goal.toShortString());
         Moves.Digging digs = body.digging();
         McFriend.LOGGER
            .info(
               "тело: шаг блока {} тиков, переступает {}, рост {}, прыжок={}, копает {}",
               new Object[]{
                  String.format("%.2f", body.walkCost()),
                  String.format("%.2f", body.stepHeight()),
                  String.format("%.2f", body.height()),
                  body.canJump(),
                  !digs.allowed() ? "НЕТ" : (digs.tool().isEmpty() ? "РУКОЙ" : digs.tool().getHoverName().getString())
               }
            );
         if (route.isEmpty()) {
            McFriend.LOGGER.info("ходов нет вообще. {} | просмотрено {} | за {} мс", new Object[]{route.why(), route.visited(), String.format("%.1f", ms)});
         } else {
            int shown = Math.min(route.size(), 80);

            for (int i = 0; i < shown; i++) {
               Move move = route.moves().get(i);
               McFriend.LOGGER
                  .info(
                     "{}. {} -> {}  {}  {} тиков",
                     new Object[]{i + 1, move.from().toShortString(), move.to().toShortString(), name(move.kind()), String.format("%.2f", move.cost())}
                  );
               if (move.kind() == Move.Kind.JUMP) {
                  McFriend.LOGGER.info(Slice.overJump(level, move.from(), move.to(), body));
               }
            }

            if (route.size() > shown) {
               McFriend.LOGGER.info("... и ещё {} ходов", route.size() - shown);
            }

            McFriend.LOGGER
               .info(
                  "итого: {} ходов, цена {} тиков, посчитал за {} мс",
                  new Object[]{route.size(), String.format("%.1f", route.cost()), String.format("%.1f", ms)}
               );
            McFriend.LOGGER.info("ПОЧЕМУ ЗАКОНЧИЛ: {} | просмотрено клеток {} | за радиусом {}", new Object[]{route.why(), route.visited(), route.clipped()});
         }
      }

      private static String name(Move.Kind kind) {
         return switch (kind) {
            case WALK -> "шаг     ";
            case DIAGONAL -> "наискось";
            case ASCEND -> "подъём  ";
            case DESCEND -> "спуск   ";
            case JUMP -> "ПРЫЖОК  ";
            case DROP -> "СХОД    ";
            case DIG -> "ПРОКОПАТЬ";
            case DOOR -> "ДВЕРЬ";
            case LADDER -> "ЛЕСТНИЦА";
            case SWIM -> "ЛИФТ    ";
            case BRIDGE -> "МОСТ    ";
            case PILLAR -> "СТОЛБ   ";
            case STEP_OUT -> "ИЗ ВОДЫ ";
            case DRY_SHAFT -> "СУХАЯ ШАХТА";
         };
      }

      private static void draw(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos start, net.minecraft.core.BlockPos goal, Route route) {
         if (player instanceof net.minecraft.server.level.ServerPlayer server) {
            List<net.minecraft.core.BlockPos> steps = route.isEmpty() ? List.of(start) : route.positions();
            List<Integer> kinds = new ArrayList<>(route.size());

            for (Move move : route.moves()) {
               kinds.add(move.kind().ordinal());
            }

            ServerPlayNetworking.send(server, new RouteReport(player.getId(), steps, kinds, -1, goal, 1, millis, cells));
         }
      }

      private static void clear(net.minecraft.world.entity.player.Player player) {
         if (player instanceof net.minecraft.server.level.ServerPlayer server) {
            ServerPlayNetworking.send(server, new RouteReport(player.getId(), List.of(), List.of(), -1, null, 1));
         }
      }

      private static ModItems.Wand.Found plan(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to) {
         double far = Math.sqrt(from.distSqr(to));
         boolean run = WalkerEntity.runsFrom(far);
         Moves.Body body = bodyOf(player, run);
         long began = System.nanoTime();
         Route route = Router.find(player.level(), from, to, body);
         if (!run && !WalkerEntity.walkFits(route, far, body)) {
            Moves.Body faster = bodyOf(player, true);
            Route again = Router.find(player.level(), from, to, faster);
            millis = (float)((System.nanoTime() - began) / 1000000.0);
            cells = again.visited();
            return new ModItems.Wand.Found(again, faster, true);
         } else {
            millis = (float)((System.nanoTime() - began) / 1000000.0);
            cells = route.visited();
            return new ModItems.Wand.Found(route, body, run);
         }
      }

      public static Moves.Body bodyFor(net.minecraft.world.entity.player.Player player, boolean run) {
         return bodyOf(player, run);
      }

      private static Moves.Body bodyOf(net.minecraft.world.entity.player.Player player, boolean run) {
         List<WalkerEntity> walkers = player.level().getEntitiesOfClass(WalkerEntity.class, player.getBoundingBox().inflate(256.0));
         Moves.Digging digs = new Moves.Digging(true, player.getOffhandItem(), Breaking.mining(player), Breaking.haste(player));
         return (walkers.isEmpty() ? WalkerEntity.defaultBody(run) : walkers.get(0).body(run)).jumping().honestly().digging(digs);
      }

      private net.minecraft.world.InteractionResult send(net.minecraft.world.item.context.UseOnContext context, net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos destination) {
         net.minecraft.world.phys.AABB around = player != null ? player.getBoundingBox().inflate(256.0) : new net.minecraft.world.phys.AABB(context.getClickedPos()).inflate(256.0);
         List<WalkerEntity> walkers = context.getLevel().getEntitiesOfClass(WalkerEntity.class, around);
         if (walkers.isEmpty()) {
            say(context, "Ходока рядом нет");
            return net.minecraft.world.InteractionResult.FAIL;
         } else {
            walkers.sort(
               Comparator.comparingDouble(walkerx -> walkerx.distanceToSqr(destination.getX(), destination.getY(), destination.getZ()))
            );
            WalkerEntity walker = walkers.get(0);
            walker.sendTo(destination, context.getPlayer());
            say(context, "Думаю, как дойти до " + destination.toShortString());
            return net.minecraft.world.InteractionResult.CONSUME;
         }
      }

      private static void say(net.minecraft.world.item.context.UseOnContext context, String text) {
         if (context.getPlayer() != null) {
            context.getPlayer().sendOverlayMessage(net.minecraft.network.chat.Component.literal("[ходок] " + text));
         }
      }

      private record Found(Route route, Moves.Body body, boolean run) {
      }

      private record Plan(net.minecraft.core.BlockPos from, net.minecraft.core.BlockPos to, net.minecraft.world.item.Item tool, double mining) {
      }
   }
}
