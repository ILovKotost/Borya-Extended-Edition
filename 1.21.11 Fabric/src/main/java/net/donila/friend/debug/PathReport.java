package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.class_11;
import net.minecraft.class_2338;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record PathReport(
   int entityId, List<class_2338> route, int nextNode, List<class_2338> attempt, class_2338 target, List<class_2338> rejected, List<class_2338> queued
) implements class_8710 {
   public static final class_9154<PathReport> TYPE = new class_9154(McFriend.id("paths"));
   public static final class_9139<class_2540, PathReport> CODEC = class_8710.method_56484(PathReport::write, PathReport::read);

   public static List<class_2338> pointsOf(class_11 path) {
      if (path == null) {
         return List.of();
      } else {
         List<class_2338> points = new ArrayList<>(path.method_38());

         for (int i = 0; i < path.method_38(); i++) {
            points.add(path.method_31031(i));
         }

         return points;
      }
   }

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10804(this.entityId);
      writePositions(buf, this.route);
      buf.method_10804(this.nextNode);
      writePositions(buf, this.attempt);
      buf.method_52964(this.target != null);
      if (this.target != null) {
         buf.method_10807(this.target);
      }

      writePositions(buf, this.rejected);
      writePositions(buf, this.queued);
   }

   private static PathReport read(class_2540 buf) {
      int id = buf.method_10816();
      List<class_2338> route = readPositions(buf);
      int nextNode = buf.method_10816();
      List<class_2338> attempt = readPositions(buf);
      class_2338 target = buf.readBoolean() ? buf.method_10811() : null;
      return new PathReport(id, route, nextNode, attempt, target, readPositions(buf), readPositions(buf));
   }

   private static void writePositions(class_2540 buf, List<class_2338> positions) {
      buf.method_10804(positions.size());

      for (class_2338 pos : positions) {
         buf.method_10807(pos);
      }
   }

   private static List<class_2338> readPositions(class_2540 buf) {
      int count = buf.method_10816();
      List<class_2338> positions = new ArrayList<>(count);

      for (int i = 0; i < count; i++) {
         positions.add(buf.method_10811());
      }

      return positions;
   }
}
