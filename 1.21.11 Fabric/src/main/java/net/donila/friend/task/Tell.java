package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeEvents;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Zones;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

final class Tell implements Task {
   static final int RANK = 1;
   static final double БЛИЗКО = 2.5;
   static final double БЛИЗКО_ЗАПАС = 1.0;
   static final double ИЗ_СЕРЕДИНЫ = 8.0;
   static final int INNER = 1;
   static final int OUTER = 2;
   static final int DOWN = 4;
   static final int UP = 3;
   static final int ОТ_СТЕНЫ = 2;
   static final int ДО_ПОСТРОЙКИ = 3;
   static final int ПОЛ_НИЖЕ = 3;
   static final double ДОШЁЛ = 0.6;
   static final double ПОЧТИ_ДОШЁЛ = 2.5;
   static final int БЛОКОВ_ДО = 4096;
   static final double REAIM = 2.0;
   static final int CHECK = 10;
   static final int GIVE_UP = 600;
   static final int REST = 40;
   static final int ДЕРЖАТЬ = 20;
   static final int ДОВЕРНУТЬСЯ = 30;
   static final int ВЕЩЕЙ = 10;
   static final int ВЗГЛЯДОВ = 4;
   private static final double[] ПОДЪЁМ = new double[]{0.15, -0.1, 0.25, 0.0};
   static final double КОМНАТА = 12.0;
   static final double ВДАЛЬ = 6.0;
   static final int ИСКАТЬ_ВИДНЫЙ = 16;
   static final int ПОСЛЕ_ВЗГЛЯДА = 10;
   private Tell.Шаг шаг = Tell.Шаг.ЗАЙТИ;
   private class_1657 player;
   private class_2338 aim;
   private class_243 aimedFrom;
   private int trip = -1;
   private boolean walking;
   private int walked;
   private int rest;
   private int nextCheck;
   private int nextLook;
   private class_2338 место;
   private boolean вКомнате;
   private Set<class_2338> комната = Set.of();
   private List<class_2338> блоки = List.of();
   private HomeEvents.Сказано готово;
   private List<Tell.Взгляд> взгляды = List.of();
   private int номер;
   private int едет;
   private int держит;
   private boolean осмотрелся;
   private boolean изДома;
   private boolean сказал;
   private HomeEvents.Сказано сказано;
   private boolean глаза;

   @Override
   public String name() {
      return "сказать тебе";
   }

   @Override
   public int rank() {
      return 1;
   }

   @Override
   public String doing() {
      return switch (this.шаг) {
         case ЗАЙТИ -> this.вКомнате ? "идёт в дом" : "идёт к постройке";
         case ОСМОТР -> "осматривается";
         case К_ТЕБЕ -> this.rest > 0 ? "пережидает" : (this.walking ? "идёт к тебе" : "рядом");
         case ПОВОРОТ -> "поворачивается к тебе";
         case ГОВОРИТ -> "говорит тебе";
         case ОТЛОЖИЛ -> "не дойти, ждёт минуту";
      };
   }

   @Override
   public boolean claims(BoryaEntity who) {
      HomeEvents события = who.событияДома();
      if (!события.ждёт() || события.отложена(who.method_73183().method_75260())) {
         return false;
      } else if (who.злится()) {
         return false;
      } else if (!who.погода().снаружиДождь() && !who.погода().вСухомУДождя() || who.погода().вУкрытии() && вДоме(who, события)) {
         this.look(who);
         return this.player != null && события.тыУПостройки(this.player) && !who.bubble().говорит() && !who.шахта().нельзяЗаТобой();
      } else {
         return false;
      }
   }

   private static boolean вДоме(BoryaEntity who, HomeEvents события) {
      Zones.Зона з = события.зона();
      return з != null
         && who.method_23318() >= з.низ() - 1
         && who.method_23318() <= з.верх() + 1
         && HomeGuess.внутри(з, who.method_23317(), who.method_23321());
   }

