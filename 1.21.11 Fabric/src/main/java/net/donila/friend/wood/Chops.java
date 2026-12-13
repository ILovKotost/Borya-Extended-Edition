package net.donila.friend.wood;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.Load;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_18;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_2520;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3489;
import net.minecraft.class_7923;

import net.minecraft.class_7225.class_7874;

public final class Chops {
   static final int ПОМНИТ = 5;
   public static final long ПЕРЕРЫВ = 600L;
   private static volatile Chops.Помнит сейчас = new Chops.Помнит();

   private Chops() {
   }

   public static void register() {
      ServerWorldEvents.LOAD.register((Load)(сервер, мир) -> {
         if (мир.method_27983() == class_1937.field_25179) {
            сейчас = Chops.Помнит.of(мир);
         }
      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)сервер -> сейчас = new Chops.Помнит());
      PlayerBlockBreakEvents.AFTER
         .register(
            (After)(мир, игрок, где, что, блок) -> {
               if (игрок instanceof class_3222 кто && мир instanceof class_3218 сервер && Trees.бревно(что)) {
                  if (листваРядом(сервер, где)) {
                     Chops.Помнит.of(сервер)
                        .рубка(
                           кто.method_5667(), new Chops.Рубка(сервер.method_75260(), где.method_10062(), что.method_26204(), Axes.ступень(кто.method_6047()))
                        );
                  }
               }
            }
         );
   }

   static boolean листваРядом(class_3218 мир, class_2338 где) {
      for (class_2338 p : class_2338.method_10097(где.method_10069(-2, -1, -2), где.method_10069(2, 3, 2))) {
         if (Trees.живаяЛиства(мир.method_8320(p))) {
            return true;
         }
      }

      return false;
   }

   public static Set<class_2248> породы(class_3218 мир, UUID кто) {
      Set<class_2248> породы = new LinkedHashSet<>(Chops.Помнит.of(мир).породы(кто));
      if (кто != null && мир.method_18470(кто) instanceof class_3222 игрок) {
         for (class_1799 s : игрок.method_31548().method_67533()) {
            if (s.method_31573(class_3489.field_15539) && s.method_7909() instanceof class_1747 б) {
               породы.add(б.method_7711());
            }
         }
      }

      return породы;
   }

   public static long серия(UUID кто) {
      return сейчас.серия(кто);
   }

   public static void забыть(UUID кто) {
      сейчас.забыть(кто);
   }

   public static void рубил(class_3222 кто, class_2338 где, class_2248 порода, int топор) {
      Chops.Помнит.of(кто.method_51469()).рубка(кто.method_5667(), new Chops.Рубка(кто.method_51469().method_75260(), где.method_10062(), порода, топор));
   }

   public static Chops.Рубка последняя(UUID кто) {
      return сейчас.последняя(кто);
   }

   public static final class Помнит extends net.donila.friend.port.LegacyState {
      static final net.donila.friend.port.LegacyState.Factory<Chops.Помнит> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Chops.Помнит::new, Chops.Помнит::load, null);
      static final String ИМЯ = "mcfriend_chops";
      private final Map<UUID, Deque<class_2960>> породы = new HashMap<>();
      private final Map<UUID, Deque<Chops.Рубка>> рубки = new HashMap<>();
      private final Map<UUID, Long> серии = new HashMap<>();
      static final String РУБКИ = "рубки";
      static final String СЕРИИ = "серии";

      public static Chops.Помнит of(class_3218 мир) {
         return (Chops.Помнит)мир.method_8503().method_30002().method_17983().method_17924(FACTORY.type("mcfriend_chops"));
      }

      void рубка(UUID кто, Chops.Рубка р) {
         Deque<Chops.Рубка> мои = this.рубки.computeIfAbsent(кто, к -> new ArrayDeque<>());
         if (мои.isEmpty() || р.когда() - мои.peekFirst().когда() > 600L) {
            this.серии.put(кто, р.когда());
         }

         мои.addFirst(р);

         while (мои.size() > 40) {
            мои.removeLast();
         }

         this.срубил(кто, р.порода());
         this.method_80();
      }

      Chops.Рубка последняя(UUID кто) {
         Deque<Chops.Рубка> мои = this.рубки.get(кто);
         return мои != null && !мои.isEmpty() ? мои.peekFirst() : null;
      }

