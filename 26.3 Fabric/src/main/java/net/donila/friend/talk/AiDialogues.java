package net.donila.friend.talk;

import com.google.gson.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
public final class AiDialogues implements ModInitializer {
 private static final Map<UUID,UUID> pending=new java.util.concurrent.ConcurrentHashMap<>();
 private static final Set<UUID> optedIn=java.util.concurrent.ConcurrentHashMap.newKeySet();
 private static final Set<UUID> optedOut=java.util.concurrent.ConcurrentHashMap.newKeySet();
 private static final HttpClient CLIENT=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).followRedirects(HttpClient.Redirect.NEVER).build();
 public static final String SYSTEM=BoryaVoice.SYSTEM;
 private static final Set<String> ACTIONS=Set.of("иди","не_ходи","домой","рыбалка","рыбалка_стоп","рыба_отдай","в_шахту","вернуться_из_шахты","follow_close","follow_far","follow_default","погладить","дерево","еды");
 public record Reply(String text,String action){}
 public void onInitialize(){
  QuestionReply.register();
  CriticalSpeech.register();
  net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server->java.util.concurrent.CompletableFuture.runAsync(PortableAi::stop));
  CommandRegistrationCallback.EVENT.register((d,r,e)->d.register(net.minecraft.commands.Commands.literal("borya").then(net.minecraft.commands.Commands.literal("ai")
    .then(net.minecraft.commands.Commands.literal("ask").then(net.minecraft.commands.Commands.argument("вопрос",StringArgumentType.greedyString()).executes(c->ContextChat.ask(c.getSource().getPlayerOrException(),StringArgumentType.getString(c,"вопрос")))))
    .then(net.minecraft.commands.Commands.literal("chat").then(net.minecraft.commands.Commands.literal("on").executes(c->toggle(c.getSource().getPlayerOrException(),true))).then(net.minecraft.commands.Commands.literal("off").executes(c->toggle(c.getSource().getPlayerOrException(),false))))
    .then(net.minecraft.commands.Commands.literal("status").executes(c->tell(c.getSource().getPlayerOrException(),AiSettings.get().ready()?"ИИ настроен. /borya ai chat on — отправлять свой чат модели.":"ИИ не настроен или выключен.")))
    .then(net.minecraft.commands.Commands.literal("reload").requires(s->s.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)).executes(c->{AiSettings.reload();c.getSource().sendSuccess(()->net.minecraft.network.chat.Component.literal("Настройки ИИ перечитаны."),false);return 1;})))));
  CommandRegistrationCallback.EVENT.register((d,r,e)->d.register(net.minecraft.commands.Commands.literal("borya").then(net.minecraft.commands.Commands.literal("ai").then(net.minecraft.commands.Commands.literal("local").requires(src->src.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
   .then(net.minecraft.commands.Commands.literal("install").then(net.minecraft.commands.Commands.argument("model",StringArgumentType.greedyString()).executes(c->localAdmin(c.getSource(),"install",StringArgumentType.getString(c,"model")))))
   .then(net.minecraft.commands.Commands.literal("select").then(net.minecraft.commands.Commands.argument("model",StringArgumentType.greedyString()).executes(c->localAdmin(c.getSource(),"select",StringArgumentType.getString(c,"model")))))
   .then(net.minecraft.commands.Commands.literal("delete").then(net.minecraft.commands.Commands.argument("model",StringArgumentType.greedyString()).executes(c->localAdmin(c.getSource(),"delete",StringArgumentType.getString(c,"model")))))
   .then(net.minecraft.commands.Commands.literal("status").executes(c->localAdmin(c.getSource(),"status","")))
   .then(net.minecraft.commands.Commands.literal("pause").executes(c->localAdmin(c.getSource(),"pause","")))
   .then(net.minecraft.commands.Commands.literal("off").executes(c->localAdmin(c.getSource(),"off","")))
   .then(net.minecraft.commands.Commands.literal("engine").executes(c->localAdmin(c.getSource(),"engine","")))
   .then(net.minecraft.commands.Commands.literal("cpu").executes(c->localAdmin(c.getSource(),"cpu","")))
   .then(net.minecraft.commands.Commands.literal("auto").executes(c->localAdmin(c.getSource(),"auto","")))))));
  net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((h,s)->{var id=h.getPlayer().getUUID();pending.remove(id);ConversationFocus.release(h.getPlayer());optedIn.remove(id);optedOut.remove(id);});
 }
 private static int localAdmin(net.minecraft.commands.CommandSourceStack src,String op,String id){try{switch(op){case "install"->PortableAi.install(id.strip());case "select"->PortableAi.activate(id.strip());case "delete"->PortableAi.delete(id.strip());case "engine"->PortableAi.installEngine();case "pause"->PortableAi.pause();case "off"->{var c=AiSettings.get();AiSettings.save(false,c.url(),c.model(),"");java.util.concurrent.CompletableFuture.runAsync(PortableAi::stop);}case "cpu","auto"->{var o=PortableAi.options();PortableAi.settings(new PortableAi.Options(op,o.threads(),o.context(),o.tokens(),o.idle()));}case "status"->{}default->throw new IllegalArgumentException("Неизвестная операция");}var p=PortableAi.progress();src.sendSuccess(()->net.minecraft.network.chat.Component.literal("Local AI: "+op+" · "+p.message()+(p.percent()>=0?" · "+p.percent()+"%":"")),false);return 1;}catch(Exception e){src.sendSuccess(()->net.minecraft.network.chat.Component.literal("Local AI: "+Objects.requireNonNullElse(e.getMessage(),"Ошибка")),false);return 0;}}
 static boolean chatEnabled(net.minecraft.server.level.ServerPlayer p){UUID id=p.getUUID();return !optedOut.contains(id)&&(optedIn.contains(id)||!(p.level().getServer() instanceof net.minecraft.server.dedicated.DedicatedServer));}
 private static int toggle(net.minecraft.server.level.ServerPlayer p,boolean on){UUID id=p.getUUID();if(on){optedIn.add(id);optedOut.remove(id);}else{optedIn.remove(id);optedOut.add(id);invalidate(p);}return tell(p,on?"Свободный чат включён. Твои сообщения рядом с Борей могут отправляться провайдеру ИИ. /borya ai chat off — выключить.":"Свободный чат выключен. Используй /borya ask для отдельной реплики.");}
 static boolean chatDisabled(net.minecraft.server.level.ServerPlayer p){return optedOut.contains(p.getUUID());}
 static void invalidate(net.minecraft.server.level.ServerPlayer p){pending.remove(p.getUUID());ConversationFocus.release(p);QuestionReply.clear(p);}
 static int request(net.minecraft.server.level.ServerPlayer p,BoryaEntity cat,String question){
  var config=AiSettings.get();if(!config.ready())return tell(p,"ИИ включён, но не настроен. Проверь URL и модель.");
  if(!cat.isAlive()||cat.вОбмороке()||cat.погиб()||cat.isSleeping())return tell(p,"Боря сейчас не может разговаривать.");
  UUID id=p.getUUID();if(pending.size()>=4||pending.containsKey(id))return tell(p,"Дождись ответа Бори, потом продолжим.");
  var style=ReplyStyle.of(p);boolean critical=SpeechTone.critical(cat.getHealth(),false);boolean command=ContextChat.explicitRequest(question);
  var allowed=command?Wheel.dialogueActions(p,cat):Set.<String>of();
  var history=ContextChat.history(p,cat);
  var context=worldTopic(question,history)?situation(cat,p,allowed):ContextChat.rememberedFacts(p,cat);
  if(command)context+="\nДоступные действия: "+allowed;
  String recipe=OfflineRecipes.answer(question);if(recipe!=null)context+="\nСправка о крафте: "+recipe;
  var body=payload(config.model(),context,history,question,config.url().equals(PortableAi.CHAT)||config.url().equals(LocalModels.CHAT));
  int localBudget=config.url().equals(PortableAi.CHAT)||config.url().equals(LocalModels.CHAT)?PortableAi.options().tokens():2048;
  applyStyle(body,style,critical,localBudget);
  if(!ConversationFocus.begin(cat,p))return tell(p,"Сейчас я разговариваю с другим игроком.");
  var world=p.level();var server=world.getServer();UUID target=cat.getUUID(),ticket=UUID.randomUUID();pending.put(id,ticket);
  QuestionReply.send(p,cat,"Думаю",true);
  var last=new java.util.concurrent.atomic.AtomicLong();java.util.function.Consumer<String> preview=t->{long n=System.nanoTime();if(n-last.get()<100_000_000L)return;last.set(n);server.execute(()->{if(ticket.equals(pending.get(id))&&config.equals(AiSettings.get())&&world.getPlayerByUUID(id) instanceof net.minecraft.server.level.ServerPlayer player&&world.getEntity(target) instanceof BoryaEntity speaker&&speaker.distanceToSqr(player)<=144)QuestionReply.styled(player,speaker,style.output(t,critical,localBudget),2);});};
  java.util.concurrent.CompletableFuture<Reply> response;try{if(!config.url().equals(LocalModels.CHAT))body.addProperty("stream",true);response=config.url().equals(PortableAi.CHAT)?PortableAi.connect(config.model()).thenCompose(ep->{try{return transmit(buildPortableRequest(ep,body),preview).whenComplete((a,b)->PortableAi.done());}catch(RuntimeException ex){PortableAi.done();return java.util.concurrent.CompletableFuture.failedFuture(ex);}}):transmit(buildRequest(config,body),preview);}catch(RuntimeException e){pending.remove(id,ticket);ConversationFocus.release(cat);QuestionReply.partial(p,cat,"",3);return tell(p,"Ошибка настроек ИИ.");}
  response.whenComplete((reply,error)->server.execute(()->{
   if(!pending.remove(id,ticket))return;try{if(!AiSettings.get().ready()||!config.equals(AiSettings.get())){if(world.getEntity(target) instanceof BoryaEntity cc)ConversationFocus.release(cc,id);if(world.getPlayerByUUID(id) instanceof net.minecraft.server.level.ServerPlayer pp)QuestionReply.clear(pp);return;}
   if(!(world.getPlayerByUUID(id) instanceof net.minecraft.server.level.ServerPlayer player)){if(world.getEntity(target) instanceof BoryaEntity gone)ConversationFocus.release(gone,id);return;}
   if(error!=null||reply==null){QuestionReply.clear(player);if(world.getEntity(target) instanceof BoryaEntity b){ConversationFocus.release(b,id);QuestionReply.styled(player,b,ApiConnection.explain(error),0);}else tell(player,ApiConnection.explain(error));return;}
   if(!(world.getEntity(target) instanceof BoryaEntity speaker)||!speaker.isAlive()||speaker.isSleeping()||speaker.вОбмороке()||speaker.погиб()||speaker.distanceToSqr(player)>144||!player.hasLineOfSight(speaker)||!speaker.allowsCompanionUse(player)){if(world.getEntity(target) instanceof BoryaEntity cc)ConversationFocus.release(cc,id);QuestionReply.clear(player);return;}
   String text=style.output(reply.text(),critical,localBudget);
   if(command&&!reply.action().equals("none")){
    ConversationFocus.release(speaker,id);
    boolean ok=allowed.contains(reply.action())&&Wheel.dialogueAction(player,speaker,reply.action());
    if(!ok)text=style.shorten("Сейчас у меня не получается это сделать. Проверь доступные действия в R.");
   }else ConversationFocus.finish(speaker,player,text);ContextChat.remember(player,speaker,question,text);QuestionReply.styled(player,speaker,text,0);
   }catch(RuntimeException failure){
    if(world.getEntity(target) instanceof BoryaEntity cc)ConversationFocus.release(cc,id);
    net.donila.friend.McFriend.LOGGER.warn("Боря: ошибка завершения диалога",failure);
    if(world.getPlayerByUUID(id) instanceof net.minecraft.server.level.ServerPlayer pp){QuestionReply.clear(pp);tell(pp,"Не получилось завершить разговор. Попробуй ещё раз.");}
   }
  }));return 1;
 }
 static void applyStyle(JsonObject body,ReplyStyle style,boolean critical){applyStyle(body,style,critical,2048);}
 static void applyStyle(JsonObject body,ReplyStyle style,boolean critical,int localBudget){
  int budget=Math.min(localBudget,style.tokenLimit());body.addProperty("max_tokens",budget);
  String rules=style.prompt(critical,localBudget);var sys=body.getAsJsonArray("messages").get(0).getAsJsonObject();sys.addProperty("content",sys.get("content").getAsString()+rules);body.addProperty("borya_style",rules);}
 static HttpRequest buildPortableRequest(PortableAi.Endpoint ep,JsonObject body){var opt=PortableAi.options();body.remove("borya_style");body.addProperty("max_tokens",Math.min(body.get("max_tokens").getAsInt(),opt.context()/3));if(opt.context()<=2048){var old=body.getAsJsonArray("messages");var compact=new JsonArray();compact.add(old.get(0));if(old.size()>2){for(int i=Math.max(1,old.size()-(opt.context()>=2048?7:3));i<old.size()-1;i++){var turn=old.get(i).getAsJsonObject();compact.add(message(turn.get("role").getAsString(),DialogueHistory.clean(turn.get("content").getAsString(),opt.context()>=2048?280:130)));}}compact.add(old.get(old.size()-1));body.add("messages",compact);}return HttpRequest.newBuilder(URI.create(ep.url())).header("Content-Type","application/json").header("Authorization","Bearer "+ep.token()).timeout(Duration.ofSeconds(240)).POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();}
 static HttpRequest buildRequest(AiSettings.Config config,JsonObject body){body.remove("borya_style");boolean local=config.url().equals(LocalModels.CHAT);if(!local)return ApiConnection.request(config,body);var b=HttpRequest.newBuilder(URI.create(local?LocalModels.BASE+"/api/chat":config.url())).header("Content-Type","application/json").timeout(Duration.ofSeconds(local?150:45));if(!local&&!config.key().isBlank())b.header("Authorization","Bearer "+config.key());if(local){var nativeBody=new JsonObject();nativeBody.add("model",body.get("model"));nativeBody.addProperty("stream",false);nativeBody.addProperty("format","json");nativeBody.addProperty("keep_alive","2m");var options=new JsonObject();options.addProperty("num_ctx",PortableAi.options().context());options.addProperty("num_predict",Math.min(body.get("max_tokens").getAsInt(),PortableAi.options().context()/3));options.addProperty("num_thread",PortableAi.options().threads());if(PortableAi.options().device().equals("cpu"))options.addProperty("num_gpu",0);options.addProperty("temperature",0.8);nativeBody.add("options",options);var original=body.getAsJsonArray("messages");var messages=new JsonArray();messages.add(original.get(0));int start=1;for(int i=start;i<original.size()-1;i++){var m=original.get(i).getAsJsonObject();messages.add(message(m.get("role").getAsString(),DialogueHistory.clean(m.get("content").getAsString(),240)));}messages.add(original.get(original.size()-1));nativeBody.add("messages",messages);body=nativeBody;}return b.POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();}
 private static Reply failStatus(int status){throw new ApiConnection.Failure(ApiConnection.status(status));}
 static java.util.concurrent.CompletableFuture<Reply> transmit(HttpRequest req){
   var future=CLIENT.sendAsync(req,info->new LimitedBody());
   return future.thenApply(response->response.statusCode()==200?parse(new String(response.body(),java.nio.charset.StandardCharsets.UTF_8)):failStatus(response.statusCode())).orTimeout(req.uri().toString().equals(LocalModels.BASE+"/api/chat")?155:req.timeout().orElse(Duration.ofSeconds(45)).toSeconds()+5,TimeUnit.SECONDS).whenComplete((r,e)->{if(e!=null)future.cancel(true);});
 }
 static java.util.concurrent.CompletableFuture<Reply> transmit(HttpRequest req,java.util.function.Consumer<String> preview){
  var future=CLIENT.sendAsync(req,HttpResponse.BodyHandlers.ofInputStream());
  return future.thenApplyAsync(response->{try(var in=response.body()){
   if(response.statusCode()!=200)throw new ApiConnection.Failure(ApiConnection.status(response.statusCode()));
   var expired=new java.util.concurrent.atomic.AtomicBoolean();
   var timeout=java.util.concurrent.CompletableFuture.runAsync(()->{
    expired.set(true);try{in.close();}catch(java.io.IOException ignored){}
   },java.util.concurrent.CompletableFuture.delayedExecutor(req.timeout().orElse(Duration.ofSeconds(45)).toSeconds(),TimeUnit.SECONDS));
   try {
   String type=response.headers().firstValue("Content-Type").orElse("");
   if(!type.toLowerCase(Locale.ROOT).contains("text/event-stream")){
     byte[] data=in.readNBytes(65537);
     return data.length>65536?null:parse(new String(data,java.nio.charset.StandardCharsets.UTF_8));
   }
   var stream=new ReplyStream(preview);var buf=new java.io.BufferedReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8));String line;int total=0;
   try {
    while((line=readEventLine(buf))!=null){
     total+=line.length()+1;
     if(total>262144)throw new ApiConnection.Failure("Поток ответа ИИ превысил допустимый размер.");
     if(line.strip().equals("data: [DONE]"))break;
     stream.event(line);
    }
   } catch(java.io.IOException interrupted) {
    String partial=ReplyStream.partial(stream.content());
    if(!partial.isBlank())return new Reply(partial.endsWith("…")?partial:partial+"…","none");
    throw interrupted;
   }
   return decodeStream(stream);
   } catch(java.io.IOException io) {
    if(expired.get())throw new java.net.http.HttpTimeoutException("AI response body timed out");
    throw io;
   } finally {timeout.cancel(false);}
  }catch(Exception e){throw new java.util.concurrent.CompletionException(e);}}).orTimeout(req.timeout().orElse(Duration.ofSeconds(45)).toSeconds()+5,TimeUnit.SECONDS);
 }
 private static Reply decodeStream(ReplyStream stream){
  Reply reply=parse(stream.response());
  if(reply!=null)return reply;
  String partial=ReplyStream.partial(stream.content());
  return partial.isBlank()?null:new Reply(partial,"none");
 }
 private static String readEventLine(java.io.Reader in)throws java.io.IOException{var line=new StringBuilder();int ch;while((ch=in.read())!=-1){if(ch=='\n')return line.toString();if(ch=='\r')continue;if(line.length()>=65536)throw new ApiConnection.Failure("Событие в потоке ИИ превысило допустимый размер.");line.append((char)ch);}return line.isEmpty()?null:line.toString();}
 private static final class LimitedBody implements HttpResponse.BodySubscriber<byte[]> {
   private final java.util.concurrent.CompletableFuture<byte[]> result=new java.util.concurrent.CompletableFuture<>();private final java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();private java.util.concurrent.Flow.Subscription subscription;
   public java.util.concurrent.CompletionStage<byte[]> getBody(){return result;}
   public void onSubscribe(java.util.concurrent.Flow.Subscription s){subscription=s;s.request(1);}
   public void onNext(java.util.List<java.nio.ByteBuffer> buffers){for(var b:buffers){if(b.remaining()>65536-bytes.size()){subscription.cancel();result.completeExceptionally(new java.io.IOException("AI response too large"));return;}byte[] v=new byte[b.remaining()];b.get(v);bytes.writeBytes(v);}subscription.request(1);}
   public void onError(Throwable error){result.completeExceptionally(error);}
   public void onComplete(){result.complete(bytes.toByteArray());}
 }
 static boolean worldTopic(String question,DialogueHistory history){
  var pattern=java.util.regex.Pattern.compile(
     "(?iuU)\\b(?:видишь|смотришь|видно|занят|делаешь|дождь|темно|светло|здоровье|устал|голоден|рыбачишь|где ты)\\b");
  String current=ContextMind.normalize(question);
  if(pattern.matcher(current).find())return true;
  if(!current.matches("(а )?(сейчас|теперь|тут|уже|что еще)( .{0,12})?"))return false;
  var recent=history.recent();
  return !recent.isEmpty()&&pattern.matcher(recent.getLast().user()).find();
 }
 static JsonObject payload(String model,String context,DialogueHistory history,String question){
  return payload(model, context, history, question, false);
 }
 static JsonObject payload(String model,String context,DialogueHistory history,String question,boolean local){
  var body=new JsonObject();
  body.addProperty("model",model);
  body.addProperty("max_tokens",768);
  body.addProperty("temperature",0.65);
  var messages=new JsonArray();
  boolean command=ContextChat.explicitRequest(question);
  String actions = command
     ? "\nВыбери action из строки «Доступные действия» в [Сведения], только если он выполняет просьбу. "
       + "Понимай «шагай за мной» как иди, «займись удочкой» как рыбалка. "
       + "При отсутствии подходящего действия верни action=none и не обещай выполнить просьбу."
     : "\nДля этой беседы action=none.";
  String base = local && PortableAi.options().context() <= 2048 ? BoryaVoice.COMPACT : SYSTEM;
  messages.add(message("system",base+modelPrompt(model)+actions+
    "\n[Сведения] дают контекст. Просьба игрока начинается после [Игрок]."));
  var turns=local?history.relevant(question,PortableAi.options().context()<=2048?3:6,0):history.relevant(question);
  for(var t:turns){
   messages.add(message("user",t.user()));
   messages.add(message("assistant",t.assistant()));
  }
  messages.add(message("user",context.isBlank()?question:"[Сведения] "+context+"\n[Игрок] "+question));
  body.add("messages",messages);
  return body;
 }
 static String modelPrompt(String model){if(model.toLowerCase(Locale.ROOT).contains("deepseek"))return "\nПрофиль DeepSeek: только живая реплика, не отчёт и не размышления. Используй данные только по вопросу. Не произноси числа, расстояния, шкалы или время в тиках без прямой просьбы. Не начинай с пересказа обстановки. :) :( :D допустимы изредка. JSON reply/action.";return switch(model){
  case "qwen2.5:0.5b", "qwen2.5:1.5b" -> "\nПрофиль CPU: соблюдай размер ответа, заданный игроком. Только JSON reply и action. Не копируй мат игрока автоматически. Не додумывай факты.";
  case "qwen2.5:3b" -> "\nПрофиль: короткий разговорный русский, без канцелярита. Понимай сокращения и игровой жаргон. Сначала отвечай по сути, затем при необходимости одна живая реплика. JSON строго с двумя полями.";
  case "qwen2.5:7b" -> "\nПрофиль: поддерживай связный диалог, отсылки к недавним событиям и разнообразные формулировки. Для сложного вопроса дай несколько ясных шагов. Не добавляй вымышленных фактов ради роли.";
  case "gemma2:2b" -> "\nПрофиль: развивай мысль в пределах выбранной длины. Два поля JSON: reply (ответ на языке игрока), action (none, кроме явной игровой просьбы). Не пиши рассуждения, приветствие в каждом ответе или дополнительные поля.";
  case "llama3.2:1b", "llama3.2:3b" -> "\nПрофиль: если игрок пишет по-русски, весь ответ по-русски, не переводить собственные фразы на английский. Живой характер кота, понятные игровые термины. Не повторяй вопрос. Только JSON.";
  default -> "";
 };}
 static JsonObject message(String role,String text){var o=new JsonObject();o.addProperty("role",role);o.addProperty("content",text);return o;}
 static Reply parse(String response){try{var root=JsonParser.parseString(response).getAsJsonObject();String content=ApiConnection.content(root).strip();content=ReplyStream.finalContent(content);if(content.startsWith("```")){content=content.replaceFirst("^```(?:json)?\\s*","").replaceFirst("\\s*```$","");}if(!content.startsWith("{")&&!content.startsWith("[")&&!content.isBlank()){return new Reply(DialogueHistory.clean(content,1000),"none");}var obj=JsonParser.parseString(content).getAsJsonObject();String text=DialogueHistory.clean(obj.get("reply").getAsString(),1000),action=obj.has("action")?obj.get("action").getAsString():"none";if(text.isBlank())return null;return new Reply(text,ACTIONS.contains(action)?action:"none");}catch(RuntimeException ex){
   try{
    var root=JsonParser.parseString(response).getAsJsonObject();
    String partial=ReplyStream.partial(ApiConnection.content(root));
    return partial.isBlank()?null:new Reply(partial,"none");
   }catch(RuntimeException malformed){return null;}
  }}
 private static String situation(BoryaEntity cat,net.minecraft.server.level.ServerPlayer p,Set<String> allowed){
  var world=cat.level();var hit=cat.pick(24,1F,false);var look=cat.getLookAngle();long day=Math.floorMod(world.getOverworldClockTime(),24000L);boolean night=day>=13000&&day<=23000;boolean rain=world.isRaining();boolean openSky=world.canSeeSky(net.minecraft.core.BlockPos.containing(cat.getEyePosition()));boolean overworld=world.dimension().equals(net.minecraft.world.level.Level.OVERWORLD);
  String seen="ничего конкретного не различаю";if(hit instanceof net.minecraft.world.phys.BlockHitResult b&&hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK){var block=world.getBlockState(b.getBlockPos()).getBlock();seen=BoryaVoice.blockName(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(block.asItem()).toString());}else if(openSky&&look.y>.45&&overworld)seen=night&&!rain?"открытое ночное небо":"открытое небо";
  double friendship=cat.meters().value("отношения");String task=cat.tasks().now();if(task.equals("—")||task.equalsIgnoreCase("nothing to do"))task="ничем особенным не занят";
  var diary=new StringBuilder();int count=0;for(var entry:cat.diary().all(world.getGameTime())){if(count++>=3)break;diary.append(DialogueHistory.clean(entry.what(),80)).append("; ");}
  return "Отношение к игроку: "+(cat.злится()?"обижен или зол":friendship>=8?"очень близкий друг":friendship<4?"пока мало доверяю":"приятель")+"; занятие до вопроса: "+task+"; вижу: "+seen+"; "+(overworld?BoryaVoice.timeOfDay(day):"другое измерение: "+world.dimension().identifier())+"; "+(rain?"идёт дождь":"дождя нет")+"; "+BoryaVoice.needs(cat.getHealth(),cat.getMaxHealth(),cat.meters().value("сытость"),cat.meters().value("энергия"),cat.meters().value("желание внимания"))+"; "+(cat.switched("ходить за мной")?"следую за игроком":"свободно занимаюсь делами")+"; события (только если уместны): "+diary+"; "+ContextChat.rememberedFacts(p,cat)+"; допустимые действия="+allowed;
 }
 private static int tell(net.minecraft.server.level.ServerPlayer p,String text){p.sendSystemMessage(net.minecraft.network.chat.Component.literal("[Боря] "+text));return 1;}
}
