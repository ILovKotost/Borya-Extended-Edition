package net.donila.friend.addon.petting;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.WheelPetting;
public final class BoryaPetting implements WheelPetting {
   private static final java.util.List<String> LINES = java.util.List.of(
      "Мр-р-р. Ещё чуть-чуть.", "Вот тут, за ухом! Да, там.", "Я всё ещё грозный шахтёр. Просто урчу.",
      "Так, а это уже слишком уютно.", "Ладно, мурчу. Только никому.", "У тебя ладонь тёплая.",
      "Хорошо, что ты вернулся.", "А теперь можно ещё раз?", "Ещё между ушами, пожалуйста.", "Дай я присяду. Так удобнее.",
      "Вот сейчас идеально. Не двигайся.", "У меня даже усы расслабились.", "Подожди, я сделаю вид, что не ждал.",
      "С тобой можно и помурчать.", "Ну всё, я теперь тут лежу.", "Я на минутку забыл, что собирался работать.",
      "Так и быть, сегодня лапы без когтей.", "Я вообще-то занят. Занят тем, что мне хорошо.",
      "Если я засну, не буди до ужина.", "Ой, ухо щекотно.", "Кажется, мне теперь лень даже хвостом махать.");

   private final Map<BoryaEntity, Map<UUID, Long>> lastPet = new WeakHashMap<>();

   private final Map<BoryaEntity, Integer> lastLine = new WeakHashMap<>();

   @Override
   public boolean pet(net.minecraft.server.level.ServerPlayer player, BoryaEntity borya) {
      var world = player.level();
      long time = world.getGameTime();
      var records = lastPet.computeIfAbsent(borya, ignored -> new HashMap<>());
      records.values().removeIf(until -> until <= time);
      if (records.putIfAbsent(player.getUUID(), time + 60) != null) return false;
      if (!borya.bubble().говорит()) {
         int previous = lastLine.getOrDefault(borya, -1);
         int index = borya.getRandom().nextInt(LINES.size() - (previous < 0 ? 0 : 1));
         if (previous >= 0 && index >= previous) index++;
         lastLine.put(borya, index);
         borya.bubble().сказать(LINES.get(index), "радость");
      }
      player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
      borya.eyes().смотреть(player);
      borya.playSound(net.minecraft.sounds.SoundEvents.CAT_SOUNDS.get(net.minecraft.world.entity.animal.feline.CatSoundVariants.SoundSet.CLASSIC).adultSounds().purrSound().value(), 0.35F, 0.9F);
      world.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, false, false, borya.getX(), borya.getY() + 1.75, borya.getZ(), 4, 0.2, 0.12, 0.2, 0.01);
      return true;
   }
}
