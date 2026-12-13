package net.donila.friend.move;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class Snapshot implements net.minecraft.world.level.BlockGetter {
   private static final net.minecraft.world.level.block.state.BlockState AIR = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
   private static final net.minecraft.world.level.block.state.BlockState UNKNOWN = net.minecraft.world.level.block.Blocks.BARRIER.defaultBlockState();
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
   private record ChunkCopy(net.minecraft.world.level.chunk.LevelChunkSection[] sections, int[] tops) {}

   private static ChunkCopy copy(net.minecraft.world.level.chunk.LevelChunk chunk) {
      net.minecraft.world.level.chunk.LevelChunkSection[] live = chunk.getSections();
      net.minecraft.world.level.chunk.LevelChunkSection[] sections = new net.minecraft.world.level.chunk.LevelChunkSection[live.length];
      for (int i = 0; i < live.length; i++) {
         net.minecraft.world.level.chunk.LevelChunkSection section = live[i];
         if (section != null && !section.hasOnlyAir()) {
            sections[i] = new net.minecraft.world.level.chunk.LevelChunkSection(section.getStates().copy(), section.getBiomes().recreate());
         }
      }
      int[] tops = new int[256];
      for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
         tops[z * 16 + x] = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
      }
      return new ChunkCopy(sections, tops);
   }

   public boolean ultraWarm() {
      return this.ultraWarm;
   }

   public net.minecraft.world.level.chunk.LevelChunkSection section(int sectionX, int sectionY, int sectionZ) {
      ChunkCopy chunk = this.chunkAt(sectionX, sectionZ);
      if (chunk == null) {
         return null;
      } else {
         net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.sections();
         int index = sectionY - (this.minY >> 4);
         if (index >= 0 && index < sections.length) {
            net.minecraft.world.level.chunk.LevelChunkSection section = sections[index];
            return section != null && !section.hasOnlyAir() ? section : null;
         } else {
            return null;
         }
      }
   }

   public static Snapshot around(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos centre, int radius) {
      int fromX = centre.getX() - radius >> 4;
      int toX = centre.getX() + radius >> 4;
      int fromZ = centre.getZ() - radius >> 4;
      int toZ = centre.getZ() + radius >> 4;
      Map<Long, ChunkCopy> taken = new HashMap<>();

      for (int x = fromX; x <= toX; x++) {
         for (int z = fromZ; z <= toZ; z++) {
            net.minecraft.world.level.chunk.ChunkAccess chunk = level.getChunkSource().getChunk(x, z, false);
            if (chunk instanceof net.minecraft.world.level.chunk.LevelChunk full) {
               taken.put(key(x, z), copy(full));
            }
         }
      }

      return new Snapshot(taken, level.getMinY(), level.getHeight(), level.environmentAttributes().getDimensionValue(net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES));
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

   public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos pos) {
      int y = pos.getY();
      if (y >= this.minY && y < this.minY + this.height) {
         ChunkCopy chunk = this.chunkAt(pos.getX() >> 4, pos.getZ() >> 4);
         if (chunk == null) {
            this.unknown++;
            return UNKNOWN;
         } else {
            net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.sections();
            int index = (y - this.minY) >> 4;
            if (index >= 0 && index < sections.length) {
               net.minecraft.world.level.chunk.LevelChunkSection section = sections[index];
               return section != null && !section.hasOnlyAir() ? section.getBlockState(pos.getX() & 15, y & 15, pos.getZ() & 15) : AIR;
            } else {
               return AIR;
            }
         }
      } else {
         return AIR;
      }
   }

   public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos pos) {
      return this.getBlockState(pos).getFluidState();
   }

   public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos pos) {
      return null;
   }

   public int getMinY() {
      return this.minY;
   }

   public int getHeight() {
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
