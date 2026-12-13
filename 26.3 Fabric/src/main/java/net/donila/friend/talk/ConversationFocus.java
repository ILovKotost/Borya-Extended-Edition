package net.donila.friend.talk;
import java.util.*;
import net.donila.friend.entity.BoryaEntity;
/** Temporary conversation hold. No world persistence; releases on timeout, danger or distance. */
public final class ConversationFocus {
 private record Hold(UUID player,long until){}
 private static final Map<BoryaEntity,Hold> holds=new WeakHashMap<>();
 private ConversationFocus(){}
 public static boolean begin(BoryaEntity b,net.minecraft.server.level.ServerPlayer p){var h=holds.get(b);if(h!=null&&h.until()>b.level().getGameTime()&&!h.player().equals(p.getUUID()))return false;holds.put(b,new Hold(p.getUUID(),b.level().getGameTime()+5000));return true;}
 public static void finish(BoryaEntity b,net.minecraft.server.level.ServerPlayer p,String text){var h=holds.get(b);if(h!=null&&h.player().equals(p.getUUID()))holds.put(b,new Hold(h.player(),b.level().getGameTime()+Math.clamp(20+text.length()/4,30,160)));}
 public static void release(BoryaEntity b){holds.remove(b);}
 public static void release(BoryaEntity b,UUID player){var h=holds.get(b);if(h!=null&&h.player().equals(player))holds.remove(b);}
 public static void release(net.minecraft.server.level.ServerPlayer p){holds.entrySet().removeIf(e->e.getValue().player().equals(p.getUUID()));}
 public static net.minecraft.server.level.ServerPlayer listener(BoryaEntity b){var h=holds.get(b);if(h==null)return null;if(!(b.level() instanceof net.minecraft.server.level.ServerLevel w)||h.until()<=w.getGameTime()||!(w.getPlayerByUUID(h.player()) instanceof net.minecraft.server.level.ServerPlayer p)||!p.isAlive()||!b.isAlive()||p.isSpectator()||b.distanceToSqr(p)>144||!b.hasLineOfSight(p)||!b.allowsCompanionUse(p)||b.погиб()||b.вОбмороке()||b.isSleeping()||b.fleeing()||b.выбирается()||b.дерётсяСейчас()||b.isOnFire()||b.isInWater()||b.isInLava()||b.onClimbable()||!b.onGround()){release(b);return null;}return p;}
 public static boolean active(BoryaEntity b){return b.level() instanceof net.minecraft.server.level.ServerLevel && listener(b)!=null;}
 public static void face(BoryaEntity b,net.minecraft.server.level.ServerPlayer p){if(b.цельХода()!=null||b.ищетДорогу()||b.ordered())b.stop();b.getNavigation().stop();b.ходом(0,0,0);b.eyes().смотреть(p);b.getLookControl().setLookAt(p,30f,30f);}
}
