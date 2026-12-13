package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.donila.friend.wheel.Wheel;
import net.minecraft.class_1657;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_2902.class_2903;

public final class СвояШахта {
   public static final int ДНО = -58;
   public static final int НОРМА_ОТ = 8;
   public static final int НОРМА_ДО = 32;
   public static final long ПОХОД_НЕ_ДОЛЬШЕ = 24000L;
   public static final int ПОЯСОВ = 3;
   public static final int ВИДОВ = ПодЗемлёй.Руда.values().length;
   public static final int[] ЭТАЖИ = new int[]{16, -16, -58};
   public static final int КОРИДОР = 64;
   public static final int ВЕТКА = 16;
   public static final int МЕЖДУ = 3;
   public static final int ЭТАЖ_ШАГ = 5;
   private static final int[][] СТОРОНЫ = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
   private final СвояШахта.Этаж[] этажи = new СвояШахта.Этаж[]{new СвояШахта.Этаж(), new СвояШахта.Этаж(), new СвояШахта.Этаж()};
   private final Map<Long, Integer> ходы = new HashMap<>();
   private class_2338 вход;
   private final List<class_2338> ступени = new ArrayList<>();
   private final Set<Long> полы = new HashSet<>();
   private final Set<Long> свои = new HashSet<>();
   private final Set<Long> места = new HashSet<>();
   private final List<class_2338> крошки = new ArrayList<>();
   private static final int КРОШЕК = 600;
   private final List<class_2338> опасные = new ArrayList<>();
   private static final int ОПАСНЫХ = 24;
   static final int ОПАСНО_ВПЛОТНУЮ = 6;
   static final int ОПАСНО_ОБХОД = 14;
   static final int ОПАСНО_ЦЕНА = 150;
   private final List<class_2338> стены = new ArrayList<>();
   private СвояШахта.Согнали согнали;
   private boolean наверхСам;
   final МоментыБори.Память память = new МоментыБори.Память();
   final Садовничество.Грядка грядка = new Садовничество.Грядка();

   public Садовничество.Грядка грядка() {
      return this.грядка;
   }
   private final Set<class_2338> неКопать = new HashSet<>();
   private class_2338 окно;
   private long спокойноС = -1L;
   private long коробкаС = -1L;
   private long коробкаВидел = -1L;
   private СвояШахта.Поход поход;
   private boolean вернутьКнопку;
   public static final double ДАЛЕКО = 200.0;
   private static final long ЖДАТЬ_ДОЖДЬ = 24000L;
   private UUID послеДождяЧей;
   private long послеДождяС = -1L;

   public static int пояс(int y) {
      return y >= 0 ? 0 : (y >= -32 ? 1 : 2);
   }

   public static boolean высотаЭтажа(int пояс, int y) {
      return пояс(y) == пояс && Math.floorMod(ЭТАЖИ[пояс] - y, 5) == 0 && (пояс == 2 ? y >= ЭТАЖИ[пояс] : y <= ЭТАЖИ[пояс]);
   }

   public СвояШахта.Этаж этаж(int пояс) {
      return this.этажи[пояс];
   }

   public int этажГде(BoryaEntity who) {
      class_2338 я = who.method_24515();

      for (class_2338 к : new class_2338[]{я, я.method_10095(), я.method_10072(), я.method_10078(), я.method_10067()}) {
         Integer этаж = this.ходы.get(к.method_10063());
         if (этаж != null) {
            return этаж;
         }
      }

      return -1;
   }

   public int этажКлетки(class_2338 ноги) {
      Integer этаж = this.ходы.get(ноги.method_10063());
      return этаж == null ? -1 : этаж;
   }

   public void начатьЭтаж(int пояс, class_2338 площадка, int вдоль) {
      this.этажи[пояс].начать(площадка, вдоль);
   }

   public void прошёл(int пояс, СвояШахта.Забой з) {
      this.этажи[пояс].прошёл(з);
      this.учестьХод(пояс, з.к());
   }

