package net.donila.friend.task;

import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/** Server-only, bounded recent damage signals; never chooses an unrelated nearby player. */
public final class OwnerCombat implements Task {
   enum Kind { ASSIST, DEFEND, REVENGE }
   private record Signal(UUID target, Kind kind, long until) {}
   private static final Map<net.minecraft.server.level.ServerLevel, Map<UUID, EnumMap<Kind,Signal>>> SIGNALS = new WeakHashMap<>();
   private static boolean registered;
   private static boolean playerTargets = true;
   private net.minecraft.world.entity.LivingEntity target;
   private Kind kind;
   private long attackAt, routeAt, spokeAt=Long.MIN_VALUE/2;
   private boolean finished;
   private net.minecraft.core.BlockPos routed;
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
         if(taken<=0 || blocked || !(source.getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker) || attacker==victim || !(victim.level() instanceof net.minecraft.server.level.ServerLevel world))return;
         if(victim instanceof net.minecraft.server.level.ServerPlayer owner) record(world,owner,attacker,Kind.DEFEND,300);
         if(attacker instanceof net.minecraft.server.level.ServerPlayer owner) record(world,owner,victim,Kind.ASSIST,160);
      });
      ServerLivingEntityEvents.AFTER_DEATH.register((victim,source)->{
         if(victim instanceof net.minecraft.server.level.ServerPlayer owner && source.getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker && attacker!=owner && victim.level() instanceof net.minecraft.server.level.ServerLevel world)
            record(world,owner,attacker,Kind.REVENGE,600);
      });
   }
   private static void record(net.minecraft.server.level.ServerLevel world,net.minecraft.server.level.ServerPlayer owner,net.minecraft.world.entity.LivingEntity target,Kind kind,long duration){
      if(owner.isSpectator() || target.level()!=world || target instanceof BoryaEntity b && owner.getUUID().equals(b.companionOwner()))return;
      long now=world.getGameTime();
      var entries=SIGNALS.computeIfAbsent(world,w->new HashMap<>());
      entries.values().removeIf(m->{m.values().removeIf(s->s.until()<now);return m.isEmpty();});
      if(entries.size()>=256&&!entries.containsKey(owner.getUUID()))return;
      entries.computeIfAbsent(owner.getUUID(),u->new EnumMap<>(Kind.class)).put(kind,new Signal(target.getUUID(),kind,now+duration));
   }
   static boolean qualifies(double friendship,int fight,Kind kind){return switch(kind){case DEFEND->friendship>=6&&fight>=3;case REVENGE->friendship>=8&&fight>=6;case ASSIST->friendship>=8&&fight>=8;};}
   private net.minecraft.server.level.ServerPlayer owner(BoryaEntity cat,net.minecraft.server.level.ServerLevel world){
      if(cat.companionOwner()==null)return null;
      return world.getPlayerByUUID(cat.companionOwner()) instanceof net.minecraft.server.level.ServerPlayer p && !p.isSpectator()&&cat.distanceToSqr(p)<=1024?p:null;
   }
   private boolean allowed(BoryaEntity cat,net.minecraft.server.level.ServerPlayer owner,net.minecraft.world.entity.LivingEntity candidate,net.minecraft.server.level.ServerLevel world){
      if(candidate==cat||candidate==owner||!candidate.isAlive()||candidate.level()!=world||cat.distanceToSqr(candidate)>576||owner.distanceToSqr(candidate)>1024||cat.isAlliedTo(candidate)||owner.isAlliedTo(candidate))return false;
      if(candidate instanceof net.minecraft.server.level.ServerPlayer p)return playerAllowed(owner,p);
      if(candidate instanceof BoryaEntity other){
         if(other.companionOwner()==null || other.companionOwner().equals(cat.companionOwner()))return false;
         return world.getPlayerByUUID(other.companionOwner()) instanceof net.minecraft.server.level.ServerPlayer p && p.isAlive() && playerAllowed(owner,p);
      }
      // Do not attack passive animals, villagers or pets on behalf of their owner.
      return candidate instanceof net.minecraft.world.entity.monster.Enemy && candidate instanceof net.minecraft.world.entity.Mob mob && !(mob instanceof net.minecraft.world.entity.monster.Creeper) && Уверенность.осилит(cat,mob);
   }
   private static boolean playerAllowed(net.minecraft.server.level.ServerPlayer a,net.minecraft.server.level.ServerPlayer b){return pvpAllowed(playerTargets,a.canHarmPlayer(b),b.canHarmPlayer(a),a.isAlliedTo(b),a.isCreative()||a.isSpectator()||b.isCreative()||b.isSpectator(),a.entityTags().contains("mcfriend.no_companion_pvp")||b.entityTags().contains("mcfriend.no_companion_pvp"));}
   static boolean pvpAllowed(boolean enabled,boolean firstPermission,boolean secondPermission,boolean allied,boolean excludedMode,boolean excludedTag){return enabled&&firstPermission&&secondPermission&&!allied&&!excludedMode&&!excludedTag;}
   private boolean safe(BoryaEntity c){return OpenSkills.бой()&&c.isAlive()&&!c.погиб()&&!c.вОбмороке()&&!c.isSleeping()&&!c.ordered()&&!Tiredness.устал(c)&&c.getHealth()>4&&!c.entityTags().contains(Fight.БЕЗ_ДРАКИ)&&c.нораОткрыть().isEmpty();}
   private Signal choose(BoryaEntity c,net.minecraft.server.level.ServerLevel w,net.minecraft.server.level.ServerPlayer p){
      var entries=SIGNALS.get(w);if(entries==null)return null;var signals=entries.get(p.getUUID());if(signals==null)return null;
      for(Kind k:new Kind[]{Kind.REVENGE,Kind.DEFEND,Kind.ASSIST}){
         var s=signals.get(k);if(s==null||s.until()<w.getGameTime()||(!p.isAlive()&&k!=Kind.REVENGE)||(s.target().equals(blockedTarget)&&w.getGameTime()<blockedUntil)||!qualifies(c.meters().value(net.donila.friend.meter.Meters.ОТНОШЕНИЯ),FightProgress.уровень(),k))continue;
         if(w.getEntity(s.target()) instanceof net.minecraft.world.entity.LivingEntity e&&allowed(c,p,e,w))return s;
      }return null;
   }
   public String name(){return "защищает хозяина";}
   public String doing(){return target==null?"":target.getName().getString();}
   public int rank(){return 56;}
   public boolean claims(BoryaEntity c){if(!(c.level() instanceof net.minecraft.server.level.ServerLevel w)||!safe(c))return false;var p=owner(c,w);return p!=null&&choose(c,w,p)!=null;}
   public void begin(BoryaEntity c){finished=false;target=null;kind=null;routeAt=0;attackAt=0;routed=null;routeFailures=0;c.stop();c.дерётся(true);c.безЛопаты(true);}
   public void tick(BoryaEntity c){
      if(!(c.level() instanceof net.minecraft.server.level.ServerLevel w)||!safe(c)){finished=true;return;}
      var p=owner(c,w);var signal=p==null?null:choose(c,w,p);
      if(signal==null||!(w.getEntity(signal.target()) instanceof net.minecraft.world.entity.LivingEntity e)){finished=true;return;}
      long now=w.getGameTime();
      if(target!=e||kind!=signal.kind()){
         target=e;kind=signal.kind();routeAt=0;routed=null;routeFailures=0;c.снаряжение().достатьМеч(c,e);
         if(now-spokeAt>=100){spokeAt=now;String[] lines=switch(kind){case DEFEND->new String[]{"Эй! Не трогай моего хозяина!","Отойди от него!","Я не дам тебя в обиду."};case REVENGE->new String[]{"За моего хозяина ответишь!","Я это не забуду!","За своего стою до конца!"};case ASSIST->new String[]{"Я с тобой! Вдвоём справимся.","Держись, я помогу!","Вдвоём быстрее!"};};String line=lines[c.getRandom().nextInt(lines.length)];c.bubble().сказать(line,"спокойно",this);if(e instanceof net.minecraft.server.level.ServerPlayer player)player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: "+(kind==Kind.ASSIST?"Я на стороне своего друга!":line)));}
      }
      c.eyes().смотреть(e);c.eyes().бой(17);c.снаряжение().дерётся(c);
      if(c.distanceToSqr(e)<=6.25&&c.hasLineOfSight(e)){
         routeFailures=0;
         if(c.getRoute()!=null||c.ищетДорогу())c.stop();
         if(now>=attackAt){attackAt=now+Math.max(12,24-FightProgress.уровень());c.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);var sword=c.getMainHandItem();float damage=Снаряжение.ступеньМеча(sword)>0?Снаряжение.урон(sword,e):2f;
            if(e.hurtOrSimulate(c.damageSources().mobAttack(c),damage)){c.setLastHurtMob(e);if(Снаряжение.ступеньМеча(sword)>0)sword.hurtAndBreak(1,c,net.minecraft.world.entity.EquipmentSlot.MAINHAND);}
         }
      }else if(now>=routeAt){
         boolean idle=c.getRoute()==null&&!c.ищетДорогу();
         if(routed==null||!routed.closerThan(e.blockPosition(),2.0)||idle){
            routeAt=now+20;routed=e.blockPosition().immutable();
            var pos=Spots.near(w,Spots.of(w),routed,1,2,1,1,c.blockPosition(),c.getBbHeight());
            boolean accepted=pos!=null&&c.sendTo(pos);
            if(!accepted||idle)routeFailures++;
            if(routeFailures>=5){blockedTarget=e.getUUID();blockedUntil=now+60;finished=true;}
         }
      }
   }
   public boolean done(BoryaEntity c){return finished;}
   public void end(BoryaEntity c){c.stop();c.дерётся(false);c.безЛопаты(false);c.eyes().отпустить();target=null;kind=null;}
}
