package net.donila.friend.perception;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.FriendEntity;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class Eyes {
   private static final int RADIUS = 6;
   private static final double FIELD_OF_VIEW = 0.5;
   private static final int MIN_LIGHT = 5;

   private Eyes() {
   }

   public static boolean isOre(class_2680 state) {
      return state.method_26164(ConventionalBlockTags.ORES);
   }

   public static class_243 gaze(FriendEntity friend) {
      return friend.method_5631(friend.method_36455(), friend.method_5791());
   }

   public static List<Eyes.Sighting> look(FriendEntity friend) {
      List<Eyes.Sighting> seen = new ArrayList<>();

      for (Eyes.Sighting sighting : inspect(friend)) {
         if (sighting.verdict() == Eyes.Verdict.SEEN) {
            seen.add(sighting);
         }
      }

      return seen;
   }

   public static List<Eyes.Sighting> inspect(FriendEntity friend) {
      class_1937 level = friend.method_73183();
      class_2338 center = friend.method_24515();
      class_243 eye = friend.method_33571();
      class_243 look = gaze(friend);
      List<Eyes.Sighting> result = new ArrayList<>();

      for (class_2338 pos : class_2338.method_10097(center.method_10069(-6, -6, -6), center.method_10069(6, 6, 6))) {
         class_2680 state = level.method_8320(pos);
         if (isOre(state)) {
            class_2338 here = pos.method_10062();
            class_2248 block = state.method_26204();
            class_243 target = class_243.method_24953(here);
            double distance = eye.method_1022(target);
            class_2338 air = exposedFace(level, here);
            if (air == null) {
               result.add(new Eyes.Sighting(here, block, Eyes.Verdict.BURIED, distance));
            } else {
               class_243 toTarget = target.method_1020(eye).method_1029();
               if (look.method_1026(toTarget) < 0.5) {
                  result.add(new Eyes.Sighting(here, block, Eyes.Verdict.OUT_OF_VIEW, distance));
               } else {
                  class_3965 hit = level.method_17742(new class_3959(eye, target, class_3960.field_17558, class_242.field_1348, friend));
                  if (hit.method_17783() != class_240.field_1332 || !hit.method_17777().equals(here)) {
                     result.add(new Eyes.Sighting(here, block, Eyes.Verdict.BLOCKED, distance));
                  } else if (level.method_22339(air) < 5) {
                     result.add(new Eyes.Sighting(here, block, Eyes.Verdict.TOO_DARK, distance));
                  } else {
                     result.add(new Eyes.Sighting(here, block, Eyes.Verdict.SEEN, distance));
                  }
               }
            }
         }
      }

      return result;
   }

   private static class_2338 exposedFace(class_1937 level, class_2338 pos) {
      for (class_2350 dir : class_2350.values()) {
         class_2338 side = pos.method_10093(dir);
         if (level.method_8320(side).method_26215()) {
            return side.method_10062();
         }
      }

      return null;
   }

   public record Sighting(class_2338 pos, class_2248 block, Eyes.Verdict verdict, double distance) {
   }

   public static enum Verdict {
      SEEN,
      BURIED,
      OUT_OF_VIEW,
      BLOCKED,
      TOO_DARK;
   }
}
