package net.donila.friend.client;

import java.util.*;
import net.donila.friend.McFriend;
import net.donila.friend.blueprint.Blueprint;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.*;

final class BlueprintScreen extends class_437 {
   private static final class_2960 ART = McFriend.id("textures/gui/blueprint.png");
   private final String name;
   private final List<Map.Entry<class_1792, Integer>> materials;
   private int offset;

   static void register() {
      UseItemCallback.EVENT.register((player, world, hand) -> {
         var stack = player.method_5998(hand);
         if (world.method_8608() && stack.method_31574(Blueprint.ITEM)) {
            var data = Blueprint.data(stack);
            var cells = Blueprint.cells(data, world.method_30349());
            class_310.method_1551().method_1507(new BlueprintScreen(data.method_10558("name").orElse(""), cells));
            return net.minecraft.class_1269.field_21466.method_61393(stack);
         }
         return net.minecraft.class_1269.field_5811;
      });
   }

   private BlueprintScreen(String name, List<Blueprint.Cell> cells) {
      super(class_2561.method_43470("Чертёж"));
      this.name = name.isBlank() ? "Чертёж" : name;
      var counts = new LinkedHashMap<class_1792, Integer>();
      cells.stream().filter(Blueprint::primary).forEach(cell -> counts.merge(cell.state().method_26204().method_8389(), 1, Integer::sum));
      this.materials = new ArrayList<>(counts.entrySet());
      this.materials.sort(Map.Entry.<class_1792, Integer>comparingByValue().reversed());
   }

   private int rows() { return Math.max(1, (field_22790 - 92) / 16); }

   @Override
   public boolean method_25401(double x, double y, double horizontal, double vertical) {
      offset = Math.max(0, Math.min(Math.max(0, materials.size() - rows()), offset - (int) Math.signum(vertical)));
      return true;
   }

   @Override
   public void method_25394(class_332 g, int x, int y, float delta) {
      method_25420(g, x, y, delta);
      int width = Math.min(324, field_22789 - 12);
      int left = (field_22789 - width) / 2;
      int panelHeight = Math.min(field_22790 - 12, 70 + Math.min(rows(), Math.max(5, materials.size())) * 16);
      int top = (field_22790 - panelHeight) / 2;
      g.method_25294(left, top, left + width, top + panelHeight, 0xff0b2346);
      g.method_25294(left + 1, top + 1, left + width - 1, top + panelHeight - 1, 0xff122e57);
      g.method_25300(field_22793, field_22793.method_27524(name, width - 16, false), field_22789 / 2, top + 11, 0xffd4faff);
      int artWidth = width / 2 - 15;
      int artHeight = artWidth * 78 / 128;
      int listX = left + artWidth + 16;
      g.method_25302(net.minecraft.class_10799.field_56883, ART, left + 8, top + 34, 0, 0, artWidth, artHeight, 128, 78, 128, 78);
      g.method_51433(field_22793, "Материалы", listX, top + 32, 0xff75e7ff, false);
      int count = Math.min(rows(), materials.size() - offset);
      for (int i = 0; i < count; i++) {
         var entry = materials.get(i + offset);
         var item = new class_1799(entry.getKey());
         int row = top + 45 + i * 16;
         g.method_51427(item, listX, row);
         String label = entry.getValue() + " × " + item.method_7964().getString();
         g.method_51433(field_22793, field_22793.method_27524(label, Math.max(0, width - (listX - left) - 30), false), listX + 20, row + 4, 0xffe5f4ff, false);
      }
      g.method_25300(field_22793, "Брось чертёж Боре · R для подтверждения", field_22789 / 2, top + panelHeight - 14, 0xff9fdaee);
   }

   @Override
   public boolean method_25421() { return false; }
}
