package net.donila.friend.move;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2791;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_3612;
import net.minecraft.class_4076;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;

public final class Heat implements Hazard {
   public static final int REACH = 3;
   public static final int MARGIN = 5;
   public static final int COLD = 6;
   private static final int AHEAD_TICKS = 60;
   private static final double[] TOLL = new double[]{100.0, 20.0, 8.0, 3.0};
   public static final Heat NONE = new Heat(null, null, false);
   private static final Predicate<class_2680> HOT = Heat::hot;
   private static final byte[] COLD_FIELD = new byte[0];
   private static final long[] NOTHING = new long[0];
   private final class_1922 level;
   private final Heat.Sections sections;
   private final int dropOff;
   private final int steps;
   private final Map<Long, long[]> sources = new HashMap<>();
   private final Set<Long> future = new HashSet<>();
   private final Map<Long, byte[]> fields = new HashMap<>();

   private Heat(class_1922 level, Heat.Sections sections, boolean ultraWarm) {
      this.level = level;
      this.sections = sections;
      this.dropOff = ultraWarm ? 1 : 2;
      this.steps = Math.max(1, 60 / (ultraWarm ? 10 : 30));
   }

   public static Heat of(class_1922 level) {
      if (level instanceof Snapshot snapshot) {
         return new Heat(level, snapshot::section, snapshot.ultraWarm());
      } else {
         return level instanceof class_1937 live && !live.method_8608()
            ? new Heat(level, (x, y, z) -> section(live, x, y, z), live.method_75728().method_75694(net.minecraft.class_12206.field_63755))
            : NONE;
      }
   }

   private static class_2826 section(class_1937 level, int sectionX, int sectionY, int sectionZ) {
      class_2791 chunk = level.method_8398().method_12126(sectionX, sectionZ, false);
      if (!(chunk instanceof class_2818 full)) {
         return null;
      } else {
         class_2826[] all = full.method_12006();
         int index = full.method_31603(sectionY);
         if (index >= 0 && index < all.length) {
            class_2826 section = all[index];
            return section != null && !section.method_38292() ? section : null;
         } else {
            return null;
         }
      }
   }

   private static boolean hot(class_2680 state) {
      return state.method_26227().method_15767(class_3486.field_15518)
         || state.method_27852(class_2246.field_10036)
         || state.method_27852(class_2246.field_22089);
   }

   public int at(class_2338 pos) {
      if (this.sections == null) {
         return 6;
      } else {
         byte[] field = this.field(pos.method_10263() >> 4, pos.method_10264() >> 4, pos.method_10260() >> 4);
         return field == COLD_FIELD ? 6 : field[index(pos.method_10263() & 15, pos.method_10264() & 15, pos.method_10260() & 15)];
      }
   }

   @Override
   public int body(class_2338 feet) {
      return Math.min(this.at(feet), this.at(feet.method_10084()));
   }

   @Override
   public double toll(class_2338 feet, double walkCost) {
      int heat = this.body(feet);
      return heat > 3 ? 0.0 : TOLL[heat] * walkCost;
   }

   private static int index(int x, int y, int z) {
      return y << 8 | z << 4 | x;
   }

