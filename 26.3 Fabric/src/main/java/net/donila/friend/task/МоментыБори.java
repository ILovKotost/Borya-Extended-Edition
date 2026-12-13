package net.donila.friend.task;

import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

public final class МоментыБори implements Task {
   private enum Момент { ПОДАРОК, ОТДЫХ, КОСТЁР, ГРЯДКА, КОМПАНИЯ, ЗВУК }

   private Момент момент;
   private net.minecraft.world.entity.player.Player игрок;
   private net.minecraft.world.phys.Vec3 взгляд;
   private net.minecraft.world.item.ItemStack вРуке;
   private int взялИз = -1;
   private int маршрут = -1;
   private int начал;
   private int показалВ;
   private int увиделВ;
   private boolean показ;
   private boolean присел;
   private boolean готово;
   private long следующаяПривычка;
   private long следующийПоказ;

   @Override public String name() { return "привычки Бори"; }
   @Override public int rank() { return 1; }

   @Override
   public boolean claims(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир) || боря.tickCount % 10 != 0
          || боря.isSleeping() || боря.вОбмороке() || боря.isInWater() || боря.bubble().говорит()
          || боря.свояШахта().вПоходе() || боря.цельХода() != null) return false;
      Память память = боря.свояШахта().память;
      if (мир.getGameTime() >= следующийПоказ && !память.находка.isEmpty() && память.кому != null
          && мир.getPlayerByUUID(память.кому) instanceof net.minecraft.world.entity.player.Player получатель
          && получатель.isAlive() && боря.distanceTo(получатель) <= 8.0) {
         игрок = получатель;
         момент = Момент.ПОДАРОК;
         return true;
      }
      if (мир.getGameTime() < следующаяПривычка) return false;
      if (боря.tickCount % 100 == 0 && боря.onGround() && !боря.switched("ходить за мной")
         && боря.getRandom().nextInt(4) == 0) {
         var pos = боря.blockPosition();
         for (var block : net.minecraft.core.BlockPos.betweenClosed(pos.offset(-2,-1,-2), pos.offset(2,0,2))) {
            if (!мир.isLoaded(block)) continue;
            var state = мир.getBlockState(block);
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(state.getBlock().asItem()).toString();
            if (id.equals("minecraft:campfire") || id.equals("minecraft:soul_campfire")) {
               if (state.getLightEmission() <= 0 || !net.donila.friend.box.Box.visible(мир, боря.getEyePosition(), block)) continue;
               взгляд = net.minecraft.world.phys.Vec3.atCenterOf(block);
               момент = Момент.КОСТЁР;
               return true;
            }
         }
      }
      if (!боря.уДома()) return false;
      var услышал = боря.враги().услышан(боря);
      if (услышал != null && боря.onGround()) {
         боря.враги().оглянулся(услышал);
         взгляд = услышал.getEyePosition();
         момент = Момент.ЗВУК;
         return true;
      }
      if (память.отдыхВ > 0 && мир.getGameTime() >= память.отдыхВ
          && мир.getGameTime() - память.отдыхВ < 2400L && боря.onGround()) {
         момент = Момент.ОТДЫХ;
         return true;
      }
      if (мир.getGameTime() % 100L >= 10L) return false;
      следующаяПривычка = мир.getGameTime() + 300L;
      net.minecraft.core.BlockPos грядка = боря.свояШахта().грядка().видимая(боря, мир);
      if (грядка != null && боря.getRandom().nextInt(3) == 0) {
         взгляд = net.minecraft.world.phys.Vec3.atCenterOf(грядка);
         момент = Момент.ГРЯДКА;
         return true;
      }
      игрок = мир.getNearestPlayer(боря.getX(), боря.getY(), боря.getZ(), 5,
         кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive() && боря.hasLineOfSight(кто));
      if (игрок != null && боря.getRandom().nextInt(3) == 0) {
         момент = Момент.КОМПАНИЯ;
         return true;
      }
      игрок = null;
      return false;
   }

   @Override
   public void begin(BoryaEntity боря) {
      начал = боря.tickCount;
      показалВ = -1;
      увиделВ = -1;
      готово = false;
      маршрут = -1;
      следующаяПривычка = боря.level().getGameTime() + 300L;
      if (момент == Момент.ОТДЫХ || момент == Момент.КОМПАНИЯ || момент == Момент.КОСТЁР) {
         присел = true;
         боря.присесть(true);
      }
      if (момент == Момент.ПОДАРОК) следующийПоказ = боря.level().getGameTime() + 240L;
      if (момент == Момент.ОТДЫХ) боря.свояШахта().память.отдыхВ = 0;
      if (момент == Момент.КОСТЁР) {
         var phrases = java.util.List.of("Вот у этого огня можно и посидеть.", "Лапы наконец отогрелись.",
            "Пять минут у костра. А потом снова в путь.", "Посиди со мной. Тут тепло.");
         боря.bubble().сказать(phrases.get(боря.getRandom().nextInt(phrases.size())));
      }
      if (момент == Момент.ЗВУК) {
         боря.стоятьНаЗвук(22);
         боря.eyes().оглянуться(взгляд, 22);
      }
   }

   @Override
   public void tick(BoryaEntity боря) {
      int сейчас = боря.tickCount;
      if (момент == Момент.ПОДАРОК) {
         показатьНаходку(боря, сейчас);
      } else if (момент == Момент.КОМПАНИЯ) {
         if (игрок == null || !игрок.isAlive() || игрок.level() != боря.level()
             || боря.distanceTo(игрок) > 6.0 || сейчас - начал >= 100) {
            готово = true;
         } else if (сейчас - начал < 20) {
            Gaze.глазами(боря, игрок);
         } else {
            Gaze.отпустить(боря, игрок);
         }
      } else {
         if (момент == Момент.ГРЯДКА) Gaze.глазами(боря, взгляд);
         int длительность = момент == Момент.ОТДЫХ || момент == Момент.КОСТЁР ? 120 : 25;
         готово = сейчас - начал >= длительность;
      }
   }

   private void показатьНаходку(BoryaEntity боря, int сейчас) {
      Память память = боря.свояШахта().память;
      if (игрок == null || !игрок.isAlive() || игрок.level() != боря.level()
          || боря.distanceTo(игрок) > 10.0 || сейчас - начал >= 140) {
         готово = true;
         return;
      }
      if (боря.distanceTo(игрок) > 3.5 && увиделВ < 0) {
         if (маршрут < 0 && боря.level() instanceof net.minecraft.server.level.ServerLevel мир) {
            net.minecraft.core.BlockPos куда = Spots.near(мир, Spots.of(мир), игрок.blockPosition(), 1, 2, 1, 2,
               боря.blockPosition(), боря.getBbHeight());
            if (куда != null && боря.sendTo(куда)) маршрут = боря.trip();
         }
         return;
      }
      if (увиделВ < 0) {
         if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
         маршрут = -1;
         увиделВ = сейчас;
         net.minecraft.world.item.Item тип = Находки.тип(память.находка);
         for (int i = 0; тип != null && i < боря.bag().getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack вещь = боря.bag().getItem(i);
            if (!вещь.is(тип)) continue;
            if (боря.getOffhandItem().isEmpty()) {
               вРуке = боря.bag().removeItem(i, 1);
               взялИз = i;
               боря.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, вРуке);
               боря.показывать(true);
               показ = true;
               взгляд = УчитсяКопать.гдеРука(боря);
            }
            break;
         }
      }
      if (сейчас - увиделВ < 13) {
         if (взгляд != null) Gaze.глазами(боря, взгляд);
         return;
      }
      Gaze.глазами(боря, игрок);
      if (показалВ < 0 && сейчас - увиделВ >= 22
          && (смотрит(игрок, боря) || сейчас - увиделВ >= 42)) {
         Находки.показать(боря, игрок, память.находка, вРуке);
         память.находка = "";
         память.кому = null;
         показалВ = сейчас;
      }
      готово = показалВ >= 0 && сейчас - показалВ >= 38;
   }

   private static boolean смотрит(net.minecraft.world.entity.player.Player игрок, BoryaEntity боря) {
      var кБоре = боря.getEyePosition().subtract(игрок.getEyePosition()).normalize();
      return игрок.hasLineOfSight(боря) && игрок.getViewVector(1.0F).dot(кБоре) >= 0.82;
   }

   @Override public boolean done(BoryaEntity боря) { return готово; }

   @Override
   public void end(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      if (показ) боря.показывать(false);
      if (вРуке != null && !вРуке.isEmpty() && боря.getOffhandItem() == вРуке) {
         боря.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
         if (боря.bag().getItem(взялИз).isEmpty()) {
            боря.bag().setItem(взялИз, вРуке);
         } else {
            var остаток = боря.stow(вРуке);
            if (!остаток.isEmpty()) net.minecraft.world.level.block.Block.popResource(боря.level(), боря.blockPosition(), остаток);
         }
      }
      if (присел) боря.присесть(false);
      Gaze.отпустить(боря, игрок);
      Gaze.отпустить(боря, взгляд);
      маршрут = -1;
      взялИз = -1;
      игрок = null;
      взгляд = null;
      вРуке = null;
      показ = false;
      присел = false;
      момент = null;
   }

   static final class Память {
      String находка = "";
      UUID кому;
      long отдыхВ;
      UUID виделСбой;
      long сбойВ;

      void save(net.minecraft.nbt.CompoundTag tag) {
         tag.putString("recentFind", находка);
         tag.putLong("restAfter", отдыхВ);
         if (кому != null) tag.store("findPlayer", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, кому);
         if (виделСбой != null) {
            tag.store("mineWitness", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, виделСбой);
            tag.putLong("mineTroubleAt", сбойВ);
         }
      }

      void load(net.minecraft.nbt.CompoundTag tag) {
         находка = tag.getString("recentFind").orElse("");
         кому = tag.read("findPlayer", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? tag.read("findPlayer", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;
         отдыхВ = tag.getLong("restAfter").orElse(0L);
         виделСбой = tag.read("mineWitness", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? tag.read("mineWitness", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;
         сбойВ = tag.getLong("mineTroubleAt").orElse(0L);
      }
   }
}
