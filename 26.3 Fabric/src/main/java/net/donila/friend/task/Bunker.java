package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Terrain;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction.Plane;

final class Bunker {
   static final int СТАВИТЬ = 4;
   static final int СТАВИТЬ_ВПЛОТНУЮ = 2;
   static final double ВПЛОТНУЮ = 3.0;
   static final int ЖДЁТ_КЛЕТКУ = 20;
   static final int ОТТОЛКНУТЬ_РАЗ = 2;
   static final int ОТТОЛКНУТЬ_КАЖДЫЕ = 12;
   static final double НА_МЕСТЕ = 0.8;
   final net.minecraft.core.BlockPos низ;
   private final List<net.minecraft.core.BlockPos> надо = new ArrayList<>();
   final List<net.minecraft.core.BlockPos> поставлено = new ArrayList<>();
   private final List<net.minecraft.core.Direction> стороны = new ArrayList<>();
   private int верх;
   private long ставитьВ;
   private int ждал;
   private int неНаЗемле;
   int толкнул;
   private long толкнутьВ;

   private Bunker(net.minecraft.core.BlockPos низ) {
      this.низ = низ.immutable();
   }

   static Bunker вокруг(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.Mob от) {
      if (!who.isInWater() && !who.isInLava()) {
         net.minecraft.core.BlockPos низ = who.blockPosition();

         for (int i = 0; i < 3 && пусто(мир, низ.below()); i++) {
            низ = низ.below();
         }

         if (!пусто(мир, низ.below()) && (низ.equals(who.blockPosition()) || мир.getFluidState(низ).isEmpty())) {
            Bunker коробка = new Bunker(низ);
            return коробка.расчёт(who, мир, от) && !коробка.надо.isEmpty() && Burrow.блоков(who) >= коробка.надо.size() ? коробка : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean пусто(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      return мир.getBlockState(где).getCollisionShape(мир, где).isEmpty();
   }

   private boolean расчёт(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.Mob от) {
      this.надо.clear();
      this.стороны.clear();
      double ноги = who.onGround() && this.низ.equals(who.blockPosition()) ? who.getY() : Terrain.footHeight(мир, this.низ);
      this.верх = net.minecraft.util.Mth.floor(ноги + who.getBbHeight() - 0.001);
      this.стороны.addAll(net.minecraft.core.Direction.Plane.HORIZONTAL.stream().toList());
      if (от != null) {
         double dx = от.getX() - (this.низ.getX() + 0.5);
         double dz = от.getZ() - (this.низ.getZ() + 0.5);
         this.стороны.sort(Comparator.comparingDouble(к -> -(к.getStepX() * dx + к.getStepZ() * dz)));
      }

      for (net.minecraft.core.Direction сторона : this.стороны) {
         net.minecraft.core.BlockPos рядом = this.низ.relative(сторона);

         for (int y = this.низ.getY(); y <= this.верх; y++) {
            if (!this.учесть(мир, new net.minecraft.core.BlockPos(рядом.getX(), y, рядом.getZ()))) {
               return false;
            }
         }
      }

      return this.учесть(мир, new net.minecraft.core.BlockPos(this.низ.getX(), this.верх + 1, this.низ.getZ()));
   }

   private boolean учесть(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
      if (s.isCollisionShapeFullBlock(мир, где)) {
         return true;
      } else if (!s.isAir() && !s.canBeReplaced()) {
         return false;
      } else {
         this.надо.add(где);
         return true;
      }
   }

   boolean ждёт() {
      return this.ждал > 0;
   }

   boolean готов() {
      return this.надо.isEmpty();
   }

   boolean наМесте(BoryaEntity who) {
      double dx = who.getX() - (this.низ.getX() + 0.5);
      double dz = who.getZ() - (this.низ.getZ() + 0.5);
      double dy = who.getY() - this.низ.getY();
      return dx * dx + dz * dz <= 0.6400000000000001 && dy >= -1.5 && dy <= 3.5;
   }

   void держать(BoryaEntity who) {
      net.minecraft.world.phys.Vec3 v = who.getDeltaMovement();
      who.setDeltaMovement(0.0, v.y, 0.0);
      who.snapTo(this.низ.getX() + 0.5, who.getY(), this.низ.getZ() + 0.5, who.getYRot(), who.getXRot());
   }

   boolean строить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      long сейчас = мир.getGameTime();
      this.держать(who);
      if (сейчас < this.ставитьВ) {
         return true;
      } else {
         this.надо.removeIf(гдеx -> мир.getBlockState(гдеx).isCollisionShapeFullBlock(мир, гдеx));
         if (this.надо.isEmpty()) {
            return true;
         } else {
            net.minecraft.world.entity.Mob злой = who.враги().нацелился(who);
            net.minecraft.core.BlockPos куда = null;
            double ближе = Double.MAX_VALUE;

            for (net.minecraft.core.BlockPos где : this.надо) {
               if (!занята(who, мир, где)) {
                  boolean крыша = где.getX() == this.низ.getX() && где.getZ() == this.низ.getZ();
                  double даль = злой != null && !крыша ? злой.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(где)) : 8.988465674311579E307;
                  if (куда == null || даль < ближе) {
                     куда = где;
                     ближе = даль;
                  }
               }
            }

            if (куда == null) {
               this.оттолкнуть(who, мир, сейчас);
               return ++this.ждал < 20;
            } else if (!who.onGround()
               && куда.getX() == this.низ.getX()
               && куда.getZ() == this.низ.getZ()
               && this.неНаЗемле++ < 20) {
               return true;
            } else {
               this.ждал = 0;
               if (!Burrow.поставить(who, мир, куда)) {
                  return false;
               } else {
                  this.надо.remove(куда);
                  this.поставлено.add(куда);
                  this.ставитьВ = сейчас + (who.враги().рядом(who, 3.0) ? 2 : 4);
                  return true;
               }
            }
         }
      }
   }

   private void оттолкнуть(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, long сейчас) {
      if (this.толкнул < 2 && сейчас >= this.толкнутьВ) {
         for (net.minecraft.core.BlockPos где : this.надо) {
            Iterator var7 = мир.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(где), кто -> кто.isAlive() && Enemies.злой(кто)).iterator();
            if (var7.hasNext()) {
               net.minecraft.world.entity.Mob злой = (net.minecraft.world.entity.Mob)var7.next();
               this.толкнул++;
               this.толкнутьВ = сейчас + 12L;
               оттолкнуть(who, злой);
               return;
            }
         }
      }
   }

