package net.donila.friend.move;

import net.minecraft.class_1922;
import net.minecraft.class_2231;
import net.minecraft.class_2246;
import net.minecraft.class_2269;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2384;
import net.minecraft.class_2401;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2756;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_3922;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2352;
import net.minecraft.class_2350.class_2353;

public final class Terrain {
   private static final double FULL = 0.99;
   private static final double SHALLOW = 0.4;
   private static final double SIDEWAYS = 0.05;
   public static final int FALLING_STACK = 32;
   public static final double SLIPPERY = 0.61;
   private static final int CLIMB_COLUMN = 64;
   private static final int RANK_PLATE = 0;
   private static final int RANK_LEVER = 1;
   private static final int RANK_BUTTON = 2;
   private static final int RANK_NONE = 3;

   private Terrain() {
   }

   public static boolean passable(class_1922 level, class_2338 pos) {
      return passable(level, pos, level.method_8320(pos));
   }

   public static boolean passable(class_1922 level, class_2338 pos, class_2680 state) {
      if (state.method_26215()) {
         return true;
      } else if (state.method_26164(class_3481.field_22414)) {
         return true;
      } else if (burning(level, pos) || hurts(state)) {
         return false;
      } else if (litCampfire(state)) {
         return false;
      } else if (state.method_27852(class_2246.field_10158) && tntBelow(level, pos)) {
         return false;
      } else if (!wet(level, pos) && !state.method_26227().method_15769()) {
         return false;
      } else if (openableDoor(state)) {
         return true;
      } else {
         return openableGate(state) ? true : top(level, pos, state) < 0.99;
      }
   }

   public static boolean fits(class_1922 level, class_2338 feet, double height) {
      return fits(level, feet, height, level.method_8320(feet));
   }

   public static boolean fits(class_1922 level, class_2338 feet, double height, class_2680 state) {
      return litCampfire(state) ? false : enters(level, feet, footHeight(level, feet, state) + height, state);
   }

   public static boolean litCampfire(class_2680 state) {
      return state.method_26204() instanceof class_3922 && (Boolean)state.method_11654(class_3922.field_17352);
   }

   public static boolean enters(class_1922 level, class_2338 feet, double head) {
      return enters(level, feet, head, level.method_8320(feet));
   }

   public static boolean enters(class_1922 level, class_2338 feet, double head, class_2680 feetState) {
      if (!passable(level, feet, feetState)) {
         return false;
      } else {
         for (int y = feet.method_10264() + 1; y < head; y++) {
            class_2338 cell = new class_2338(feet.method_10263(), y, feet.method_10260());
            class_2680 state = level.method_8320(cell);
            if (hurts(state) || burning(level, cell)) {
               return false;
            }

            if (!wet(level, cell) && !state.method_26227().method_15769()) {
               return false;
            }

            if (!openableDoor(state) && !state.method_26164(class_3481.field_22414) && bottom(level, cell, state) < head - y) {
               return false;
            }
         }

         return true;
      }
   }

   public static double footHeight(class_1922 level, class_2338 feet) {
      return footHeight(level, feet, level.method_8320(feet));
   }

   public static double footHeight(class_1922 level, class_2338 feet, class_2680 state) {
      double inside = top(level, feet, state);
      if (inside > 0.0 && inside < 0.99) {
         return feet.method_10264() + inside;
      } else {
         double under = top(level, feet.method_10074());
         return under > 1.0 ? feet.method_10264() + (under - 1.0) : feet.method_10264();
      }
   }

   public static boolean supported(class_1922 level, class_2338 feet) {
      return supported(level, feet, level.method_8320(feet));
   }

   public static boolean unknown(class_2680 state) {
      return state.method_27852(class_2246.field_10499);
   }

   public static boolean supported(class_1922 level, class_2338 feet, class_2680 state) {
      return holds(level, feet, state) && top(level, feet, state) < 0.99
         ? !drowned(level, feet, state)
         : holds(level, feet.method_10074()) && top(level, feet.method_10074()) >= 0.99;
   }

   private static boolean drowned(class_1922 level, class_2338 feet, class_2680 state) {
      class_2338 above = feet.method_10084();
      class_3610 water = level.method_8316(above);
      return !water.method_15767(class_3486.field_15517) ? false : 1.0 + water.method_15763(level, above) - top(level, feet, state) > 0.4;
   }

