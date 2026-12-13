package net.donila.friend.task;

import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1277;
import net.minecraft.class_1301;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2487;
import net.minecraft.class_3218;

public final class Инвентарь {
   public static final double С_КНОПКОЙ = 32.0;
   public static final double БЕЗ_КНОПКИ = 64.0;
   public static final double ТЫ_БЛИЖЕ = 10.0;
   static final long ВЫКИНУЛ_ПЕРЕРЫВ = 1200L;
   static final long НЕ_ДОШЁЛ_ПЕРЕРЫВ = 2400L;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   private Инвентарь.Запрос запрос;
   private boolean предупредил;
   private long выкинулФразаВ = -4611686018427387904L;
   private long неДошёлДо = -4611686018427387904L;
   private long смотрелВ = -4611686018427387904L;
   private class_1542 некудаПро;
   private long некудаДо;
   static final int НЕКУДА_ПЕРЕРЫВ = 100;

   public Инвентарь.Запрос запрос() {
      return this.запрос;
   }

   void снятьЗапрос() {
      this.запрос = null;
   }

   void разгрузился() {
      this.предупредил = false;
   }

   void неДошёл(long сейчас) {
      this.неДошёлДо = сейчас + 2400L;
   }

   class_2338 сундук(BoryaEntity who, class_3218 мир, double даль) {
      return мир.method_75260() < this.неДошёлДо ? null : Лишнее.сундук(who, мир, даль);
   }

   public static class_1657 ты(BoryaEntity who) {
      return who.method_73183()
         .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 10.0, кто -> class_1301.field_6155.test(кто) && кто.method_5805());
   }

   public void подбор(BoryaEntity who, class_238 коробка, Predicate<class_1542> берёт) {
      if (who.method_73183() instanceof class_3218 мир && who.bag() instanceof class_1277 мешок && Лишнее.забит(who)) {
         long сейчас = мир.method_75260();
         this.предупредить(who, мир, сейчас);
         if (this.запрос == null || сейчас - this.запрос.когда() > 40L) {
            for (class_1542 e : мир.method_8390(class_1542.class, коробка, ex -> ex.method_5805() && берёт.test(ex) && !мешок.method_27070(ex.method_6983()))) {
               if (e != this.некудаПро || сейчас >= this.некудаДо) {
                  boolean подарок = e.method_24921() instanceof class_1657;
                  if (подарок || Лишнее.нужнаДелу(who, e)) {
                     this.неВлезло(who, мир, e, подарок, сейчас);
                     return;
                  }
               }
            }
         }
      }
   }

   private void неВлезло(BoryaEntity who, class_3218 мир, class_1542 e, boolean подарок, long сейчас) {
      boolean кнопка = who.switched("ходить за мной");
      double даль = кнопка ? 32.0 : 64.0;
      class_2338 сундук = this.сундук(who, мир, даль);
      String что = e.method_6983().method_7964().getString();
      if (сундук == null || !кнопка && подарок) {
         if (сундук != null) {
            this.некудаПро = e;
            this.некудаДо = сейчас + 100L;
         } else {
            class_1799 выкинул = Лишнее.выкинуть(who);
            if (выкинул.method_7960()) {
               McFriend.LOGGER.info("Боря: инвентарь забит, {} не влезает, выкинуть нечего — лежит", что);
               this.некудаПро = e;
               this.некудаДо = сейчас + 100L;
            } else {
               McFriend.LOGGER
                  .info(
                     "Боря: инвентарь забит, до сундука не дойти — выкинул {} ×{}, беру {}",
                     new Object[]{выкинул.method_7964().getString(), выкинул.method_7947(), что}
                  );
               who.притянуть(e);
               class_1657 ты = ты(who);
               if (ты != null && сейчас - this.выкинулФразаВ >= 1200L && !who.злится() && who.ответить(Lines.ИНВ_ВЫКИНУЛ, ты)) {
                  this.выкинулФразаВ = сейчас;
               }
            }
         }
      } else {
         this.запрос = new Инвентарь.Запрос(e, сейчас, даль, кнопка);
         McFriend.LOGGER
            .info(
               "Боря: инвентарь забит, {} не влезает — схожу разгрузиться в сундук {}{}",
               new Object[]{что, сундук.method_23854(), кнопка ? " (с «Иди за мной», догоню)" : ""}
            );
      }
   }

   private void предупредить(BoryaEntity who, class_3218 мир, long сейчас) {
      if (!this.предупредил && who.switched("ходить за мной") && сейчас - this.смотрелВ >= 40L && !who.злится()) {
         Task дело = who.tasks().current();
         if (дело == null || дело instanceof Follow) {
            this.смотрелВ = сейчас;
            class_1657 ты = ты(who);
            if (ты != null && Лишнее.мест(who) != 0 && this.сундук(who, мир, 32.0) == null) {
               if (who.ответить(Lines.ИНВ_ЗАБИТ, ты)) {
                  this.предупредил = true;
                  McFriend.LOGGER.info("Боря: инвентарь забит, дом далеко — сказал тебе, что неплохо бы домой разгрузиться");
               }
            }
         }
      }
   }

   public class_2487 save() {
      class_2487 t = new class_2487();
      t.method_10556("Предупредил", this.предупредил);
      t.method_10544("ВыкинулФраза", this.выкинулФразаВ);
      t.method_10544("НеДошёлДо", this.неДошёлДо);
      return t;
   }

   public void load(class_2487 t) {
      this.предупредил = t.method_10577("Предупредил").orElse(false);
      this.выкинулФразаВ = t.method_10545("ВыкинулФраза") ? t.method_10537("ВыкинулФраза").orElse(0L) : -4611686018427387904L;
      this.неДошёлДо = t.method_10545("НеДошёлДо") ? t.method_10537("НеДошёлДо").orElse(0L) : -4611686018427387904L;
   }

   public record Запрос(class_1542 вещь, long когда, double даль, boolean кнопка) {
   }
}
