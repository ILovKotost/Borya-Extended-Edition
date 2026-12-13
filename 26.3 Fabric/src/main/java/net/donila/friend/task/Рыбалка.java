package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
public final class Рыбалка implements Task {
   private static final int CAST_RANGE = 12;
   private static final int CAST_RANGE_SQUARED = CAST_RANGE * CAST_RANGE;
   private static final java.util.Map<BoryaEntity, Long> ЗАКАЗЫ = new java.util.WeakHashMap<>();
   private net.minecraft.core.BlockPos вода;
   private net.minecraft.world.phys.Vec3 взгляд;
   private net.minecraft.world.item.ItemStack удочка;
   private int место = -1;
   private long поклёвка;
   private long заброс;
   private boolean готово;
   private long nextScan;
   private net.donila.friend.entity.BoryaBobber bobber;
   private net.minecraft.world.phys.Vec3 castStart;
   private net.minecraft.world.phys.Vec3 castEnd;
   private void removeBobber(){if(bobber!=null){bobber.discard();bobber=null;}}
   private boolean spawnBobber(BoryaEntity cat,net.minecraft.server.level.ServerLevel world){removeBobber();castStart=rodTipToward(cat,castEnd);bobber=new net.donila.friend.entity.BoryaBobber(net.donila.friend.entity.ModEntities.BOBBER,world);bobber.attach(cat,castStart);if(!world.addFreshEntity(bobber)){removeBobber();return false;}return true;}

   public static net.minecraft.world.phys.Vec3 rodTip(BoryaEntity cat, float tickDelta) {
      var pose = cat.getPosition(tickDelta);
      return rodTip(pose,cat.getBbHeight(),Math.toRadians(net.minecraft.util.Mth.rotLerp(tickDelta,cat.yBodyRotO,cat.yBodyRot)));
   }

   private static net.minecraft.world.phys.Vec3 rodTipToward(BoryaEntity cat, net.minecraft.world.phys.Vec3 to) {
      var from=cat.position();
      return rodTip(from,cat.getBbHeight(),Math.atan2(from.x-to.x,to.z-from.z));
   }

   private static net.minecraft.world.phys.Vec3 rodTip(net.minecraft.world.phys.Vec3 pose,float height,double yaw) {
      return pose.add(Math.cos(yaw)*.34-Math.sin(yaw)*.72,
         height*.78, Math.sin(yaw)*.34+Math.cos(yaw)*.72);
   }

   static net.minecraft.world.phys.Vec3 castPosition(net.minecraft.world.phys.Vec3 start, net.minecraft.world.phys.Vec3 end, double fraction) {
      return start.lerp(end,fraction).add(0,Math.sin(fraction*Math.PI)*.48,0);
   }

   private static net.minecraft.world.phys.Vec3 surface(net.minecraft.server.level.ServerLevel world,net.minecraft.core.BlockPos pos) {
      return net.minecraft.world.phys.Vec3.atBottomCenterOf(pos).add(0,world.getFluidState(pos).getHeight(world,pos),0);
   }

   private static boolean clearLine(BoryaEntity cat,net.minecraft.server.level.ServerLevel world,net.minecraft.world.phys.Vec3 from,net.minecraft.world.phys.Vec3 to) {
      return world.clip(new net.minecraft.world.level.ClipContext(from,to,net.minecraft.world.level.ClipContext.Block.COLLIDER,
         net.minecraft.world.level.ClipContext.Fluid.NONE,cat)).getType()==net.minecraft.world.phys.HitResult.Type.MISS;
   }

   private static boolean clearCast(BoryaEntity cat,net.minecraft.server.level.ServerLevel world,net.minecraft.core.BlockPos water) {
      var end=surface(world,water);
      var start=rodTipToward(cat,end);
      var mid=castPosition(start,end,.5);
      return clearLine(cat,world,start,mid)&&clearLine(cat,world,mid,end);
   }

   private static boolean рыба(net.minecraft.world.item.ItemStack stack) {
      var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
      return id != null && java.util.Set.of("cod", "salmon", "tropical_fish", "pufferfish").contains(id.toString().replace("minecraft:", ""));
   }

