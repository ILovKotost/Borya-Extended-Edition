package net.donila.friend.entity;
import net.minecraft.*;
/** One short-lived, tracked entity per companion cast. Never serialized to a world. */
public final class BoryaBobber extends class_1297 {
 private static final class_2940<Integer> OWNER=class_2945.method_12791(BoryaBobber.class,class_2943.field_13327);
 private long refresh;
 @Override public boolean method_64397(class_3218 world, class_1282 source, float amount) { return false; }
 public BoryaBobber(class_1299<? extends BoryaBobber> type,class_1937 world){super(type,world);method_5875(true);}
 @Override protected void method_5693(class_2945.class_9222 builder){builder.method_56912(OWNER,-1);}
 @Override protected void method_5749(net.minecraft.class_11368 view) {}
 @Override protected void method_5652(net.minecraft.class_11372 view) {}
 public BoryaEntity owner(){return method_73183().method_8469(field_6011.method_12789(OWNER)) instanceof BoryaEntity b?b:null;}
 public void attach(BoryaEntity b,class_243 pos){field_6011.method_12778(OWNER,b.method_5628());updateFloat(pos);}
 public void updateFloat(class_243 pos){refresh=method_73183().method_75260();method_5814(pos.field_1352,pos.field_1351,pos.field_1350);method_18800(0,0,0);}
 @Override public void method_5773(){super.method_5773();if(!method_73183().method_8608()){var b=owner();if(b==null||!b.method_5805()||b.method_31481()||method_73183().method_75260()-refresh>4||!b.method_6079().method_31574(class_1802.field_8378))method_31472();}}
}