      long серия(UUID кто) {
         return this.серии.getOrDefault(кто, -1L);
      }

      void забыть(UUID кто) {
         boolean было = this.рубки.remove(кто) != null;
         было |= this.серии.remove(кто) != null;
         if (было) {
            this.method_80();
         }
      }

      void срубил(UUID кто, class_2248 порода) {
         class_2960 имя = class_7923.field_41175.method_10221(порода);
         Deque<class_2960> мои = this.породы.computeIfAbsent(кто, к -> new ArrayDeque<>());
         if (!имя.equals(мои.peekFirst())) {
            мои.remove(имя);
            мои.addFirst(имя);

            while (мои.size() > 5) {
               мои.removeLast();
            }

            this.method_80();
         }
      }

      public List<class_2248> породы(UUID кто) {
         List<class_2248> всё = new ArrayList<>();

         for (class_2960 имя : this.породы.getOrDefault(кто, new ArrayDeque<>())) {
            class_7923.field_41175.method_17966(имя).ifPresent(всё::add);
         }

         return всё;
      }

      public class_2487 method_75(class_2487 tag) {
         for (Entry<UUID, Deque<class_2960>> е : this.породы.entrySet()) {
            class_2499 список = new class_2499();

            for (class_2960 имя : е.getValue()) {
               список.add(class_2519.method_23256(имя.toString()));
            }

            tag.method_10566(е.getKey().toString(), список);
         }

         class_2487 рубки = new class_2487();

         for (Entry<UUID, Deque<Chops.Рубка>> е : this.рубки.entrySet()) {
            class_2499 список = new class_2499();

            for (Chops.Рубка р : е.getValue()) {
               class_2487 одна = new class_2487();
               одна.method_10544("когда", р.когда());
               одна.method_10544("где", р.где().method_10063());
               одна.method_10582("порода", class_7923.field_41175.method_10221(р.порода()).toString());
               одна.method_10569("топор", р.топор());
               список.add(одна);
            }

            рубки.method_10566(е.getKey().toString(), список);
         }

         tag.method_10566("рубки", рубки);
         class_2487 серии = new class_2487();
         this.серии.forEach((кто, с) -> серии.method_10544(кто.toString(), с));
         tag.method_10566("серии", серии);
         return tag;
      }

      public static Chops.Помнит load(class_2487 tag) {
         Chops.Помнит п = new Chops.Помнит();
         class_2487 рубки = tag.method_68568("рубки");

         for (String кто : рубки.method_10541()) {
            try {
               Deque<Chops.Рубка> мои = new ArrayDeque<>();

               for (class_2520 т : рубки.method_68569(кто)) {
                  class_2487 одна = (class_2487)т;
                  class_2960 имя = class_2960.method_12829(одна.method_10558("порода").orElse(""));
                  class_2248 порода = имя == null ? null : (class_2248)class_7923.field_41175.method_17966(имя).orElse(null);
                  if (порода != null) {
                     мои.addLast(
                        new Chops.Рубка(одна.method_10537("когда").orElse(0L), class_2338.method_10092(одна.method_10537("где").orElse(0L)), порода, одна.method_10550("топор").orElse(0))
                     );
                  }
               }

               п.рубки.put(UUID.fromString(кто), мои);
            } catch (IllegalArgumentException var14) {
            }
         }

         class_2487 серии = tag.method_68568("серии");

         for (String кто : серии.method_10541()) {
            try {
               п.серии.put(UUID.fromString(кто), серии.method_10537(кто).orElse(0L));
            } catch (IllegalArgumentException var12) {
            }
         }

         for (String кто : tag.method_10541()) {
            try {
               Deque<class_2960> мои = new ArrayDeque<>();

               for (class_2520 тx : tag.method_68569(кто)) {
                  class_2960 имя = class_2960.method_12829(тx.method_68658().orElse(""));
                  if (имя != null) {
                     мои.addLast(имя);
                  }
               }

               п.породы.put(UUID.fromString(кто), мои);
            } catch (IllegalArgumentException var13) {
            }
         }

         return п;
      }
   }

   public record Рубка(long когда, class_2338 где, class_2248 порода, int топор) {
   }
}
