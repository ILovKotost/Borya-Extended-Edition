package net.donila.friend.task;
import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.drop.Toss;
/** Explicitly assigned, isolated ordinary furnaces. No chunk loads or foreign output collection. */
final class ParallelFurnaces implements Task {
 private static final int LIMIT=8;
 private static final class Job {String world; net.minecraft.core.BlockPos pos; int remaining; long retry; Job(String w,net.minecraft.core.BlockPos p,int n){world=w;pos=p;remaining=n;}}
 private UUID sharedOwner; private final CompanionCare care; private final List<Job> jobs=new ArrayList<>();
 private Job target; private boolean done; private int route=-1; private long deadline,next;
 ParallelFurnaces(CompanionCare c){care=c;}
 private static String dim(net.minecraft.server.level.ServerLevel w){return w.dimension().identifier().toString();}
 boolean contains(net.minecraft.server.level.ServerLevel w,net.minecraft.core.BlockPos p){return jobs.stream().anyMatch(j->j.world.equals(dim(w))&&j.pos.equals(p));}
 boolean add(net.minecraft.server.level.ServerLevel w,net.minecraft.core.BlockPos p,UUID owner){if(jobs.size()>=LIMIT||contains(w,p))return false;sharedOwner=owner;jobs.add(new Job(dim(w),p.immutable(),0));return true;}
 boolean clear(){jobs.clear();sharedOwner=null;return true;}
 net.minecraft.nbt.CompoundTag save(){var t=new net.minecraft.nbt.CompoundTag();if(sharedOwner!=null)t.store("owner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, sharedOwner);int i=0;for(Job j:jobs){var x=new net.minecraft.nbt.CompoundTag();x.putString("world",j.world);x.putLong("pos",j.pos.asLong());x.putInt("remaining",j.remaining);t.put("f"+(i++),x);}return t;}
 void load(net.minecraft.nbt.CompoundTag t){jobs.clear();sharedOwner=t.read("owner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent()?t.read("owner", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow():null;for(int i=0;i<LIMIT;i++)if(t.contains("f"+i)){var x=t.getCompoundOrEmpty("f"+i);jobs.add(new Job(x.getString("world").orElse(""),net.minecraft.core.BlockPos.of(x.getLong("pos").orElse(0L)),Math.clamp(x.getShort("remaining").orElse((short) 0),0,8)));}}
 public String name(){return "плавит железо в нескольких печах";} public int rank(){return 2;}
 private net.minecraft.server.level.ServerPlayer owner(BoryaEntity c,net.minecraft.server.level.ServerLevel w){UUID id=c.companionOwner()==null?sharedOwner:c.companionOwner();return id!=null&&w.getPlayerByUUID(id) instanceof net.minecraft.server.level.ServerPlayer p&&(c.companionOwner()!=null||w.getServer().isSingleplayerOwner(new net.minecraft.server.players.NameAndId(p.getGameProfile())))?p:null;}
 private boolean allowed(BoryaEntity c,net.minecraft.server.level.ServerLevel w,Job j){var p=owner(c,w);return p!=null&&j.world.equals(dim(w))&&w.hasChunkAt(j.pos)&&w.isLoaded(j.pos)&&w.mayInteract(p,j.pos)&&c.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(j.pos))<=1024&&!j.pos.equals(care.assignedPosition(w,"furnace"))&&!j.pos.equals(c.запасЖелеза().плавит())&&!j.pos.equals(c.запасЖелеза().печка());}
 private boolean ready(BoryaEntity c,net.minecraft.server.level.ServerLevel w){return !jobs.isEmpty()&&owner(c,w)!=null&&!c.switched("ходить за мной")&&!c.вОбмороке()&&!c.isSleeping()&&!net.donila.friend.meter.Tiredness.устал(c)&&w.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING);}
 private static boolean empty(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f){return f.getItem(0).isEmpty()&&f.getItem(1).isEmpty()&&f.getItem(2).isEmpty();}
 private static boolean has(BoryaEntity c,java.util.function.Predicate<net.minecraft.world.item.ItemStack> p){for(int i=0;i<c.bag().getContainerSize();i++){var s=c.bag().getItem(i);if(!s.isEmpty()&&p.test(s))return true;}return false;}
 private static boolean raw(net.minecraft.world.item.ItemStack s){return ЖелезныеВещи.сырьё(s);}
 private static boolean fuel(net.minecraft.world.item.ItemStack s){return ЖелезныеВещи.уголь(s);}
 // If a player or another automation changed slots, abandon the claim rather than take foreign items.
 private static boolean matches(Job j,net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity f){return (f.getItem(0).isEmpty()||raw(f.getItem(0)))&&(f.getItem(2).isEmpty()||ЖелезныеВещи.слиток(f.getItem(2)))&&Печка.руды(f)+Печка.слитков(f)==j.remaining;}
 public boolean claims(BoryaEntity c){if(!(c.level() instanceof net.minecraft.server.level.ServerLevel w)||!ready(c,w)||w.getGameTime()<next||c.tickCount%20!=0)return false;target=null;int priority=0;for(Job j:jobs){if(j.retry>w.getGameTime()||!allowed(c,w,j))continue;var f=Печка.тут(w,j.pos);if(f==null){j.remaining=0;continue;}if(j.remaining>0&&!matches(j,f)){j.remaining=0;j.retry=w.getGameTime()+200;continue;}int p=j.remaining>0&&Печка.слитков(f)>0?2:j.remaining==0&&empty(f)&&Печка.свободна(w,j.pos)&&has(c,ParallelFurnaces::raw)&&has(c,ParallelFurnaces::fuel)?1:0;if(p>priority){priority=p;target=j;}}return target!=null;}
 public void begin(BoryaEntity c){done=false;route=-1;deadline=c.level().getGameTime()+400;}
 public void tick(BoryaEntity c){if(!(c.level() instanceof net.minecraft.server.level.ServerLevel w)||target==null||!ready(c,w)||!allowed(c,w,target)||w.getGameTime()>=deadline){done=true;return;}var f=Печка.тут(w,target.pos);if(f==null){target.remaining=0;done=true;return;}if(c.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(target.pos))>7){if(route<0){var p=Spots.near(w,Spots.of(w),target.pos,1,2,1,1,c.blockPosition(),c.getBbHeight());if(p==null||!c.sendTo(p)){done=true;return;}route=c.trip();}else if(c.trip()!=route||c.getRoute()==null&&!c.ищетДорогу())done=true;return;}
 // Require an unobstructed interaction; never use a furnace through a wall.
 var hit=w.clip(new net.minecraft.world.level.ClipContext(c.getEyePosition(),net.minecraft.world.phys.Vec3.atCenterOf(target.pos),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,c));if(!hit.getBlockPos().equals(target.pos)){done=true;return;}
 if(target.remaining>0){if(matches(target,f))target.remaining-=Печка.взятьСлитки(c,f,target.remaining);else target.remaining=0;}
 else if(empty(f)&&Печка.свободна(w,target.pos)){net.minecraft.world.item.ItemStack coal=net.minecraft.world.item.ItemStack.EMPTY;for(int i=0;i<c.bag().getContainerSize();i++){var s=c.bag().getItem(i);if(!s.isEmpty()&&fuel(s)){coal=Toss.take(c.bag(),new net.minecraft.world.item.ItemStack(s.getItem()),1);break;}}if(!coal.isEmpty()){int n=Печка.положитьРуду(c,f,8);if(n>0){f.setItem(1,coal);f.setChanged();target.remaining=n;}else{var rest=c.stow(coal);if(!rest.isEmpty())if (c.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) c.spawnAtLocation(dropWorld, rest);}}}
 done=true;}
 public boolean done(BoryaEntity c){return done;} public void end(BoryaEntity c){if(route>=0&&c.trip()==route)c.stop();long now=c.level().getGameTime();if(target!=null)target.retry=now+100;next=now+40;target=null;route=-1;}
}