   static void оттолкнуть(BoryaEntity who, net.minecraft.world.entity.Mob злой) {
      who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
      who.playSound(net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.0F);
      Gaze.глазами(who, злой);
      злой.hurtOrSimulate(who.damageSources().mobAttack(who), 2.0F);
      McFriend.LOGGER.info("Боря: {} мешает спрятаться — ударил, чтобы отлетел", злой.getType().getDescription().getString());
   }

   private static boolean занята(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      return !мир.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(где), кто -> кто.isAlive() && !кто.isSpectator()).isEmpty();
   }

   List<net.minecraft.core.BlockPos> чтоЛомать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      List<net.minecraft.core.BlockPos> выход = new ArrayList<>();

      for (int i = this.стороны.size() - 1; i >= 0 && выход.isEmpty(); i--) {
         net.minecraft.core.BlockPos рядом = this.низ.relative(this.стороны.get(i));
         List<net.minecraft.core.BlockPos> сторона = new ArrayList<>();

         for (int y = this.верх; y >= this.низ.getY(); y--) {
            сторона.add(new net.minecraft.core.BlockPos(рядом.getX(), y, рядом.getZ()));
         }

         if (this.поставлено.containsAll(сторона)) {
            выход.addAll(сторона);
         }
      }

      List<net.minecraft.core.BlockPos> что = new ArrayList<>(выход);

      for (net.minecraft.core.BlockPos где : this.поставлено) {
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
         if (!что.contains(где) && Breaking.ticks(мир, где, s, Burrow.лучшийДля(who, s)) <= 60.0) {
            что.add(где);
         }
      }

      return (List<net.minecraft.core.BlockPos>)(что.isEmpty() ? new ArrayList<>(this.поставлено) : что);
   }
}
