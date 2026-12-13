package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record BoryaBeds(long[] heads) implements class_8710 {
   public static final class_9154<BoryaBeds> TYPE = new class_9154(McFriend.id("borya_beds"));
   public static final class_9139<class_2540, BoryaBeds> CODEC = class_8710.method_56484(BoryaBeds::write, BoryaBeds::read);

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10789(this.heads);
   }

   private static BoryaBeds read(class_2540 buf) {
      return new BoryaBeds(buf.method_33134());
   }
}
