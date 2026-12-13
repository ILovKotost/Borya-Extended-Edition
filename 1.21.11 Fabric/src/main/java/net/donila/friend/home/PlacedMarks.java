package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record PlacedMarks(long[] cells) implements class_8710 {
   public static final class_9154<PlacedMarks> TYPE = new class_9154(McFriend.id("placed_marks"));
   public static final class_9139<class_2540, PlacedMarks> CODEC = class_8710.method_56484(PlacedMarks::write, PlacedMarks::read);

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10789(this.cells);
   }

   private static PlacedMarks read(class_2540 buf) {
      return new PlacedMarks(buf.method_33134());
   }
}
