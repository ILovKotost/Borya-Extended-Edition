package net.donila.friend.task;

import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/** Server-only, bounded recent damage signals; never chooses an unrelated nearby player. */
public final class OwnerCombat implements Task {
   enum Kind { ASSIST, DEFEND, REVENGE }
   private record Signal(UUID target, Kind kind, long until) {}
   private static final Map<class_3218, Map<UUID, EnumMap<Kind,Signal>>> SIGNALS = new WeakHashMap<>();
   private static boolean registered;
   private static boolean playerTargets = true;
   private class_1309 target;
   private Kind kind;
   private long attackAt, routeAt, spokeAt=Long.MIN_VALUE/2;
   private boolean finished;
   private class_2338 routed;
   private int routeFailures;
   private UUID blockedTarget;
   private long blockedUntil;

   public static void register(){
      if(registered)return; registered=true;
      try {
         var path=net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("mcfriend-combat.properties");
         var props=new Properties();
         if(java.nio.file.Files.exists(path))try(var in=java.nio.file.Files.newInputStream(path)){props.load(in);}
         else {java.nio.file.Files.createDirectories(path.getParent());props.setProperty("allowPlayerTargets","true");try(var out=java.nio.file.Files.newOutputStream(path)){props.store(out,"Borya personal companion PvP; set false for protected servers");}}
         playerTargets=Boolean.parseBoolean(props.getProperty("allowPlayerTargets","true"));
      }catch(Exception e){playerTargets=false;net.donila.friend.McFriend.LOGGER.warn("Companion PvP config unreadable; player targets disabled",e);}
      ServerLivingEntityEvents.AFTER_DAMAGE.register((victim,source,base,taken,blocked)->{
         if(taken<=0 || blocked || !(source.method_5529() instanceof class_1309 attacker) || attacker==victim || !(victim.method_73183() instanceof class_3218 world))return;
         if(victim instanceof class_3222 owner) record(world,owner,attacker,Kind.DEFEND,300);
         if(attacker instanceof class_3222 owner) record(world,owner,victim,Kind.ASSIST,160);
      });
      ServerLivingEntityEvents.AFTER_DEATH.register((victim,source)->{
         if(victim instanceof class_3222 owner && source.method_5529() instanceof class_1309 attacker && attacker!=owner && victim.method_73183() instanceof class_3218 world)
            record(world,owner,attacker,Kind.REVENGE,600);
      });
   }
   private static void record(class_3218 world,class_3222 owner,class_1309 target,Kind kind,long duration){
      if(owner.method_7325() || target.method_73183()!=world || target instanceof BoryaEntity b && owner.method_5667().equals(b.companionOwner()))return;
      long now=world.method_75260();
      var entries=SIGNALS.computeIfAbsent(world,w->new HashMap<>());
      entries.values().removeIf(m->{m.values().removeIf(s->s.until()<now);return m.isEmpty();});
      if(entries.size()>=256&&!entries.containsKey(owner.method_5667()))return;
      entries.computeIfAbsent(owner.method_5667(),u->new EnumMap<>(Kind.class)).put(kind,new Signal(target.method_5667(),kind,now+duration));
   }
   static boolean qualifies(double friendship,int fight,Kind kind){return switch(kind){case DEFEND->friendship>=6&&fight>=3;case REVENGE->friendship>=8&&fight>=6;case ASSIST->friendship>=8&&fight>=8;};}
   private class_3222 owner(BoryaEntity cat,class_3218 world){
      if(cat.companionOwner()==null)return null;
      return world.method_18470(cat.companionOwner()) instanceof class_3222 p && !p.method_7325()&&cat.method_5858(p)<=1024?p:null;
   }
   private boolean allowed(BoryaEntity cat,class_3222 owner,class_1309 candidate,class_3218 world){
      if(candidate==cat||candidate==owner||!candidate.method_5805()||candidate.method_73183()!=world||cat.method_5858(candidate)>576||owner.method_5858(candidate)>1024||cat.method_5722(candidate)||owner.method_5722(candidate))return false;
      if(candidate instanceof class_3222 p)return playerAllowed(owner,p);
      if(candidate instanceof BoryaEntity other){
         if(other.companionOwner()==null || other.companionOwner().equals(cat.companionOwner()))return false;
         return world.method_18470(other.companionOwner()) instanceof class_3222 p && p.method_5805() && playerAllowed(owner,p);
      }
      // Do not attack passive animals, villagers or pets on behalf of their owner.
      return candidate instanceof class_1569 && candidate instanceof class_1308 mob && !(mob instanceof class_1548) && Уверенность.осилит(cat,mob);
   }
   private static boolean playerAllowed(class_3222 a,class_3222 b){return pvpAllowed(playerTargets,a.method_7256(b),b.method_7256(a),a.method_5722(b),a.method_68878()||a.method_7325()||b.method_68878()||b.method_7325(),a.method_5752().contains("mcfriend.no_companion_pvp")||b.method_5752().contains("mcfriend.no_companion_pvp"));}
   static boolean pvpAllowed(boolean enabled,boolean firstPermission,boolean secondPermission,boolean allied,boolean excludedMode,boolean excludedTag){return enabled&&firstPermission&&secondPermission&&!allied&&!excludedMode&&!excludedTag;}
   private boolean safe(BoryaEntity c){return OpenSkills.бой()&&c.method_5805()&&!c.погиб()&&!c.вОбмороке()&&!c.method_6113()&&!c.ordered()&&!Tiredness.устал(c)&&c.method_6032()>4&&!c.method_5752().contains(Fight.БЕЗ_ДРАКИ)&&c.нораОткрыть().isEmpty();}
   private Signal choose(BoryaEntity c,class_3218 w,class_3222 p){
      var entries=SIGNALS.get(w);if(entries==null)return null;var signals=entries.get(p.method_5667());if(signals==null)return null;
      for(Kind k:new Kind[]{Kind.REVENGE,Kind.DEFEND,Kind.ASSIST}){
         var s=signals.get(k);if(s==null||s.until()<w.method_75260()||(!p.method_5805()&&k!=Kind.REVENGE)||(s.target().equals(blockedTarget)&&w.method_75260()<blockedUntil)||!qualifies(c.meters().value(net.donila.friend.meter.Meters.ОТНОШЕНИЯ),FightProgress.уровень(),k))continue;
         if(w.method_66347(s.target()) instanceof class_1309 e&&allowed(c,p,e,w))return s;
      }return null;
   }
   public String name(){return "защищает хозяина";}
   public String doing(){return target==null?"":target.method_5477().getString();}
   public int rank(){return 56;}
   public boolean claims(BoryaEntity c){if(!(c.method_73183() instanceof class_3218 w)||!safe(c))return false;var p=owner(c,w);return p!=null&&choose(c,w,p)!=null;}
   public void begin(BoryaEntity c){finished=false;target=null;kind=null;routeAt=0;attackAt=0;routed=null;routeFailures=0;c.stop();c.дерётся(true);c.безЛопаты(true);}
   public void tick(BoryaEntity c){
      if(!(c.method_73183() instanceof class_3218 w)||!safe(c)){finished=true;return;}
      var p=owner(c,w);var signal=p==null?null:choose(c,w,p);
      if(signal==null||!(w.method_66347(signal.target()) instanceof class_1309 e)){finished=true;return;}
      long now=w.method_75260();
      if(target!=e||kind!=signal.kind()){
         target=e;kind=signal.kind();routeAt=0;routed=null;routeFailures=0;c.снаряжение().достатьМеч(c,e);
         if(now-spokeAt>=100){spokeAt=now;String[] lines=switch(kind){case DEFEND->new String[]{"Эй! Не трогай моего хозяина!","Отойди от него!","Я не дам тебя в обиду."};case REVENGE->new String[]{"За моего хозяина ответишь!","Я это не забуду!","За своего стою до конца!"};case ASSIST->new String[]{"Я с тобой! Вдвоём справимся.","Держись, я помогу!","Вдвоём быстрее!"};};String line=lines[c.method_59922().method_43048(lines.length)];c.bubble().сказать(line,"спокойно",this);if(e instanceof class_3222 player)player.method_7353(class_2561.method_43470("Боря: "+(kind==Kind.ASSIST?"Я на стороне своего друга!":line)),false);}
      }
      c.eyes().смотреть(e);c.eyes().бой(17);c.снаряжение().дерётся(c);
      if(c.method_5858(e)<=6.25&&c.method_6057(e)){
         routeFailures=0;
         if(c.getRoute()!=null||c.ищетДорогу())c.stop();
         if(now>=attackAt){attackAt=now+Math.max(12,24-FightProgress.уровень());c.method_6104(class_1268.field_5808);var sword=c.method_6047();float damage=Снаряжение.ступеньМеча(sword)>0?Снаряжение.урон(sword,e):2f;
            if(e.method_64420(c.method_48923().method_48812(c),damage)){c.method_6114(e);if(Снаряжение.ступеньМеча(sword)>0)sword.method_7970(1,c,class_1304.field_6173);}
         }
      }else if(now>=routeAt){
         boolean idle=c.getRoute()==null&&!c.ищетДорогу();
         if(routed==null||!routed.method_19771(e.method_24515(),2.0)||idle){
            routeAt=now+20;routed=e.method_24515().method_10062();
            var pos=Spots.near(w,Spots.of(w),routed,1,2,1,1,c.method_24515(),c.method_17682());
            boolean accepted=pos!=null&&c.sendTo(pos);
            if(!accepted||idle)routeFailures++;
            if(routeFailures>=5){blockedTarget=e.method_5667();blockedUntil=now+60;finished=true;}
         }
      }
   }
   public boolean done(BoryaEntity c){return finished;}
   public void end(BoryaEntity c){c.stop();c.дерётся(false);c.безЛопаты(false);c.eyes().отпустить();target=null;kind=null;}
}