   private void учестьХод(int пояс, class_2338 ноги) {
      this.места.add(ноги.method_10063());
      this.ходы.put(ноги.method_10063(), пояс);
      this.полы.add(ноги.method_10074().method_10063());
      this.свои.add(ноги.method_10063());
      this.свои.add(ноги.method_10084().method_10063());
   }

   public void крошка(class_2338 где) {
      if (!this.былТут(где, 1.0)) {
         this.крошки.add(где.method_10062());
         if (this.крошки.size() > 600) {
            this.крошки.remove(0);
         }
      }
   }

   public boolean былТут(class_2338 где, double ближе) {
      for (class_2338 крошка : this.крошки) {
         if (крошка.method_10262(где) < ближе * ближе) {
            return true;
         }
      }

      return false;
   }

   public void опасно(class_2338 где) {
      if (!this.опасноБлиже(где, 3.0)) {
         this.опасные.add(где.method_10062());
         if (this.опасные.size() > 24) {
            this.опасные.remove(0);
         }
      }
   }

   public List<class_2338> опасные() {
      return this.опасные;
   }

   public boolean опасноБлиже(class_2338 где, double ближе) {
      for (class_2338 о : this.опасные) {
         if (о.method_10262(где) < ближе * ближе) {
            return true;
         }
      }

      return false;
   }

   int ценаОпасности(int x, int y, int z, class_2338 старт) {
      int цена = 0;

      for (class_2338 о : this.опасные) {
         double dx = x - о.method_10263();
         double dy = y - о.method_10264();
         double dz = z - о.method_10260();
         double даль = dx * dx + dy * dy + dz * dz;
         if (даль < 36.0 && даль <= о.method_10262(старт)) {
            return -1;
         }

         if (даль < 196.0) {
            цена += 150;
         }
      }

      return цена;
   }

   public void стена(class_2338 где) {
      this.стены.add(где.method_10062());
      if (this.стены.size() > 64) {
         this.стены.remove(0);
      }
   }

   public List<class_2338> стены() {
      return this.стены;
   }

   public void согнал(class_2338 злой, List<class_2338> стена, long когда) {
      this.согнали = new СвояШахта.Согнали(злой.method_10062(), стена == null ? List.of() : List.copyOf(стена), когда);
   }

   public СвояШахта.Согнали взятьСогнали() {
      СвояШахта.Согнали с = this.согнали;
      this.согнали = null;
      return с;
   }

   public void наверхСам(boolean сам) {
      this.наверхСам = сам;
   }

   public boolean наверхСам() {
      return this.наверхСам;
   }

   public Set<class_2338> неКопать() {
      return this.неКопать;
   }

   public void запретить(Set<class_2338> стенки) {
      this.неКопать.clear();
      this.неКопать.addAll(стенки);
   }

   public class_2338 окно() {
      return this.окно;
   }

   public void окно(class_2338 окно) {
      this.окно = окно == null ? null : окно.method_10062();
   }

   public long спокойноС() {
      return this.спокойноС;
   }

   public void спокойноС(long с) {
      this.спокойноС = с;
   }

   public long коробкаС() {
      return this.коробкаС;
   }

   public void коробкаС(long с) {
      this.коробкаС = с;
   }

   public long коробкаВидел() {
      return this.коробкаВидел;
   }

   public void коробкаВидел(long с) {
      this.коробкаВидел = с;
   }

   public int обрезать(int до) {
      if (до >= 0 && до < this.ступени.size() - 1) {
         int было = this.ступени.size();
         Set<Long> брошены = new HashSet<>();

         for (int i = до + 1; i < было; i++) {
            брошены.add(this.ступени.get(i).method_10063());
         }

         this.ступени.subList(до + 1, было).clear();

         for (СвояШахта.Этаж э : this.этажи) {
            if (э.начат() && брошены.contains(э.площадка().method_10063())) {
               э.load(new class_2487());
            }
         }

         this.полы.clear();
         this.свои.clear();
         this.места.clear();
         this.ходы.clear();

         for (class_2338 с : this.ступени) {
            this.учесть(с);
         }

         for (int i = 0; i < this.этажи.length; i++) {
            for (class_2338 клетка : this.этажи[i].клетки()) {
               this.учестьХод(i, клетка);
            }
         }

         return было - this.ступени.size();
      } else {
         return 0;
      }
   }