   public static boolean естьРыба(BoryaEntity cat) {
      for (int i = 0; i < cat.bag().getContainerSize(); i++) if (рыба(cat.bag().getItem(i))) return true;
      return false;
   }

   public static boolean отдатьРыбу(BoryaEntity cat, net.minecraft.server.level.ServerPlayer owner) {
      int total = 0;
      for (int i = 0; i < cat.bag().getContainerSize(); i++) {
         var stack = cat.bag().getItem(i);
         if (!рыба(stack)) continue;
         var copy = stack.copy();
         owner.getInventory().add(copy);
         int moved = stack.getCount() - copy.getCount();
         if (moved > 0) cat.bag().removeItem(i, moved);
         total += moved;
      }
      owner.sendOverlayMessage(net.minecraft.network.chat.Component.literal(total > 0 ? "Боря отдал рыбу: " + total : "Освободи место в инвентаре."));
      return total > 0;
   }

   public static int местоУдочки(BoryaEntity боря) {
      for (int i = 0; i < боря.bag().getContainerSize(); i++) {
         if (боря.bag().getItem(i).is(net.minecraft.world.item.Items.FISHING_ROD)) return i;
      }
      return -1;
   }

   public static void заказать(BoryaEntity боря, boolean да) {
      if (да) ЗАКАЗЫ.put(боря, боря.level().getGameTime() + 200L);
      else ЗАКАЗЫ.remove(боря);
   }

   public static boolean заказана(BoryaEntity боря) {
      Long deadline=ЗАКАЗЫ.get(боря);
      if(deadline==null)return false;
      if(!(боря.tasks().current() instanceof Рыбалка)&&боря.level().getGameTime()>=deadline){ЗАКАЗЫ.remove(боря);return false;}
      return true;
   }

