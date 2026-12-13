package net.donila.friend.talk;

import java.util.EnumSet;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Threat;
import net.minecraft.class_1308;
import net.minecraft.class_1352;
import net.minecraft.class_1352.class_4134;

public final class HearBorya extends class_1352 {
   private final class_1308 зверь;
   private BoryaEntity боря;

   public HearBorya(class_1308 зверь) {
      this.зверь = зверь;
      this.method_6265(EnumSet.of(class_4134.field_18406));
   }

   public boolean method_6264() {
      if (Threat.занят(this.зверь)) {
         this.боря = null;
         return false;
      } else {
         this.боря = ((Hears)this.зверь).mcfriend$кого();
         return this.боря != null;
      }
   }

   public boolean method_6266() {
      return this.method_6264();
   }

   public void method_6269() {
      this.зверь.method_5942().method_6340();
   }

   public void method_6270() {
      this.боря = null;
   }

   public boolean method_38846() {
      return true;
   }

   public void method_6268() {
      if (this.боря != null) {
         this.зверь.method_5988().method_20248(this.боря.method_23317(), this.боря.method_23320(), this.боря.method_23321());
      }
   }
}
