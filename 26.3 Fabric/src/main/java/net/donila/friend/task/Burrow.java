package net.donila.friend.task;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Zones;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Moves;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.gameevent.GameEvent.Context;

public final class Burrow {
   static final double ДОМ_БЛИЖЕ = 16.0;
   static final int СТЕНА_БЛИЖЕ = 4;
   static final int ВНИЗ_БЛИЖЕ = 2;
   static final double КОПАТЬ_ДОЛЬШЕ = 60.0;
   static final int ИДТИ_ДОЛЬШЕ = 400;
   static final int СТАВИТЬ = 5;
   static final int ВЗМАХ = 6;
   final Burrow.Вид вид;
   final net.minecraft.core.BlockPos стоять;
   final List<net.minecraft.core.BlockPos> копать;
   final net.minecraft.core.BlockPos лечь;
   final net.minecraft.core.Direction вдоль;
   final List<net.minecraft.core.BlockPos> закрыть;
   final List<net.minecraft.core.BlockPos> открыть;
   Burrow.Шаг шаг = Burrow.Шаг.ИДЁТ;
   private int trip = -1;
   private int шёл;
   private int номер;
   private int пауза;
   static final double ЗЛОЙ_РЯДОМ = 5.0;
   private int толкнул;
   private long толкнутьВ;
   boolean лёг;
   private static final double ДОМ_НЕ_КОПАТЬ = 48.0;
   private static final Map<Object, Burrow.Ход> ХОДЫ = new WeakHashMap<>();

   private Burrow(
      Burrow.Вид вид, net.minecraft.core.BlockPos стоять, List<net.minecraft.core.BlockPos> копать, net.minecraft.core.BlockPos лечь, net.minecraft.core.Direction вдоль, List<net.minecraft.core.BlockPos> закрыть, List<net.minecraft.core.BlockPos> открыть
   ) {
      this.вид = вид;
      this.стоять = стоять;
      this.копать = копать;
      this.лечь = лечь;
      this.вдоль = вдоль;
      this.закрыть = закрыть;
      this.открыть = открыть;
   }

   @Override
   public String toString() {
      return switch (this.вид) {
         case ДОМ -> "в дом, " + this.лечь.toShortString();
         case СТЕНА -> "ниша в стене у " + this.стоять.toShortString();
         case ВНИЗ -> "канава у " + this.стоять.toShortString();
      };
   }

   static Burrow найти(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      Burrow дом = вДом(who, мир);
      return дом != null ? дом : найтиБезДома(who, мир);
   }

   static Burrow найтиБезДома(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      Burrow стена = вСтену(who, мир);
      Burrow нора = стена != null ? стена : вниз(who, мир);
      return нора != null && нора.копаетДом(местаДома(who, мир, 48.0)) ? null : нора;
   }

