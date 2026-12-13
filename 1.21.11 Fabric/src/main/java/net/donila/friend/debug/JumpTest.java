package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1309;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_5134;

public final class JumpTest {
   private static final int COUNTDOWN = 80;
   private static final double MIN_RUNUP = 5.0;
   private static final int MAX_RUNUP_TICKS = 300;
   private static final int MAX_AIR_TICKS = 60;
   private static JumpTest active;
   private final class_3222 player;
   private WalkerEntity walker;
   private final class_2338 startPos;
   private final class_243 start;
   private final class_243 axis;
   private final double runup;
   private final float yaw;
   private final List<double[]> flight = new ArrayList<>();
   private final List<String> summary = new ArrayList<>();
   private int legIndex;
   private JumpTest.Phase phase;
   private int ticks;
   private class_243 last;
   private class_243 launchAt;
   private boolean airborne;
   private double launchSpeed;
   private double peak;

   private static boolean isWalker(JumpTest.Leg leg) {
      return leg == JumpTest.Leg.WALKER_WALK || leg == JumpTest.Leg.WALKER_RUN;
   }

   private JumpTest(class_3222 player, class_2338 startPos, class_2338 linePos) {
      this.player = player;
      this.startPos = startPos;
      this.start = class_243.method_24955(startPos);
      class_243 line = class_243.method_24955(linePos);
      class_243 flat = new class_243(line.field_1352 - this.start.field_1352, 0.0, line.field_1350 - this.start.field_1350);
      this.runup = flat.method_1033();
      this.axis = this.runup < 1.0E-6 ? new class_243(0.0, 0.0, 1.0) : flat.method_1021(1.0 / this.runup);
      this.yaw = (float)(Math.atan2(this.axis.field_1350, this.axis.field_1352) * (180.0 / Math.PI)) - 90.0F;
   }

   public static boolean running() {
      return active != null;
   }

   public static void start(class_3222 player, class_2338 from, class_2338 line) {
      JumpTest test = new JumpTest(player, from, line);
      if (test.runup < 5.0) {
         say(player, "Разбег коротковат: нужно хотя бы 5 блоков");
      } else {
         active = test;
         McFriend.LOGGER
            .info(
               "=== ЗАМЕР ПРЫЖКА: разбег {} бл от {} до черты {} ===",
               new Object[]{String.format("%.2f", test.runup), from.method_23854(), line.method_23854()}
            );
         McFriend.LOGGER.info("За чертой нужен ровный пол — он приземлится дальше неё");
         test.beginLeg(0);
      }
   }

   public static void stop() {
      if (active != null) {
         active.restoreWalker();
         active.release();
         active = null;
      }
   }

   public static void tickAll() {
      if (active != null) {
         active.tick();
      }
   }

   private class_1309 subject() {
      return (class_1309)(isWalker(JumpTest.Leg.values()[this.legIndex]) ? this.walker : this.player);
   }

   private WalkerEntity findWalker() {
      List<WalkerEntity> near = this.player.method_51469().method_18467(WalkerEntity.class, this.player.method_5829().method_1014(64.0));
      return near.isEmpty() ? null : near.get(0);
   }

   private void beginLeg(int index) {
      this.legIndex = index;
      this.phase = JumpTest.Phase.COUNTDOWN;
      this.ticks = 0;
      this.flight.clear();
      this.last = null;
      this.launchAt = null;
      this.airborne = false;
      this.peak = 0.0;
      JumpTest.Leg leg = JumpTest.Leg.values()[index];
      if (isWalker(leg)) {
         if (this.walker == null) {
            this.walker = this.findWalker();
         }

         if (this.walker == null) {
            say(this.player, "Ходока рядом нет — пропускаю его отрезки");
            this.summary.add(this.name() + ": Ходок не найден");
            this.nextLeg();
            return;
         }

         this.walker.method_5996(class_5134.field_23719).method_6192(leg == JumpTest.Leg.WALKER_RUN ? 0.27738461538461534 : 0.3163);
         this.walker.method_5728(leg == JumpTest.Leg.WALKER_RUN);
         this.walker.stop();
         this.walker.method_5808(this.start.field_1352, this.startPos.method_10264(), this.start.field_1350, this.yaw, 0.0F);
         this.walker.method_5636(this.yaw);
         this.walker.method_18799(class_243.field_1353);
         this.player
            .field_13987
            .method_14363(
               this.start.field_1352 - this.axis.field_1352 * 4.0,
               this.startPos.method_10264(),
               this.start.field_1350 - this.axis.field_1350 * 4.0,
               this.yaw,
               0.0F
            );
      } else {
         if (this.walker != null) {
            this.walker.stop();
            this.walker.method_5728(false);
            this.walker
               .method_5808(
                  this.start.field_1352 - this.axis.field_1352 * 4.0,
                  this.startPos.method_10264(),
                  this.start.field_1350 - this.axis.field_1350 * 4.0,
                  this.yaw,
                  0.0F
               );
            this.walker.method_18799(class_243.field_1353);
         }

         this.player.field_13987.method_14363(this.start.field_1352, this.startPos.method_10264(), this.start.field_1350, this.yaw, 0.0F);
         this.player.method_18799(class_243.field_1353);
      }

      say(this.player, this.name() + " — приготовься, отпусти клавиши");
   }

