package net.donila.friend.entity;

import com.mojang.datafixers.util.Pair;
import net.donila.friend.McFriend;
import net.donila.friend.okno.ОкноБори;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BoryaBag extends net.minecraft.world.inventory.AbstractContainerMenu {
   public static final net.minecraft.world.inventory.MenuType<BoryaBag> ТИП = net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.MENU, McFriend.id("borya_bag"), new net.minecraft.world.inventory.MenuType<BoryaBag>(BoryaBag::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET)
   );
   static final int МЕШОК = 27;
   public static final int РУКА = 27;
   public static final int БРОНЯ = 28;
   public static final int ЯЧЕЙКИ = 32;
   public static final int БОРИНЫХ = 51 + МешокБори.ЗАПАСНЫЕ.length;
   private final net.minecraft.world.inventory.DataSlot расширен = net.minecraft.world.inventory.DataSlot.standalone();
   public static final int РУКА_X = -30;
   public static final int РУКА_Y = 18;
   public static final int БРОНЯ_Y = 48;
   public static final int РЯДОВ = 6;
   private final net.minecraft.world.Container мешок;
   private final BoryaEntity чей;
   private static final net.minecraft.resources.Identifier[] СИЛУЭТ_БРОНИ = new net.minecraft.resources.Identifier[]{
      net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_HELMET, net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, net.minecraft.world.inventory.InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
   };

   public static void register() {
      AttackEntityCallback.EVENT.register((AttackEntityCallback)(игрок, мир, рука, кто, попал) -> {
         if (кто instanceof BoryaEntity боря && можно(игрок)) {
            if (!мир.isClientSide()) {
               открыть(игрок, боря);
            }

            return net.minecraft.world.InteractionResult.SUCCESS;
         } else {
            return net.minecraft.world.InteractionResult.PASS;
         }
      });
   }

   public static boolean можно(net.minecraft.world.entity.player.Player игрок) {
      return игрок.isShiftKeyDown() && игрок.getAbilities().instabuild && !игрок.isSpectator();
   }

   public static void открыть(net.minecraft.world.entity.player.Player игрок, BoryaEntity боря) {
      if (!боря.allowsCompanionUse(игрок)) return;
      игрок.openMenu(new net.minecraft.world.SimpleMenuProvider((id, твой, кто) -> new BoryaBag(id, твой, боря), net.minecraft.network.chat.Component.literal("Мешок Бори")));
   }

   public BoryaBag(int id, net.minecraft.world.entity.player.Inventory твой) {
      this(id, твой, new МешокБори(), new net.minecraft.world.SimpleContainer(1), new ОкноБори.Броня(null), null);
   }

   public BoryaBag(int id, net.minecraft.world.entity.player.Inventory твой, BoryaEntity боря) {
      this(id, твой, боря.bag(), new BoryaBag.Рука(боря), new ОкноБори.Броня(боря), боря);
   }

   private BoryaBag(int id, net.minecraft.world.entity.player.Inventory твой, net.minecraft.world.Container мешок, net.minecraft.world.Container рука, net.minecraft.world.Container броня, BoryaEntity боря) {
      super(ТИП, id);
      this.мешок = мешок;
      this.чей = боря;
      мешок.startOpen(твой.player);

      for (int ряд = 0; ряд < 3; ряд++) {
         for (int i = 0; i < 9; i++) {
            this.addSlot(new net.minecraft.world.inventory.Slot(мешок, i + ряд * 9, 8 + i * 18, 18 + ряд * 18));
         }
      }

      this.addSlot(new net.minecraft.world.inventory.Slot(рука, 0, -30, 18));

      for (int i = 0; i < 4; i++) {
         this.addSlot(new BoryaBag.Своё(броня, i, -30, 48 + i * 18, СИЛУЭТ_БРОНИ[i]));
      }

      for (int i = 0; i < МешокБори.В_ОКНЕ.length; i++) {
         this.addSlot(new BoryaBag.Своё(мешок, МешокБори.В_ОКНЕ[i], 8 + i * 18, 72, МешокБори.контур(МешокБори.В_ОКНЕ[i])));
      }

      this.addSlot(new BoryaBag.Своё(мешок, 35, 8, 90, МешокБори.контур(35)));
      this.addSlot(new BoryaBag.Своё(мешок, 36, 26, 90, МешокБори.контур(36)));

      for (int i = 0; i < МешокБори.ЗАПАСНЫЕ.length; i++) {
         this.addSlot(new BoryaBag.Своё(мешок, МешокБори.ЗАПАСНЫЕ[i], 8 + (2 + i) * 18, 90, МешокБори.контур(МешокБори.ЗАПАСНЫЕ[i])));
      }

      if (боря != null && net.donila.friend.skills.OpenSkills.открыт("borya", "мешок")) {
         this.расширен.set(1);
      }
      this.addDataSlot(this.расширен);
      for (int i = 0; i < 9; i++) {
         this.addSlot(new ДопЯчейка(мешок, МешокБори.ДОПОЛНИТЕЛЬНЫЕ + i, 8 + i * 18, расширен));
      }

      int вниз = 36;

      for (int ряд = 0; ряд < 3; ряд++) {
         for (int i = 0; i < 9; i++) {
            this.addSlot(new net.minecraft.world.inventory.Slot(твой, i + ряд * 9 + 9, 8 + i * 18, 103 + вниз + ряд * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlot(new net.minecraft.world.inventory.Slot(твой, i, 8 + i * 18, 161 + вниз));
      }
   }

   public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
      net.minecraft.world.inventory.Slot slot = (net.minecraft.world.inventory.Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         net.minecraft.world.item.ItemStack s = slot.getItem();
         net.minecraft.world.item.ItemStack было = s.copy();
         if (index < БОРИНЫХ) {
            if (!this.moveItemStackTo(s, БОРИНЫХ, this.slots.size(), true)) {
               return net.minecraft.world.item.ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(s, 0, 27, false) && (this.расширен.get() == 0 || !this.moveItemStackTo(s, БОРИНЫХ - 9, БОРИНЫХ, false))) {
            return net.minecraft.world.item.ItemStack.EMPTY;
         }

         if (s.isEmpty()) {
            slot.setByPlayer(net.minecraft.world.item.ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         return было;
      } else {
         return net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   public boolean stillValid(net.minecraft.world.entity.player.Player player) {
      return this.чей == null || this.чей.isAlive() && player.level() == this.чей.level() && player.distanceToSqr(this.чей) <= 64.0 && !player.isSpectator() && this.чей.allowsCompanionUse(player);
   }

   public void removed(net.minecraft.world.entity.player.Player player) {
      super.removed(player);
      this.мешок.stopOpen(player);
   }

   public boolean расширен() {
      return this.расширен.get() != 0;
   }

   private static final class ДопЯчейка extends net.minecraft.world.inventory.Slot {
      private final net.minecraft.world.inventory.DataSlot расширен;

      ДопЯчейка(net.minecraft.world.Container мешок, int slot, int x, net.minecraft.world.inventory.DataSlot расширен) {
         super(мешок, slot, x, 108);
         this.расширен = расширен;
      }

      public boolean mayPlace(net.minecraft.world.item.ItemStack stack) {
         return this.расширен.get() != 0;
      }

      public boolean isActive() {
         return this.расширен.get() != 0 || this.hasItem();
      }
   }

   private static final class Рука implements net.minecraft.world.Container {
      private final BoryaEntity боря;

      Рука(BoryaEntity боря) {
         this.боря = боря;
      }

      public int getContainerSize() {
         return 1;
      }

      public boolean isEmpty() {
         return this.боря.getMainHandItem().isEmpty();
      }

      public net.minecraft.world.item.ItemStack getItem(int i) {
         return this.боря.getMainHandItem();
      }

      public net.minecraft.world.item.ItemStack removeItem(int i, int сколько) {
         net.minecraft.world.item.ItemStack вРуке = this.боря.getMainHandItem();
         if (!вРуке.isEmpty() && сколько > 0) {
            net.minecraft.world.item.ItemStack взял = вРуке.split(сколько);
            if (вРуке.isEmpty()) {
               this.боря.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            }

            return взял;
         } else {
            return net.minecraft.world.item.ItemStack.EMPTY;
         }
      }

      public net.minecraft.world.item.ItemStack removeItemNoUpdate(int i) {
         net.minecraft.world.item.ItemStack вРуке = this.боря.getMainHandItem();
         this.боря.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
         return вРуке;
      }

      public void setItem(int i, net.minecraft.world.item.ItemStack s) {
         this.боря.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, s);
         this.боря.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 2.0F);
      }

      public void setChanged() {
      }

      public boolean stillValid(net.minecraft.world.entity.player.Player player) {
         return true;
      }

      public void clearContent() {
         this.боря.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
      }
   }

   private static final class Своё extends net.minecraft.world.inventory.Slot {
      private final net.minecraft.resources.Identifier контур;

      Своё(net.minecraft.world.Container ящик, int место, int x, int y, net.minecraft.resources.Identifier контур) {
         super(ящик, место, x, y);
         this.контур = контур;
      }

      public boolean mayPlace(net.minecraft.world.item.ItemStack s) {
         return this.container.canPlaceItem(this.getContainerSlot(), s);
      }

      public net.minecraft.resources.Identifier getNoItemIcon() {
         return this.контур;
      }
   }
}
