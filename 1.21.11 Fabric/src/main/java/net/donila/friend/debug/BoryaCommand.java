package net.donila.friend.debug;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Spots;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2321;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_3138;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_5819;
import net.minecraft.class_7733;
import net.minecraft.class_7924;
import net.minecraft.class_9334;
import net.minecraft.class_6880.class_6883;

public final class BoryaCommand {
   private static final int ДАЛЬ_НЕ_БОЛЬШЕ = 64;
   private static final int ПО_ВЫСОТЕ = 12;
   private static final float РАЗБРОС_ГРАДУСОВ = 30.0F;
   private static final int РАЗБРОС_БЛОКОВ = 3;
   private static final int ЖРЕБИЕВ = 24;
   private static final double НЕ_ВПЛОТНУЮ = 1.5;
   private static final boolean ДЛЯ_РЕБЯТ = BoryaCommand.class.getClassLoader().getResource("mcfriend-dlya-rebyat.txt") != null;

   private BoryaCommand() {
   }

   public static void register() {
      PersonalCompanionCommand.register();
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
         dispatcher.register(class_2170.method_9247("borya")
            .then(class_2170.method_9247("costume").requires(source -> source.method_75037().hasPermission(net.minecraft.class_12099.field_63210))
               .executes(context -> costume(context.getSource())))));
      PayloadTypeRegistry.playS2C().register(Camera.TYPE, Camera.CODEC);
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
         dispatcher.register(class_2170.method_9247("borya")
            .executes(c -> help(c.getSource()))
            .then(class_2170.method_9247("reply")
               .then(class_2170.method_9244("choice", com.mojang.brigadier.arguments.StringArgumentType.string())
                  .then(class_2170.method_9244("bed", com.mojang.brigadier.arguments.LongArgumentType.longArg())
                     .executes(c -> net.donila.friend.wheel.Wheel.выбрал(c.getSource().method_9207(),
                        new net.donila.friend.wheel.WheelPick(
                           com.mojang.brigadier.arguments.StringArgumentType.getString(c, "choice"),
                           com.mojang.brigadier.arguments.LongArgumentType.getLong(c, "bed"))) ? 1 : 0))))
            .then(class_2170.method_9247("garden")
               .then(class_2170.method_9247("wand").executes(c -> garden(c.getSource(), "wand")))
               .then(class_2170.method_9247("chest").executes(c -> garden(c.getSource(), "chest")))
               .then(class_2170.method_9247("show").executes(c -> garden(c.getSource(), "show"))))
            .then(class_2170.method_9247("help").executes(c -> help(c.getSource())))
            .then(class_2170.method_9247("unlock:allskills").requires(source -> source.method_75037().hasPermission(net.minecraft.class_12099.field_63210))
               .executes(c -> unlock(c.getSource())))
            .then(class_2170.method_9247("unlock").requires(source -> source.method_75037().hasPermission(net.minecraft.class_12099.field_63210))
               .then(class_2170.method_9247("allskills").executes(c -> unlock(c.getSource()))))
            .then(class_2170.method_9247("camera")
               .executes(c -> camera(c.getSource(), 0.0))
               .then(class_2170.method_9244("distance", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(2.0, 40.0))
                  .executes(c -> camera(c.getSource(), com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "distance"))))))
      );
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("borya")
                        .requires(кто -> ДЛЯ_РЕБЯТ || кто.method_75037().hasPermission(net.minecraft.class_12099.field_63210)))
                     .then(class_2170.method_9247("wake").executes(c -> очнись((class_2168)c.getSource()))))
                  .then(
                     ((LiteralArgumentBuilder)class_2170.method_9247("mob").requires(кто -> кто.method_75037().hasPermission(net.minecraft.class_12099.field_63210)))
                        .then(
                           ((RequiredArgumentBuilder)((RequiredArgumentBuilder)места(
                                    class_2170.method_9244("entity", class_7733.method_45603(registry, class_7924.field_41266)).suggests(class_2321.method_71942(class_2321.field_10935)),
                                    false
                                 ))
                                 .then(слово("home", false, BoryaCommand.Где.ДОМА)))
                              .then(места(class_2170.method_9244("distance", IntegerArgumentType.integer(1, 64)), true))
                        )
                  )
            )
         );
   }

   private static <T extends ArgumentBuilder<class_2168, T>> T места(T узел, boolean сЧислом) {
      return (T)узел.executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, false))
         .then(class_2170.method_9247("helmet").executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, true)))
         .then(слово("back", сЧислом, BoryaCommand.Где.СЗАДИ))
         .then(class_2170.method_9247("from").then(слово("you", сЧислом, BoryaCommand.Где.ОТ_ТЕБЯ)))
         .then(class_2170.method_9247("behind").then(слово("you", сЧислом, BoryaCommand.Где.ЗА_ТОБОЙ)))
         .then(class_2170.method_9247("near").then(слово("you", сЧислом, BoryaCommand.Где.У_ТЕБЯ)));
   }

   private static LiteralArgumentBuilder<class_2168> слово(String слово, boolean сЧислом, BoryaCommand.Где где) {
      return (LiteralArgumentBuilder<class_2168>)((LiteralArgumentBuilder)class_2170.method_9247(слово).executes(c -> моб(c, сЧислом, где, false)))
         .then(class_2170.method_9247("helmet").executes(c -> моб(c, сЧислом, где, true)));
   }

   private static int costume(class_2168 source) throws CommandSyntaxException {
      var player = source.method_9207();
      var borya = net.donila.friend.wheel.Wheel.ближний(player);
      if (borya == null || borya.method_5858(player) > 256) {
         source.method_9213(class_2561.method_43470("Подойди ближе к Боре."));
         return 0;
      }
      borya.costume(!borya.costume());
      borya.bubble().сказать(borya.costume() ? "Ну как, мне идёт?" : "Вот теперь я снова в своём.");
      return 1;
   }

   private static int help(class_2168 source) {
      String commands = source.method_75037().hasPermission(net.minecraft.class_12099.field_63210)
         ? "/borya ask <вопрос> · /borya summon <игрок> · /borya wake · /borya unlock:allskills"
         : "/borya ask <вопрос> · /borya memory clear · /borya camera";
      source.method_9226(() -> class_2561.method_43470(commands), false);
      return 1;
   }

   private static int camera(class_2168 source, double distance) throws CommandSyntaxException {
      var player = source.method_9207();
      if (!ServerPlayNetworking.canSend(player, Camera.TYPE)) {
         source.method_9213(class_2561.method_43470("Install the matching McFriend version on your client."));
         return 0;
      }
      ServerPlayNetworking.send(player, new Camera(distance));
      return 1;
   }

   public record Camera(double distance) implements class_8710 {
      public static final class_9154<Camera> TYPE = new class_9154<>(McFriend.id("replay_camera"));
      static final class_9139<class_2540, Camera> CODEC = class_8710.method_56484(
         (message, buf) -> buf.writeDouble(message.distance), buf -> new Camera(buf.readDouble()));
      public class_9154<Camera> method_56479() { return TYPE; }
   }

   private static int garden(class_2168 source, String action) throws CommandSyntaxException {
      return net.donila.friend.task.Садовничество.command(source.method_9207(), action);
   }

   private static int unlock(class_2168 source) {
      net.donila.friend.skills.SkillNetwork.unlockAll();
      int count = 0;
      for (var world : source.method_9211().method_3738()) {
         for (var borya : world.method_18198(ModEntities.BORYA, b -> b.method_5805())) {
            try (var progress = net.donila.friend.skills.WorldSkills.forCat(borya)) {
               net.donila.friend.skills.SkillNetwork.unlockAll();
               borya.meters().set("отношения", 10);
            }
            count++;
         }
      }
      source.method_9226(() -> class_2561.method_43470("Borya skills unlocked. Trust set to maximum for loaded Boryas."), false);
      return Math.max(1, count);
   }

   private static int очнись(class_2168 откуда) {
      int сколько = 0;

      for (class_3218 мир : откуда.method_9211().method_3738()) {
         for (BoryaEntity боря : мир.method_18198(ModEntities.BORYA, b -> b.погиб() || b.вОбмороке() || b.обморокСохранён())) {
            боря.очнуться();
            сколько++;
         }
      }

      int всего = сколько;
      откуда.method_9226(() -> class_2561.method_43470(всего == 0 ? "Боря и так в сознании" : "Боря очнулся"), false);
      return всего;
   }

   private static int моб(CommandContext<class_2168> c, boolean сЧислом, BoryaCommand.Где где, boolean шлем) throws CommandSyntaxException {
      class_2168 откуда = (class_2168)c.getSource();
      class_6883<class_1299<?>> кто = class_7733.method_45610(c, "entity");
      int блоков = сЧислом ? IntegerArgumentType.getInteger(c, "distance") : где.даль;
      class_3218 мир = откуда.method_9225();
      class_243 я = откуда.method_9222();
      BoryaEntity боря = null;

      for (BoryaEntity любой : мир.method_18198(ModEntities.BORYA, всякий -> true)) {
         if (боря == null || любой.method_5707(я) < боря.method_5707(я)) {
            боря = любой;
         }
      }

      if (боря == null) {
         откуда.method_9213(class_2561.method_43470("Бори в этом мире нет"));
         return 0;
      } else if (где == BoryaCommand.Где.ДОМА && боря.дом().дом() == null) {
         откуда.method_9213(class_2561.method_43470("У Бори нет дома"));
         return 0;
      } else {
         double рост = ((class_1299)кто.comp_349()).method_18386().comp_2186();
         class_5819 жребий = мир.method_8409();
         class_2338 ноги = где == BoryaCommand.Где.ДОМА ? вДоме(мир, боря, рост, жребий) : снаружи(откуда, боря, где, блоков, рост, жребий);
         if (ноги == null) {
            откуда.method_9213(
               class_2561.method_43470(где == BoryaCommand.Где.ДОМА ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе")
            );
            return 0;
         } else {
            class_1297 моб = class_3138.method_48758(откуда, кто, class_243.method_24955(ноги), new class_2487(), true);
            boolean вШлеме = шлем && моб instanceof class_1308;
            if (вШлеме) {
               class_1799 каска = new class_1799(class_1802.field_8267);
               каска.method_57379(class_9334.field_49630, net.minecraft.class_3902.field_17274);
               ((class_1308)моб).method_5673(class_1304.field_6169, каска);
               ((class_1308)моб).method_5946(class_1304.field_6169, 0.0F);
            }

            class_243 от = где.отТебя() ? я : боря.method_73189();
            long вышло = Math.round(Math.hypot(моб.method_23317() - от.field_1352, моб.method_23321() - от.field_1350));
            String сказать = (где == BoryaCommand.Где.ДОМА ? ", " : ", " + вышло + " бл. ") + где.словами + (вШлеме ? ", в шлеме" : "");
            откуда.method_9226(() -> class_2561.method_43470("Поставил: ").method_10852(моб.method_5476()).method_27693(сказать), false);
            return 1;
         }
      }
   }

   private static class_2338 снаружи(class_2168 откуда, BoryaEntity боря, BoryaCommand.Где где, int блоков, double рост, class_5819 жребий) {
      class_3218 мир = откуда.method_9225();
      class_243 я = откуда.method_9222();
      class_243 середина = где.отТебя() ? я : боря.method_73189();

      float курс = switch (где) {
         case СЗАДИ -> боря.field_6283 + 180.0F;
         case ОТ_ТЕБЯ -> Math.hypot(боря.method_23317() - я.field_1352, боря.method_23321() - я.field_1350) < 0.5
            ? боря.field_6283
            : (float)Math.toDegrees(Math.atan2(-(боря.method_23317() - я.field_1352), боря.method_23321() - я.field_1350));
         case ЗА_ТОБОЙ -> откуда.method_9210().field_1342 + 180.0F;
         case У_ТЕБЯ -> жребий.method_43057() * 360.0F;
         default -> боря.field_6283;
      };
      int разброс = Math.min(3, блоков / 3);

      for (int раз = 0; раз < 24; раз++) {
         float угол = где == BoryaCommand.Где.У_ТЕБЯ ? жребий.method_43057() * 360.0F : курс + (жребий.method_43057() * 2.0F - 1.0F) * 30.0F;
         int даль = Math.max(1, блоков + жребий.method_43048(2 * разброс + 1) - разброс);
         class_2338 ноги = встать(мир, середина, угол, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      for (int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); даль--) {
         class_2338 ноги = встать(мир, середина, курс, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      return null;
   }

   private static class_2338 встать(class_3218 мир, class_243 середина, float курс, int даль, double рост) {
      float угол = курс * (float) (Math.PI / 180.0);
      return Spots.ground(
         мир,
         class_3532.method_15357(середина.field_1352 - class_3532.method_15374(угол) * даль),
         class_3532.method_15357(середина.field_1350 + class_3532.method_15362(угол) * даль),
         class_3532.method_15357(середина.field_1351),
         12,
         12,
         рост
      );
   }

   private static boolean неВплотную(class_2338 ноги, BoryaEntity боря, class_243 я) {
      class_243 тут = class_243.method_24955(ноги);
      return Math.hypot(тут.field_1352 - боря.method_23317(), тут.field_1350 - боря.method_23321()) >= 1.5
         && Math.hypot(тут.field_1352 - я.field_1352, тут.field_1350 - я.field_1350) >= 1.5;
   }

   private static class_2338 вДоме(class_3218 мир, BoryaEntity боря, double рост, class_5819 жребий) {
      List<class_2338> места = new ArrayList<>(Burrow.местаДома(боря, мир, Double.MAX_VALUE));
      места.removeIf(
         p -> Math.hypot(p.method_10263() + 0.5 - боря.method_23317(), p.method_10260() + 0.5 - боря.method_23321()) < 1.5
            || Spots.ground(мир, p.method_10263(), p.method_10260(), p.method_10264(), 0, 0, рост) == null
      );
      return места.isEmpty() ? null : места.get(жребий.method_43048(места.size()));
   }

   private static enum Где {
      ПЕРЕД("перед Борей", 20),
      СЗАДИ("за спиной у Бори", 20),
      ОТ_ТЕБЯ("за Борей, с дальней от тебя стороны", 10),
      ЗА_ТОБОЙ("у тебя за спиной", 10),
      У_ТЕБЯ("рядом с тобой", 3),
      ДОМА("в доме Бори", 0);

      final String словами;
      final int даль;

      private Где(String словами, int даль) {
         this.словами = словами;
         this.даль = даль;
      }

      boolean отТебя() {
         return this == ЗА_ТОБОЙ || this == У_ТЕБЯ;
      }
   }
}