   private static boolean holds(class_1922 level, class_2338 pos) {
      return holds(level, pos, level.method_8320(pos));
   }

   private static boolean holds(class_1922 level, class_2338 pos, class_2680 state) {
      if (unknown(state)) {
         return false;
      } else if (state.method_26215() || hurts(state) || burns(state)) {
         return false;
      } else if (!wet(level, pos) && !state.method_26227().method_15769()) {
         return false;
      } else {
         return state.method_26164(class_3481.field_22414) ? false : top(level, pos, state) > 0.0;
      }
   }

   public static boolean clearBand(class_1922 level, class_2338 column, double low, double high) {
      for (int y = (int)Math.floor(low); y <= (int)Math.floor(high); y++) {
         if (intrudes(level, new class_2338(column.method_10263(), y, column.method_10260()), low, high)) {
            return false;
         }
      }

      return true;
   }

   public static boolean intrudes(class_1922 level, class_2338 cell, double low, double high) {
      class_2680 state = level.method_8320(cell);
      if (state.method_26215()) {
         return false;
      } else if (hurts(state) || burning(level, cell)) {
         return true;
      } else if (!wet(level, cell) && !state.method_26227().method_15769()) {
         return true;
      } else {
         return state.method_26164(class_3481.field_22414)
            ? false
            : cell.method_10264() + bottom(level, cell, state) < high && cell.method_10264() + top(level, cell, state) > low;
      }
   }

   public static class_2338 footing(class_1922 level, class_2338 pos, double height) {
      for (int drop = 0; drop <= 2; drop++) {
         class_2338 cell = pos.method_10087(drop);
         if (standable(level, cell, height)) {
            return cell;
         }
      }

      return pos;
   }

   public static boolean standable(class_1922 level, class_2338 feet, double height) {
      return standable(level, feet, height, level.method_8320(feet));
   }

   public static boolean standable(class_1922 level, class_2338 feet, double height, class_2680 state) {
      if (climbable(state) && !hanging(level, feet)) {
         return fits(level, feet, height, state);
      } else if (wet(state)) {
         return !wet(level, feet.method_10084())
            ? fits(level, feet, height, state)
            : Moves.ВОДА_ЧИНИТЬ && подСтруёй(level, feet, state) && fits(level, feet, height, state);
      } else {
         return fits(level, feet, height, state) && supported(level, feet, state);
      }
   }

