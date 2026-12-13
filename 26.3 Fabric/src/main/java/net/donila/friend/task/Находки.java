package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.MineProgress;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.registries.Registries;

final class Находки {
   private Находки() {}

   static void послеРуды(BoryaEntity боря, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if (!MineProgress.взят("находки")) {
         return;
      }

      // One roll per successfully mined ore block, with a total chance of 2%.
      int бросок = боря.getRandom().nextInt(100);
      if (бросок >= 2) {
         return;
      }

      int вид = боря.getRandom().nextInt(3);
      net.minecraft.world.item.ItemStack находка = switch (вид) {
         case 0 -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE);
         case 1 -> new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MUSIC_DISC_CAT);
         default -> net.minecraft.world.item.enchantment.EnchantmentHelper.createBook(new net.minecraft.world.item.enchantment.EnchantmentInstance(
            мир.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY), 2));
      };

      net.minecraft.world.item.ItemStack остаток = боря.stow(находка);
      if (!остаток.isEmpty()) {
         net.minecraft.world.level.block.Block.popResource(мир, где, остаток);
         return;
      }
      String имя = switch (вид) {
         case 0 -> "золотое яблоко";
         case 1 -> "пластинку Cat";
         default -> "книгу «Эффективность II»";
      };
      СвояШахта.Поход поход = боря.свояШахта().поход();
      if (поход != null) {
         поход.находка = имя;
      } else {
         var игрок = мир.getNearestPlayer(боря.getX(), боря.getY(), боря.getZ(), 8.0, кто -> кто.isAlive());
         if (игрок != null) {
            боря.свояШахта().память.находка = имя;
            боря.свояШахта().память.кому = игрок.getUUID();
         }
      }
   }
   static net.minecraft.world.item.Item тип(String имя) {
      return switch (имя) {
         case "золотое яблоко" -> net.minecraft.world.item.Items.GOLDEN_APPLE;
         case "пластинку Cat" -> net.minecraft.world.item.Items.MUSIC_DISC_CAT;
         case "книгу «Эффективность II»" -> net.minecraft.world.item.Items.ENCHANTED_BOOK;
         default -> null;
      };
   }

   static void показать(BoryaEntity боря, net.minecraft.world.entity.player.Player игрок, String имя, net.minecraft.world.item.ItemStack вРуке) {
      var тип = тип(имя);
      if (тип == null) return;
      if (вРуке != null && боря.getOffhandItem() == вРуке) {
         сообщить(боря, игрок, имя, вРуке);
         return;
      }
      var мешок = боря.bag();
      for (int i = 0; i < мешок.getContainerSize(); i++) {
         var вещь = мешок.getItem(i);
         if (вещь.is(тип)) {
            сообщить(боря, игрок, имя, вещь);
            return;
         }
      }
   }
   private static void сообщить(BoryaEntity боря, net.minecraft.world.entity.player.Player игрок, String имя, net.minecraft.world.item.ItemStack вещь) {
      боря.bubble().сказать("Смотри, я нашёл " + имя + "!");
      игрок.sendSystemMessage(net.minecraft.network.chat.Component.literal("Находка Бори: ").append(вещь.getDisplayName()));
   }
}
