package net.donila.friend.okno;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.task.Task;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Получил;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_747;
import net.minecraft.server.MinecraftServer;

public final class ОкноБориСервер {
   static final int ЧАСТО = 10;
   static final int МИР = 5;

   private ОкноБориСервер() {
   }

   public static void register() {
      ОкноБори.ТИП.getClass();
      PayloadTypeRegistry.playC2S().register(ОкноБориОткрыть.TYPE, ОкноБориОткрыть.CODEC);
      PayloadTypeRegistry.playS2C().register(ОкноБориСостояние.TYPE, ОкноБориСостояние.CODEC);
      PayloadTypeRegistry.playS2C().register(ОкноБориФигура.TYPE, ОкноБориФигура.CODEC);
      PayloadTypeRegistry.playS2C().register(ОкноБориМир.TYPE, ОкноБориМир.CODEC);
      PayloadTypeRegistry.playS2C().register(ОкноБориСущества.TYPE, ОкноБориСущества.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(ОкноБориОткрыть.TYPE, (просьба, context) -> context.server().execute(() -> открыть(context.player())));
      ServerTickEvents.END_SERVER_TICK.register(ОкноБориСервер::тик);
   }

   public static BoryaEntity чей(class_3222 игрок) {
      BoryaEntity тут = игрок.method_51469()
         .method_18198(ModEntities.BORYA, б -> б.method_5805() && б.allowsCompanionUse(игрок))
         .stream()
         .min(Comparator.<BoryaEntity>comparingInt(б -> б.companionOwner() == null ? 1 : 0)
            .thenComparingDouble(игрок::method_5858))
         .orElse(null);
      if (тут == null && !ДругойМир.верхний(игрок.method_51469())) {
         for (class_3218 мир : игрок.method_51469().method_8503().method_3738()) {
            if (тут == null && ДругойМир.верхний(мир)) {
               тут = (BoryaEntity)мир.method_18198(ModEntities.BORYA, б -> б.method_5805() && б.allowsCompanionUse(игрок)).stream().findFirst().orElse(null);
            }
         }
      }

      return тут;
   }

   static void открыть(class_3222 игрок) {
      BoryaEntity боря = чей(игрок);
      if (боря == null) {
         игрок.method_7353(class_2561.method_43470("Бори в этом мире нет"), true);
      } else {
         игрок.method_17355(new class_747((id, твой, кто) -> new ОкноБори(id, твой, боря), class_2561.method_43470("Боря")));
         ServerPlayNetworking.send(игрок, ОкноБориСостояние.из(боря));
         ServerPlayNetworking.send(игрок, ОкноБориФигура.из(боря));
         ServerPlayNetworking.send(игрок, ОкноБориСущества.из(боря));
         if (игрок.field_7512 instanceof ОкноБори окно) {
            послатьМир(игрок, окно);
         }
      }
   }

   static void послатьМир(class_3222 игрок, ОкноБори окно) {
      ОкноБориМир мир = окно.чей() == null ? null : МирВокругБори.что(окно.мир, окно.чей());
      if (мир != null) {
         ServerPlayNetworking.send(игрок, мир);
      }
   }

   static Set<Integer> вРуках(BoryaEntity боря) {
      Set<Integer> заняты = new HashSet<>();
      int правая = МешокБори.своя(боря.method_6047());
      if (правая >= 0 && правая != 35) {
         заняты.add(правая);
      }

      Task дело = боря.tasks().current();
      if (боря.method_6079().method_31574(class_1802.field_8255) && !(дело instanceof Получил) && !(дело instanceof Вернуть)) {
         заняты.add(34);
      }

      return заняты;
   }

   static void тик(MinecraftServer сервер) {
      for (class_3222 игрок : сервер.method_3760().method_14571()) {
         if (игрок.field_7512 instanceof ОкноБори окно && окно.чей() != null) {
            ServerPlayNetworking.send(игрок, ОкноБориФигура.из(окно.чей()));
            ServerPlayNetworking.send(игрок, ОкноБориСущества.из(окно.чей()));
         }
      }

      if (сервер.method_3780() % 5 == 0) {
         for (class_3222 игрокx : сервер.method_3760().method_14571()) {
            if (игрокx.field_7512 instanceof ОкноБори окно) {
               послатьМир(игрокx, окно);
            }
         }
      }

      if (сервер.method_3780() % 10 == 0) {
         for (class_3218 мир : сервер.method_3738()) {
            for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, б -> б.method_5805())) {
               if (боря.bag() instanceof МешокБори мешок) {
                  мешок.прибрать(вРуках(боря));
               }
            }
         }

         for (class_3222 игрокxx : сервер.method_3760().method_14571()) {
            if (игрокxx.field_7512 instanceof ОкноБори окно && окно.чей() != null) {
               ServerPlayNetworking.send(игрокxx, ОкноБориСостояние.из(окно.чей()));
            }
         }
      }
   }
}
