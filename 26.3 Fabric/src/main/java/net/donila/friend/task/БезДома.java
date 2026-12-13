package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

final class БезДома implements Task {
   private net.minecraft.core.BlockPos цель;
   private long снова;
   private int маршрут = -1;

   public String name() { return "осматривает окрестности"; }
   public int rank() { return 0; }

   public boolean claims(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир) || мир.getGameTime() < снова
         || боря.дом().дом() != null || боря.switched("ходить за мной") || боря.isSleeping()
         || боря.вОбмороке() || боря.getVehicle() != null || !боря.onGround()) return false;

      снова = мир.getGameTime() + 100 + боря.getRandom().nextInt(100);
      var откуда = боря.blockPosition();
      for (int i = 0; i < 12; i++) {
         int x = боря.getRandom().nextInt(17) - 8;
         int z = боря.getRandom().nextInt(17) - 8;
         if (x * x + z * z < 9) continue;
         var клетка = откуда.offset(x, 0, z);
         if (мир.isLoaded(клетка) && Terrain.standable(мир, клетка, боря.getBbHeight())) {
            цель = клетка;
            return true;
         }
      }
      return false;
   }

   public void begin(BoryaEntity боря) {
      маршрут = боря.sendTo(цель) ? боря.trip() : -1;
   }

   public void tick(BoryaEntity боря) {}

   public boolean done(BoryaEntity боря) {
      return маршрут < 0 || боря.trip() != маршрут || боря.цельХода() == null
         || боря.дом().дом() != null || боря.level().getGameTime() >= снова;
   }

   public void end(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      маршрут = -1;
      цель = null;
   }
}
