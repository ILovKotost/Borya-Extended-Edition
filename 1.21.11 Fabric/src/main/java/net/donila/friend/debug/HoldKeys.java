package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record HoldKeys(boolean forward, boolean sprint, boolean jump) implements class_8710 {
   public static final class_9154<HoldKeys> TYPE = new class_9154(McFriend.id("hold_keys"));
   public static final class_9139<class_2540, HoldKeys> CODEC = class_8710.method_56484(HoldKeys::write, HoldKeys::read);

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_52964(this.forward);
      buf.method_52964(this.sprint);
      buf.method_52964(this.jump);
   }

   private static HoldKeys read(class_2540 buf) {
      return new HoldKeys(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
   }
}
