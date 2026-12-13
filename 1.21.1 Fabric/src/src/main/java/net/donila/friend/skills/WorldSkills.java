package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.Load;
import net.minecraft.class_18;
import net.minecraft.class_1937;
import net.minecraft.class_2487;
import net.minecraft.class_2497;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_3218;
import net.minecraft.class_18.class_8645;
import net.minecraft.class_7225.class_7874;

public final class WorldSkills extends class_18 {
   private static final String ИМЯ = "mcfriend_skills";
   private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
   private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
   private static final class_8645<WorldSkills> FACTORY = new class_8645<>(WorldSkills::новая, WorldSkills::load, null);
   private static volatile WorldSkills сейчас = new WorldSkills();
   private static final ThreadLocal<WorldSkills> ACTIVE = new ThreadLocal<>();
   private static final ThreadLocal<WorldSkills> CLIENT = new ThreadLocal<>();
   volatile List<String> открытые = List.of();
   volatile int очкиБоя;
   volatile int уровеньБоя;
   volatile int опытБоя;
   volatile List<Integer> стенкиПоказаны;
   volatile List<String> узлыПоказаны;
   volatile Integer ступеньБояПоказана;
   volatile boolean замокБояСломан;
   volatile long прожито = -1L;
   volatile long часыБыли = -1L;
   volatile int очкиБориВзято;
   volatile int очкиБориПоказано;
   volatile Integer ступеньБориПоказана;
   volatile int gardenXp, herdXp;
   volatile int очкиШахты;
   volatile int уровеньШахты;
   volatile int опытШахты;
   volatile List<Integer> стенкиШахтыПоказаны;
   volatile List<String> узлыШахтыПоказаны;
   volatile Integer ступеньШахтыПоказана;
   volatile boolean киркаШахтыПоказана;
   volatile long вместеВШахте;
   volatile List<String> рудыУчёбы = List.of();
   volatile boolean первыйУголь;
   volatile boolean первоеЖелезо;
   volatile boolean первыйЛазурит;
   volatile List<String> первыеРуды = List.of();
   volatile boolean первоеКопаниеЖдёт;
   volatile long окноШахтыОткрылосьМс;
   volatile boolean вернулсяВИгру;
   volatile long первоеКопаниеЖдётСМс;

   private WorldSkills() {
   }

   private static WorldSkills новая() {
      WorldSkills п = new WorldSkills();
      if (СТЕНД) {
         п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
      }

      return п;
   }

   public static WorldSkills get() {
      WorldSkills current = ACTIVE.get();
      if (current != null) return current;
      WorldSkills client = CLIENT.get();
      return client == null ? сейчас : client;
   }

   static WorldSkills clientState() {
      WorldSkills state = CLIENT.get();
      if (state == null) {
         state = new WorldSkills();
         CLIENT.set(state);
      }
      return state;
   }

   public static Scope forCat(net.donila.friend.entity.BoryaEntity cat) {
      if (cat != null && cat.companionOwner() != null && cat.method_37908() instanceof class_3218 world) {
         return forOwner(world, cat.companionOwner());
      }
      return enter(сейчас);
   }

   static Scope forOwner(class_3218 world, java.util.UUID owner) {
      return enter(world.method_8503().method_30002().method_17983()
         .method_17924(FACTORY, "mcfriend_skills_" + owner));
   }

   private static Scope enter(WorldSkills selected) {
      var before = ACTIVE.get();
      ACTIVE.set(selected);
      return new Scope(before);
   }

   public static final class Scope implements AutoCloseable {
      private final WorldSkills before;
      private Scope(WorldSkills before) { this.before = before; }
      public void close() {
         if (before == null) ACTIVE.remove();
         else ACTIVE.set(before);
      }
   }

