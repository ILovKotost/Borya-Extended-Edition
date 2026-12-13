package net.donila.friend.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.debug.PathReport;
import net.donila.friend.mind.Mind;
import net.donila.friend.mind.Prompt;
import net.donila.friend.mind.Settings;
import net.donila.friend.perception.Descriptions;
import net.donila.friend.perception.Eyes;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_11;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1277;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1314;
import net.minecraft.class_1347;
import net.minecraft.class_1361;
import net.minecraft.class_1374;
import net.minecraft.class_1376;
import net.minecraft.class_1394;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_4135;
import net.minecraft.class_5134;
import net.minecraft.class_7923;
import net.minecraft.class_5132.class_5133;

public class FriendEntity extends class_1314 {
   private static final int LOOK_INTERVAL = 5;
   private final Set<class_2248> known = new HashSet<>();
   private final Mind mind = new Mind();
   private int sinceLastLook = 0;
   private boolean staying = false;
   private final class_1277 bag = new class_1277(27);
   private boolean lookRequested = false;
   private class_2338 miningTarget;
   private final Set<class_2338> spotted = new HashSet<>();
   private static final double FORGET_DISTANCE = 24.0;
   private final Set<class_2338> shelved = new HashSet<>();
   private static final int RECHECK_PER_LOOK = 3;
   private static final int SWING_DURATION = 6;
   private class_243 lastSpot;
   private int stillTicks;
   private int stuckReports;
   private static final int REPORT_INTERVAL = 10;
   private static final double REPORT_RANGE = 64.0;
   private int sinceReport;
   private static final String SEP = System.lineSeparator() + "  ";
   private int sinceExplain;
   private String lastExplained = "";

   public FriendEntity(class_1299<? extends class_1314> type, class_1937 level) {
      super(type, level);
      this.method_5952(true);
   }

   protected void method_5959() {
      this.field_6201.method_6277(0, new class_1347(this));
      this.field_6201.method_6277(1, new class_1374(this, 1.5));
      this.field_6201.method_6277(2, new PickUpGoal(this));
      this.field_6201.method_6277(3, new MineGoal(this));
      this.field_6201.method_6277(4, new SearchGoal(this) {
         @Override
         public boolean method_6264() {
            return !FriendEntity.this.staying && super.method_6264();
         }
      });
      this.field_6201.method_6277(5, new class_1394(this, 1.0) {
         public boolean method_6264() {
            return !FriendEntity.this.staying && !FriendEntity.this.isWorking() && super.method_6264();
         }
      });
      this.field_6201.method_6277(6, new class_1361(this, class_1657.class, 8.0F));
      this.field_6201.method_6277(7, new class_1376(this));
   }

   protected class_1269 method_5992(class_1657 player, class_1268 hand) {
      if (!this.method_73183().method_8608()) {
         class_1799 offered = player.method_5998(hand);
         if (MineGoal.isPickaxe(offered)) {
            class_1799 had = this.method_6118(class_1304.field_6173);
            this.method_5673(class_1304.field_6173, offered.method_46651(1));
            offered.method_7934(1);
            if (!had.method_7960()) {
               if (this.method_73183() instanceof net.minecraft.class_3218 dropWorld) this.method_5775(dropWorld, had);
            }

            player.method_7353(class_2561.method_43470("<Друг> Дай сюда. Я попробую этой штукой."), false);
            return class_1269.field_5812;
         }

         this.staying = !this.staying;
         this.method_5942().method_6340();
         player.method_7353(class_2561.method_43470(this.staying ? "<Друг> Хорошо, стою здесь." : "<Друг> Ладно, пойду побродить."), false);
      }

      return (this.method_73183().method_8608() ? class_1269.field_5812 : class_1269.field_21466);
   }

   public boolean method_5974(double distanceToClosestPlayer) {
      return false;
   }

   public void method_5773() {
      super.method_5773();
      if (this.field_6252) {
         this.field_6279++;
         if (this.field_6279 >= 6) {
            this.field_6279 = 0;
            this.field_6252 = false;
         }
      } else {
         this.field_6279 = 0;
      }

      this.field_6251 = this.field_6279 / 6.0F;
   }