   @Override
   public void begin(BoryaEntity who) {
      this.шаг = Tell.Шаг.ЗАЙТИ;
      this.aim = null;
      this.aimedFrom = null;
      this.trip = -1;
      this.walking = false;
      this.walked = 0;
      this.rest = 0;
      this.nextCheck = 0;
      this.готово = null;
      this.взгляды = List.of();
      this.номер = 0;
      this.осмотрелся = false;
      this.изДома = false;
      this.сказал = false;
      this.сказано = null;
      this.глаза = false;
      this.гдеВстать(who);
      if (this.место == null) {
         McFriend.LOGGER
            .info("Боря: иду сказать тебе — у постройки встать негде, осмотрюсь у тебя; ты в {} бл", String.format("%.0f", who.method_5739(this.player)));
         this.шаг = Tell.Шаг.К_ТЕБЕ;
      } else {
         McFriend.LOGGER
            .info(
               "Боря: иду сказать тебе — сперва {} {}; ты в {} бл",
               new Object[]{
                  this.вКомнате ? "в дом, в середину, мест в комнате " + this.комната.size() + ", —" : "к постройке, комнаты нет, —",
                  this.место.method_23854(),
                  String.format("%.0f", who.method_5739(this.player))
               }
            );
         if (this.дошёл(who, false)) {
            this.осмотреться(who);
         } else {
            who.безЛопаты(true);
            who.hurry(true);
            who.вплавь(true);
            if (!who.sendTo(this.место)) {
               this.отложить(who, "дороги нет");
            } else {
               this.trip = who.trip();
               this.walking = true;
               this.walked = 0;
            }
         }
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      if (this.шаг == Tell.Шаг.ОТЛОЖИЛ) {
         return true;
      } else {
         return this.шаг == Tell.Шаг.ГОВОРИТ
            ? !this.сказал || !who.bubble().моя(this)
            : this.player == null || !who.событияДома().ждёт() || !who.событияДома().тыУПостройки(this.player);
      }
   }

   @Override
   public void end(BoryaEntity who) {
      this.спугнули(who);
      who.событияДома().договорил();
      if (this.mine(who)) {
         who.stop();
      }

      who.hurry(false);
      who.вплавь(false);
      who.безЛопаты(false);
      this.отпуститьГлаза(who);
      this.aim = null;
      this.aimedFrom = null;
      this.trip = -1;
      this.walking = false;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.player != null && this.player.method_73183() != who.method_73183()) {
         this.player = null;
      }

      this.look(who);
      if (this.player != null) {
         switch (this.шаг) {
            case ЗАЙТИ:
               this.заходит(who);
               break;
            case ОСМОТР:
               this.осматривает(who);
               break;
            case К_ТЕБЕ:
               this.кТебе(who);
               break;
            case ПОВОРОТ:
               this.поворачивается(who);
            case ГОВОРИТ:
            case ОТЛОЖИЛ:
         }
      }
   }

   private void гдеВстать(BoryaEntity who) {
      this.место = null;
      this.вКомнате = false;
      this.комната = Set.of();
      this.блоки = List.of();
      Zones.Зона з = who.событияДома().зона();
      if (з != null && who.method_73183() instanceof class_3218 мир) {
         List<class_2338> места = HomeGuess.места(мир, з, who.method_17682());
         if (!места.isEmpty()) {
            this.вКомнате = true;
            this.комната = new HashSet<>(места);
            this.место = середина(места, this.player);
         } else {
            this.блоки = блоки(мир, з);
            this.место = this.уПостройки(who, мир, з);
         }
      }
   }

