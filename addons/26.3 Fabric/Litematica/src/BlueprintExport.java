package mcfriend.addons.litematica;

import net.donila.friend.client.BoryaOptions;

import java.util.LinkedHashMap;
import fi.dy.masa.litematica.gui.GuiSchematicPlacementsList;
import fi.dy.masa.litematica.schematic.placement.SubRegionPlacement;
import fi.dy.masa.litematica.util.PositionUtils;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import net.donila.friend.blueprint.Blueprint;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
public final class BlueprintExport {
   public static void button(GuiSchematicPlacementsList screen, int width, int height) {
      screen.addButton(new ButtonGeneric(Math.max(8, width - 113), 6, 105, 18, "Чертёж Бори"), (button, mouse) -> send(screen));
   }

   private static void send(GuiSchematicPlacementsList screen) {
      var client = net.minecraft.client.Minecraft.getInstance();
      if (client.player == null) return;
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
         scanned += (long) dim.getX() * dim.getY() * dim.getZ();
         if (scanned > 262144) {
            message(client, "Область чертежа слишком большая.");
            return;
         }
         var offset = part.getPos();
         var start = PositionUtils.getMinCorner(offset,
            PositionUtils.getRelativeEndPositionFromAreaSize(size).offset(offset));
         var origin = placement.getOrigin().offset(PositionUtils.getTransformedBlockPos(offset, placement.getMirror(), placement.getRotation()));
         var subMirror = part.getMirror();
         if (subMirror != net.minecraft.world.level.block.Mirror.NONE &&
            (placement.getRotation() == net.minecraft.world.level.block.Rotation.CLOCKWISE_90 || placement.getRotation() == net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90)) {
            subMirror = subMirror == net.minecraft.world.level.block.Mirror.FRONT_BACK ? net.minecraft.world.level.block.Mirror.LEFT_RIGHT : net.minecraft.world.level.block.Mirror.FRONT_BACK;
         }
         var rotation = placement.getRotation().getRotated(part.getRotation());
         for (int y = 0; y < dim.getY(); y++) {
            for (int z = 0; z < dim.getZ(); z++) {
               for (int x = 0; x < dim.getX(); x++) {
                  var state = container.get(x, y, z);
                  if (state.isAir()) continue;
                  if (!Blueprint.supported(state)) {
                     skipped++;
                     continue;
                  }
                  var relative = start.offset(x - offset.getX(), y - offset.getY(), z - offset.getZ());
                  var pos = PositionUtils.getTransformedPlacementPosition(relative, placement, part).offset(origin);
                  if (pos.distSqr(client.player.blockPosition()) > Blueprint.RADIUS * Blueprint.RADIUS) {
                     message(client, "Подойди ближе к размещённой схеме.");
                     return;
                  }
                  var rotated = state.mirror(placement.getMirror()).mirror(subMirror).rotate(rotation);
                  int stateId = net.minecraft.world.level.block.Block.getId(rotated);
                  Integer previous = cells.putIfAbsent(pos.asLong(), stateId);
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
      screen.onClose();
   }

   private static void message(net.minecraft.client.Minecraft client, String message) {
      client.player.sendSystemMessage(net.minecraft.network.chat.Component.literal(message));
   }
}