   private void tick() {
      this.ticks++;
      switch (this.phase) {
         case COUNTDOWN:
            this.countdown();
            break;
         case RUNUP:
            this.runup();
            break;
         case FLIGHT:
            this.fly();
      }
   }

   private void countdown() {
      if (this.ticks % 20 == 0 && this.ticks < 80) {
         say(this.player, String.valueOf((80 - this.ticks) / 20));
      }

      if (this.ticks >= 80) {
         this.phase = JumpTest.Phase.RUNUP;
         this.ticks = 0;
         this.last = this.subject().method_73189();
         if (!isWalker(JumpTest.Leg.values()[this.legIndex])) {
            ServerPlayNetworking.send(this.player, new HoldKeys(true, JumpTest.Leg.values()[this.legIndex] == JumpTest.Leg.SPRINT, false));
         }

         say(this.player, "РАЗБЕГ");
      }
   }

   private void runup() {
      JumpTest.Leg leg = JumpTest.Leg.values()[this.legIndex];
      class_243 now = this.subject().method_73189();
      if (isWalker(leg)) {
         double far = this.runup + 12.0;
         this.walker
            .method_5962()
            .method_6239(
               this.start.field_1352 + this.axis.field_1352 * far, this.startPos.method_10264(), this.start.field_1350 + this.axis.field_1350 * far, 1.0
            );
         this.walker.method_5728(leg == JumpTest.Leg.WALKER_RUN);
      }

      double along = (now.field_1352 - this.start.field_1352) * this.axis.field_1352 + (now.field_1350 - this.start.field_1350) * this.axis.field_1350;
      if (along >= this.runup) {
         this.launchAt = now;
         this.launchSpeed = this.speedOf(now);
         this.peak = now.field_1351;
         if (isWalker(leg)) {
            this.walker.method_5993().method_6233();
         } else {
            ServerPlayNetworking.send(this.player, new HoldKeys(true, leg == JumpTest.Leg.SPRINT, true));
         }

         this.phase = JumpTest.Phase.FLIGHT;
         this.ticks = 0;
         this.last = now;
      } else {
         this.last = now;
         if (this.ticks > 300) {
            say(this.player, "Разбег не дошёл до черты — обрываю");
            this.finish();
         }
      }
   }

   private void fly() {
      JumpTest.Leg leg = JumpTest.Leg.values()[this.legIndex];
      class_243 now = this.subject().method_73189();
      double speed = this.speedOf(now);
      if (isWalker(leg)) {
         double far = this.runup + 12.0;
         this.walker
            .method_5962()
            .method_6239(
               this.start.field_1352 + this.axis.field_1352 * far, this.startPos.method_10264(), this.start.field_1350 + this.axis.field_1350 * far, 1.0
            );
      } else if (this.ticks == 1) {
         ServerPlayNetworking.send(this.player, new HoldKeys(true, leg == JumpTest.Leg.SPRINT, false));
      }

      if (!this.airborne) {
         if (this.subject().method_24828()) {
            if (this.ticks > 300) {
               say(this.player, "Прыжок не сработал — обрываю");
               this.finish();
            }

            this.launchAt = now;
            this.launchSpeed = speed;
            this.peak = now.field_1351;
            this.last = now;
            return;
         }

         this.airborne = true;
         this.ticks = 1;
      }

      this.peak = Math.max(this.peak, now.field_1351);
      double gone = Math.sqrt(
         (now.field_1352 - this.launchAt.field_1352) * (now.field_1352 - this.launchAt.field_1352)
            + (now.field_1350 - this.launchAt.field_1350) * (now.field_1350 - this.launchAt.field_1350)
      );
      this.flight.add(new double[]{gone, speed, now.field_1351 - this.launchAt.field_1351});
      this.last = now;
      boolean landed = this.subject().method_24828();
      if (landed || this.ticks > 60) {
         this.report(gone, now.field_1351 - this.launchAt.field_1351);
         this.nextLeg();
      }
   }