   private static class_2338 середина(List<class_2338> места, class_1657 ты) {
      double x = 0.0;
      double y = 0.0;
      double z = 0.0;

      for (class_2338 p : места) {
         x += p.method_10263() + 0.5;
         y += p.method_10264();
         z += p.method_10260() + 0.5;
      }

      x /= места.size();
      y /= места.size();
      z /= места.size();
      class_2338 твоя = ты == null ? null : ты.method_24515();
      class_2338 лучше = null;
      double ближе = Double.MAX_VALUE;

      for (class_2338 p : места) {
         if (!p.equals(твоя)) {
            double dx = p.method_10263() + 0.5 - x;
            double dy = p.method_10264() - y;
            double dz = p.method_10260() + 0.5 - z;
            double даль = dx * dx + dy * dy + dz * dz;
            if (даль < ближе) {
               ближе = даль;
               лучше = p;
            }
         }
      }

      return лучше;
   }

   private class_2338 уПостройки(BoryaEntity who, class_3218 мир, Zones.Зона з) {
      if (this.блоки.isEmpty()) {
         return null;
      } else {
         int x0 = Integer.MAX_VALUE;
         int x1 = Integer.MIN_VALUE;
         int z0 = Integer.MAX_VALUE;
         int z1 = Integer.MIN_VALUE;
         List<class_2338> стены = new ArrayList<>();

         for (class_2338 p : this.блоки) {
            x0 = Math.min(x0, p.method_10263());
            x1 = Math.max(x1, p.method_10263());
            z0 = Math.min(z0, p.method_10260());
            z1 = Math.max(z1, p.method_10260());
            if (стена(мир, p)) {
               стены.add(p);
            }
         }

         class_243 с = центр(this.блоки);
         Spots.Columns колонны = Spots.of(мир);
         class_2338 твоя = this.player == null ? null : this.player.method_24515();
         class_2338 лучше = null;
         double ближе = Double.MAX_VALUE;
         double кБоре = Double.MAX_VALUE;

         for (int x = x0 - 3; x <= x1 + 3; x++) {
            for (int z = z0 - 3; z <= z1 + 3; z++) {
               if (колонны.loaded(x, z)) {
                  class_2338 ноги = Spots.ground(мир, x, z, з.низ(), 3, 1, who.method_17682());
                  if (ноги != null && !ноги.equals(твоя) && до(стены, ноги, true) >= 2 && до(this.блоки, ноги, false) <= 3) {
                     double dx = x + 0.5 - с.field_1352;
                     double dz = z + 0.5 - с.field_1350;
                     double даль = dx * dx + dz * dz;
                     double боря = ноги.method_10262(who.method_24515());
                     if (даль < ближе - 1.0E-6 || даль < ближе + 1.0E-6 && боря < кБоре) {
                        лучше = ноги;
                        ближе = даль;
                        кБоре = боря;
                     }
                  }
               }
            }
         }

         return лучше;
      }
   }

   private static int до(List<class_2338> блоки, class_2338 ноги, boolean вРост) {
      int ближе = Integer.MAX_VALUE;

      for (class_2338 p : блоки) {
         if (!вРост || p.method_10264() >= ноги.method_10264() && p.method_10264() <= ноги.method_10264() + 1) {
            ближе = Math.min(ближе, Math.max(Math.abs(p.method_10263() - ноги.method_10263()), Math.abs(p.method_10260() - ноги.method_10260())));
         }
      }

      return ближе;
   }

   private static boolean стена(class_3218 мир, class_2338 p) {
      class_2680 s = мир.method_8320(p);
      if (!HomeGuess.мебель(s) && !(s.method_26204() instanceof class_2323) && s.method_26213() <= 0) {
         class_265 форма = s.method_26220(мир, p);
         return !форма.method_1110() && форма.method_1105(class_2351.field_11052) > 0.5;
      } else {
         return false;
      }
   }