   public static net.minecraft.core.BlockPos водаРядом(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир) || !боря.onGround()
          || боря.getVehicle() != null || Terrain.wet(мир, боря.blockPosition())) return null;
      net.minecraft.core.BlockPos тут = боря.blockPosition();
      net.minecraft.core.BlockPos дальняя = null, запасная = null;
      double дальше = -1.0, ближе = 37.0;
      for (int x = -CAST_RANGE; x <= CAST_RANGE; x++) {
         for (int z = -CAST_RANGE; z <= CAST_RANGE; z++) {
            if (x == 0 && z == 0) continue;
            for (int y = -2; y <= 0; y++) {
               net.minecraft.core.BlockPos где = тут.offset(x, y, z);
               double даль = где.distToCenterSqr(боря.position());
               if (!мир.isLoaded(где) || !пригодна(мир, где) || !clearCast(боря, мир, где)) continue;
               if (даль >= 36.0 && даль <= CAST_RANGE_SQUARED && даль > дальше) {
                  дальняя = где;
                  дальше = даль;
               }
               if (даль < ближе) { запасная = где; ближе = даль; }
            }
         }
      }
      return дальняя != null ? дальняя : запасная;
   }

   private static boolean пригодна(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      return мир.getBlockState(где).is(net.minecraft.world.level.block.Blocks.WATER) && !Terrain.flowing(мир, где)
         && мир.getBlockState(где.above()).isAir();
   }

   public String name() { return "рыбачит"; }
   public int rank() { return 12; }

   public boolean claims(BoryaEntity боря) {
      if (!заказана(боря) || боря.свояШахта().вПоходе() || боря.isSleeping() || боря.вОбмороке() || net.donila.friend.meter.Tiredness.устал(боря) || местоУдочки(боря)<0 && !боря.getOffhandItem().is(net.minecraft.world.item.Items.FISHING_ROD)) return false;
      long now=боря.level().getGameTime();if(now<nextScan)return false;nextScan=now+5;
      вода = водаРядом(боря);
      return вода != null;
   }

   public void begin(BoryaEntity боря) {
      готово = false;
      боря.stop();
      var held = боря.getOffhandItem();
      место = -1;
      if (held.is(net.minecraft.world.item.Items.FISHING_ROD)) {
         удочка = held;
      } else {
         место = местоУдочки(боря);
         if (место < 0) { готово = true; return; }
         удочка = боря.bag().removeItemNoUpdate(место);
         if (!held.isEmpty()) {
            var remainder = боря.stow(held);
            if (!remainder.isEmpty()) {
               боря.bag().setItem(место,удочка);
               удочка = null;
               готово = true;
               боря.bubble().сказать("Освободи место в мешке для вещи из левой лапы.");
               return;
            }
         }
         боря.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, удочка);
      }
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel level)) { готово = true; return; }
      // The visual copy is tracked separately from the real inventory stack. It carries
      // custom model data only while the bobber is active, selecting the vanilla cast texture.
      var castVisual = удочка.copyWithCount(1);
      castVisual.set(net.minecraft.core.component.DataComponents.ITEM_MODEL, net.donila.friend.McFriend.id("cast_fishing_rod"));
      боря.displayedGift(castVisual);
      castEnd = surface(level,вода);
      взгляд = castEnd;
      боря.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,castEnd);
      боря.setYBodyRot(боря.getYRot());
      боря.setYHeadRot(боря.getYRot());
      заброс = боря.level().getGameTime();
      if(!(боря.level() instanceof net.minecraft.server.level.ServerLevel world)||!spawnBobber(боря,world)){готово=true;return;}
      поклёвка = заброс + waitTicks(боря);
      боря.swing(net.minecraft.world.InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
      боря.playSound(net.minecraft.sounds.SoundEvents.FISHING_BOBBER_THROW, 0.6F, 1.0F);
      боря.bubble().сказать("Забрасываю. Посмотрим, что клюнет.", "спокойно", this);
   }

   public void tick(BoryaEntity боря) {
      if (!(боря.level() instanceof net.minecraft.server.level.ServerLevel мир) || !заказана(боря)
          || боря.getOffhandItem() != удочка || !мир.isLoaded(вода)
          || !пригодна(мир, вода) || вода.distToCenterSqr(боря.position()) > CAST_RANGE_SQUARED || net.donila.friend.meter.Tiredness.безСил(боря)
          || ((мир.getGameTime()%10==0 || мир.getGameTime()>=поклёвка+12) && !clearCast(боря,мир,вода))) {
         готово = true;
         return;
      }
      Gaze.глазами(боря, взгляд);
      long сейчас = мир.getGameTime();
      long elapsed = сейчас - заброс;
      if(elapsed<0)return;
      if(bobber==null){
         if(!spawnBobber(боря,мир)){готово=true;return;}
         боря.swing(net.minecraft.world.InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         боря.playSound(net.minecraft.sounds.SoundEvents.FISHING_BOBBER_THROW,0.5F,1.0F);
      }
      if(bobber.isRemoved()){готово=true;return;}
      if (elapsed < 12) {
         double fraction = (elapsed + 1) / 12.0;
         bobber.updateFloat(castPosition(castStart,castEnd,fraction));
      } else {
         double dip=сейчас>=поклёвка?-.14:Math.sin(elapsed*.24)*.025;
         bobber.updateFloat(castEnd.add(0,.015+dip,0));
      }
      if (сейчас == поклёвка) {
         мир.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, false, false, взгляд.x, взгляд.y + 0.35, взгляд.z, 10, 0.2, 0.1, 0.2, 0.03);
         боря.playSound(net.minecraft.sounds.SoundEvents.FISHING_BOBBER_SPLASH, 0.6F, 1.0F);
      }
      if (сейчас < поклёвка + 12) return;
      var контекст = new net.minecraft.world.level.storage.loot.LootParams.Builder(мир)
         .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, взгляд)
         .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, удочка)
         .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, боря)
         .withLuck(Math.max(0,net.minecraft.world.item.enchantment.EnchantmentHelper.getFishingLuckBonus(мир,удочка,боря)))
         .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.FISHING);
      var улов = мир.getServer().reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING).getRandomItems(контекст);
      boolean full=false;
      for (net.minecraft.world.item.ItemStack вещь : улов) {
         net.minecraft.world.item.ItemStack остаток = stowCatch(боря,вещь);
         if (!остаток.isEmpty()){net.minecraft.world.level.block.Block.popResource(мир, боря.blockPosition(), остаток);full=true;}
      }
      if(!улов.isEmpty())net.donila.friend.skills.BoryaProgress.опыт(мир, 120);
      удочка.hurtAndBreak(1, боря, net.minecraft.world.entity.EquipmentSlot.OFFHAND);
      боря.swing(net.minecraft.world.InteractionHand.OFF_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
      боря.playSound(net.minecraft.sounds.SoundEvents.FISHING_BOBBER_RETRIEVE, 0.6F, 1.0F);
      if (full){готово=true;боря.bubble().сказать("Сумка полная. Улов рядом, пора разгрузиться.");}
      else if (удочка.isEmpty()){готово=true;боря.bubble().сказать("Удочка сломалась. Нужна новая.");}
      else {
         removeBobber();
         заброс = сейчас + 12;
         поклёвка = заброс + waitTicks(боря);
      }
   }

   private int waitTicks(BoryaEntity cat){
      int base=100+cat.getRandom().nextInt(140);
      if(!(cat.level() instanceof net.minecraft.server.level.ServerLevel world))return base;
      int lure=Math.max(0,(int)(net.minecraft.world.item.enchantment.EnchantmentHelper.getFishingTimeReduction(world,удочка,cat)*20));
      int delay = fishingDelay(base, lure, world.isRaining() && world.canSeeSky(вода.above()));
      return net.donila.friend.skills.OpenSkills.открыт("borya", "рыболов") ? Math.max(30, delay * 3 / 4) : delay;
   }
   static int fishingDelay(int base,int lure,boolean rain){return Math.max(40,(int)((base-(long)Math.max(0,lure))*(rain?.8:1)));}
   /** Keep the original rod slot free for returning the tool after the task. */
   private net.minecraft.world.item.ItemStack stowCatch(BoryaEntity cat,net.minecraft.world.item.ItemStack stack){
      var bag=cat.bag();int left=stack.getCount();
      for(int i=0;i<bag.getContainerSize()&&left>0;i++){if(i==место)continue;var there=bag.getItem(i);if(!there.isEmpty()&&net.minecraft.world.item.ItemStack.isSameItemSameComponents(there,stack)){int put=Math.min(left,Math.max(0,Math.min(there.getMaxStackSize(),bag.getMaxStackSize())-there.getCount()));if(put>0){there.grow(put);bag.setItem(i,there);left-=put;}}}
      for(int i=0;i<bag.getContainerSize()&&left>0;i++){if(i==место||!bag.getItem(i).isEmpty()||!bag.canPlaceItem(i,stack))continue;int put=Math.min(left,Math.min(stack.getMaxStackSize(),bag.getMaxStackSize()));if(put>0){bag.setItem(i,stack.copyWithCount(put));left-=put;}}
      bag.setChanged();return left==0?net.minecraft.world.item.ItemStack.EMPTY:stack.copyWithCount(left);
   }

   public boolean done(BoryaEntity боря) { return готово || !заказана(боря); }

   public void end(BoryaEntity боря) {
      removeBobber();
      боря.displayedGift(net.minecraft.world.item.ItemStack.EMPTY);
      заказать(боря, false);
      Gaze.отпустить(боря, взгляд);
      if (место >= 0 && удочка != null && боря.getOffhandItem() == удочка) {
         боря.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
         if (место >= 0 && боря.bag().getItem(место).isEmpty()) {
            боря.bag().setItem(место, удочка);
         } else {
            var остаток = боря.stow(удочка);
            if (!остаток.isEmpty()) net.minecraft.world.level.block.Block.popResource(боря.level(), боря.blockPosition(), остаток);
         }
      }
      место = -1;
      удочка = null;
      вода = null;
      взгляд = null;
   }
}