   private byte[] field(int sectionX, int sectionY, int sectionZ) {
      long key = class_4076.method_18685(sectionX, sectionY, sectionZ);
      byte[] known = this.fields.get(key);
      if (known != null) {
         return known;
      } else {
         int pad = 6;
         int size = 16 + 2 * pad;
         int baseX = (sectionX << 4) - pad;
         int baseY = (sectionY << 4) - pad;
         int baseZ = (sectionZ << 4) - pad;
         byte[] far = null;
         byte[] open = null;
         IntArrayList[] wave = null;

         for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -1; dz <= 1; dz++) {
                  for (long packed : this.sources(sectionX + dx, sectionY + dy, sectionZ + dz)) {
                     int x = class_2338.method_10061(packed) - baseX;
                     int y = class_2338.method_10071(packed) - baseY;
                     int z = class_2338.method_10083(packed) - baseZ;
                     if (x >= 0 && y >= 0 && z >= 0 && x < size && y < size && z < size) {
                        if (far == null) {
                           far = new byte[size * size * size];
                           open = new byte[far.length];
                           Arrays.fill(far, (byte)6);
                           wave = new IntArrayList[6];

                           for (int i = 0; i <= 5; i++) {
                              wave[i] = new IntArrayList();
                           }
                        }

                        int start = this.future.contains(packed) ? 1 : 0;
                        int i = (y * size + z) * size + x;
                        if (start < far[i]) {
                           far[i] = (byte)start;
                           wave[start].add(i);
                        }
                     }
                  }
               }
            }
         }

         if (far == null) {
            this.fields.put(key, COLD_FIELD);
            return COLD_FIELD;
         } else {
            class_2339 cell = new class_2339();

            for (int level = 0; level < 5; level++) {
               IntArrayList now = wave[level];

               for (int k = 0; k < now.size(); k++) {
                  int i = now.getInt(k);
                  if (far[i] == level) {
                     int x = i % size;
                     int z = i / size % size;
                     int y = i / (size * size);

                     for (int ox = -1; ox <= 1; ox++) {
                        for (int oy = -1; oy <= 1; oy++) {
                           for (int oz = -1; oz <= 1; oz++) {
                              int nx = x + ox;
                              int ny = y + oy;
                              int nz = z + oz;
                              if (nx >= 0 && ny >= 0 && nz >= 0 && nx < size && ny < size && nz < size) {
                                 int n = (ny * size + nz) * size + nx;
                                 if (far[n] > level + 1) {
                                    if (open[n] == 0) {
                                       cell.method_10103(baseX + nx, baseY + ny, baseZ + nz);
                                       class_2680 state = this.level.method_8320(cell);
                                       open[n] = (byte)(state.method_26220(this.level, cell).method_1110() ? 1 : 2);
                                    }

                                    if (open[n] == 1) {
                                       far[n] = (byte)(level + 1);
                                       wave[level + 1].add(n);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            byte[] field = null;

            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  for (int x = 0; x < 16; x++) {
                     byte heat = far[((y + pad) * size + z + pad) * size + x + pad];
                     if (heat < 6) {
                        if (field == null) {
                           field = new byte[4096];
                           Arrays.fill(field, (byte)6);
                        }

                        field[index(x, y, z)] = heat;
                     }
                  }
               }
            }

            byte[] made = field == null ? COLD_FIELD : field;
            this.fields.put(key, made);
            return made;
         }
      }
   }

   private long[] sources(int sectionX, int sectionY, int sectionZ) {
      long key = class_4076.method_18685(sectionX, sectionY, sectionZ);
      long[] known = this.sources.get(key);
      if (known != null) {
         return known;
      } else {
         class_2826 section = this.sections.at(sectionX, sectionY, sectionZ);
         if (section != null && section.method_19523(HOT)) {
            LongArrayList found = new LongArrayList();
            List<Heat.Flow> flows = new ArrayList<>();
            int baseX = sectionX << 4;
            int baseY = sectionY << 4;
            int baseZ = sectionZ << 4;
            class_2339 cell = new class_2339();

            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  for (int x = 0; x < 16; x++) {
                     class_2680 state = section.method_12254(x, y, z);
                     if (hot(state)) {
                        cell.method_10103(baseX + x, baseY + y, baseZ + z);
                        class_3610 fluid = state.method_26227();
                        if (!fluid.method_15767(class_3486.field_15518)) {
                           found.add(cell.method_10063());
                        } else if (!this.buried(cell)) {
                           found.add(cell.method_10063());
                           flows.add(new Heat.Flow(cell.method_10062(), fluid.method_15771() ? 8 : fluid.method_15761(), fluid.method_15771()));
                        }
                     }
                  }
               }
            }

            this.spread(flows, found);
            long[] made = found.toLongArray();
            this.sources.put(key, made);
            return made;
         } else {
            this.sources.put(key, NOTHING);
            return NOTHING;
         }
      }
   }

   private boolean buried(class_2338 cell) {
      for (class_2350 side : class_2350.values()) {
         if (!this.level.method_8316(cell.method_10093(side)).method_15767(class_3486.field_15518)) {
            return false;
         }
      }

      return true;
   }

   private void spread(List<Heat.Flow> flows, LongArrayList found) {
      Set<Long> seen = new HashSet<>();
      List<Heat.Flow> frontier = flows;

      for (int step = 0; step < this.steps && !frontier.isEmpty(); step++) {
         List<Heat.Flow> next = new ArrayList<>();
         Iterator var7 = frontier.iterator();

         label44:
         while (true) {
            if (var7.hasNext()) {
               Heat.Flow flow = (Heat.Flow)var7.next();
               class_2338 below = flow.pos().method_10074();
               boolean falls = this.holds(below);
               if (falls) {
                  this.reach(below, 8, seen, found, next);
               }

               if (falls && !flow.source()) {
                  continue;
               }

               int left = flow.amount() - this.dropOff;
               if (left <= 0) {
                  continue;
               }

               Iterator var12 = class_2353.field_11062.iterator();

               while (true) {
                  if (!var12.hasNext()) {
                     continue label44;
                  }

                  class_2350 side = (class_2350)var12.next();
                  class_2338 aside = flow.pos().method_10093(side);
                  if (this.holds(aside)) {
                     this.reach(aside, left, seen, found, next);
                  }
               }
            }

            frontier = next;
            break;
         }
      }
   }

   private void reach(class_2338 pos, int amount, Set<Long> seen, LongArrayList found, List<Heat.Flow> next) {
      long packed = pos.method_10063();
      if (seen.add(packed)) {
         found.add(packed);
         this.future.add(packed);
         next.add(new Heat.Flow(pos, amount, false));
      }
   }

   private boolean holds(class_2338 pos) {
      class_2680 state = this.level.method_8320(pos);
      return !state.method_26227().method_15769() ? false : state.method_26188(class_3612.field_15908);
   }

   private record Flow(class_2338 pos, int amount, boolean source) {
   }

   @FunctionalInterface
   private interface Sections {
      class_2826 at(int var1, int var2, int var3);
   }
}