   public static boolean подСтруёй(class_1922 level, class_2338 feet, class_2680 state) {
      class_3610 тут = state.method_26227();
      if (тут.method_15767(class_3486.field_15517) && !тут.method_15771()) {
         class_3610 над = level.method_8316(feet.method_10084());
         if (над.method_15767(class_3486.field_15517) && !над.method_15771()) {
            class_2338 низ = feet.method_10074();
            class_2680 пол = level.method_8320(низ);
            return !wet(пол) && holds(level, низ, пол) && top(level, низ, пол) >= 0.99;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean wet(class_1922 level, class_2338 pos) {
      return level.method_8316(pos).method_15767(class_3486.field_15517);
   }

   public static boolean wet(class_2680 state) {
      return state.method_26227().method_15767(class_3486.field_15517);
   }

   public static boolean flowing(class_1922 level, class_2338 pos) {
      class_243 flow = sweep(level, pos);
      return flow.field_1352 * flow.field_1352 + flow.field_1350 * flow.field_1350 > 0.0025000000000000005;
   }

   public static class_243 sweep(class_1922 level, class_2338 pos) {
      class_3610 fluid = level.method_8316(pos);
      if (fluid.method_15767(class_3486.field_15517) && !fluid.method_15771()) {
         class_243 flow = fluid.method_15758(level, pos);
         return new class_243(flow.field_1352, 0.0, flow.field_1350);
      } else {
         return class_243.field_1353;
      }
   }

   public static boolean burning(class_1922 level, class_2338 pos) {
      return level.method_8316(pos).method_15767(class_3486.field_15518);
   }

   public static boolean surface(class_1922 level, class_2338 pos) {
      return wet(level, pos) && !wet(level, pos.method_10084());
   }

   public static boolean pocket(class_1922 level, class_2338 feet) {
      if (!(level.method_8320(feet).method_26204() instanceof class_2323)) {
         return false;
      } else if (wet(level, feet.method_10086(2))) {
         return true;
      } else {
         int around = 0;

         for (class_2350 side : class_2353.field_11062) {
            if (wet(level, feet.method_10093(side))) {
               around++;
            }
         }

         return around >= 3;
      }
   }

   public static boolean natural(class_2680 state) {
      return state.method_26164(class_3481.field_29822)
         || state.method_26164(class_3481.field_15466)
         || state.method_26164(class_3481.field_25806)
         || state.method_26164(class_3481.field_25807)
         || state.method_26164(class_3481.field_15503)
         || state.method_26164(class_3481.field_29823)
         || state.method_27852(class_2246.field_10255)
         || state.method_27852(class_2246.field_10460);
   }

   public static boolean leaky(class_1922 level, class_2338 pos, class_2680 state) {
      if (state.method_27852(class_2246.field_10295) || state.method_26204() instanceof class_2384) {
         return true;
      } else if (sides(level, pos)) {
         return true;
      } else {
         class_2338 up = pos.method_10084();

         for (int i = 0; i < 32 && level.method_8320(up).method_26204() instanceof class_2346; i++) {
            if (sides(level, up)) {
               return true;
            }

            up = up.method_10084();
         }

         if (!(level.method_8320(up).method_26204() instanceof class_2323)) {
            return leaks(level, up, true);
         } else {
            class_2338 top = up.method_10084();
            return sides(level, up) || sides(level, top) || leaks(level, top.method_10084(), true);
         }
      }
   }

   private static boolean sides(class_1922 level, class_2338 pos) {
      return leaks(level, pos.method_10078(), false)
         || leaks(level, pos.method_10067(), false)
         || leaks(level, pos.method_10072(), false)
         || leaks(level, pos.method_10095(), false);
   }

   private static boolean leaks(class_1922 level, class_2338 pos, boolean above) {
      class_2680 state = level.method_8320(pos);
      if (!above && state.method_26204() instanceof class_2346 && class_2346.method_10128(level.method_8320(pos.method_10074()))) {
         return true;
      } else {
         class_3610 fluid = state.method_26227();
         if (fluid.method_15769()) {
            return false;
         } else {
            return !above && !fluid.method_15771() ? level.method_8316(pos.method_10074()).method_15769() : true;
         }
      }
   }

   public static boolean climbable(class_1922 level, class_2338 pos) {
      return climbable(level.method_8320(pos));
   }

   public static boolean slippery(class_1922 level, class_2338 feet) {
      return level.method_8320(feet.method_10074()).method_26204().method_9499() > 0.61;
   }

   public static boolean climbable(class_2680 state) {
      return state.method_26164(class_3481.field_22414);
   }

   public static boolean climbTop(class_1922 level, class_2338 pos) {
      return climbSafe(level, pos) && !climbable(level, pos.method_10084());
   }

   public static boolean climbFoot(class_1922 level, class_2338 pos) {
      return climbSafe(level, pos) && !climbable(level, pos.method_10074());
   }

   public static boolean climbSafe(class_1922 level, class_2338 pos) {
      return climbable(level, pos) && !hanging(level, pos);
   }

   public static boolean hanging(class_1922 level, class_2338 pos) {
      class_2338 foot = pos;

      for (int i = 0; i < 64 && climbable(level, foot.method_10074()); i++) {
         foot = foot.method_10074();
      }

      for (int depth = 0; depth <= 3; depth++) {
         class_2338 feet = foot.method_10087(depth);
         class_2680 state = level.method_8320(feet);
         if (wet(state) || supported(level, feet, state)) {
            return false;
         }
      }

      return true;
   }

   public static class_2338 support(class_1922 level, class_2338 feet) {
      return holds(level, feet) ? feet : feet.method_10074();
   }

   public static double edgeHeight(class_1922 level, class_2338 pos, class_2350 from) {
      class_2680 state = level.method_8320(pos);
      if (state.method_26215()) {
         return 0.0;
      } else {
         class_265 shape = state.method_26220(level, pos);
         if (shape.method_1110()) {
            return 0.0;
         } else {
            double highest = 0.0;
            boolean reaches = false;

            for (class_238 box : shape.method_1090()) {
               if (touches(box, from)) {
                  reaches = true;
                  highest = Math.max(highest, box.field_1325);
               }
            }

            return reaches ? highest : shape.method_1105(class_2351.field_11052);
         }
      }
   }

   public static double supportReach(class_1922 level, class_2338 pos, double ux, double uz, double top) {
      class_2680 state = level.method_8320(pos);
      if (state.method_26215()) {
         return 0.0;
      } else {
         class_265 shape = state.method_26220(level, pos);
         if (shape.method_1110()) {
            return 0.0;
         } else {
            double furthest = 0.0;

            for (class_238 box : shape.method_1090()) {
               if (!(box.field_1325 < top - 1.0E-4)) {
                  double x = (ux > 0.0 ? box.field_1320 : box.field_1323) - 0.5;
                  double z = (uz > 0.0 ? box.field_1324 : box.field_1321) - 0.5;
                  furthest = Math.max(furthest, x * ux + z * uz);
               }
            }

            return furthest;
         }
      }
   }

   public static double footingReach(class_1922 level, class_2338 feet, double ux, double uz) {
      class_2338 stands = support(level, feet);
      double top = footHeight(level, feet) - stands.method_10264();
      return supportReach(level, stands, ux, uz, top);
   }

   public static double supportReach(class_1922 level, class_2338 pos, double ux, double uz) {
      class_2680 state = level.method_8320(pos);
      if (state.method_26215()) {
         return 0.0;
      } else {
         class_265 shape = state.method_26220(level, pos);
         return shape.method_1110() ? 0.0 : supportReach(level, pos, ux, uz, shape.method_1105(class_2351.field_11052));
      }
   }

   private static boolean touches(class_238 box, class_2350 side) {
      double edge = 1.0E-4;

      return switch (side) {
         case field_11043 -> box.field_1321 <= edge;
         case field_11035 -> box.field_1324 >= 1.0 - edge;
         case field_11039 -> box.field_1323 <= edge;
         case field_11034 -> box.field_1320 >= 1.0 - edge;
         default -> true;
      };
   }

   static double top(class_1922 level, class_2338 pos) {
      return top(level, pos, level.method_8320(pos));
   }

   private static double top(class_1922 level, class_2338 pos, class_2680 state) {
      if (state.method_26215()) {
         return 0.0;
      } else {
         class_265 shape = state.method_26220(level, pos);
         return shape.method_1110() ? 0.0 : shape.method_1105(class_2351.field_11052);
      }
   }

   private static double bottom(class_1922 level, class_2338 pos, class_2680 state) {
      if (state.method_26215()) {
         return Double.MAX_VALUE;
      } else {
         class_265 shape = state.method_26220(level, pos);
         return shape.method_1110() ? Double.MAX_VALUE : shape.method_1091(class_2351.field_11052);
      }
   }

   public static boolean openableDoor(class_2680 state) {
      return state.method_26204() instanceof class_2323 && class_2323.method_24796(state);
   }

   public static boolean door(class_1922 level, class_2338 pos) {
      return level.method_8320(pos).method_26204() instanceof class_2323;
   }

   public static boolean openableGate(class_2680 state) {
      return state.method_26204() instanceof class_2349;
   }

   public static boolean shutGate(class_1922 level, class_2338 pos) {
      class_2680 state = level.method_8320(pos);
      return openableGate(state) && !(Boolean)state.method_11654(class_2349.field_11026);
   }

   public static class_2338 mechPos(class_1922 level, class_2338 door, class_2338 from) {
      if (!door(level, door)) {
         return null;
      } else {
         class_2338 found = null;
         int best = 3;

         for (int dy = 0; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if (dx != 0 || dz != 0) {
                     class_2338 cell = door.method_10069(dx, dy, dz);
                     if (onSide(cell, from)) {
                        int rank = rank(level.method_8320(cell));
                        if ((rank != 0 || cell.equals(from)) && rank < best) {
                           best = rank;
                           found = cell;
                        }
                     }
                  }
               }
            }
         }

         return found;
      }
   }

   private static int rank(class_2680 state) {
      if (state.method_26204() instanceof class_2231) {
         return 0;
      } else if (state.method_26204() instanceof class_2401) {
         return 1;
      } else {
         return state.method_26204() instanceof class_2269 ? 2 : 3;
      }
   }

   public static boolean tntBelow(class_1922 level, class_2338 plate) {
      for (int dy = 1; dy <= 3; dy++) {
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (level.method_8320(plate.method_10069(dx, -dy, dz)).method_27852(class_2246.field_10375)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean plate(class_2680 state) {
      return state.method_26204() instanceof class_2231;
   }

   private static boolean onSide(class_2338 mech, class_2338 from) {
      int dy = mech.method_10264() - from.method_10264();
      return Math.abs(mech.method_10263() - from.method_10263()) <= 1 && Math.abs(mech.method_10260() - from.method_10260()) <= 1 && dy >= 0 && dy <= 1;
   }

   public static boolean mechNear(class_1922 level, class_2338 door) {
      if (!door(level, door)) {
         return false;
      } else {
         for (int dy = 0; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  if ((dx != 0 || dz != 0) && mechanism(level.method_8320(door.method_10069(dx, dy, dz)))) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static boolean mechanism(class_2680 state) {
      return state.method_26204() instanceof class_2231 || state.method_26204() instanceof class_2269 || state.method_26204() instanceof class_2401;
   }

   public static class_2338 doorTwin(class_1922 level, class_2338 pos) {
      class_2680 state = level.method_8320(pos);
      if (!(state.method_26204() instanceof class_2323)) {
         return null;
      } else {
         return state.method_11654(class_2323.field_10946) == class_2756.field_12607 ? pos.method_10084() : pos.method_10074();
      }
   }

   public static boolean shut(class_2680 state) {
      return state.method_26204() instanceof class_2323 && !(Boolean)state.method_11654(class_2323.field_10945);
   }

   public static boolean doorBars(class_1922 level, class_2338 cell, class_2350 side, boolean entering, double width) {
      class_2680 state = level.method_8320(cell);
      if (!(state.method_26204() instanceof class_2323)) {
         return false;
      } else {
         class_265 shape = state.method_26220(level, cell);
         if (shape.method_1110()) {
            return false;
         } else {
            double half = width / 2.0;
            class_2351 aside = side.method_10170().method_10166();
            if (!(shape.method_1105(aside) <= 0.5 - half) && !(shape.method_1091(aside) >= 0.5 + half)) {
               class_2351 along = side.method_10166();
               boolean forward = side.method_10171() == class_2352.field_11056;
               boolean low = entering == forward;
               double from = low ? 0.0 : 0.5 - half;
               double to = low ? 0.5 + half : 1.0;
               return shape.method_1105(along) > from && shape.method_1091(along) < to;
            } else {
               return false;
            }
         }
      }
   }

   public static boolean narrow(class_1922 level, class_2338 pos) {
      class_2680 state = level.method_8320(pos);
      if (state.method_26215()) {
         return false;
      } else {
         class_265 shape = state.method_26220(level, pos);
         if (shape.method_1110()) {
            return false;
         } else {
            double wide = shape.method_1105(class_2351.field_11048) - shape.method_1091(class_2351.field_11048);
            double deep = shape.method_1105(class_2351.field_11051) - shape.method_1091(class_2351.field_11051);
            return Math.min(wide, deep) < 0.5;
         }
      }
   }

   public static boolean uneven(class_1922 level, class_2338 pos) {
      class_2680 state = level.method_8320(pos);
      if (state.method_26215()) {
         return false;
      } else {
         class_265 shape = state.method_26220(level, pos);
         if (shape.method_1110()) {
            return false;
         } else {
            double high = shape.method_1105(class_2351.field_11052);

            for (class_238 part : shape.method_1090()) {
               if (part.field_1325 < high - 1.0E-6) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   private static boolean hurts(class_2680 state) {
      return state.method_27852(class_2246.field_10343)
         || state.method_27852(class_2246.field_28682)
         || state.method_27852(class_2246.field_16999)
         || state.method_27852(class_2246.field_27879)
         || state.method_27852(class_2246.field_10036)
         || state.method_27852(class_2246.field_22089)
         || state.method_27852(class_2246.field_10027)
         || state.method_27852(class_2246.field_10316)
         || state.method_27852(class_2246.field_10422)
         || state.method_27852(class_2246.field_28048);
   }

   public static boolean ранит(class_1922 level, class_2338 cell) {
      class_2680 state = level.method_8320(cell);
      return !state.method_26215() && (hurts(state) || burning(level, cell));
   }

   private static boolean burns(class_2680 state) {
      return state.method_27852(class_2246.field_10092)
         || state.method_27852(class_2246.field_17350)
         || state.method_27852(class_2246.field_23860)
         || state.method_27852(class_2246.field_10029)
         || state.method_27852(class_2246.field_21211);
   }
}
