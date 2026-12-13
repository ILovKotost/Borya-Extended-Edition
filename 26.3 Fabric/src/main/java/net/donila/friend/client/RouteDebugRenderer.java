package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Terrain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.renderer.debug.DebugRenderer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;

@Environment(EnvType.CLIENT)
public final class RouteDebugRenderer {
   private static final net.minecraft.client.renderer.rendertype.RenderType LINES = WorldLineLayers.THROUGH;
   private static final Map<Long, RouteReport> ROUTES = new HashMap<>();
   private static int mode;
   private static final float[] HUMAN = new float[]{0.75F, 0.45F, 1.0F};
   private static final float[] START = new float[]{1.0F, 1.0F, 1.0F};
   private static final float[] WALK_THROUGH = new float[]{1.0F, 1.0F, 1.0F};
   private static final float[] DIGGING = new float[]{0.62F, 0.42F, 0.22F};

   private static long key(RouteReport report) {
      return (long)report.entityId() << 8 | report.channel() & 0xFF;
   }

   private RouteDebugRenderer() {
   }

   public static int cycle() {
      mode = (mode + 1) % 3;
      return mode;
   }

   public static void accept(RouteReport report) {
      if (report.steps().isEmpty()) {
         ROUTES.remove(key(report));
      } else {
         ROUTES.put(key(report), report);
         clock(report);
      }
   }

   private static void clock(RouteReport report) {
      if (mode != 0 && report.cells() > 0) {
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         if (client.player != null) {
            double perCell = report.millis() * 1000.0 / report.cells();
            client.player
               .sendOverlayMessage(
                  net.minecraft.network.chat.Component.literal(
                     String.format(
                        "%s  %.1f мс · %d клеток · %.0f мкс/клетка", report.channel() == 1 ? "Указка:" : "Ходок:", report.millis(), report.cells(), perCell
                     )
                  ));
         }
      }
   }

   public static void forget() {
      ROUTES.clear();
   }

   public static void render(LevelRenderContext context) {
      if (mode != 0 && !ROUTES.isEmpty()) {
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         com.mojang.blaze3d.vertex.PoseStack stack = context.poseStack();
         if (client.level != null && stack != null) {
            net.minecraft.world.phys.Vec3 camera = context.levelState().cameraRenderState.pos;
            net.donila.friend.client.QueuedGeometry consumers = new net.donila.friend.client.QueuedGeometry();
            try {

               for (Entry<Long, RouteReport> entry : ROUTES.entrySet()) {
                  net.minecraft.world.entity.Entity author = client.level.getEntity((int)(entry.getKey() >> 8));
                  if (author != null) {
                     RouteReport report = entry.getValue();
                     boolean owned = report.step() >= 0;
                     boolean human = report.channel() == 2;
                     stack.pushPose();
                     if (report.goal() != null) {
                        net.donila.friend.port.WorldOutlines.label(context, "ЦЕЛЬ", report.goal().getX() + 0.5, report.goal().getY() + 1.2, report.goal().getZ() + 0.5, -1, 0.02f);
                     }

                     if (mode == 2) {
                        List<net.minecraft.core.BlockPos> steps = report.steps();

                        for (int i = 0; i < steps.size(); i++) {
                           net.minecraft.core.BlockPos pos = steps.get(i);
                           net.donila.friend.port.WorldOutlines.label(context, String.valueOf(i), pos.getX() + 0.5, floor(pos) + 0.35, pos.getZ() + 0.5, -1, 0.02f);
                        }
                     }

                     stack.popPose();
                     stack.pushPose();
                     stack.translate(-camera.x, -camera.y, -camera.z);
                     net.minecraft.core.BlockPos first = report.steps().isEmpty() ? null : report.steps().get(0);
                     net.minecraft.world.phys.Vec3 from = !owned && first != null
                        ? new net.minecraft.world.phys.Vec3(first.getX() + 0.5, first.getY() + 0.2, first.getZ() + 0.5)
                        : author.position().add(0.0, 0.5, 0.0);
                     draw(stack, consumers, report, from, human, owned);
                     stack.popPose();
                  }
               }
            } finally {
               consumers.submit(new com.mojang.blaze3d.vertex.PoseStack(), context.submitNodeCollector());
            }
         }
      }
   }

