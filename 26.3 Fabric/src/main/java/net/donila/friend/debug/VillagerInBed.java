package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Comparator;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.phys.HitResult.Type;

public final class VillagerInBed {
   private static final double БОРЯ_БЛИЖЕ = 64.0;
   private static final double ПРИЦЕЛ = 6.0;

   private VillagerInBed() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(net.minecraft.commands.Commands.literal("borya").then(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal("villager").requires(кто -> кто.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)))
                  .executes(c -> положить((net.minecraft.commands.CommandSourceStack)c.getSource()))
            ))
         );
   }

   private static int положить(net.minecraft.commands.CommandSourceStack откуда) throws CommandSyntaxException {
      net.minecraft.server.level.ServerPlayer ты = откуда.getPlayerOrException();
      net.minecraft.server.level.ServerLevel мир = ты.level();
      net.minecraft.core.BlockPos кровать = подПрицелом(мир, ты);
      boolean смотришь = кровать != null;
      if (кровать == null) {
         BoryaEntity боря = мир.getEntitiesOfClass(BoryaEntity.class, ты.getBoundingBox().inflate(64.0), net.minecraft.world.entity.LivingEntity::isAlive)
            .stream()
            .min(Comparator.comparingDouble(ты::distanceToSqr))
            .orElse(null);
         if (боря == null) {
            откуда.sendFailure(net.minecraft.network.chat.Component.literal("Бори рядом нет (или посмотри на кровать)"));
            return 0;
         }

         кровать = боря.кровать().где();
         if (кровать == null) {
            откуда.sendFailure(net.minecraft.network.chat.Component.literal("У Бори нет своей кровати — назначь колесом «Это твоя кровать» или посмотри на кровать"));
            return 0;
         }
      }

      net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(кровать);
      if (s.getBlock() instanceof net.minecraft.world.level.block.BedBlock && !(Boolean)s.getValue(net.minecraft.world.level.block.BedBlock.OCCUPIED)) {
         net.minecraft.world.entity.npc.villager.Villager житель = (net.minecraft.world.entity.npc.villager.Villager)net.minecraft.world.entity.EntityTypes.VILLAGER.create(мир, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
         if (житель == null) {
            return 0;
         } else {
            житель.snapTo(кровать.getX() + 0.5, кровать.getY(), кровать.getZ() + 0.5, 0.0F, 0.0F);
            мир.addFreshEntity(житель);
            net.minecraft.core.BlockPos место = кровать;
            мир.getPoiManager().take(тип -> тип.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME), (тип, где) -> где.equals(место), место, 1);
            житель.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HOME, net.minecraft.core.GlobalPos.of(мир.dimension(), кровать));
            житель.startSleeping(кровать);
            McFriend.LOGGER.info("Боря: /borya villager — житель лёг в {} {}", смотришь ? "кровать под прицелом" : "кровать Бори", кровать.toShortString());
            откуда.sendSuccess(
               () -> net.minecraft.network.chat.Component.literal(смотришь ? "Житель лёг в эту кровать." : "Житель лёг в кровать Бори. Ночью Боря придёт и прогонит его."), false
            );
            return 1;
         }
      } else {
         откуда.sendFailure(net.minecraft.network.chat.Component.literal(смотришь ? "Эта кровать занята" : "Кровать Бори занята или её нет"));
         return 0;
      }
   }

   private static net.minecraft.core.BlockPos подПрицелом(net.minecraft.server.level.ServerLevel мир, net.minecraft.server.level.ServerPlayer ты) {
      if (ты.pick(6.0, 1.0F, false) instanceof net.minecraft.world.phys.BlockHitResult попал && попал.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
         net.minecraft.core.BlockPos где = попал.getBlockPos();
         net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(где);
         if (!(s.getBlock() instanceof net.minecraft.world.level.block.BedBlock)) {
            return null;
         } else {
            return s.getValue(net.minecraft.world.level.block.BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD ? где : где.relative((net.minecraft.core.Direction)s.getValue(net.minecraft.world.level.block.BedBlock.FACING));
         }
      } else {
         return null;
      }
   }
}
