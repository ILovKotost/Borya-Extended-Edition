package net.donila.friend.talk;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.task.Постройки;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;

public final class Sounds {
   private static final Map<String, List<net.minecraft.sounds.SoundEvent>> ГОЛОСА = new LinkedHashMap<>();
   private static final Map<String, Integer> ПРОШЛЫЙ = new LinkedHashMap<>();
   private static final Map<String, String> ПОКА = Map.of("злой", "ворчит");
   public static final String УРОН = "урон";
   public static final String МУРЧИТ = "мурчит";

   private Sounds() {
   }

   public static void register() {
      завести("спокойно", "calm", 6);
      завести("радость", "joy", 0);
      завести("испуг", "fear", 0);
      завести("вопрос", "ask", 0);
      завести("ворчит", "mad", 5);
      завести("злой", "angry", 0);
   }

   private static String какое(String настроение) {
      if (есть(настроение)) {
         return настроение;
      } else {
         String замена = ПОКА.get(настроение);
         return замена != null && есть(замена) ? замена : "спокойно";
      }
   }

   private static boolean есть(String настроение) {
      return ГОЛОСА.containsKey(настроение) && !ГОЛОСА.get(настроение).isEmpty();
   }

   public static void ай(net.minecraft.world.entity.Entity who) {
      who.level().playSound(null, who, who.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.CAT_SOUND_VARIANT).getValueOrThrow(net.minecraft.world.entity.animal.feline.CatSoundVariants.CLASSIC).adultSounds().hurtSound().value(), net.minecraft.sounds.SoundSource.NEUTRAL, Постройки.тише(who), 1.0F);
   }

   public static void голосом(net.minecraft.world.entity.Entity who, String настроение) {
      if ("урон".equals(настроение)) {
         ай(who);
      } else {
         List<net.minecraft.sounds.SoundEvent> голоса = ГОЛОСА.get(какое(настроение));
         if (голоса != null && !голоса.isEmpty()) {
            who.level()
               .playSound(null, who, голоса.get(who.getRandom().nextInt(голоса.size())), net.minecraft.sounds.SoundSource.NEUTRAL, Постройки.тише(who), 1.0F);
         }
      }
   }

   public static boolean знаю(String настроение) {
      return "урон".equals(настроение) || ГОЛОСА.containsKey(настроение);
   }

   private static void завести(String настроение, String файл, int сколько) {
      List<net.minecraft.sounds.SoundEvent> голоса = new ArrayList<>();

      for (int номер = 1; номер <= сколько; номер++) {
         net.minecraft.resources.Identifier имя = McFriend.id(файл + номер);
         голоса.add((net.minecraft.sounds.SoundEvent)net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT, имя, net.minecraft.sounds.SoundEvent.createVariableRangeEvent(имя)));
      }

      ГОЛОСА.put(настроение, голоса);
   }

   public static void мяу(net.minecraft.world.entity.Entity who, String настроение) {
      float громкость = Постройки.тише(who);
      if ("урон".equals(настроение)) {
         who.level().playLocalSound(who, who.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.CAT_SOUND_VARIANT).getValueOrThrow(net.minecraft.world.entity.animal.feline.CatSoundVariants.CLASSIC).adultSounds().hurtSound().value(), net.minecraft.sounds.SoundSource.NEUTRAL, громкость, 1.0F);
      } else if ("мурчит".equals(настроение)) {
         who.level().playLocalSound(who, who.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.CAT_SOUND_VARIANT).getValueOrThrow(net.minecraft.world.entity.animal.feline.CatSoundVariants.CLASSIC).adultSounds().purrSound().value(), net.minecraft.sounds.SoundSource.NEUTRAL, громкость, 1.0F);
      } else {
         String какое = какое(настроение);
         List<net.minecraft.sounds.SoundEvent> голоса = ГОЛОСА.get(какое);
         if (голоса != null && !голоса.isEmpty()) {
            who.level().playLocalSound(who, выбрать(какое, голоса), net.minecraft.sounds.SoundSource.NEUTRAL, громкость, 1.0F);
         }
      }
   }

   private static net.minecraft.sounds.SoundEvent выбрать(String настроение, List<net.minecraft.sounds.SoundEvent> голоса) {
      if (голоса.size() == 1) {
         return голоса.get(0);
      } else {
         Integer прошлый = ПРОШЛЫЙ.get(настроение);
         int взят = (int)(Math.random() * (голоса.size() - (прошлый == null ? 0 : 1)));
         if (прошлый != null && взят >= прошлый) {
            взят++;
         }

         ПРОШЛЫЙ.put(настроение, взят);
         return голоса.get(взят);
      }
   }
}
