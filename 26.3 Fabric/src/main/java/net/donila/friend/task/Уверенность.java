package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;

final class Уверенность {
   static final double ЗАПАС = 10.0;
   static final double СЧИТАЕТ = 16.0;
   static final double НА_ТЕБЕ = 5.0;
   static final double НА_ТЕБЕ_НЕ_ИЗ_ТАБЛИЦЫ = 2.0;
   static final double НЕ_ИЗ_ТАБЛИЦЫ = 50.0;
   static final double НИКОГДА = 1000.0;
   private static final float ВЕСЬ_ЗАПАС_ОТ = 0.75F;
   private static final double СЛЕДУЮЩИЙ_ПРИ_РАЗМАХЕ = 0.6666666666666666;
   private static final double КРИПЕР_У_ДОМА = 12.0;
   static final double НЕЙТРАЛЬНЫЙ_ОТ = 5.0;
   static final double УВЕРЕННЫЙ_ОТ = 10.0;

   static double вес(net.minecraft.world.entity.Mob м, boolean незеритВесь) {
      net.minecraft.world.entity.EntityType<?> т = м.getType();
      if (т != net.minecraft.world.entity.EntityTypes.BEE
         && т != net.minecraft.world.entity.EntityTypes.WARDEN
         && т != net.minecraft.world.entity.EntityTypes.WITHER
         && т != net.minecraft.world.entity.EntityTypes.ENDER_DRAGON
         && т != net.minecraft.world.entity.EntityTypes.ELDER_GUARDIAN
         && т != net.minecraft.world.entity.EntityTypes.PHANTOM) {
         if (м instanceof net.minecraft.world.entity.monster.cubemob.Slime слизень && !(м instanceof net.minecraft.world.entity.monster.cubemob.MagmaCube)) {
            return слизень.getSize() >= 4 ? 8.0 : 2.0;
         } else if (т == net.minecraft.world.entity.EntityTypes.SILVERFISH || т == net.minecraft.world.entity.EntityTypes.ENDERMITE || т == net.minecraft.world.entity.EntityTypes.GOAT) {
            return 2.0;
         } else if (т == net.minecraft.world.entity.EntityTypes.SPIDER || т == net.minecraft.world.entity.EntityTypes.WOLF) {
            return 4.0;
         } else if (т != net.minecraft.world.entity.EntityTypes.SKELETON && т != net.minecraft.world.entity.EntityTypes.STRAY && т != net.minecraft.world.entity.EntityTypes.BOGGED && т != net.minecraft.world.entity.EntityTypes.PILLAGER) {
            if (т == net.minecraft.world.entity.EntityTypes.DROWNED && м.getMainHandItem().is(net.minecraft.world.item.Items.TRIDENT)) {
               return незеритВесь ? 15.0 : 1000.0;
            } else if (т == net.minecraft.world.entity.EntityTypes.CREEPER) {
               return Снаряжение.навыкКрипера() ? 12.0 : 1000.0;
            } else if (т != net.minecraft.world.entity.EntityTypes.ZOMBIE && т != net.minecraft.world.entity.EntityTypes.HUSK && т != net.minecraft.world.entity.EntityTypes.ZOMBIE_VILLAGER && т != net.minecraft.world.entity.EntityTypes.DROWNED) {
               if (т == net.minecraft.world.entity.EntityTypes.CAVE_SPIDER) {
                  return 8.0;
               } else if (т == net.minecraft.world.entity.EntityTypes.WITCH
                  || т == net.minecraft.world.entity.EntityTypes.POLAR_BEAR
                  || т == net.minecraft.world.entity.EntityTypes.GUARDIAN
                  || т == net.minecraft.world.entity.EntityTypes.ZOMBIFIED_PIGLIN
                  || т == net.minecraft.world.entity.EntityTypes.VEX) {
                  return 16.0;
               } else {
                  return т != net.minecraft.world.entity.EntityTypes.VINDICATOR && т != net.minecraft.world.entity.EntityTypes.ENDERMAN && т != net.minecraft.world.entity.EntityTypes.EVOKER ? 50.0 : 30.0;
               }
            } else {
               return м instanceof net.minecraft.world.entity.monster.zombie.Zombie зомби && зомби.isBaby() ? 8.0 : 6.0;
            }
         } else {
            return Снаряжение.навыкСкелетов() ? 15.0 : 1000.0;
         }
      } else {
         return 1000.0;
      }
   }

   static boolean вплотную(net.minecraft.world.entity.Mob м) {
      net.minecraft.world.entity.EntityType<?> т = м.getType();
      return !Enemies.стрелок(м)
         && т != net.minecraft.world.entity.EntityTypes.WITCH
         && т != net.minecraft.world.entity.EntityTypes.CREEPER
         && т != net.minecraft.world.entity.EntityTypes.GUARDIAN
         && т != net.minecraft.world.entity.EntityTypes.EVOKER
         && (т != net.minecraft.world.entity.EntityTypes.DROWNED || !м.getMainHandItem().is(net.minecraft.world.item.Items.TRIDENT));
   }

