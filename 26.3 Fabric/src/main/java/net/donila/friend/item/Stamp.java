package net.donila.friend.item;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item.Properties;

public class Stamp extends net.minecraft.world.item.Item {
   private static final Path FOLDER = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("mcfriend-debug/stamps");
   private static final Map<UUID, Integer> PICKED = new HashMap<>();
   private static final int MAX_BLOCKS = 20000;

   public Stamp(net.minecraft.world.item.Item.Properties properties) {
      super(properties);
   }

   public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
      net.minecraft.world.level.Level level = context.getLevel();
      net.minecraft.world.entity.player.Player player = context.getPlayer();
      if (!level.isClientSide() && player != null) {
         List<Path> worlds = worlds(player);
         if (worlds.isEmpty()) {
            return net.minecraft.world.InteractionResult.SUCCESS;
         } else if (player.isShiftKeyDown()) {
            next(player, worlds);
            return net.minecraft.world.InteractionResult.SUCCESS;
         } else {
            this.put(level, player, worlds.get(pick(player, worlds)), context.getClickedPos().above());
            return net.minecraft.world.InteractionResult.SUCCESS;
         }
      } else {
         return net.minecraft.world.InteractionResult.SUCCESS;
      }
   }

   public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
      net.minecraft.world.item.ItemStack held = player.getItemInHand(hand);
      if (level.isClientSide()) {
         return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
      } else {
         List<Path> worlds = worlds(player);
         if (worlds.isEmpty()) {
            return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
         } else {
            int now = pick(player, worlds);
            say(player, "Оттиск. Выбран: " + name(worlds.get(now)), net.minecraft.ChatFormatting.GOLD);

            for (int i = 0; i < worlds.size(); i++) {
               say(player, (i == now ? "  > " : "    ") + name(worlds.get(i)), i == now ? net.minecraft.ChatFormatting.YELLOW : net.minecraft.ChatFormatting.GRAY);
            }

            say(player, "тычок по блоку — поставить, шифт-тычок — следующий", net.minecraft.ChatFormatting.DARK_GRAY);
            return net.minecraft.world.InteractionResult.SUCCESS.heldItemTransformedTo(held);
         }
      }
   }

   private void put(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, Path file, net.minecraft.core.BlockPos where) {
      JsonObject root;
      try {
         root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
      } catch (IOException var21) {
         say(player, "не прочёлся файл: " + var21.getMessage(), net.minecraft.ChatFormatting.RED);
         return;
      }

      JsonArray blocks = root.getAsJsonObject("мир").getAsJsonArray("блоки");
      if (blocks.size() > 20000) {
         say(player, "слишком большой мир: " + blocks.size() + " блоков, предел 20000", net.minecraft.ChatFormatting.RED);
      } else {
         int lowX = Integer.MAX_VALUE;
         int lowY = Integer.MAX_VALUE;
         int lowZ = Integer.MAX_VALUE;

         for (JsonElement each : blocks) {
            JsonArray at = each.getAsJsonObject().getAsJsonArray("м");
            lowX = Math.min(lowX, at.get(0).getAsInt());
            lowY = Math.min(lowY, at.get(1).getAsInt());
            lowZ = Math.min(lowZ, at.get(2).getAsInt());
         }

         int shiftX = where.getX() - lowX;
         int shiftY = where.getY() - lowY;
         int shiftZ = where.getZ() - lowZ;
         int placed = 0;
         int failed = 0;

         for (JsonElement each : blocks) {
            JsonObject block = each.getAsJsonObject();
            JsonArray at = block.getAsJsonArray("м");
            net.minecraft.core.BlockPos to = new net.minecraft.core.BlockPos(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);
            net.minecraft.world.level.block.state.BlockState state = state(block);
            if (state == null) {
               failed++;
            } else {
               level.setBlock(to, state, 3);
               placed++;
            }
         }

         mark(level, root, "старт", shiftX, shiftY, shiftZ, net.minecraft.world.level.block.Blocks.STAINED_GLASS.lime());
         mark(level, root, "цель", shiftX, shiftY, shiftZ, net.minecraft.world.level.block.Blocks.STAINED_GLASS.red());
         say(player, "Поставлен «" + name(file) + "»: блоков " + placed + (failed > 0 ? ", не понял " + failed : ""), net.minecraft.ChatFormatting.GREEN);
         say(player, "зелёный столбик — начало, красный — цель", net.minecraft.ChatFormatting.GRAY);
         McFriend.LOGGER.info("Оттиск: {} — {} блоков в {}", new Object[]{name(file), placed, where});
      }
   }

   private static net.minecraft.world.level.block.state.BlockState state(JsonObject block) {
      if (block.has("состояние")) {
         try {
            return net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY).lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK), block.get("состояние").getAsString(), false).blockState();
         } catch (Exception var2) {
            return null;
         }
      } else if (!block.has("id")) {
         return null;
      } else {
         Optional<net.minecraft.world.level.block.Block> found = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(net.minecraft.resources.Identifier.parse(block.get("id").getAsString()));
         return found.<net.minecraft.world.level.block.state.BlockState>map(net.minecraft.world.level.block.Block::defaultBlockState).orElse(null);
      }
   }

   private static void mark(net.minecraft.world.level.Level level, JsonObject root, String which, int shiftX, int shiftY, int shiftZ, net.minecraft.world.level.block.Block glass) {
      JsonObject search = root.getAsJsonObject("поиск");
      if (search != null && search.has(which)) {
         JsonArray at = search.getAsJsonArray(which);
         net.minecraft.core.BlockPos to = new net.minecraft.core.BlockPos(at.get(0).getAsInt() + shiftX, at.get(1).getAsInt() + shiftY, at.get(2).getAsInt() + shiftZ);

         for (int up = 0; up < 3; up++) {
            net.minecraft.core.BlockPos cell = to.above(up);
            if (level.getBlockState(cell).isAir()) {
               level.setBlock(cell, glass.defaultBlockState(), 3);
            }
         }
      }
   }

   private static List<Path> worlds(net.minecraft.world.entity.player.Player player) {
      List<Path> out = new ArrayList<>();

      try (Stream<Path> list = Files.list(FOLDER)) {
         list.filter(each -> {
            String name = each.getFileName().toString();
            return name.startsWith("след-") && name.endsWith(".json");
         }).sorted().forEach(out::add);
      } catch (IOException var7) {
         say(player, "не читается папка " + FOLDER + ": " + var7.getMessage(), net.minecraft.ChatFormatting.RED);
      }

      if (out.isEmpty()) {
         say(player, "в " + FOLDER + " нет ни одного следа", net.minecraft.ChatFormatting.RED);
      }

      return out;
   }

   private static int pick(net.minecraft.world.entity.player.Player player, List<Path> worlds) {
      return PICKED.getOrDefault(player.getUUID(), 0) % worlds.size();
   }

   private static void next(net.minecraft.world.entity.player.Player player, List<Path> worlds) {
      int now = (pick(player, worlds) + 1) % worlds.size();
      PICKED.put(player.getUUID(), now);
      say(player, "Оттиск: выбран «" + name(worlds.get(now)) + "»", net.minecraft.ChatFormatting.YELLOW);
   }

   private static String name(Path file) {
      String full = file.getFileName().toString();
      return full.substring("след-".length(), full.length() - ".json".length());
   }

   private static void say(net.minecraft.world.entity.player.Player player, String what, net.minecraft.ChatFormatting colour) {
      player.sendSystemMessage(net.minecraft.network.chat.Component.literal(what).withStyle(colour));
   }
}
