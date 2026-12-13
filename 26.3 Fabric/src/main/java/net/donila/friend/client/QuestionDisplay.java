package net.donila.friend.client;
import java.nio.file.*;
import java.util.*;
import net.donila.friend.talk.QuestionReply;
import net.donila.friend.talk.ReplyStyle;
import net.donila.friend.talk.Sounds;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
/** One private output destination; ambient speech uses its independent settings. */
public final class QuestionDisplay {
 public enum Place { CHAT("В чате Minecraft"), HOTBAR("Над хотбаром"), HEAD("Над головой Бори"); public final String label;Place(String l){label=l;} }
 public record Prefs(Place place,boolean typing,boolean sound,boolean thinking,ReplyStyle style){public Prefs(Place place,boolean typing,boolean sound,boolean thinking,boolean rare){this(place,typing,sound,thinking,new ReplyStyle(1,rare?1:0,true));}public boolean rare(){return style.intensity()>0;}}
 private static Prefs prefs=new Prefs(Place.CHAT,true,true,false,true);
 private static String text="";private static int entity=-1;private static long start,end;private static boolean waiting,streaming,finished;private static int shownCount;private static long lastStep,lastChat;private static net.minecraft.client.multiplayer.chat.GuiMessage temp;private static String chatText="";
 private static Path file(){return FabricLoader.getInstance().getConfigDir().resolve("mcfriend-question-display.properties");}
 public static Prefs prefs(){return prefs;}
 public static void save(Prefs p){prefs=p;clear();Properties props=new Properties();props.setProperty("place",p.place.name());props.setProperty("typing",""+p.typing);props.setProperty("sound",""+p.sound);props.setProperty("thinking",""+p.thinking);props.setProperty("thinkingVersion","2");props.setProperty("rare",""+p.rare());props.setProperty("length",""+p.style.length());props.setProperty("intensity",""+p.style.intensity());props.setProperty("censor",""+p.style.censor());sync();try{Files.createDirectories(file().getParent());try(var out=Files.newOutputStream(file())){props.store(out,"Borya question answers only");}}catch(Exception e){net.donila.friend.McFriend.LOGGER.warn("Cannot save question display",e);}}
 public static void register(){Properties p=new Properties();try(var in=Files.newInputStream(file())){p.load(in);Place place;try{place=Place.valueOf(p.getProperty("place","CHAT"));}catch(IllegalArgumentException oldStory){place=Place.CHAT;}prefs=new Prefs(place,Boolean.parseBoolean(p.getProperty("typing","true")),Boolean.parseBoolean(p.getProperty("sound","true")),"2".equals(p.getProperty("thinkingVersion"))&&Boolean.parseBoolean(p.getProperty("thinking","false")),new ReplyStyle(Integer.parseInt(p.getProperty("length","1")),Integer.parseInt(p.getProperty("intensity",Boolean.parseBoolean(p.getProperty("rare","true"))?"1":"0")),Boolean.parseBoolean(p.getProperty("censor","true"))));}catch(Exception ignored){}ClientPlayNetworking.registerGlobalReceiver(QuestionReply.TYPE,(packet,ctx)->ctx.client().execute(()->accept(packet,ctx.client())));ClientPlayConnectionEvents.JOIN.register((h,sender,c)->sync());ClientPlayConnectionEvents.DISCONNECT.register((h,c)->clear());HudElementRegistry.attachElementAfter(net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CHAT, net.donila.friend.McFriend.id("reply_progress"), (g,t)->draw(g));}
 private static void sync(){if(ClientPlayNetworking.canSend(ReplyStyle.TYPE))ClientPlayNetworking.send(prefs.style());}
 private static void removeChat(){var c=net.minecraft.client.Minecraft.getInstance();if(temp!=null&&c.gui!=null){var access=(net.donila.friend.client.mixin.ChatLinesAccess)c.gui.hud.getChat();if(access.borya$messages().remove(temp))access.borya$refresh();}temp=null;chatText="";}
 private static void clear(){removeChat();text="";entity=-1;waiting=false;streaming=false;finished=false;shownCount=0;end=0;}
 private static void accept(QuestionReply q,net.minecraft.client.Minecraft client){if(client.player==null||client.level==null)return;if(q.phase()==3){clear();return;}long now=net.minecraft.util.Util.getMillis();if(q.thinking()){if(finished&&prefs.place==Place.CHAT&&!text.isBlank()){removeChat();client.gui.hud.getChat().addClientSystemMessage(net.minecraft.network.chat.Component.literal("Боря: "+text));}clear();if(!prefs.thinking)return;text="Думаю";waiting=true;start=lastStep=now;end=now+250000;entity=q.entity();return;}
  String line=q.message();boolean continuation=entity==q.entity()&&(waiting||streaming);if(!continuation){clear();start=now;lastStep=now;}else if(waiting){start=now;lastStep=now;shownCount=0;}
  waiting=false;streaming=q.phase()==2;finished=!streaming;text=line;entity=q.entity();shownCount=Math.min(shownCount,text.length());end=now+(streaming?250000:Math.clamp(line.length()*75L+4500,6000,45000));if(!prefs.typing)shownCount=text.length();if(finished&&prefs.sound){var e=client.level.getEntity(q.entity());if(e!=null)Sounds.мяу(e,"спокойно");}}
 private static void tick(){long now=net.minecraft.util.Util.getMillis();if(!active()){if(temp!=null||waiting||streaming)clear();return;}if(!waiting){if(!prefs.typing)shownCount=text.length();else if(now-lastStep>=12){shownCount=Math.min(text.length(),shownCount+(int)Math.min(40,(now-lastStep)/12));lastStep=now;}}if(prefs.place!=Place.CHAT)return;var c=net.minecraft.client.Minecraft.getInstance();if(c.gui==null)return;var chat=c.gui.hud.getChat();if(finished&&shownCount>=text.length()){removeChat();chat.addClientSystemMessage(net.minecraft.network.chat.Component.literal("Боря: "+text));text="";end=0;return;}if(now-lastChat<95)return;lastChat=now;String current=waiting?"Боря: Думаю "+dotGlyphs():"Боря: "+visible();if(current.equals(chatText))return;var access=(net.donila.friend.client.mixin.ChatLinesAccess)chat;var lines=access.borya$messages();if(temp!=null)lines.remove(temp);temp=new net.minecraft.client.multiplayer.chat.GuiMessage(c.gui.hud.getGuiTicks(),waiting?thinkingText("Боря: "):net.minecraft.network.chat.Component.literal(current),null,net.minecraft.client.multiplayer.chat.GuiMessageSource.SYSTEM_CLIENT,null);lines.add(0,temp);while(lines.size()>100)lines.remove(lines.size()-1);chatText=current;access.borya$refresh();}
 static String dotGlyphs(){StringBuilder b=new StringBuilder();for(int i=0;i<3;i++){int level=(int)Math.round(2+2*Math.sin(net.minecraft.util.Util.getMillis()/130.0-i*1.2));b.append((char)(0xe000+level));}return b.toString();}
 static net.minecraft.network.chat.Component thinkingText(String prefix){return net.minecraft.network.chat.Component.literal(prefix+"Думаю ").append(net.minecraft.network.chat.Component.literal(dotGlyphs()).withStyle(style->style.withFont(new net.minecraft.network.chat.FontDescription.Resource(net.donila.friend.McFriend.id("thinking_dots")))));}
 static boolean headWaiting(int id){return owns(id)&&prefs.place==Place.HEAD&&waiting;}
 static String dots(){int phase=(int)(net.minecraft.util.Util.getMillis()/140%6);StringBuilder b=new StringBuilder();for(int i=0;i<3;i++){int v=Math.floorMod(phase-i,6);b.append(v==0||v==1?'˙':v==2||v==5?'·':'.');}return b.toString();}
 static void drawThinking(net.minecraft.client.gui.GuiGraphicsExtractor g,net.minecraft.client.gui.Font f,int center,int y,int color){String label="Думаю";int width=f.width(label)+18,x=center-width/2;g.text(f,label,x,y,color,true);for(int i=0;i<3;i++){int dy=(int)Math.round(2.5*Math.sin(net.minecraft.util.Util.getMillis()/130.0-i*1.2));g.fill(x+f.width(label)+4+i*4,y+6-dy,x+f.width(label)+6+i*4,y+8-dy,color);}}
 public static boolean active(){return !text.isBlank()&&net.minecraft.util.Util.getMillis()<end;}
 static boolean owns(int id){return active()&&id==entity;}
 private static String visible(){if(waiting)return "Думаю "+dots();int n=Math.min(shownCount,text.length());if(n>0&&n<text.length()&&Character.isHighSurrogate(text.charAt(n-1)))n--;return text.substring(0,n);}
 public static String head(int id){return owns(id)&&prefs.place==Place.HEAD?visible():null;}
 static int headPage(int pages){return page(net.minecraft.util.Util.getMillis()-start,end-start,pages);}
 static String completeHead(){return waiting?visible():text;}
 /** Stable pagination based on full text, preventing layout jumps while typing. */
 static int page(long elapsed,long duration,int pages){return (int)Math.clamp(elapsed/Math.max(1,duration/Math.max(1,pages)),0,Math.max(0,pages-1));}
 private static void draw(net.minecraft.client.gui.GuiGraphicsExtractor g){
  tick();var c=net.minecraft.client.Minecraft.getInstance();
  if(!active()||c.player==null||c.level==null)return;
  if(prefs.place==Place.HEAD||prefs.place==Place.CHAT)return;
  int W=g.guiWidth(),H=g.guiHeight();if(W<80||H<108)return;
  int w=Math.min(W-24,420),header=0;
  int bottom=Math.max(header+22,H-82),x=(W-w)/2;var f=c.font;
  if(waiting){drawThinking(g,f,W/2,bottom-15,0xFFFFD681);return;}
  String prefix=header==0?"Боря: ":"";
  var full=f.split(net.minecraft.network.chat.Component.literal(prefix+text),w-28);
  var shown=f.split(net.minecraft.network.chat.Component.literal(prefix+visible()),w-28);
  int rows=Math.max(1,(bottom-header-16)/11);rows=Math.min(8,rows);
  int pages=Math.max(1,(full.size()+rows-1)/rows),page=page(net.minecraft.util.Util.getMillis()-start,end-start,pages);
  int from=page*rows,count=Math.min(rows,full.size()-from);if(count<=0)return;
  int top=bottom-header-count*11-10;
  if(header>0){
   BoryaUi.panel(g,x,top,x+w,bottom,0xE51C1713,0xFF94734C);
   g.fill(x+5,top+4,x+w-5,top+5,0xFFCCAA72);
   BoryaUi.portrait(g,x+9,top+7,22);
   g.text(f,"БОРЯ",x+39,top+8,0xFFFFD58B,false);
   g.text(f,"говорит",x+39,top+19,0xFFB8A38B,false);
   if(pages>1)g.text(f,(page+1)+" / "+pages,x+w-42,top+13,0xFFE8D4B7,false);
   g.fill(x+8,top+header-3,x+w-8,top+header-2,0xFF6D5741);
  }
  for(int i=0;i<count&&from+i<shown.size();i++){
   var line=shown.get(from+i);
   int tx=header==0?x+(w-f.width(line))/2:x+14;
   g.text(f,line,tx,top+header+4+i*11,0xFFFFF1DE,true);
  }
 }
}