   private static void draw(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, RouteReport report, net.minecraft.world.phys.Vec3 from, boolean human, boolean owned) {
      List<net.minecraft.core.BlockPos> steps = report.steps();
      List<RouteDebugRenderer.Ghost> ghosts = new ArrayList<>();
      List<net.minecraft.world.phys.Vec3[]> threads = new ArrayList<>();
      List<net.minecraft.core.BlockPos> cells = new ArrayList<>(3);
      List<net.minecraft.world.phys.Vec3> line = new ArrayList<>(steps.size() + 1);
      line.add(from);

      for (net.minecraft.core.BlockPos pos : steps) {
         line.add(new net.minecraft.world.phys.Vec3(pos.getX() + 0.5, floor(pos) + 0.2, pos.getZ() + 0.5));
      }

      strip(stack, consumers, line);

      for (int i = 0; i < steps.size(); i++) {
         boolean passed = i <= report.step();
         float[] rgb = human ? HUMAN : (i == 0 ? START : colorOf(kindAt(report, i - 1)));
         net.minecraft.core.BlockPos pos = steps.get(i);
         net.minecraft.world.phys.AABB shape = human ? new net.minecraft.world.phys.AABB(pos).deflate(0.25) : (owned ? tile(pos) : footing(pos));
         net.donila.friend.port.WorldOutlines.draw(stack, consumers, shape, rgb[0], rgb[1], rgb[2], human ? 0.55F : (passed ? 0.15F : 0.55F));
         if (!human && i > 0) {
            net.minecraft.core.BlockPos was = steps.get(i - 1);
            cells.clear();
            Moves.broken(net.minecraft.client.Minecraft.getInstance().level, was, pos, height(), width(), Move.Kind.values()[kindAt(report, i - 1)], cells);
            if (!cells.isEmpty()) {
               for (net.minecraft.core.BlockPos cell : cells) {
                  ghosts.add(new RouteDebugRenderer.Ghost(new net.minecraft.world.phys.AABB(cell).inflate(0.006), DIGGING));
               }

               ghosts.add(
                  new RouteDebugRenderer.Ghost(
                     new net.minecraft.world.phys.AABB(
                        pos.getX() + 0.18,
                        pos.getY() + 0.03,
                        pos.getZ() + 0.18,
                        pos.getX() + 0.82,
                        pos.getY() + 0.09,
                        pos.getZ() + 0.82
                     ),
                     WALK_THROUGH
                  )
               );
               threads.add(
                  new net.minecraft.world.phys.Vec3[]{
                     new net.minecraft.world.phys.Vec3(was.getX() + 0.5, floor(was) + 0.06, was.getZ() + 0.5),
                     new net.minecraft.world.phys.Vec3(pos.getX() + 0.5, pos.getY() + 0.06, pos.getZ() + 0.5)
                  }
               );
            }
         }
      }

      if (report.goal() != null) {
         net.donila.friend.port.WorldOutlines.draw(stack, consumers, new net.minecraft.world.phys.AABB(report.goal()).deflate(0.2), 1.0F, 1.0F, 1.0F, 0.35F);
      }

      outline(stack, consumers, ghosts, threads);
   }

   private static int kindAt(RouteReport report, int index) {
      return index >= 0 && index < report.kinds().size() ? report.kinds().get(index) : 0;
   }

   private static double floor(net.minecraft.core.BlockPos pos) {
      net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
      return client.level == null ? pos.getY() : Terrain.footHeight(client.level, pos);
   }

   private static net.minecraft.world.phys.AABB tile(net.minecraft.core.BlockPos pos) {
      double y = floor(pos);
      return new net.minecraft.world.phys.AABB(pos.getX() + 0.2, y + 0.02, pos.getZ() + 0.2, pos.getX() + 0.8, y + 0.12, pos.getZ() + 0.8);
   }

