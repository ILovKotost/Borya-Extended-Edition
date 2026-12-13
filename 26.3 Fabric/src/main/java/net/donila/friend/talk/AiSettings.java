package net.donila.friend.talk;
import java.net.URI;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
/** Credentials are server-local, never included in packets or model context. */
public final class AiSettings {
 public record Config(boolean enabled,String url,String model,String key) {
   public boolean ready(){return enabled&&!model.isBlank()&&valid(url)&&!url.equals(LocalModels.CHAT)&&(!url.equals(PortableAi.CHAT)||PortableAi.allowed(model));}
   @Override public String toString(){return "AI config (credentials hidden)";}
 }
 private static Path path(){return FabricLoader.getInstance().getConfigDir().resolve("mcfriend-ai.properties");}
 private static volatile Config current;
 public static Config get(){Config c=current;if(c==null)return reload();return c;}
 private static Properties read(){Properties p=new Properties();try{if(Files.isRegularFile(path()))try(var in=Files.newInputStream(path())){p.load(in);}}catch(IOException|IllegalArgumentException ex){}return p;}
 public static synchronized Config reload(){Properties p=read();
   String url=p.getProperty("url",env("MCFRIEND_AI_URL")),model=p.getProperty("model",env("MCFRIEND_AI_MODEL")),key=env("MCFRIEND_AI_KEY");if(key.isBlank())key=p.getProperty("key","");if(isLocal(url))key="";
   return current=new Config(!url.equals(LocalModels.CHAT)&&Boolean.parseBoolean(p.getProperty("enabled",Boolean.toString(!url.isBlank()&&!model.isBlank()))),url,model,key);
 }
 /** Retains the saved API profile when a local model is selected. Never exposes key to the settings form. */
 public static synchronized Config apiProfile(){var p=read();var c=get();return isLocal(c.url())?new Config(false,p.getProperty("api.url",""),p.getProperty("api.model",""),""):new Config(c.enabled(),c.url(),c.model(),"");}
 public static boolean valid(String url){try{URI u=URI.create(url);return u.getHost()!=null&&u.getUserInfo()==null&&u.getFragment()==null&&(u.getScheme().equalsIgnoreCase("https")||u.getScheme().equalsIgnoreCase("http")&&Set.of("localhost","127.0.0.1","[::1]").contains(u.getHost()));}catch(RuntimeException e){return false;}}
 public static synchronized void save(boolean enabled,String url,String model,String newKey)throws IOException{
   if(enabled&&(!valid(url)||model.isBlank()||url.equals(LocalModels.CHAT)||url.equals(PortableAi.CHAT)&&!PortableAi.allowed(model)))throw new IllegalArgumentException("URL / модель");
   Properties p=read();String oldUrl=p.getProperty("url","");if(!oldUrl.isBlank()&&!isLocal(oldUrl)){p.setProperty("api.url",oldUrl);p.setProperty("api.model",p.getProperty("model",""));p.setProperty("api.key",p.getProperty("key",""));}
   String storedKey="";if(!isLocal(url)){storedKey=!newKey.isEmpty()?newKey:sameEndpoint(url,p.getProperty("api.url",""))?p.getProperty("api.key",""):"";if(!url.isBlank()){p.setProperty("api.url",url);p.setProperty("api.model",model);p.setProperty("api.key",storedKey);}}
   p.setProperty("enabled",Boolean.toString(enabled));p.setProperty("url",url);p.setProperty("model",model);p.setProperty("key",storedKey);
   Files.createDirectories(path().getParent());Path tmp=path().resolveSibling("mcfriend-ai.properties.tmp");try(var out=Files.newOutputStream(tmp)){p.store(out,"Private server AI configuration; do not share");}try{Files.setPosixFilePermissions(tmp,java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));}catch(UnsupportedOperationException ignored){}Files.move(tmp,path(),StandardCopyOption.REPLACE_EXISTING);reload();
 }
 private static boolean sameEndpoint(String a,String b){try{return ApiConnection.normalize(a).equals(ApiConnection.normalize(b));}catch(RuntimeException e){return a.equals(b);}}
 public static Config testProfile(String url,String model,String entered){var p=read();var c=get();String k=entered;if(k.isEmpty()&&!isLocal(c.url())&&sameEndpoint(url,c.url()))k=c.key();if(k.isEmpty()&&sameEndpoint(url,p.getProperty("api.url","")))k=p.getProperty("api.key","");return new Config(true,url,model,k);}
 public static int apiTimeout(){try{return Math.clamp(Integer.parseInt(read().getProperty("api.timeout","90")),15,180);}catch(RuntimeException e){return 90;}}
 public static synchronized void apiTimeout(int seconds)throws IOException{var p=read();p.setProperty("api.timeout",Integer.toString(Math.clamp(seconds,15,180)));Files.createDirectories(path().getParent());Path tmp=path().resolveSibling("mcfriend-ai.properties.tmp");try(var out=Files.newOutputStream(tmp)){p.store(out,"Private server AI configuration; do not share");}try{Files.setPosixFilePermissions(tmp,java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));}catch(UnsupportedOperationException ignored){}Files.move(tmp,path(),StandardCopyOption.REPLACE_EXISTING);}
 public static void saveLocal(String id)throws IOException{if(!LocalModels.allowed(id))throw new IllegalArgumentException("model");save(true,LocalModels.CHAT,id,"");}
 public static boolean isLocal(String url){return LocalModels.CHAT.equals(url)||PortableAi.CHAT.equals(url);}
 private static String env(String k){return Objects.requireNonNullElse(System.getenv(k),"");}
}