   private double speedOf(class_243 now) {
      double dx = now.field_1352 - this.last.field_1352;
      double dz = now.field_1350 - this.last.field_1350;
      return Math.sqrt(dx * dx + dz * dz);
   }

   private void nextLeg() {
      this.release();
      if (this.legIndex + 1 >= JumpTest.Leg.values().length) {
         this.finish();
      } else {
         this.beginLeg(this.legIndex + 1);
      }
   }

   private void release() {
      ServerPlayNetworking.send(this.player, new HoldKeys(false, false, false));
   }

   private void report(double distance, double drop) {
      McFriend.LOGGER.info("--- {} ---", this.name());
      McFriend.LOGGER.info("тик | пролетел бл | скорость бл/тик | высота над отрывом");

      for (int i = 0; i < this.flight.size(); i++) {
         double[] f = this.flight.get(i);
         McFriend.LOGGER
            .info(
               "{} | {} | {} | {}",
               new Object[]{String.format("%2d", i + 1), String.format("%7.3f", f[0]), String.format("%.4f", f[1]), String.format("%+.3f", f[2])}
            );
      }

      int air = this.flight.size();
      double up = this.peak - this.launchAt.field_1351;
      McFriend.LOGGER.info("ИТОГ {}: скорость толчка {} бл/тик | в воздухе {} тиков", new Object[]{this.name(), String.format("%.4f", this.launchSpeed), air});
      McFriend.LOGGER
         .info(
            "улетел {} бл | поднялся на {} | сел на {} относительно отрыва",
            new Object[]{String.format("%.3f", distance), String.format("%.3f", up), String.format("%+.3f", drop)}
         );
      McFriend.LOGGER.info("скорость × тики = {} — сравни с настоящим {}", String.format("%.3f", this.launchSpeed * air), String.format("%.3f", distance));
      if (!this.flight.isEmpty()) {
         double first = this.flight.get(0)[1];
         double bonus = first - this.launchSpeed;
         McFriend.LOGGER
            .info(
               "ПИНОК: первый тик {} против наземных {} — надбавка {} {}",
               new Object[]{
                  String.format("%.4f", first),
                  String.format("%.4f", this.launchSpeed),
                  String.format("%+.4f", bonus),
                  bonus > 0.05 ? "← ЕСТЬ" : (bonus < -0.02 ? "← нет, наоборот просел" : "← нет")
               }
            );
         this.summary.add(String.format("   надбавка при отрыве: %+.4f", bonus));
      }

      this.summary.add(String.format("%s: толчок %.4f бл/тик, %d тиков, улетел %.3f бл, подъём %.3f", this.name(), this.launchSpeed, air, distance, up));
   }

   private void finish() {
      McFriend.LOGGER.info("=== ЗАМЕР ПРЫЖКА ЗАКОНЧЕН ===");

      for (String line : this.summary) {
         McFriend.LOGGER.info(line);
      }

      say(this.player, "Замер прыжка закончен — числа в логе");
      this.restoreWalker();
      this.release();
      active = null;
   }

   private void restoreWalker() {
      if (this.walker != null) {
         this.walker.method_5996(class_5134.field_23719).method_6192(0.27738461538461534);
         this.walker.applyDefaultSpeed();
      }
   }

   private String name() {
      return switch (JumpTest.Leg.values()[this.legIndex]) {
         case WALK -> "ИГРОК пешком";
         case SPRINT -> "ИГРОК бегом";
         case WALKER_WALK -> "ХОДОК пешком";
         case WALKER_RUN -> "ХОДОК бегом";
      };
   }

   private static void say(class_3222 player, String text) {
      player.method_7353(class_2561.method_43470("[прыжок] " + text), true);
   }

   private static enum Leg {
      WALK,
      SPRINT,
      WALKER_WALK,
      WALKER_RUN;
   }

   private static enum Phase {
      COUNTDOWN,
      RUNUP,
      FLIGHT;
   }
}
