package net.donila.friend.task;

import java.util.Locale;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.server.level.ServerLevel;

public final class ПослеСна implements Task {
   static final int RANK = 12;
   static final double БЛИЖЕ = 3.0;
   static final int ПЕШКОМ = 300;
   static final long ЖИВЁТ = 2400L;
   static final double ЗА_СПИНОЙ = 6.0;
   private net.minecraft.world.entity.player.Player ты;
   private int с;
   private final Посылка посылка = new Посылка();
   private int trip = -1;
   private boolean кончил;
   private boolean вРуке;

   @Override
   public String name() {
      return "после сна в шахте";
   }

   @Override
   public String doing() {
      return "несёт тебе кровать";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (!who.isSleeping() && !who.вОбмороке() && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         Кирка к = who.кирка();
         boolean проснулся = к.проснулсяВ >= 0L && мир.getGameTime() - к.проснулсяВ <= 2400L;
         if (!проснулся && к.проснулсяВ >= 0L) {
            к.проснулсяВ = -1L;
         }

         return (к.несётКровать && естьКровать(who) || проснулся) && Кирка.ты(мир, who, 512.0) != null;
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.с = who.tickCount;
      this.посылка.сброс();
      this.trip = -1;
      this.вРуке = false;
      if (!(who.level() instanceof net.minecraft.server.level.ServerLevel мир)) {
         this.кончил = true;
      } else {
         Кирка var4 = who.кирка();
         this.ты = Кирка.ты(мир, who, 512.0);
         if (!var4.несётКровать) {
            var4.проснулсяВ = -1L;
            if (var4.тыБылТут || this.ты == null) {
               if (this.ты != null) {
                  Remark.сказать(who, Lines.СОН_ТЫ_ТУТ, null);
               }

               McFriend.LOGGER.info("Боря: сон в шахте — проснулся, ты рядом: кровать оставил");
               this.кончил = true;
               return;
            }

            if (!this.снять(who, мир, var4.кроватьПослеСна)) {
               McFriend.LOGGER.info("Боря: сон в шахте — проснулся, тебя нет, а кровати уже нет: иду к тебе");
               this.кончил = true;
               return;
            }

            var4.несётКровать = true;
         }

         this.показать(who);
         McFriend.LOGGER.info("Боря: сон в шахте — несу тебе кровать, ты в {} бл", String.format(Locale.ROOT, "%.0f", who.distanceTo(this.ты)));
         if (who.distanceTo(this.ты) > 60.0) {
            this.перенестись(who);
         }
      }
   }

   static boolean естьКровать(BoryaEntity who) {
      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         if (who.bag().getItem(i).is(net.minecraft.tags.ItemTags.BEDS)) {
            return true;
         }
      }

      return false;
   }

   static net.minecraft.core.BlockPos изголовье(net.minecraft.core.BlockPos где, net.minecraft.world.level.block.state.BlockState s) {
      return s.getValue(net.minecraft.world.level.block.BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD
         ? где.immutable()
         : где.relative((net.minecraft.core.Direction)s.getValue(net.minecraft.world.level.block.BedBlock.FACING)).immutable();
   }

   private boolean снять(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if (где != null && мир.getBlockState(где).getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
         net.minecraft.core.BlockPos голова = изголовье(где, s);
         net.minecraft.world.level.block.state.BlockState г = мир.getBlockState(голова);
         if (г.getBlock() instanceof net.minecraft.world.level.block.BedBlock && !голова.equals(who.кровать().где())) {
            net.minecraft.world.item.ItemStack кровать = new net.minecraft.world.item.ItemStack(г.getBlock());
            if (who.bag() instanceof net.minecraft.world.SimpleContainer мешок && мешок.canAddItem(кровать)) {
               net.minecraft.core.BlockPos ноги = голова.relative(((net.minecraft.core.Direction)г.getValue(net.minecraft.world.level.block.BedBlock.FACING)).getOpposite());
               net.minecraft.world.level.block.state.BlockState н = мир.getBlockState(ноги);
               who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
               мир.destroyBlock(голова, false, who);
               if (н.getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
                  мир.levelEvent(2001, ноги, net.minecraft.world.level.block.Block.getId(н));
                  if (мир.getBlockState(ноги).getBlock() instanceof net.minecraft.world.level.block.BedBlock) {
                     мир.removeBlock(ноги, false);
                  }
               }

               мешок.addItem(кровать);
               McFriend.LOGGER.info("Боря: сон в шахте — снял кровать {}, несу тебе", голова.toShortString());
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void показать(BoryaEntity who) {
      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (s.is(net.minecraft.tags.ItemTags.BEDS)) {
            who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, s.copyWithCount(1));
            who.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0.0F);
            this.вРуке = true;
            return;
         }
      }
   }

   private void убрать(BoryaEntity who) {
      if (this.вРуке && who.getOffhandItem().is(net.minecraft.tags.ItemTags.BEDS)) {
         who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
         who.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0.085F);
      }

      this.вРуке = false;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && this.ты != null) {
         if (!this.ты.isAlive()) {
            this.кончил = true;
         } else if (who.distanceTo(this.ты) <= 3.0) {
            who.stop();
            Gaze.at(who, this.ты.getEyePosition());
            Remark.сказать(who, Lines.СОН_ТЫ_НЕДАЛЕКО, null);
            this.кинуть(who);
         } else if (who.tickCount - this.с <= 300 && !(who.distanceTo(this.ты) > 60.0) || !this.перенестись(who)) {
            if (this.посылка.пора(who, this.ты.position(), 2.0)) {
               net.minecraft.core.BlockPos к = Spots.near(
                  who.level(), Spots.of(who.level()), this.ты.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight()
               );
               this.посылка.кТебе(who, к != null ? к : this.ты.blockPosition(), this.ты.position(), 2.0);
               this.trip = who.trip();
            }
         }
      }
   }

   private boolean перенестись(BoryaEntity who) {
      if (!Teleport.заСпину(who, this.ты, 6.0) && !Teleport.поближе(who, this.ты)) {
         return false;
      } else {
         Gaze.at(who, this.ты.getEyePosition());
         Remark.сказать(who, Lines.СОН_ОДИН_ДАЛЕКО, null);
         this.кинуть(who);
         McFriend.LOGGER.info("Боря: сон в шахте — проснулся один, ты далеко: перенёсся к тебе с кроватью");
         return true;
      }
   }

   private void кинуть(BoryaEntity who) {
      this.убрать(who);

      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (s.is(net.minecraft.tags.ItemTags.BEDS)) {
            net.minecraft.world.item.ItemStack одна = s.split(1);
            who.bag().setItem(i, s.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : s);
            net.minecraft.world.entity.item.ItemEntity лежит = Toss.подНоги(who, одна, this.ты.position());
            McFriend.LOGGER.info("Боря: сон в шахте — кинул тебе кровать {}", лежит == null ? "(не вышло)" : лежит.blockPosition().toShortString());
            break;
         }
      }

      who.кирка().несётКровать = false;
      this.кончил = true;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.trip >= 0 && who.trip() == this.trip) {
         who.stop();
      }

      this.убрать(who);
      Gaze.отпустить(who, this.ты != null ? this.ты.getEyePosition() : null);
      this.ты = null;
      this.trip = -1;
   }
}
