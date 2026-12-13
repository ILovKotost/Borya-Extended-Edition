package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.ChatFormatting;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot.Type;

public final class Снаряжение {
   public static int умеетНаСтенде;
   static final int ЖДЁТ = 600;
   static final double ПРОСИТ_БЛИЖЕ = 8.0;
   static final int УБРАТЬ_ПОСЛЕ = 40;
   private BoryaEntity.Подобрал виделПодарок;
   private long дракаВ = -4611686018427387904L;
   private long лукВзялВ = -4611686018427387904L;
   private long щитВзялВ = -4611686018427387904L;
   private int просилМеч;
   private int просилБроню;
   private long ждётС = -1L;
   private boolean ждётБроню;
   public static boolean размахНаСтенде;
   public static boolean прыжокНаСтенде;
   public static boolean лукНаСтенде;
   public static boolean щитНаСтенде;
   public static boolean скелетыНаСтенде;
   public static boolean криперНаСтенде;
   private net.minecraft.world.item.ItemStack мечДраки = net.minecraft.world.item.ItemStack.EMPTY;
   private final Инструменты инструменты = new Инструменты();
   private Снаряжение.Получено получено;
   private Снаряжение.Обратно обратно;

   boolean лукТолькоВзял(BoryaEntity who) {
      return who.level().getGameTime() == this.лукВзялВ;
   }

   public boolean щитТолькоВзял(BoryaEntity who) {
      return who.level().getGameTime() == this.щитВзялВ;
   }

   private boolean можно() {
      return умеетНаСтенде > 0 || OpenSkills.бой();
   }

   public static int ступеньМеча(net.minecraft.world.item.ItemStack чем) {
      if (!чем.is(net.minecraft.tags.ItemTags.SWORDS)) return 0;
      var material = net.donila.friend.port.ToolKinds.material(чем);
      return material == net.donila.friend.port.ToolKinds.Material.GOLD ? 3 : material.tier();
   }

   public static int ступеньБрони(net.minecraft.world.item.ItemStack чем) {
      return net.donila.friend.port.ArmorKinds.tier(чем);
   }

