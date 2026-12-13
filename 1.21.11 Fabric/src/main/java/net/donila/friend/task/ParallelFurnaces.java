package net.donila.friend.task;
import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.drop.Toss;
import net.minecraft.*;
/** Explicitly assigned, isolated ordinary furnaces. No chunk loads or foreign output collection. */
final class ParallelFurnaces implements Task {
 private static final int LIMIT=8;
 private static final class Job {String world; class_2338 pos; int remaining; long retry; Job(String w,class_2338 p,int n){world=w;pos=p;remaining=n;}}
 private UUID sharedOwner; private final CompanionCare care; private final List<Job> jobs=new ArrayList<>();
 private Job target; private boolean done; private int route=-1; private long deadline,next;
 ParallelFurnaces(CompanionCare c){care=c;}
 private static String dim(class_3218 w){return w.method_27983().method_29177().toString();}
 boolean contains(class_3218 w,class_2338 p){return jobs.stream().anyMatch(j->j.world.equals(dim(w))&&j.pos.equals(p));}
 boolean add(class_3218 w,class_2338 p,UUID owner){if(jobs.size()>=LIMIT||contains(w,p))return false;sharedOwner=owner;jobs.add(new Job(dim(w),p.method_10062(),0));return true;}
 boolean clear(){jobs.clear();sharedOwner=null;return true;}
 class_2487 save(){var t=new class_2487();if(sharedOwner!=null)t.method_67494("owner", net.minecraft.class_4844.field_40825, sharedOwner);int i=0;for(Job j:jobs){var x=new class_2487();x.method_10582("world",j.world);x.method_10544("pos",j.pos.method_10063());x.method_10569("remaining",j.remaining);t.method_10566("f"+(i++),x);}return t;}
 void load(class_2487 t){jobs.clear();sharedOwner=t.method_67491("owner", net.minecraft.class_4844.field_40825).isPresent()?t.method_67491("owner", net.minecraft.class_4844.field_40825).orElseThrow():null;for(int i=0;i<LIMIT;i++)if(t.method_10545("f"+i)){var x=t.method_68568("f"+i);jobs.add(new Job(x.method_10558("world").orElse(""),class_2338.method_10092(x.method_10537("pos").orElse(0L)),Math.clamp(x.method_10568("remaining").orElse((short) 0),0,8)));}}
 public String name(){return "плавит железо в нескольких печах";} public int rank(){return 2;}
 private class_3222 owner(BoryaEntity c,class_3218 w){UUID id=c.companionOwner()==null?sharedOwner:c.companionOwner();return id!=null&&w.method_18470(id) instanceof class_3222 p&&(c.companionOwner()!=null||w.method_8503().method_19466(new net.minecraft.class_11560(p.method_7334())))?p:null;}
 private boolean allowed(BoryaEntity c,class_3218 w,Job j){var p=owner(c,w);return p!=null&&j.world.equals(dim(w))&&w.method_22340(j.pos)&&w.method_8477(j.pos)&&w.method_8505(p,j.pos)&&c.method_73189().method_1022(j.pos.method_46558())<=1024&&!j.pos.equals(care.assignedPosition(w,"furnace"))&&!j.pos.equals(c.запасЖелеза().плавит())&&!j.pos.equals(c.запасЖелеза().печка());}
 private boolean ready(BoryaEntity c,class_3218 w){return !jobs.isEmpty()&&owner(c,w)!=null&&!c.switched("ходить за мной")&&!c.вОбмороке()&&!c.method_6113()&&!net.donila.friend.meter.Tiredness.устал(c)&&w.method_64395().method_76185(class_1928.field_19388);}
 private static boolean empty(class_2609 f){return f.method_5438(0).method_7960()&&f.method_5438(1).method_7960()&&f.method_5438(2).method_7960();}
 private static boolean has(BoryaEntity c,java.util.function.Predicate<class_1799> p){for(int i=0;i<c.bag().method_5439();i++){var s=c.bag().method_5438(i);if(!s.method_7960()&&p.test(s))return true;}return false;}
 private static boolean raw(class_1799 s){return ЖелезныеВещи.сырьё(s);}
 private static boolean fuel(class_1799 s){return ЖелезныеВещи.уголь(s);}
 // If a player or another automation changed slots, abandon the claim rather than take foreign items.
 private static boolean matches(Job j,class_2609 f){return (f.method_5438(0).method_7960()||raw(f.method_5438(0)))&&(f.method_5438(2).method_7960()||ЖелезныеВещи.слиток(f.method_5438(2)))&&Печка.руды(f)+Печка.слитков(f)==j.remaining;}
 public boolean claims(BoryaEntity c){if(!(c.method_73183() instanceof class_3218 w)||!ready(c,w)||w.method_75260()<next||c.field_6012%20!=0)return false;target=null;int priority=0;for(Job j:jobs){if(j.retry>w.method_75260()||!allowed(c,w,j))continue;var f=Печка.тут(w,j.pos);if(f==null){j.remaining=0;continue;}if(j.remaining>0&&!matches(j,f)){j.remaining=0;j.retry=w.method_75260()+200;continue;}int p=j.remaining>0&&Печка.слитков(f)>0?2:j.remaining==0&&empty(f)&&Печка.свободна(w,j.pos)&&has(c,ParallelFurnaces::raw)&&has(c,ParallelFurnaces::fuel)?1:0;if(p>priority){priority=p;target=j;}}return target!=null;}
 public void begin(BoryaEntity c){done=false;route=-1;deadline=c.method_73183().method_75260()+400;}
 public void tick(BoryaEntity c){if(!(c.method_73183() instanceof class_3218 w)||target==null||!ready(c,w)||!allowed(c,w,target)||w.method_75260()>=deadline){done=true;return;}var f=Печка.тут(w,target.pos);if(f==null){target.remaining=0;done=true;return;}if(c.method_73189().method_1022(target.pos.method_46558())>7){if(route<0){var p=Spots.near(w,Spots.of(w),target.pos,1,2,1,1,c.method_24515(),c.method_17682());if(p==null||!c.sendTo(p)){done=true;return;}route=c.trip();}else if(c.trip()!=route||c.getRoute()==null&&!c.ищетДорогу())done=true;return;}
 // Require an unobstructed interaction; never use a furnace through a wall.
 var hit=w.method_17742(new class_3959(c.method_33571(),target.pos.method_46558(),class_3959.class_3960.field_17558,class_3959.class_242.field_1348,c));if(!hit.method_17777().equals(target.pos)){done=true;return;}
 if(target.remaining>0){if(matches(target,f))target.remaining-=Печка.взятьСлитки(c,f,target.remaining);else target.remaining=0;}
 else if(empty(f)&&Печка.свободна(w,target.pos)){class_1799 coal=class_1799.field_8037;for(int i=0;i<c.bag().method_5439();i++){var s=c.bag().method_5438(i);if(!s.method_7960()&&fuel(s)){coal=Toss.take(c.bag(),new class_1799(s.method_7909()),1);break;}}if(!coal.method_7960()){int n=Печка.положитьРуду(c,f,8);if(n>0){f.method_5447(1,coal);f.method_5431();target.remaining=n;}else{var rest=c.stow(coal);if(!rest.method_7960())if (c.method_73183() instanceof net.minecraft.class_3218 dropWorld) c.method_5775(dropWorld, rest);}}}
 done=true;}
 public boolean done(BoryaEntity c){return done;} public void end(BoryaEntity c){if(route>=0&&c.trip()==route)c.stop();long now=c.method_73183().method_75260();if(target!=null)target.retry=now+100;next=now+40;target=null;route=-1;}
}
