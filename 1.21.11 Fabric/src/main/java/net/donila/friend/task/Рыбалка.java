package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.minecraft.*;

public final class Рыбалка implements Task {
   private static final int CAST_RANGE = 12;
   private static final int CAST_RANGE_SQUARED = CAST_RANGE * CAST_RANGE;
   private static final java.util.Map<BoryaEntity, Long> ЗАКАЗЫ = new java.util.WeakHashMap<>();
   private class_2338 вода;
   private class_243 взгляд;
   private class_1799 удочка;
   private int место = -1;
   private long поклёвка;
   private long заброс;
   private boolean готово;
   private long nextScan;
   private net.donila.friend.entity.BoryaBobber bobber;
   private class_243 castStart;
   private class_243 castEnd;
   private void removeBobber(){if(bobber!=null){bobber.method_31472();bobber=null;}}
   private boolean spawnBobber(BoryaEntity cat,class_3218 world){removeBobber();castStart=rodTipToward(cat,castEnd);bobber=new net.donila.friend.entity.BoryaBobber(net.donila.friend.entity.ModEntities.BOBBER,world);bobber.attach(cat,castStart);if(!world.method_8649(bobber)){removeBobber();return false;}return true;}

   public static class_243 rodTip(BoryaEntity cat, float tickDelta) {
      var pose = cat.method_30950(tickDelta);
      return rodTip(pose,cat.method_17682(),Math.toRadians(class_3532.method_17821(tickDelta,cat.field_6220,cat.field_6283)));
   }

   private static class_243 rodTipToward(BoryaEntity cat, class_243 to) {
      var from=cat.method_73189();
      return rodTip(from,cat.method_17682(),Math.atan2(from.field_1352-to.field_1352,to.field_1350-from.field_1350));
   }

   private static class_243 rodTip(class_243 pose,float height,double yaw) {
      return pose.method_1031(Math.cos(yaw)*.34-Math.sin(yaw)*.72,
         height*.78, Math.sin(yaw)*.34+Math.cos(yaw)*.72);
   }

   static class_243 castPosition(class_243 start, class_243 end, double fraction) {
      return start.method_35590(end,fraction).method_1031(0,Math.sin(fraction*Math.PI)*.48,0);
   }

   private static class_243 surface(class_3218 world,class_2338 pos) {
      return class_243.method_24955(pos).method_1031(0,world.method_8316(pos).method_15763(world,pos),0);
   }

   private static boolean clearLine(BoryaEntity cat,class_3218 world,class_243 from,class_243 to) {
      return world.method_17742(new class_3959(from,to,class_3959.class_3960.field_17558,
         class_3959.class_242.field_1348,cat)).method_17783()==class_239.class_240.field_1333;
   }

   private static boolean clearCast(BoryaEntity cat,class_3218 world,class_2338 water) {
      var end=surface(world,water);
      var start=rodTipToward(cat,end);
      var mid=castPosition(start,end,.5);
      return clearLine(cat,world,start,mid)&&clearLine(cat,world,mid,end);
   }

   private static boolean рыба(class_1799 stack) {
      var id = class_7923.field_41178.method_10221(stack.method_7909());
      return id != null && java.util.Set.of("cod", "salmon", "tropical_fish", "pufferfish").contains(id.toString().replace("minecraft:", ""));
   }

   public static boolean естьРыба(BoryaEntity cat) {
      for (int i = 0; i < cat.bag().method_5439(); i++) if (рыба(cat.bag().method_5438(i))) return true;
      return false;
   }

   public static boolean отдатьРыбу(BoryaEntity cat, class_3222 owner) {
      int total = 0;
      for (int i = 0; i < cat.bag().method_5439(); i++) {
         var stack = cat.bag().method_5438(i);
         if (!рыба(stack)) continue;
         var copy = stack.method_7972();
         owner.method_31548().method_7394(copy);
         int moved = stack.method_7947() - copy.method_7947();
         if (moved > 0) cat.bag().method_5434(i, moved);
         total += moved;
      }
      owner.method_7353(class_2561.method_43470(total > 0 ? "Боря отдал рыбу: " + total : "Освободи место в инвентаре."), true);
      return total > 0;
   }

   public static int местоУдочки(BoryaEntity боря) {
      for (int i = 0; i < боря.bag().method_5439(); i++) {
         if (боря.bag().method_5438(i).method_31574(class_1802.field_8378)) return i;
      }
      return -1;
   }

   public static void заказать(BoryaEntity боря, boolean да) {
      if (да) ЗАКАЗЫ.put(боря, боря.method_73183().method_75260() + 200L);
      else ЗАКАЗЫ.remove(боря);
   }