   public boolean есть() {
      return this.вход != null && !this.ступени.isEmpty();
   }

   public class_2338 вход() {
      return this.вход;
   }

   public List<class_2338> ступени() {
      return this.ступени;
   }

   public class_2338 низ() {
      return this.ступени.isEmpty() ? null : this.ступени.get(this.ступени.size() - 1);
   }

   public СвояШахта.Поход поход() {
      return this.поход;
   }

   public boolean вПоходе() {
      return this.поход != null && this.поход.идёт();
   }

   public boolean пол(class_2338 где) {
      return this.полы.contains(где.method_10063());
   }

   public boolean своя(class_2338 где) {
      return this.свои.contains(где.method_10063());
   }

   public boolean место(class_2338 ноги) {
      return this.места.contains(ноги.method_10063());
   }

   public void основать(class_2338 вход) {
      this.вход = вход.method_10062();
      this.ступени.clear();
      this.полы.clear();
      this.свои.clear();
      this.места.clear();
      this.забытьЭтажи();
      this.добавить(вход);
   }

   private void забытьЭтажи() {
      this.ходы.clear();
      this.крошки.clear();
      this.опасные.clear();
      this.стены.clear();

      for (СвояШахта.Этаж э : this.этажи) {
         э.load(new class_2487());
      }
   }

   public void добавить(class_2338 ноги) {
      class_2338 ступень = ноги.method_10062();
      this.ступени.add(ступень);
      this.учесть(ступень);
   }

   private void учесть(class_2338 ступень) {
      this.места.add(ступень.method_10063());
      this.полы.add(ступень.method_10074().method_10063());
      this.свои.add(ступень.method_10063());
      this.свои.add(ступень.method_10084().method_10063());
      this.свои.add(ступень.method_10086(2).method_10063());
   }

   public void засыпатьИЗабыть(class_3218 мир) {
      List<class_2338> клетки = new ArrayList<>(this.ступени);

      for (СвояШахта.Этаж э : this.этажи) {
         клетки.addAll(э.клетки());
      }

      for (class_2338 ступень : клетки) {
         мир.method_8497(ступень.method_10263() >> 4, ступень.method_10260() >> 4);
         int земля = мир.method_14178()
            .method_12129()
            .method_16397(ступень.method_10263(), ступень.method_10260(), class_2903.field_13195, мир, мир.method_14178().method_41248());

         for (int i = 0; i < 3; i++) {
            class_2338 к = ступень.method_10086(i);
            if (к.method_10264() < земля && мир.method_8320(к).method_26220(мир, к).method_1110() && мир.method_8316(к).method_15769()) {
               мир.method_8652(
                  к,
                  (к.method_10264() == земля - 1
                        ? class_2246.field_10219
                        : (к.method_10264() >= земля - 4 ? class_2246.field_10566 : (к.method_10264() >= 0 ? class_2246.field_10340 : class_2246.field_28888)))
                     .method_9564(),
                  3
               );
            }
         }
      }

      this.вход = null;
      this.ступени.clear();
      this.полы.clear();
      this.свои.clear();
      this.места.clear();
      this.забытьЭтажи();
      this.поход = null;
      this.вернутьКнопку = false;
   }

   public int гдеЯ(BoryaEntity who) {
      class_2338 я = who.method_24515();
      int лучшая = -1;
      double ближе = 2.5600000000000005;

      for (int i = 0; i < this.ступени.size(); i++) {
         class_2338 с = this.ступени.get(i);
         if (Math.abs(с.method_10264() - я.method_10264()) <= 1) {
            double даль = who.method_5649(с.method_10263() + 0.5, с.method_10264(), с.method_10260() + 0.5);
            if (даль < ближе) {
               ближе = даль;
               лучшая = i;
            }
         }
      }

      return лучшая;
   }

   public int ближняя(BoryaEntity who) {
      int лучшая = -1;
      double ближе = Double.MAX_VALUE;

      for (int i = 0; i < this.ступени.size(); i++) {
         class_2338 с = this.ступени.get(i);
         double даль = who.method_5649(с.method_10263() + 0.5, с.method_10264(), с.method_10260() + 0.5);
         if (даль < ближе) {
            ближе = даль;
            лучшая = i;
         }
      }

      return лучшая;
   }

