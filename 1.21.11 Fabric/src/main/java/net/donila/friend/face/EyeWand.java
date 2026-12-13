package net.donila.friend.face;

import net.minecraft.class_124;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1838;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_5321;
import net.minecraft.class_1792.class_1793;

public class EyeWand extends class_1792 {
   private static volatile class_243 target;
   private static volatile class_5321<class_1937> where;
   private static volatile class_1297 живое;

   public EyeWand(class_1793 properties) {
      super(properties);
   }

   public static class_243 target(class_1937 level) {
      class_5321<class_1937> мир = where;
      if (мир != null && мир.equals(level.method_27983())) {
         class_1297 кто = живое;
         if (кто != null) {
            if (!кто.method_31481() && кто.method_73183() == level) {
               return кто.method_33571();
            }

            живое = null;
         }

         return target;
      } else {
         return null;
      }
   }

   public static boolean alive() {
      class_1297 кто = живое;
      return кто != null && !кто.method_31481();
   }

   public static void forget() {
      target = null;
      where = null;
      живое = null;
   }

   public class_1269 method_7884(class_1838 context) {
      class_1937 level = context.method_8045();
      if (level.method_8608()) {
         return class_1269.field_5812;
      } else {
         target = context.method_17698();
         where = level.method_27983();
         живое = null;
         сказать(context.method_8036(), String.format("[глаза] смотрит сюда: %.1f %.1f %.1f", target.field_1352, target.field_1351, target.field_1350));
         return class_1269.field_21466;
      }
   }

   public class_1269 method_7847(class_1799 stack, class_1657 player, class_1309 кто, class_1268 hand) {
      class_1937 level = player.method_73183();
      if (level.method_8608()) {
         return class_1269.field_5812;
      } else {
         живое = кто;
         target = кто.method_33571();
         where = level.method_27983();
         сказать(player, "[глаза] смотрит на " + кто.method_5477().getString() + " — цель живая, плавание слабее");
         return class_1269.field_21466;
      }
   }

   public net.minecraft.class_1269 method_7836(class_1937 level, class_1657 player, class_1268 hand) {
      if (!level.method_8608()) {
         forget();
         сказать(player, "[глаза] отпустил, взгляд снова по ползункам");
      }

      return (level.method_8608() ? net.minecraft.class_1269.field_5812 : net.minecraft.class_1269.field_21466).method_61393(player.method_5998(hand));
   }

   private static void сказать(class_1657 кому, String что) {
      if (кому != null) {
         кому.method_7353(class_2561.method_43470(что).method_27692(class_124.field_1080), true);
      }
   }

   public static float[] aim(class_243 eye, class_243 at, float headYaw, float headPitch, float sweep) {
      return Aim.pupil(eye.field_1352, eye.field_1351, eye.field_1350, at.field_1352, at.field_1351, at.field_1350, headYaw, headPitch, sweep);
   }
}
