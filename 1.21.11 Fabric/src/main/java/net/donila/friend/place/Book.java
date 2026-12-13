package net.donila.friend.place;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.class_18;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_3218;
import net.minecraft.class_4284;

import net.minecraft.class_7225.class_7874;

public final class Book extends net.donila.friend.port.LegacyState {
   private static final String FILE = "mcfriend_места";
   private static final net.donila.friend.port.LegacyState.Factory<Book> FACTORY = new net.donila.friend.port.LegacyState.Factory<>(Book::new, tag -> {
      Book book = new Book();
      book.load(tag);
      return book;
   }, class_4284.field_45079);
   public static final long FRESH = 6000L;
   public static final int LIMIT = 2000;
   private final Map<class_2338, Book.Note> notes = new HashMap<>();
   private long tidied = Long.MIN_VALUE;
   private static final long TIDY_EVERY = 20L;

   public static Book of(class_3218 level) {
      return (Book)level.method_17983().method_17924(FACTORY.type("mcfriend_места"));
   }

   public class_2487 method_75(class_2487 tag) {
      this.save(tag);
      return tag;
   }

   public void own(class_2338 where, Book.Whose whose) {
      if (whose == Book.Whose.UNKNOWN) {
         Book.Note note = this.notes.get(where);
         if (note != null) {
            note.whose = Book.Whose.UNKNOWN;
            if (note.empty()) {
               this.notes.remove(where);
            }
         }
      } else {
         this.at(where).whose = whose;
         this.method_80();
      }
   }

   public class_2338 nearestOwn(class_2338 from, double radius, Predicate<class_2338> fits) {
      class_2338 best = null;
      double closest = radius * radius;

      for (Entry<class_2338, Book.Note> one : this.notes.entrySet()) {
         if (one.getValue().whose == Book.Whose.OWN) {
            double away = one.getKey().method_10262(from);
            if (!(away > closest) && (fits == null || fits.test(one.getKey()))) {
               closest = away;
               best = one.getKey();
            }
         }
      }

      return best;
   }

   public Book.Whose whose(class_2338 where) {
      Book.Note note = this.notes.get(where);
      return note == null ? Book.Whose.UNKNOWN : note.whose;
   }

   public void looked(class_2338 where, Set<String> found, long now) {
      Book.Note note = this.at(where);
      note.lookedAt = now;
      note.found = found != null && !found.isEmpty() ? Set.copyOf(found) : Set.of();
      this.maybeTidy(now);
   }

   public long since(class_2338 where, long now) {
      Book.Note note = this.notes.get(where);
      return note != null && note.lookedAt >= 0L && now - note.lookedAt <= 6000L ? now - note.lookedAt : -1L;
   }

   public boolean found(class_2338 where, String mark, long now) {
      return this.since(where, now) < 0L ? false : this.notes.get(where).found.contains(mark);
   }

   public class_2338 nearest(class_2338 from, String mark, long now) {
      class_2338 best = null;
      double closest = Double.MAX_VALUE;

      for (Entry<class_2338, Book.Note> one : this.notes.entrySet()) {
         if (one.getValue().found.contains(mark) && this.since(one.getKey(), now) >= 0L) {
            double away = one.getKey().method_10262(from);
            if (away < closest) {
               closest = away;
               best = one.getKey();
            }
         }
      }

      return best;
   }

   private void maybeTidy(long now) {
      if (this.notes.size() > 2000 || now - this.tidied >= 20L) {
         this.tidy(now);
      }
   }

   public void tidy(long now) {
      this.tidied = now;
      Iterator<Entry<class_2338, Book.Note>> walk = this.notes.entrySet().iterator();
      int shortOnes = 0;

      while (walk.hasNext()) {
         Book.Note note = walk.next().getValue();
         if (note.lookedAt >= 0L && now - note.lookedAt > 6000L) {
            note.lookedAt = -1L;
            note.found = Set.of();
         }

         if (note.empty()) {
            walk.remove();
         } else if (note.lookedAt >= 0L) {
            shortOnes++;
         }
      }

      if (shortOnes > 2000) {
         this.notes
            .entrySet()
            .stream()
            .filter(one -> one.getValue().lookedAt >= 0L)
            .sorted((a, b) -> Long.compare(a.getValue().lookedAt, b.getValue().lookedAt))
            .limit(shortOnes - 2000)
            .toList()
            .forEach(one -> {
               one.getValue().lookedAt = -1L;
               one.getValue().found = Set.of();
               if (one.getValue().empty()) {
                  this.notes.remove(one.getKey());
               }
            });
      }
   }

   public int size() {
      return this.notes.size();
   }

   public void save(class_2487 tag) {
      class_2499 list = new class_2499();

      for (Entry<class_2338, Book.Note> one : this.notes.entrySet()) {
         if (one.getValue().whose != Book.Whose.UNKNOWN) {
            class_2487 note = new class_2487();
            note.method_10569("х", one.getKey().method_10263());
            note.method_10569("у", one.getKey().method_10264());
            note.method_10569("з", one.getKey().method_10260());
            note.method_10582("чьё", one.getValue().whose.name());
            list.add(note);
         }
      }

      tag.method_10566("Места", list);
   }

   public void load(class_2487 tag) {
      this.notes.clear();
      class_2499 list = tag.method_68569("Места");

      for (int i = 0; i < list.size(); i++) {
         class_2487 note = list.method_68582(i);

         Book.Whose whose;
         try {
            whose = Book.Whose.valueOf(note.method_10558("чьё").orElse(""));
         } catch (IllegalArgumentException var7) {
            continue;
         }

         this.at(new class_2338(note.method_10550("х").orElse(0), note.method_10550("у").orElse(0), note.method_10550("з").orElse(0))).whose = whose;
      }
   }

   private Book.Note at(class_2338 where) {
      return this.notes.computeIfAbsent(where.method_10062(), any -> new Book.Note());
   }

   public String say(class_2338 where, long now) {
      Book.Note note = this.notes.get(where);
      if (note == null) {
         return "ничего не знаю";
      } else {
         StringBuilder out = new StringBuilder();

         out.append(switch (note.whose) {
            case OWN -> "твой";
            case FOREIGN -> "чужой";
            case UNKNOWN -> "чей — не знаю";
         });
         long since = this.since(where, now);
         if (since < 0L) {
            return out.append(", не заглядывал").toString();
         } else {
            out.append(", заглядывал ").append(since / 20L).append(" с назад");
            if (!note.found.isEmpty()) {
               out.append(", видел: ").append(String.join(", ", new HashSet<>(note.found)));
            } else {
               out.append(", пусто");
            }

            return out.toString();
         }
      }
   }

   private static final class Note {
      Book.Whose whose = Book.Whose.UNKNOWN;
      long lookedAt = -1L;
      Set<String> found = Set.of();

      boolean empty() {
         return this.whose == Book.Whose.UNKNOWN && this.lookedAt < 0L;
      }
   }

   public static enum Whose {
      OWN,
      FOREIGN,
      UNKNOWN;
   }
}