   public static int норма(int уровень, int последний) {
      if (последний <= 1) {
         return 32;
      } else {
         int у = Math.max(1, Math.min(последний, уровень));
         return 8 + Math.round((float)(24 * (у - 1)) / (последний - 1));
      }
   }

   public void послеДождя(UUID чей, long сейчас) {
      this.послеДождяЧей = чей;
      this.послеДождяС = сейчас;
   }

   public boolean ждётДождя() {
      return this.послеДождяЧей != null;
   }

   public boolean гость() {
      return this.поход != null && this.поход.гость;
   }

   public void забыть() {
      this.вход = null;
      this.ступени.clear();
      this.полы.clear();
      this.свои.clear();
      this.места.clear();
      this.крошки.clear();
      this.забытьЭтажи();
      this.поход = null;
      this.вернутьКнопку = false;
   }

   public СвояШахта.Поход начать(UUID чей, long сейчас, int норма, boolean заМной) {
      this.послеДождяЧей = null;
      СвояШахта.Поход п = new СвояШахта.Поход();
      п.чей = чей;
      п.начат = сейчас;
      п.норма = Math.max(1, норма);
      п.заМной = заМной;
      п.шаг = this.есть() ? СвояШахта.Шаг.ВНИЗ : СвояШахта.Шаг.МЕСТО;

      for (int i = 0; i < 3; i++) {
         п.доля[i] = п.норма / 3 + (i < п.норма % 3 ? 1 : 0);
      }

      this.поход = п;
      this.вернутьКнопку = false;
      this.неКопать.clear();
      return п;
   }

   public void кончить(boolean кнопку) {
      this.поход = null;
      this.наверхСам = false;
      this.неКопать.clear();
      this.вернутьКнопку = кнопку;
   }

   public void tick(BoryaEntity who) {
      if (who.field_6012 % 20 == 0 && who.method_73183() instanceof class_3218 мир) {
         this.послеДождяПроверить(who, мир);
         if (this.вернутьКнопку) {
            class_1657 ты = мир.method_18460(who, 16.0);
            if (РудаВСундук.нести(who).isEmpty() || ты != null && ты.method_5805() && !ты.method_7325()) {
               this.вернутьКнопку = false;
               if (!who.шахта().нельзяЗаТобой()) {
                  who.flip("ходить за мной", true);
               }
            }
         }
      }
   }

   private void послеДождяПроверить(BoryaEntity who, class_3218 мир) {
      if (this.послеДождяЧей != null) {
         long сейчас = мир.method_75260();
         if (this.поход != null || сейчас - this.послеДождяС > 24000L) {
            this.послеДождяЧей = null;
         } else if (!Wood.дождь(мир, who) && Wheel.вШахтуНельзя(who).isEmpty()) {
            UUID чей = this.послеДождяЧей;
            McFriend.LOGGER.info("Боря: своя шахта — дождь кончился: иду в шахту, как обещал");
            Wheel.вШахтуПойти(who, чей, сейчас);
            if (мир.method_18470(чей) instanceof class_3222 игрок && игрок.method_5805() && игрок.method_5739(who) <= 24.0) {
               who.ответить(Lines.САМ_В_ШАХТУ_ИДУ, игрок);
            }
         }
      }
   }

