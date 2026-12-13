package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_863;
import net.minecraft.class_4587.class_4665;
import net.minecraft.class_4597.class_4598;

@Environment(EnvType.CLIENT)
public final class EyesDebugRenderer {
   private static final double MAX_DISTANCE = 48.0;
   private static final long RECOUNT_EVERY_MS = 100L;
   private static final double FIELD_OF_VIEW = 0.5;
   private static final double CONE_LENGTH = 3.0;
   private static final double AXIS_LENGTH = 4.5;
   private static final int CONE_SEGMENTS = 16;
   private static final class_1921 LINES = class_1921.method_49043(2.0);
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

   public static void render(WorldRenderContext context) {
      if (enabled) {
         class_310 client = class_310.method_1551();
         class_4587 stack = context.matrixStack();
         if (client.field_1687 != null && stack != null) {
            class_243 camera = context.camera().method_19326();
            class_4597 consumers = context.consumers();
            if (System.currentTimeMillis() - lastRecount >= 100L) {
               lastRecount = System.currentTimeMillis();
               CACHE.clear();
            }

            stack.method_22903();
            stack.method_22904(-camera.field_1352, -camera.field_1351, -camera.field_1350);

            for (class_1297 entity : client.field_1687.method_18112()) {
               if (entity instanceof FriendEntity friend && !(friend.method_5707(camera) > 2304.0)) {
                  for (Eyes.Sighting sighting : CACHE.computeIfAbsent(friend.method_5628(), id -> Eyes.inspect(friend))) {
                     float[] rgb = colorOf(sighting.verdict());
                     class_238 box = new class_238(sighting.pos()).method_1014(0.002);
                     class_863.method_23102(stack, consumers, box, rgb[0], rgb[1], rgb[2], 0.35F);
                  }

                  drawViewCone(stack, consumers, friend.method_33571(), Eyes.gaze(friend));
               }
            }

            stack.method_22909();
         }
      }
   }

   private static void drawViewCone(class_4587 stack, class_4597 consumers, class_243 eye, class_243 look) {
      class_243 axis = look.method_1029();
      class_243 helper = Math.abs(axis.field_1351) > 0.99 ? new class_243(1.0, 0.0, 0.0) : new class_243(0.0, 1.0, 0.0);
      class_243 right = axis.method_1036(helper).method_1029();
      class_243 up = axis.method_1036(right).method_1029();
      double cos = 0.5;
      double sin = Math.sqrt(1.0 - cos * cos);
      List<class_243> rim = new ArrayList<>(16);

      for (int i = 0; i < 16; i++) {
         double angle = (Math.PI * 2) * i / 16.0;
         class_243 direction = axis.method_1021(cos).method_1019(right.method_1021(sin * Math.cos(angle))).method_1019(up.method_1021(sin * Math.sin(angle)));
         rim.add(eye.method_1019(direction.method_1021(3.0)));
      }

      List<class_243> path = new ArrayList<>();

      for (class_243 point : rim) {
         path.add(eye);
         path.add(point);
      }

      path.add(eye);
      path.add(eye.method_1019(axis.method_1021(4.5)));
      path.add(eye);
      path.addAll(rim);
      path.add(rim.get(0));
      class_4588 lines = consumers.getBuffer(LINES);
      class_4665 pose = stack.method_23760();

      for (int i = 0; i < path.size(); i++) {
         class_243 point = path.get(i);
         class_243 next = path.get(Math.min(i + 1, path.size() - 1));
         class_243 normal = next.method_1020(point);
         if (normal.method_1027() < 1.0E-6) {
            normal = axis;
         } else {
            normal = normal.method_1029();
         }

         lines.method_56824(pose, (float)point.field_1352, (float)point.field_1351, (float)point.field_1350)
            .method_22915(1.0F, 0.95F, 0.35F, 0.85F)
            .method_60831(pose, (float)normal.field_1352, (float)normal.field_1351, (float)normal.field_1350);
      }

      if (consumers instanceof class_4598 source) {
         source.method_22994(LINES);
      }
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
