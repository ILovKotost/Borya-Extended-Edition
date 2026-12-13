package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

public final class Gaze {
   public static final float HEAD_SLACK = 10.0F;
   static final float BODY_STEP = 9.0F;
   public static boolean ТЕЛО_У_НОГ = true;
   static final double ТА_ЖЕ_ТОЧКА = 1.0E-4;

   private Gaze() {
   }

   public static double вбокДо(net.minecraft.world.entity.Mob who, net.minecraft.world.phys.Vec3 point) {
      double dx = point.x - who.getX();
      double dz = point.z - who.getZ();
      if (dx * dx + dz * dz < 1.0E-6) {
         return 0.0;
      } else {
         float надо = (float)(net.minecraft.util.Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
         return Math.abs(net.minecraft.util.Mth.wrapDegrees(надо - who.getYHeadRot()));
      }
   }

   public static void глазами(BoryaEntity who, net.minecraft.world.phys.Vec3 point) {
      net.minecraft.world.phys.Vec3 было = who.eyes().точка();
      if (было == null || было.distanceToSqr(point) > 1.0E-4) {
         who.eyes().смотреть(point, false);
      }
   }

   public static net.minecraft.world.phys.Vec3 вПределахЗрачков(BoryaEntity who, net.minecraft.world.phys.Vec3 point) {
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      double dx = point.x - глаза.x;
      double dz = point.z - глаза.z;
      double даль = Math.hypot(dx, dz);
      if (даль < 0.001) {
         return point;
      } else {
         float надо = (float)(net.minecraft.util.Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
         float мимо = net.minecraft.util.Mth.wrapDegrees(надо - who.getYHeadRot());
         float ход = who.eyes().ходЗрачков() * 0.9F;
         if (Math.abs(мимо) <= ход) {
            return point;
         } else {
            double поворот = Math.toRadians(who.getYHeadRot() + Math.copySign(ход, мимо));
            return new net.minecraft.world.phys.Vec3(глаза.x - Math.sin(поворот) * даль, point.y, глаза.z + Math.cos(поворот) * даль);
         }
      }
   }

   public static void глазами(BoryaEntity who, net.minecraft.world.entity.Entity кто) {
      if (who.eyes().кто() != кто) {
         who.eyes().смотреть(кто);
      }
   }

   public static void отпустить(BoryaEntity who, Object куда) {
      if (куда != null) {
         net.minecraft.world.phys.Vec3 глаза = who.eyes().точка();
         boolean наш = куда instanceof net.minecraft.world.entity.Entity кто
            ? who.eyes().кто() == кто
            : куда instanceof net.minecraft.world.phys.Vec3 точка && глаза != null && глаза.distanceToSqr(точка) <= 1.0E-4;
         if (наш) {
            who.eyes().отпустить();
         }
      }
   }

   public static void at(net.minecraft.world.entity.Mob who, net.minecraft.world.phys.Vec3 point) {
      if (!who.hasPose(net.minecraft.world.entity.Pose.SLEEPING)) {
         who.getLookControl().setLookAt(point.x, point.y, point.z);
         double dx = point.x - who.getX();
         double dz = point.z - who.getZ();
         if (!(dx * dx + dz * dz < 1.0E-4)) {
            float want = (float)(net.minecraft.util.Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float off = net.minecraft.util.Mth.wrapDegrees(want - who.yBodyRot);
            float reach = who.getMaxHeadYRot() - 10.0F;
            if (!(Math.abs(off) <= reach)) {
               if (!(ТЕЛО_У_НОГ && who instanceof WalkerEntity ходок) || !ходок.ногиВедутТело()) {
                  if (!(who instanceof BoryaEntity боря && боря.бежитОтЗлого())) {
                     float turn = net.minecraft.util.Mth.clamp(off - Math.copySign(reach, off), -9.0F, 9.0F);
                     float yaw = who.yBodyRot + turn;
                     who.setYBodyRot(yaw);
                     who.setYRot(yaw);
                  }
               }
            }
         }
      }
   }
}
