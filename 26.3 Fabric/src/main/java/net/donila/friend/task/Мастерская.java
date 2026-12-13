package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

final class Мастерская {
   static final int СТУКОВ = 3;
   static final int МЕЖДУ = 7;
   static final int ПОКАЗ = 20;
   static final int ФРАЗА_ЖДЁТ = 200;
   static final double ВПЛОТНУЮ = 2.0;
   static final int ДОЙТИ = 1200;
   private final net.minecraft.core.BlockPos верстак;
   private final ArrayDeque<ДеревянныеВещи.Изделие> очередь;
   final List<ДеревянныеВещи.Изделие> сделал = new ArrayList<>();
   private Мастерская.Шаг шаг = Мастерская.Шаг.ИДТИ;
   private int тиков;
   private int стуков;
   private boolean показывает;
   private net.minecraft.world.item.ItemStack былоВЛевой = net.minecraft.world.item.ItemStack.EMPTY;
   private net.minecraft.world.item.ItemStack сделанная = net.minecraft.world.item.ItemStack.EMPTY;
   private int trip = -1;
   private net.minecraft.core.BlockPos послан;
   private long идтиНеРаньше;
   private long дойтиДо = -1L;
   private int неВышло;
   String почему = "";
   private Object фраза;
   private int фразуЖдёт;
   private net.minecraft.world.phys.Vec3 рука;
   boolean безФразы;

   Мастерская(net.minecraft.core.BlockPos верстак, List<? extends ДеревянныеВещи.Изделие> что) {
      this.верстак = верстак.immutable();
      this.очередь = new ArrayDeque<>(что);
   }

   net.minecraft.core.BlockPos верстак() {
      return this.верстак;
   }

   ДеревянныеВещи.Изделие сейчас() {
      return this.очередь.peek();
   }

   net.minecraft.world.item.ItemStack мастерит() {
      ДеревянныеВещи.Изделие з = this.очередь.peek();
      return з == null ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(з.предмет());
   }

   Мастерская.Шаг шаг() {
      return this.шаг;
   }

