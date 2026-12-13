package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record ChiselMode(boolean on) implements class_8710 {
   public static final class_9154<ChiselMode> TYPE = new class_9154(McFriend.id("chisel_mode"));
   public static final class_9139<class_2540, ChiselMode> CODEC = class_8710.method_56484(ChiselMode::write, ChiselMode::read);

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_52964(this.on);
   }

   private static ChiselMode read(class_2540 buf) {
      return new ChiselMode(buf.readBoolean());
   }
}
