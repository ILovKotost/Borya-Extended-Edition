package net.donila.friend.client;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.List;
import java.util.Locale;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeZones;
import net.donila.friend.home.PlacedAsk;
import net.donila.friend.home.PlacedMarks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;

@Environment(EnvType.CLIENT)
public final class PlacedRenderer {
   private static final int ОКРЕСТ = 48;
   private static final int КАЖДЫЕ = 20;
   private static final float[] ЦВЕТ = new float[]{1.0F, 0.78F, 0.25F};
   private static int режим;
   private static int ждать;
   private static LongOpenHashSet клетки = new LongOpenHashSet();
   private static int[] рёбра = new int[0];
   private static List<HomeZones.Зона> зоны = List.of();

   private PlacedRenderer() {
   }

   public static int toggle() {
      режим = (режим + 1) % 3;
      ждать = 0;
      if (режим == 0) {
         forget();
      }

      return режим;
   }

   public static void forget() {
      клетки = new LongOpenHashSet();
      рёбра = new int[0];
      зоны = List.of();
   }

   public static void tick(net.minecraft.client.Minecraft client) {
      if (режим != 0 && client.player != null && client.getConnection() != null) {
         if (--ждать <= 0) {
            ждать = 20;
            ClientPlayNetworking.send(new PlacedAsk(48));
         }
      }
   }

   public static void accept(PlacedMarks marks) {
      if (режим != 0) {
         LongOpenHashSet новые = new LongOpenHashSet(marks.cells());
         if (!новые.equals(клетки)) {
            клетки = новые;
            рёбра = контур(новые);
         }
      }
   }

   public static void accept(HomeZones оценки) {
      if (режим != 0) {
         зоны = оценки.зоны();
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         if (режим == 2 && client.player != null) {
            HomeZones.Зона здесь = где(client.player.getX(), client.player.getZ());
            client.player
               .sendOverlayMessage(
                  net.minecraft.network.chat.Component.literal(
                     здесь == null
                        ? "[дом] зон рядом нет"
                        : String.format(
                              Locale.ROOT,
                              "[дом] %.0f%%, %s — %s%s",
                              здесь.вероятность() * 100.0,
                              HomeGuess.ступень(здесь.вероятность()).слово,
                              HomeGuess.словами(здесь.улики()),
                              HomeGuess.материалом(здесь.доли()).isEmpty() ? "" : "; " + HomeGuess.материалом(здесь.доли())
                           )
                           + (здесь.природные() < 0.05F ? "" : String.format(Locale.ROOT, "; стены природные %.0f%%", здесь.природные() * 100.0F))
                           + (здесь.обжито() < 0.05F ? "" : String.format(Locale.ROOT, "; обжито %.0f%%", здесь.обжито() * 100.0F))
                           + (здесь.боря() < 0 ? "" : "; Боря: «" + HomeGuess.Ступень.values()[здесь.боря()].слово + "»")
                  ));
         }
      }
   }

   private static HomeZones.Зона где(double px, double pz) {
      HomeZones.Зона ближе = null;
      double лучше = Double.MAX_VALUE;

      for (HomeZones.Зона з : зоны) {
         if (внутри(з, px, pz)) {
            return з;
         }

         double cx = 0.0;
         double cz = 0.0;

         for (int i = 0; i < з.x().length; i++) {
            cx += з.x()[i] / з.x().length;
            cz += з.z()[i] / з.z().length;
         }

         double д = (cx - px) * (cx - px) + (cz - pz) * (cz - pz);
         if (д < лучше) {
            лучше = д;
            ближе = з;
         }
      }

      return ближе;
   }

   private static boolean внутри(HomeZones.Зона з, double px, double pz) {
      int n = з.x().length;

      for (int i = 0; i < n; i++) {
         int j = (i + 1) % n;
         if ((з.x()[j] - з.x()[i]) * (pz - з.z()[i]) - (з.z()[j] - з.z()[i]) * (px - з.x()[i]) < 0.0) {
            return false;
         }
      }

      return true;
   }

