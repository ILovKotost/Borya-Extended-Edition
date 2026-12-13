package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.server.level.ServerLevel;

final class ПойдёмПокажу implements Task {
   private net.minecraft.world.entity.player.Player игрок;
   private net.minecraft.core.BlockPos место;
   private net.minecraft.core.BlockPos прошлое;
   private net.minecraft.world.phys.Vec3 откудаИгрок;
   private int маршрут = -1;
   private long скоро;
   private long срок;
   private long доСледующегоШага;
   private boolean ведёт;
   private boolean готово;

   public String name() { return "зовёт посмотреть"; }
   public int rank() { return 1; }

   public boolean claims(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир) || боря.tickCount < 200
          || боря.tickCount % 20 != 0 || мир.getGameTime() < скоро
          || !боря.уДома() || боря.switched("ходить за мной") || боря.свояШахта().вПоходе()
          || боря.цельХода() != null || боря.isSleeping() || боря.вОбмороке()
          || боря.bubble().говорит() || Tiredness.устал(боря)
          || мир.isRaining() || !Surface.outside(мир, боря.blockPosition())) return false;
      скоро = мир.getGameTime() + 600L;
      игрок = мир.getNearestPlayer(боря.getX(), боря.getY(), боря.getZ(), 6.0,
         кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive() && боря.hasLineOfSight(кто));
      if (игрок == null || боря.getRandom().nextInt(3) != 0) return false;
      место = выбрать(боря, мир);
      return место != null;
   }

   private net.minecraft.core.BlockPos выбрать(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.core.BlockPos тут = боря.blockPosition();
      net.minecraft.core.BlockPos лучшее = null;
      int лучшийБалл = 0;
      for (int i = 0; i < 24; i++) {
         int x = боря.getRandom().nextInt(45) - 22;
         int z = боря.getRandom().nextInt(45) - 22;
         int квадрат = x * x + z * z;
         if (квадрат < 100 || квадрат > 484) continue;
         net.minecraft.core.BlockPos где = тут.offset(x, 0, z);
         if (!мир.isLoaded(где)) continue;
         где = где.offset(0, мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, где.getX(), где.getZ()) - где.getY(), 0);
         if (!годится(боря, мир, где) || Math.abs(где.getY() - тут.getY()) > 6
             || прошлое != null && где.closerThan(прошлое, 7)) continue;
         int балл = Math.max(0, где.getY() - тут.getY() - 1);
         for (int dx = -5; dx <= 5; dx += 5) {
            for (int dz = -5; dz <= 5; dz += 5) {
               if (dx == 0 && dz == 0) continue;
               net.minecraft.core.BlockPos рядом = где.offset(dx, 0, dz);
               if (!мир.isLoaded(рядом)) continue;
               int верх = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, рядом.getX(), рядом.getZ());
               if (верх <= где.getY() - 3) балл++;
               if (Terrain.wet(мир, new net.minecraft.core.BlockPos(рядом.getX(), верх - 1, рядом.getZ()))) балл += 2;
            }
         }
         if (балл > лучшийБалл) {
            лучшийБалл = балл;
            лучшее = где;
         }
      }
      return лучшее;
   }

   static boolean годится(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      return мир.isLoaded(где) && Surface.outside(мир, где) && Terrain.standable(мир, где, боря.getBbHeight())
         && мир.getFluidState(где).isEmpty() && мир.getFluidState(где.below()).isEmpty()
         && !боря.свояШахта().опасноБлиже(где, 4);
   }

   static boolean пошёлСледом(net.minecraft.world.phys.Vec3 начало, net.minecraft.world.phys.Vec3 сейчас, net.minecraft.world.phys.Vec3 цель) {
      return сейчас.distanceToSqr(начало) >= 2.25 && сейчас.distanceTo(цель) + 1.25 <= начало.distanceTo(цель);
   }

   public void begin(BoryaEntity боря) {
      long сейчас = боря.level().getGameTime();
      скоро = сейчас + 4800L;
      срок = сейчас + 100L;
      доСледующегоШага = сейчас + 18L;
      готово = false;
      ведёт = false;
      маршрут = -1;
      откудаИгрок = игрок.position();
      Gaze.глазами(боря, игрок);
      боря.bubble().сказать("Пойдём, кое-что покажу. Тут недалеко.");
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир)
          || игрок == null || !игрок.isAlive() || игрок.level() != мир
          || мир.getGameTime() >= срок || боря.distanceTo(игрок) > 14
          || !годится(боря, мир, место)) {
         готово = true;
         return;
      }
      long сейчас = мир.getGameTime();
      if (!ведёт) {
         if (сейчас >= доСледующегоШага && маршрут == -1) {
            var впереди = net.minecraft.world.phys.Vec3.atCenterOf(место).subtract(боря.position()).normalize();
            var точка = боря.position().add(впереди.scale(3.0));
            var шаг = net.minecraft.core.BlockPos.containing(точка);
            if (годится(боря, мир, шаг)) идти(боря, шаг);
            else маршрут = -2;
         }
         Gaze.глазами(боря, игрок);
         if (пошёлСледом(откудаИгрок, игрок.position(), net.minecraft.world.phys.Vec3.atCenterOf(место))) {
            ведёт = true;
            срок = сейчас + 500L;
            доСледующегоШага = сейчас;
            остановить(боря);
         }
         return;
      }
      if (место.distToCenterSqr(боря.position()) <= 4.0) {
         остановить(боря);
         if (боря.distanceTo(игрок) <= 5) {
            прошлое = место;
            боря.bubble().сказать("Вот. Отсюда хорошо видно, правда?");
            готово = true;
         } else {
            Gaze.глазами(боря, игрок);
         }
         return;
      }
      if (боря.distanceTo(игрок) > 6.0) {
         остановить(боря);
         Gaze.глазами(боря, игрок);
         return;
      }
      Gaze.отпустить(боря, игрок);
      if (боря.цельХода() == null && сейчас >= доСледующегоШага) {
         доСледующегоШага = сейчас + 40L;
         if (!идти(боря, место)) готово = true;
      }
   }

   private boolean идти(BoryaEntity боря, net.minecraft.core.BlockPos куда) {
      боря.пешком(true);
      if (!боря.sendTo(куда)) return false;
      маршрут = боря.trip();
      return true;
   }

   private void остановить(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      маршрут = -1;
   }

   public boolean done(BoryaEntity боря) { return готово; }

   public void end(BoryaEntity боря) {
      остановить(боря);
      боря.пешком(false);
      Gaze.отпустить(боря, игрок);
      игрок = null;
      место = null;
      откудаИгрок = null;
   }
}