   public static boolean заказана(BoryaEntity боря) {
      Long deadline=ЗАКАЗЫ.get(боря);
      if(deadline==null)return false;
      if(!(боря.tasks().current() instanceof Рыбалка)&&боря.method_73183().method_75260()>=deadline){ЗАКАЗЫ.remove(боря);return false;}
      return true;
   }

   public static class_2338 водаРядом(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир) || !боря.method_24828()
          || боря.method_5854() != null || Terrain.wet(мир, боря.method_24515())) return null;
      class_2338 тут = боря.method_24515();
      class_2338 дальняя = null, запасная = null;
      double дальше = -1.0, ближе = 37.0;
      for (int x = -CAST_RANGE; x <= CAST_RANGE; x++) {
         for (int z = -CAST_RANGE; z <= CAST_RANGE; z++) {
            if (x == 0 && z == 0) continue;
            for (int y = -2; y <= 0; y++) {
               class_2338 где = тут.method_10069(x, y, z);
               double даль = где.method_19770(боря.method_73189());
               if (!мир.method_8477(где) || !пригодна(мир, где) || !clearCast(боря, мир, где)) continue;
               if (даль >= 36.0 && даль <= CAST_RANGE_SQUARED && даль > дальше) {
                  дальняя = где;
                  дальше = даль;
               }
               if (даль < ближе) { запасная = где; ближе = даль; }
            }
         }
      }
      return дальняя != null ? дальняя : запасная;
   }

   private static boolean пригодна(class_3218 мир, class_2338 где) {
      return мир.method_8320(где).method_27852(class_2246.field_10382) && !Terrain.flowing(мир, где)
         && мир.method_8320(где.method_10084()).method_26215();
   }

   public String name() { return "рыбачит"; }
   public int rank() { return 12; }

   public boolean claims(BoryaEntity боря) {
      if (!заказана(боря) || боря.свояШахта().вПоходе() || боря.method_6113() || боря.вОбмороке() || net.donila.friend.meter.Tiredness.устал(боря) || местоУдочки(боря)<0 && !боря.method_6079().method_31574(class_1802.field_8378)) return false;
      long now=боря.method_73183().method_75260();if(now<nextScan)return false;nextScan=now+5;
      вода = водаРядом(боря);
      return вода != null;
   }

   public void begin(BoryaEntity боря) {
      готово = false;
      боря.stop();
      var held = боря.method_6079();
      место = -1;
      if (held.method_31574(class_1802.field_8378)) {
         удочка = held;
      } else {
         место = местоУдочки(боря);
         if (место < 0) { готово = true; return; }
         удочка = боря.bag().method_5441(место);
         if (!held.method_7960()) {
            var remainder = боря.stow(held);
            if (!remainder.method_7960()) {
               боря.bag().method_5447(место,удочка);
               удочка = null;
               готово = true;
               боря.bubble().сказать("Освободи место в мешке для вещи из левой лапы.");
               return;
            }
         }
         боря.method_5673(class_1304.field_6171, удочка);
      }
      if (!(боря.method_73183() instanceof class_3218 level)) { готово = true; return; }
      // The visual copy is tracked separately from the real inventory stack. It carries
      // custom model data only while the bobber is active, selecting the vanilla cast texture.
      var castVisual = удочка.method_46651(1);
      castVisual.method_57379(class_9334.field_54199, net.donila.friend.McFriend.id("cast_fishing_rod"));
      боря.displayedGift(castVisual);
      castEnd = surface(level,вода);
      взгляд = castEnd;
      боря.method_5702(class_2183.class_2184.field_9851,castEnd);
      боря.method_5636(боря.method_36454());
      боря.method_5847(боря.method_36454());
      заброс = боря.method_73183().method_75260();
      if(!(боря.method_73183() instanceof class_3218 world)||!spawnBobber(боря,world)){готово=true;return;}
      поклёвка = заброс + waitTicks(боря);
      боря.method_6104(class_1268.field_5810);
      боря.method_5783(class_3417.field_14596, 0.6F, 1.0F);
      боря.bubble().сказать("Забрасываю. Посмотрим, что клюнет.", "спокойно", this);
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир) || !заказана(боря)
          || боря.method_6079() != удочка || !мир.method_8477(вода)
          || !пригодна(мир, вода) || вода.method_19770(боря.method_73189()) > CAST_RANGE_SQUARED || net.donila.friend.meter.Tiredness.безСил(боря)
          || ((мир.method_75260()%10==0 || мир.method_75260()>=поклёвка+12) && !clearCast(боря,мир,вода))) {
         готово = true;
         return;
      }
      Gaze.глазами(боря, взгляд);
      long сейчас = мир.method_75260();
      long elapsed = сейчас - заброс;
      if(elapsed<0)return;
      if(bobber==null){
         if(!spawnBobber(боря,мир)){готово=true;return;}
         боря.method_6104(class_1268.field_5810);
         боря.method_5783(class_3417.field_14596,0.5F,1.0F);
      }
      if(bobber.method_31481()){готово=true;return;}
      if (elapsed < 12) {
         double fraction = (elapsed + 1) / 12.0;
         bobber.updateFloat(castPosition(castStart,castEnd,fraction));
      } else {
         double dip=сейчас>=поклёвка?-.14:Math.sin(elapsed*.24)*.025;
         bobber.updateFloat(castEnd.method_1031(0,.015+dip,0));
      }
      if (сейчас == поклёвка) {
         мир.method_14199(class_2398.field_11202, false, false, взгляд.field_1352, взгляд.field_1351 + 0.35, взгляд.field_1350, 10, 0.2, 0.1, 0.2, 0.03);
         боря.method_5783(class_3417.field_14660, 0.6F, 1.0F);
      }
      if (сейчас < поклёвка + 12) return;
      var контекст = new class_8567.class_8568(мир)
         .method_51874(class_181.field_24424, взгляд)
         .method_51874(class_181.field_1229, удочка)
         .method_51874(class_181.field_1226, боря)
         .method_51871(Math.max(0,class_1890.method_8223(мир,удочка,боря)))
         .method_51875(class_173.field_1176);
      var улов = мир.method_8503().method_58576().method_58295(class_39.field_353).method_51878(контекст);
      boolean full=false;
      for (class_1799 вещь : улов) {
         class_1799 остаток = stowCatch(боря,вещь);
         if (!остаток.method_7960()){class_2248.method_9577(мир, боря.method_24515(), остаток);full=true;}
      }
      if(!улов.isEmpty())net.donila.friend.skills.BoryaProgress.опыт(мир, 120);
      удочка.method_7970(1, боря, class_1304.field_6171);
      боря.method_6104(class_1268.field_5810);
      боря.method_5783(class_3417.field_15093, 0.6F, 1.0F);
      if (full){готово=true;боря.bubble().сказать("Сумка полная. Улов рядом, пора разгрузиться.");}
      else if (удочка.method_7960()){готово=true;боря.bubble().сказать("Удочка сломалась. Нужна новая.");}
      else {
         removeBobber();
         заброс = сейчас + 12;
         поклёвка = заброс + waitTicks(боря);
      }
   }

   private int waitTicks(BoryaEntity cat){
      int base=100+cat.method_59922().method_43048(140);
      if(!(cat.method_73183() instanceof class_3218 world))return base;
      int lure=Math.max(0,(int)(class_1890.method_60158(world,удочка,cat)*20));
      int delay = fishingDelay(base, lure, world.method_8419() && world.method_8311(вода.method_10084()));
      return net.donila.friend.skills.OpenSkills.открыт("borya", "рыболов") ? Math.max(30, delay * 3 / 4) : delay;
   }
   static int fishingDelay(int base,int lure,boolean rain){return Math.max(40,(int)((base-(long)Math.max(0,lure))*(rain?.8:1)));}
   /** Keep the original rod slot free for returning the tool after the task. */
   private class_1799 stowCatch(BoryaEntity cat,class_1799 stack){
      var bag=cat.bag();int left=stack.method_7947();
      for(int i=0;i<bag.method_5439()&&left>0;i++){if(i==место)continue;var there=bag.method_5438(i);if(!there.method_7960()&&class_1799.method_31577(there,stack)){int put=Math.min(left,Math.max(0,Math.min(there.method_7914(),bag.method_5444())-there.method_7947()));if(put>0){there.method_7933(put);bag.method_5447(i,there);left-=put;}}}
      for(int i=0;i<bag.method_5439()&&left>0;i++){if(i==место||!bag.method_5438(i).method_7960()||!bag.method_5437(i,stack))continue;int put=Math.min(left,Math.min(stack.method_7914(),bag.method_5444()));if(put>0){bag.method_5447(i,stack.method_46651(put));left-=put;}}
      bag.method_5431();return left==0?class_1799.field_8037:stack.method_46651(left);
   }

   public boolean done(BoryaEntity боря) { return готово || !заказана(боря); }

   public void end(BoryaEntity боря) {
      removeBobber();
      боря.displayedGift(class_1799.field_8037);
      заказать(боря, false);
      Gaze.отпустить(боря, взгляд);
      if (место >= 0 && удочка != null && боря.method_6079() == удочка) {
         боря.method_5673(class_1304.field_6171, class_1799.field_8037);
         if (место >= 0 && боря.bag().method_5438(место).method_7960()) {
            боря.bag().method_5447(место, удочка);
         } else {
            var остаток = боря.stow(удочка);
            if (!остаток.method_7960()) class_2248.method_9577(боря.method_73183(), боря.method_24515(), остаток);
         }
      }
      место = -1;
      удочка = null;
      вода = null;
      взгляд = null;
   }
}
