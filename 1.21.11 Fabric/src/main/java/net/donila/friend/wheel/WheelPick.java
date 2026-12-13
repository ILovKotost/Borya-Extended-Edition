package net.donila.friend.wheel;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record WheelPick(String id, long кровать) implements class_8710 {
   public static final class_9154<WheelPick> TYPE = new class_9154(McFriend.id("wheel_pick"));
   public static final class_9139<class_2540, WheelPick> CODEC = class_8710.method_56484(WheelPick::write, WheelPick::read);

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10814(this.id);
      buf.method_52974(this.кровать);
   }

   private static WheelPick read(class_2540 buf) {
      return new WheelPick(buf.method_19772(), buf.readLong());
   }
}
