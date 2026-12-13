package net.donila.friend.item;

import java.util.List;
import net.donila.friend.skills.MineProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;

public final class КиркаХозяйки {
   private static final String МЕТКА = "mcfriend_kirka_hozyaiki";
   public static final int БЛОКОВ = 40;
   public static final int ТРЕЩИТ = 5;

   private КиркаХозяйки() {
   }

   public static net.minecraft.world.item.ItemStack новая() {
      net.minecraft.world.item.ItemStack s = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WOODEN_PICKAXE);
      s.set(net.minecraft.core.component.DataComponents.ITEM_NAME, net.minecraft.network.chat.Component.literal("Кирка прежней хозяйки"));
      s.set(
         net.minecraft.core.component.DataComponents.LORE,
         new net.minecraft.world.item.component.ItemLore(
            List.of(
               net.minecraft.network.chat.Component.literal("Досталась Боре от прежней хозяйки. Совсем старая.")
                  .withStyle(стиль -> стиль.withColor(net.minecraft.ChatFormatting.GRAY).withItalic(false))
            )
         )
      );
      net.minecraft.nbt.CompoundTag метка = new net.minecraft.nbt.CompoundTag();
      метка.putBoolean("mcfriend_kirka_hozyaiki", true);
      s.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(метка));
      s.setDamageValue(Math.max(0, s.getMaxDamage() - 40));
      return s;
   }

   public static boolean она(net.minecraft.world.item.ItemStack s) {
      if (!s.isEmpty() && s.is(net.minecraft.world.item.Items.WOODEN_PICKAXE)) {
         net.minecraft.world.item.component.CustomData д = (net.minecraft.world.item.component.CustomData)s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
         return д != null && д.copyTag().getBoolean("mcfriend_kirka_hozyaiki").orElse(false);
      } else {
         return false;
      }
   }

   public static boolean спрятана(net.minecraft.world.item.ItemStack s) {
      return она(s) && !MineProgress.взят("к1");
   }

   public static int осталось(net.minecraft.world.item.ItemStack s) {
      return s.getMaxDamage() - s.getDamageValue();
   }
}
