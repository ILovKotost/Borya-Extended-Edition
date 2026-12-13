package net.donila.friend.task;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.*;

public final class SecondHome {
   private static final Map<BoryaEntity, Plan> PLANS = new WeakHashMap<>();
   private static final Map<BoryaEntity, Long> RETRY = new WeakHashMap<>();

   private static final class Plan {
      final class_3218 world;
      final class_2338 site;
      final long expires;
      final Set<class_2338> changes = new HashSet<>();
      boolean offered;
      boolean accepted;
      Plan(class_3218 world, class_2338 site) {
         this.world = world;
         this.site = site.method_10062();
         this.expires = world.method_75260() + 7200;
      }
   }

   public static void placed(class_3222 owner, class_2338 position) {
      var cat = Wheel.ближний(owner);
      var world = owner.method_51469();
      long now = world.method_75260();
      if (cat == null || !cat.isCompanionOwner(owner) || cat.method_5858(owner) > 100 || cat.дом().дом() == null
         || cat.relationship() < 5 || RETRY.getOrDefault(cat, 0L) > now || cat.вОбмороке()) return;
      var home = cat.дом().дом();
      if (Math.hypot(position.method_10263() + .5 - home.x(), position.method_10260() + .5 - home.z()) < 14) return;
      var plan = PLANS.get(cat);
      if (plan == null || plan.world != world || plan.expires <= now || !plan.accepted && !plan.site.method_19771(position, 9)) {
         plan = new Plan(world, position);
         PLANS.put(cat, plan);
      }
      if (plan.site.method_19771(position, 9) && plan.changes.size() < 8) plan.changes.add(position.method_10062());
      if (plan.changes.size() >= 8 && !plan.offered && !cat.bubble().говорит()) {
         plan.offered = true;
         cat.bubble().сказать("Ого, новая стройка! Это для меня или просто огромный склад под булыжник?");
      }
   }

   public static void buttons(class_3222 owner, BoryaEntity cat, java.util.List<WheelShow.Ответ> entries) {
      var plan = PLANS.get(cat);
      if (plan == null || !plan.offered || !cat.isCompanionOwner(owner)
         || plan.world != owner.method_51469() || plan.expires <= plan.world.method_75260()
         || cat.method_5858(owner) > 100 || !plan.site.method_19771(owner.method_24515(), 13)) return;
      if (!plan.accepted) entries.add(new WheelShow.Ответ("second_home_yes", "Это твой дом", true, ""));
      else entries.add(new WheelShow.Ответ("second_home_check", "Дом готов?", true, ""));
      entries.add(new WheelShow.Ответ("second_home_no", "Забрось", true, ""));
   }

   public static boolean answer(class_3222 player, BoryaEntity cat, String choice) {
      var plan = PLANS.get(cat);
      if (plan == null) return false;
      if (choice.equals("second_home_no")) {
         PLANS.remove(cat);
         RETRY.put(cat, plan.world.method_75260() + 2400);
         cat.bubble().сказать("А я уже место под когтеточку присмотрел. Ладно, пойду погуляю.");
      } else {
         plan.accepted = true;
         ready(player, cat, plan);
      }
      return true;
   }

   private static void ready(class_3222 player, BoryaEntity cat, Plan plan) {
      class_2338 bed = null;
      boolean chest = false, furnace = false, crafting = false;
      var world = plan.world;
      var site = plan.site;
      for (var pos : class_2338.method_10097(site.method_10069(-6,-2,-6), site.method_10069(6,4,6))) {
         if (!world.method_8477(pos) || !world.method_8505(player, pos)) continue;
         if (BoryaBed.изголовье(world, pos) && !BoryaBed.подДождём(world, pos)) bed = pos.method_10062();
         var block = world.method_8320(pos).method_26204();
         chest |= block instanceof class_2281 && !net.donila.friend.box.Box.trapped(world, pos);
         furnace |= world.method_8321(pos) instanceof class_2609;
         crafting |= block instanceof class_2304;
      }
      if (bed == null || !chest || !furnace || !crafting) {
         var missing = new java.util.ArrayList<String>();
         if (bed == null) missing.add("кровать под крышей");
         if (!chest) missing.add("сундук");
         if (!furnace) missing.add("печь");
         if (!crafting) missing.add("верстак");
         cat.bubble().сказать("Мой дом? Вот это да! Для переезда ещё нужны: " + String.join(", ", missing) + ".");
      } else {
         cat.care().assignHome(cat, player, bed);
         PLANS.remove(cat);
         RETRY.put(cat, world.method_75260() + 7200);
      }
   }
}
