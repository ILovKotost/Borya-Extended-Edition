package net.donila.friend.talk;
import java.util.*;
import net.minecraft.*;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
/** Controlled, infrequent exclamations after actual severe damage or owner death. */
public final class CriticalSpeech {
 static final Object TRUSTED=new Object();
 private static final Map<BoryaEntity,Long> last=new WeakHashMap<>();
 private CriticalSpeech(){}
 static void register(){
  ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{if(entity instanceof BoryaEntity b&&taken>0&&!blocked&&b.method_6032()>0&&SpeechTone.critical(b.method_6032(),false))say(b,"Блядь, еле стою! Нужно отойти.");});
  ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{if(entity instanceof class_3222 p&&source.method_5529() instanceof class_1308){for(var b:p.method_51469().method_18467(BoryaEntity.class,p.method_5829().method_1014(12)))if(b.isCompanionOwner(p)&&b.method_5805()&&!b.погиб()&&!b.вОбмороке())say(b,"Блядь… Нет! Держись, я рядом!");}});
 }
 private static void say(BoryaEntity b,String text){long now=b.method_73183().method_75260();Long old=last.get(b);if(old!=null&&now>=old&&now-old<2400)return;if(b.method_59922().method_43048(100)>=12)return;last.put(b,now);b.bubble().сказать(text,"испуг",TRUSTED);}
}
