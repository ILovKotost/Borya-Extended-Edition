package net.donila.friend.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class SkillsCommand {
   private SkillsCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(net.minecraft.commands.Commands.literal("borya").then(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal("skills")
                           .requires(кто -> кто.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)))
                        .then(
                           ((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal("level").executes(c -> уровни((net.minecraft.commands.CommandSourceStack)c.getSource(), 1)))
                              .then(
                                 net.minecraft.commands.Commands.argument("amount", IntegerArgumentType.integer(1, 100))
                                    .executes(c -> уровни((net.minecraft.commands.CommandSourceStack)c.getSource(), IntegerArgumentType.getInteger(c, "amount")))
                              )
                        ))
                     .then(net.minecraft.commands.Commands.literal("reset").executes(c -> {
                        FightProgress.сброс();
                        return сказать((net.minecraft.commands.CommandSourceStack)c.getSource());
                     })))
                  .then(
                     ((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal("mine")
                              .then(
                                 ((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal("level").executes(c -> уровниШахты((net.minecraft.commands.CommandSourceStack)c.getSource(), 1)))
                                    .then(
                                       net.minecraft.commands.Commands.argument("amount", IntegerArgumentType.integer(1, 100))
                                          .executes(c -> уровниШахты((net.minecraft.commands.CommandSourceStack)c.getSource(), IntegerArgumentType.getInteger(c, "amount")))
                                    )
                              ))
                           .then(net.minecraft.commands.Commands.literal("xp").then(net.minecraft.commands.Commands.argument("amount", IntegerArgumentType.integer(1, 100000)).executes(c -> {
                              MineProgress.добавитьОпыт(IntegerArgumentType.getInteger(c, "amount"));
                              return сказатьШахта((net.minecraft.commands.CommandSourceStack)c.getSource());
                           }))))
                        .then(net.minecraft.commands.Commands.literal("reset").executes(c -> {
                           MineProgress.сброс();
                           return сказатьШахта((net.minecraft.commands.CommandSourceStack)c.getSource());
                        }))
                  )
            ))
         );
   }

   private static int уровни(net.minecraft.commands.CommandSourceStack откуда, int сколько) {
      for (int i = 0; i < сколько; i++) {
         FightProgress.плюсУровень();
      }

      return сказать(откуда);
   }

   private static int сказать(net.minecraft.commands.CommandSourceStack откуда) {
      откуда.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Бой: уровень " + FightProgress.уровень() + ", очков " + FightProgress.очки()), false);
      return 1;
   }

   private static int уровниШахты(net.minecraft.commands.CommandSourceStack откуда, int сколько) {
      for (int i = 0; i < сколько; i++) {
         MineProgress.плюсУровень();
      }

      return сказатьШахта(откуда);
   }

   private static int сказатьШахта(net.minecraft.commands.CommandSourceStack откуда) {
      откуда.sendSuccess(
         () -> net.minecraft.network.chat.Component.literal(
            "Шахта: уровень "
               + MineProgress.уровень()
               + ", очков "
               + MineProgress.очки()
               + ", опыт "
               + MineProgress.опыт()
               + " из "
               + MineProgress.нужноОпыта()
         ),
         false
      );
      return 1;
   }
}
