package net.donila.friend.entity;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
/** Admin-controlled, bounded skin data. No player file uploads. */
public final class ServerAppearance {
 private record Entry(long stamp,long size,byte[] pixels){}
 private static final Map<Path,Entry> cache=new LinkedHashMap<>(16,.75f,true);
 private static byte[] read(Path file){try{if(!Files.isRegularFile(file)||Files.size(file)>65536)return new byte[0];long stamp=Files.getLastModifiedTime(file).toMillis(),size=Files.size(file);Entry e=cache.get(file);if(e!=null&&e.stamp==stamp&&e.size==size)return e.pixels;byte[] data=new byte[0];try(var stream=ImageIO.createImageInputStream(file.toFile())){var readers=ImageIO.getImageReaders(stream);if(readers.hasNext()){var reader=readers.next();try{reader.setInput(stream);if(reader.getFormatName().equalsIgnoreCase("png")&&reader.getWidth(0)==64&&reader.getHeight(0)==64){var image=reader.read(0);data=new byte[16384];int n=0;for(int y=0;y<64;y++)for(int x=0;x<64;x++){int c=image.getRGB(x,y);data[n++]=(byte)(c>>>24);data[n++]=(byte)(c>>>16);data[n++]=(byte)(c>>>8);data[n++]=(byte)c;}}}finally{reader.dispose();}}}cache.put(file,new Entry(stamp,size,data));if(cache.size()>128)cache.remove(cache.keySet().iterator().next());return data;}catch(Exception e){return new byte[0];}}
 public static void update(BoryaEntity cat,net.minecraft.server.level.ServerLevel world){var tag=new net.minecraft.nbt.CompoundTag();if(world.getServer().isDedicatedServer()){Path root=FabricLoader.getInstance().getConfigDir().resolve("mcfriend-server-skins");String key=Files.isRegularFile(root.resolve("fixed.png"))?"fixed":cat.companionOwner()!=null?cat.companionOwner().toString():"shared";byte[] pixels=read(root.resolve(key+".png"));if(pixels.length==16384)tag.putByteArray("pixels",pixels);tag.putBoolean("eyes",!Files.isRegularFile(root.resolve(key+".noeyes")));
  Path eyeFile=root.resolve(key+".eyes");
  try {
   if(Files.isRegularFile(eyeFile)&&Files.size(eyeFile)<=64){
    String[] values=Files.readString(eyeFile).strip().split("\\s+");
    if(values.length>=2){
     int height=Math.clamp(Integer.parseInt(values[0]),-8,8);
     int scale=Math.clamp(Integer.parseInt(values[1]),50,150);
     int spacing=values.length>=3?Math.clamp(Integer.parseInt(values[2]),-8,8):0;
     int color=values.length>=4?Integer.parseInt(values[3].replace("#",""),16)&0xFFFFFF:0xFFFFFF;
     int end = values.length >= 5 ? Integer.parseInt(values[4].replace("#",""),16)&0xFFFFFF : -1;
     tag.putInt("eyeHeight",height);
     tag.putInt("eyeScale",scale);
     tag.putInt("eyeSpacing",spacing);
     tag.putInt("eyeColor",color);
     if (end != -1) tag.putInt("eyeEndColor",end);
    }
   }
  } catch(java.io.IOException|NumberFormatException ignored) {}
  if(pixels.length==16384 || !tag.getBoolean("eyes").orElse(false) || tag.contains("eyeColor")) {
   tag.putBoolean("managed",true);
  } else {
   tag = new net.minecraft.nbt.CompoundTag();
  }
 }cat.serverAppearance(tag);}
}
