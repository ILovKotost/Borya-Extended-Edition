package net.donila.friend.client;
import java.util.*;
import net.donila.friend.entity.BoryaEntity;
public final class ServerSkinTextures {
 private record Entry(net.minecraft.nbt.CompoundTag state,net.minecraft.resources.Identifier texture){}
 private static final Map<UUID,Entry> cache=new LinkedHashMap<>(16,.75f,true);
 private static final net.minecraft.resources.Identifier DEFAULT=net.donila.friend.McFriend.id("textures/entity/borya2.png");
 private ServerSkinTextures(){}
 public static net.minecraft.resources.Identifier get(BoryaEntity b){var state=b.serverAppearance();var key=b.getUUID();var old=cache.get(key);if(old!=null&&old.state==state)return old.texture;var manager=net.minecraft.client.Minecraft.getInstance().getTextureManager();if(old!=null&&old.texture!=DEFAULT)manager.release(old.texture);byte[] p=state.getByteArray("pixels").orElse(new byte[0]);net.minecraft.resources.Identifier id=DEFAULT;if(p.length==16384){var image=new com.mojang.blaze3d.platform.NativeImage(64,64,true);int i=0;for(int y=0;y<64;y++)for(int x=0;x<64;x++){int a=p[i++]&255,r=p[i++]&255,g=p[i++]&255,bl=p[i++]&255;image.setPixel(x,y,a<<24|r<<16|g<<8|bl);}id=net.donila.friend.McFriend.id("server_skin/"+key);var textureId=id;manager.register(id,new net.minecraft.client.renderer.texture.DynamicTexture(textureId::toString,image));}cache.put(key,new Entry(state,id));if(cache.size()>128){var first=cache.entrySet().iterator().next();if(first.getValue().texture!=DEFAULT)manager.release(first.getValue().texture);cache.remove(first.getKey());}return id;}
 public static void clear(){var manager=net.minecraft.client.Minecraft.getInstance().getTextureManager();for(var e:cache.values())if(e.texture!=DEFAULT)manager.release(e.texture);cache.clear();}
}