   public void save(class_2487 tag) {
      class_2487 т = new class_2487();
      if (this.вход != null) {
         т.method_10544("entry", this.вход.method_10063());
         long[] ступени = new long[this.ступени.size()];

         for (int i = 0; i < ступени.length; i++) {
            ступени[i] = this.ступени.get(i).method_10063();
         }

         т.method_10564("steps", ступени);

         for (int i = 0; i < this.этажи.length; i++) {
            т.method_10566("floor" + i, this.этажи[i].save());
         }

         long[] крошки = new long[this.крошки.size()];

         for (int i = 0; i < крошки.length; i++) {
            крошки[i] = this.крошки.get(i).method_10063();
         }

         т.method_10564("crumbs", крошки);
         long[] опасные = new long[this.опасные.size()];

         for (int i = 0; i < опасные.length; i++) {
            опасные[i] = this.опасные.get(i).method_10063();
         }

         т.method_10564("danger", опасные);
         long[] стены = new long[this.стены.size()];

         for (int i = 0; i < стены.length; i++) {
            стены[i] = this.стены.get(i).method_10063();
         }

         т.method_10564("walls", стены);
      }

      т.method_10556("button", this.вернутьКнопку);
      if (this.послеДождяЧей != null) {
         т.method_67494("rainOwner", net.minecraft.class_4844.field_40825, this.послеДождяЧей);
         т.method_10544("rainSince", this.послеДождяС);
      }

      if (this.поход != null) {
         class_2487 п = new class_2487();
         if (this.поход.чей != null) {
            п.method_67494("owner", net.minecraft.class_4844.field_40825, this.поход.чей);
         }
         п.method_10564("route", this.поход.след.stream().mapToLong(class_2338::method_10063).toArray());
         п.method_10582("find", this.поход.находка);
         п.method_10556("return", this.поход.вернуться);
         п.method_10556("hadTrouble", this.поход.застревал);
         п.method_10544("start", this.поход.начат);
         п.method_10569("quota", this.поход.норма);
         п.method_10539("share", this.поход.доля);
         п.method_10539("got", this.поход.добыто);
         п.method_10539("kinds", this.поход.виды);
         п.method_10582("step", this.поход.шаг.name());
         п.method_10556("follow", this.поход.заМной);
         п.method_10582("quit", this.поход.бросил);
         п.method_10544("notBefore", this.поход.неРаньше);
         п.method_10556("guest", this.поход.гость);
         п.method_10569("scared", this.поход.согнали);
         п.method_10556("upself", this.наверхСам);
         т.method_10566("trip", п);
      }

      this.память.save(т);
      this.грядка.save(tag);
      tag.method_10566("СвояШахта", т);
   }

