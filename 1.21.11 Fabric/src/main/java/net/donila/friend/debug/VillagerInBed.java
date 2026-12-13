package net.donila.friend.debug;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Comparator;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1646;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3965;
import net.minecraft.class_4140;
import net.minecraft.class_4208;
import net.minecraft.class_7477;
import net.minecraft.class_239.class_240;

public final class VillagerInBed {
   private static final double БОРЯ_БЛИЖЕ = 64.0;
   private static final double ПРИЦЕЛ = 6.0;

   private VillagerInBed() {
   }

   public static void register() {
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(class_2170.method_9247("borya").then(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("villager").requires(кто -> кто.method_75037().hasPermission(net.minecraft.class_12099.field_63210)))
                  .executes(c -> положить((class_2168)c.getSource()))
            ))
         );
   }

   private static int положить(class_2168 откуда) throws CommandSyntaxException {
      class_3222 ты = откуда.method_9207();
      class_3218 мир = ты.method_51469();
      class_2338 кровать = подПрицелом(мир, ты);
      boolean смотришь = кровать != null;
      if (кровать == null) {
         BoryaEntity боря = мир.method_8390(BoryaEntity.class, ты.method_5829().method_1014(64.0), class_1309::method_5805)
            .stream()
            .min(Comparator.comparingDouble(ты::method_5858))
            .orElse(null);
         if (боря == null) {
            откуда.method_9213(class_2561.method_43470("Бори рядом нет (или посмотри на кровать)"));
            return 0;
         }

         кровать = боря.кровать().где();
         if (кровать == null) {
            откуда.method_9213(class_2561.method_43470("У Бори нет своей кровати — назначь колесом «Это твоя кровать» или посмотри на кровать"));
            return 0;
         }
      }

      class_2680 s = мир.method_8320(кровать);
      if (s.method_26204() instanceof class_2244 && !(Boolean)s.method_11654(class_2244.field_9968)) {
         class_1646 житель = (class_1646)class_1299.field_6077.method_5883(мир, net.minecraft.class_3730.field_16462);
         if (житель == null) {
            return 0;
         } else {
            житель.method_5808(кровать.method_10263() + 0.5, кровать.method_10264(), кровать.method_10260() + 0.5, 0.0F, 0.0F);
            мир.method_8649(житель);
            class_2338 место = кровать;
            мир.method_19494().method_19126(тип -> тип.method_40225(class_7477.field_39291), (тип, где) -> где.equals(место), место, 1);
            житель.method_18868().method_18878(class_4140.field_18438, class_4208.method_19443(мир.method_27983(), кровать));
            житель.method_18403(кровать);
            McFriend.LOGGER.info("Боря: /borya villager — житель лёг в {} {}", смотришь ? "кровать под прицелом" : "кровать Бори", кровать.method_23854());
            откуда.method_9226(
               () -> class_2561.method_43470(смотришь ? "Житель лёг в эту кровать." : "Житель лёг в кровать Бори. Ночью Боря придёт и прогонит его."), false
            );
            return 1;
         }
      } else {
         откуда.method_9213(class_2561.method_43470(смотришь ? "Эта кровать занята" : "Кровать Бори занята или её нет"));
         return 0;
      }
   }

   private static class_2338 подПрицелом(class_3218 мир, class_3222 ты) {
      if (ты.method_5745(6.0, 1.0F, false) instanceof class_3965 попал && попал.method_17783() == class_240.field_1332) {
         class_2338 где = попал.method_17777();
         class_2680 s = мир.method_8320(где);
         if (!(s.method_26204() instanceof class_2244)) {
            return null;
         } else {
            return s.method_11654(class_2244.field_9967) == class_2742.field_12560 ? где : где.method_10093((class_2350)s.method_11654(class_2244.field_11177));
         }
      } else {
         return null;
      }
   }
}
