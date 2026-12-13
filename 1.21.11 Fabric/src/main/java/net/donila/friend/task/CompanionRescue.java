package net.donila.friend.task;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.*;
public final class CompanionRescue {
 private CompanionRescue(){}
 public static void register(){ServerLivingEntityEvents.ALLOW_DEATH.register(CompanionRescue::allowDeath);}
 static boolean allowDeath(class_1309 living,class_1282 damage,float amount){
  if(!(living instanceof class_3222 player)||player.method_7325()||player.method_31549().field_7477||damage.method_48789(class_8103.field_42242)||damage.method_5529() instanceof class_1657||damage.method_5529() instanceof BoryaEntity)return true;
  var world=player.method_51469();if(player.method_23318()<world.method_31607()||player.method_5771())return true;
  var cats=world.method_8390(BoryaEntity.class,player.method_5829().method_1014(3),cat->cat.method_5805()&&!cat.погиб()&&!cat.вОбмороке()&&!cat.method_6113()&&cat.relationship()>=8&&cat.method_5858(player)<=9&&cat.method_6057(player)&&(cat.isCompanionOwner(player)||(cat.companionOwner()==null&&world.method_8503().method_19466(new net.minecraft.class_11560(player.method_7334())))));
  for(var cat:cats){if(!cat.rescueReady(world.method_75260()))continue;
   for(int i=0;i<cat.bag().method_5439();i++){var stack=cat.bag().method_5438(i);if(!stack.method_31574(class_1802.field_8463)||stack.method_7960())continue;
    stack.method_7934(1);cat.bag().method_5431();cat.markRescue(world.method_75260());player.method_6033(Math.min(player.method_6063(),6));player.method_5646();player.method_5855(player.method_5748());cat.method_6104(class_1268.field_5808);cat.bubble().сказать("Держись! Я тебя не брошу.");player.method_7353(class_2561.method_43470("Боря спас тебя золотым яблоком."),true);return false;
   }
  }return true;
 }
}