   private void watchForFreeze() {
      class_243 here = this.method_73189();
      if (this.lastSpot != null && here.method_1025(this.lastSpot) < 0.01) {
         this.stillTicks++;
      } else {
         this.stillTicks = 0;
      }

      this.lastSpot = here;
      if (this.stillTicks >= 60 && this.stillTicks % 60 == 0 && this.stuckReports <= 12) {
         this.stuckReports++;
         StringBuilder running = new StringBuilder();

         for (class_4135 w : this.field_6201.method_35115()) {
            if (w.method_19056()) {
               running.append(w.method_19058().getClass().getSimpleName()).append('(').append(w.method_19057()).append(") ");
            }
         }

         String mine = this.miningTarget == null
            ? "нет"
            : this.miningTarget.method_23854()
               + " дист="
               + String.format("%.1f", this.method_33571().method_1022(class_243.method_24953(this.miningTarget)))
               + " путь="
               + this.canWalkTo(this.miningTarget);
         McFriend.LOGGER
            .info(
               "ЗАЛИП {}с | цели: {}| руда: {} | навигация: done={} stuck={} цель={} | отложено={}",
               new Object[]{
                  this.stillTicks / 20,
                  running,
                  mine,
                  this.method_5942().method_6357(),
                  this.method_5942().method_31267(),
                  this.method_5942().method_6355(),
                  this.shelved.size()
               }
            );
      }
   }

   private void reportPaths() {
      if (Settings.get().showPaths && ++this.sinceReport >= 10) {
         this.sinceReport = 0;
         if (this.method_73183() instanceof class_3218 server) {
            class_2338 var12 = null;
            double best = Double.MAX_VALUE;

            for (class_2338 pos : this.shelved) {
               double d = this.method_5707(class_243.method_24953(pos));
               if (d < best) {
                  best = d;
                  var12 = pos;
               }
            }

            class_11 deadEnd = var12 == null ? null : this.method_5942().method_6348(var12, 0);
            class_11 walking = this.method_5942().method_6345();
            List<class_2338> rejected = new ArrayList<>(this.shelved);
            List<class_2338> queued = new ArrayList<>();

            for (class_2338 posx : this.spotted) {
               if (!this.shelved.contains(posx) && !posx.equals(this.miningTarget)) {
                  queued.add(posx);
               }
            }

            PathReport report = new PathReport(
               this.method_5628(),
               PathReport.pointsOf(walking),
               walking == null ? 0 : walking.method_39(),
               PathReport.pointsOf(deadEnd),
               this.miningTarget,
               rejected,
               queued
            );

            for (class_3222 player : server.method_18456()) {
               if (player.method_5858(this) < 4096.0) {
                  ServerPlayNetworking.send(player, report);
               }
            }
         }
      }
   }

   protected void method_5958(net.minecraft.class_3218 tickingWorld) {
      super.method_5958(tickingWorld);
      this.watchForFreeze();
      this.reportPaths();
      class_1657 nearby = this.method_73183().method_18460(this, Settings.get().hearingRange);
      String answer = this.mind.take();
      if (answer != null && nearby != null) {
         this.speak(nearby, answer);
      }

      if (++this.sinceLastLook >= 5 || this.lookRequested) {
         this.sinceLastLook = 0;
         this.lookRequested = false;
         Eyes.Sighting fresh = null;
         List<Eyes.Sighting> seen = Eyes.look(this);

         for (Eyes.Sighting sighting : seen) {
            this.spotted.add(sighting.pos());
            if (!this.known.contains(sighting.block()) && (fresh == null || sighting.distance() < fresh.distance())) {
               fresh = sighting;
            }
         }

         this.miningTarget = this.pickMiningTarget();
         this.explain(seen, this.miningTarget);
         if (fresh != null && nearby != null && !this.mind.isThinking()) {
            if (Settings.get().enabled) {
               this.known.add(fresh.block());
               boolean bright = this.method_73183().method_22339(this.method_24515()) >= 8;
               String situation = Prompt.noticed(fresh, bright);
               if (!this.mind.ask(nearby.method_5477().getString(), null, situation)) {
                  this.speak(nearby, "Слушай, тут " + Descriptions.of(fresh.block()) + ". Что это?");
               }
            }
         }
      }
   }

   public boolean method_20820(class_1799 stack) {
      return this.bag.method_27070(stack);
   }

   public void collect(class_1542 item) {
      this.method_5949(item);
   }

   protected void method_5949(class_1542 item) {
      class_1799 stack = item.method_6983();
      class_1799 left = this.bag.method_5491(stack.method_7972());
      if (left.method_7947() != stack.method_7947()) {
         this.method_29499(item);
         this.method_6103(item, stack.method_7947() - left.method_7947());
         this.method_5783(class_3417.field_15197, 0.2F, 1.6F);
         if (left.method_7960()) {
            item.method_31472();
         } else {
            item.method_6979(left);
         }
      }
   }

