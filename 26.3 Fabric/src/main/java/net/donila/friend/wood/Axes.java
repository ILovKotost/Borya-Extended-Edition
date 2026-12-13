package net.donila.friend.wood;

import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class Axes {
   private Axes() {
   }

   public static int ступень(net.minecraft.world.item.ItemStack чем) {
      return чем.is(net.minecraft.tags.ItemTags.AXES) ? net.donila.friend.port.ToolKinds.material(чем).tier() : 0;
   }

   public static int умеет() {
      return OpenSkills.инструменты();
   }

   public static boolean годится(net.minecraft.world.item.ItemStack чем) {
      int с = ступень(чем);
      return с > 0 && с <= умеет();
   }

   public static double скорость(net.minecraft.world.item.ItemStack топор) {
      double с = топор.getDestroySpeed(net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState());
      return с > 1.0 ? с + Чары.эффективность(топор) : с;
   }

   public static int ранг(net.minecraft.world.item.ItemStack топор) {
      if (ступень(топор) == 0) {
         return 0;
      } else {
         int быстрота = (int)Math.min(499L, Math.round(скорость(топор) * 10.0));
         return (золотой(топор) ? 1 : 500) + быстрота;
      }
   }

   private static boolean золотой(net.minecraft.world.item.ItemStack топор) {
      return (net.donila.friend.port.ToolKinds.material(топор) != net.donila.friend.port.ToolKinds.Material.NONE) && net.donila.friend.port.ToolKinds.material(топор) == net.donila.friend.port.ToolKinds.Material.GOLD;
   }

   public static net.minecraft.world.item.ItemStack лучший(WalkerEntity who) {
      net.minecraft.world.item.ItemStack лучший = годится(who.getMainHandItem()) ? who.getMainHandItem() : net.minecraft.world.item.ItemStack.EMPTY;

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (годится(s) && ранг(s) > ранг(лучший)) {
            лучший = s;
         }
      }

      return лучший;
   }

   public static int ступеньУ(WalkerEntity who) {
      int с = годится(who.getMainHandItem()) ? ступень(who.getMainHandItem()) : 0;

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (годится(s)) {
            с = Math.max(с, ступень(s));
         }
      }

      return с;
   }

   public static int сколько(int ступень, int выбрано) {
      if (ступень < 4) {
         return ступень >= 2 ? 32 : 16;
      } else {
         boolean можно = выбрано == 16 || выбрано == 32 || выбрано == 64 || ступень >= 5 && выбрано == 128;
         return можно ? выбрано : 32;
      }
   }
}
