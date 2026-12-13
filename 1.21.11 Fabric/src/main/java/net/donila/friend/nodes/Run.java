package net.donila.friend.nodes;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class Run {
   BoryaEntity who;
   class_3218 level;
   class_2338 chest;
   class_1657 player;
   class_1297 lookAt;
   class_1799 gift = class_1799.field_8037;
   class_1657 giver;

   void bind(BoryaEntity who) {
      this.who = who;
      this.level = who.method_73183() instanceof class_3218 server ? server : null;
   }

   void forget() {
      this.chest = null;
      this.player = null;
      this.lookAt = null;
      this.gift = class_1799.field_8037;
      this.giver = null;
   }

   public BoryaEntity who() {
      return this.who;
   }

   public class_3218 level() {
      return this.level;
   }

   public class_2338 chest() {
      return this.chest;
   }

   public class_1657 player() {
      return this.player;
   }

   public class_1799 gift() {
      return this.gift;
   }

   public class_1657 giver() {
      return this.giver;
   }

   public void gift(class_1799 what) {
      this.gift(what, null);
   }

   public void gift(class_1799 what, class_1657 from) {
      this.gift = what == null ? class_1799.field_8037 : what;
      this.giver = from;
   }
}
