package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ОкноБори extends net.minecraft.world.inventory.AbstractContainerMenu {
   public static final net.minecraft.world.inventory.MenuType<ОкноБори> ТИП = (net.minecraft.world.inventory.MenuType<ОкноБори>)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.MENU, McFriend.id("borya_window"), new net.minecraft.world.inventory.MenuType(ОкноБори::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET)
   );
   public static final int БОРИНЫХ = 12;
   public static final int ПЕРВАЯ_БРОНЯ = 8;
   public static final net.minecraft.world.entity.EquipmentSlot[] БРОНЯ = new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
   private final BoryaEntity чей;
   public final МирВокругБори.Послано мир = new МирВокругБори.Послано();

   public ОкноБори(int id, net.minecraft.world.entity.player.Inventory твой) {
      this(id, new МешокБори(), new ОкноБори.Броня(null), null);
   }

   public ОкноБори(int id, net.minecraft.world.entity.player.Inventory твой, BoryaEntity боря) {
      this(id, боря.bag(), new ОкноБори.Броня(боря), боря);
   }

   private ОкноБори(int id, net.minecraft.world.Container мешок, net.minecraft.world.Container броня, BoryaEntity боря) {
      super(ТИП, id);
      this.чей = боря;

      for (int i = 0; i < МешокБори.В_ОКНЕ.length; i++) {
         this.addSlot(new ОкноБори.Смотреть(мешок, МешокБори.В_ОКНЕ[i]));
      }

      for (int i = 0; i < БРОНЯ.length; i++) {
         this.addSlot(new ОкноБори.Смотреть(броня, i));
      }
   }

   public BoryaEntity чей() {
      return this.чей;
   }

   public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
      return net.minecraft.world.item.ItemStack.EMPTY;
   }

   public void clicked(int slot, int button, net.minecraft.world.inventory.ContainerInput type, net.minecraft.world.entity.player.Player player) {
   }

   public boolean stillValid(net.minecraft.world.entity.player.Player player) {
      return this.чей == null || this.чей.isAlive() && !this.чей.isRemoved();
   }

   public static final class Броня implements net.minecraft.world.Container {
      private final BoryaEntity боря;
      private final net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> у_клиента = net.minecraft.core.NonNullList.withSize(4, net.minecraft.world.item.ItemStack.EMPTY);

      public Броня(BoryaEntity боря) {
         this.боря = боря;
      }

      public int getContainerSize() {
         return 4;
      }

      public boolean isEmpty() {
         for (int i = 0; i < 4; i++) {
            if (!this.getItem(i).isEmpty()) {
               return false;
            }
         }

         return true;
      }

      public net.minecraft.world.item.ItemStack getItem(int i) {
         return this.боря == null ? (net.minecraft.world.item.ItemStack)this.у_клиента.get(i) : this.боря.getItemBySlot(ОкноБори.БРОНЯ[i]);
      }

      public net.minecraft.world.item.ItemStack removeItem(int i, int сколько) {
         net.minecraft.world.item.ItemStack там = this.getItem(i);
         if (!там.isEmpty() && сколько > 0) {
            net.minecraft.world.item.ItemStack взял = там.split(сколько);
            if (там.isEmpty()) {
               this.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
            }

            return взял;
         } else {
            return net.minecraft.world.item.ItemStack.EMPTY;
         }
      }

      public net.minecraft.world.item.ItemStack removeItemNoUpdate(int i) {
         net.minecraft.world.item.ItemStack там = this.getItem(i);
         this.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
         return там;
      }

      public void setItem(int i, net.minecraft.world.item.ItemStack s) {
         if (this.боря == null) {
            this.у_клиента.set(i, s);
         } else {
            this.боря.setItemSlot(ОкноБори.БРОНЯ[i], s);
         }
      }

      public boolean canPlaceItem(int i, net.minecraft.world.item.ItemStack s) {
         net.minecraft.world.entity.EquipmentSlot в = net.donila.friend.port.ArmorKinds.slot(s);
         return в == ОкноБори.БРОНЯ[i];
      }

      public int getMaxStackSize() {
         return 1;
      }

      public void setChanged() {
      }

      public boolean stillValid(net.minecraft.world.entity.player.Player player) {
         return true;
      }

      public void clearContent() {
         for (int i = 0; i < 4; i++) {
            this.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
         }
      }
   }

   private static final class Смотреть extends net.minecraft.world.inventory.Slot {
      Смотреть(net.minecraft.world.Container ящик, int место) {
         super(ящик, место, 0, 0);
      }

      public boolean mayPlace(net.minecraft.world.item.ItemStack s) {
         return false;
      }

      public boolean mayPickup(net.minecraft.world.entity.player.Player player) {
         return false;
      }
   }
}