   public void load(class_2487 tag, long сейчас) {
      this.память.load(tag.method_68568("СвояШахта"));
      this.грядка.load(tag);
      this.вход = null;
      this.ступени.clear();
      this.полы.clear();
      this.свои.clear();
      this.места.clear();
      this.забытьЭтажи();
      this.поход = null;
      this.вернутьКнопку = false;
      this.послеДождяЧей = null;
      this.послеДождяС = -1L;
      this.крошки.clear();
      this.согнали = null;
      this.наверхСам = false;
      this.окно = null;
      this.неКопать.clear();
      if (tag.method_10545("СвояШахта")) {
         class_2487 т = tag.method_68568("СвояШахта");
         if (т.method_67491("rainOwner", net.minecraft.class_4844.field_40825).isPresent()) {
            this.послеДождяЧей = т.method_67491("rainOwner", net.minecraft.class_4844.field_40825).orElseThrow();
            this.послеДождяС = Math.min(т.method_10537("rainSince").orElse(0L), сейчас);
         }

         if (т.method_10545("entry")) {
            this.вход = class_2338.method_10092(т.method_10537("entry").orElse(0L));

            for (long ступень : т.method_10565("steps").orElse(new long[0])) {
               class_2338 с = class_2338.method_10092(ступень);
               this.ступени.add(с);
               this.учесть(с);
            }

            if (this.ступени.isEmpty()) {
               this.добавить(this.вход);
            }

            for (int i = 0; i < this.этажи.length; i++) {
               this.этажи[i].load(т.method_68568("floor" + i));

               for (class_2338 клетка : this.этажи[i].клетки()) {
                  this.учестьХод(i, клетка);
               }
            }

            for (long крошка : т.method_10565("crumbs").orElse(new long[0])) {
               this.крошки.add(class_2338.method_10092(крошка));
            }

            for (long о : т.method_10565("danger").orElse(new long[0])) {
               this.опасные.add(class_2338.method_10092(о));
            }

            for (long с : т.method_10565("walls").orElse(new long[0])) {
               this.стены.add(class_2338.method_10092(с));
            }
         }

         this.вернутьКнопку = т.method_10577("button").orElse(false);
         if (т.method_10545("trip")) {
            class_2487 п = т.method_68568("trip");
            СвояШахта.Поход поход = new СвояШахта.Поход();
            поход.чей = п.method_67491("owner", net.minecraft.class_4844.field_40825).isPresent() ? п.method_67491("owner", net.minecraft.class_4844.field_40825).orElseThrow() : null;
            поход.начат = Math.min(п.method_10537("start").orElse(0L), сейчас);
            поход.норма = Math.max(1, п.method_10550("quota").orElse(0));
            int[] доля = п.method_10561("share").orElse(new int[0]);
            int[] добыто = п.method_10561("got").orElse(new int[0]);

            for (int i = 0; i < 3; i++) {
               поход.доля[i] = i < доля.length ? доля[i] : 0;
               поход.добыто[i] = i < добыто.length ? добыто[i] : 0;
            }

            int[] виды = п.method_10561("kinds").orElse(new int[0]);

            for (int i = 0; i < поход.виды.length && i < виды.length; i++) {
               поход.виды[i] = виды[i];
            }

            try {
               поход.шаг = СвояШахта.Шаг.valueOf(п.method_10558("step").orElse(""));
            } catch (IllegalArgumentException var11) {
               поход.шаг = СвояШахта.Шаг.НАВЕРХ;
            }

            for (long клетка : п.method_10565("route").orElse(new long[0])) {
               поход.след.addLast(class_2338.method_10092(клетка));
            }
            while (поход.след.size() > 128) {
               поход.след.removeFirst();
            }
            поход.находка = п.method_10558("find").orElse("");
            поход.вернуться = п.method_10577("return").orElse(false);
            поход.застревал = п.method_10577("hadTrouble").orElse(false);
            поход.заМной = п.method_10577("follow").orElse(false);
            поход.бросил = п.method_10558("quit").orElse("");
            поход.неРаньше = п.method_10545("notBefore") ? Math.min(п.method_10537("notBefore").orElse(0L), сейчас + 1200L) : -1L;
            поход.гость = п.method_10577("guest").orElse(false);
            поход.согнали = п.method_10550("scared").orElse(0);
            this.наверхСам = п.method_10577("upself").orElse(false);
            if (!this.есть() && поход.шаг == СвояШахта.Шаг.ВНИЗ) {
               поход.шаг = СвояШахта.Шаг.МЕСТО;
            }

            this.поход = поход;
         }
      }
   }

   public record Забой(class_2338 от, class_2338 к, int коридор, int ветка) {
   }

   public static final class Поход {
      public UUID чей;
      final java.util.ArrayDeque<class_2338> след = new java.util.ArrayDeque<>();
      public boolean вернуться;
      public boolean нужнаПомощь;
      boolean застревал;
      String находка = "";
      public long начат;
      public int норма;
      public final int[] доля = new int[3];
      public final int[] добыто = new int[3];
      public СвояШахта.Шаг шаг = СвояШахта.Шаг.ВНИЗ;
      public boolean заМной;
      public String бросил = "";
      public long неРаньше = -1L;
      public boolean гость;
      public int согнали;
      public final int[] виды = new int[3 * СвояШахта.ВИДОВ];

      public int всего() {
         int всего = 0;

         for (int сколько : this.добыто) {
            всего += сколько;
         }

         return всего;
      }

      public boolean надо(int пояс) {
         return this.добыто[пояс] < this.доля[пояс];
      }

      public boolean вСчёт(int пояс, ПодЗемлёй.Руда какая) {
         if (!this.надо(пояс)) {
            return false;
         } else if (пояс == 2) {
            return true;
         } else {
            int вид = какая.ordinal();
            int всего = 0;

            for (int i = 0; i < 3; i++) {
               всего += this.виды[i * СвояШахта.ВИДОВ + вид];
            }

            return this.виды[пояс * СвояШахта.ВИДОВ + вид] < (this.доля[пояс] + 1) / 2 && всего < (this.норма + 2) / 3;
         }
      }