   private boolean копаетДом(Set<net.minecraft.core.BlockPos> дом) {
      if (дом.isEmpty()) {
         return false;
      } else if (дом.contains(this.стоять)) {
         return true;
      } else {
         for (net.minecraft.core.BlockPos к : this.копать) {
            if (дом.contains(к)) {
               return true;
            }

            for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.values()) {
               if (дом.contains(к.relative(сторона))) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static Set<net.minecraft.core.BlockPos> местаДома(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, double радиус) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && дом.углыX().length >= 3 && !(Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > радиус)) {
         double[] x = new double[дом.углыX().length];
         double[] z = new double[дом.углыZ().length];

         for (int i = 0; i < x.length; i++) {
            x[i] = дом.углыX()[i];
            z[i] = дом.углыZ()[i];
         }

         Set<net.minecraft.core.BlockPos> места = new LinkedHashSet<>();

         for (net.minecraft.core.BlockPos p : HomeGuess.места(мир, new Zones.Зона(x, z, дом.низ(), дом.верх(), 0), who.getBbHeight())) {
            if (!(мир.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.DoorBlock) && !(мир.getBlockState(p.above()).getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
               места.add(p.immutable());
            }
         }

         return места;
      } else {
         return Set.of();
      }
   }

   static net.minecraft.core.BlockPos серединаДома(Set<net.minecraft.core.BlockPos> места) {
      if (места.isEmpty()) {
         return null;
      } else {
         double сx = 0.0;
         double сz = 0.0;

         for (net.minecraft.core.BlockPos p : места) {
            сx += p.getX() + 0.5;
            сz += p.getZ() + 0.5;
         }

         сx /= места.size();
         сz /= места.size();
         net.minecraft.core.BlockPos лучше = null;
         double ближе = Double.MAX_VALUE;

         for (net.minecraft.core.BlockPos p : места) {
            double даль = Math.pow(p.getX() + 0.5 - сx, 2.0) + Math.pow(p.getZ() + 0.5 - сz, 2.0);
            if (даль < ближе) {
               ближе = даль;
               лучше = p;
            }
         }

         return лучше;
      }
   }

   private static Burrow вДом(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом != null && дом.углыX().length >= 3 && !(Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z()) > 32.0)) {
         double[] x = new double[дом.углыX().length];
         double[] z = new double[дом.углыZ().length];

         for (int i = 0; i < x.length; i++) {
            x[i] = дом.углыX()[i];
            z[i] = дом.углыZ()[i];
         }

         List<net.minecraft.core.BlockPos> места = HomeGuess.места(мир, new Zones.Зона(x, z, дом.низ(), дом.верх(), 0), who.getBbHeight());
         net.minecraft.core.BlockPos лучше = null;
         double ближе = 256.0;

         for (net.minecraft.core.BlockPos p : места) {
            double даль = p.distToCenterSqr(who.position());
            if (даль < ближе) {
               ближе = даль;
               лучше = p;
            }
         }

         if (лучше == null) {
            return null;
         } else {
            net.minecraft.core.Direction вдоль = net.minecraft.core.Direction.NORTH;

            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
               if (места.contains(лучше.relative(d))) {
                  вдоль = d;
                  break;
               }
            }

            return new Burrow(Burrow.Вид.ДОМ, лучше.immutable(), List.of(), лучше.immutable(), вдоль, List.of(), List.of());
         }
      } else {
         return null;
      }
   }

   private static Burrow вСтену(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.core.BlockPos у = who.blockPosition();
      Burrow лучше = null;
      double дешевле = Double.MAX_VALUE;
      int есть = блоков(who);

      for (int dx = -4; dx <= 4; dx++) {
         for (int dz = -4; dz <= 4; dz++) {
            for (int dy = -1; dy <= 1; dy++) {
               net.minecraft.core.BlockPos ф1 = у.offset(dx, dy, dz);
               if (стоятьМожно(мир, ф1)) {
                  for (net.minecraft.core.Direction вглубь : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                     net.minecraft.core.Direction вбок = вглубь.getClockWise();
                     net.minecraft.core.BlockPos ф2 = ф1.relative(вбок);
                     net.minecraft.core.BlockPos н1 = ф1.relative(вглубь);
                     net.minecraft.core.BlockPos н2 = н1.relative(вбок);
                     if (стоятьМожно(мир, ф2) && никого(мир, who, List.of(ф1, ф2, ф1.above(), ф2.above()))) {
                        List<net.minecraft.core.BlockPos> копать = List.of(н1.above(), н1, н2.above(), н2);
                        double время = время(who, мир, копать);
                        if (!(время < 0.0)) {
                           List<net.minecraft.core.BlockPos> вокруг = List.of(
                              н1.relative(вглубь),
                              н1.above().relative(вглубь),
                              н2.relative(вглубь),
                              н2.above().relative(вглубь),
                              н1.relative(вбок.getOpposite()),
                              н1.above().relative(вбок.getOpposite()),
                              н2.relative(вбок),
                              н2.above().relative(вбок),
                              н1.above(2),
                              н2.above(2),
                              н1.below(),
                              н2.below()
                           );
                           if (твёрдое(мир, вокруг) && сухо(мир, копать) && есть + выпадет(who, мир, копать) >= 4) {
                              double цена = время + Math.sqrt(ф1.distSqr(у)) * 5.0;
                              if (цена < дешевле) {
                                 дешевле = цена;
                                 лучше = new Burrow(
                                    Burrow.Вид.СТЕНА,
                                    ф1.immutable(),
                                    копать,
                                    н1.immutable(),
                                    вбок,
                                    List.of(ф1, ф2, ф1.above(), ф2.above()),
                                    List.of(ф1.above(), ф1)
                                 );
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return лучше;
   }

   private static Burrow вниз(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.core.BlockPos у = who.blockPosition();
      Burrow лучше = null;
      double дешевле = Double.MAX_VALUE;
      int есть = блоков(who);

      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            for (int dy = -1; dy <= 1; dy++) {
               net.minecraft.core.BlockPos р1 = у.offset(dx, dy, dz);
               if (стоятьМожно(мир, р1)) {
                  for (net.minecraft.core.Direction вдоль : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                     net.minecraft.core.Direction вбок = вдоль.getClockWise();
                     net.minecraft.core.BlockPos р2 = р1.relative(вдоль);
                     net.minecraft.core.BlockPos т1 = р1.below();
                     net.minecraft.core.BlockPos т2 = р2.below();
                     if (пусто(мир, р2) && пусто(мир, р2.above()) && никого(мир, who, List.of(р1, р2))) {
                        List<net.minecraft.core.BlockPos> копать = List.of(т1, т2);
                        double время = время(who, мир, копать);
                        if (!(время < 0.0)) {
                           List<net.minecraft.core.BlockPos> вокруг = List.of(
                              т1.relative(вдоль.getOpposite()),
                              т2.relative(вдоль),
                              т1.relative(вбок),
                              т1.relative(вбок.getOpposite()),
                              т2.relative(вбок),
                              т2.relative(вбок.getOpposite()),
                              т1.below(),
                              т2.below()
                           );
                           if (твёрдое(мир, вокруг) && сухо(мир, копать) && есть + выпадет(who, мир, копать) >= 2) {
                              double цена = время + Math.sqrt(р1.distSqr(у)) * 5.0;
                              if (цена < дешевле) {
                                 дешевле = цена;
                                 лучше = new Burrow(Burrow.Вид.ВНИЗ, р1.immutable(), копать, т1.immutable(), вдоль, List.of(р1, р2), List.of(р1, р2));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return лучше;
   }

   boolean ниша() {
      return this.вид == Burrow.Вид.СТЕНА;
   }

   static boolean вРост(BoryaEntity who) {
      net.minecraft.core.BlockPos ноги = who.blockPosition();
      return who.level().getBlockState(ноги).getCollisionShape(who.level(), ноги).isEmpty()
         && who.level().getBlockState(ноги.above()).getCollisionShape(who.level(), ноги.above()).isEmpty();
   }

   void лицомКВыходу(BoryaEntity who) {
      for (net.minecraft.core.Direction к : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         if (this.лечь.relative(к).equals(this.стоять)) {
            уложить(who, this.лечь, к);
            return;
         }
      }
   }

   private static boolean стоятьМожно(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos p) {
      return пусто(мир, p) && пусто(мир, p.above()) && мир.getBlockState(p.below()).isFaceSturdy(мир, p.below(), net.minecraft.core.Direction.UP);
   }

   private static boolean никого(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, List<net.minecraft.core.BlockPos> где) {
      for (net.minecraft.core.BlockPos p : где) {
         if (!мир.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(p), е -> е != who).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private static net.minecraft.world.entity.Mob злойВ(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      List<net.minecraft.world.entity.Mob> злые = мир.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(где), кто -> кто.isAlive() && Enemies.злой(кто));
      return злые.isEmpty() ? null : злые.get(0);
   }

   private static boolean пусто(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos p) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
      return s.getFluidState().isEmpty() && (s.isAir() || s.canBeReplaced());
   }

   private static boolean твёрдое(net.minecraft.server.level.ServerLevel мир, List<net.minecraft.core.BlockPos> где) {
      for (net.minecraft.core.BlockPos p : где) {
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
         if (!s.getFluidState().isEmpty() || !s.isCollisionShapeFullBlock(мир, p)) {
            return false;
         }
      }

      return true;
   }

   private static boolean сухо(net.minecraft.server.level.ServerLevel мир, List<net.minecraft.core.BlockPos> где) {
      for (net.minecraft.core.BlockPos p : где) {
         for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (!мир.getFluidState(p.relative(d)).isEmpty()) {
               return false;
            }
         }
      }

      return true;
   }

   private static double время(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<net.minecraft.core.BlockPos> где) {
      double всего = 0.0;

      for (net.minecraft.core.BlockPos p : где) {
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
         if (s.isAir() || мир.getBlockEntity(p) != null || !s.isCollisionShapeFullBlock(мир, p)) {
            return -1.0;
         }

         double тиков = Breaking.ticks(мир, p, s, лучшийДля(who, s));
         if (тиков > 60.0) {
            return -1.0;
         }

         всего += тиков;
      }

      return всего;
   }

   static net.minecraft.world.item.ItemStack лучшийДля(BoryaEntity who, net.minecraft.world.level.block.state.BlockState s) {
      net.minecraft.world.item.ItemStack лучше = who.getMainHandItem();
      double дешевле = Breaking.perHardness(s, лучше, 0.0, 1.0, true);
      boolean добыча = Breaking.сДобычей(s, лучше);

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack с = who.bag().getItem(i);
         double цена = Breaking.perHardness(s, с, 0.0, 1.0, true);
         boolean сДобычей = Breaking.сДобычей(s, с);
         if (Breaking.лучшеДляДобычи(сДобычей, цена, добыча, дешевле)) {
            дешевле = цена;
            лучше = с;
            добыча = сДобычей;
         }
      }

      return лучше;
   }

   private static int выпадет(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<net.minecraft.core.BlockPos> где) {
      int всего = 0;

      for (net.minecraft.core.BlockPos p : где) {
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
         net.minecraft.world.item.ItemStack чем = лучшийДля(who, s);
         if ((!s.requiresCorrectToolForDrops() || чем.isCorrectToolForDrops(s)) && Moves.canLayWith(new net.minecraft.world.item.ItemStack(s.getBlock().asItem()))) {
            всего++;
         }
      }

      return всего;
   }

   static int блоков(BoryaEntity who) {
      int всего = Moves.canLayWith(who.getMainHandItem()) ? who.getMainHandItem().getCount() : 0;

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack с = who.bag().getItem(i);
         if (Moves.canLayWith(с)) {
            всего += с.getCount();
         }
      }

      return всего;
   }

   boolean tick(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      switch (this.шаг) {
         case ИДЁТ:
            return this.идёт(who);
         case КОПАЕТ:
            return this.копает(who, мир);
         case ЗАХОДИТ:
            return this.заходит(who);
         case ЗАКРЫВАЕТ:
            return this.закрывает(who, мир);
         default:
            return true;
      }
   }

   private boolean идёт(BoryaEntity who) {
      if (дошёл(who, this.стоять)) {
         if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
         }

         this.шаг = this.вид == Burrow.Вид.ДОМ ? Burrow.Шаг.ЗАХОДИТ : Burrow.Шаг.КОПАЕТ;
         this.номер = 0;
         return true;
      } else {
         if (this.trip < 0 || who.trip() != this.trip) {
            if (this.trip >= 0 || !who.sendTo(this.стоять)) {
               McFriend.LOGGER.info("Боря: прячусь — до {} не дойти", this);
               return false;
            }

            this.trip = who.trip();
         }

         if (++this.шёл > 400) {
            who.stop();
            McFriend.LOGGER.info("Боря: прячусь — до {} не дошёл за {} с", this, 20);
            return false;
         } else {
            return true;
         }
      }
   }

   private boolean копает(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      while (this.номер < this.копать.size() && мир.getBlockState(this.копать.get(this.номер)).isAir()) {
         this.номер++;
      }

      if (this.номер >= this.копать.size()) {
         this.шаг = this.вид == Burrow.Вид.ВНИЗ ? Burrow.Шаг.ЗАКРЫВАЕТ : Burrow.Шаг.ЗАХОДИТ;
         this.номер = 0;
         this.trip = -1;
         this.шёл = 0;
         if (this.вид == Burrow.Вид.ВНИЗ) {
            уложить(who, this.лечь, this.вдоль);
            this.лёг = true;
         }

         return true;
      } else {
         net.minecraft.core.BlockPos где = this.копать.get(this.номер);
         if (выкопать(who, мир, где, this)) {
            this.номер++;
         }

         return true;
      }
   }

   private boolean заходит(BoryaEntity who) {
      if (дошёл(who, this.лечь)) {
         if (this.trip >= 0 && who.trip() == this.trip) {
            who.stop();
         }

         who.snapTo(this.лечь.getX() + 0.5, this.лечь.getY(), this.лечь.getZ() + 0.5, who.getYRot(), who.getXRot());
         who.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
         if (this.вид == Burrow.Вид.ДОМ) {
            уложить(who, this.лечь, this.вдоль);
            this.лёг = true;
            this.шаг = Burrow.Шаг.ЛЕЖИТ;
         } else {
            this.шаг = Burrow.Шаг.ЗАКРЫВАЕТ;
            this.номер = 0;
         }

         return true;
      } else {
         if (this.trip < 0 || who.trip() != this.trip) {
            if (this.trip >= 0 || !who.sendTo(this.лечь)) {
               McFriend.LOGGER.info("Боря: прячусь — в {} не зайти", this);
               return false;
            }

            this.trip = who.trip();
         }

         if (++this.шёл > 400) {
            who.stop();
            return false;
         } else {
            return true;
         }
      }
   }

   private boolean закрывает(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.пауза > 0) {
         this.пауза--;
         return true;
      } else {
         while (this.номер < this.закрыть.size() && !пусто(мир, this.закрыть.get(this.номер))) {
            this.номер++;
         }

         if (this.номер >= this.закрыть.size()) {
            who.нораОткрыть(this.открыть);
            who.нораВход(this.закрыть);
            if (!this.лёг) {
               уложить(who, this.лечь, this.вдоль);
               this.лёг = true;
            }

            this.шаг = Burrow.Шаг.ЛЕЖИТ;
            McFriend.LOGGER.info("Боря: спрятался — {}", this);
            return true;
         } else {
            net.minecraft.core.BlockPos куда = null;

            for (int i = this.номер; i < this.закрыть.size() && куда == null; i++) {
               net.minecraft.core.BlockPos где = this.закрыть.get(i);
               if (пусто(мир, где) && злойВ(мир, где) == null) {
                  куда = где;
               }
            }

            if (куда == null) {
               long сейчас = мир.getGameTime();
               if (this.толкнул < 2 && сейчас >= this.толкнутьВ) {
                  for (int ix = this.номер; ix < this.закрыть.size(); ix++) {
                     net.minecraft.world.entity.Mob злой = злойВ(мир, this.закрыть.get(ix));
                     if (злой != null) {
                        this.толкнул++;
                        this.толкнутьВ = сейчас + 12L;
                        Bunker.оттолкнуть(who, злой);
                        break;
                     }
                  }
               }

               return true;
            } else {
               if (who.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(куда))) {
                  net.minecraft.core.BlockPos своя = who.blockPosition();
                  who.snapTo(своя.getX() + 0.5, who.getY(), своя.getZ() + 0.5, who.getYRot(), who.getXRot());
                  if (who.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(куда))) {
                     McFriend.LOGGER.info("Боря: прячусь — блок встал бы в меня, {}", this);
                     return false;
                  }
               }

               if (!поставить(who, мир, куда)) {
                  McFriend.LOGGER.info("Боря: закрыться нечем — лежу как есть, {}", this);
                  who.нораОткрыть(this.открыть);
                  who.нораВход(this.закрыть);
                  this.шаг = Burrow.Шаг.ЛЕЖИТ;
                  return true;
               } else {
                  this.пауза = who.hurtTime <= 0 && !who.враги().рядом(who, 5.0) ? 5 : 0;
                  return true;
               }
            }
         }
      }
   }

   static boolean выкопать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, Object чей) {
      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
      if (!s.isAir() && !(s.getDestroySpeed(мир, где) < 0.0F)) {
         Burrow.Ход ход = ходы(чей);
         if (!где.equals(ход.где)) {
            ход.где = где;
            ход.сделано = 0.0;
            ход.взмах = 0;
         }
         // Re-check on every mining tick so a newly picked-up tool is equipped immediately.
         who.инструментДля(s);

         net.minecraft.world.phys.Vec3 середина = net.minecraft.world.phys.Vec3.atCenterOf(где);
         Gaze.глазами(who, середина);
         if (ход.взмах++ % 6 == 0) {
            who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
            net.minecraft.world.level.block.SoundType звук = s.getSoundType();
            мир.playSound(null, где, звук.getHitSound(), net.minecraft.sounds.SoundSource.BLOCKS, (звук.getVolume() + 1.0F) / 8.0F, звук.getPitch() * 0.5F);
            мир.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, s), false, false, середина.x, середина.y, середина.z, 6, 0.3, 0.3, 0.3, 0.02);
         }

         double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле(мир, где, s, who));
         ход.сделано += 1.0 / тиков;
         мир.destroyBlockProgress(who.getId(), где, Math.min(9, (int)(ход.сделано * 10.0)));
         if (ход.сделано < 1.0) {
            return false;
         } else {
            мир.destroyBlockProgress(who.getId(), где, -1);
            мир.destroyBlock(где, true, who);
            who.подобрать(где);
            ход.где = null;
            return true;
         }
      } else {
         мир.destroyBlockProgress(who.getId(), где, -1);
         return true;
      }
   }

   private static Burrow.Ход ходы(Object чей) {
      return ХОДЫ.computeIfAbsent(чей, к -> new Burrow.Ход());
   }

   static boolean поставить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      net.minecraft.world.item.ItemStack чем = Moves.canLayWith(who.getMainHandItem()) ? who.getMainHandItem() : net.minecraft.world.item.ItemStack.EMPTY;
      if (чем.isEmpty() && who.bag() instanceof МешокБори мешок) {
         мешок.дополнитьБлоки();

         for (int i : МешокБори.БЛОКИ) {
            if (чем.isEmpty() && Moves.canLayWith(мешок.getItem(i))) {
               чем = мешок.getItem(i);
            }
         }
      }

      for (int ix = 0; чем.isEmpty() && ix < who.bag().getContainerSize(); ix++) {
         if (Moves.canLayWith(who.bag().getItem(ix))) {
            чем = who.bag().getItem(ix);
         }
      }

      if (чем.isEmpty()) {
         return false;
      } else {
         net.minecraft.world.level.block.state.BlockState s = ((net.minecraft.world.item.BlockItem)чем.getItem()).getBlock().defaultBlockState();
         мир.setBlock(где, s, 3);
         мир.playSound(null, где, s.getSoundType().getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
         мир.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_PLACE, где, net.minecraft.world.level.gameevent.GameEvent.Context.of(who, s));
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         Gaze.глазами(who, net.minecraft.world.phys.Vec3.atCenterOf(где));
         чем.shrink(1);
         return true;
      }
   }

   static void уложить(BoryaEntity who, net.minecraft.core.BlockPos где, net.minecraft.core.Direction вдоль) {
      who.stop();
      who.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
      who.snapTo(где.getX() + 0.5, где.getY(), где.getZ() + 0.5, вдоль.toYRot(), 0.0F);
      who.setYBodyRot(вдоль.toYRot());
      who.setYHeadRot(вдоль.toYRot());
   }

   private static boolean дошёл(BoryaEntity who, net.minecraft.core.BlockPos где) {
      double dx = who.getX() - (где.getX() + 0.5);
      double dz = who.getZ() - (где.getZ() + 0.5);
      return dx * dx + dz * dz <= 0.2025 && Math.abs(who.getY() - где.getY()) < 1.0;
   }

   static boolean открыть(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, Object чей) {
      List<net.minecraft.core.BlockPos> что = new ArrayList<>(who.нораОткрыть());

      while (!что.isEmpty() && мир.getBlockState(что.get(0)).isAir()) {
         что.remove(0);
      }

      who.нораОткрыть(что);
      if (что.isEmpty()) {
         return true;
      } else {
         if (выкопать(who, мир, что.get(0), чей)) {
            что.remove(0);
            who.нораОткрыть(что);
         }

         return что.isEmpty();
      }
   }

   static enum Вид {
      ДОМ,
      СТЕНА,
      ВНИЗ;
   }

   private static final class Ход {
      net.minecraft.core.BlockPos где;
      double сделано;
      int взмах;
   }

   static enum Шаг {
      ИДЁТ,
      КОПАЕТ,
      ЗАХОДИТ,
      ЗАКРЫВАЕТ,
      ЛЕЖИТ;
   }
}
