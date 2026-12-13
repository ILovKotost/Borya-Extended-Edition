package net.donila.friend.task;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelShow;
public final class SecondHome {
   private static final Map<BoryaEntity, Plan> PLANS = new WeakHashMap<>();
   private static final Map<BoryaEntity, Long> RETRY = new WeakHashMap<>();

   private static final class Plan {
      final net.minecraft.server.level.ServerLevel world;
      final net.minecraft.core.BlockPos site;
      final long expires;
      final Set<net.minecraft.core.BlockPos> changes = new HashSet<>();
      boolean offered;
      boolean accepted;
      Plan(net.minecraft.server.level.ServerLevel world, net.minecraft.core.BlockPos site) {
         this.world = world;
         this.site = site.immutable();
         this.expires = world.getGameTime() + 7200;
      }
   }

   public static void placed(net.minecraft.server.level.ServerPlayer owner, net.minecraft.core.BlockPos position) {
      var cat = Wheel.ближний(owner);
      var world = owner.level();
      long now = world.getGameTime();
      if (cat == null || !cat.isCompanionOwner(owner) || cat.distanceToSqr(owner) > 100 || cat.дом().дом() == null
         || cat.relationship() < 5 || RETRY.getOrDefault(cat, 0L) > now || cat.вОбмороке()) return;
      var home = cat.дом().дом();
      if (Math.hypot(position.getX() + .5 - home.x(), position.getZ() + .5 - home.z()) < 14) return;
      var plan = PLANS.get(cat);
      if (plan == null || plan.world != world || plan.expires <= now || !plan.accepted && !plan.site.closerThan(position, 9)) {
         plan = new Plan(world, position);
         PLANS.put(cat, plan);
      }
      if (plan.site.closerThan(position, 9) && plan.changes.size() < 8) plan.changes.add(position.immutable());
      if (plan.changes.size() >= 8 && !plan.offered && !cat.bubble().говорит()) {
         plan.offered = true;
         cat.bubble().сказать("Ого, новая стройка! Это для меня или просто огромный склад под булыжник?");
      }
   }

   public static void buttons(net.minecraft.server.level.ServerPlayer owner, BoryaEntity cat, java.util.List<WheelShow.Ответ> entries) {
      var plan = PLANS.get(cat);
      if (plan == null || !plan.offered || !cat.isCompanionOwner(owner)
         || plan.world != owner.level() || plan.expires <= plan.world.getGameTime()
         || cat.distanceToSqr(owner) > 100 || !plan.site.closerThan(owner.blockPosition(), 13)) return;
      if (!plan.accepted) entries.add(new WheelShow.Ответ("second_home_yes", "Это твой дом", true, ""));
      else entries.add(new WheelShow.Ответ("second_home_check", "Дом готов?", true, ""));
      entries.add(new WheelShow.Ответ("second_home_no", "Забрось", true, ""));
   }

   public static boolean answer(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, String choice) {
      var plan = PLANS.get(cat);
      if (plan == null) return false;
      if (choice.equals("second_home_no")) {
         PLANS.remove(cat);
         RETRY.put(cat, plan.world.getGameTime() + 2400);
         cat.bubble().сказать("А я уже место под когтеточку присмотрел. Ладно, пойду погуляю.");
      } else {
         plan.accepted = true;
         ready(player, cat, plan);
      }
      return true;
   }

   private static void ready(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, Plan plan) {
      net.minecraft.core.BlockPos bed = null;
      boolean chest = false, furnace = false, crafting = false;
      var world = plan.world;
      var site = plan.site;
      for (var pos : net.minecraft.core.BlockPos.betweenClosed(site.offset(-6,-2,-6), site.offset(6,4,6))) {
         if (!world.isLoaded(pos) || !world.mayInteract(player, pos)) continue;
         if (BoryaBed.изголовье(world, pos) && !BoryaBed.подДождём(world, pos)) bed = pos.immutable();
         var block = world.getBlockState(pos).getBlock();
         chest |= block instanceof net.minecraft.world.level.block.ChestBlock && !net.donila.friend.box.Box.trapped(world, pos);
         furnace |= world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
         crafting |= block instanceof net.minecraft.world.level.block.CraftingTableBlock;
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
         RETRY.put(cat, world.getGameTime() + 7200);
      }
   }
}
