package net.donila.friend.client;

import net.donila.friend.move.Breaking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_863;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public final class ChiselRenderer {
   private static boolean showing;

   private ChiselRenderer() {
   }

   public static void showing(boolean on) {
      showing = on;
   }

   public static void render(WorldRenderContext context) {
      if (showing) {
         class_310 client = class_310.method_1551();
         if (client.field_1687 != null
            && client.field_1724 != null
            && client.field_1765 instanceof class_3965 hit
            && client.field_1765.method_17783() == class_240.field_1332) {
            class_2338 pos = hit.method_17777();
            class_2680 state = client.field_1687.method_8320(pos);
            if (!state.method_26215()) {
               double ticks = Breaking.ticks(client.field_1687, pos, state, client.field_1724);
               String line = ticks >= 1000000.0 ? "не сломать" : String.format("%.1f тика · %.2f сек", ticks, ticks / 20.0);
               double top = state.method_26218(client.field_1687, pos).method_1110()
                  ? 1.0
                  : state.method_26218(client.field_1687, pos).method_1105(class_2351.field_11052);
               net.donila.friend.port.WorldOutlines.label(
                  context,
                  line,
                  pos.method_10263() + 0.5,
                  pos.method_10264() + top + 0.55,
                  pos.method_10260() + 0.5,
                  -1,
                  0.012F
               );
            }
         }
      }
   }
}