   private static List<class_2338> блоки(class_3218 мир, Zones.Зона з) {
      Placed отметки = Placed.of(мир);
      List<class_2338> блоки = new ArrayList<>();
      int x0 = Integer.MAX_VALUE;
      int x1 = Integer.MIN_VALUE;
      int z0 = Integer.MAX_VALUE;
      int z1 = Integer.MIN_VALUE;

      for (int i = 0; i < з.x().length; i++) {
         x0 = Math.min(x0, (int)Math.floor(з.x()[i]));
         x1 = Math.max(x1, (int)Math.ceil(з.x()[i]));
         z0 = Math.min(z0, (int)Math.floor(з.z()[i]));
         z1 = Math.max(z1, (int)Math.ceil(з.z()[i]));
      }

      for (int y = з.низ(); y < з.верх(); y++) {
         for (int x = x0; x < x1; x++) {
            for (int z = z0; z < z1; z++) {
               if (HomeGuess.внутри(з, x + 0.5, z + 0.5)) {
                  class_2338 p = new class_2338(x, y, z);
                  if (отметки.есть(p)) {
                     блоки.add(p);
                     if (блоки.size() >= 4096) {
                        return блоки;
                     }
                  }
               }
            }
         }
      }

      return блоки;
   }

   private void заходит(BoryaEntity who) {
      if (this.дошёл(who, false)) {
         if (this.mine(who)) {
            who.stop();
         }

         this.walking = false;
         this.осмотреться(who);
      } else if (!this.mine(who)) {
         this.walking = false;
         if (this.дошёл(who, true)) {
            this.осмотреться(who);
         } else {
            this.отложить(who, String.format("ноги встали в %.0f бл от места", Math.sqrt(who.method_24515().method_10262(this.место))));
         }
      } else {
         if (++this.walked > 600) {
            this.отложить(who, "за 30 с не дошёл");
         }
      }
   }

   private boolean дошёл(BoryaEntity who, boolean почти) {
      if (this.место == null) {
         return false;
      } else {
         class_2338 тут = who.method_24515();
         if (this.вКомнате) {
            if (!this.комната.contains(тут)) {
               return false;
            }

            if (почти) {
               return true;
            }
         }

         double dx = who.method_23317() - (this.место.method_10263() + 0.5);
         double dz = who.method_23321() - (this.место.method_10260() + 0.5);
         return Math.abs(тут.method_10264() - this.место.method_10264()) <= 1 && Math.hypot(dx, dz) <= (почти ? 2.5 : 0.6);
      }
   }

   private void отложить(BoryaEntity who, String почему) {
      if (this.mine(who)) {
         who.stop();
      }

      this.walking = false;
      this.шаг = Tell.Шаг.ОТЛОЖИЛ;
      who.событияДома().отложить(who.method_73183().method_75260());
      McFriend.LOGGER.info("Боря: {} — {}; реплика подождёт минуту", this.вКомнате ? "в дом не пройти" : "к постройке не подойти", почему);
   }

   private void осмотреться(BoryaEntity who) {
      this.шаг = Tell.Шаг.ОСМОТР;
      this.готово = who.событияДома().приготовить(who);
      if (this.готово != null) {
         List<Tell.Взгляд> взгляды = new ArrayList<>();
         if (this.готово.фраза().наВещи()) {
            for (HomeEvents.Вещь вещь : this.какиеВещи(who)) {
               взгляды.add(new Tell.Взгляд(вещь.где(), вещь));
            }

            McFriend.LOGGER.info("Боря: осматриваю новые вещи — {} из {}", взгляды.size(), this.готово.вещи().size());
         }

         if (взгляды.isEmpty()) {
            List<class_243> точки = this.вКомнате ? this.комнату(who) : this.постройку(who);

            for (class_243 точка : точки) {
               взгляды.add(new Tell.Взгляд(точка, null));
            }

            McFriend.LOGGER.info("Боря: оглядываю {} — взглядов {}", this.вКомнате ? "комнату" : "постройку", точки.size());
         }

         class_243 глаза = who.method_33571();
         Tell.Круг круг = this.круг(who);
         взгляды.sort(Comparator.comparingDouble(в -> круг.где(глаза, в.где())));
         this.взгляды = взгляды;
         this.глаза = true;
         this.смотретьНа(who, 0);
      }
   }