   boolean тик(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, Object чья) {
      if (this.шаг != Мастерская.Шаг.ГОТОВО && this.шаг != Мастерская.Шаг.НЕ_ВЫШЛО) {
         if (!мир.getBlockState(this.верстак).is(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE)) {
            return this.неВышло(who, "верстака нет");
         } else if (who.отвечает()) {
            return false;
         } else {
            net.minecraft.world.phys.Vec3 центр = net.minecraft.world.phys.Vec3.atCenterOf(this.верстак);
            switch (this.шаг) {
               case ИДТИ:
                  if (this.дойтиДо < 0L) {
                     this.дойтиДо = мир.getGameTime() + 1200L;
                  }

                  if (this.подойти(who, мир)) {
                     if (this.trip >= 0 && who.trip() == this.trip) {
                        who.stop();
                     }

                     this.trip = -1;
                     this.шаг = Мастерская.Шаг.ПОВЕРНУТЬСЯ;
                     this.тиков = 0;
                  } else if (this.неВышло >= 3 || мир.getGameTime() > this.дойтиДо) {
                     return this.неВышло(who, "не дошёл до верстака");
                  }
                  break;
               case ПОВЕРНУТЬСЯ:
                  Gaze.глазами(who, центр);
                  if (++this.тиков >= 6 && (Gaze.вбокДо(who, центр) <= 15.0 || this.тиков >= 30)) {
                     this.шаг = Мастерская.Шаг.СТУЧАТЬ;
                     this.тиков = 0;
                     this.стуков = 0;
                  }
                  break;
               case СТУЧАТЬ:
                  Gaze.глазами(who, центр);
                  if (this.тиков % 7 == 0 && this.стуков < 3) {
                     who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                     мир.playSound(null, this.верстак, net.minecraft.sounds.SoundEvents.WOOD_HIT, net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, 0.85F + who.getRandom().nextFloat() * 0.2F);
                     this.стуков++;
                  }

                  this.тиков++;
                  if (this.стуков >= 3 && this.тиков >= 21) {
                     ДеревянныеВещи.Изделие в = this.очередь.peek();
                     net.minecraft.world.item.ItemStack вещь = в instanceof ДеревянныеВещи.Заказ заказ
                        ? ДеревянныеВещи.сделать(who, мир, заказ)
                        : ЖелезныеВещи.сделать(who, мир, (ЖелезныеВещи.Доспех)в);
                     if (вещь.isEmpty()) {
                        return this.неВышло(
                           who,
                           (
                                 в.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО
                                    ? "не хватило слитков, палок или досок на "
                                    : (в.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ ? "не хватило камня или палок на " : "не хватило дерева на ")
                              )
                              + в.имя()
                        );
                     }

                     who.запасЖелеза().пересчитать();
                     this.показать(who, вещь);
                     this.сделанная = вещь.copy();
                     net.minecraft.world.item.ItemStack остаток = who.stow(вещь);
                     if (!остаток.isEmpty()) {
                        if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
                     }

                     мир.playSound(null, who.blockPosition(), net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.NEUTRAL, 0.3F, 1.5F);
                     McFriend.LOGGER.info("Боря: добыча — сделал {} у верстака {}", в.имя(), this.верстак.toShortString());
                     this.фраза = null;
                     this.фразуЖдёт = 0;
                     if (!this.безФразы && ДеревянныеВещи.тыРядом(who) != null) {
                        Object знак = new Object();
                        List<net.minecraft.resources.Identifier> все = List.of(Lines.ИНСТР_СДЕЛАЛ, Lines.КАМЕНЬ_СДЕЛАЛ, Lines.ЖЕЛЕЗО_СДЕЛАЛ);
                        net.minecraft.resources.Identifier вид = в.ступень() == ДеревянныеВещи.Ступень.ЖЕЛЕЗО
                           ? Lines.ЖЕЛЕЗО_СДЕЛАЛ
                           : (в.ступень() == ДеревянныеВещи.Ступень.КАМЕНЬ ? Lines.КАМЕНЬ_СДЕЛАЛ : Lines.ИНСТР_СДЕЛАЛ);
                        long t = мир.getGameTime();
                        boolean можно = все.stream().allMatch(дx -> дx.equals(вид) || who.said().можно(дx, t));
                        if (можно && Remark.сказать(who, вид, знак, Set.of(), Set.of(), Map.of("вещь", в.имя()))) {
                           this.фраза = знак;

                           for (net.minecraft.resources.Identifier д : все) {
                              if (!д.equals(вид)) {
                                 who.said().было(д, t);
                              }
                           }
                        }
                     }

                     this.рука = УчитсяКопать.гдеРука(who);
                     this.шаг = Мастерская.Шаг.ПОКАЗАТЬ;
                     this.тиков = 0;
                  }
                  break;
               case ПОКАЗАТЬ:
                  who.eyes().смотреть(this.рука, false);
                  this.тиков++;
                  boolean говорит = this.фраза != null && who.bubble().моя(this.фраза);
                  if (говорит && who.bubble().чья() != this.фраза && ++this.фразуЖдёт >= 200) {
                     McFriend.LOGGER.info("Боря: добыча — фраза про {} не дождалась очереди за {} с: не говорю", this.очередь.peek().имя(), 10);
                     this.фразуПрочь(who);
                     говорит = false;
                  }

                  if (this.тиков >= 20 && !говорит) {
                     this.фраза = null;
                     this.убратьПоказ(who);
                     вЛапуЛучшую(who, this.сделанная);
                     if (this.очередь.peek() instanceof ЖелезныеВещи.Доспех) {
                        Снаряжение.надеть(who);
                     }

                     this.сделанная = net.minecraft.world.item.ItemStack.EMPTY;
                     this.сделал.add(this.очередь.poll());
                     if (this.очередь.isEmpty()) {
                        this.отпуститьВзгляд(who);
                        this.шаг = Мастерская.Шаг.ГОТОВО;
                        return true;
                     }

                     this.шаг = Мастерская.Шаг.СТУЧАТЬ;
                     this.тиков = 0;
                     this.стуков = 0;
                  }
            }

            return false;
         }
      } else {
         return true;
      }
   }

