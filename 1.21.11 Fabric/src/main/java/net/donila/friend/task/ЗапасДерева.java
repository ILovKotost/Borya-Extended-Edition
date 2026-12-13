package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_3218;

public final class ЗапасДерева {
   static final int СЧИТАТЬ = 20;
   static final long НЕТ_ДЕРЕВЬЕВ = 12000L;
   private final List<ДеревянныеВещи.Заказ> нужны = new ArrayList<>();
   private long камняНетДо = -1L;
   static final long НЕТ_КАМНЯ = 12000L;
   private boolean камняПросил;
   private int копатьКамня;
   private boolean камняРядом;
   private class_2338 лесенка;
   private class_2350 лесенкаКуда = class_2350.field_11043;
   private int лесенкаГлубже;
   final List<class_2338> безКамня = new ArrayList<>();
   private class_1657 тыСтоишь;
   private class_243 тыГде;
   private long тыСтоишьС;
   private class_243 рядомПустоГде;
   private BoryaEntity.Подобрал видел;
   private long нетДеревьевДо = -1L;
   private boolean просилДерево;
   private class_2338 уличныйВерстак;
   String вопрос = "";
   String ответ = "";
   public static final String ВЕРСТАК = "верстак";
   public static final String ПОКАЖУ = "покажу";
   public static final String ГДЕ_ХОЧЕШЬ = "где хочешь";
   private UUID показывает;
   private class_2338 показано;
   private int вОкне;
   private int перемен;
   private boolean делатьРядом;
   private static final double ТЫ_РЯДОМ = 16.0;

   public boolean камняНет(class_3218 мир) {
      return мир.method_75260() < this.камняНетДо;
   }

   public void камняНетРядом(class_3218 мир) {
      this.камняНетДо = мир.method_75260() + 12000L;
      McFriend.LOGGER.info("Боря: добыча — камня до 64 блоков от дома нет, не ищу до {}", this.камняНетДо);
   }

   boolean камняПросил() {
      return this.камняПросил;
   }

   void попросилКамень() {
      this.камняПросил = true;
   }

   int копатьКамня() {
      return this.копатьКамня;
   }

   void копатьКамня(int сколько) {
      this.копатьКамня = Math.max(0, сколько);
   }

   boolean камняРядом() {
      return this.камняРядом;
   }

   void камняРядомПусто() {
      this.рядомПустоГде = this.тыГде;
      this.камняРядом = false;
   }

   void камняРядомХватит() {
      this.камняРядом = false;
   }

   class_1657 тыСтоишь() {
      return this.тыСтоишь;
   }

   class_2338 лесенка() {
      return this.лесенка;
   }

   class_2350 лесенкаКуда() {
      return this.лесенкаКуда;
   }

   int лесенкаГлубже() {
      return this.лесенкаГлубже;
   }

   void лесенка(class_2338 верх, class_2350 куда, int глубже) {
      this.лесенка = верх == null ? null : верх.method_10062();
      this.лесенкаКуда = куда;
      this.лесенкаГлубже = глубже;
   }

   public boolean ждётПоказа(UUID кто) {
      return кто != null && кто.equals(this.показывает) && this.показано == null;
   }

   public boolean показЖдёт() {
      return this.показывает != null && this.показано == null || "верстак".equals(this.вопрос) && "покажу".equals(this.ответ);
   }

   void ждатьПоказа(UUID кто) {
      this.показывает = кто;
      this.показано = null;
   }

   public void показал(class_2338 где) {
      this.показано = где.method_10062();
   }

   class_2338 показано() {
      return this.показано;
   }

   void показКончен() {
      this.показывает = null;
      this.показано = null;
   }

   public List<ДеревянныеВещи.Заказ> нужны() {
      return this.нужны;
   }

   public int вещиВОкне() {
      return this.вОкне;
   }

   private static int маска(List<ДеревянныеВещи.Заказ> вещи) {
      int маска = 0;

      for (ДеревянныеВещи.Заказ в : вещи) {
         маска |= в.бит();
      }

      return маска;
   }

   public int перемен() {
      return this.перемен;
   }

   public boolean ждётОтвета() {
      return "верстак".equals(this.вопрос);
   }

   public boolean ждётТвоегоОтвета() {
      return "верстак".equals(this.вопрос) && this.ответ.isEmpty();
   }

   public void ответил(String что) {
      if (this.ждётОтвета()) {
         this.ответ = что;
      }
   }

