package net.donila.friend.move;
import java.util.*;
/** Wooden/tagged trapdoors are opened on the main thread, never destroyed by route mining. */
public final class Hatches {
 private Hatches(){}
 public static boolean hatch(net.minecraft.world.level.block.state.BlockState s){return s.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock || s.is(net.minecraft.tags.BlockTags.TRAPDOORS);}
 public static boolean shut(net.minecraft.world.level.block.state.BlockState s){return hatch(s)&&s.hasProperty(net.minecraft.world.level.block.TrapDoorBlock.OPEN)&&!s.getValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN);}
 public static boolean manual(net.minecraft.world.level.block.state.BlockState s){return shut(s)&&s.is(net.minecraft.tags.BlockTags.WOODEN_TRAPDOORS)&&s.getFluidState().isEmpty();}
 /** Only consider an actual ladder under the hatch. Do not treat other floor blocks as holes. */
 public static boolean shaft(net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos p){var s=level.getBlockState(p);if(!hatch(s))return false;var lower=level.getBlockState(p.below());
  return s.hasProperty(net.minecraft.world.level.block.TrapDoorBlock.OPEN)&&(manual(s)||s.getValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN))&&s.getFluidState().isEmpty()&&Terrain.climbSafe(level,p.below())&&s.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)&&lower.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)&&s.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)==lower.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);}
 public static net.minecraft.world.level.BlockGetter opened(net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos p){return new Carved(level,Set.of(p));}
 public static List<net.minecraft.core.BlockPos> between(net.minecraft.world.level.BlockGetter level,Move m){
  if(m.kind()!=Move.Kind.LADDER)return List.of();
  var cells=new LinkedHashSet<net.minecraft.core.BlockPos>();
  for(var p:List.of(m.from(),m.to(),m.from().above(),m.to().above()))if(shaft(level,p))cells.add(p);
  return List.copyOf(cells);
 }
 public static net.minecraft.world.level.BlockGetter view(net.minecraft.world.level.BlockGetter level,Move m){for(var p:between(level,m))level=opened(level,p);return level;}
 public static void routes(net.minecraft.world.level.BlockGetter level,net.minecraft.core.BlockPos at,Moves.Body body,List<Move> out){
  // descend from the rim or from the closed hatch itself onto the first ladder rung
  for(var p:List.of(at,at.relative(net.minecraft.core.Direction.EAST),at.relative(net.minecraft.core.Direction.WEST),at.relative(net.minecraft.core.Direction.SOUTH),at.relative(net.minecraft.core.Direction.NORTH),at.below())){
   if(!shaft(level,p))continue;
   var lower=p.below(); var v=opened(level,p);
   if(Terrain.fits(v,lower,body.height())&&Terrain.fits(v,p,body.height())&&Math.abs(at.getY()-p.getY())<=1)
    out.add(new Move(at,lower,18,Move.Kind.LADDER));
  }
  // ascend from ladder to the platform next to the hatch
  var p=at.above();if(!shaft(level,p))return;
  var v=opened(level,p);
  if(!Terrain.fits(v,p,body.height()))return;
  for(var side:net.minecraft.core.Direction.Plane.HORIZONTAL){
   var to=p.relative(side);
   if(Terrain.standable(v,to,body.height())&&Terrain.footHeight(v,to)<=p.getY()+.05)out.add(new Move(at,to,19,Move.Kind.LADDER));
  }
 }
 public static boolean open(net.donila.friend.entity.WalkerEntity who,net.minecraft.core.BlockPos p){
  var world=who.level();var s=world.getBlockState(p);if(!world.hasChunkAt(p)||!world.isLoaded(p)||!shaft(world,p)||who.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(p))>9)return false;
  if(!shut(s))return true;
  if (!(world instanceof net.minecraft.server.level.ServerLevel live) || !live.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)) return false;
  if(who instanceof net.donila.friend.entity.BoryaEntity cat&&cat.companionOwner()!=null&&world instanceof net.minecraft.server.level.ServerLevel server){
   if(!(server.getPlayerByUUID(cat.companionOwner()) instanceof net.minecraft.server.level.ServerPlayer owner)||!server.mayInteract(owner,p))return false;
  }
  boolean changed=world.setBlock(p,s.setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN,true),3);
  if(changed){who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);world.playSound(null,p,net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN,net.minecraft.sounds.SoundSource.BLOCKS,.8f,1f);}
  return changed;
 }
}
