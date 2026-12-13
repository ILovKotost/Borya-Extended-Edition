package net.donila.friend.task;

import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
public final class Лодка implements Task {
   private static final Map<BoryaEntity, Рейс> ЗАКАЗЫ = new WeakHashMap<>();
   private net.minecraft.world.entity.vehicle.boat.AbstractBoat лодка;
   private net.minecraft.world.entity.player.Player игрок;
   private net.minecraft.core.BlockPos берег;
   private long до;
   private boolean готово;
   private boolean вёл;
   private int маршрут = -1;

   public static boolean вРейсе(BoryaEntity боря) {
      return ЗАКАЗЫ.containsKey(боря) || боря.tasks().current() instanceof Лодка поездка && поездка.игрок == null;
   }

   public static void отменить(BoryaEntity боря) {
      ЗАКАЗЫ.remove(боря);
      if (боря.tasks().current() instanceof Лодка поездка && поездка.игрок == null) поездка.готово = true;
   }

   public static boolean заказать(BoryaEntity боря, net.minecraft.server.level.ServerPlayer кто) {
      if (!(кто.pick(24, 1, false) instanceof net.minecraft.world.phys.BlockHitResult hit)
          || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return false;
      var мир = кто.level();
      var цель = hit.getBlockPos().above();
      if (!мир.isLoaded(цель) || !Terrain.standable(мир, цель, боря.getBbHeight())
          || Terrain.wet(мир, цель) || Terrain.burning(мир, цель)) return false;
      for (net.minecraft.world.entity.vehicle.boat.AbstractBoat судно : мир.getEntitiesOfClass(net.minecraft.world.entity.vehicle.boat.AbstractBoat.class, боря.getBoundingBox().inflate(4))) {
         if (судно instanceof net.minecraft.world.entity.vehicle.boat.ChestBoat || !судно.isAlive() || !судно.getPassengers().isEmpty()) continue;
         if (путьПоВоде(мир, судно, цель)) {
            ЗАКАЗЫ.put(боря, new Рейс(судно, цель, мир.getGameTime() + 200));
            return true;
         }
      }
      return false;
   }

   static boolean путьПоВоде(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.vehicle.boat.AbstractBoat судно, net.minecraft.core.BlockPos берег) {
      var от = судно.position();
      var к = net.minecraft.world.phys.Vec3.atCenterOf(берег);
      double x = к.x - от.x;
      double z = к.z - от.z;
      double даль = Math.hypot(x, z);
      if (даль < 3 || даль > 28 || Math.abs(к.y - от.y) > 2.5) return false;
      for (double шаг = 0; шаг < даль - 1.5; шаг += 0.5) {
         var точка = net.minecraft.core.BlockPos.containing(от.x + x * шаг / даль, от.y, от.z + z * шаг / даль);
         if (!мир.isLoaded(точка) || !вода(мир, точка)) return false;
      }
      return true;
   }

   private static boolean вода(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos точка) {
      return (Terrain.wet(мир, точка) || Terrain.wet(мир, точка.below()))
         && мир.getBlockState(точка.above()).isAir();
   }

   public String name() { return "едет на лодке"; }
   public int rank() { return 15; }

   public boolean claims(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир) || боря.свояШахта().вПоходе()
          || боря.isSleeping() || боря.вОбмороке() || боря.getVehicle() != null) return false;
      Рейс рейс = ЗАКАЗЫ.get(боря);
      if (рейс != null) {
         if (рейс.до < мир.getGameTime() || !рейс.лодка.isAlive()
             || рейс.лодка.level() != мир || !рейс.лодка.getPassengers().isEmpty()) {
            ЗАКАЗЫ.remove(боря);
         } else {
            игрок = null;
            лодка = рейс.лодка;
            берег = рейс.берег;
            return true;
         }
      }
      // Auto-board the companion's leader as soon as they enter a nearby two-seat boat.
      // Do not require the general follow toggle: entering a boat is itself a clear
      // request to travel together. Prefer the explicitly selected leader, then owner.
      java.util.UUID ведущий = боря.ктоВедёт();
      if (ведущий == null) ведущий = боря.companionOwner();
      final java.util.UUID цель = ведущий;
      игрок = мир.getNearestPlayer(боря.getX(), боря.getY(), боря.getZ(), 24.0,
         кто -> кто.isAlive() && (цель == null || цель.equals(кто.getUUID()))
            && кто.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat судно
            && !(судно instanceof net.minecraft.world.entity.vehicle.boat.ChestBoat) && судно.getPassengers().size() == 1
            && судно.getPassengers().contains(кто));
      if (игрок == null) return false;
      лодка = (net.minecraft.world.entity.vehicle.boat.AbstractBoat)игрок.getVehicle();
      берег = null;
      return true;
   }

   public void begin(BoryaEntity боря) {
      ЗАКАЗЫ.remove(боря);
      готово = false;
      вёл = false;
      маршрут = -1;
      // Give Borya enough time to walk around the shore and reach the boat.
      до = боря.level().getGameTime() + 400;
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир) || !лодка.isAlive()
          || лодка.level() != мир || игрок != null && (!игрок.isAlive() || игрок.getVehicle() != лодка)) {
         готово = true;
         return;
      }
      if (боря.getVehicle() != лодка) {
         if (вёл || мир.getGameTime() >= до || лодка.getPassengers().size() >= (игрок == null ? 1 : 2)) {
            готово = true;
         } else if (боря.distanceTo(лодка) <= 4.0) {
            if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
            маршрут = -1;
            if (боря.startRiding(лодка)) {
               вёл = true;
               до = мир.getGameTime() + 340;
            }
         } else if (боря.tickCount % 12 == 0) {
            net.minecraft.core.BlockPos подход = точкаПосадки(мир, боря);
            boolean пошёл = подход != null && боря.sendTo(подход);
            if (!пошёл) пошёл = боря.sendTo(лодка.blockPosition());
            if (пошёл) маршрут = боря.trip();
         }
         return;
      }
      if (игрок != null) return;
      if (лодка.getPassengers().size() != 1 || мир.getGameTime() >= до
          || !мир.isLoaded(берег) || !Terrain.standable(мир, берег, боря.getBbHeight())) {
         готово = true;
         return;
      }
      var delta = net.minecraft.world.phys.Vec3.atCenterOf(берег).subtract(лодка.position());
      double даль = Math.hypot(delta.x, delta.z);
      if (даль <= 1.65) {
         готово = true;
         return;
      }
      var шаг = net.minecraft.core.BlockPos.containing(лодка.getX() + delta.x / даль * 0.6,
          лодка.getY(), лодка.getZ() + delta.z / даль * 0.6);
      if (!мир.isLoaded(шаг) || !вода(мир, шаг)) {
         готово = true;
         return;
      }
      лодка.setYRot((float)Math.toDegrees(Math.atan2(-delta.x, delta.z)));
      лодка.setPaddleState(true, true);
      лодка.setDeltaMovement(new net.minecraft.world.phys.Vec3(delta.x / даль * 0.22, лодка.getDeltaMovement().y, delta.z / даль * 0.22));
   }

   private net.minecraft.core.BlockPos точкаПосадки(net.minecraft.server.level.ServerLevel мир, BoryaEntity боря) {
      net.minecraft.core.BlockPos центр = лодка.blockPosition();
      net.minecraft.core.BlockPos лучший = null;
      double лучшийБалл = Double.MAX_VALUE;
      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            for (int dy = -1; dy <= 1; dy++) {
               net.minecraft.core.BlockPos клетка = new net.minecraft.core.BlockPos(центр.getX() + dx,
                  центр.getY() + dy, центр.getZ() + dz);
               if (!мир.isLoaded(клетка) || !Terrain.standable(мир, клетка, боря.getBbHeight())
                   || Terrain.wet(мир, клетка) || Terrain.burning(мир, клетка)) continue;
               double bx = клетка.getX() + 0.5 - лодка.getX();
               double bz = клетка.getZ() + 0.5 - лодка.getZ();
               double доЛодки = Math.hypot(bx, bz);
               if (доЛодки > 4.0) continue;
               double отБори = боря.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(клетка));
               double балл = доЛодки + отБори * 0.04;
               if (балл < лучшийБалл) {
                  лучшийБалл = балл;
                  лучший = клетка;
               }
            }
         }
      }
      return лучший;
   }

   public boolean done(BoryaEntity боря) { return готово; }

   public void end(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      if (лодка != null && боря.getVehicle() == лодка) {
         if (игрок == null && лодка.getPassengers().size() == 1) лодка.setPaddleState(false, false);
         боря.stopRiding();
      }
      лодка = null;
      игрок = null;
      берег = null;
      маршрут = -1;
   }

   private record Рейс(net.minecraft.world.entity.vehicle.boat.AbstractBoat лодка, net.minecraft.core.BlockPos берег, long до) {}
}
