package net.donila.friend.talk;
import java.util.*;
import net.minecraft.*;
import net.donila.friend.entity.BoryaEntity;
/** Temporary conversation hold. No world persistence; releases on timeout, danger or distance. */
public final class ConversationFocus {
 private record Hold(UUID player,long until){}
 private static final Map<BoryaEntity,Hold> holds=new WeakHashMap<>();
 private ConversationFocus(){}
 public static boolean begin(BoryaEntity b,class_3222 p){var h=holds.get(b);if(h!=null&&h.until()>b.method_73183().method_75260()&&!h.player().equals(p.method_5667()))return false;holds.put(b,new Hold(p.method_5667(),b.method_73183().method_75260()+5000));return true;}
 public static void finish(BoryaEntity b,class_3222 p,String text){var h=holds.get(b);if(h!=null&&h.player().equals(p.method_5667()))holds.put(b,new Hold(h.player(),b.method_73183().method_75260()+Math.clamp(20+text.length()/4,30,160)));}
 public static void release(BoryaEntity b){holds.remove(b);}
 public static void release(BoryaEntity b,UUID player){var h=holds.get(b);if(h!=null&&h.player().equals(player))holds.remove(b);}
 public static void release(class_3222 p){holds.entrySet().removeIf(e->e.getValue().player().equals(p.method_5667()));}
 public static class_3222 listener(BoryaEntity b){var h=holds.get(b);if(h==null)return null;if(!(b.method_73183() instanceof class_3218 w)||h.until()<=w.method_75260()||!(w.method_18470(h.player()) instanceof class_3222 p)||!p.method_5805()||!b.method_5805()||p.method_7325()||b.method_5858(p)>144||!b.method_6057(p)||!b.allowsCompanionUse(p)||b.погиб()||b.вОбмороке()||b.method_6113()||b.fleeing()||b.выбирается()||b.дерётсяСейчас()||b.method_5809()||b.method_5799()||b.method_5771()||b.method_6101()||!b.method_24828()){release(b);return null;}return p;}
 public static boolean active(BoryaEntity b){return b.method_73183() instanceof class_3218 && listener(b)!=null;}
 public static void face(BoryaEntity b,class_3222 p){if(b.цельХода()!=null||b.ищетДорогу()||b.ordered())b.stop();b.method_5942().method_6340();b.ходом(0,0,0);b.eyes().смотреть(p);b.method_5988().method_6226(p,30f,30f);}
}
