package net.donila.friend.talk;
import java.util.regex.*;
import java.util.*;
/** Output-only filtering. Player input remains intact for understanding. */
public final class SpeechTone {
 private SpeechTone(){}
 private static final Pattern WORD=Pattern.compile("[\\p{L}*]+",Pattern.UNICODE_CHARACTER_CLASS);
 private static final Pattern INSULT=Pattern.compile("(?iu)^(?:ублюд|мраз|долбо[её]б|мудак|мудил|гандон|гондон|дебил|идиот|твар|урод|сволоч|шлюх|пидор|пидар|педик|сукин|гнид).*$");
 private static final Pattern SWEAR=Pattern.compile("(?iu)^(?:бл[яе][дт]?[ьия]*|бля.*|бляд.*|пизд.*|пезд.*|(?:на|по|за|вы|про|от|до|пере|при|о|ни|не|с|у|под|раз|об|в)?ху[йеяиёю].*|(?:на|по|за|вы|про|от|до|пере|при|о|не|с|у|под|раз|об|в)?[её]б(?:а|л|у|и|н|о|е|ё|ы).*|(?:за|на|по|вы|про|от|до|пере|при|о|с|у|под|раз|об|в)?ебл.*|хер(?:ня|ни|ню|ом|а|у)?|сра[ктн].*|сук(?:а|и|у|е|ой|ам|ами|ах).*|бл\\*+|су\\*+|пи\\*+|х\\*+|еб\\*+|на\\*+).*$");
 public static String filter(String text,boolean critical){if(text==null||text.isBlank())return Objects.requireNonNullElse(text,"");text=text.replaceAll("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}&&[^❤]]", "").replace("\uFE0F", "").replace("\u200D", "");Matcher m=WORD.matcher(text);StringBuffer out=new StringBuffer();while(m.find()){String w=m.group(), replacement=w;if(INSULT.matcher(w).matches())replacement="противник";else if(SWEAR.matcher(w).matches())replacement=critical?mask(w):"ох";m.appendReplacement(out,Matcher.quoteReplacement(replacement));}m.appendTail(out);return out.toString();}
 public static String filter(String text,ReplyStyle style,boolean critical){if(text==null||text.isBlank())return Objects.requireNonNullElse(text,"");text=text.replaceAll("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}&&[^❤]]", "").replace("\uFE0F", "").replace("\u200D", "");Matcher m=WORD.matcher(text);StringBuffer out=new StringBuffer();int remaining=style.intensity()==0||style.intensity()==1&&!critical?0:style.intensity()==3?3:1;while(m.find()){String w=m.group(), replacement=w;if(INSULT.matcher(w).matches())replacement="противник";else if(SWEAR.matcher(w).matches()){if(remaining>0){remaining--;replacement=style.censor()?mask(w):w;}else replacement="ох";}m.appendReplacement(out,Matcher.quoteReplacement(replacement));}m.appendTail(out);return out.toString();}
 static String mask(String word){if(word.contains("*"))return word;String n=word.toLowerCase(Locale.ROOT);int keep=n.startsWith("ху")?1:Math.min(2,word.length());return word.substring(0,keep)+"*".repeat(Math.max(2,word.length()-keep));}
 public static boolean critical(float health,boolean dying){return dying||health<=1f;}
 public static String prompt(){return "\nУчитывай настройки речи игрока: разрешённый мат можно использовать естественно и по ситуации; если цензура выключена, не маскируй разрешённые слова. Не оскорбляй игрока. Отвечай как добродушный Боря.";}
}
