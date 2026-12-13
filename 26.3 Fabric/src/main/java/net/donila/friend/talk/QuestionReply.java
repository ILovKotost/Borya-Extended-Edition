package net.donila.friend.talk;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.networking.v1.*;
/** Private replies, separate from ambient speech. Only the requesting player receives it. */
public record QuestionReply(int entity,String message,int phase) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
 public QuestionReply(int entity,String message,boolean thinking){this(entity,message,thinking?1:0);}
 public boolean thinking(){return phase==1;}
 public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<QuestionReply> TYPE=new net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<>(McFriend.id("question_reply_v2"));
 public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf,QuestionReply> CODEC=net.minecraft.network.protocol.common.custom.CustomPacketPayload.codec(QuestionReply::write,QuestionReply::read);
 public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type(){return TYPE;}
 private void write(net.minecraft.network.FriendlyByteBuf b){b.writeVarInt(entity);b.writeUtf(message);b.writeVarInt(phase);}
 private static QuestionReply read(net.minecraft.network.FriendlyByteBuf b){return new QuestionReply(b.readVarInt(),b.readUtf(),b.readVarInt());}
 public static void register(){ReplyStyle.register();PayloadTypeRegistry.clientboundPlay().register(TYPE,CODEC);}
 public static void styled(net.minecraft.server.level.ServerPlayer p,BoryaEntity c,String safe,int phase){if(safe.length()>1000)safe=safe.substring(0,1000);if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(c.getId(),safe,phase));else if(phase==0)p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: "+safe));}
 public static void clear(net.minecraft.server.level.ServerPlayer p){if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(-1,"",3));}
 public static void partial(net.minecraft.server.level.ServerPlayer p,BoryaEntity c,String text,int phase){if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(c.getId(),SpeechTone.filter(text,false),phase));}
 public static void send(net.minecraft.server.level.ServerPlayer p,BoryaEntity c,String text,boolean thinking){String safe=thinking?text:ReplyStyle.of(p).output(text,SpeechTone.critical(c.getHealth(),false));if(safe.length()>1000)safe=safe.substring(0,1000);if(ServerPlayNetworking.canSend(p,TYPE))ServerPlayNetworking.send(p,new QuestionReply(c.getId(),safe,thinking));else if(!thinking)p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: "+safe));}
}
