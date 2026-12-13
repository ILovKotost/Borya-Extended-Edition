package net.donila.friend.client;
import java.util.*;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.*;
public final class ServerSkinTextures {
 private record Entry(class_2487 state,class_2960 texture){}
 private static final Map<UUID,Entry> cache=new LinkedHashMap<>(16,.75f,true);
 private static final class_2960 DEFAULT=net.donila.friend.McFriend.id("textures/entity/borya2.png");
 private ServerSkinTextures(){}
 public static class_2960 get(BoryaEntity b){var state=b.serverAppearance();var key=b.method_5667();var old=cache.get(key);if(old!=null&&old.state==state)return old.texture;var manager=class_310.method_1551().method_1531();if(old!=null&&old.texture!=DEFAULT)manager.method_4615(old.texture);byte[] p=state.method_10547("pixels").orElse(new byte[0]);class_2960 id=DEFAULT;if(p.length==16384){var image=new class_1011(64,64,true);int i=0;for(int y=0;y<64;y++)for(int x=0;x<64;x++){int a=p[i++]&255,r=p[i++]&255,g=p[i++]&255,bl=p[i++]&255;image.method_61941(x,y,a<<24|r<<16|g<<8|bl);}id=net.donila.friend.McFriend.id("server_skin/"+key);var textureId=id;manager.method_4616(id,new class_1043(textureId::toString,image));}cache.put(key,new Entry(state,id));if(cache.size()>128){var first=cache.entrySet().iterator().next();if(first.getValue().texture!=DEFAULT)manager.method_4615(first.getValue().texture);cache.remove(first.getKey());}return id;}
 public static void clear(){var manager=class_310.method_1551().method_1531();for(var e:cache.values())if(e.texture!=DEFAULT)manager.method_4615(e.texture);cache.clear();}
}