      public void перенестиВниз(int пояс) {
         for (int выше = 0; выше < пояс; выше++) {
            int остаток = this.доля[выше] - this.добыто[выше];
            if (остаток > 0) {
               this.доля[выше] = this.доля[выше] - остаток;
               this.доля[пояс] = this.доля[пояс] + остаток;
            }
         }
      }

      public void выкопал(int пояс, ПодЗемлёй.Руда какая) {
         this.добыто[пояс]++;
         this.виды[пояс * СвояШахта.ВИДОВ + какая.ordinal()]++;
      }

      public boolean набрал() {
         if (this.всего() >= this.норма) {
            return true;
         } else {
            for (int i = 0; i < 3; i++) {
               if (this.надо(i)) {
                  return false;
               }
            }

            return true;
         }
      }

      public boolean идёт() {
         return this.шаг != СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ;
      }
   }

   public record Согнали(class_2338 злой, List<class_2338> стена, long когда) {
   }

   public static enum Шаг {
      МЕСТО,
      ВНИЗ,
      НАВЕРХ,
      ОТДАТЬ,
      ПРИ_ВСТРЕЧЕ;
   }

   public static final class Этаж {
      private class_2338 площадка;
      private int вдоль;
      private final int[] длина = new int[2];
      private final boolean[] закрыт = new boolean[2];
      private final int[] веткиДо = new int[2];
      private final int[] ветка = new int[4];
      private final boolean[] веткаЗакрыта = new boolean[4];

      public boolean начат() {
         return this.площадка != null;
      }

      public class_2338 площадка() {
         return this.площадка;
      }

      void начать(class_2338 площадка, int вдоль) {
         this.площадка = площадка.method_10062();
         this.вдоль = Math.floorMod(вдоль, 4);
         Arrays.fill(this.длина, 0);
         Arrays.fill(this.закрыт, false);
         Arrays.fill(this.веткиДо, 0);
         Arrays.fill(this.ветка, 0);
         Arrays.fill(this.веткаЗакрыта, false);
      }

      public int выкопано() {
         return this.клетки().size();
      }

      private int вбок(int коридор) {
         return (this.вдоль + (коридор == 0 ? 1 : 3)) % 4;
      }

      private class_2338 вКоридоре(int коридор, int i) {
         int d = this.вбок(коридор);
         return this.площадка.method_10069(СвояШахта.СТОРОНЫ[d][0] * i, 0, СвояШахта.СТОРОНЫ[d][1] * i);
      }

      private class_2338 вВетке(int коридор, int у, int бок, int j) {
         int d = бок == 0 ? this.вдоль : (this.вдоль + 2) % 4;
         return this.вКоридоре(коридор, у).method_10069(СвояШахта.СТОРОНЫ[d][0] * j, 0, СвояШахта.СТОРОНЫ[d][1] * j);
      }

      public СвояШахта.Забой следующий() {
         if (this.площадка == null) {
            return null;
         } else {
            for (int к = 0; к < 2; к++) {
               if (!this.закрыт[к]) {
                  int у = this.длина[к];
                  if (у > 0 && у % 4 == 0 && this.веткиДо[к] < у) {
                     for (int бок = 0; бок < 2; бок++) {
                        int м = к * 2 + бок;
                        if (!this.веткаЗакрыта[м] && this.ветка[м] < 16) {
                           return new СвояШахта.Забой(this.вВетке(к, у, бок, this.ветка[м]), this.вВетке(к, у, бок, this.ветка[м] + 1), к, бок);
                        }
                     }

                     this.веткиДо[к] = у;

                     for (int бокx = 0; бокx < 2; бокx++) {
                        this.ветка[к * 2 + бокx] = 0;
                        this.веткаЗакрыта[к * 2 + бокx] = false;
                     }
                  }

                  if (у < 64) {
                     return new СвояШахта.Забой(this.вКоридоре(к, у), this.вКоридоре(к, у + 1), к, -1);
                  }

                  this.закрыт[к] = true;
               }
            }

            return null;
         }
      }

      void прошёл(СвояШахта.Забой з) {
         if (з.ветка() < 0) {
            this.длина[з.коридор()]++;
         } else {
            this.ветка[з.коридор() * 2 + з.ветка()]++;
         }
      }

