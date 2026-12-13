package net.donila.friend.addon.petting;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.WheelPetting;
import net.minecraft.*;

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
   public boolean pet(class_3222 player, BoryaEntity borya) {
      var world = player.method_51469();
      long time = world.method_75260();
      var records = lastPet.computeIfAbsent(borya, ignored -> new HashMap<>());
      records.values().removeIf(until -> until <= time);
      if (records.putIfAbsent(player.method_5667(), time + 60) != null) return false;
      if (!borya.bubble().говорит()) {
         int previous = lastLine.getOrDefault(borya, -1);
         int index = borya.method_59922().method_43048(LINES.size() - (previous < 0 ? 0 : 1));
         if (previous >= 0 && index >= previous) index++;
         lastLine.put(borya, index);
         borya.bubble().сказать(LINES.get(index), "радость");
      }
      player.method_23667(class_1268.field_5808, true);
      borya.eyes().смотреть(player);
      borya.method_5783(class_3417.field_14741, 0.35F, 0.9F);
      world.method_14199(class_2398.field_11201, false, false, borya.method_23317(), borya.method_23318() + 1.75, borya.method_23321(), 4, 0.2, 0.12, 0.2, 0.01);
      return true;
   }
}
