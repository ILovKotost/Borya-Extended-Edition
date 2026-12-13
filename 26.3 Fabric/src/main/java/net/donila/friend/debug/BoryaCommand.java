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
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder.Reference;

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
         dispatcher.register(net.minecraft.commands.Commands.literal("borya")
            .then(net.minecraft.commands.Commands.literal("costume").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
               .executes(context -> costume(context.getSource())))));
      PayloadTypeRegistry.clientboundPlay().register(Camera.TYPE, Camera.CODEC);
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
         dispatcher.register(net.minecraft.commands.Commands.literal("borya")
            .executes(c -> help(c.getSource()))
            .then(net.minecraft.commands.Commands.literal("reply")
               .then(net.minecraft.commands.Commands.argument("choice", com.mojang.brigadier.arguments.StringArgumentType.string())
                  .then(net.minecraft.commands.Commands.argument("bed", com.mojang.brigadier.arguments.LongArgumentType.longArg())
                     .executes(c -> net.donila.friend.wheel.Wheel.выбрал(c.getSource().getPlayerOrException(),
                        new net.donila.friend.wheel.WheelPick(
                           com.mojang.brigadier.arguments.StringArgumentType.getString(c, "choice"),
                           com.mojang.brigadier.arguments.LongArgumentType.getLong(c, "bed"))) ? 1 : 0))))
            .then(net.minecraft.commands.Commands.literal("garden")
               .then(net.minecraft.commands.Commands.literal("wand").executes(c -> garden(c.getSource(), "wand")))
               .then(net.minecraft.commands.Commands.literal("chest").executes(c -> garden(c.getSource(), "chest")))
               .then(net.minecraft.commands.Commands.literal("show").executes(c -> garden(c.getSource(), "show"))))
            .then(net.minecraft.commands.Commands.literal("help").executes(c -> help(c.getSource())))
            .then(net.minecraft.commands.Commands.literal("unlock:allskills").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
               .executes(c -> unlock(c.getSource())))
            .then(net.minecraft.commands.Commands.literal("unlock").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
               .then(net.minecraft.commands.Commands.literal("allskills").executes(c -> unlock(c.getSource()))))
            .then(net.minecraft.commands.Commands.literal("camera")
               .executes(c -> camera(c.getSource(), 0.0))
               .then(net.minecraft.commands.Commands.argument("distance", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(2.0, 40.0))
                  .executes(c -> camera(c.getSource(), com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "distance"))))))
      );
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, registry, environment) -> dispatcher.register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal("borya")
                        .requires(кто -> ДЛЯ_РЕБЯТ || кто.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)))
                     .then(net.minecraft.commands.Commands.literal("wake").executes(c -> очнись((net.minecraft.commands.CommandSourceStack)c.getSource()))))
                  .then(
                     ((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal("mob").requires(кто -> кто.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)))
                        .then(
                           ((RequiredArgumentBuilder)((RequiredArgumentBuilder)места(
                                    net.minecraft.commands.Commands.argument("entity", net.minecraft.commands.arguments.ResourceArgument.resource(registry, net.minecraft.core.registries.Registries.ENTITY_TYPE)).suggests(net.minecraft.commands.synchronization.SuggestionProviders.cast(net.minecraft.commands.synchronization.SuggestionProviders.SUMMONABLE_ENTITIES)),
                                    false
                                 ))
                                 .then(слово("home", false, BoryaCommand.Где.ДОМА)))
                              .then(места(net.minecraft.commands.Commands.argument("distance", IntegerArgumentType.integer(1, 64)), true))
                        )
                  )
            )
         );
   }

   private static <T extends ArgumentBuilder<net.minecraft.commands.CommandSourceStack, T>> T места(T узел, boolean сЧислом) {
      return (T)узел.executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, false))
         .then(net.minecraft.commands.Commands.literal("helmet").executes(c -> моб(c, сЧислом, BoryaCommand.Где.ПЕРЕД, true)))
         .then(слово("back", сЧислом, BoryaCommand.Где.СЗАДИ))
         .then(net.minecraft.commands.Commands.literal("from").then(слово("you", сЧислом, BoryaCommand.Где.ОТ_ТЕБЯ)))
         .then(net.minecraft.commands.Commands.literal("behind").then(слово("you", сЧислом, BoryaCommand.Где.ЗА_ТОБОЙ)))
         .then(net.minecraft.commands.Commands.literal("near").then(слово("you", сЧислом, BoryaCommand.Где.У_ТЕБЯ)));
   }

   private static LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> слово(String слово, boolean сЧислом, BoryaCommand.Где где) {
      return (LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack>)((LiteralArgumentBuilder)net.minecraft.commands.Commands.literal(слово).executes(c -> моб(c, сЧислом, где, false)))
         .then(net.minecraft.commands.Commands.literal("helmet").executes(c -> моб(c, сЧислом, где, true)));
   }

   private static int costume(net.minecraft.commands.CommandSourceStack source) throws CommandSyntaxException {
      var player = source.getPlayerOrException();
      var borya = net.donila.friend.wheel.Wheel.ближний(player);
      if (borya == null || borya.distanceToSqr(player) > 256) {
         source.sendFailure(net.minecraft.network.chat.Component.literal("Подойди ближе к Боре."));
         return 0;
      }
      borya.costume(!borya.costume());
      borya.bubble().сказать(borya.costume() ? "Ну как, мне идёт?" : "Вот теперь я снова в своём.");
      return 1;
   }

   private static int help(net.minecraft.commands.CommandSourceStack source) {
      String commands = source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)
         ? "/borya ask <вопрос> · /borya summon <игрок> · /borya wake · /borya unlock:allskills"
         : "/borya ask <вопрос> · /borya memory clear · /borya camera";
      source.sendSuccess(() -> net.minecraft.network.chat.Component.literal(commands), false);
      return 1;
   }

   private static int camera(net.minecraft.commands.CommandSourceStack source, double distance) throws CommandSyntaxException {
      var player = source.getPlayerOrException();
      if (!ServerPlayNetworking.canSend(player, Camera.TYPE)) {
         source.sendFailure(net.minecraft.network.chat.Component.literal("Install the matching McFriend version on your client."));
         return 0;
      }
      ServerPlayNetworking.send(player, new Camera(distance));
      return 1;
   }

   public record Camera(double distance) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
      public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<Camera> TYPE = new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(McFriend.id("replay_camera"));
      static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, Camera> CODEC = net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(
         (message, buf) -> buf.writeDouble(message.distance), buf -> new Camera(buf.readDouble()));
      public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<Camera> type() { return TYPE; }
   }

   private static int garden(net.minecraft.commands.CommandSourceStack source, String action) throws CommandSyntaxException {
      return net.donila.friend.task.Садовничество.command(source.getPlayerOrException(), action);
   }

   private static int unlock(net.minecraft.commands.CommandSourceStack source) {
      net.donila.friend.skills.SkillNetwork.unlockAll();
      int count = 0;
      for (var world : source.getServer().getAllLevels()) {
         for (var borya : world.getEntities(ModEntities.BORYA, b -> b.isAlive())) {
            try (var progress = net.donila.friend.skills.WorldSkills.forCat(borya)) {
               net.donila.friend.skills.SkillNetwork.unlockAll();
               borya.meters().set("отношения", 10);
            }
            count++;
         }
      }
      source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Borya skills unlocked. Trust set to maximum for loaded Boryas."), false);
      return Math.max(1, count);
   }

   private static int очнись(net.minecraft.commands.CommandSourceStack откуда) {
      int сколько = 0;

      for (net.minecraft.server.level.ServerLevel мир : откуда.getServer().getAllLevels()) {
         for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, b -> b.погиб() || b.вОбмороке() || b.обморокСохранён())) {
            боря.очнуться();
            сколько++;
         }
      }

      int всего = сколько;
      откуда.sendSuccess(() -> net.minecraft.network.chat.Component.literal(всего == 0 ? "Боря и так в сознании" : "Боря очнулся"), false);
      return всего;
   }

   private static int моб(CommandContext<net.minecraft.commands.CommandSourceStack> c, boolean сЧислом, BoryaCommand.Где где, boolean шлем) throws CommandSyntaxException {
      net.minecraft.commands.CommandSourceStack откуда = (net.minecraft.commands.CommandSourceStack)c.getSource();
      net.minecraft.core.Holder.Reference<net.minecraft.world.entity.EntityType<?>> кто = net.minecraft.commands.arguments.ResourceArgument.getSummonableEntityType(c, "entity");
      int блоков = сЧислом ? IntegerArgumentType.getInteger(c, "distance") : где.даль;
      net.minecraft.server.level.ServerLevel мир = откуда.getLevel();
      net.minecraft.world.phys.Vec3 я = откуда.getPosition();
      BoryaEntity боря = null;

      for (BoryaEntity любой : мир.getEntities(ModEntities.BORYA, всякий -> true)) {
         if (боря == null || любой.distanceToSqr(я) < боря.distanceToSqr(я)) {
            боря = любой;
         }
      }

      if (боря == null) {
         откуда.sendFailure(net.minecraft.network.chat.Component.literal("Бори в этом мире нет"));
         return 0;
      } else if (где == BoryaCommand.Где.ДОМА && боря.дом().дом() == null) {
         откуда.sendFailure(net.minecraft.network.chat.Component.literal("У Бори нет дома"));
         return 0;
      } else {
         double рост = ((net.minecraft.world.entity.EntityType)кто.value()).getDimensions().height();
         net.minecraft.util.RandomSource жребий = мир.getRandom();
         net.minecraft.core.BlockPos ноги = где == BoryaCommand.Где.ДОМА ? вДоме(мир, боря, рост, жребий) : снаружи(откуда, боря, где, блоков, рост, жребий);
         if (ноги == null) {
            откуда.sendFailure(
               net.minecraft.network.chat.Component.literal(где == BoryaCommand.Где.ДОМА ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе")
            );
            return 0;
         } else {
            net.minecraft.world.entity.Entity моб = net.minecraft.server.commands.SummonCommand.createEntity(откуда, кто, net.minecraft.world.phys.Vec3.atBottomCenterOf(ноги), new net.minecraft.nbt.CompoundTag(), true);
            boolean вШлеме = шлем && моб instanceof net.minecraft.world.entity.Mob;
            if (вШлеме) {
               net.minecraft.world.item.ItemStack каска = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET);
               каска.set(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE);
               ((net.minecraft.world.entity.Mob)моб).setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, каска);
               ((net.minecraft.world.entity.Mob)моб).setDropChance(net.minecraft.world.entity.EquipmentSlot.HEAD, 0.0F);
            }

            net.minecraft.world.phys.Vec3 от = где.отТебя() ? я : боря.position();
            long вышло = Math.round(Math.hypot(моб.getX() - от.x, моб.getZ() - от.z));
            String сказать = (где == BoryaCommand.Где.ДОМА ? ", " : ", " + вышло + " бл. ") + где.словами + (вШлеме ? ", в шлеме" : "");
            откуда.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Поставил: ").append(моб.getDisplayName()).append(сказать), false);
            return 1;
         }
      }
   }

   private static net.minecraft.core.BlockPos снаружи(net.minecraft.commands.CommandSourceStack откуда, BoryaEntity боря, BoryaCommand.Где где, int блоков, double рост, net.minecraft.util.RandomSource жребий) {
      net.minecraft.server.level.ServerLevel мир = откуда.getLevel();
      net.minecraft.world.phys.Vec3 я = откуда.getPosition();
      net.minecraft.world.phys.Vec3 середина = где.отТебя() ? я : боря.position();

      float курс = switch (где) {
         case СЗАДИ -> боря.yBodyRot + 180.0F;
         case ОТ_ТЕБЯ -> Math.hypot(боря.getX() - я.x, боря.getZ() - я.z) < 0.5
            ? боря.yBodyRot
            : (float)Math.toDegrees(Math.atan2(-(боря.getX() - я.x), боря.getZ() - я.z));
         case ЗА_ТОБОЙ -> откуда.getRotation().y + 180.0F;
         case У_ТЕБЯ -> жребий.nextFloat() * 360.0F;
         default -> боря.yBodyRot;
      };
      int разброс = Math.min(3, блоков / 3);

      for (int раз = 0; раз < 24; раз++) {
         float угол = где == BoryaCommand.Где.У_ТЕБЯ ? жребий.nextFloat() * 360.0F : курс + (жребий.nextFloat() * 2.0F - 1.0F) * 30.0F;
         int даль = Math.max(1, блоков + жребий.nextInt(2 * разброс + 1) - разброс);
         net.minecraft.core.BlockPos ноги = встать(мир, середина, угол, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      for (int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); даль--) {
         net.minecraft.core.BlockPos ноги = встать(мир, середина, курс, даль, рост);
         if (ноги != null && неВплотную(ноги, боря, я)) {
            return ноги;
         }
      }

      return null;
   }

   private static net.minecraft.core.BlockPos встать(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.phys.Vec3 середина, float курс, int даль, double рост) {
      float угол = курс * (float) (Math.PI / 180.0);
      return Spots.ground(
         мир,
         net.minecraft.util.Mth.floor(середина.x - net.minecraft.util.Mth.sin(угол) * даль),
         net.minecraft.util.Mth.floor(середина.z + net.minecraft.util.Mth.cos(угол) * даль),
         net.minecraft.util.Mth.floor(середина.y),
         12,
         12,
         рост
      );
   }

   private static boolean неВплотную(net.minecraft.core.BlockPos ноги, BoryaEntity боря, net.minecraft.world.phys.Vec3 я) {
      net.minecraft.world.phys.Vec3 тут = net.minecraft.world.phys.Vec3.atBottomCenterOf(ноги);
      return Math.hypot(тут.x - боря.getX(), тут.z - боря.getZ()) >= 1.5
         && Math.hypot(тут.x - я.x, тут.z - я.z) >= 1.5;
   }

   private static net.minecraft.core.BlockPos вДоме(net.minecraft.server.level.ServerLevel мир, BoryaEntity боря, double рост, net.minecraft.util.RandomSource жребий) {
      List<net.minecraft.core.BlockPos> места = new ArrayList<>(Burrow.местаДома(боря, мир, Double.MAX_VALUE));
      места.removeIf(
         p -> Math.hypot(p.getX() + 0.5 - боря.getX(), p.getZ() + 0.5 - боря.getZ()) < 1.5
            || Spots.ground(мир, p.getX(), p.getZ(), p.getY(), 0, 0, рост) == null
      );
      return места.isEmpty() ? null : места.get(жребий.nextInt(места.size()));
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
