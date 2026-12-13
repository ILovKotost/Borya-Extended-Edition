package net.donila.friend.task;

import java.util.Optional;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.NeutralMob;

public final class Threat {
   private static final double ТАРАН = 2.0;

   private Threat() {
   }

   public static boolean угроза(net.minecraft.world.entity.Entity кто) {
      if (!(кто instanceof net.minecraft.world.entity.Mob моб && моб.isAlive())) {
         return false;
      } else if (наНас(цель(моб))) {
         return true;
      } else {
         if (моб instanceof net.minecraft.world.entity.NeutralMob нейтральный && нейтральный.isAngry()
            && моб.level() instanceof net.minecraft.server.level.ServerLevel мир) {
            if (нейтральный.isAngryAtAllPlayers(мир)) {
               return true;
            }

            var на = нейтральный.getPersistentAngerTarget();
            if (на != null && наНас(мир.getEntity(на.getUUID()))) {
               return true;
            }
         }

         Optional<net.minecraft.world.phys.Vec3> куда = память(моб.getBrain(), net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_TARGET);
         return куда.isPresent() && !моб.level().getEntities(моб, new net.minecraft.world.phys.AABB(куда.get(), куда.get()).inflate(2.0), Threat::наНас).isEmpty();
      }
   }

   public static boolean занят(net.minecraft.world.entity.Mob кто) {
      return цель(кто) != null || память(кто.getBrain(), net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_TARGET).isPresent();
   }

   public static net.minecraft.world.entity.LivingEntity наКого(net.minecraft.world.entity.Mob кто) {
      return цель(кто);
   }

   private static net.minecraft.world.entity.LivingEntity цель(net.minecraft.world.entity.Mob кто) {
      net.minecraft.world.entity.LivingEntity цель = кто.getTarget();
      return цель != null && цель.isAlive() ? цель : память(кто.getBrain(), net.minecraft.world.entity.ai.memory.MemoryModuleType.ATTACK_TARGET).filter(net.minecraft.world.entity.LivingEntity::isAlive).orElse(null);
   }

   private static <U> Optional<U> память(net.minecraft.world.entity.ai.Brain<?> мозг, net.minecraft.world.entity.ai.memory.MemoryModuleType<U> какая) {
      return мозг.hasMemoryValue(какая) ? мозг.getMemory(какая) : Optional.empty();
   }

   private static boolean наНас(net.minecraft.world.entity.Entity кто) {
      return кто instanceof net.minecraft.world.entity.player.Player || кто instanceof BoryaEntity;
   }
}