   private static net.minecraft.world.phys.AABB footing(net.minecraft.core.BlockPos pos) {
      net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
      if (client.level == null) {
         return tile(pos);
      } else {
         double y = floor(pos);
         double east = Terrain.footingReach(client.level, pos, 1.0, 0.0);
         double west = Terrain.footingReach(client.level, pos, -1.0, 0.0);
         double south = Terrain.footingReach(client.level, pos, 0.0, 1.0);
         double north = Terrain.footingReach(client.level, pos, 0.0, -1.0);
         return new net.minecraft.world.phys.AABB(
            pos.getX() + 0.5 - west,
            y + 0.02,
            pos.getZ() + 0.5 - north,
            pos.getX() + 0.5 + east,
            y + 0.14,
            pos.getZ() + 0.5 + south
         );
      }
   }

   private static float[] colorOf(int kind) {
      return switch (kind) {
         case 0 -> new float[]{0.25F, 1.0F, 0.35F};
         case 1 -> new float[]{0.3F, 0.8F, 1.0F};
         case 2 -> new float[]{1.0F, 0.9F, 0.2F};
         case 3 -> new float[]{1.0F, 0.55F, 0.15F};
         case 4 -> new float[]{1.0F, 0.2F, 0.5F};
         default -> new float[]{0.62F, 0.42F, 0.22F};
      };
   }

   private static double height() {
      return ModEntities.WALKER.getDimensions().height();
   }

   private static double width() {
      return ModEntities.WALKER.getDimensions().width();
   }

   private static void outline(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, List<RouteDebugRenderer.Ghost> ghosts, List<net.minecraft.world.phys.Vec3[]> threads) {
      if (!ghosts.isEmpty() || !threads.isEmpty()) {
         com.mojang.blaze3d.vertex.VertexConsumer buffer = consumers.getBuffer(LINES);

         for (RouteDebugRenderer.Ghost ghost : ghosts) {
            edges(buffer, stack, ghost.box(), ghost.rgb());
         }

         for (net.minecraft.world.phys.Vec3[] thread : threads) {
            edge(
               buffer,
               stack,
               thread[0].x,
               thread[0].y,
               thread[0].z,
               thread[1].x,
               thread[1].y,
               thread[1].z,
               WALK_THROUGH
            );
         }


      }
   }

   private static void edges(com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack stack, net.minecraft.world.phys.AABB b, float[] rgb) {
      double[][] corners = new double[][]{
         {b.minX, b.minZ}, {b.maxX, b.minZ}, {b.maxX, b.maxZ}, {b.minX, b.maxZ}
      };

      for (int i = 0; i < 4; i++) {
         double[] a = corners[i];
         double[] c = corners[(i + 1) % 4];
         edge(buffer, stack, a[0], b.minY, a[1], c[0], b.minY, c[1], rgb);
         edge(buffer, stack, a[0], b.maxY, a[1], c[0], b.maxY, c[1], rgb);
         edge(buffer, stack, a[0], b.minY, a[1], a[0], b.maxY, a[1], rgb);
      }
   }

   private static void edge(com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack stack, double x1, double y1, double z1, double x2, double y2, double z2, float[] rgb) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (!(len < 1.0E-9)) {
         float nx = (float)(dx / len);
         float ny = (float)(dy / len);
         float nz = (float)(dz / len);
         com.mojang.blaze3d.vertex.PoseStack.Pose pose = stack.last();
         buffer.addVertex(pose, (float)x1, (float)y1, (float)z1).setColor(rgb[0], rgb[1], rgb[2], 1.0F).setNormal(pose, nx, ny, nz).setLineWidth(3f);
         buffer.addVertex(pose, (float)x2, (float)y2, (float)z2).setColor(rgb[0], rgb[1], rgb[2], 1.0F).setNormal(pose, nx, ny, nz).setLineWidth(3f);
      }
   }

   private static void strip(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, List<net.minecraft.world.phys.Vec3> points) {
      strip(stack, consumers, points, null);
   }

   private static void strip(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, List<net.minecraft.world.phys.Vec3> points, float[] rgb) {
      int color = rgb == null ? 0xE6FFFFFF : net.minecraft.util.ARGB.colorFromFloat(.9f, rgb[0], rgb[1], rgb[2]);
      net.donila.friend.port.WorldOutlines.strip(stack, consumers, points, color, 3f);
   }

   @Environment(EnvType.CLIENT)
   private record Ghost(net.minecraft.world.phys.AABB box, float[] rgb) {
   }
}
