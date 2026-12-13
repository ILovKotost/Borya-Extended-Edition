package net.donila.friend.talk;
import java.util.*;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.networking.v1.*;
/** Per-player reply preferences, transmitted only to the server of the current game. */
public record ReplyStyle(int length,int intensity,boolean censor) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
 public static final ReplyStyle DEFAULT=new ReplyStyle(1,1,true);
 public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<ReplyStyle> TYPE=new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(McFriend.id("reply_style"));
 public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf,ReplyStyle> CODEC=net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(ReplyStyle::write,ReplyStyle::read);
 private static final Map<UUID,ReplyStyle> styles=new HashMap<>();
 public ReplyStyle {length=Math.clamp(length,0,3);intensity=Math.clamp(intensity,0,3);}
 public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type(){return TYPE;}
 private void write(net.minecraft.network.FriendlyByteBuf b){b.writeVarInt(length);b.writeVarInt(intensity);b.writeBoolean(censor);}
 private static ReplyStyle read(net.minecraft.network.FriendlyByteBuf b){return new ReplyStyle(b.readVarInt(),b.readVarInt(),b.readBoolean());}
 public static void register(){PayloadTypeRegistry.serverboundPlay().register(TYPE,CODEC);ServerPlayNetworking.registerGlobalReceiver(TYPE,(q,c)->c.server().execute(()->styles.put(c.player().getUUID(),q)));ServerPlayConnectionEvents.DISCONNECT.register((h,s)->styles.remove(h.getPlayer().getUUID()));net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(s->styles.clear());}
 public static ReplyStyle of(net.minecraft.server.level.ServerPlayer p){return of(p.getUUID());}
 public static ReplyStyle of(java.util.UUID player){return player==null?DEFAULT:styles.getOrDefault(player,DEFAULT);}
 public int limit(){return switch(length){case 0->80;case 1->200;case 2->460;default->1000;};}
 public int tokenLimit(){return switch(length){case 0->128;case 1->256;case 2->512;default->2048;};}
 int limit(int budget){return Math.min(limit(),Math.max(40,budget*5/4));}
 public String prompt(boolean critical){return prompt(critical,2048);}
 public String prompt(boolean critical,int budget){
  String goal=switch(length){
   case 0->"дай одну короткую фразу";
   case 1->"дай 1–2 предложения";
   case 2->"развей мысль и добавь пример или пояснение, если это уместно";
   default->"на содержательный вопрос дай развернутый ответ с пояснениями, несколькими деталями или примерами";
  };
  return "\nВыбранная длина: "+goal+"; предел — "+limit(budget)+" символов. "+
   switch(intensity){case 0->"Мат запрещён.";case 1->critical?"Только в критической опасности допустимо одно редкое эмоциональное ругательство без оскорблений.":"В обычном разговоре без мата.";case 2->"По ситуации можно употребить одно естественное эмоциональное ругательство, если оно действительно подходит.";default->"Режим «Много мата (по ситуации)»: не избегай мата искусственно; по ситуации допустимы до трёх естественных эмоциональных ругательств, но не оскорбляй игрока.";}
   +(censor?" Цензура включена: скрывай разрешённые ругательства звёздочками.":" Цензура выключена: разрешённые ругательства пиши полностью.")+" Не копируй мат игрока автоматически, но и не заменяй разрешённые слова эвфемизмами без причины. Настройка — разрешение, а не обязанность ругаться. "
   +"СТРОГО ОСТАВАЙСЯ БОРЕЙ: никогда не описывай себя как помощника, спутника, ИИ или персонажа в виртуальном/игровом мире. Не говори «в мире Minecraft», «в этой игре», «так в Minecraft нельзя». "
   +"Поддерживай свободную беседу на любую тему. Если игрок спрашивает о космосе, музыке, фильмах, чувствах, шутках или просит рассказать историю — отвечай именно на эту тему, не переключай на добычу, шахту, дерево или другие игровые дела. "
   +"Пример: «Поговорим о космосе?» — «Давай! Меня завораживает, сколько там звёзд и планет. Интересно, что скрывается за самыми дальними из них». Не добавляй после ответа предложение пойти добывать ресурсы.";
 }
 private static final java.util.regex.Pattern SPEECH_SAMPLE = java.util.regex.Pattern.compile(
  "(?iu)^(?:боря[,! ]+)?(?:скажи|произнеси|покажи) (?:мне )?(?:один |любой |ж[её]сткий |крепкий )?(?:мат|ругательство|матерное слово)[.!? ]*$");
 String sample(String question, boolean critical) {
  if (!SPEECH_SAMPLE.matcher(question.strip()).matches()) return null;
  if (intensity == 0) return "У меня сейчас режим без мата.";
  if (intensity == 1 && !critical) return "Я ругаюсь только в опасности. В настройках можно выбрать более свободную речь.";
  return "Блять! Ух, аж легче стало.";
 }
 public String shorten(String s){return shorten(s,limit());}
 private static String shorten(String s,int limit){
  if(s.length()<=limit)return s;
  int end=limit-1,sentence=-1;
  for(int i=end*3/4;i<end;i++)if(".!?".indexOf(s.charAt(i))>=0)sentence=i+1;
  if(sentence>0)return s.substring(0,sentence).strip();
  while(end>0&&!Character.isWhitespace(s.charAt(end)))end--;
  if(end<limit/2)end=limit-1;
  if(Character.isHighSurrogate(s.charAt(end-1)))end--;
  return s.substring(0,end).stripTrailing()+"…";
 }
 public String output(String s,boolean critical){return output(s,critical,2048);}
 public String output(String s,boolean critical,int budget){String clean=AiTextSanitizer.clean(s);if(clean.isBlank())clean=AiTextSanitizer.fallback();return shorten(SpeechTone.filter(clean,this,critical),limit(budget));}
}
