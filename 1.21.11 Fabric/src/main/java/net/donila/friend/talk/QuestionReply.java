package net.donila.friend.talk;
import net.minecraft.*;
import net.minecraft.class_8710.class_9154;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.networking.v1.*;
/** Private replies, separate from ambient speech. Only the requesting player receives it. */
public record QuestionReply(int entity,String message,int phase) implements class_8710 {
 public QuestionReply(int entity,String message,boolean thinking){this(entity,message,thinking?1:0);}
 public boolean thinking(){return phase==1;}
 public static final class_9154<QuestionReply> TYPE=new class_9154<>(McFriend.id("question_reply_v2"));
 public static final class_9139<class_2540,QuestionReply> CODEC=class_8710.method_56484(QuestionReply::write,QuestionReply::read);
 public class_9154<? extends class_8710> method_56479(){return TYPE;}
 private void write(class_2540 b){b.method_10804(entity);b.method_10814(message);b.method_10804(phase);}
 private static QuestionReply read(class_2540 b){return new QuestionReply(b.method_10816(),b.method_19772(),b.method_10816());}
 public static void register(){ReplyStyle.register();PayloadTypeRegistry.playS2C().register(TYPE,CODEC);}
 public static void styled(class_3222 p,BoryaEntity c,String safe,int phase){if(safe.length()>1000)safe=safe.substring(0,1000);if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(c.method_5628(),safe,phase));else if(phase==0)p.method_64398(class_2561.method_43470("Боря: "+safe));}
 public static void clear(class_3222 p){if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(-1,"",3));}
 public static void partial(class_3222 p,BoryaEntity c,String text,int phase){if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(c.method_5628(),SpeechTone.filter(text,false),phase));}
 public static void send(class_3222 p,BoryaEntity c,String text,boolean thinking){String safe=thinking?text:ReplyStyle.of(p).output(text,SpeechTone.critical(c.method_6032(),false));if(safe.length()>1000)safe=safe.substring(0,1000);if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(c.method_5628(),safe,thinking));else if(!thinking)p.method_64398(class_2561.method_43470("Боря: "+safe));}
}
