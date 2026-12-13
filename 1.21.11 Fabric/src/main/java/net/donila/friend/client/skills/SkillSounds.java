package net.donila.friend.client.skills;

import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1109;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_5819;

@Environment(EnvType.CLIENT)
final class SkillSounds {
   static final class_5819 СЛУЧАЙ = class_5819.method_43047();
   static final class_3414 МУРЧАНИЕ = class_3414.method_47908(McFriend.id("skills.purr"));
   static final class_3414 АМЕТИСТ = class_3414.method_47908(McFriend.id("skills.amethyst"));
   static final class_3414 РАЙЗЕР = class_3414.method_47908(McFriend.id("skills.riser"));
   static final class_3414 СТУК = class_3414.method_47908(McFriend.id("skills.stone_hit"));
   static SkillSounds.Слух слух;

   private SkillSounds() {
   }

   static float случ(double a, double b) {
      return (float)(a + СЛУЧАЙ.method_43058() * (b - a));
   }

   static float разброс() {
      return СЛУЧАЙ.method_43057() - СЛУЧАЙ.method_43057();
   }

   static void звук(class_3414 з, double громкость, double высота) {
      if (слух != null) {
         слух.звук(з.comp_3319().toString(), громкость, высота);
      } else {
         class_310.method_1551().method_1483().method_4873(class_1109.method_4757(з, (float)высота, (float)громкость));
      }
   }

   @Environment(EnvType.CLIENT)
   interface Слух {
      void звук(String var1, double var2, double var4);
   }
}
