package net.donila.friend.debug;

import net.donila.friend.McFriend;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record BoxReport(boolean hasA, class_2338 a, boolean hasB, class_2338 b) implements class_8710 {
   public static final class_9154<BoxReport> TYPE = new class_9154(McFriend.id("box"));
   public static final class_9139<class_2540, BoxReport> CODEC = class_8710.method_56484(BoxReport::write, BoxReport::read);

   public static BoxReport none() {
      return new BoxReport(false, class_2338.field_10980, false, class_2338.field_10980);
   }

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_52964(this.hasA);
      buf.method_10807(this.a);
      buf.method_52964(this.hasB);
      buf.method_10807(this.b);
   }

   private static BoxReport read(class_2540 buf) {
      return new BoxReport(buf.readBoolean(), buf.method_10811(), buf.readBoolean(), buf.method_10811());
   }
}