   private static boolean умеетМеч(int ступень) {
      return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "м" + ступень));
   }

   static boolean умеетМечом(net.minecraft.world.item.ItemStack меч) {
      return умеетМеч(ступеньМеча(меч));
   }

   static boolean умеетРазмах(BoryaEntity who) {
      return (размахНаСтенде || OpenSkills.открыт("fight", "размах")) && !лучшийМеч(who).isEmpty();
   }

   static boolean умеетПрыжок(BoryaEntity who) {
      return прыжокНаСтенде || OpenSkills.открыт("fight", "прыжок");
   }

   private static boolean навыкЛука() {
      return лукНаСтенде || OpenSkills.открыт("fight", "лук");
   }

   static boolean умеетЛук(BoryaEntity who) {
      return навыкЛука() && !найти(who, net.minecraft.world.item.Items.BOW, true).isEmpty() && !найти(who, net.minecraft.world.item.Items.ARROW, false).isEmpty();
   }

   private static boolean навыкЩита() {
      return щитНаСтенде || OpenSkills.открыт("fight", "щит");
   }

   static boolean умеетЩит() {
      return навыкЩита();
   }

   static boolean навыкКрипера() {
      return криперНаСтенде || OpenSkills.открыт("fight", "крипер");
   }

   static boolean навыкСкелетов() {
      return скелетыНаСтенде || OpenSkills.открыт("fight", "скелеты");
   }

   static boolean умеетЩит(BoryaEntity who) {
      return навыкЩита()
         && (who.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD) || !найти(who, net.minecraft.world.item.Items.SHIELD, false).isEmpty())
         && who.щитМожно();
   }

   boolean достатьЩит(BoryaEntity who) {
      this.дракаВ = who.level().getGameTime();
      if (who.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD)) {
         return true;
      } else {
         net.minecraft.world.item.ItemStack щит = найти(who, net.minecraft.world.item.Items.SHIELD, false);
         net.minecraft.world.Container мешок = who.bag();

         for (int i = 0; i < мешок.getContainerSize() && !щит.isEmpty(); i++) {
            if (мешок.getItem(i) == щит) {
               мешок.setItem(i, who.getOffhandItem());
               who.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, щит);
               this.щитВзялВ = who.level().getGameTime();
               return true;
            }
         }

         return false;
      }
   }

   private static net.minecraft.world.item.ItemStack найти(BoryaEntity who, net.minecraft.world.item.Item что, boolean рука) {
      if (рука && who.getMainHandItem().is(что)) {
         return who.getMainHandItem();
      } else {
         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (who.bag().getItem(i).is(что)) {
               return who.bag().getItem(i);
            }
         }

         return net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   static boolean естьСтрелы(BoryaEntity who) {
      return !найти(who, net.minecraft.world.item.Items.ARROW, false).isEmpty();
   }

   static void минусСтрела(BoryaEntity who, net.minecraft.world.item.ItemStack лук) {
      if (!бесконечный(лук)) {
         найти(who, net.minecraft.world.item.Items.ARROW, false).shrink(1);
      }
   }

   static boolean бесконечный(net.minecraft.world.item.ItemStack лук) {
      return Чары.уровень(лук, net.minecraft.world.item.enchantment.Enchantments.INFINITY) > 0;
   }

   static net.minecraft.world.item.ItemStack лучшийЛук(BoryaEntity who) {
      net.minecraft.world.item.ItemStack лучший = who.getMainHandItem().is(net.minecraft.world.item.Items.BOW) ? who.getMainHandItem() : net.minecraft.world.item.ItemStack.EMPTY;

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (s.is(net.minecraft.world.item.Items.BOW)
            && (лучший.isEmpty() || Чары.уровень(s, net.minecraft.world.item.enchantment.Enchantments.POWER) > Чары.уровень(лучший, net.minecraft.world.item.enchantment.Enchantments.POWER))) {
            лучший = s;
         }
      }

      return лучший;
   }

   void достатьЛук(BoryaEntity who) {
      this.дракаВ = who.level().getGameTime();
      net.minecraft.world.item.ItemStack лук = лучшийЛук(who);
      if (!лук.isEmpty() && лук != who.getMainHandItem()) {
         net.minecraft.world.Container мешок = who.bag();

         for (int i = 0; i < мешок.getContainerSize(); i++) {
            if (мешок.getItem(i) == лук) {
               мешок.setItem(i, who.getMainHandItem());
               who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, лук);
               this.лукВзялВ = who.level().getGameTime();
               return;
            }
         }
      }
   }

   void убратьЛук(BoryaEntity who, net.minecraft.world.entity.Entity цель) {
      net.minecraft.world.item.ItemStack вРуке = who.getMainHandItem();
      if (вРуке.is(net.minecraft.world.item.Items.BOW)) {
         this.вернутьМеч(who, цель);
         if (who.getMainHandItem() == вРуке) {
            net.minecraft.world.Container мешок = who.bag();

            for (int i = 0; i < мешок.getContainerSize(); i++) {
               if (мешок.getItem(i).isEmpty()) {
                  мешок.setItem(i, вРуке);
                  who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                  return;
               }
            }
         }
      }
   }

   private static boolean умеетБроню(int ступень) {
      return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "б" + ступень));
   }

   static boolean умеетЖелезнуюБроню() {
      return умеетБроню(2);
   }

   public void ужеПросил() {
      this.просилМеч = умеетМечДо();
      this.просилБроню = умеетБронюДо();
   }

   private static int умеетМечДо() {
      for (int с = 5; с >= 1; с--) {
         if (умеетМеч(с)) {
            return с;
         }
      }

      return 0;
   }

   private static int умеетБронюДо() {
      for (int с = 4; с >= 1; с--) {
         if (умеетБроню(с)) {
            return с;
         }
      }

      return 0;
   }

   static float уронБезЧар(net.minecraft.world.item.ItemStack меч) {
      return (net.donila.friend.port.ToolKinds.material(меч) != net.donila.friend.port.ToolKinds.Material.NONE) ? net.donila.friend.port.ToolKinds.material(меч).method_8028() + 4.0F : 2.0F;
   }

   public static float урон(net.minecraft.world.item.ItemStack меч, net.minecraft.world.entity.Entity цель) {
      float урон = уронБезЧар(меч);
      int острота = Чары.уровень(меч, net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
      if (острота > 0) {
         урон += 0.5F * острота + 0.5F;
      }

      if (цель != null && цель.typeHolder().is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_SMITE)) {
         урон += 2.5F * Чары.уровень(меч, net.minecraft.world.item.enchantment.Enchantments.SMITE);
      }

      if (цель != null && цель.typeHolder().is(net.minecraft.tags.EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
         урон += 2.5F * Чары.уровень(меч, net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS);
      }

      return урон;
   }

   public static float силаМеча(net.minecraft.world.item.ItemStack меч) {
      return урон(меч, null);
   }

   static double очкиМеча(net.minecraft.world.item.ItemStack меч, net.minecraft.world.entity.Entity цель) {
      return ступеньМеча(меч) > 0 ? 3.0 * (урон(меч, цель) - 3.0F) : 0.0;
   }

   static net.minecraft.world.item.ItemStack лучшийМеч(BoryaEntity who, net.minecraft.world.entity.Entity цель) {
      net.minecraft.world.item.ItemStack вРуке = who.getMainHandItem();
      net.minecraft.world.item.ItemStack лучший = умеетМеч(ступеньМеча(вРуке)) ? вРуке : net.minecraft.world.item.ItemStack.EMPTY;
      float сила = лучший.isEmpty() ? 0.0F : урон(лучший, цель);

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (умеетМеч(ступеньМеча(s))) {
            float с = урон(s, цель);
            if (лучший.isEmpty() || с > сила) {
               лучший = s;
               сила = с;
            }
         }
      }

      return лучший;
   }

   static net.minecraft.world.item.ItemStack лучшийМеч(BoryaEntity who) {
      return лучшийМеч(who, null);
   }

   static boolean незеритВесь(BoryaEntity who) {
      if (!естьМеч(who, 5)) {
         return false;
      } else {
         for (net.minecraft.world.entity.EquipmentSlot место : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (место.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR && ступеньБрони(who.getItemBySlot(место)) < 4) {
               return false;
            }
         }

         return true;
      }
   }

   private static boolean естьМеч(BoryaEntity who, int ступень) {
      if (!умеетМеч(ступень)) {
         return false;
      } else if (ступеньМеча(who.getMainHandItem()) == ступень) {
         return true;
      } else {
         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (ступеньМеча(who.bag().getItem(i)) == ступень) {
               return true;
            }
         }

         return false;
      }
   }

   static double очкиБрони(net.minecraft.world.item.ItemStack часть) {
      var slot = net.donila.friend.port.ArmorKinds.slot(часть);
      return slot != null && net.donila.friend.port.ArmorKinds.isArmor(часть)
         ? net.donila.friend.port.ArmorKinds.defense(часть, slot) / 2.0 + 0.5 * Чары.уровень(часть, net.minecraft.world.item.enchantment.Enchantments.PROTECTION)
         : 0.0;
   }

   static double бонус(BoryaEntity who, boolean стрелки, net.minecraft.world.entity.Entity цель) {
      double бонус = очкиМеча(who.снаряжение().мечДляДраки(who, цель), цель);
      if (умеетЛук(who)) {
         бонус += стрелки ? 1.0 : 3.0;
      }

      if (умеетЩит(who)) {
         бонус += стрелки ? 8.0 : 6.0;
      }

      for (net.minecraft.world.entity.EquipmentSlot место : net.minecraft.world.entity.EquipmentSlot.values()) {
         if (место.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR) {
            бонус += очкиБрони(who.getItemBySlot(место));
         }
      }

      return бонус;
   }

   void достатьМеч(BoryaEntity who, net.minecraft.world.entity.Entity цель) {
      this.дракаВ = who.level().getGameTime();
      this.мечДраки = лучшийМеч(who, цель);
      this.вРуку(who, this.мечДраки);
   }

   void вернутьМеч(BoryaEntity who, net.minecraft.world.entity.Entity цель) {
      if (!есть(who, this.мечДраки)) {
         this.достатьМеч(who, цель);
      } else {
         this.дракаВ = who.level().getGameTime();
         this.вРуку(who, this.мечДраки);
      }
   }

   net.minecraft.world.item.ItemStack мечДляДраки(BoryaEntity who, net.minecraft.world.entity.Entity цель) {
      return who.tasks().current() instanceof Fight && есть(who, this.мечДраки) ? this.мечДраки : лучшийМеч(who, цель);
   }

   private static boolean есть(BoryaEntity who, net.minecraft.world.item.ItemStack вещь) {
      if (вещь.isEmpty()) {
         return false;
      } else if (who.getMainHandItem() == вещь) {
         return true;
      } else {
         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            if (who.bag().getItem(i) == вещь) {
               return true;
            }
         }

         return false;
      }
   }

   private void вРуку(BoryaEntity who, net.minecraft.world.item.ItemStack вещь) {
      if (!вещь.isEmpty() && вещь != who.getMainHandItem()) {
         net.minecraft.world.Container мешок = who.bag();

         for (int i = 0; i < мешок.getContainerSize(); i++) {
            if (мешок.getItem(i) == вещь) {
               мешок.setItem(i, who.getMainHandItem());
               who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, вещь);
               return;
            }
         }
      }
   }

   void дерётся(BoryaEntity who) {
      this.дракаВ = who.level().getGameTime();
   }

   public boolean ждёт() {
      return this.ждётС >= 0L;
   }

   public boolean ждётБроню() {
      return this.ждётБроню;
   }

   public void покаТак(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      this.ждётС = -1L;
      who.ответить(Lines.БОЙ_КУЛАКАМИ, ты, Set.of(this.ждётБроню ? "броня" : "меч"));
   }

   public Инструменты инструменты() {
      return this.инструменты;
   }

   public void тик(BoryaEntity who) {
      this.инструменты.тик(who);
      if (this.можно()) {
         long сейчас = who.level().getGameTime();
         net.minecraft.world.item.ItemStack вРуке = who.getMainHandItem();
         if ((ступеньМеча(вРуке) > 0 || вРуке.is(net.minecraft.world.item.Items.BOW)) && сейчас - this.дракаВ > 40L && !(who.tasks().current() instanceof Fight)) {
            this.мечДраки = net.minecraft.world.item.ItemStack.EMPTY;
            net.minecraft.world.Container мешок = who.bag();

            for (int i = 0; i < мешок.getContainerSize(); i++) {
               if (мешок.getItem(i).isEmpty()) {
                  мешок.setItem(i, вРуке);
                  who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                  break;
               }
            }
         }

         net.minecraft.world.item.ItemStack вЛевой = who.getOffhandItem();
         if (вЛевой.is(net.minecraft.world.item.Items.SHIELD)
            && сейчас - this.дракаВ > 40L
            && !(who.tasks().current() instanceof Fight)
            && !(who.tasks().current() instanceof Вернуть)
            && !who.щитПоднят()) {
            net.minecraft.world.Container мешок = who.bag();

            for (int ix = 0; ix < мешок.getContainerSize(); ix++) {
               if (мешок.getItem(ix).isEmpty()) {
                  мешок.setItem(ix, вЛевой);
                  who.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                  break;
               }
            }
         }

         BoryaEntity.Подобрал п = who.подобрал();
         if (п != null && п != this.виделПодарок) {
            this.виделПодарок = п;
            if (п.от() != null) {
               this.подарок(who, п.что(), п.от());
            }
         }

         this.просить(who, сейчас);
      }
   }

   Снаряжение.Получено получено() {
      return this.получено;
   }

   void забытьПолученное() {
      this.получено = null;
   }

   public boolean показать(BoryaEntity who, net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от, net.minecraft.resources.Identifier вид, Set<String> метки) {
      if (!Получил.можно(who)) {
         return false;
      } else {
         this.получено = new Снаряжение.Получено(что, от, вид, метки, who.level().getGameTime());
         return true;
      }
   }

   static net.minecraft.resources.Identifier неУмею(net.minecraft.world.item.ItemStack что) {
      return что.is(net.minecraft.tags.ItemTags.SHOVELS)
         ? Lines.ЛОПАТА_НЕ_УМЕЮ
         : (что.is(net.minecraft.tags.ItemTags.AXES) ? Lines.ДРОВА_НЕ_УМЕЮ : Lines.БОЙ_НЕ_УМЕЮ);
   }

   public void подарок(BoryaEntity who, net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от) {
      if (!МешокБори.лопатаНеПоСилам(что)) {
         if (!что.is(net.minecraft.world.item.Items.BOW) && !что.is(net.minecraft.world.item.Items.ARROW) && !что.is(net.minecraft.world.item.Items.SHIELD)) {
            int меч = ступеньМеча(что);
            int броня = ступеньБрони(что);
            if (меч == 0 && броня == 0) {
               if (this.ждётС >= 0L) {
                  this.ждётС = who.level().getGameTime();
                  if (Цветы.вид(что) == null && !МешокБори.блок(что) && Инструменты.род(что) == null) {
                     who.ответить(Lines.БОЙ_ДРУГОЕ, от, Set.of(this.ждётБроню ? "броня" : "меч"));
                  }
               }
            } else {
               Set<String> метки = new HashSet<>();
               метки.add(меч > 0 ? "меч" : "броня");
               метки.add(меч > 0 ? видМеча(что) : видБрони(что));
               if (умеетМеч(4)) {
                  метки.add("умеет алмазный");
               }

               boolean умеет = меч > 0 ? умеетМеч(меч) : умеетБроню(броня);
               if (!умеет) {
                  this.отдатьОбратно(who, что, от, метки);
                  от.sendSystemMessage(
                     net.minecraft.network.chat.Component.translatable(меч > 0 ? "mcfriend.gear.no_sword" : "mcfriend.gear.no_armor").withStyle(net.minecraft.ChatFormatting.GRAY));
                  McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", что.getItem());
               } else {
                  boolean просил = this.ждётС >= 0L && !this.ждётБроню;
                  this.ждётС = -1L;
                  if (броня > 0) {
                     надеть(who);
                  }

                  if (!просил || меч == 0 || !this.показать(who, что, от, Lines.БОЙ_ВЗЯЛ, метки)) {
                     who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
                  }

                  McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", что.getItem());
               }
            }
         } else {
            this.подарокЛук(who, что, от);
         }
      }
   }

   private void подарокЛук(BoryaEntity who, net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от) {
      boolean щит = что.is(net.minecraft.world.item.Items.SHIELD);
      boolean стрелы = что.is(net.minecraft.world.item.Items.ARROW);
      boolean умеет = щит ? навыкЩита() : навыкЛука();
      Set<String> метки = Set.of(щит ? "щит" : (стрелы ? "стрелы" : "лук"));
      if (!стрелы && !умеет) {
         this.отдатьОбратно(who, что, от, метки);
         от.sendSystemMessage(net.minecraft.network.chat.Component.translatable(щит ? "mcfriend.gear.no_shield" : "mcfriend.gear.no_bow").withStyle(net.minecraft.ChatFormatting.GRAY));
         McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", что.getItem());
      } else {
         if (умеет && (!стрелы || !найти(who, net.minecraft.world.item.Items.BOW, true).isEmpty())) {
            who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
         }

         McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", что.getItem());
      }
   }

   private static String видМеча(net.minecraft.world.item.ItemStack чем) {
      return switch (net.donila.friend.port.ToolKinds.material(чем)) {
         case WOOD -> "деревянный";
         case STONE -> "каменный";
         case COPPER -> "медный";
         case IRON -> "железный";
         case GOLD -> "золотой";
         case DIAMOND -> "алмазный";
         case NETHERITE -> "незеритовый";
         case NONE -> "";
      };
   }

   private static String видБрони(net.minecraft.world.item.ItemStack чем) {
      return net.donila.friend.port.ArmorKinds.name(чем);
   }

   Снаряжение.Обратно обратно() {
      return this.обратно;
   }

   private void отдатьОбратно(BoryaEntity who, net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от, Set<String> метки) {
      if (this.обратно != null) {
         this.вернутьСейчас(who);
      }

      if (Вернуть.можно(who)) {
         this.обратно = new Снаряжение.Обратно(что.copy(), от, метки, who.level().getGameTime());
      } else {
         this.вернуть(who, что, от);
         who.ответить(неУмею(что), от, метки);
      }
   }

   boolean подержатьИВернуть(BoryaEntity who, net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от) {
      if (!Вернуть.можно(who)) {
         return false;
      } else {
         if (this.обратно != null) {
            this.вернутьСейчас(who);
         }

         this.обратно = new Снаряжение.Обратно(что.copy(), от, Set.of(), who.level().getGameTime());
         return true;
      }
   }

   void вернутьСейчас(BoryaEntity who) {
      if (this.обратно != null) {
         this.вернуть(who, this.обратно.что(), this.обратно.от());
         this.обратно = null;
      }
   }

   void вернутьПоСтарому(BoryaEntity who) {
      Снаряжение.Обратно о = this.обратно;
      if (о != null) {
         this.вернутьСейчас(who);
         who.ответить(неУмею(о.что()), о.от(), о.метки());
      }
   }

   private void вернуть(BoryaEntity who, net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от) {
      net.minecraft.world.Container мешок = who.bag();

      for (int i = 0; i < мешок.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = мешок.getItem(i);
         if (net.minecraft.world.item.ItemStack.isSameItem(s, что)) {
            мешок.setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
            Toss.подНоги(who, s, от.position());
            return;
         }
      }

      net.minecraft.world.item.ItemStack вРуке = who.getMainHandItem();
      if (net.minecraft.world.item.ItemStack.isSameItem(вРуке, что)) {
         who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
         Toss.подНоги(who, вРуке, от.position());
      }
   }

   public static void надеть(BoryaEntity who) {
      net.minecraft.world.Container мешок = who.bag();

      for (int i = 0; i < мешок.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = мешок.getItem(i);
         int с = ступеньБрони(s);
         if (с != 0 && умеетБроню(с)) {
            net.minecraft.world.entity.EquipmentSlot место = net.donila.friend.port.ArmorKinds.slot(s);
            net.minecraft.world.item.ItemStack надето = who.getItemBySlot(место);
            if (очкиБрони(s) > очкиБрони(надето)) {
               мешок.setItem(i, надето);
               who.setItemSlot(место, s);
               who.setDropChance(место, 2.0F);
            }
         }
      }
   }

   private void просить(BoryaEntity who, long сейчас) {
      if (this.ждётС >= 0L) {
         if (сейчас - this.ждётС >= 600L) {
            this.ждётС = -1L;
            net.minecraft.world.entity.player.Player ты = who.level().getNearestPlayer(who, -1.0);
            if (!this.ждётБроню && ты != null && who.hasLineOfSight(ты)) {
               Remark.сказать(who, Lines.БОЙ_КУЛАКАМИ, null, Set.of("меч"));
            }
         }
      } else if (who.tickCount % 40 == 0 && (who.tasks().current() instanceof NothingToDo || who.tasks().current() instanceof Follow)) {
         net.minecraft.world.entity.player.Player ты = who.level().getNearestPlayer(who, 8.0);
         if (ты instanceof net.minecraft.server.level.ServerPlayer && !ты.isSpectator() && who.hasLineOfSight(ты)) {
            int меч = умеетМечДо();
            if (меч > this.просилМеч && лучшийМеч(who).isEmpty() && !ДеревянныеВещи.добыча()) {
               this.просилМеч = меч;
               this.ждётС = сейчас;
               this.ждётБроню = false;
               who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("меч"));
            } else {
               int броня = умеетБронюДо();
               if (броня >= 2 && броня > this.просилБроню && !естьБроня(who) && !ЖелезныеВещи.делает()) {
                  this.просилБроню = броня;
                  this.ждётС = сейчас;
                  this.ждётБроню = true;
                  who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("броня"));
               }
            }
         }
      }
   }

   private static boolean естьБроня(BoryaEntity who) {
      for (net.minecraft.world.entity.EquipmentSlot место : net.minecraft.world.entity.EquipmentSlot.values()) {
         if (место.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR && !who.getItemBySlot(место).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public void сохранить(net.minecraft.nbt.CompoundTag тег) {
      тег.putInt("ПросилМеч", this.просилМеч);
      тег.putInt("ПросилБроню", this.просилБроню);
      this.инструменты.сохранить(тег);
   }

   public void прочитать(net.minecraft.nbt.CompoundTag тег) {
      this.просилМеч = тег.getInt("ПросилМеч").orElse(0);
      this.просилБроню = тег.getInt("ПросилБроню").orElse(0);
      this.инструменты.прочитать(тег);
   }

   record Обратно(net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от, Set<String> метки, long когда) {
   }

   record Получено(net.minecraft.world.item.ItemStack что, net.minecraft.world.entity.player.Player от, net.minecraft.resources.Identifier вид, Set<String> метки, long когда) {
   }
}
