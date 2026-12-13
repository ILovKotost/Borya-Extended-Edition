package mcfriend.addons.litematica;

import net.donila.friend.client.BoryaOptions;

import java.util.LinkedHashMap;
import fi.dy.masa.litematica.gui.GuiSchematicPlacementsList;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import net.donila.friend.blueprint.Blueprint;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.*;

public final class BlueprintExport {
   public static void button(GuiSchematicPlacementsList screen, int width, int height) {
      screen.addButton(new ButtonGeneric(Math.max(8, width - 113), 6, 105, 18, "Чертёж Бори"), (button, mouse) -> send(screen));
   }

   private static void send(GuiSchematicPlacementsList screen) {
      var client = class_310.method_1551();
      if (client.field_1724 == null) return;
      var placement = screen.manager.getSelectedSchematicPlacement();
      if (placement == null || !placement.isEnabled()) {
         message(client, "Выбери активное размещение схемы.");
         return;
      }
      if (!ClientPlayNetworking.canSend(Blueprint.Request.TYPE)) {
         message(client, "На сервере нужен аддон Borya Litematica Bridge.");
         return;
      }
      var regions = placement.getSubRegionBoxes(SubRegionPlacement.RequiredEnabled.PLACEMENT_ENABLED);
      var cells = new LinkedHashMap<Long, Integer>();
      int limit = BoryaOptions.blueprintLimit();
      int skipped = 0;
      long scanned = 0;
      for (String name : regions.keySet().stream().sorted().toList()) {
         var schematic = placement.getSchematic();
         var part = placement.getRelativeSubRegionPlacement(name);
         var size = schematic.getAreaSizeAsVec3i(name);
         var container = schematic.getSubRegionContainer(name);
         if (size == null || part == null || container == null) continue;
         var dim = container.getSize();
         scanned += (long) dim.method_10263() * dim.method_10264() * dim.method_10260();
         if (scanned > 262144) {
            message(client, "Область чертежа слишком большая.");
            return;
         }
         var offset = part.getPos();
         var start = PositionUtils.getMinCorner(offset,
            new class_2338(PositionUtils.getRelativeEndPositionFromAreaSize(size)).method_10081(offset));
         var origin = placement.getOrigin().method_10081(PositionUtils.getTransformedBlockPos(offset, placement.getMirror(), placement.getRotation()));
         var subMirror = part.getMirror();
         if (subMirror != class_2415.field_11302 &&
            (placement.getRotation() == class_2470.field_11463 || placement.getRotation() == class_2470.field_11465)) {
            subMirror = subMirror == class_2415.field_11301 ? class_2415.field_11300 : class_2415.field_11301;
         }
         var rotation = placement.getRotation().method_10501(part.getRotation());
         for (int y = 0; y < dim.method_10264(); y++) {
            for (int z = 0; z < dim.method_10260(); z++) {
               for (int x = 0; x < dim.method_10263(); x++) {
                  var state = container.get(x, y, z);
                  if (state.method_26215()) continue;
                  if (!Blueprint.supported(state)) {
                     skipped++;
                     continue;
                  }
                  var relative = start.method_10069(x - offset.method_10263(), y - offset.method_10264(), z - offset.method_10260());
                  var pos = PositionUtils.getTransformedPlacementPosition(relative, placement, part).method_10081(origin);
                  if (pos.method_10262(client.field_1724.method_24515()) > Blueprint.RADIUS * Blueprint.RADIUS) {
                     message(client, "Подойди ближе к размещённой схеме.");
                     return;
                  }
                  var rotated = state.method_26185(placement.getMirror()).method_26185(subMirror).method_26186(rotation);
                  int stateId = class_2248.method_9507(rotated);
                  Integer previous = cells.putIfAbsent(pos.method_10063(), stateId);
                  if (previous != null && previous != stateId) {
                     message(client, "Подобласти схемы пересекаются и содержат разные блоки.");
                     return;
                  }
                  if (cells.size() > limit) {
                     message(client, "В чертеже может быть до " + limit + " блоков.");
                     return;
                  }
               }
            }
         }
      }
      if (cells.isEmpty()) {
         message(client, "В выбранной схеме нет поддерживаемых блоков.");
         return;
      }
      String name = placement.getName();
      ClientPlayNetworking.send(new Blueprint.Request(name.substring(0, Math.min(name.length(), 64)),
         cells.keySet().stream().mapToLong(Long::longValue).toArray(), cells.values().stream().mapToInt(Integer::intValue).toArray()));
      if (skipped > 0) message(client, "Пропущено неподдерживаемых блоков: " + skipped + ".");
      message(client, "Отправляю чертёж Бори на сервер: " + cells.size() + " блоков.");
      screen.method_25419();
   }

   private static void message(class_310 client, String message) {
      client.field_1724.method_7353(class_2561.method_43470(message), false);
   }
}
