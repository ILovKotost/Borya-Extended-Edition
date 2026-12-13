package net.donila.friend.move;
import net.minecraft.*;
import java.util.*;
/** Wooden/tagged trapdoors are opened on the main thread, never destroyed by route mining. */
public final class Hatches {
 private Hatches(){}
 public static boolean hatch(class_2680 s){return s.method_26204() instanceof class_2533 || s.method_26164(class_3481.field_15487);}
 public static boolean shut(class_2680 s){return hatch(s)&&s.method_28498(class_2533.field_11631)&&!s.method_11654(class_2533.field_11631);}
 public static boolean manual(class_2680 s){return shut(s)&&s.method_26164(class_3481.field_15491)&&s.method_26227().method_15769();}
 /** Only consider an actual ladder under the hatch. Do not treat other floor blocks as holes. */
 public static boolean shaft(class_1922 level,class_2338 p){var s=level.method_8320(p);if(!hatch(s))return false;var lower=level.method_8320(p.method_10074());
  return s.method_28498(class_2533.field_11631)&&(manual(s)||s.method_11654(class_2533.field_11631))&&s.method_26227().method_15769()&&Terrain.climbSafe(level,p.method_10074())&&s.method_28498(class_2383.field_11177)&&lower.method_28498(class_2383.field_11177)&&s.method_11654(class_2383.field_11177)==lower.method_11654(class_2383.field_11177);}
 public static class_1922 opened(class_1922 level,class_2338 p){return new Carved(level,Set.of(p));}
 public static List<class_2338> between(class_1922 level,Move m){
  if(m.kind()!=Move.Kind.LADDER)return List.of();
  var cells=new LinkedHashSet<class_2338>();
  for(var p:List.of(m.from(),m.to(),m.from().method_10084(),m.to().method_10084()))if(shaft(level,p))cells.add(p);
  return List.copyOf(cells);
 }
 public static class_1922 view(class_1922 level,Move m){for(var p:between(level,m))level=opened(level,p);return level;}
 public static void routes(class_1922 level,class_2338 at,Moves.Body body,List<Move> out){
  // descend from the rim or from the closed hatch itself onto the first ladder rung
  for(var p:List.of(at,at.method_10093(class_2350.field_11034),at.method_10093(class_2350.field_11039),at.method_10093(class_2350.field_11035),at.method_10093(class_2350.field_11043),at.method_10074())){
   if(!shaft(level,p))continue;
   var lower=p.method_10074(); var v=opened(level,p);
   if(Terrain.fits(v,lower,body.height())&&Terrain.fits(v,p,body.height())&&Math.abs(at.method_10264()-p.method_10264())<=1)
    out.add(new Move(at,lower,18,Move.Kind.LADDER));
  }
  // ascend from ladder to the platform next to the hatch
  var p=at.method_10084();if(!shaft(level,p))return;
  var v=opened(level,p);
  if(!Terrain.fits(v,p,body.height()))return;
  for(var side:class_2350.class_2353.field_11062){
   var to=p.method_10093(side);
   if(Terrain.standable(v,to,body.height())&&Terrain.footHeight(v,to)<=p.method_10264()+.05)out.add(new Move(at,to,19,Move.Kind.LADDER));
  }
 }
 public static boolean open(net.donila.friend.entity.WalkerEntity who,class_2338 p){
  var world=who.method_73183();var s=world.method_8320(p);if(!world.method_22340(p)||!world.method_8477(p)||!shaft(world,p)||who.method_5707(class_243.method_24953(p))>9)return false;
  if(!shut(s))return true;
  if (!(world instanceof class_3218 live) || !live.method_64395().method_76185(class_1928.field_19388)) return false;
  if(who instanceof net.donila.friend.entity.BoryaEntity cat&&cat.companionOwner()!=null&&world instanceof class_3218 server){
   if(!(server.method_18470(cat.companionOwner()) instanceof class_3222 owner)||!server.method_8505(owner,p))return false;
  }
  boolean changed=world.method_8652(p,s.method_11657(class_2533.field_11631,true),3);
  if(changed){who.method_6104(class_1268.field_5808);world.method_8396(null,p,class_3417.field_14766,class_3419.field_15245,.8f,1f);}
  return changed;
 }
}
