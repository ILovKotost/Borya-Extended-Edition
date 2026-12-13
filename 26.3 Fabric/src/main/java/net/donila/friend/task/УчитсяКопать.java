package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.ОкноШахты;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

public final class УчитсяКопать implements Task {
   static final int RANK = 12;
   static final int СМОТРЕТЬ = 15;
   static final int ДОЛЬШЕ = 600;
   private УчитсяКопать.Шаг шаг = УчитсяКопать.Шаг.ДОСТАЁТ;
   private net.minecraft.world.entity.player.Player ты;
   private int с;
   private boolean кончил;
   private boolean научился;
   private boolean окно;
   private net.minecraft.world.phys.Vec3 рука;
   public static volatile int эффектов;

   @Override
   public String name() {
      return "учится копать";
   }

   @Override
   public String doing() {
      return this.шаг == УчитсяКопать.Шаг.ДОСТАЁТ ? "достаёт кирку хозяйки" : "научился копать";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (Кирка.пораУчиться() && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         net.minecraft.world.entity.player.Player var4 = Кирка.ты(мир, who, 20.0);
         return Кирка.вместе(мир, who, var4) && ПодЗемлёй.свободен(who) && !who.bubble().говорит() && who.onGround() && !who.isInWater();
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.шаг = УчитсяКопать.Шаг.ДОСТАЁТ;
      this.с = who.tickCount;
      this.кончил = false;
      this.научился = false;
      this.окно = false;
      this.ты = who.level() instanceof net.minecraft.server.level.ServerLevel мир ? Кирка.ты(мир, who, 28.0) : null;
      who.stop();
      net.minecraft.world.item.ItemStack кирка = найтиКирку(who);
      if (!кирка.isEmpty()) {
         net.minecraft.world.item.ItemStack вПравой = who.getMainHandItem();
         if (!вПравой.isEmpty() && who.bag() instanceof net.minecraft.world.SimpleContainer мешок) {
            net.minecraft.world.item.ItemStack не = мешок.addItem(вПравой.copy());
            who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, не.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : не);
         }

         who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, кирка.copyWithCount(1));
         who.setDropChance(net.minecraft.world.entity.EquipmentSlot.OFFHAND, 0.0F);
         who.показывать(true);
      }

      this.рука = гдеРука(who);
      who.eyes().смотреть(this.рука, false);
      McFriend.LOGGER.info("Боря: учёба кирке — достаю кирку {}", кирка.isEmpty() ? "(кирки нет)" : кирка.getHoverName().getString());
   }

   static net.minecraft.world.item.ItemStack найтиКирку(BoryaEntity who) {
      net.minecraft.world.item.ItemStack люба = net.minecraft.world.item.ItemStack.EMPTY;
      if (КиркаХозяйки.она(who.getMainHandItem())) {
         return who.getMainHandItem();
      } else {
         if (who.getMainHandItem().is(net.minecraft.tags.ItemTags.PICKAXES)) {
            люба = who.getMainHandItem();
         }

         for (int i = 0; i < who.bag().getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
            if (КиркаХозяйки.она(s)) {
               return s;
            }

            if (люба.isEmpty() && s.is(net.minecraft.tags.ItemTags.PICKAXES)) {
               люба = s;
            }
         }

         return люба;
      }
   }

   static net.minecraft.world.phys.Vec3 гдеРука(BoryaEntity who) {
      float угол = who.yBodyRot * (float) (Math.PI / 180.0);
      double вперёд = 0.55;
      double влево = 0.3;
      return new net.minecraft.world.phys.Vec3(
         who.getX() - net.minecraft.util.Mth.sin(угол) * вперёд + net.minecraft.util.Mth.cos(угол) * влево,
         who.getY() + who.getBbHeight() * 0.58,
         who.getZ() + net.minecraft.util.Mth.cos(угол) * вперёд + net.minecraft.util.Mth.sin(угол) * влево
      );
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил) {
         if (who.tickCount - this.с > 600) {
            this.кончил = true;
         } else {
            who.eyes().смотреть(this.рука, false);
            if (this.шаг == УчитсяКопать.Шаг.ДОСТАЁТ) {
               if (who.tickCount - this.с >= 15) {
                  this.научиться(who);
               }
            } else {
               if (!who.bubble().моя(this)) {
                  this.открытьОкно(who);
                  this.кончил = true;
               }
            }
         }
      }
   }

   private void научиться(BoryaEntity who) {
      this.шаг = УчитсяКопать.Шаг.ГОВОРИТ;
      if (!Кирка.умеет()) {
         if (MineProgress.показСтенки() == null || MineProgress.показУзлы() == null) {
            MineProgress.показать(List.of(), List.of("к1"));
         }

         MineProgress.плюсУровень();
         if (this.ты instanceof net.minecraft.server.level.ServerPlayer игрок && ServerPlayNetworking.canSend(игрок, ОкноШахты.TYPE)) {
            MineProgress.ждатьПервоеКопание();
         }
      }

      this.научился = true;
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         мир.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, false, false, who.getX(), who.getY() + 1.0, who.getZ(), 40, 0.5, 0.9, 0.5, 0.05);
      }

      who.показалУровень();
      if (this.ты != null) {
         this.ты.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("mcfriend.mine.level", new Object[]{MineProgress.уровень()}));
         net.donila.friend.port.PlayerSounds.play(this.ты, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
         net.donila.friend.port.PlayerSounds.play(this.ты, (net.minecraft.sounds.SoundEvent)net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.0F);
         this.ты.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mcfriend.mine.learned").withStyle(net.minecraft.ChatFormatting.GREEN));
      }

      эффектов++;
      McFriend.LOGGER.info("Боря: учёба кирке — как новый уровень: искры, звук, строка «уровень шахты {}», зелёная надпись", MineProgress.уровень());
      McFriend.LOGGER
         .info(
            "Боря: учёба кирке — научился копать: «Деревянная кирка» открыта, уровень шахты {}, вместе {} мин, руды {}",
            new Object[]{MineProgress.уровень(), MineProgress.вместеВШахте() / 1200L, MineProgress.рудыУчёбы()}
         );
      if (!Remark.сказать(who, Lines.ШАХТА_НАУЧИЛСЯ, this)) {
         this.открытьОкно(who);
         this.кончил = true;
      }
   }

   private void открытьОкно(BoryaEntity who) {
      if (!this.окно) {
         this.окно = true;
         who.кирка().окноЖдёт = false;
         послатьОкно(this.ты);
      }
   }

   static void послатьОкно(net.minecraft.world.entity.player.Player ты) {
      if (ты instanceof net.minecraft.server.level.ServerPlayer игрок && ServerPlayNetworking.canSend(игрок, ОкноШахты.TYPE)) {
         ServerPlayNetworking.send(игрок, new ОкноШахты());
         McFriend.LOGGER.info("Боря: учёба кирке — окно шахты у тебя");
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      who.показывать(false);
      Получил.убратьИзРуки(who);
      who.инструментДля(net.minecraft.world.level.block.Blocks.COAL_ORE.defaultBlockState());
      Gaze.отпустить(who, this.рука);
      if (this.научился && !this.окно) {
         who.кирка().окноЖдёт = true;
      }

      this.ты = null;
      this.рука = null;
   }

   private static enum Шаг {
      ДОСТАЁТ,
      ГОВОРИТ;
   }
}
