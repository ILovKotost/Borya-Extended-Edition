package net.donila.friend.client;

import net.donila.friend.debug.BoxReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.renderer.debug.DebugRenderer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;

@Environment(EnvType.CLIENT)
public final class BoxRenderer {
   private static final float[] EDGE = new float[]{1.0F, 0.82F, 0.15F};
   private static final float[] FIRST = new float[]{0.35F, 0.85F, 1.0F};
   private static final float[] SECOND = new float[]{1.0F, 0.45F, 0.35F};
   private static final double FAR = 192.0;
   private static BoxReport shown = BoxReport.none();

   private BoxRenderer() {
   }

   public static void accept(BoxReport report) {
      shown = report;
   }

   public static void forget() {
      shown = BoxReport.none();
   }

   public static void render(LevelRenderContext context) {
      BoxReport box = shown;
      if (box.hasA() || box.hasB()) {
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         com.mojang.blaze3d.vertex.PoseStack stack = context.poseStack();
         if (client.level != null && stack != null) {
            net.minecraft.world.phys.Vec3 camera = context.levelState().cameraRenderState.pos;
            net.donila.friend.client.QueuedGeometry consumers = new net.donila.friend.client.QueuedGeometry();
            try {
               stack.pushPose();
               stack.translate(-camera.x, -camera.y, -camera.z);
               if (box.hasA() && box.hasB()) {
                  net.minecraft.world.phys.AABB whole = whole(box.a(), box.b());
                  if (whole.getCenter().distanceTo(camera) < 192.0) {
                     net.donila.friend.port.WorldOutlines.draw(stack, consumers, whole.deflate(0.01), EDGE[0], EDGE[1], EDGE[2], 0.06F);
                  }
               }

               if (box.hasA()) {
                  net.donila.friend.port.WorldOutlines.draw(stack, consumers, new net.minecraft.world.phys.AABB(box.a()).inflate(0.01), FIRST[0], FIRST[1], FIRST[2], 0.55F);
               }

               if (box.hasB()) {
                  net.donila.friend.port.WorldOutlines.draw(stack, consumers, new net.minecraft.world.phys.AABB(box.b()).inflate(0.01), SECOND[0], SECOND[1], SECOND[2], 0.55F);
               }

               lines(stack, consumers, box);
               stack.popPose();
            } finally {
               consumers.submit(new com.mojang.blaze3d.vertex.PoseStack(), context.submitNodeCollector());
            }
         }
      }
   }

   private static void lines(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, BoxReport box) {
      if (!box.hasA() || !box.hasB()) return;
      edges(consumers.getBuffer(WorldLineLayers.THROUGH), stack, whole(box.a(), box.b()));
   }

   private static net.minecraft.world.phys.AABB whole(net.minecraft.core.BlockPos a, net.minecraft.core.BlockPos b) {
      return new net.minecraft.world.phys.AABB(
         Math.min(a.getX(), b.getX()),
         Math.min(a.getY(), b.getY()),
         Math.min(a.getZ(), b.getZ()),
         Math.max(a.getX(), b.getX()) + 1.0,
         Math.max(a.getY(), b.getY()) + 1.0,
         Math.max(a.getZ(), b.getZ()) + 1.0
      );
   }

   private static void edges(com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack stack, net.minecraft.world.phys.AABB b) {
      double[][] corners = new double[][]{
         {b.minX, b.minZ}, {b.maxX, b.minZ}, {b.maxX, b.maxZ}, {b.minX, b.maxZ}
      };

      for (int i = 0; i < 4; i++) {
         double[] a = corners[i];
         double[] c = corners[(i + 1) % 4];
         edge(buffer, stack, a[0], b.minY, a[1], c[0], b.minY, c[1]);
         edge(buffer, stack, a[0], b.maxY, a[1], c[0], b.maxY, c[1]);
         edge(buffer, stack, a[0], b.minY, a[1], a[0], b.maxY, a[1]);
      }
   }

   private static void edge(com.mojang.blaze3d.vertex.VertexConsumer buffer, com.mojang.blaze3d.vertex.PoseStack stack, double x1, double y1, double z1, double x2, double y2, double z2) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
      if (!(len < 1.0E-9)) {
         float nx = (float)(dx / len);
         float ny = (float)(dy / len);
         float nz = (float)(dz / len);
         com.mojang.blaze3d.vertex.PoseStack.Pose pose = stack.last();
         buffer.addVertex(pose, (float)x1, (float)y1, (float)z1).setColor(EDGE[0], EDGE[1], EDGE[2], 1.0F).setNormal(pose, nx, ny, nz).setLineWidth(3f);
         buffer.addVertex(pose, (float)x2, (float)y2, (float)z2).setColor(EDGE[0], EDGE[1], EDGE[2], 1.0F).setNormal(pose, nx, ny, nz).setLineWidth(3f);
      }
   }
}
