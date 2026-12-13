package net.donila.friend.talk;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.server.MinecraftServer;

/** Server-authoritative routing. Ordinary chat reaches an external provider only in an explicitly opted-in session. */
public final class ContextChat {
   private record Key(UUID player, UUID cat) {}
   private static final class Entry {
      final ContextMind mind;
      final DialogueHistory history;
      long lastAddress = Long.MIN_VALUE, nextReply;
      boolean dirty;
      Entry(ContextMind mind) { this(mind,new DialogueHistory()); }
      Entry(ContextMind mind,DialogueHistory history){this.mind=mind;this.history=history;}
   }
   private static final Map<MinecraftServer, LinkedHashMap<Key,Entry>> sessions = new IdentityHashMap<>();
   private static final int MAX_SESSIONS=512;
   private ContextChat() {}

   public static void register() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register(
         net.minecraft.commands.Commands.literal("borya")
            .then(net.minecraft.commands.Commands.literal("ask").then(net.minecraft.commands.Commands.argument("вопрос", StringArgumentType.greedyString())
               .executes(c -> ask(c.getSource().getPlayerOrException(), StringArgumentType.getString(c,"вопрос")))))
            .then(net.minecraft.commands.Commands.literal("memory").then(net.minecraft.commands.Commands.literal("clear").executes(c -> clear(c.getSource().getPlayerOrException()))))));
      ServerMessageEvents.CHAT_MESSAGE.register((message, player, params) -> {
         String text=message.signedContent();
         if (text == null || text.isBlank() || text.length()>350) return;
         var server=player.level().getServer();
         server.execute(() -> route(player,text,false));
      });
      ServerTickEvents.END_SERVER_TICK.register(server -> { if (server.getTickCount()%600==0) flush(server); });
      ServerLifecycleEvents.SERVER_STOPPED.register(server -> { flush(server); sessions.remove(server); });
   }
   static BoryaEntity nearest(net.minecraft.server.level.ServerPlayer player) {
      if (player.isSpectator()) return null;
      return player.level().getEntitiesOfClass(BoryaEntity.class, player.getBoundingBox().inflate(12.0)).stream()
         .filter(cat -> cat.allowsCompanionUse(player) && cat.isAlive() && cat.distanceToSqr(player)<=144 && player.hasLineOfSight(cat))
         .min(Comparator.<BoryaEntity>comparingInt(cat -> cat.isCompanionOwner(player) ? 0 : 1)
            .thenComparingDouble(player::distanceToSqr)).orElse(null);
   }
   public static int ask(net.minecraft.server.level.ServerPlayer player,String text) { return route(player,text,true); }
   private static int route(net.minecraft.server.level.ServerPlayer player,String text,boolean explicit) {
      if (text==null || text.isBlank() || text.length()>350) return explicit ? tell(player,"Напиши сообщение до 350 символов.") : 0;
      if(!explicit&&AiDialogues.chatDisabled(player))return 0;
      BoryaEntity cat=nearest(player);
      if (cat==null) return explicit ? tell(player,"Подойди к Боре.") : 0;
      MinecraftServer server=player.level().getServer();
      Key key=new Key(player.getUUID(),cat.getUUID());
      long now=server.getTickCount();
      boolean addressed=ContextMind.addressed(text);
      Entry old=map(server).get(key);
      boolean follow=old!=null && old.lastAddress!=Long.MIN_VALUE && now-old.lastAddress<=1200;
      boolean movement = ChatMovement.matches(text);
      if ((explicit || addressed || follow || !(server instanceof net.minecraft.server.dedicated.DedicatedServer)) && (movement || ChatSupplies.matches(text))) {
         Entry entry = get(server, key);
         if (now < entry.nextReply) return 0;
         if (!ConversationFocus.begin(cat, player)) return tell(player, "Сейчас я разговариваю с другим игроком.");
         AiDialogues.invalidate(player);
         entry.nextReply = now + 15;
         entry.lastAddress = now;
         String result = movement ? ChatMovement.execute(player, cat, text) : ChatSupplies.execute(player, cat, text);
         remember(player, cat, text, result);
         QuestionReply.send(player, cat, result, false);
         return 1;
      }
      if (explicit || addressed || follow || !(server instanceof net.minecraft.server.dedicated.DedicatedServer)) {
         String sample = ReplyStyle.of(player).sample(text, SpeechTone.critical(cat.getHealth(), false));
         if (sample != null && !cat.isSleeping() && !cat.вОбмороке() && !cat.погиб()) {
            Entry entry = get(server, key);
            if (now < entry.nextReply) return 0;
            entry.nextReply = now + 15;
            entry.lastAddress = now;
            QuestionReply.send(player, cat, sample, false);
            return 1;
         }
      }
      // Dedicated servers require an address or a short continuation of a recent conversation.
      if (AiSettings.get().enabled()) {
         if(!explicit && !AiDialogues.chatEnabled(player)) {
            if(!addressed)return 0;
            return tell(player,"ИИ включён. Для отправки обычного чата провайдеру используй /borya ai chat on. После этого пиши в обычный чат T.");
         }
         if (!explicit && !addressed && server instanceof net.minecraft.server.dedicated.DedicatedServer && !follow) return 0;
         String action = offlineAction(text);
         if (!action.equals("none")) return perform(player, cat, text, action);
         int result = AiDialogues.request(player, cat, text);
         if (result == 1) get(server,key).lastAddress = now;
         return result;
      }
      if (!explicit && !addressed && !follow && server instanceof net.minecraft.server.dedicated.DedicatedServer && !AiDialogues.chatEnabled(player)) return 0;
      if (cat.isSleeping() || cat.вОбмороке() || cat.погиб()) return explicit ? tell(player,"Боря сейчас не может разговаривать.") : 0;
      Entry e=get(server,key);
      if (now<e.nextReply) return explicit ? tell(player,"Секундочку, я ещё думаю.") : 0;
      e.nextReply=now+15;
      e.lastAddress=now;
      String action=offlineAction(text);
      if(!action.equals("none")){
         return perform(player, cat, text, action);
      }
      var reply=e.mind.answer(text,cat.tasks().now(),false,cat.злится());
      e.dirty=true;
      String safe=ReplyStyle.of(player).output(reply.text(),SpeechTone.critical(cat.getHealth(),false));if(!ConversationFocus.begin(cat,player))return tell(player,"Сейчас я разговариваю с другим игроком.");ConversationFocus.finish(cat,player,safe);e.history.add(text,safe);
      if (reply.forgive()) cat.acceptDialogueApology(player);
      QuestionReply.styled(player,cat,safe,0);
      return 1;
   }
   public static void hit(BoryaEntity cat,net.minecraft.world.entity.player.Player attacker) {
      if (!(attacker instanceof net.minecraft.server.level.ServerPlayer player) || !cat.allowsCompanionUse(player) || player.isCreative()) return;
      MinecraftServer server=player.level().getServer();
      Entry e=get(server,new Key(player.getUUID(),cat.getUUID()));
      e.mind.hurt(); e.dirty=true;
   }
   private static LinkedHashMap<Key,Entry> map(MinecraftServer server) {
      return sessions.computeIfAbsent(server,s -> new LinkedHashMap<>(16,.75f,true));
   }
   private static Entry get(MinecraftServer server,Key key) {
      var map=map(server);
      Entry e=map.get(key); if(e!=null)return e;
      if(map.size()>=MAX_SESSIONS) {
         var eldest=map.entrySet().iterator().next();
         if (!save(server,eldest.getKey(),eldest.getValue())) return new Entry(new ContextMind());
         map.remove(eldest.getKey());
      }
      Properties p=new Properties(); Path file=file(server,key);
      if(Files.isRegularFile(file)) try {
         if(Files.size(file)<=1048576) try(var in=Files.newInputStream(file)){p.load(in);}
      } catch(IOException | IllegalArgumentException err){ McFriend.LOGGER.warn("Could not load companion dialogue memory",err); }
      e=new Entry(ContextMind.load(p),DialogueHistory.load(p));map.put(key,e);return e;
   }
   private static Path file(MinecraftServer server,Key key) {
      return server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data").resolve("mcfriend_dialogue").resolve(key.player+"_"+key.cat+".properties");
   }
   private static boolean save(MinecraftServer server,Key key,Entry e) {
      if(!e.dirty)return true;
      Path path=file(server,key),tmp=path.resolveSibling(path.getFileName()+".tmp");
      try {
         Files.createDirectories(path.getParent());
         try(var out=Files.newOutputStream(tmp)){var p=e.mind.save();e.history.store(p);p.store(out,"Private Borya dialogue memory");}
         try{Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
         catch(AtomicMoveNotSupportedException ex){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
         e.dirty=false;return true;
      } catch(IOException err){McFriend.LOGGER.warn("Could not save companion dialogue memory",err);return false;}
   }
   private static void flush(MinecraftServer server){var entries=sessions.get(server);if(entries!=null)entries.forEach((key,e)->save(server,key,e));}
   private static int clear(net.minecraft.server.level.ServerPlayer player) {
      var cat=nearest(player);if(cat==null)return tell(player,"Подойди к Боре.");
      var server=player.level().getServer();var key=new Key(player.getUUID(),cat.getUUID());
      try { Files.deleteIfExists(file(server,key));map(server).remove(key);AiDialogues.invalidate(player);return tell(player,"Память этого разговора очищена."); }
      catch(IOException err){return tell(player,"Не удалось очистить сохранённую память.");}
   }
   static String offlineAction(String raw){
      if (quoted(raw)) return "none";
      String t=ContextMind.normalize(raw).replaceFirst("^(боря|борь|боречка|borya) ","").replaceFirst("^пожалуйста ","").replaceFirst(" пожалуйста$","");return switch(t){
      case "иди за мной","идем за мной","пойдем за мной","следуй за мной","пошли за мной","пойдем со мной","пошли со мной","пойди со мной","можешь пойти за мной","можешь идти за мной","можешь следовать за мной","иди рядом","пойдем вместе"->"иди";
      case "не ходи за мной","можешь не ходить за мной","перестань следовать за мной","останься здесь","стой здесь","оставайся тут","подожди здесь","можешь остаться здесь","хватит ходить за мной"->"не_ходи";
      case "иди домой","возвращайся домой","пойдем домой","можешь идти домой","вернись домой"->"домой";
      case "порыбачь","иди рыбачить","лови рыбу","поймай рыбу","можешь порыбачить","пойдем рыбачить","начни рыбачить"->"рыбалка";
      case "хватит рыбачить","прекрати рыбалку","перестань рыбачить","можешь перестать рыбачить"->"рыбалка_стоп";
      case "отдай рыбу","дай рыбу","поделись рыбой","можешь отдать рыбу"->"рыба_отдай";
      case "сходи в шахту","иди в шахту","можешь сходить в шахту","пойдем в шахту"->"в_шахту";
      case "возвращайся из шахты","выходи из шахты","выйди из шахты","хватит копать в шахте"->"вернуться_из_шахты";
      case "держись ближе","подойди поближе"->"follow_close";case "держись подальше","иди чуть дальше"->"follow_far";
      case "найди еды","найди еду","можешь найти еды","поищи еду"->"еды";case "добудь дерева","добудь дерево","принеси дерево","сходи за деревом","сходи за древесиной","иди сруби дерево","пойди сруби дерево","мог бы добыть дерево","добудь древесину","сруби дерево","иди добудь дерево","пойди добудь дерево","иди добывать дерево","пойди добывать дерево","пойди добыть дерево","иди добыть дерево","можешь пойти добыть дерево","можешь добыть дерево","можешь срубить дерево","наруби дерева","наруби дров","можешь нарубить дерева","добудь древесины"->"дерево";default->"none";};}
   private static int perform(net.minecraft.server.level.ServerPlayer player, BoryaEntity cat, String question, String action) {
      if (!cat.allowsCompanionUse(player) || cat.вОбмороке() || cat.погиб() || cat.isSleeping()) {
         return tell(player,"Боря сейчас не может выполнить просьбу.");
      }
      if (!ConversationFocus.begin(cat, player)) return tell(player,"Сейчас я разговариваю с другим игроком.");
      AiDialogues.invalidate(player);
      boolean ok = net.donila.friend.wheel.Wheel.dialogueAction(player, cat, action);
      String result = ok ? "Хорошо, берусь." : "Сейчас не могу. Причина указана в меню R.";
      var server = player.level().getServer();
      get(server,new Key(player.getUUID(),cat.getUUID())).lastAddress = server.getTickCount();
      remember(player, cat, question, result);
      QuestionReply.send(player, cat, result, false);
      return 1;
   }
   private static boolean quoted(String text) {
      return text.indexOf('"') >= 0 || text.indexOf('«') >= 0 || text.indexOf('`') >= 0;
   }

   static boolean explicitRequest(String raw) {
      if (quoted(raw)) return false;
      String text = ContextMind.normalize(raw).replaceFirst("^(боря|борь|боречка|borya) ", "")
         .replaceFirst("^пожалуйста ", "");
      if (text.matches(".* (если|когда|зачем|почему|чтобы|или|например) .*")) return false;
      if (!text.matches("(?U).*\\b(дерево|дерева|дрова|дров|древесину|лес|рыбу|рыбалку|рыбачить|порыбачить|удочкой|шахту|"
            +"шахты|домой|еду|еды|ногой|рядом|сюда|ближе|поближе|подальше|дальше|мной|тут|здесь)\\b.*")) return false;
      return text.matches("^(иди|пойди|сходи|следуй|шагай|займись|останься|стой|прекрати|перестань|подойди|держись|"
         + "возвращайся|вернись|отдай|дай|найди|добудь|принеси|наруби|сруби|лови|порыбачь|"
         + "можешь (идти|пойти|сходить|следовать|добыть|срубить|найти|поймать|порыбачить|принести|вернуться))( .*|)$");
   }
   static String rememberedFacts(net.minecraft.server.level.ServerPlayer player,BoryaEntity cat){var props=get(player.level().getServer(),new Key(player.getUUID(),cat.getUUID())).mind.save();return "Имя, которое игрок просил использовать: "+props.getProperty("name","")+"; предпочтения: "+props.getProperty("favorite","")+("0".equals(props.getProperty("hits","0"))?"":"; раньше игрок обижал Борю");}
   static DialogueHistory history(net.minecraft.server.level.ServerPlayer player,BoryaEntity cat){return get(player.level().getServer(),new Key(player.getUUID(),cat.getUUID())).history;}
   static void remember(net.minecraft.server.level.ServerPlayer player,BoryaEntity cat,String user,String assistant){var e=get(player.level().getServer(),new Key(player.getUUID(),cat.getUUID()));e.history.add(user,assistant);e.mind.observe(user);e.dirty=true;}
   private static int tell(net.minecraft.server.level.ServerPlayer player,String text){player.sendSystemMessage(net.minecraft.network.chat.Component.literal("[Боря] "+text));return 1;}
}
