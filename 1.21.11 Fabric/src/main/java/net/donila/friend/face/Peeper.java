package net.donila.friend.face;

import java.util.List;
import net.minecraft.class_1282;
import net.minecraft.class_1299;
import net.minecraft.class_1314;
import net.minecraft.class_1347;
import net.minecraft.class_1937;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2940;
import net.minecraft.class_2943;
import net.minecraft.class_2945;
import net.minecraft.class_5134;
import net.minecraft.class_2945.class_7834;
import net.minecraft.class_2945.class_9222;
import net.minecraft.class_5132.class_5133;

public class Peeper extends class_1314 implements Faced {
   private static final class_2940<class_2487> FACE = class_2945.method_12791(Peeper.class, net.donila.friend.port.CompoundTracker.TYPE);
   private final Eyes eyes = new Eyes(this, FACE);

   public Peeper(class_1299<? extends class_1314> type, class_1937 level) {
      super(type, level);
      this.method_5665(class_2561.method_43470("Лупоглазыч"));
      this.method_5880(true);
   }

   public static class_5133 createAttributes() {
      return class_1314.method_26828().method_26868(class_5134.field_23716, 20.0).method_26868(class_5134.field_23719, 0.0);
   }

   @Override
   public Eyes eyes() {
      return this.eyes;
   }

   protected void method_5693(class_9222 builder) {
      super.method_5693(builder);
      builder.method_56912(FACE, Eyes.начало());
   }

   protected void method_5959() {
      this.field_6201.method_6277(0, new class_1347(this));
   }

   public void method_5773() {
      super.method_5773();
      this.eyes.tick();
   }

   public boolean method_64397(net.minecraft.class_3218 damageWorld, class_1282 откуда, float сколько) {
      boolean больно = super.method_64397(damageWorld, откуда, сколько);
      if (больно && !this.method_73183().method_8608()) {
         this.eyes.ударили(откуда);
      }

      return больно;
   }

   public int method_20240() {
      return this.eyes.getHeadRotSpeed();
   }

   public int method_5986() {
      return this.eyes.getMaxHeadYRot();
   }

   public void method_5674(class_2940<?> ключ) {
      super.method_5674(ключ);
      if (this.eyes != null) {
         this.eyes.число(ключ);
      }
   }

   public void method_48850(List<class_7834<?>> список) {
      super.method_48850(список);
      if (this.eyes != null) {
         this.eyes.числа(список);
      }
   }

   public boolean method_5810() {
      return false;
   }
}
