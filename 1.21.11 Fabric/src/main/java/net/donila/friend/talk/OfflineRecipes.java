package net.donila.friend.talk;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
/** Vanilla Java 1.21.1 recipe facts generated from the exact game data. */
public final class OfflineRecipes {
 private record Recipe(String id,List<String> aliases,String reply){}
 private static final List<Recipe> INDEX=load();
 private static List<Recipe> load(){var result=new ArrayList<Recipe>();try(var raw=OfflineRecipes.class.getResourceAsStream("/assets/mcfriend/dialogue/recipes_1_21_1.tsv")){if(raw==null)return List.of();try(var in=new BufferedReader(new InputStreamReader(raw,StandardCharsets.UTF_8))){String s;while((s=in.readLine())!=null){String[] p=s.split("\t",3);if(p.length==3)result.add(new Recipe(p[0],Arrays.stream(p[1].split(";")).map(ContextMind::normalize).distinct().toList(),p[2]));}}}catch(IOException e){return List.of();}return List.copyOf(result);}
 public static int count(){return INDEX.size();}
 public static int items(){return (int)INDEX.stream().map(Recipe::id).distinct().count();}
 public static String answer(String text){String t=ContextMind.normalize(text);if(!t.matches("(?U).*\\b(рецепт|крафт|скрафтить|крафтить|крафтится|сделать|создать|craft|recipe)\\b.*"))return null;Recipe best=null;int score=0;for(var r:INDEX){for(String a:r.aliases()){if(a.isBlank()||a.length()<3)continue;if((" "+t+" ").contains(" "+a+" ")&&a.length()>score){best=r;score=a.length();}}}if(best==null)return null;return best.reply();}
}
