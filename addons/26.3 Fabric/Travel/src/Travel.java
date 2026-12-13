package mcfriend.addons.travel;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
public final class Travel implements ModInitializer {
   @Override public void onInitialize() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
         dispatcher.register(net.minecraft.commands.Commands.literal("borya")
            .then(net.minecraft.commands.Commands.literal("camp").executes(c -> camp(c.getSource().getPlayerOrException())))
            .then(net.minecraft.commands.Commands.literal("carry").executes(c -> carry(c.getSource().getPlayerOrException())))));
   }

   private static BoryaEntity ready(net.minecraft.server.level.ServerPlayer player) {
      var cat = Wheel.ближний(player);
      return cat != null && cat.isCompanionOwner(player) && !player.isSpectator() && cat.distanceToSqr(player) <= 16
         && player.hasLineOfSight(cat) && !cat.isSleeping() && !cat.вОбмороке() && !cat.погиб() && !cat.дерётсяСейчас()
         && cat.isAlive() ? cat : null;
   }

   private static int camp(net.minecraft.server.level.ServerPlayer player) {
      var cat = ready(player);
      if (cat == null || cat.getVehicle() != null) return say(player, "Подойди к своему Боре на суше.");
      var world = player.level();
      if (!(player.pick(4.0, 1F, false) instanceof net.minecraft.world.phys.BlockHitResult hit)
         || hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || hit.getDirection() != net.minecraft.core.Direction.UP) {
         return say(player, "Посмотри сверху на ровный блок, где поставить костёр.");
      }
      var pos = hit.getBlockPos().above();
      if (!world.isLoaded(pos) || !world.mayInteract(player, pos) || !world.getBlockState(pos).isAir()
         || !world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(pos), entity -> true).isEmpty()) {
         return say(player, "Здесь нет свободного места для костра.");
      }
      var fire = supply(cat, "fire");
      var chest = supply(cat, "chest");
      var bed = supply(cat, "bed");
      if (fire == null || chest == null || bed == null) return say(player, "Дай Боре костёр, обычный сундук и кровать.");

      for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         var foot = pos.relative(direction);
         var head = foot.relative(direction);
         var box = pos.relative(direction.getOpposite());
         if (!open(world, player, foot) || !open(world, player, head) || !open(world, player, box)) continue;
         var bedState = bed.block.defaultBlockState().setValue(net.minecraft.world.level.block.BedBlock.FACING, direction);
         var headState = bedState.setValue(net.minecraft.world.level.block.BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD);
         var fireState = fire.block.defaultBlockState();
         var chestState = chest.block.defaultBlockState();
         if (!fireState.canSurvive(world, pos) || !chestState.canSurvive(world, box)) continue;
         var positions = java.util.List.of(box, foot, head, pos);
         var states = java.util.List.of(chestState, bedState, headState, fireState);
         var before = positions.stream().map(world::getBlockState).toList();
         int placed = 0;
         while (placed < positions.size() && world.setBlock(positions.get(placed), states.get(placed), 2)) placed++;
         if (placed != positions.size()) {
            while (placed > 0) { placed--; world.setBlock(positions.get(placed), before.get(placed), 2); }
            continue;
         }
         for (int i = 0; i < positions.size(); i++) world.updateNeighborsAt(positions.get(i), states.get(i).getBlock(), null);
         fire.stack.shrink(1);
         chest.stack.shrink(1);
         bed.stack.shrink(1);
         cat.bag().setChanged();
         cat.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         cat.bubble().сказать("Лагерь готов. Отдыхаем, а потом домой.");
         return 1;
      }
      return say(player, "Нужно четыре свободных места рядом. Проверь пол и права на строительство.");
   }

   private record Supply(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.block.Block block) {}

   private static Supply supply(BoryaEntity cat, String role) {
      for (int slot = 0; slot < cat.bag().getContainerSize(); slot++) {
         var stack = cat.bag().getItem(slot);
         if (stack.isEmpty() || !(stack.getItem() instanceof net.minecraft.world.item.BlockItem item)) continue;
         var block = item.getBlock();
         String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString();
         boolean matches = switch (role) {
            case "fire" -> id.equals("minecraft:campfire") || id.equals("minecraft:soul_campfire");
            case "bed" -> block instanceof net.minecraft.world.level.block.BedBlock;
            case "chest" -> id.equals("minecraft:chest");
            default -> false;
         };
         if (matches) return new Supply(stack, block);
      }
      return null;
   }

   private static boolean open(net.minecraft.server.level.ServerLevel world, net.minecraft.server.level.ServerPlayer player, net.minecraft.core.BlockPos pos) {
      var floor = pos.below();
      return world.isLoaded(pos) && world.mayInteract(player, pos) && world.getBlockState(pos).isAir()
         && world.getBlockState(floor).isCollisionShapeFullBlock(world, floor)
         && world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(pos), entity -> true).isEmpty();
   }

   private static int carry(net.minecraft.server.level.ServerPlayer player) {
      var cat = ready(player);
      if (cat == null) return say(player, "Подойди к своему Боре.");
      if (cat.getVehicle() == player) {
         cat.stopRiding();
         cat.bubble().сказать("Фух, снова на своих лапах.");
         return 1;
      }
      if (cat.getVehicle() != null || player.getVehicle() != null || cat.distanceToSqr(player) > 6
         || !player.onGround() || cat.relationship() < 5) return say(player, "Нужны доверие 5 и свободное место на суше.");
      cat.stop();
      if (!cat.startRiding(player, true, true)) return 0;
      cat.bubble().сказать("Эй, предупреждать надо! Ладно, отсюда видно дальше.");
      return 1;
   }

   private static int say(net.minecraft.server.level.ServerPlayer player, String text) {
      player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(text));
      return 0;
   }
}