   public static void register() {
      ServerWorldEvents.LOAD.register((Load)(сервер, мир) -> {
         if (мир.method_27983() == class_1937.field_25179) {
            открыт(мир);
         }
      });
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)сервер -> сейчас = new WorldSkills());
      ServerTickEvents.END_SERVER_TICK.register((EndTick)сервер -> BoryaProgress.тик(сервер.method_30002()));
   }

   private static void открыт(class_3218 мир) {
      сейчас = (WorldSkills)мир.method_17983().method_17924(FACTORY, "mcfriend_skills");
   }

   void изменено() {
      this.method_80();
   }

   private static WorldSkills load(class_2487 тег, class_7874 реестры) {
      WorldSkills п = new WorldSkills();
      п.открытые = строки(тег, "открытые");
      п.gardenXp = FarmRules.clampXp(тег.method_10550("gardenXp"));
      п.herdXp = FarmRules.clampXp(тег.method_10550("herdXp"));
      п.очкиБоя = тег.method_10550("очкиБоя");
      п.уровеньБоя = тег.method_10550("уровеньБоя");
      п.опытБоя = тег.method_10550("опытБоя");
      п.стенкиПоказаны = тег.method_10545("стенкиПоказаны") ? числа(тег, "стенкиПоказаны") : null;
      п.узлыПоказаны = тег.method_10545("узлыПоказаны") ? строки(тег, "узлыПоказаны") : null;
      п.ступеньБояПоказана = тег.method_10545("ступеньБояПоказана") ? тег.method_10550("ступеньБояПоказана") : null;
      п.замокБояСломан = тег.method_10577("замокБояСломан");
      п.прожито = тег.method_10545("прожито") ? тег.method_10537("прожито") : -1L;
      п.часыБыли = тег.method_10545("часыБыли") ? тег.method_10537("часыБыли") : -1L;
      п.очкиБориВзято = тег.method_10550("очкиБориВзято");
      п.очкиБориПоказано = тег.method_10550("очкиБориПоказано");
      п.ступеньБориПоказана = тег.method_10545("ступеньБориПоказана") ? тег.method_10550("ступеньБориПоказана") : null;
      п.очкиШахты = тег.method_10550("очкиШахты");
      п.уровеньШахты = тег.method_10550("уровеньШахты");
      п.опытШахты = тег.method_10550("опытШахты");
      п.стенкиШахтыПоказаны = тег.method_10545("стенкиШахтыПоказаны") ? числа(тег, "стенкиШахтыПоказаны") : null;
      п.узлыШахтыПоказаны = тег.method_10545("узлыШахтыПоказаны") ? строки(тег, "узлыШахтыПоказаны") : null;
      п.ступеньШахтыПоказана = тег.method_10545("ступеньШахтыПоказана") ? тег.method_10550("ступеньШахтыПоказана") : null;
      п.киркаШахтыПоказана = тег.method_10577("киркаШахтыПоказана");
      п.вместеВШахте = тег.method_10537("вместеВШахте");
      п.рудыУчёбы = тег.method_10545("рудыУчёбы") ? строки(тег, "рудыУчёбы") : List.of();
      п.первыйУголь = тег.method_10577("первыйУголь");
      п.первоеЖелезо = тег.method_10577("первоеЖелезо");
      п.первыйЛазурит = тег.method_10577("первыйЛазурит");
      п.первыеРуды = тег.method_10545("первыеРуды") ? строки(тег, "первыеРуды") : List.of();
      п.первоеКопаниеЖдёт = тег.method_10577("первоеКопаниеЖдёт");
      return п;
   }

   public class_2487 method_75(class_2487 тег, class_7874 реестры) {
      class_2499 открытые = new class_2499();
      this.открытые.forEach(s -> открытые.add(class_2519.method_23256(s)));
      тег.method_10566("открытые", открытые);
      тег.method_10569("gardenXp", this.gardenXp);
      тег.method_10569("herdXp", this.herdXp);
      тег.method_10569("очкиБоя", this.очкиБоя);
      тег.method_10569("уровеньБоя", this.уровеньБоя);
      тег.method_10569("опытБоя", this.опытБоя);
      if (this.стенкиПоказаны != null) {
         class_2499 стенки = new class_2499();
         this.стенкиПоказаны.forEach(i -> стенки.add(class_2497.method_23247(i)));
         тег.method_10566("стенкиПоказаны", стенки);
      }

      if (this.узлыПоказаны != null) {
         class_2499 узлы = new class_2499();
         this.узлыПоказаны.forEach(s -> узлы.add(class_2519.method_23256(s)));
         тег.method_10566("узлыПоказаны", узлы);
      }

      if (this.ступеньБояПоказана != null) {
         тег.method_10569("ступеньБояПоказана", this.ступеньБояПоказана);
      }

      тег.method_10556("замокБояСломан", this.замокБояСломан);
      тег.method_10544("прожито", this.прожито);
      тег.method_10544("часыБыли", this.часыБыли);
      тег.method_10569("очкиБориВзято", this.очкиБориВзято);
      тег.method_10569("очкиБориПоказано", this.очкиБориПоказано);
      if (this.ступеньБориПоказана != null) {
         тег.method_10569("ступеньБориПоказана", this.ступеньБориПоказана);
      }

      тег.method_10569("очкиШахты", this.очкиШахты);
      тег.method_10569("уровеньШахты", this.уровеньШахты);
      тег.method_10569("опытШахты", this.опытШахты);
      if (this.стенкиШахтыПоказаны != null) {
         class_2499 стенки = new class_2499();
         this.стенкиШахтыПоказаны.forEach(i -> стенки.add(class_2497.method_23247(i)));
         тег.method_10566("стенкиШахтыПоказаны", стенки);
      }

      if (this.узлыШахтыПоказаны != null) {
         class_2499 узлы = new class_2499();
         this.узлыШахтыПоказаны.forEach(s -> узлы.add(class_2519.method_23256(s)));
         тег.method_10566("узлыШахтыПоказаны", узлы);
      }

      if (this.ступеньШахтыПоказана != null) {
         тег.method_10569("ступеньШахтыПоказана", this.ступеньШахтыПоказана);
      }

      тег.method_10556("киркаШахтыПоказана", this.киркаШахтыПоказана);
      тег.method_10544("вместеВШахте", this.вместеВШахте);
      class_2499 руды = new class_2499();
      this.рудыУчёбы.forEach(s -> руды.add(class_2519.method_23256(s)));
      тег.method_10566("рудыУчёбы", руды);
      тег.method_10556("первыйУголь", this.первыйУголь);
      тег.method_10556("первоеЖелезо", this.первоеЖелезо);
      тег.method_10556("первыйЛазурит", this.первыйЛазурит);
      class_2499 первые = new class_2499();
      this.первыеРуды.forEach(s -> первые.add(class_2519.method_23256(s)));
      тег.method_10566("первыеРуды", первые);
      тег.method_10556("первоеКопаниеЖдёт", this.первоеКопаниеЖдёт);
      return тег;
   }

   private static List<String> строки(class_2487 тег, String ключ) {
      List<String> с = new ArrayList<>();
      class_2499 список = тег.method_10554(ключ, 8);

      for (int i = 0; i < список.size(); i++) {
         с.add(список.method_10608(i));
      }

      return List.copyOf(с);
   }

   private static List<Integer> числа(class_2487 тег, String ключ) {
      List<Integer> с = new ArrayList<>();
      class_2499 список = тег.method_10554(ключ, 3);

      for (int i = 0; i < список.size(); i++) {
         с.add(список.method_10600(i));
      }

      return List.copyOf(с);
   }
}
