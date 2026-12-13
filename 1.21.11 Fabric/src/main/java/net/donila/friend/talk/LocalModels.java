package net.donila.friend.talk;

import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

/** Model storage/inference belong to the separately installed Ollama runtime. Only loopback is used. */
public final class LocalModels {
 public static final String BASE="http://127.0.0.1:11434", CHAT=BASE+"/v1/chat/completions";
 public record Model(String id,String title,String size,String vram,String hint){}
 public static final List<Model> CATALOG=List.of(new Model("qwen2.5:0.5b","Qwen 2.5 · 0.5B","0,4 ГБ","CPU","Минимальная"),new Model("llama3.2:1b","Llama 3.2 · 1B","0,8 ГБ","CPU","Лёгкая"),new Model("qwen2.5:1.5b","Qwen 2.5 · 1.5B","1,0 ГБ","CPU","Рекомендуем для CPU"),new Model("qwen2.5:3b","Qwen 2.5 · 3B","1,9 ГБ","4+ ГБ","Рекомендуем · русский язык"),new Model("gemma2:2b","Gemma 2 · 2B","1,6 ГБ","3–4 ГБ","Лёгкая · короткие реплики"),new Model("qwen2.5:7b","Qwen 2.5 · 7B","4,7 ГБ","6–8+ ГБ","Рекомендуем · качество"),new Model("llama3.2:3b","Llama 3.2 · 3B","2,0 ГБ","4+ ГБ","Ролевые диалоги"));
 public record State(boolean connected,boolean busy,Set<String> installed,String message,int percent){}
 private static volatile State state=new State(false,false,Set.of(),"Проверь Ollama",-1);
 private static final ExecutorService WORK=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"Borya-local-models");t.setDaemon(true);return t;});
 private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).followRedirects(HttpClient.Redirect.NEVER).build();
 private static volatile InputStream stream;
 private static volatile Thread worker;
 private static volatile boolean cancel;
 public static State state(){return state;}
 public static boolean allowed(String id){return CATALOG.stream().anyMatch(m->m.id().equals(id));}
 private static HttpRequest req(String path,String verb,JsonObject data,Duration timeout){return HttpRequest.newBuilder(URI.create(BASE+path)).timeout(timeout).header("Content-Type","application/json").method(verb,data==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(data.toString())).build();}
 private static JsonObject data(String id){var d=new JsonObject();d.addProperty("model",id);return d;}
 private static Set<String> tags()throws Exception{var r=HTTP.send(req("/api/tags","GET",null,Duration.ofSeconds(8)),HttpResponse.BodyHandlers.ofInputStream());try(var in=r.body()){if(r.statusCode()!=200)throw new IOException("HTTP "+r.statusCode());byte[] b=in.readNBytes(1024*1024+1);if(b.length>1024*1024)throw new IOException("response too large");var result=new HashSet<String>();for(var m:JsonParser.parseString(new String(b,StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("models")){var o=m.getAsJsonObject();if(o.has("name"))result.add(o.get("name").getAsString());}return Set.copyOf(result);}}
 private static synchronized void start(String label,Runnable task){if(state.busy())return;cancel=false;state=new State(state.connected(),true,state.installed(),label,-1);WORK.execute(()->{worker=Thread.currentThread();try{task.run();}finally{worker=null;Thread.interrupted();}});}
 public static void refresh(){start("Проверка Ollama…",()->{try{state=new State(true,false,tags(),"Ollama подключён",-1);}catch(Exception e){state=new State(false,false,Set.of(),"Запусти Ollama (127.0.0.1:11434)",-1);}});}
 public static void pull(String id){if(!allowed(id))return;start("Подключение к каталогу…",()->{try{Set<String> installed=tags();if(cancel){state=new State(true,false,installed,"Загрузка отменена",-1);return;}var d=data(id);d.addProperty("stream",true);var r=HTTP.send(req("/api/pull","POST",d,Duration.ofHours(4)),HttpResponse.BodyHandlers.ofInputStream());boolean success=false;try(var in=r.body();var rd=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){stream=in;if(r.statusCode()!=200)throw new IOException("HTTP "+r.statusCode());String line;while(!cancel&&(line=rd.readLine())!=null){if(line.length()>65536)throw new IOException("response too large");var o=JsonParser.parseString(line).getAsJsonObject();if(o.has("error"))throw new IOException("registry error");String status=o.has("status")?o.get("status").getAsString():"";if(status.equals("success"))success=true;int percent=-1;if(o.has("total")&&o.has("completed")){long total=o.get("total").getAsLong();if(total>0)percent=(int)Math.clamp(100.0*o.get("completed").getAsLong()/total,0,100);}state=new State(true,true,installed,"Загрузка "+id+" · "+status,percent);}}finally{stream=null;}if(cancel){state=new State(true,false,tags(),"Загрузка отменена; проверь список",-1);return;}if(!success)throw new IOException("incomplete");state=new State(true,false,tags(),"Модель скачана",100);}catch(Exception e){boolean connected=false;Set<String> installed=state.installed();try{installed=tags();connected=true;}catch(Exception ignored){}state=new State(connected,false,installed,cancel?"Загрузка отменена":connected?"Ошибка загрузки: сеть, диск или каталог. При блокировке может помочь VPN.":"Ollama недоступен. Запусти его.",-1);}});}
 public static void cancel(){if(!state.busy())return;cancel=true;var w=worker;if(w!=null)w.interrupt();var s=stream;if(s!=null)CompletableFuture.runAsync(()->{try{s.close();}catch(IOException ignored){}});}
 public static void delete(String id){if(!allowed(id)||AiSettings.get().ready()&&AiSettings.get().url().equals(CHAT)&&AiSettings.get().model().equals(id))return;start("Удаление…",()->{try{var r=HTTP.send(req("/api/delete","DELETE",data(id),Duration.ofSeconds(30)),HttpResponse.BodyHandlers.discarding());if(r.statusCode()!=200&&r.statusCode()!=204)throw new IOException();state=new State(true,false,tags(),"Модель удалена",-1);}catch(Exception e){state=new State(state.connected(),false,state.installed(),"Не удалось удалить модель",-1);}});}
 public static void activate(String id)throws IOException{if(!allowed(id)||!state.installed().contains(id)||state.busy())throw new IllegalArgumentException("Модель не скачана");AiSettings.saveLocal(id);}
}