   public static int[] контур(LongOpenHashSet s) {
      IntArrayList out = new IntArrayList();
      LongOpenHashSet[] видел = new LongOpenHashSet[]{new LongOpenHashSet(), new LongOpenHashSet(), new LongOpenHashSet()};
      LongIterator var3 = s.iterator();

      while (var3.hasNext()) {
         long к = (Long)var3.next();
         int x = net.minecraft.core.BlockPos.getX(к);
         int y = net.minecraft.core.BlockPos.getY(к);
         int z = net.minecraft.core.BlockPos.getZ(к);

         for (int ось = 0; ось < 3; ось++) {
            for (int a = 0; a <= 1; a++) {
               for (int b = 0; b <= 1; b++) {
                  int ex = x + (ось == 0 ? 0 : a);
                  int ey = y + (ось == 1 ? 0 : (ось == 0 ? a : b));
                  int ez = z + (ось == 2 ? 0 : b);
                  if (видел[ось].add(net.minecraft.core.BlockPos.asLong(ex, ey, ez))) {
                     boolean p00;
                     boolean p10;
                     boolean p01;
                     boolean p11;
                     if (ось == 0) {
                        p00 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey - 1, ez - 1));
                        p10 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey, ez - 1));
                        p01 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey - 1, ez));
                        p11 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey, ez));
                     } else if (ось == 1) {
                        p00 = s.contains(net.minecraft.core.BlockPos.asLong(ex - 1, ey, ez - 1));
                        p10 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey, ez - 1));
                        p01 = s.contains(net.minecraft.core.BlockPos.asLong(ex - 1, ey, ez));
                        p11 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey, ez));
                     } else {
                        p00 = s.contains(net.minecraft.core.BlockPos.asLong(ex - 1, ey - 1, ez));
                        p10 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey - 1, ez));
                        p01 = s.contains(net.minecraft.core.BlockPos.asLong(ex - 1, ey, ez));
                        p11 = s.contains(net.minecraft.core.BlockPos.asLong(ex, ey, ez));
                     }

                     int n = (p00 ? 1 : 0) + (p10 ? 1 : 0) + (p01 ? 1 : 0) + (p11 ? 1 : 0);
                     if (n == 1 || n == 3 || n == 2 && p00 == p11) {
                        out.add(ex);
                        out.add(ey);
                        out.add(ez);
                        out.add(ex + (ось == 0 ? 1 : 0));
                        out.add(ey + (ось == 1 ? 1 : 0));
                        out.add(ez + (ось == 2 ? 1 : 0));
                     }
                  }
               }
            }
         }
      }

      return out.toIntArray();
   }

   public static void render(LevelRenderContext context) {
      if (режим != 0 && (режим == 1 ? рёбра.length != 0 : !зоны.isEmpty())) {
         com.mojang.blaze3d.vertex.PoseStack stack = context.poseStack();
         net.minecraft.world.phys.Vec3 камера = context.levelState().cameraRenderState.pos;
         net.donila.friend.client.QueuedGeometry consumers = new net.donila.friend.client.QueuedGeometry();
         try {
            показать(consumers.getBuffer(WorldLineLayers.THROUGH), stack, камера, 0.3F);
            показать(consumers.getBuffer(WorldLineLayers.VISIBLE), stack, камера, 1.0F);
         } finally {
            consumers.submit(new com.mojang.blaze3d.vertex.PoseStack(), context.submitNodeCollector());
         }
      }
   }

   private static void показать(com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack stack, net.minecraft.world.phys.Vec3 камера, float альфа) {

      com.mojang.blaze3d.vertex.PoseStack.Pose pose = stack.last();
      if (режим == 1) {
         for (int i = 0; i + 5 < рёбра.length; i += 6) {
            линия(buffer, pose, камера, ЦВЕТ, альфа, рёбра[i], рёбра[i + 1], рёбра[i + 2], рёбра[i + 3], рёбра[i + 4], рёбра[i + 5]);
         }
      } else {
         for (HomeZones.Зона з : зоны) {
            float[] цвет = цвет(з.вероятность());
            int n = з.x().length;

            for (int i = 0; i < n; i++) {
               int j = (i + 1) % n;
               линия(buffer, pose, камера, цвет, альфа, з.x()[i], з.низ(), з.z()[i], з.x()[j], з.низ(), з.z()[j]);
               линия(buffer, pose, камера, цвет, альфа, з.x()[i], з.верх(), з.z()[i], з.x()[j], з.верх(), з.z()[j]);
               линия(buffer, pose, камера, цвет, альфа, з.x()[i], з.низ(), з.z()[i], з.x()[i], з.верх(), з.z()[i]);
            }
         }
      }

   }

   private static float[] цвет(float p) {
      return switch (HomeGuess.ступень(p)) {
         case ПОСТРОЙКА -> new float[]{0.6F, 0.6F, 0.6F};
         case ВРЕМЯНКА -> new float[]{1.0F, 0.65F, 0.2F};
         case ПОЧТИ_ДОМ -> new float[]{0.75F, 0.95F, 0.3F};
         case ДОМ -> new float[]{0.25F, 1.0F, 0.35F};
      };
   }

   private static void линия(
      com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack.Pose pose, net.minecraft.world.phys.Vec3 камера, float[] цвет, float альфа, double x1, double y1, double z1, double x2, double y2, double z2
   ) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      double длина = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (!(длина < 1.0E-9)) {
         float nx = (float)(dx / длина);
         float ny = (float)(dy / длина);
         float nz = (float)(dz / длина);
         buffer.addVertex(pose, (float)(x1 - камера.x), (float)(y1 - камера.y), (float)(z1 - камера.z))
            .setColor(цвет[0], цвет[1], цвет[2], альфа)
            .setNormal(pose, nx, ny, nz).setLineWidth(2.5f);
         buffer.addVertex(pose, (float)(x2 - камера.x), (float)(y2 - камера.y), (float)(z2 - камера.z))
            .setColor(цвет[0], цвет[1], цвет[2], альфа)
            .setNormal(pose, nx, ny, nz).setLineWidth(2.5f);
      }
   }
}