   static double запас(BoryaEntity who) {
      return запас(who, false, null);
   }

   static double запас(BoryaEntity who, boolean стрелки, net.minecraft.world.entity.Mob цель) {
      float доля = who.getHealth() / who.getMaxHealth();
      return (10.0 + Снаряжение.бонус(who, стрелки, цель)) * (доля > 0.75F ? 1.0F : доля);
   }

   static boolean стрелкиВСчёте(BoryaEntity who, net.minecraft.world.entity.Mob цель) {
      if (цель != null && Enemies.стрелок(цель)) {
         return true;
      } else {
         Enemies враги = who.враги();

         for (net.minecraft.world.entity.Mob м : враги.злые()) {
            if (м.isAlive() && м.distanceTo(who) <= 16.0 && враги.знает(м) && Enemies.стрелок(м)) {
               return true;
            }
         }

         return false;
      }
   }

   static double сумма(BoryaEntity who, net.minecraft.world.entity.Mob цель) {
      double сумма = 0.0;
      double самый = цель == null ? 0.0 : сколько(who, цель);
      Enemies враги = who.враги();

      for (net.minecraft.world.entity.Mob м : враги.злые()) {
         if (м.isAlive() && м != цель && !(м.distanceTo(who) > 16.0) && враги.знает(м)) {
            сумма += сколько(who, м);
            самый = Math.max(самый, сколько(who, м));
         }
      }

      сумма = цель == null ? сумма : сумма + сколько(who, цель);
      return Снаряжение.умеетРазмах(who) ? самый + (сумма - самый) * 0.6666666666666666 : сумма;
   }

   private static double сколько(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      double вес = вес(м, Снаряжение.незеритВесь(who));
      if (net.donila.friend.skills.FightProgress.уровень() >= net.donila.friend.skills.FightProgress.ПОСЛЕДНИЙ && OpenSkills.бой()) {
         String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(м.getType()).toString();
         double trained = switch (id) {
            case "minecraft:zombified_piglin", "minecraft:piglin" -> 7.0;
            case "minecraft:blaze", "minecraft:wither_skeleton", "minecraft:magma_cube" -> 12.0;
            case "minecraft:piglin_brute", "minecraft:hoglin", "minecraft:zoglin" -> 16.0;
            default -> вес;
         };
         if (вес < 1000.0 && !(м instanceof net.minecraft.world.entity.monster.cubemob.Slime slime && slime.getSize() >= 4)) вес = Math.min(вес, trained);
      }
      return Threat.наКого(м) instanceof net.minecraft.world.entity.player.Player && вплотную(м) ? вес / (вес == 50.0 ? 2.0 : 5.0) : вес;
   }

   static boolean осилит(BoryaEntity who, net.minecraft.world.entity.Mob цель) {
      return сумма(who, цель) <= запас(who, стрелкиВСчёте(who, цель), цель);
   }

   static Set<String> метки(BoryaEntity who, net.minecraft.world.entity.Mob цель) {
      Set<String> метки = new HashSet<>(Enemies.про(цель));
      Enemies враги = who.враги();
      int ещё = 0;
      boolean разные = false;

      for (net.minecraft.world.entity.Mob м : враги.злые()) {
         if (м.isAlive() && м != цель && м.distanceTo(who) <= 16.0 && враги.знает(м)) {
            ещё++;
            разные |= м.getType() != цель.getType();
         }
      }

      if (ещё > 0) {
         метки.add("много");
      }

      if (разные) {
         метки.add("разные");
      }

      if (цель instanceof net.minecraft.world.entity.monster.zombie.Drowned) {
         метки.add(цель.isInWater() ? "в воде" : "на суше");
      }

      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && мир.isVillage(who.blockPosition())) {
         метки.add("в деревне");
      }

      HomeMemory.Дом дом = who.дом().дом();
      if (цель instanceof net.minecraft.world.entity.monster.Creeper && дом != null && Math.hypot(цель.getX() - дом.x(), цель.getZ() - дом.z()) <= 12.0) {
         метки.add("у дома");
      }

      метки.add(тон(сильнее(who, цель)));
      if (who.getMainHandItem().isEmpty()) {
         метки.add("кулаки");
      }

      return метки;
   }

   static double сильнее(BoryaEntity who, net.minecraft.world.entity.Mob цель) {
      return запас(who, стрелкиВСчёте(who, цель), цель) - сумма(who, цель);
   }

   static String тон(double сильнее) {
      return сильнее >= 10.0 ? "уверенный" : (сильнее >= 5.0 ? "нейтральный" : "неуверенный");
   }

   static String тонДоДраки(BoryaEntity who, net.minecraft.world.entity.Mob цель) {
      boolean дерётся = (Fight.всегда || OpenSkills.бой()) && !who.entityTags().contains("mcfriend.без_драки");
      return дерётся ? тон(сильнее(who, цель)) : "неуверенный";
   }

   private Уверенность() {
   }
}
