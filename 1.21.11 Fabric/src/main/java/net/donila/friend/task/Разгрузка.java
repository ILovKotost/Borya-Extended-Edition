package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_3218;

public final class Разгрузка implements Task {
   static final int RANK = 1;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 20;
   static final int НЕТ_СУНДУКА = 180;
   static final double ДАЛЬ = 64.0;
   private final КСундуку поход = new КСундуку(64.0);
   private class_2338 решено;
   private long смотрелВ = -4611686018427387904L;
   private boolean кончил;

   @Override
   public String name() {
      return "кладёт лишнее в сундук";
   }

   @Override
   public String doing() {
      return this.поход.сундук() == null ? "" : "сундук " + this.поход.сундук().method_23854();
   }

   @Override
   public int rank() {
      return 1;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.tasks().current() == this) {
         return !this.кончил;
      } else if (!who.ordered() && !who.method_6113() && !who.method_5799() && !who.вОбмороке() && who.method_73183() instanceof class_3218 мир) {
         Task сейчас = who.tasks().current();
         if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle)) {
            return false;
         } else {
            long t = мир.method_75260();
            if (t - this.смотрелВ < 20L) {
               return this.решено != null;
            } else {
               this.смотрелВ = t;
               this.решено = null;
               if (who.дом().дом() != null && who.запасБлоков().уСвоегоДома(who) && Лишнее.мест(who) >= 9) {
                  this.решено = who.инвентарь().сундук(who, мир, 64.0);
                  if (this.решено == null) {
                     this.смотрелВ = t + 180L;
                  }

                  return this.решено != null;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      long сейчас = who.method_73183().method_75260();
      if (this.решено == null) {
         this.кончил = true;
      } else {
         McFriend.LOGGER.info("Боря: инвентарь — лишнего {} мест, несу в сундук {}", Лишнее.мест(who), this.решено.method_23854());
         this.поход.начать(who, this.решено, сейчас);
         this.решено = null;
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (!this.кончил && who.method_73183() instanceof class_3218 мир) {
         long var5 = мир.method_75260();
         switch (this.поход.тик(who, мир, var5)) {
            case ИДЁТ:
            default:
               break;
            case ГОТОВО:
               this.кончил = true;
               break;
            case НЕ_ДОШЁЛ:
               who.инвентарь().неДошёл(var5);
               this.кончил = true;
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил;
   }

   @Override
   public void end(BoryaEntity who) {
      this.поход.стоп(who);
      if (who.method_73183() instanceof class_3218 мир) {
         this.поход.закрыть(мир);
      }

      if (this.поход.положено > 0) {
         who.инвентарь().разгрузился();
      }

      this.поход.положено = 0;
      this.смотрелВ = who.method_73183().method_75260();
   }
}
