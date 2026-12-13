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
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.server.MinecraftServer;

public final class ОкноБориСервер {
   static final int ЧАСТО = 10;
   static final int МИР = 5;

   private ОкноБориСервер() {
   }

   public static void register() {
      ОкноБори.ТИП.getClass();
      PayloadTypeRegistry.serverboundPlay().register(ОкноБориОткрыть.TYPE, ОкноБориОткрыть.CODEC);
      PayloadTypeRegistry.clientboundPlay().register(ОкноБориСостояние.TYPE, ОкноБориСостояние.CODEC);
      PayloadTypeRegistry.clientboundPlay().register(ОкноБориФигура.TYPE, ОкноБориФигура.CODEC);
      PayloadTypeRegistry.clientboundPlay().register(ОкноБориМир.TYPE, ОкноБориМир.CODEC);
      PayloadTypeRegistry.clientboundPlay().register(ОкноБориСущества.TYPE, ОкноБориСущества.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(ОкноБориОткрыть.TYPE, (просьба, context) -> context.server().execute(() -> открыть(context.player())));
      ServerTickEvents.END_SERVER_TICK.register(ОкноБориСервер::тик);
   }

   public static BoryaEntity чей(net.minecraft.server.level.ServerPlayer игрок) {
      BoryaEntity тут = игрок.level()
         .getEntities(ModEntities.BORYA, б -> б.isAlive() && б.allowsCompanionUse(игрок))
         .stream()
         .min(Comparator.<BoryaEntity>comparingInt(б -> б.companionOwner() == null ? 1 : 0)
            .thenComparingDouble(игрок::distanceToSqr))
         .orElse(null);
      if (тут == null && !ДругойМир.верхний(игрок.level())) {
         for (net.minecraft.server.level.ServerLevel мир : игрок.level().getServer().getAllLevels()) {
            if (тут == null && ДругойМир.верхний(мир)) {
               тут = (BoryaEntity)мир.getEntities(ModEntities.BORYA, б -> б.isAlive() && б.allowsCompanionUse(игрок)).stream().findFirst().orElse(null);
            }
         }
      }

      return тут;
   }

   static void открыть(net.minecraft.server.level.ServerPlayer игрок) {
      BoryaEntity боря = чей(игрок);
      if (боря == null) {
         игрок.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Бори в этом мире нет"));
      } else {
         игрок.openMenu(new net.minecraft.world.SimpleMenuProvider((id, твой, кто) -> new ОкноБори(id, твой, боря), net.minecraft.network.chat.Component.literal("Боря")));
         ServerPlayNetworking.send(игрок, ОкноБориСостояние.из(боря));
         ServerPlayNetworking.send(игрок, ОкноБориФигура.из(боря));
         ServerPlayNetworking.send(игрок, ОкноБориСущества.из(боря));
         if (игрок.containerMenu instanceof ОкноБори окно) {
            послатьМир(игрок, окно);
         }
      }
   }

   static void послатьМир(net.minecraft.server.level.ServerPlayer игрок, ОкноБори окно) {
      ОкноБориМир мир = окно.чей() == null ? null : МирВокругБори.что(окно.мир, окно.чей());
      if (мир != null) {
         ServerPlayNetworking.send(игрок, мир);
      }
   }

   static Set<Integer> вРуках(BoryaEntity боря) {
      Set<Integer> заняты = new HashSet<>();
      int правая = МешокБори.своя(боря.getMainHandItem());
      if (правая >= 0 && правая != 35) {
         заняты.add(правая);
      }

      Task дело = боря.tasks().current();
      if (боря.getOffhandItem().is(net.minecraft.world.item.Items.SHIELD) && !(дело instanceof Получил) && !(дело instanceof Вернуть)) {
         заняты.add(34);
      }

      return заняты;
   }

   static void тик(MinecraftServer сервер) {
      for (net.minecraft.server.level.ServerPlayer игрок : сервер.getPlayerList().getPlayers()) {
         if (игрок.containerMenu instanceof ОкноБори окно && окно.чей() != null) {
            ServerPlayNetworking.send(игрок, ОкноБориФигура.из(окно.чей()));
            ServerPlayNetworking.send(игрок, ОкноБориСущества.из(окно.чей()));
         }
      }

      if (сервер.getTickCount() % 5 == 0) {
         for (net.minecraft.server.level.ServerPlayer игрокx : сервер.getPlayerList().getPlayers()) {
            if (игрокx.containerMenu instanceof ОкноБори окно) {
               послатьМир(игрокx, окно);
            }
         }
      }

      if (сервер.getTickCount() % 10 == 0) {
         for (net.minecraft.server.level.ServerLevel мир : сервер.getAllLevels()) {
            for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive())) {
               if (боря.bag() instanceof МешокБори мешок) {
                  мешок.прибрать(вРуках(боря));
               }
            }
         }

         for (net.minecraft.server.level.ServerPlayer игрокxx : сервер.getPlayerList().getPlayers()) {
            if (игрокxx.containerMenu instanceof ОкноБори окно && окно.чей() != null) {
               ServerPlayNetworking.send(игрокxx, ОкноБориСостояние.из(окно.чей()));
            }
         }
      }
   }
}
