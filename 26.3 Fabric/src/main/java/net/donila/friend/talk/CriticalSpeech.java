package net.donila.friend.talk;
import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
/** Controlled, infrequent exclamations after actual severe damage or owner death. */
public final class CriticalSpeech {
 static final Object TRUSTED=new Object();
 private static final Map<BoryaEntity,Long> last=new WeakHashMap<>();
 private CriticalSpeech(){}
 static void register(){
  ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{if(entity instanceof BoryaEntity b&&taken>0&&!blocked&&b.getHealth()>0&&SpeechTone.critical(b.getHealth(),false))say(b,"Блядь, еле стою! Нужно отойти.");});
  ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{if(entity instanceof net.minecraft.server.level.ServerPlayer p&&source.getEntity() instanceof net.minecraft.world.entity.Mob){for(var b:p.level().getEntitiesOfClass(BoryaEntity.class,p.getBoundingBox().inflate(12)))if(b.isCompanionOwner(p)&&b.isAlive()&&!b.погиб()&&!b.вОбмороке())say(b,"Блядь… Нет! Держись, я рядом!");}});
 }
 private static void say(BoryaEntity b,String text){long now=b.level().getGameTime();Long old=last.get(b);if(old!=null&&now>=old&&now-old<2400)return;if(b.getRandom().nextInt(100)>=12)return;last.put(b,now);b.bubble().сказать(text,"испуг",TRUSTED);}
}