   private List<HomeEvents.Вещь> какиеВещи(BoryaEntity who) {
      List<HomeEvents.Вещь> видно = new ArrayList<>();

      for (HomeEvents.Вещь вещь : this.готово.вещи()) {
         if (видна(who, вещь)) {
            видно.add(вещь);
            if (видно.size() >= 10) {
               break;
            }
         }
      }

      return видно;
   }

   private static boolean видна(BoryaEntity who, HomeEvents.Вещь вещь) {
      for (long клетка : вещь.клетки()) {
         if (Sights.видноВКлетке(who, class_2338.method_10092(клетка))) {
            return true;
         }
      }

      return false;
   }

   private List<class_243> комнату(BoryaEntity who) {
      class_243 глаза = who.method_33571();
      double кТебе = Math.atan2(this.player.method_23321() - глаза.field_1350, this.player.method_23317() - глаза.field_1352);
      List<class_243> точки = new ArrayList<>();

      for (int i = 1; i <= 4; i++) {
         double угол = кТебе + i * 2.0 * Math.PI / 5.0;
         class_243 куда = new class_243(Math.cos(угол), ПОДЪЁМ[(i - 1) % ПОДЪЁМ.length], Math.sin(угол)).method_1029();
         class_3965 стена = who.method_73183()
            .method_17742(new class_3959(глаза, глаза.method_1019(куда.method_1021(12.0)), class_3960.field_23142, class_242.field_1348, who));
         точки.add(стена.method_17783() == class_240.field_1333 ? глаза.method_1019(куда.method_1021(6.0)) : стена.method_17784());
      }

      return точки;
   }

   private List<class_243> постройку(BoryaEntity who) {
      if (this.блоки.isEmpty() && who.событияДома().зона() != null && who.method_73183() instanceof class_3218 мир) {
         this.блоки = блоки(мир, who.событияДома().зона());
      }

      if (this.блоки.isEmpty()) {
         return List.of();
      } else {
         class_243 глаза = who.method_33571();
         Tell.Круг круг = this.круг(who);
         List<class_2338> поКругу = new ArrayList<>(this.блоки);
         поКругу.sort(Comparator.comparingDouble(p -> круг.где(глаза, class_243.method_24953(p))));
         List<class_243> точки = new ArrayList<>();
         int n = поКругу.size();

         for (int i = 0; i < 4; i++) {
            int k = n == 1 ? 0 : (int)Math.round(i * (n - 1) / 3.0);
            class_243 точка = видный(who, поКругу, k);
            if (точка != null && !точки.contains(точка)) {
               точки.add(точка);
            }
         }

         return точки;
      }
   }

   private static class_243 видный(BoryaEntity who, List<class_2338> поКругу, int k) {
      for (int шаг = 0; шаг <= 16; шаг++) {
         for (int i : new int[]{k + шаг, k - шаг}) {
            if (i >= 0 && i < поКругу.size() && Sights.видноВКлетке(who, поКругу.get(i))) {
               return class_243.method_24953((class_2382)поКругу.get(i));
            }
         }
      }

      return null;
   }

   private Tell.Круг круг(BoryaEntity who) {
      class_243 глаза = who.method_33571();
      Zones.Зона з = who.событияДома().зона();
      boolean внутри = this.вКомнате || this.блоки.isEmpty() || з != null && HomeGuess.внутри(з, who.method_23317(), who.method_23321());
      return new Tell.Круг(угол(глаза, внутри ? this.player.method_73189() : центр(this.блоки)), внутри);
   }

   private void смотретьНа(BoryaEntity who, int номер) {
      this.номер = номер;
      this.едет = 0;
      this.держит = -1;
      if (номер < this.взгляды.size()) {
         who.eyes().смотреть(this.взгляды.get(номер).где(), false);
      }
   }

