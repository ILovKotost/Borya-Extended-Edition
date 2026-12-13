package net.donila.friend.client;

import java.util.*;
import net.donila.friend.McFriend;
import net.donila.friend.blueprint.Blueprint;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
final class BlueprintScreen extends net.minecraft.client.gui.screens.Screen {
   private static final net.minecraft.resources.Identifier ART = McFriend.id("textures/gui/blueprint.png");
   private final String name;
   private final List<Map.Entry<net.minecraft.world.item.Item, Integer>> materials;
   private int offset;

   static void register() {
      UseItemCallback.EVENT.register((player, world, hand) -> {
         var stack = player.getItemInHand(hand);
         if (world.isClientSide() && stack.is(Blueprint.ITEM)) {
            var data = Blueprint.data(stack);
            var cells = Blueprint.cells(data, world.registryAccess());
            net.minecraft.client.Minecraft.getInstance().gui.setScreen(new BlueprintScreen(data.getString("name").orElse(""), cells));
            return net.minecraft.world.InteractionResult.CONSUME.heldItemTransformedTo(stack);
         }
         return net.minecraft.world.InteractionResult.PASS;
      });
   }

   private BlueprintScreen(String name, List<Blueprint.Cell> cells) {
      super(net.minecraft.network.chat.Component.literal("Чертёж"));
      this.name = name.isBlank() ? "Чертёж" : name;
      var counts = new LinkedHashMap<net.minecraft.world.item.Item, Integer>();
      cells.stream().filter(Blueprint::primary).forEach(cell -> counts.merge(cell.state().getBlock().asItem(), 1, Integer::sum));
      this.materials = new ArrayList<>(counts.entrySet());
      this.materials.sort(Map.Entry.<net.minecraft.world.item.Item, Integer>comparingByValue().reversed());
   }

   private int rows() { return Math.max(1, (height - 92) / 16); }

   @Override
   public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
      offset = Math.max(0, Math.min(Math.max(0, materials.size() - rows()), offset - (int) Math.signum(vertical)));
      return true;
   }

   @Override
   public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g, int x, int y, float delta) {
      extractBackground(g, x, y, delta);
      int width = Math.min(324, this.width - 12);
      int left = (this.width - width) / 2;
      int panelHeight = Math.min(height - 12, 70 + Math.min(rows(), Math.max(5, materials.size())) * 16);
      int top = (height - panelHeight) / 2;
      g.fill(left, top, left + width, top + panelHeight, 0xff0b2346);
      g.fill(left + 1, top + 1, left + width - 1, top + panelHeight - 1, 0xff122e57);
      g.centeredText(font, font.plainSubstrByWidth(name, width - 16, false), width / 2, top + 11, 0xffd4faff);
      int artWidth = width / 2 - 15;
      int artHeight = artWidth * 78 / 128;
      int listX = left + artWidth + 16;
      g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, ART, left + 8, top + 34, 0, 0, artWidth, artHeight, 128, 78, 128, 78);
      g.text(font, "Материалы", listX, top + 32, 0xff75e7ff, false);
      int count = Math.min(rows(), materials.size() - offset);
      for (int i = 0; i < count; i++) {
         var entry = materials.get(i + offset);
         var item = new net.minecraft.world.item.ItemStack(entry.getKey());
         int row = top + 45 + i * 16;
         g.item(item, listX, row);
         String label = entry.getValue() + " × " + item.getHoverName().getString();
         g.text(font, font.plainSubstrByWidth(label, Math.max(0, width - (listX - left) - 30), false), listX + 20, row + 4, 0xffe5f4ff, false);
      }
      g.centeredText(font, "Брось чертёж Боре · R для подтверждения", width / 2, top + panelHeight - 14, 0xff9fdaee);
   }

   @Override
   public boolean isPauseScreen() { return false; }
}