      void упёрся(СвояШахта.Забой з) {
         if (з.ветка() < 0) {
            this.закрыт[з.коридор()] = true;
         } else {
            this.веткаЗакрыта[з.коридор() * 2 + з.ветка()] = true;
         }
      }

      void закрыть(int коридор) {
         this.закрыт[коридор] = true;
         this.веткаЗакрыта[коридор * 2] = true;
         this.веткаЗакрыта[коридор * 2 + 1] = true;
      }

      int коридорГде(class_2338 ноги) {
         if (this.площадка == null) {
            return -1;
         } else {
            for (int к = 0; к < 2; к++) {
               int d = this.вбок(к);
               if ((ноги.method_10263() - this.площадка.method_10263()) * СвояШахта.СТОРОНЫ[d][0]
                     + (ноги.method_10260() - this.площадка.method_10260()) * СвояШахта.СТОРОНЫ[d][1]
                  > 0) {
                  return к;
               }
            }

            return -1;
         }
      }

      List<class_2338> клетки() {
         List<class_2338> клетки = new ArrayList<>();
         if (this.площадка == null) {
            return клетки;
         } else {
            for (int к = 0; к < 2; к++) {
               for (int i = 1; i <= this.длина[к]; i++) {
                  клетки.add(this.вКоридоре(к, i));
                  if (i % 4 == 0) {
                     for (int бок = 0; бок < 2; бок++) {
                        int до = i <= this.веткиДо[к] ? 16 : (i == this.длина[к] ? this.ветка[к * 2 + бок] : 0);

                        for (int j = 1; j <= до; j++) {
                           клетки.add(this.вВетке(к, i, бок, j));
                        }
                     }
                  }
               }
            }

            return клетки;
         }
      }

      class_2487 save() {
         class_2487 т = new class_2487();
         if (this.площадка != null) {
            т.method_10544("landing", this.площадка.method_10063());
            т.method_10569("along", this.вдоль);
            т.method_10539("length", this.длина);
            т.method_10539("branchesUpTo", this.веткиДо);
            т.method_10539("branch", this.ветка);
            т.method_10570("closed", new byte[]{(byte)(this.закрыт[0] ? 1 : 0), (byte)(this.закрыт[1] ? 1 : 0)});
            byte[] ветки = new byte[4];

            for (int i = 0; i < 4; i++) {
               ветки[i] = (byte)(this.веткаЗакрыта[i] ? 1 : 0);
            }

            т.method_10570("branchClosed", ветки);
         }

         return т;
      }

      void load(class_2487 т) {
         this.площадка = null;
         Arrays.fill(this.длина, 0);
         Arrays.fill(this.закрыт, false);
         Arrays.fill(this.веткиДо, 0);
         Arrays.fill(this.ветка, 0);
         Arrays.fill(this.веткаЗакрыта, false);
         if (т.method_10545("landing")) {
            this.площадка = class_2338.method_10092(т.method_10537("landing").orElse(0L));
            this.вдоль = Math.floorMod(т.method_10550("along").orElse(0), 4);
            int[] длина = т.method_10561("length").orElse(new int[0]);
            int[] веткиДо = т.method_10561("branchesUpTo").orElse(new int[0]);
            int[] ветка = т.method_10561("branch").orElse(new int[0]);
            byte[] закрыт = т.method_10547("closed").orElse(new byte[0]);
            byte[] ветки = т.method_10547("branchClosed").orElse(new byte[0]);

            for (int i = 0; i < 2; i++) {
               this.длина[i] = i < длина.length ? Math.max(0, Math.min(64, длина[i])) : 0;
               this.веткиДо[i] = i < веткиДо.length ? веткиДо[i] : 0;
               this.закрыт[i] = i < закрыт.length && закрыт[i] != 0;
            }

            for (int i = 0; i < 4; i++) {
               this.ветка[i] = i < ветка.length ? Math.max(0, Math.min(16, ветка[i])) : 0;
               this.веткаЗакрыта[i] = i < ветки.length && ветки[i] != 0;
            }
         }
      }
   }
}
