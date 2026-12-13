package net.donila.friend.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;

public final class SkillsCommand {
   private SkillsCommand() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(class_2170.method_9247("borya").then(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("skills")
                           .requires(кто -> кто.method_75037().hasPermission(net.minecraft.class_12099.field_63210)))
                        .then(
                           ((LiteralArgumentBuilder)class_2170.method_9247("level").executes(c -> уровни((class_2168)c.getSource(), 1)))
                              .then(
                                 class_2170.method_9244("amount", IntegerArgumentType.integer(1, 100))
                                    .executes(c -> уровни((class_2168)c.getSource(), IntegerArgumentType.getInteger(c, "amount")))
                              )
                        ))
                     .then(class_2170.method_9247("reset").executes(c -> {
                        FightProgress.сброс();
                        return сказать((class_2168)c.getSource());
                     })))
                  .then(
                     ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("mine")
                              .then(
                                 ((LiteralArgumentBuilder)class_2170.method_9247("level").executes(c -> уровниШахты((class_2168)c.getSource(), 1)))
                                    .then(
                                       class_2170.method_9244("amount", IntegerArgumentType.integer(1, 100))
                                          .executes(c -> уровниШахты((class_2168)c.getSource(), IntegerArgumentType.getInteger(c, "amount")))
                                    )
                              ))
                           .then(class_2170.method_9247("xp").then(class_2170.method_9244("amount", IntegerArgumentType.integer(1, 100000)).executes(c -> {
                              MineProgress.добавитьОпыт(IntegerArgumentType.getInteger(c, "amount"));
                              return сказатьШахта((class_2168)c.getSource());
                           }))))
                        .then(class_2170.method_9247("reset").executes(c -> {
                           MineProgress.сброс();
                           return сказатьШахта((class_2168)c.getSource());
                        }))
                  )
            ))
         );
   }

   private static int уровни(class_2168 откуда, int сколько) {
      for (int i = 0; i < сколько; i++) {
         FightProgress.плюсУровень();
      }

      return сказать(откуда);
   }

   private static int сказать(class_2168 откуда) {
      откуда.method_9226(() -> class_2561.method_43470("Бой: уровень " + FightProgress.уровень() + ", очков " + FightProgress.очки()), false);
      return 1;
   }

   private static int уровниШахты(class_2168 откуда, int сколько) {
      for (int i = 0; i < сколько; i++) {
         MineProgress.плюсУровень();
      }

      return сказатьШахта(откуда);
   }

   private static int сказатьШахта(class_2168 откуда) {
      откуда.method_9226(
         () -> class_2561.method_43470(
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
