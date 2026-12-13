package net.donila.friend.talk;

import java.util.*;
import java.util.regex.*;

/** Deterministic, bounded, offline dialogue state. One instance per player/companion pair. */
public final class ContextMind {
   public enum Topic { NONE, GREETING, APOLOGY, FRIENDSHIP, FOOD, MINING, HOME, MUSIC, ADVENTURE, MOOD, JOKE, MEMORY, FAREWELL }
   public enum Mood { CALM, HAPPY, HURT, WARY }
   public record Reply(String text, boolean forgive, Topic topic, Mood mood) {}
   private static final Pattern NAME = Pattern.compile("(?iuU)\\b(?:меня зовут|зови меня)\\s+([\\p{L}\\p{N}_-]{1,24})(?:\\b|$)");
   private static final Pattern FAVORITE = Pattern.compile("(?iuU)\\b(?:мне нравится|я люблю)\\s+(.{1,80})");
   private static final Pattern ADDRESS = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}_])(?:боря|борь|боречка|борис|borya)(?![\\p{L}\\p{N}_])");
   private Topic topic = Topic.NONE;
   private Mood mood = Mood.CALM;
   private String name = "", favorite = "", last = "", lastQuestion = "";
   private int turns, apologies, hits;
   private boolean awaitingPromise;

   public static String normalize(String s) {
      return Objects.requireNonNullElse(s, "").toLowerCase(Locale.ROOT).replace('ё','е').replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
   }
   private static boolean has(String text, String... words) {
      for (String word : words) if ((" " + text + " ").contains(" " + word + " ")) return true;
      return false;
   }
   public static boolean addressed(String message) { return ADDRESS.matcher(Objects.requireNonNullElse(message, "")).find(); }
   public static boolean followUp(String message) {
      return has(normalize(message), "да", "нет", "обещаю", "почему", "а дальше", "расскажи", "согласен", "конечно", "не буду")
         && normalize(message).split(" ").length <= 4;
   }
   public void hurt() { mood = Mood.HURT; hits = Math.min(1000, hits + 1); awaitingPromise = false; }
   public Topic topic() { return topic; }
   public Mood mood() { return mood; }
   public int hits() { return hits; }
   public void observe(String raw){raw=Objects.requireNonNullElse(raw,"");Matcher n=NAME.matcher(raw),f=FAVORITE.matcher(raw);if(n.find())name=n.group(1);if(f.find())favorite=limit(f.group(1),80);}
   public Reply answer(String raw, String activity, boolean injured, boolean upset) {
      raw = Objects.requireNonNullElse(raw, "");
      String text = normalize(ADDRESS.matcher(raw).replaceAll(" "));
      if (text.isEmpty()) return reply(Topic.NONE, "Я здесь. Что случилось?", false);
      if (injured) return reply(Topic.MOOD, "Мне сейчас тяжело. Давай немного отдохнём.", false);
      if (upset && mood == Mood.CALM) mood = Mood.WARY;
      Matcher n = NAME.matcher(raw), f = FAVORITE.matcher(raw);
      if (n.find()) { name = n.group(1); return reply(Topic.MEMORY, "Буду звать тебя " + name + ". Запомнил!", false); }
      if (f.find()) { favorite = f.group(1).replaceAll("[\\p{Cntrl}§]", " ").strip(); return reply(Topic.MEMORY, "Запомню: тебе нравится " + favorite + ".", false); }
      if (has(text,"не прощай", "не буду извиняться", "не прости")) return reply(Topic.APOLOGY, "Не будем притворяться, что всё хорошо.", false);
      if (has(text,"прости", "извини", "извинись", "прощения", "sorry")) {
         if (mood == Mood.HURT || hits > apologies) {
            awaitingPromise = true;
            return reply(Topic.APOLOGY, "Мне было больно. Обещаешь больше меня не бить?", false);
         }
         return reply(Topic.APOLOGY, "Спасибо, что сказал. Давай поговорим спокойно.", false);
      }
      if (awaitingPromise && has(text,"да", "обещаю", "не буду", "конечно") && !has(text,"нет", "не обещаю", "буду бить")) {
         awaitingPromise = false; apologies = hits; mood = Mood.CALM;
         return reply(Topic.APOLOGY, "Ладно, мир. Только давай беречь друг друга.", true);
      }
      if (awaitingPromise && has(text,"нет", "не обещаю", "буду бить")) {
         awaitingPromise = false; return reply(Topic.APOLOGY, "Тогда мне лучше пока побыть одному.", false);
      }
      if (has(text,"что ты помнишь", "помнишь", "как меня зовут", "что я люблю")) {
         String known = (name.isEmpty() ? "" : "Ты просил звать тебя " + name + ". ") + (favorite.isEmpty() ? "" : "Тебе нравится " + favorite + ".");
         return reply(Topic.MEMORY, known.isBlank() ? "Пока мы мало говорили о твоих предпочтениях. Расскажи мне." : known.strip(), false);
      }
      if (has(text,"как дела", "как ты", "что делаешь", "чем занят", "устал", "обиделся")) {
         String status = mood == Mood.HURT ? "Мне всё ещё неприятно вспоминать удар." : mood == Mood.WARY ? "Я немного насторожен." : "В целом всё хорошо.";
         if (activity != null && !activity.isBlank()) status += " Сейчас: " + activity + ".";
         return reply(Topic.MOOD,status,false);
      }
      String detailed=OfflineKnowledge.respond(raw,lastQuestion,turns);
      if(detailed!=null){if(OfflineKnowledge.lookup(raw)!=null||OfflineRecipes.answer(raw)!=null)lastQuestion=normalize(raw);return reply(Topic.NONE,detailed,false);}
      Topic selected = classify(text);
      if (selected == Topic.NONE && followUp(text)) selected = topic;
      if (selected == Topic.NONE) return reply(Topic.NONE, pick("Не совсем понял, о чём ты. Расскажешь подробнее?", "Я слушаю. Можешь объяснить чуть иначе?", "Хм, уточни, что ты имеешь в виду."), false);
      if (selected == Topic.GREETING && mood == Mood.CALM) mood = Mood.HAPPY;
      String line = switch(selected) {
         case GREETING -> pick("Привет! Рад тебя видеть.", "О, ты здесь! Как день?", "Здорово! Чем займёмся?");
         case FRIENDSHIP -> pick("Мне нравится, когда мы держимся вместе.", "Друг — это тот, кто не бросает в беде.", "Спасибо, что считаешь меня другом.");
         case FOOD -> pick("Я бы сейчас не отказался от нормального обеда.", "Давай запасёмся едой перед дорогой.", "Главное — не кормить нас гнилой плотью.");
         case MINING -> pick("В шахте главное не забывать факелы и дорогу назад.", "Сначала проверим инструменты, потом пойдём за рудой.", "Если встретим лаву, не будем лезть напролом.");
         case HOME -> pick("Дома хорошо, когда есть свет и свободный проход.", "Давай устроим уютный уголок с кроватью.", "Я бы хотел, чтобы у нас был безопасный дом.");
         case MUSIC -> pick("Пластинки — отличный повод отдохнуть.", "Какую музыку поставим следующей?", "Мне нравится слушать музыку вместе.");
         case ADVENTURE -> pick("Давай проверим припасы перед путешествием.", "Интересно, что ждёт за следующим холмом.", "Только не теряй меня из виду, ладно?");
         case JOKE -> pick("Почему крипер не любит обниматься? Слишком бурно выражает эмоции.", "У шахтёра два состояния: ищет железо и ищет выход.", "Хотел рассказать шутку про редстоун, но не нашёл контакта.");
         case FAREWELL -> pick("До встречи. Береги себя!", "Увидимся! Я буду ждать.", "Пока! Не забудь дорогу домой.");
         default -> "Расскажи ещё, я слушаю.";
      };
      return reply(selected,line,false);
   }
   private Topic classify(String t) {
      if (has(t,"пока","до свидания","до встречи","bye")) return Topic.FAREWELL;
      if (has(t,"шутка","пошути","анекдот","смешно","joke")) return Topic.JOKE;
      if (has(t,"шахта","шахту","руда","руды","алмазы","копать","железо","mine")) return Topic.MINING;
      if (has(t,"дом","домой","кровать","спать","стройка","home")) return Topic.HOME;
      if (has(t,"еда","еды","кушать","голоден","поесть","яблоко","food")) return Topic.FOOD;
      if (has(t,"музыка","музыку","танец","танцевать","пластинка","пластинку","music")) return Topic.MUSIC;
      if (has(t,"путешествие","приключение","пойдем","гулять","explore")) return Topic.ADVENTURE;
      if (has(t,"друг","друзья","дружба","спасибо","люблю","friend")) return Topic.FRIENDSHIP;
      if (has(t,"привет","здравствуй","здорово","hello","hi")) return Topic.GREETING;
      return Topic.NONE;
   }
   private String pick(String... options) {
      int i = Math.floorMod(turns, options.length);
      if (options[i].equals(last)) i=(i+1)%options.length;
      return options[i];
   }
   private Reply reply(Topic next, String text, boolean forgive) {
      topic=next; last=text; turns=turns==Integer.MAX_VALUE ? 0 : turns+1;
      return new Reply(text,forgive,topic,mood);
   }
   public Properties save() {
      Properties p=new Properties(); p.setProperty("topic",topic.name()); p.setProperty("mood",mood.name());
      p.setProperty("name",name); p.setProperty("favorite",favorite); p.setProperty("last",last); p.setProperty("lastQuestion",lastQuestion);
      p.setProperty("turns",Integer.toString(turns)); p.setProperty("hits",Integer.toString(hits));
      p.setProperty("apologies",Integer.toString(apologies)); p.setProperty("awaiting",Boolean.toString(awaitingPromise)); return p;
   }
   public static ContextMind load(Properties p) {
      ContextMind m=new ContextMind();
      try { m.topic=Topic.valueOf(p.getProperty("topic","NONE")); } catch(IllegalArgumentException ignored) {}
      try { m.mood=Mood.valueOf(p.getProperty("mood","CALM")); } catch(IllegalArgumentException ignored) {}
      m.name=limit(p.getProperty("name",""),24); m.favorite=limit(p.getProperty("favorite",""),80); m.last=limit(p.getProperty("last",""),300);
      m.lastQuestion=limit(p.getProperty("lastQuestion",""),350); m.turns=integer(p,"turns",Integer.MAX_VALUE); m.hits=integer(p,"hits",1000); m.apologies=integer(p,"apologies",m.hits);
      m.awaitingPromise=Boolean.parseBoolean(p.getProperty("awaiting")); return m;
   }
   private static int integer(Properties p,String key,int max) { try {return Math.clamp(Integer.parseInt(p.getProperty(key,"0")),0,max);} catch(NumberFormatException e){return 0;} }
   private static String limit(String value,int max) {return value.substring(0,Math.min(value.length(),max)).replaceAll("[\\p{Cntrl}§]"," ");}
}