   public boolean просит(BoryaEntity who, class_1799 s) {
      if (!this.нужны.isEmpty() && ДеревянныеВещи.добыча()) {
         for (ДеревянныеВещи.Заказ з : this.нужны) {
            if (ДеревянныеВещи.годна(з.вещь(), s) && (з.ступень() == ДеревянныеВещи.Ступень.ДЕРЕВО || !ДеревянныеВещи.хуже(з.вещь(), List.of(s), з.ступень()))) {
               return true;
            }
         }

         return ДеревянныеВещи.камень(s)
            ? ДеревянныеВещи.камняУНего(who) < ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(this.нужны))
            : ДеревянныеВещи.дерево(s) && !ДеревянныеВещи.хватит(ДеревянныеВещи.вМешке(who), this.нужны, false);
      } else {
         return false;
      }
   }

   boolean деревьевНет(class_3218 мир) {
      return мир.method_75260() < this.нетДеревьевДо;
   }

   public void нетДеревьев(class_3218 мир) {
      this.нетДеревьевДо = мир.method_75260() + 12000L;
      McFriend.LOGGER.info("Боря: добыча — деревьев нет, в поход не раньше {}", this.нетДеревьевДо);
   }

   boolean просилДерево() {
      return this.просилДерево;
   }

   void попросилДерево() {
      this.просилДерево = true;
   }

   class_2338 уличныйВерстак() {
      return this.уличныйВерстак;
   }

   void уличныйВерстак(class_2338 где) {
      this.уличныйВерстак = где == null ? null : где.method_10062();
   }

   public void тик(BoryaEntity who) {
      if (who.method_73183() instanceof class_3218 мир) {
         List<ДеревянныеВещи.Заказ> теперь = who.field_6012 % 20 == 0 ? ДеревянныеВещи.нужныВсегда(who) : null;
         if (теперь != null) {
            this.вОкне = маска(теперь);
         }

         if (!ДеревянныеВещи.добыча()) {
            this.нужны.clear();
            this.вопрос = "";
            this.ответ = "";
         } else {
            BoryaEntity.Подобрал п = who.подобрал();
            if (п != null && п != this.видел) {
               this.видел = п;
               this.подарок(who, п);
               if (п.от() != null && (ДеревянныеВещи.дерево(п.что()) || ДеревянныеВещи.камень(п.что()) || ДеревянныеВещи.Вещь.из(п.что()) != null)) {
                  this.перемен++;
               }
            }

            if (теперь != null) {
               if (!теперь.equals(this.нужны)) {
                  McFriend.LOGGER.info("Боря: добыча — нужно {} (было {})", теперь, this.нужны);
                  this.нужны.clear();
                  this.нужны.addAll(теперь);
                  this.перемен++;
               }

               if (!this.деревьевНет(мир)) {
                  this.просилДерево = false;
               }

               if (ДеревянныеВещи.каменные(this.нужны).isEmpty()
                  || ДеревянныеВещи.камняУНего(who) >= ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(this.нужны))) {
                  this.камняПросил = false;
                  this.копатьКамня = 0;
               }

               this.тыСтоишь(мир, who);
               this.камняРядом = this.считатьКамняРядом(мир, who);
               this.делатьРядом = !this.камняРядом && this.считатьДелатьРядом(мир, who);
            }
         }
      }
   }

   boolean делатьРядом() {
      return this.делатьРядом;
   }

   private boolean считатьДелатьРядом(class_3218 мир, BoryaEntity who) {
      if (who.дом().дом() == null
         && !this.нужны.isEmpty()
         && this.тыСтоишь != null
         && мир.method_75260() - this.тыСтоишьС >= 60L
         && !who.ordered()
         && !who.method_6113()
         && !who.method_5799()
         && !who.вОбмороке()
         && !who.злится()
         && !(who.method_5739(this.тыСтоишь) > 16.0)) {
         if (who.tasks().current() instanceof Follow за && за.стоитРядом(who)) {
            List<ДеревянныеВещи.Заказ> делать = ДеревянныеВещи.сделаетИз(who, мир, this.нужны, ДеревянныеВещи.камняУНего(who));
            boolean верстак = ДеревянныеВещи.верстакВМешке(who) || ДеревянныеВещи.верстакРядом(мир, who.method_24515()) != null;
            return !делать.isEmpty() && ДеревянныеВещи.хватит(ДеревянныеВещи.вМешке(who), делать, !верстак);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void тыСтоишь(class_3218 мир, BoryaEntity who) {
      class_1657 ты = мир.method_18460(who, 16.0);
      if (ты != null && !ты.method_7325()) {
         if (ты != this.тыСтоишь || this.тыГде == null || ты.method_73189().method_1022(this.тыГде) > 1.0) {
            this.тыСтоишь = ты;
            this.тыГде = ты.method_73189();
            this.тыСтоишьС = мир.method_75260();
         }
      } else {
         this.тыСтоишь = null;
         this.тыГде = null;
      }
   }

   private boolean считатьКамняРядом(class_3218 мир, BoryaEntity who) {
      if (who.дом().дом() != null
         || this.тыСтоишь == null
         || мир.method_75260() - this.тыСтоишьС < 60L
         || this.тыГде == this.рядомПустоГде
         || who.запасБлоков().отпущен()) {
         return false;
      } else if (who.ordered()
         || who.method_6113()
         || who.method_5799()
         || who.вОбмороке()
         || who.злится()
         || who.method_5739(this.тыСтоишь) > 16.0
         || Кирка.ступеньКирки() < 1
         || !who.естьКирка()) {
         return false;
      } else if (ЗапасБлоков.днём(мир)
         && !Sleep.тыЛёг(мир, who)
         && !(who.meters().value("энергия") < 5.0)
         && (!мир.method_8419() || !мир.method_8520(this.тыСтоишь.method_24515().method_10084()))) {
         Task дело = who.tasks().current();
         return дело == null || дело instanceof NothingToDo || дело instanceof КопаетКамень || дело instanceof Follow за && за.стоитРядом(who)
            ? !ДеревянныеВещи.ждутКамня(this.нужны, ДеревянныеВещи.камняУНего(who)).isEmpty()
            : false;
      } else {
         return false;
      }
   }

   private void подарок(BoryaEntity who, BoryaEntity.Подобрал п) {
      if (п.от() != null && !this.нужны.isEmpty()) {
         if (ДеревянныеВещи.камень(п.что())) {
            if (камняНеХватало(who, п, this.нужны)) {
               who.ответить(Lines.КАМЕНЬ_СПАСИБО, п.от());
            }

            McFriend.LOGGER
               .info(
                  "Боря: добыча — ты дал камня {} {}, у меня теперь {}",
                  new Object[]{п.что().method_7947(), п.что().method_7909(), ДеревянныеВещи.камняУНего(who)}
               );
         } else if (ДеревянныеВещи.дерево(п.что())) {
            ДеревянныеВещи.Дерево сейчас = ДеревянныеВещи.вМешке(who);
            int было = Math.max(0, сейчас.вДосках() - вДосках(п.что()));
            if (было < ДеревянныеВещи.досокНа(this.нужны, false, сейчас.палок())) {
               who.ответить(Lines.ИНСТР_СПАСИБО, п.от());
            }

            McFriend.LOGGER.info("Боря: добыча — ты дал {} {}, досок было {}", new Object[]{п.что().method_7947(), п.что().method_7909(), было});
         }
      }
   }

   static boolean камняНеХватало(BoryaEntity who, BoryaEntity.Подобрал п, List<ДеревянныеВещи.Заказ> нужны) {
      if (ДеревянныеВещи.добыча() && ДеревянныеВещи.камень(п.что())) {
         int было = Math.max(0, ДеревянныеВещи.камняУНего(who) - п.что().method_7947());
         return было < ДеревянныеВещи.камняНа(ДеревянныеВещи.каменные(нужны));
      } else {
         return false;
      }
   }

   private static int вДосках(class_1799 s) {
      if (ДеревянныеВещи.бревно(s)) {
         return s.method_7947() * 4;
      } else {
         return ДеревянныеВещи.доска(s) ? s.method_7947() : 0;
      }
   }

   public void сохранить(class_2487 t) {
      t.method_10544("ДеревоНетДо", this.нетДеревьевДо);
      t.method_10556("ДеревоПросил", this.просилДерево);
      if (this.уличныйВерстак != null) {
         t.method_10544("ДеревоУличныйВерстак", this.уличныйВерстак.method_10063());
      }

      t.method_10544("КаменьНетДо", this.камняНетДо);
      t.method_10556("КаменьПросил", this.камняПросил);
      if (this.лесенка != null) {
         t.method_10544("КаменьЛесенка", this.лесенка.method_10063());
         t.method_10569("КаменьЛесенкаКуда", this.лесенкаКуда.method_10161());
         t.method_10569("КаменьЛесенкаГлубже", this.лесенкаГлубже);
      }
   }

   public void прочитать(class_2487 t, long сейчас) {
      this.нетДеревьевДо = t.method_10545("ДеревоНетДо") ? Math.min(t.method_10537("ДеревоНетДо").orElse(0L), сейчас + 12000L) : -1L;
      this.просилДерево = t.method_10577("ДеревоПросил").orElse(false);
      this.уличныйВерстак = t.method_10545("ДеревоУличныйВерстак") ? class_2338.method_10092(t.method_10537("ДеревоУличныйВерстак").orElse(0L)) : null;
      this.камняНетДо = t.method_10545("КаменьНетДо") ? Math.min(t.method_10537("КаменьНетДо").orElse(0L), сейчас + 12000L) : -1L;
      this.камняПросил = t.method_10577("КаменьПросил").orElse(false);
      this.лесенка = t.method_10545("КаменьЛесенка") ? class_2338.method_10092(t.method_10537("КаменьЛесенка").orElse(0L)) : null;
      this.лесенкаКуда = class_2350.method_10139(t.method_10550("КаменьЛесенкаКуда").orElse(0));
      this.лесенкаГлубже = t.method_10550("КаменьЛесенкаГлубже").orElse(0);
   }
}
