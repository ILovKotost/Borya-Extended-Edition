package net.donila.friend.talk;
import java.util.*;
/** Bounded persistent history. Untrusted player text is never a system message. */
public final class DialogueHistory {
 public record Turn(String user,String assistant){}
 private final ArrayDeque<Turn> turns=new ArrayDeque<>();
 public void add(String user,String assistant){turns.addLast(new Turn(clean(user,350),clean(assistant,1000)));while(turns.size()>64)turns.removeFirst();}
 public List<Turn> recent(){var all=new ArrayList<>(turns);return List.copyOf(all.subList(Math.max(0,all.size()-16),all.size()));}
 public List<Turn> relevant(String query){return relevant(query,12,4);}
 public List<Turn> relevant(String query,int recent,int older){var all=new ArrayList<>(turns);if(all.size()<=recent+older)return List.copyOf(all);var tokens=words(query);int start=all.size()-recent;var ranked=new ArrayList<Integer>();for(int i=0;i<start;i++)ranked.add(i);ranked.sort(java.util.Comparator.<Integer>comparingInt(i->score(tokens,all.get(i))).reversed().thenComparing(java.util.Comparator.reverseOrder()));var selected=new java.util.TreeSet<Integer>();for(int i:ranked)if(selected.size()<older&&score(tokens,all.get(i))>0)selected.add(i);for(int i=start;i<all.size();i++)selected.add(i);return selected.stream().map(all::get).toList();}
 private static Set<String> words(String s){var result=new HashSet<String>();for(String w:s.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+"))if(w.length()>3)result.add(w);return result;}
 private static int score(Set<String> query,Turn t){var terms=words(t.user()+" "+t.assistant());terms.retainAll(query);return terms.size();}
 public int size(){return turns.size();}
 public void store(Properties p){int i=0;for(Turn t:turns){p.setProperty("dialogue."+i+".user",t.user());p.setProperty("dialogue."+i+".assistant",t.assistant());i++;}p.setProperty("dialogue.count",Integer.toString(i));}
 public static DialogueHistory load(Properties p){var h=new DialogueHistory();int n;try{n=Math.clamp(Integer.parseInt(p.getProperty("dialogue.count","0")),0,64);}catch(NumberFormatException e){n=0;}for(int i=0;i<n;i++){String u=p.getProperty("dialogue."+i+".user"),a=p.getProperty("dialogue."+i+".assistant");if(u!=null&&a!=null)h.add(u,a);}return h;}
 public static String clean(String s,int max){s=Objects.requireNonNullElse(s,"").replaceAll("[\\p{Cntrl}§]"," ").strip();int end=Math.min(max,s.length());if(end>0&&Character.isHighSurrogate(s.charAt(end-1)))end--;return s.substring(0,end);}
}