   private void осматривает(BoryaEntity who) {
      if (this.готово != null) {
         if (this.номер >= this.взгляды.size()) {
            this.осмотрелся = true;
            this.послеОсмотра(who);
         } else if (this.держит >= 0) {
            if (++this.держит >= 20) {
               Tell.Взгляд в = this.взгляды.get(this.номер);
               if (в.вещь() != null) {
                  this.готово.осмотрел(в.вещь());
               }

               this.смотретьНа(who, this.номер + 1);
            }
         } else {
            if (who.eyes().наЦели() || ++this.едет >= 30) {
               this.держит = 0;
            }
         }
      }
   }

   private void послеОсмотра(BoryaEntity who) {
      if (this.рядом(who, 0.0)) {
         this.повернуться(who, false);
      } else if (this.изДома(who)) {
         this.повернуться(who, true);
      } else {
         McFriend.LOGGER
            .info(
               "Боря: осмотрелся — иду к тебе, ты в {} бл{}",
               String.format("%.1f", who.method_5739(this.player)),
               who.событияДома().тыВДоме(this.player) ? "" : ", не в доме"
            );
         this.шаг = Tell.Шаг.К_ТЕБЕ;
         this.отпуститьГлаза(who);
         who.безЛопаты(false);
      }
   }

   private boolean рядом(BoryaEntity who, double запас) {
      return who.method_5739(this.player) <= 2.5 + запас && Sights.видно(who, this.player);
   }

   private boolean изДома(BoryaEntity who) {
      boolean вДоме = who.событияДома().тыВДоме(this.player) || this.комната.contains(this.player.method_24515());
      return вДоме && who.method_5739(this.player) <= 8.0 && Sights.видно(who, this.player);
   }

   private void повернуться(BoryaEntity who, boolean изДома) {
      this.шаг = Tell.Шаг.ПОВОРОТ;
      this.изДома = изДома;
      this.глаза = true;
      this.едет = 0;
      this.держит = -1;
      who.eyes().смотреть(this.player);
   }

   private void поворачивается(BoryaEntity who) {
      if (this.изДома ? this.изДома(who) : this.рядом(who, 1.0)) {
         who.eyes().смотреть(this.player);
         if (this.держит >= 0) {
            if (++this.держит >= 10) {
               this.сказать(who);
            }
         } else {
            if (who.eyes().наЦели() || ++this.едет >= 30) {
               this.держит = 0;
            }
         }
      } else {
         this.шаг = Tell.Шаг.К_ТЕБЕ;
         this.отпуститьГлаза(who);
         who.безЛопаты(false);
      }
   }

   private void сказать(BoryaEntity who) {
      McFriend.LOGGER.info("Боря: {} — {} бл, говорю", this.изДома ? "говорю из дома" : "дошёл до тебя", String.format("%.1f", who.method_5739(this.player)));
      this.сказано = who.событияДома().сказатьТебе(who, this);
      this.сказал = this.сказано != null;
      this.шаг = Tell.Шаг.ГОВОРИТ;
      if (this.сказано != null) {
         who.событияДома().говорит(this.сказано);
      }
   }

   private void спугнули(BoryaEntity who) {
      Task кто = who.tasks().вытесняет();
      if ((кто instanceof Fear || кто instanceof Boom || кто instanceof Foe) && this.шаг != Tell.Шаг.ОТЛОЖИЛ) {
         long сейчас = who.method_73183().method_75260();
         if (this.шаг == Tell.Шаг.ГОВОРИТ) {
            if (this.сказано != null) {
               this.сказано.несказано(сейчас);
               McFriend.LOGGER.info("Боря: спугнули на полуслове («{}») — через минуту скажу то же", кто.name());
            }
         } else {
            if (who.событияДома().ждёт()) {
               who.событияДома().отложить(сейчас);
               McFriend.LOGGER.info("Боря: спугнули («{}») — скажу через минуту", кто.name());
            }
         }
      }
   }

