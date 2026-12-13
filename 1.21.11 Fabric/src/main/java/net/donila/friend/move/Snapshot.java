package net.donila.friend.move;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2791;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3610;
import net.minecraft.class_2902.class_2903;

public final class Snapshot implements class_1922 {
   private static final class_2680 AIR = class_2246.field_10124.method_9564();
   private static final class_2680 UNKNOWN = class_2246.field_10499.method_9564();
   private final Map<Long, ChunkCopy> chunks;
   private final int minY;
   private final int height;
   private final boolean ultraWarm;
   private int unknown;
   private ChunkCopy recent;
   private long recentKey = Long.MIN_VALUE;

   private Snapshot(Map<Long, ChunkCopy> chunks, int minY, int height, boolean ultraWarm) {
      this.chunks = chunks;
      this.minY = minY;
      this.height = height;
      this.ultraWarm = ultraWarm;
   }

   // Copy palettes and heights while on the world-owning thread. Never retain a live chunk.
   private record ChunkCopy(class_2826[] sections, int[] tops) {}

   private static ChunkCopy copy(class_2818 chunk) {
      class_2826[] live = chunk.method_12006();
      class_2826[] sections = new class_2826[live.length];
      for (int i = 0; i < live.length; i++) {
         class_2826 section = live[i];
         if (section != null && !section.method_38292()) {
            sections[i] = new class_2826(section.method_12265().method_39957(), section.method_38294().method_44350());
         }
      }
      int[] tops = new int[256];
      for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
         tops[z * 16 + x] = chunk.method_12005(class_2903.field_13203, x, z) + 1;
      }
      return new ChunkCopy(sections, tops);
   }

   public boolean ultraWarm() {
      return this.ultraWarm;
   }

   public class_2826 section(int sectionX, int sectionY, int sectionZ) {
      ChunkCopy chunk = this.chunkAt(sectionX, sectionZ);
      if (chunk == null) {
         return null;
      } else {
         class_2826[] sections = chunk.sections();
         int index = sectionY - (this.minY >> 4);
         if (index >= 0 && index < sections.length) {
            class_2826 section = sections[index];
            return section != null && !section.method_38292() ? section : null;
         } else {
            return null;
         }
      }
   }

   public static Snapshot around(class_1937 level, class_2338 centre, int radius) {
      int fromX = centre.method_10263() - radius >> 4;
      int toX = centre.method_10263() + radius >> 4;
      int fromZ = centre.method_10260() - radius >> 4;
      int toZ = centre.method_10260() + radius >> 4;
      Map<Long, ChunkCopy> taken = new HashMap<>();

      for (int x = fromX; x <= toX; x++) {
         for (int z = fromZ; z <= toZ; z++) {
            class_2791 chunk = level.method_8398().method_12126(x, z, false);
            if (chunk instanceof class_2818 full) {
               taken.put(key(x, z), copy(full));
            }
         }
      }

      return new Snapshot(taken, level.method_31607(), level.method_31605(), level.method_75728().method_75694(net.minecraft.class_12206.field_63755));
   }

   public int unknown() {
      return this.unknown;
   }

   public int size() {
      return this.chunks.size();
   }

   private static long key(int chunkX, int chunkZ) {
      return (long)chunkX << 32 ^ chunkZ & 4294967295L;
   }

   public class_2680 method_8320(class_2338 pos) {
      int y = pos.method_10264();
      if (y >= this.minY && y < this.minY + this.height) {
         ChunkCopy chunk = this.chunkAt(pos.method_10263() >> 4, pos.method_10260() >> 4);
         if (chunk == null) {
            this.unknown++;
            return UNKNOWN;
         } else {
            class_2826[] sections = chunk.sections();
            int index = (y - this.minY) >> 4;
            if (index >= 0 && index < sections.length) {
               class_2826 section = sections[index];
               return section != null && !section.method_38292() ? section.method_12254(pos.method_10263() & 15, y & 15, pos.method_10260() & 15) : AIR;
            } else {
               return AIR;
            }
         }
      } else {
         return AIR;
      }
   }

   public class_3610 method_8316(class_2338 pos) {
      return this.method_8320(pos).method_26227();
   }

   public class_2586 method_8321(class_2338 pos) {
      return null;
   }

   public int method_31607() {
      return this.minY;
   }

   public int method_31605() {
      return this.height;
   }

   public int top(int x, int z) {
      ChunkCopy chunk = this.chunkAt(x >> 4, z >> 4);
      return chunk == null ? Integer.MIN_VALUE : chunk.tops()[(z & 15) * 16 + (x & 15)];
   }

   private ChunkCopy chunkAt(int chunkX, int chunkZ) {
      long want = key(chunkX, chunkZ);
      if (want == this.recentKey) {
         return this.recent;
      } else {
         ChunkCopy found = this.chunks.get(want);
         this.recentKey = want;
         this.recent = found;
         return found;
      }
   }
}
