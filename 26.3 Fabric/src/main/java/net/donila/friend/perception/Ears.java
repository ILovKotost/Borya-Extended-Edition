package net.donila.friend.perception;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.core.Holder.Reference;

public final class Ears implements net.minecraft.world.level.gameevent.GameEventListener {
   public static final int СЛЫШНО = 16;
   private static final int ПОМНИТ = 100;
   private static final int НЕ_БОЛЬШЕ = 32;
   private final net.minecraft.world.level.gameevent.PositionSource где;
   private final ArrayDeque<Ears.Звук> звуки = new ArrayDeque<>();
   private static final List<net.minecraft.core.Holder.Reference<net.minecraft.world.level.gameevent.GameEvent>> СЛУШАЕМ = List.of(
      net.minecraft.world.level.gameevent.GameEvent.EXPLODE,
      net.minecraft.world.level.gameevent.GameEvent.PRIME_FUSE,
      net.minecraft.world.level.gameevent.GameEvent.BLOCK_DESTROY,
      net.minecraft.world.level.gameevent.GameEvent.BLOCK_PLACE,
      net.minecraft.world.level.gameevent.GameEvent.CONTAINER_OPEN,
      net.minecraft.world.level.gameevent.GameEvent.BLOCK_OPEN,
      net.minecraft.world.level.gameevent.GameEvent.EAT
   );
   public static final int МОЛНИЮ_СЛЫШНО = 48;
   public static final int ВЗРЫВ_СЛЫШНО = 25;
   private final List<net.minecraft.world.entity.Entity> вотВот = new ArrayList<>();
   private final LinkedHashSet<Integer> молнии = new LinkedHashSet<>();

   public Ears(net.minecraft.world.entity.Entity who) {
      this.где = new net.minecraft.world.level.gameevent.EntityPositionSource(who, 1.0F);
   }

   public net.minecraft.world.level.gameevent.PositionSource getListenerSource() {
      return this.где;
   }

   public int getListenerRadius() {
      return 16;
   }

   private static boolean слушаем(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> что) {
      for (net.minecraft.core.Holder.Reference<net.minecraft.world.level.gameevent.GameEvent> какой : СЛУШАЕМ) {
         if (что.is(какой.key())) {
            return true;
         }
      }

      return false;
   }

   public void взрывы(net.minecraft.world.entity.Entity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         long var8 = мир.getGameTime();

         for (net.minecraft.world.entity.Entity был : this.вотВот) {
            if (был.getRemovalReason() == net.minecraft.world.entity.Entity.RemovalReason.DISCARDED) {
               net.minecraft.world.phys.Vec3 где = был.position();
               if (!this.есть(var8, з -> з.это(net.minecraft.world.level.gameevent.GameEvent.EXPLODE) && var8 - з.когда() <= 2L && з.где().distanceTo(где) < 4.0)) {
                  this.запомнить(new Ears.Звук(net.minecraft.world.level.gameevent.GameEvent.EXPLODE, где, был, var8));
               }
            }
         }

         this.вотВот.clear();
         this.вотВот.addAll(мир.getEntities(who, who.getBoundingBox().inflate(25.0), кто -> кто.distanceTo(who) <= 25.0F && рванёт(кто)));
      }
   }

   private static boolean рванёт(net.minecraft.world.entity.Entity кто) {
      if (!кто.isAlive()) {
         return false;
      } else if (кто instanceof net.minecraft.world.entity.item.PrimedTnt динамит) {
         return динамит.getFuse() <= 2;
      } else {
         return кто instanceof net.minecraft.world.entity.monster.Creeper крипер
            ? крипер.getSwelling(1.0F) >= 1.0F
            : кто instanceof net.minecraft.world.entity.vehicle.minecart.MinecartTNT вагонетка && вагонетка.isPrimed() && вагонетка.getFuse() <= 2;
      }
   }

   public void небо(net.minecraft.world.entity.Entity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         for (net.minecraft.world.entity.LightningBolt удар : мир.getEntitiesOfClass(
            net.minecraft.world.entity.LightningBolt.class, who.getBoundingBox().inflate(48.0), ударx -> ударx.isAlive() && ударx.distanceTo(who) <= 48.0F
         )) {
            if (this.молнии.add(удар.getId())) {
               while (this.молнии.size() > 16) {
                  Iterator<Integer> и = this.молнии.iterator();
                  и.next();
                  и.remove();
               }

               this.запомнить(new Ears.Звук(net.minecraft.world.level.gameevent.GameEvent.LIGHTNING_STRIKE, удар.position(), удар, мир.getGameTime()));
            }
         }
      }
   }

   public boolean handleGameEvent(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> что, net.minecraft.world.level.gameevent.GameEvent.Context откуда, net.minecraft.world.phys.Vec3 где) {
      if (!слушаем(что)) {
         return false;
      } else {
         this.запомнить(new Ears.Звук(что, где, откуда.sourceEntity(), мир.getGameTime()));
         return true;
      }
   }

   private void запомнить(Ears.Звук з) {
      this.забыть(з.когда());
      this.звуки.addLast(з);

      while (this.звуки.size() > 32) {
         this.звуки.removeFirst();
      }
   }

   public boolean есть(long сейчас, Predicate<Ears.Звук> какой) {
      this.забыть(сейчас);

      for (Ears.Звук з : this.звуки) {
         if (какой.test(з)) {
            return true;
         }
      }

      return false;
   }

   public Ears.Звук найти(long сейчас, Predicate<Ears.Звук> какой) {
      this.забыть(сейчас);

      for (Ears.Звук з : this.звуки) {
         if (какой.test(з)) {
            return з;
         }
      }

      return null;
   }

   public Ears.Звук взять(long сейчас, Predicate<Ears.Звук> какой) {
      this.забыть(сейчас);
      Iterator<Ears.Звук> и = this.звуки.iterator();

      while (и.hasNext()) {
         Ears.Звук з = и.next();
         if (какой.test(з)) {
            и.remove();
            return з;
         }
      }

      return null;
   }

   private void забыть(long сейчас) {
      while (!this.звуки.isEmpty() && сейчас - this.звуки.peekFirst().когда() > 100L) {
         this.звуки.removeFirst();
      }
   }

   public static String словами(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> что) {
      return что.unwrapKey().<net.minecraft.resources.Identifier>map(net.minecraft.resources.ResourceKey::identifier).map(Object::toString).orElse("?");
   }

   public record Звук(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> что, net.minecraft.world.phys.Vec3 где, net.minecraft.world.entity.Entity кто, long когда) {
      public boolean это(net.minecraft.core.Holder.Reference<net.minecraft.world.level.gameevent.GameEvent> какой) {
         return this.что.is(какой.key());
      }
   }
}