   private void кТебе(BoryaEntity who) {
      Gaze.глазами(who, this.player);
      this.глаза = true;
      if (this.rest > 0) {
         this.rest--;
      } else if (this.рядом(who, 0.0)) {
         if (this.mine(who)) {
            who.stop();
         }

         who.hurry(false);
         this.walking = false;
         this.aim = null;
         if (this.осмотрелся) {
            this.повернуться(who, false);
         } else {
            this.осмотреться(who);
         }
      } else if (this.walking && this.mine(who)) {
         this.onTheWay(who);
      } else {
         this.aimAt(who);
      }
   }

   private void onTheWay(BoryaEntity who) {
      if (++this.walked > 600) {
         McFriend.LOGGER.info("Боря: до тебя не дойти, пережду");
         this.pause(who);
      } else if (who.field_6012 >= this.nextCheck) {
         this.nextCheck = who.field_6012 + 10;
         if (this.aimedFrom != null && this.player.method_73189().method_1025(this.aimedFrom) > 4.0) {
            this.aimAt(who);
         }
      }
   }

   private void aimAt(BoryaEntity who) {
      class_1657 ты = this.player;
      Spots.Columns колонны = Spots.of(who.method_73183());
      class_2338 spot = Spots.near(
         who.method_73183(), колонны, ты.method_24515(), 1, 2, 4, 3, who.method_24515(), who.method_17682(), место -> Sights.видноОттуда(who, место, ты)
      );
      if (spot == null) {
         spot = Spots.near(who.method_73183(), колонны, ты.method_24515(), 1, 2, 4, 3, who.method_24515(), who.method_17682());
      }

      if (spot != null && !spot.equals(who.method_24515())) {
         who.hurry(true);
         who.вплавь(true);
         if (!who.sendTo(spot)) {
            this.pause(who);
         } else {
            this.aim = spot;
            this.aimedFrom = ты.method_73189();
            this.trip = who.trip();
            this.walking = true;
            this.walked = 0;
            this.nextCheck = who.field_6012 + 10;
         }
      } else {
         this.pause(who);
      }
   }

   private void pause(BoryaEntity who) {
      if (this.mine(who)) {
         who.stop();
      }

      who.hurry(false);
      this.walking = false;
      this.aim = null;
      this.aimedFrom = null;
      this.trip = -1;
      this.rest = 40;
   }

   private boolean mine(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private void отпуститьГлаза(BoryaEntity who) {
      if (this.глаза) {
         who.eyes().отпустить();
         this.глаза = false;
      }
   }

   private static double угол(class_243 от, class_243 до) {
      return Math.toDegrees(Math.atan2(до.field_1350 - от.field_1350, до.field_1352 - от.field_1352));
   }

   private static class_243 центр(List<class_2338> блоки) {
      double x = 0.0;
      double y = 0.0;
      double z = 0.0;

      for (class_2338 p : блоки) {
         x += p.method_10263() + 0.5;
         y += p.method_10264() + 0.5;
         z += p.method_10260() + 0.5;
      }

      return new class_243(x / блоки.size(), y / блоки.size(), z / блоки.size());
   }

   private void look(BoryaEntity who) {
      if (who.field_6012 >= this.nextLook || this.player == null) {
         this.nextLook = who.field_6012 + 10;
         this.player = who.method_73183()
            .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 64.0, entity -> class_1301.field_6155.test(entity) && entity.method_5805());
      }
   }

   private record Взгляд(class_243 где, HomeEvents.Вещь вещь) {
   }

   private record Круг(double опора, boolean кругом) {
      double где(class_243 глаза, class_243 точка) {
         double у = class_3532.method_15338(Tell.угол(глаза, точка) - this.опора);
         return this.кругом && у < 0.0 ? у + 360.0 : у;
      }
   }

   private static enum Шаг {
      ЗАЙТИ,
      ОСМОТР,
      К_ТЕБЕ,
      ПОВОРОТ,
      ГОВОРИТ,
      ОТЛОЖИЛ;
   }
}