   public class_1277 getBag() {
      return this.bag;
   }

   public void method_5652(net.minecraft.class_11372 view) {
      super.method_5652(view);
      class_2487 tag = new class_2487();
      try {
      
      tag.method_10566("Bag", net.donila.friend.port.LegacyStacks.pack(this.bag, this.method_56673()));
      } finally {
         net.donila.friend.port.LegacyEntityData.write(view, tag);
      }
   }

   public void method_5749(net.minecraft.class_11368 view) {
      super.method_5749(view);
      class_2487 tag = net.donila.friend.port.LegacyEntityData.read(view);
      
      net.donila.friend.port.LegacyStacks.unpack(this.bag, tag.method_68569("Bag"), this.method_56673());
   }

   public void requestLook() {
      this.lookRequested = true;
   }

   public boolean isWorking() {
      return this.hasPickaxe();
   }

   public boolean hasPickaxe() {
      return MineGoal.isPickaxe(this.method_6118(class_1304.field_6173));
   }

   public class_2338 getMiningTarget() {
      return this.miningTarget;
   }

   private class_2338 pickMiningTarget() {
      this.spotted.removeIf(posx -> !Eyes.isOre(this.method_73183().method_8320(posx)) || this.method_5707(class_243.method_24953(posx)) > 576.0);
      this.shelved.retainAll(this.spotted);
      List<class_2338> candidates = new ArrayList<>(this.spotted);
      candidates.sort(Comparator.comparingDouble(p -> this.method_5707(class_243.method_24953(p))));
      int rechecked = 0;
      Iterator var3 = candidates.iterator();

      class_2338 pos;
      while (true) {
         if (!var3.hasNext()) {
            return null;
         }

         pos = (class_2338)var3.next();
         if (!this.shelved.contains(pos)) {
            break;
         }

         if (rechecked < 3) {
            rechecked++;
            if (this.canWalkTo(pos)) {
               this.shelved.remove(pos);
               break;
            }
         }
      }

      return pos;
   }

   public Set<class_2338> getSpotted() {
      return this.spotted;
   }

   public boolean isShelved(class_2338 pos) {
      return this.shelved.contains(pos);
   }

   public void forgetMiningTarget(class_2338 pos) {
      if (pos != null) {
         this.shelved.add(pos.method_10062());
      }

      this.miningTarget = null;
   }

   public void onMined(class_2338 pos) {
      this.shelved.remove(pos);
      this.spotted.remove(pos);
      this.miningTarget = null;
   }

   public boolean canWalkTo(class_2338 pos) {
      if (this.method_33571().method_1022(class_243.method_24953(pos)) <= 3.2) {
         return true;
      } else {
         class_11 path = this.method_5942().method_6348(pos, 1);
         return path != null && path.method_21655();
      }
   }

   private void explain(List<Eyes.Sighting> seen, class_2338 chosen) {
      if (Settings.get().explain && ++this.sinceExplain >= 20) {
         this.sinceExplain = 0;
         if (seen.isEmpty()) {
            this.lastExplained = "";
         } else {
            StringBuilder sb = new StringBuilder();
            if (!this.hasPickaxe()) {
               sb.append("нет кирки — не копает вообще. ");
            }

            for (Eyes.Sighting s : seen) {
               String name = class_7923.field_41175.method_10221(s.block()).method_12832();
               sb.append(SEP)
                  .append(name)
                  .append(' ')
                  .append(s.pos().method_23854())
                  .append(" в ")
                  .append(String.format("%.1f", s.distance()))
                  .append(" бл — ");
               if (this.shelved.contains(s.pos())) {
                  sb.append("ОТЛОЖЕНА: дороги не было, жду появления");
               } else if (!this.canWalkTo(s.pos())) {
                  sb.append("НЕ ДОЙТИ: путь не строится");
               } else if (s.pos().equals(chosen)) {
                  sb.append("ЦЕЛЬ — иду копать");
               } else {
                  sb.append("годна, но есть ближе");
               }
            }

            String text = sb.toString();
            if (!text.equals(this.lastExplained)) {
               this.lastExplained = text;
               McFriend.LOGGER.info("ВИЖУ РУДУ: {}", text);
            }
         }
      }
   }

   private void speak(class_1657 listener, String line) {
      listener.method_7353(class_2561.method_43470("<Друг> " + line), false);
   }

   public static class_5133 createAttributes() {
      return class_1308.method_26828().method_26868(class_5134.field_23716, 20.0).method_26868(class_5134.field_23719, 0.25);
   }
}