   private boolean неВышло(BoryaEntity who, String почему) {
      this.почему = почему;
      this.шаг = Мастерская.Шаг.НЕ_ВЫШЛО;
      this.фразуПрочь(who);
      this.убратьПоказ(who);
      this.отпуститьВзгляд(who);
      McFriend.LOGGER.info("Боря: добыча — за верстаком не вышло: {}", почему);
      return true;
   }

   private static void вЛапуЛучшую(BoryaEntity who, net.minecraft.world.item.ItemStack сделал) {
      net.minecraft.world.item.ItemStack вЛапе = who.getMainHandItem();
      int ячейка = МешокБори.своя(сделал);
      if (!сделал.isEmpty()
         && !вЛапе.isEmpty()
         && ячейка >= 0
         && МешокБори.своя(вЛапе) == ячейка
         && МешокБори.весИнструмента(сделал) > МешокБори.весИнструмента(вЛапе)) {
         net.minecraft.world.Container мешок = who.bag();

         for (int i = 0; i < мешок.getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack s = мешок.getItem(i);
            if (net.minecraft.world.item.ItemStack.isSameItemSameComponents(s, сделал)) {
               мешок.setItem(i, вЛапе);
               who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, s);
               who.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 2.0F);
               McFriend.LOGGER.info("Боря: добыча — {} в лапу вместо {}", s.getHoverName().getString(), вЛапе.getHoverName().getString());
               return;
            }
         }
      }
   }

   private void показать(BoryaEntity who, net.minecraft.world.item.ItemStack вещь) {
      if (!this.показывает) {
         this.былоВЛевой = who.getOffhandItem().copy();
      }

      who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, вещь.copyWithCount(1));
      who.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0.0F);
      who.показывать(true);
      this.показывает = true;
   }

   void убратьПоказ(BoryaEntity who) {
      if (this.показывает) {
         this.показывает = false;
         who.показывать(false);
         who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, this.былоВЛевой);
         who.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0.085F);
         this.былоВЛевой = net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   private void фразуПрочь(BoryaEntity who) {
      if (this.фраза != null && who.bubble().моя(this.фраза) && who.bubble().чья() != this.фраза) {
         who.bubble().оборвать(this.фраза);
      }

      this.фраза = null;
   }

   private void отпуститьВзгляд(BoryaEntity who) {
      Gaze.отпустить(who, this.рука);
      Gaze.отпустить(who, net.minecraft.world.phys.Vec3.atCenterOf(this.верстак));
      this.рука = null;
   }

   void бросить(BoryaEntity who) {
      this.фразуПрочь(who);
      this.убратьПоказ(who);
      this.отпуститьВзгляд(who);
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.trip = -1;
   }

   private boolean подойти(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      double dx = who.getX() - (this.верстак.getX() + 0.5);
      double dz = who.getZ() - (this.верстак.getZ() + 0.5);
      if (Math.hypot(dx, dz) <= 2.0 && Math.abs(who.getY() - this.верстак.getY()) < 2.5) {
         return true;
      } else {
         long сейчас = мир.getGameTime();
         boolean идёт = this.trip >= 0 && who.trip() == this.trip;
         if (!идёт && сейчас >= this.идтиНеРаньше) {
            net.minecraft.core.BlockPos куда = ДеревянныеВещи.гдеВстать(мир, who, this.верстак);
            if (куда != null && who.sendTo(куда)) {
               this.trip = who.trip();
               this.послан = куда;
            } else {
               this.неВышло++;
            }

            this.идтиНеРаньше = сейчас + 20L;
         }

         return false;
      }
   }

   static enum Шаг {
      ИДТИ,
      ПОВЕРНУТЬСЯ,
      СТУЧАТЬ,
      ПОКАЗАТЬ,
      ГОТОВО,
      НЕ_ВЫШЛО;
   }
}
