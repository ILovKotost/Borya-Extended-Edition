package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record RouteReport(int entityId, List<class_2338> steps, List<Integer> kinds, int step, class_2338 goal, int channel, float millis, int cells)
   implements class_8710 {
   public static final class_9154<RouteReport> TYPE = new class_9154(McFriend.id("route"));
   public static final class_9139<class_2540, RouteReport> CODEC = class_8710.method_56484(RouteReport::write, RouteReport::read);

   public RouteReport(int entityId, List<class_2338> steps, List<Integer> kinds, int step, class_2338 goal, int channel) {
      this(entityId, steps, kinds, step, goal, channel, 0.0F, 0);
   }

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10804(this.entityId);
      buf.method_10804(this.steps.size());

      for (class_2338 pos : this.steps) {
         buf.method_10807(pos);
      }

      buf.method_10804(this.kinds.size());

      for (int kind : this.kinds) {
         buf.method_52997(kind);
      }

      buf.method_10804(this.step);
      buf.method_52964(this.goal != null);
      if (this.goal != null) {
         buf.method_10807(this.goal);
      }

      buf.method_52997(this.channel);
      buf.method_52941(this.millis);
      buf.method_10804(this.cells);
   }

   private static RouteReport read(class_2540 buf) {
      int id = buf.method_10816();
      int stepCount = buf.method_10816();
      List<class_2338> steps = new ArrayList<>(stepCount);

      for (int i = 0; i < stepCount; i++) {
         steps.add(buf.method_10811());
      }

      int kindCount = buf.method_10816();
      List<Integer> kinds = new ArrayList<>(kindCount);

      for (int i = 0; i < kindCount; i++) {
         kinds.add(Integer.valueOf(buf.readByte()));
      }

      int step = buf.method_10816();
      class_2338 goal = buf.readBoolean() ? buf.method_10811() : null;
      int channel = buf.readByte();
      return new RouteReport(id, steps, kinds, step, goal, channel, buf.readFloat(), buf.method_10816());
   }
}
