package net.donila.friend.home;

import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record PlacedAsk(int radius) implements class_8710 {
   public static final class_9154<PlacedAsk> TYPE = new class_9154(McFriend.id("placed_ask"));
   public static final class_9139<class_2540, PlacedAsk> CODEC = class_8710.method_56484(PlacedAsk::write, PlacedAsk::read);

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10804(this.radius);
   }

   private static PlacedAsk read(class_2540 buf) {
      return new PlacedAsk(buf.method_10816());
   }
}
