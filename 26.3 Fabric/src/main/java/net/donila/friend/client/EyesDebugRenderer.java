package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.donila.friend.client.GeometryBuffers;
import net.minecraft.client.renderer.debug.DebugRenderer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;

@Environment(EnvType.CLIENT)
public final class EyesDebugRenderer {
   private static final double MAX_DISTANCE = 48.0;
   private static final long RECOUNT_EVERY_MS = 100L;
   private static final double FIELD_OF_VIEW = 0.5;
   private static final double CONE_LENGTH = 3.0;
   private static final double AXIS_LENGTH = 4.5;
   private static final int CONE_SEGMENTS = 16;
   private static boolean enabled = false;
   private static final Map<Integer, List<Eyes.Sighting>> CACHE = new HashMap<>();
   private static long lastRecount = 0L;

   private EyesDebugRenderer() {
   }

   public static void toggle() {
      enabled = !enabled;
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public static void render(LevelRenderContext context) {
      if (enabled) {
         net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
         com.mojang.blaze3d.vertex.PoseStack stack = context.poseStack();
         if (client.level != null && stack != null) {
            net.minecraft.world.phys.Vec3 camera = context.levelState().cameraRenderState.pos;
            net.donila.friend.client.QueuedGeometry consumers = new net.donila.friend.client.QueuedGeometry();
            try {
               if (System.currentTimeMillis() - lastRecount >= 100L) {
                  lastRecount = System.currentTimeMillis();
                  CACHE.clear();
               }

               stack.pushPose();
               stack.translate(-camera.x, -camera.y, -camera.z);

               for (net.minecraft.world.entity.Entity entity : client.level.entitiesForRendering()) {
                  if (entity instanceof FriendEntity friend && !(friend.distanceToSqr(camera) > 2304.0)) {
                     for (Eyes.Sighting sighting : CACHE.computeIfAbsent(friend.getId(), id -> Eyes.inspect(friend))) {
                        float[] rgb = colorOf(sighting.verdict());
                        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(sighting.pos()).inflate(0.002);
                        net.donila.friend.port.WorldOutlines.draw(stack, consumers, box, rgb[0], rgb[1], rgb[2], 0.35F);
                     }

                     drawViewCone(stack, consumers, friend.getEyePosition(), Eyes.gaze(friend));
                  }
               }

               stack.popPose();
            } finally {
               consumers.submit(new com.mojang.blaze3d.vertex.PoseStack(), context.submitNodeCollector());
            }
         }
      }
   }

   private static void drawViewCone(com.mojang.blaze3d.vertex.PoseStack stack, net.donila.friend.client.GeometryBuffers consumers, net.minecraft.world.phys.Vec3 eye, net.minecraft.world.phys.Vec3 look) {
      net.minecraft.world.phys.Vec3 axis = look.normalize();
      net.minecraft.world.phys.Vec3 helper = Math.abs(axis.y) > 0.99 ? new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0) : new net.minecraft.world.phys.Vec3(0.0, 1.0, 0.0);
      net.minecraft.world.phys.Vec3 right = axis.cross(helper).normalize();
      net.minecraft.world.phys.Vec3 up = axis.cross(right).normalize();
      double cos = 0.5;
      double sin = Math.sqrt(1.0 - cos * cos);
      List<net.minecraft.world.phys.Vec3> rim = new ArrayList<>(16);

      for (int i = 0; i < 16; i++) {
         double angle = (Math.PI * 2) * i / 16.0;
         net.minecraft.world.phys.Vec3 direction = axis.scale(cos).add(right.scale(sin * Math.cos(angle))).add(up.scale(sin * Math.sin(angle)));
         rim.add(eye.add(direction.scale(3.0)));
      }

      List<net.minecraft.world.phys.Vec3> path = new ArrayList<>();

      for (net.minecraft.world.phys.Vec3 point : rim) {
         path.add(eye);
         path.add(point);
      }

      path.add(eye);
      path.add(eye.add(axis.scale(4.5)));
      path.add(eye);
      path.addAll(rim);
      path.add(rim.get(0));
      net.donila.friend.port.WorldOutlines.strip(stack, consumers, path,
         net.minecraft.util.ARGB.colorFromFloat(.85f, 1f, .95f, .35f), 2f);
   }

   private static float[] colorOf(Eyes.Verdict verdict) {
      return switch (verdict) {
         case SEEN -> new float[]{0.2F, 1.0F, 0.3F};
         case BURIED -> new float[]{0.5F, 0.5F, 0.5F};
         case OUT_OF_VIEW -> new float[]{0.25F, 0.6F, 1.0F};
         case BLOCKED -> new float[]{1.0F, 0.55F, 0.1F};
         case TOO_DARK -> new float[]{0.7F, 0.25F, 0.95F};
      };
   }
}
