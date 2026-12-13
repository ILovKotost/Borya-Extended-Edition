package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

final class БезДома implements Task {
   private class_2338 цель;
   private long снова;
   private int маршрут = -1;

   public String name() { return "осматривает окрестности"; }
   public int rank() { return 0; }

   public boolean claims(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир) || мир.method_75260() < снова
         || боря.дом().дом() != null || боря.switched("ходить за мной") || боря.method_6113()
         || боря.вОбмороке() || боря.method_5854() != null || !боря.method_24828()) return false;

      снова = мир.method_75260() + 100 + боря.method_59922().method_43048(100);
      var откуда = боря.method_24515();
      for (int i = 0; i < 12; i++) {
         int x = боря.method_59922().method_43048(17) - 8;
         int z = боря.method_59922().method_43048(17) - 8;
         if (x * x + z * z < 9) continue;
         var клетка = откуда.method_10069(x, 0, z);
         if (мир.method_8477(клетка) && Terrain.standable(мир, клетка, боря.method_17682())) {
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
         || боря.дом().дом() != null || боря.method_73183().method_75260() >= снова;
   }

   public void end(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      маршрут = -1;
      цель = null;
   }
}
