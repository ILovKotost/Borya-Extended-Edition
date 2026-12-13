package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.donila.friend.debug.PathReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.renderer.debug.DebugRenderer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;

@Environment(EnvType.CLIENT)
public final class PathDebugRenderer {
   private static final Map<Integer, PathReport> REPORTS = new HashMap<>();
   private static boolean enabled = false;

   private PathDebugRenderer() {
   }

   public static void toggle() {
      enabled = !enabled;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void accept(PathReport report) {
      REPORTS.put(report.entityId(), report);
   }

   public static void forget() {
      REPORTS.clear();
   }

   public static void render(LevelRenderContext context) {
      if (enabled && !REPORTS.isEmpty()) {
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         com.mojang.blaze3d.vertex.PoseStack stack = context.poseStack();
         if (client.level != null && stack != null) {
            net.minecraft.world.phys.Vec3 camera = context.levelState().cameraRenderState.pos;
            net.donila.friend.client.QueuedGeometry consumers = new net.donila.friend.client.QueuedGeometry();
            try {

               for (Entry<Integer, PathReport> entry : REPORTS.entrySet()) {
                  net.minecraft.world.entity.Entity friend = client.level.getEntity(entry.getKey());
                  if (friend != null) {
                     PathReport report = entry.getValue();
                     stack.pushPose();
                     labels(context, report);
                     stack.popPose();
                     stack.pushPose();
                     stack.translate(-camera.x, -camera.y, -camera.z);
                     net.minecraft.world.phys.Vec3 from = friend.position().add(0.0, 0.6, 0.0);
                     boxes(stack, consumers, report);
                     route(stack, consumers, report, from);
                     attempt(stack, consumers, report, from);
                     stack.popPose();
                  }
               }
            } finally {
               consumers.submit(new com.mojang.blaze3d.vertex.PoseStack(), context.submitNodeCollector());
            }
         }
      }
   }

   private static void boxes(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, PathReport report) {
      for (net.minecraft.core.BlockPos pos : report.rejected()) {
         net.donila.friend.port.WorldOutlines.draw(stack, consumers, new net.minecraft.world.phys.AABB(pos).inflate(0.004), 1.0F, 0.15F, 0.15F, 0.4F);
      }

      for (net.minecraft.core.BlockPos pos : report.queued()) {
         net.donila.friend.port.WorldOutlines.draw(stack, consumers, new net.minecraft.world.phys.AABB(pos).inflate(0.004), 1.0F, 0.9F, 0.2F, 0.3F);
      }

      if (report.target() != null) {
         net.donila.friend.port.WorldOutlines.draw(stack, consumers, new net.minecraft.world.phys.AABB(report.target()).inflate(0.02), 0.2F, 1.0F, 0.35F, 0.55F);
      }
   }

   private static void route(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, PathReport report, net.minecraft.world.phys.Vec3 from) {
      List<net.minecraft.core.BlockPos> points = report.route();
      if (points.isEmpty()) {
         if (report.target() != null) {
            strip(stack, consumers, List.of(from, net.minecraft.world.phys.Vec3.atCenterOf(report.target())), 0.2F, 1.0F, 0.35F);
         }
      } else {
         List<net.minecraft.world.phys.Vec3> line = new ArrayList<>();
         line.add(from);

         for (net.minecraft.core.BlockPos pos : points) {
            line.add(step(pos));
         }

         strip(stack, consumers, line, 0.2F, 1.0F, 0.35F);

         for (int i = 0; i < points.size(); i++) {
            boolean passed = i < report.nextNode();
            net.donila.friend.port.WorldOutlines.draw(stack, consumers, box(points.get(i)), 0.2F, 1.0F, 0.35F, passed ? 0.15F : 0.45F);
         }
      }
   }

   private static void attempt(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, PathReport report, net.minecraft.world.phys.Vec3 from) {
      List<net.minecraft.core.BlockPos> points = report.attempt();
      if (!points.isEmpty()) {
         List<net.minecraft.world.phys.Vec3> line = new ArrayList<>();
         line.add(from);

         for (net.minecraft.core.BlockPos pos : points) {
            line.add(step(pos));
         }

         strip(stack, consumers, line, 1.0F, 0.45F, 0.05F);
         net.donila.friend.port.WorldOutlines.draw(stack, consumers, box(points.get(points.size() - 1)).deflate(0.28), 1.0F, 0.25F, 0.05F, 0.85F);
      }
   }

   private static net.minecraft.world.phys.Vec3 step(net.minecraft.core.BlockPos pos) {
      return new net.minecraft.world.phys.Vec3(pos.getX() + 0.5, pos.getY() + 0.15, pos.getZ() + 0.5);
   }

   private static net.minecraft.world.phys.AABB box(net.minecraft.core.BlockPos pos) {
      return new net.minecraft.world.phys.AABB(
         pos.getX() + 0.25,
         pos.getY() + 0.02,
         pos.getZ() + 0.25,
         pos.getX() + 0.75,
         pos.getY() + 0.1,
         pos.getZ() + 0.75
      );
   }

   private static void strip(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, List<net.minecraft.world.phys.Vec3> points, float r, float g, float b) {
      net.donila.friend.port.WorldOutlines.strip(stack, consumers, points, net.minecraft.util.ARGB.colorFromFloat(.9f, r, g, b), 2.5f);
   }

   private static void labels(LevelRenderContext context, PathReport report) {
      if (report.target() != null) {
         text(context, "ЦЕЛЬ", report.target(), -13369515);
      }

      for (net.minecraft.core.BlockPos pos : report.rejected()) {
         text(context, "НЕТ ПУТИ", pos, -48060);
      }

      for (net.minecraft.core.BlockPos pos : report.queued()) {
         text(context, "в очереди", pos, -8909);
      }
   }

   private static void text(LevelRenderContext context, String label, net.minecraft.core.BlockPos pos, int color) {
      net.donila.friend.port.WorldOutlines.label(context, label, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, color, 0.02f);
   }
}
