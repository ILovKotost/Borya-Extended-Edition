package net.donila.friend.skills;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerLevel;

/** XP and purchased nodes are held by the same per-owner WorldSkills as mining/combat. */
public final class FarmProgress {
   public static boolean open(String branch){return FarmRules.valid(branch)&&OpenSkills.открыт("borya",branch.equals("garden")?"сад":"ферма");}
   public static int total(String branch){var w=WorldSkills.get();return FarmRules.clampXp("garden".equals(branch)?w.gardenXp:"herd".equals(branch)?w.herdXp:0);}
   public static int level(String branch){return open(branch)?FarmRules.level(total(branch)):0;}
   public static int xp(String branch){return open(branch)?FarmRules.progress(total(branch)):0;}
   public static int needed(String branch){return open(branch)?FarmRules.needed(total(branch)):FarmRules.needed(0);}
   public static float fraction(String branch){return !open(branch)?0:needed(branch)==0?1:(float)xp(branch)/needed(branch);}
   public static boolean has(String branch,String id){return open(branch)&&OpenSkills.открыт(branch,id);}
   private static int bought(String branch){return (int)FarmRules.upgrades(branch).stream().filter(u->has(branch,u.id())).count();}
   public static int points(String branch){return open(branch)?FarmRules.points(total(branch),bought(branch)):0;}
   public static boolean canBuy(String branch,String id){return FarmRules.canBuy(branch,id,total(branch),bought(branch),open(branch),has(branch,id));}
   public static synchronized boolean buy(String branch,String id){if(!canBuy(branch,id))return false;OpenSkills.открыть(branch,id);return true;}
   public static void award(BoryaEntity cat,String branch,int amount){
      if(!(cat.level() instanceof net.minecraft.server.level.ServerLevel)||amount<=0||!FarmRules.valid(branch))return;
      try(var scope=WorldSkills.forCat(cat)){
         if(!open(branch))return;
         var w=WorldSkills.get();int old=total(branch), next=FarmRules.add(old,amount);
         if(old==next)return;
         if(branch.equals("garden"))w.gardenXp=next;else w.herdXp=next;
         w.изменено();
         if(FarmRules.level(next)>FarmRules.level(old))cat.bubble().сказать((branch.equals("garden")?"Садовничество":"Животноводство")+": уровень "+FarmRules.level(next)+"! Загляни в навыки (K).");
      }
   }
   private static boolean g(String id){return has("garden",id);}
   private static boolean h(String id){return has("herd",id);}
   public static int gardenScan(){return g("master")?10:g("watch")?20:40;}
   public static int gardenBatch(){return g("master")?48:g("large")?40:g("shift")?24:16;}
   public static int gardenDelay(){return g("master")?2:g("expert")?3:g("hands")?5:6;}
   public static int gardenRetry(){return g("retry")?100:200;}
   public static int herdScan(){return h("master")?10:h("watch")?20:40;}
   public static int herdDelay(){return h("master")?40:h("expert")?80:h("quick")?120:160;}
   public static int milkDelay(){return h("dairy")?1200:h("milk")?1800:2400;}
   public static int herdDeadline(){return h("patient")?300:200;}
   public static double productReach(){return h("reach")?2.5:2;}
   private FarmProgress(){}
}
