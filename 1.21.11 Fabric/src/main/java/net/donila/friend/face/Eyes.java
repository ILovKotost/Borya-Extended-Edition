package net.donila.friend.face;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.donila.friend.debug.Откуда;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.task.Faint;
import net.donila.friend.task.Gaze;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2940;
import net.minecraft.class_3532;
import net.minecraft.class_2945.class_7834;

public final class Eyes {
   private final class_1308 who;
   private final class_2940<class_2487> FACE;
   private boolean головаМоя = true;
   private Eyes.Кукла кукла;
   private class_1297 отДелаКто;
   private class_243 отДелаГде;
   private boolean отДелаЖивая;
   private boolean отДелаГлазами;
   private String откудаВзгляда;
   private String откудаЛица;
   private class_243 ноги;
   private boolean ногиРабота;
   private int ногиТик = Integer.MIN_VALUE;
   private class_243 вздрогнулКуда;
   private int вздрогнулТиков = 0;
   private boolean вздрогнулСейчас = false;
   private boolean вздрогнулСрочно = true;
   private boolean вздрогнулГоловой = false;
   private boolean вздрогнулРазгляд = false;
   private class_1297 стережёт;
   private static final float СНОВА_ДОСТАЁТ = 15.0F;
   private boolean слежкаМимо;
   private boolean делоМимо;
   private class_243 итогЦель;
   private String итогЧей = "";
   private int цельКто = -1;
   private int отправленКто = -1;
   private int клиентКто = -1;
   private float последнийУгол = Float.MAX_VALUE;
   private Face face = Face.CALM;
   private long blinkStarted = 0L;
   private Integer blinkKnown = null;
   private class_1297 обидчик;
   private class_243 обидчикГде;
   private int смотретьНаОбидчика = 0;
   private static final int ОГЛЯНУЛСЯ_НА_БЕГУ = 10;
   private static final int ОТПУСТИЛ_НА_БЕГУ = 4;
   private boolean срочно = false;
   private int отпускаем = 0;
   private int отпускаемВсего = 1;
   private float отправленСонные = -1.0F;
   private float сонныеКлиент;
   static final double СОННЫЕ_С = 5.0;
   static final float СОННЫЕ_ВЕКИ = 40.0F;
   private static final float УСТАЛ_ГОЛОВА = 12.0F;
   private static final float УСТАЛ_ПРЕДЕЛ = 18.0F;
   private static final float НАКЛОН_ВНИЗ = 35.0F;
   static final float ВВЕРХ_НА_ТЕБЯ = 65.0F;
   static final float ВНИЗ_НА_ТЕБЯ = 65.0F;
   static final float ВВЕРХ_НА_НЕБО = 25.0F;
   static final double НЕБО_ДАЛЬШЕ = 64.0;
   private final float[] хвост = new float[12];
   private double хвостС = -1.0;
   private float хвостЗа = 0.2F;
   private int выходкаКакаяЗнал = 0;
   private long часыТик = Long.MIN_VALUE;
   private long часыНано;
   private double часыБыло;
   private static final double WATCH_RANGE = 32.0;
   private static final int WATCH_LOG = 100;
   private static final boolean ПИСАТЬ_ВЗГЛЯД = false;
   private class_243 записаннаяЦель;
   private int пишемТиков;
   private static final float STRAIGHT = 3.0F;
   private static final int ГОЛОВОЙ_ПОСЛЕ_ГЛАЗ = 3;
   private boolean ведёмГолову = false;
   private int косоТиков = 0;
   private boolean отШеи = false;
   private class_243 прошлоеНаправление = null;
   private int морганийОтВзгляда = 0;
   private static final int ОТ_ВЗГЛЯДА_НЕ_ЧАЩЕ = 20;
   private int отВзглядаЖдать = 0;
   private static final int BLINK_REST = 5;
   private static final int IDLE_FLOOR = 20;
   private int отдыхает = 0;
   private int доСледующего = -1;
   private int двойноеЧерез = 0;
   private int неМоргатьТиков = 0;
   private static final double HOLD_AHEAD = 16.0;
   private static final float ГЛАЗАМ_ЗАПАС = 5.0F;
   private static final int RAMP = 5;
   private static final float TAIL = 20.0F;
   private static final float ХВОСТ_ШАГОВ = 2.5F;
   private int тиковВедём = 0;
   private float скоростьВбок = 1.0F;
   private float скоростьНаклона = 1.0F;
   private float былПоворот;
   private float былНаклон;
   private int былТик = Integer.MIN_VALUE;
   private static final double НА_ХОДУ = 0.05;
   private float торможениеСейчас = 1.0F;
   private boolean ставитГолову = false;
   private boolean наклонЗаведён = false;
   private float наклонСейчас;
   private boolean зрачкиЗаведены = false;
   private float зЛХ;
   private float зЛУ;
   private float зПХ;
   private float зПУ;
   private long зрачкиКогда;
   private boolean зрачкиДоехали = true;
   private long приехалиКогда = 0L;
   private boolean размерЗаведён = false;
   private float ширинаСейчас;
   private float высотаСейчас;
   private long размерКогда;
   private float[] векиСейчас = null;
   private long векиКогда;
   private boolean векиЕдут = false;
   private float плавВбок;
   private float плавВвысь;
   private float плавЦельВбок;
   private float плавЦельВвысь;
   private long ждётДо = 0L;
   private long плаваниеКогда = 0L;
   private int выходкаКакая = 0;
   private int выходкаНомер = 0;
   private int доВыходки = -1;
   private int выходкаИдётТиков = 0;
   private Float выходкаДержит = null;
   private boolean выходкаОтДела = false;
   private Integer выходкаЗнал = null;
   private double выходкаНачалась = -1.0;
   private final float[] выходкаСейчас = new float[12];
   private boolean выходкаРеплики;
   private int ждётКакая = 0;
   private float ждётДержит = -1.0F;
   private boolean ждётРеплики;
   private long ждётС;
   private boolean состояние;
   private boolean злится;
   private int бойЛицо = 0;
   private long бойДо = -4611686018427387904L;
   private static final float БОЙ_ДЕРЖИТ = 1.0F;
   private long обязательноеДо = -4611686018427387904L;

   public Eyes(class_1308 who, class_2940<class_2487> ключ) {
      this.who = who;
      this.FACE = ключ;
   }

   public Eyes головаСвоя(boolean своя) {
      this.головаМоя = своя;
      return this;
   }

   public void кукла(Eyes.Кукла кукла) {
      this.кукла = кукла;
   }

   public String откудаВзгляда() {
      return this.откудаВзгляда;
   }

   public String откудаЛица() {
      return this.откудаЛица;
   }

   public void откудаЛица(String где) {
      this.откудаЛица = где;
   }

   public void смотреть(class_1297 кто) {
      if (!this.дуется(кто)) {
         this.откудаВзгляда = Откуда.где();
         this.отДелаКто = кто;
         this.отДелаГде = null;
         this.отДелаЖивая = кто instanceof class_1309;
         this.отДелаГлазами = false;
      }
   }

   public void смотреть(class_243 куда, boolean живая) {
      if (!this.наТого(куда)) {
         this.откудаВзгляда = Откуда.где();
         this.отДелаКто = null;
         this.отДелаГде = куда;
         this.отДелаЖивая = живая;
         this.отДелаГлазами = false;
      }
   }

   private boolean дуется(class_1297 кто) {
      return this.who instanceof BoryaEntity боря && боря.дуетсяНа(кто) && !боря.фразаТебе();
   }

   private boolean наТого(class_243 куда) {
      if (куда != null && this.who instanceof BoryaEntity боря && !боря.фразаТебе()) {
         class_1657 на = боря.дуетсяНаКого();
         return на != null && на.method_33571().method_1025(куда) < 2.25;
      } else {
         return false;
      }
   }

   public void глянуть(class_243 куда) {
      if (!this.наТого(куда)) {
         this.смотреть(куда, false);
         this.отДелаГлазами = true;
         if (this.вздрогнулТиков <= 0 || !this.вздрогнулГоловой) {
            this.ведёмГолову = false;
            this.косоТиков = 0;
         }
      }
   }

   public void ноги(class_243 куда, boolean работа) {
      this.ноги = куда;
      this.ногиРабота = работа;
      this.ногиТик = this.who.field_6012;
   }

   private class_243 ногиСейчас(boolean работа) {
      return this.ноги != null && this.ногиРабота == работа && this.who.field_6012 - this.ногиТик <= 1 ? this.ноги : null;
   }

   public void вздрогнуть(class_243 куда, int тиков) {
      this.вздрогнулКуда = куда;
      this.вздрогнулТиков = Math.max(0, тиков);
      this.вздрогнулСрочно = true;
      this.вздрогнулГоловой = false;
      this.вздрогнулРазгляд = false;
   }

   public void оглянуться(class_243 куда, int тиков) {
      if (!this.наТого(куда)) {
         this.вздрогнулКуда = куда;
         this.вздрогнулТиков = Math.max(0, тиков);
         this.вздрогнулСрочно = false;
         this.вздрогнулГоловой = false;
         this.вздрогнулРазгляд = false;
      }
   }

   public void глядетьГоловой(class_243 куда, int тиков) {
      if (!this.наТого(куда)) {
         this.оглянуться(куда, тиков);
         this.вздрогнулГоловой = true;
      }
   }

   public void разглядывать(class_243 куда, int тиков) {
      if (!this.наТого(куда)) {
         this.глядетьГоловой(куда, тиков);
         this.вздрогнулРазгляд = true;
      }
   }

   public boolean оглядывается() {
      return this.вздрогнулТиков > 0;
   }

   public class_243 кудаОглядывается() {
      return this.вздрогнулТиков > 0 ? this.вздрогнулКуда : null;
   }

   public void стеречь(class_1297 кого) {
      this.стережёт = кого;
   }

   public class_1297 стережёт() {
      return this.стережёт;
   }

   private boolean наХодуНеДовернуть(class_243 точка, boolean былоМимо) {
      if (!Gaze.ТЕЛО_У_НОГ) {
         return false;
      } else if (this.who instanceof WalkerEntity ходок && ходок.ногиВедутТело()) {
         double dx = точка.field_1352 - this.who.method_23317();
         double dz = точка.field_1350 - this.who.method_23321();
         if (dx * dx + dz * dz < 1.0E-4) {
            return false;
         } else {
            float кЦели = (float)(class_3532.method_15349(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            float предел = this.who.method_5986() - (былоМимо ? 15.0F : 0.0F);
            return Math.abs(class_3532.method_15393(кЦели - this.who.field_6283)) > предел;
         }
      } else {
         return false;
      }
   }

   private boolean наХодуНеДовернутьКакБыло(class_1297 злой) {
      double dx = this.who.method_23317() - this.who.field_6014;
      double dz = this.who.method_23321() - this.who.field_5969;
      if (Math.hypot(dx, dz) <= 0.05) {
         return false;
      } else {
         float курс = (float)(class_3532.method_15349(dz, dx) * (180.0 / Math.PI)) - 90.0F;
         float кЗлому = (float)(
               class_3532.method_15349(злой.method_23321() - this.who.method_23321(), злой.method_23317() - this.who.method_23317()) * (180.0 / Math.PI)
            )
            - 90.0F;
         return Math.abs(class_3532.method_15393(кЗлому - курс)) > this.who.method_5986();
      }
   }

   public String итогМимо() {
      return this.делоМимо ? "цель дела головой не достать" : (this.слежкаМимо ? "злого головой не достать" : "");
   }

   public class_243 итогЦель() {
      return this.итогЦель;
   }

   public String итогЧей() {
      return this.итогЧей;
   }

   public class_243 точка() {
      return this.отДелаКто == null ? this.отДелаГде : null;
   }

   public class_1297 кто() {
      return this.отДелаКто;
   }

   public boolean глазами() {
      return this.отДелаГлазами;
   }

   public boolean ведётГолову() {
      return this.ведёмГолову;
   }

   public int цельКто() {
      return this.клиентКто;
   }

   public void отпустить() {
      this.откудаВзгляда = Откуда.где();
      this.отДелаКто = null;
      this.отДелаГде = null;
      this.отДелаГлазами = false;
      this.последнийУгол = Float.MAX_VALUE;
   }

   public boolean наЦели() {
      return this.куданибудь() != null && !this.ведёмГолову ? this.последнийУгол <= this.ходЗрачков() : false;
   }

   public float ходЗрачков() {
      return Math.min(FacePanel.squint(), this.face.pupilReach());
   }

   private static class_243 голова(class_1297 кто) {
      class_243 глаза = кто.method_33571();
      if (!(кто instanceof class_1429)) {
         return глаза;
      } else {
         double поворот = Math.toRadians(кто.method_5791());
         double вперёд = кто.method_17681() * 0.6;
         return глаза.method_1031(-Math.sin(поворот) * вперёд, 0.0, Math.cos(поворот) * вперёд);
      }
   }

   private class_243 куданибудь() {
      if (this.отДелаКто != null) {
         if (!this.отДелаКто.method_31481() && this.отДелаКто.method_73183() == this.who.method_73183()) {
            return голова(this.отДелаКто);
         }

         this.отДелаКто = null;
      }

      return this.отДелаГде;
   }

   public static class_2487 начало() {
      return Face.CALM.save();
   }

   public void tick() {
      if (this.who.method_73183().method_8608()) {
         if (this.выходкаЗнал == null) {
            this.разобратьЛицо();
         }
      } else {
         class_243 цель = null;
         boolean живая = false;
         this.цельКто = -1;
         this.срочно = false;
         if (this.смотретьНаОбидчика > 0) {
            this.смотретьНаОбидчика--;
            class_243 куда = this.кудаОбидчик();
            if (куда != null) {
               цель = куда;
               живая = this.обидчик != null;
               this.цельКто = this.обидчик != null ? this.обидчик.method_5628() : -1;
               this.срочно = true;
               if (this.смотретьНаОбидчика == 0) {
                  this.отпускаемВсего = Math.max(1, Math.round(FacePanel.face().hurtBack() * 20.0F));
                  if (this.who instanceof BoryaEntity боря && боря.бежитОтЗлого()) {
                     this.отпускаемВсего = Math.min(this.отпускаемВсего, 4);
                  }

                  this.отпускаем = this.отпускаемВсего;
               }
            } else {
               this.смотретьНаОбидчика = 0;
               this.отпускаем = 0;
            }
         } else if (this.отпускаем <= 0 || this.вздрогнулТиков <= 0 || !this.вздрогнулГоловой && !(this.who instanceof BoryaEntity боря && боря.фразаТебе())) {
            if (this.отпускаем > 0) {
               this.отпускаем--;
               class_243 откуда = this.кудаОбидчик();
               if (откуда != null) {
                  float доля = сглад(1.0F - (float)this.отпускаем / this.отпускаемВсего);
                  цель = откуда.method_35590(this.прямоПередСобой(), доля);
                  живая = false;
               } else {
                  this.отпускаем = 0;
               }
            }
         } else {
            this.отпускаем = 0;
         }

         this.вздрогнулСейчас = false;
         if (this.вздрогнулТиков > 0) {
            this.вздрогнулТиков--;
            if (цель == null && this.вздрогнулКуда != null) {
               цель = this.вздрогнулКуда;
               живая = false;
               this.срочно = this.вздрогнулСрочно;
               this.вздрогнулСейчас = true;
            }
         }

         boolean отНог = false;
         class_243 работа = this.ногиСейчас(true);
         if (цель == null && работа != null) {
            цель = работа;
            живая = false;
            отНог = true;
         }

         boolean отСлежки = false;
         boolean злойМимо = false;
         if (цель == null && this.стережёт != null) {
            if (!this.стережёт.method_31481() && this.стережёт.method_73183() == this.who.method_73183()) {
               if (!(злойМимо = Gaze.ТЕЛО_У_НОГ ? this.наХодуНеДовернуть(голова(this.стережёт), this.слежкаМимо) : this.наХодуНеДовернутьКакБыло(this.стережёт))
                  )
                {
                  цель = голова(this.стережёт);
                  this.цельКто = this.стережёт.method_5628();
                  живая = true;
                  отСлежки = true;
               }
            } else {
               this.стережёт = null;
            }
         }

         this.слежкаМимо = злойМимо;
         boolean отДелаЦель = false;
         boolean цельДелаМимо = false;
         class_243 отДелаКуда = цель == null ? this.куданибудь() : null;
         if (отДелаКуда != null && !(цельДелаМимо = this.наХодуНеДовернуть(отДелаКуда, this.делоМимо))) {
            цель = отДелаКуда;
            this.цельКто = this.отДелаКто != null ? this.отДелаКто.method_5628() : -1;
            живая = this.отДелаЖивая;
            отДелаЦель = true;
         }

         this.делоМимо = цельДелаМимо;
         class_243 дорога = this.ногиСейчас(false);
         if (дорога != null && this.устал()) {
            дорога = new class_243(дорога.field_1352, this.who.method_23318(), дорога.field_1350);
         }

         if (цель == null && дорога != null) {
            цель = дорога;
            живая = false;
            отНог = true;
         }

         this.отШеи = отНог;
         class_243 отУказки = EyeWand.target(this.who.method_73183());
         if (цель == null && отУказки != null) {
            цель = отУказки;
            живая = EyeWand.alive();
         }

         if (цель == null && FacePanel.watchPlayer()) {
            class_1657 рядом = this.who.method_73183().method_18460(this.who, 32.0);
            if (рядом != null) {
               цель = рядом.method_33571();
               this.цельКто = рядом.method_5628();
               живая = true;
            }
         }

         if (отУказки == null) {
            this.записаннаяЦель = null;
         }

         boolean передСобой = false;
         if (цель == null && !this.головаМоя && this.who.method_5805() && !this.who.method_6113()) {
            цель = this.устал() ? this.подНоги() : this.прямоПередСобой();
            живая = false;
            передСобой = true;
         }

         this.итогЦель = цель;
         this.итогЧей = цель == null
            ? ""
            : (
               передСобой
                  ? (this.устал() ? "под ноги, устал" : "перед собой")
                  : (
                     this.вздрогнулСейчас
                        ? "вздрогнул"
                        : (
                           работа != null && цель == работа
                              ? "руки"
                              : (
                                 отСлежки
                                    ? "слежка за злым"
                                    : (
                                       отДелаЦель
                                          ? "дело"
                                          : (
                                             дорога != null && цель == дорога
                                                ? "дорога"
                                                : (
                                                   отУказки != null && цель == отУказки
                                                      ? "указка"
                                                      : (this.смотретьНаОбидчика <= 0 && this.отпускаем <= 0 ? "игрок рядом" : "обидчик")
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
         this.вестиМоргание(передСобой ? null : цель);
         this.вестиВыходки();
         Face wanted = FacePanel.face().withBlink((int)(FacePanel.blinkStamp() + this.морганийОтВзгляда));
         wanted = this.выходкаДержит != null
            ? wanted.withTrick(this.выходкаКакая, this.выходкаНомер, this.выходкаДержит)
            : wanted.withTrick(this.выходкаКакая, this.выходкаНомер);
         boolean изЗаУдара = this.смотретьНаОбидчика > 0 || this.отпускаем > 0;
         boolean отДела = this.куданибудь() != null;
         boolean голову = цель != null
            && (изЗаУдара || this.вздрогнулСейчас || отДела || отНог || отСлежки || передСобой || this.головаМоя && FacePanel.turnHead());
         if (голову) {
            this.вестиГолову(цель, wanted);
         } else if (цель != null) {
            float[] углы = this.углыОтГлаз(цель, this.who.method_36455(), wanted);
            this.последнийУгол = Math.max(Math.abs(углы[0]), Math.abs(углы[1]));
            this.ведёмГолову = false;
         }

         if (!голову && this.головаМоя) {
            this.ведёмГолову = false;
            this.косоТиков = 0;
            this.наклонЗаведён = false;
            this.who.method_36457(0.0F);
            this.who.field_6004 = 0.0F;
            this.who.method_5847(this.who.field_6283);
            this.who.field_6259 = this.who.field_6283;
         }

         if (цель != null) {
            wanted = wanted.looking(цель, живая);
            this.записать(цель, wanted);
         }

         float сонные = this.сонныеВеки();
         wanted = wanted.withUpperLidsPlus(сонные);
         if (this.глазаЗакрыты()) {
            wanted = wanted.withTrick(0, this.выходкаНомер).withUpperLids(100.0F);
         }

         if (!wanted.equals(this.face) || this.цельКто != this.отправленКто || сонные != this.отправленСонные) {
            class_2487 свёрток = wanted.save();
            свёрток.method_10569("кто", this.цельКто);
            свёрток.method_10548("сонные", сонные);
            this.отправленСонные = сонные;
            this.who.method_5841().method_12778(this.FACE, свёрток);
            this.отправленКто = this.цельКто;
            this.face = wanted;
         }
      }
   }

   public void наБегу() {
      this.смотретьНаОбидчика = Math.min(this.смотретьНаОбидчика, 10);
      if (this.смотретьНаОбидчика == 0 && this.отпускаем > 4) {
         float прошло = 1.0F - (float)this.отпускаем / this.отпускаемВсего;
         this.отпускаем = 4;
         this.отпускаемВсего = Math.max(this.отпускаем, Math.round(this.отпускаем / Math.max(0.01F, 1.0F - прошло)));
      }
   }

   private class_243 подНоги() {
      double поворот = Math.toRadians(this.who.field_6283);
      return new class_243(this.who.method_23317() - Math.sin(поворот) * 2.0, this.who.method_23318(), this.who.method_23321() + Math.cos(поворот) * 2.0);
   }

   private float сонныеВеки() {
      if (this.who instanceof BoryaEntity боря) {
         double сил = боря.meters().value("энергия");
         if (сил >= 5.0) {
            return 0.0F;
         } else {
            double доля = (5.0 - Math.max(сил, 1.0)) / 4.0;
            return (float)Math.round(доля * 40.0);
         }
      } else {
         return 0.0F;
      }
   }

   public float сонные() {
      return this.отправленСонные < 0.0F ? 0.0F : this.отправленСонные;
   }

   public boolean глазаЗакрыты() {
      return this.who.method_6113() || this.who instanceof BoryaEntity боря && (Faint.лежит(боря) || боря.погиб());
   }

   private boolean устал() {
      return this.who instanceof BoryaEntity боря && Tiredness.устал(боря);
   }

   private float пределНаклона() {
      float предел = FacePanel.pitchLimit();
      if (this.ногиСейчас(true) != null) {
         return Math.max(предел, 35.0F);
      } else if (this.вздрогнулСейчас && this.вздрогнулРазгляд) {
         return Math.max(предел, 35.0F);
      } else {
         return this.устал() ? Math.max(предел, 18.0F) : предел;
      }
   }

   private float пределВверх(class_243 цель, float предел) {
      if (this.отДелаКто instanceof class_1657) {
         return Math.max(предел, 65.0F);
      } else if (this.вздрогнулСейчас && this.вздрогнулРазгляд) {
         return Math.max(предел, 65.0F);
      } else if (цель.field_1351 > this.who.method_23320() && цель.method_1025(this.who.method_33571()) > 4096.0) {
         return Math.max(предел, 25.0F);
      } else {
         for (class_1657 ты : this.who.method_73183().method_18456()) {
            if (ты.method_33571().method_1025(цель) < 1.0) {
               return Math.max(предел, 65.0F);
            }
         }

         return предел;
      }
   }

   private float пределВниз(class_243 цель, float предел) {
      for (class_1657 ты : this.who.method_73183().method_18456()) {
         if (ты.method_33571().method_1025(цель) < 1.0) {
            return Math.max(предел, 65.0F);
         }
      }

      return предел;
   }

   private class_243 прямоПередСобой() {
      double поворот = Math.toRadians(this.who.field_6283);
      return new class_243(
         this.who.method_23317() - Math.sin(поворот) * 16.0, this.who.method_23318() + 1.501, this.who.method_23321() + Math.cos(поворот) * 16.0
      );
   }

   private static float сглад(float x) {
      x = Math.max(0.0F, Math.min(1.0F, x));
      return x * x * (3.0F - 2.0F * x);
   }

   private class_243 кудаОбидчик() {
      if (this.обидчик != null) {
         if (!this.обидчик.method_31481() && this.обидчик.method_73183() == this.who.method_73183()) {
            return this.обидчик.method_33571();
         }

         this.обидчик = null;
      }

      return this.обидчикГде;
   }

   public void ударили(class_1282 откуда) {
      this.выходкаКакая = 5;
      this.выходкаНомер++;
      this.выходкаИдётТиков = 0;
      this.выходкаДержит = null;
      this.выходкаОтДела = false;
      this.выходкаРеплики = false;
      this.завестиВыходки(FacePanel.trickEvery());
      this.обидчик = откуда.method_5529();
      this.обидчикГде = this.обидчик == null ? откуда.method_5510() : null;
      this.смотретьНаОбидчика = Math.max(1, Math.round(FacePanel.hurtLook() * 20.0F));
      if (this.who instanceof BoryaEntity боря && боря.бежитОтЗлого()) {
         this.смотретьНаОбидчика = Math.min(this.смотретьНаОбидчика, 10);
      }

      this.отпускаем = 0;
   }

   public void число(class_2940<?> ключ) {
      if (this.FACE.equals(ключ)) {
         this.разобратьЛицо();
      }
   }

   public void числа(List<class_7834<?>> список) {
      for (class_7834<?> ч : список) {
         if (ч.comp_1115() == this.FACE.comp_2327()) {
            this.разобратьЛицо();
            return;
         }
      }
   }

   private void разобратьЛицо() {
      class_2487 свёрток = (class_2487)this.who.method_5841().method_12789(this.FACE);
      this.face = Face.load(свёрток);
      this.клиентКто = свёрток.method_10545("кто") ? свёрток.method_10550("кто").orElse(0) : -1;
      this.сонныеКлиент = свёрток.method_10583("сонные").orElse(0F);
      if (this.blinkKnown == null) {
         this.blinkKnown = this.face.blink();
      } else if (this.blinkKnown != this.face.blink()) {
         this.blinkKnown = this.face.blink();
         this.blinkStarted = System.nanoTime();
      }

      if (this.выходкаЗнал == null) {
         this.выходкаЗнал = this.face.trickId();
         if (this.face.trick() != 0) {
            this.выходкаНачалась = this.часы();
         }
      } else if (this.выходкаЗнал != this.face.trickId()) {
         this.выходкаЗнал = this.face.trickId();
         this.выходкаНачалась = this.часы();
         this.хвостом(this.face.trick());
      } else if (this.face.trick() == 0 && this.выходкаКакаяЗнал != 0) {
         this.хвостом(0);
      }

      this.выходкаКакаяЗнал = this.face.trick();
   }

   private void хвостом(int новая) {
      boolean есть = false;

      for (int i = 0; i < 12; i++) {
         this.хвост[i] = this.выходкаСейчас[i];
         есть |= this.хвост[i] != 0.0F;
      }

      this.хвостС = есть ? this.часы() : -1.0;
      this.хвостЗа = Trick.сменаЗа(новая);
   }

   private double часы() {
      long тик = this.who.method_73183().method_75260();
      long нано = System.nanoTime();
      if (тик != this.часыТик) {
         this.часыТик = тик;
         this.часыНано = нано;
      }

      double доля = Math.min(1.0, (нано - this.часыНано) / 5.0E7);
      double сейчас = Math.max(this.часыБыло, (тик + доля) / 20.0);
      this.часыБыло = сейчас;
      return сейчас;
   }

   private void вестиГолову(class_243 цель, Face лицо) {
      if (!this.наклонЗаведён) {
         this.наклонСейчас = this.who.method_36455();
         this.наклонЗаведён = true;
      }

      float[] углы = this.углыОтГлаз(цель, this.наклонСейчас, лицо);
      float предел = this.пределНаклона();
      float вверх = this.пределВверх(цель, предел);
      float вниз = this.пределВниз(цель, предел);
      float цельНаклона = class_3532.method_15363(this.наклонСейчас - углы[1], -вверх, вниз);
      float остатокНаклона = this.наклонСейчас - цельНаклона;
      float угол = Math.max(Math.abs(углы[0]), Math.abs(остатокНаклона));
      this.последнийУгол = угол;
      boolean головой = this.вздрогнулСейчас && this.вздрогнулГоловой;
      boolean чутьЧуть = this.отДелаГлазами && !this.делоМимо && !this.срочно && !головой;
      float лишнееВбок = 0.0F;
      float лишнееВвысь = 0.0F;
      if (чутьЧуть) {
         float хватает = Math.max(0.0F, Math.min(FacePanel.squint(), лицо.pupilReach()) - 5.0F);
         лишнееВбок = Math.max(0.0F, Math.abs(углы[0]) - хватает) * Math.signum(углы[0]);
         float надоВвысь = Math.max(0.0F, Math.abs(углы[1]) - хватает) * Math.signum(углы[1]);
         float можноНаклон = class_3532.method_15363(this.наклонСейчас - надоВвысь, -вверх, вниз);
         лишнееВвысь = this.наклонСейчас - можноНаклон;
         цельНаклона = можноНаклон;
         if (Math.max(Math.abs(лишнееВбок), Math.abs(лишнееВвысь)) > 3.0F) {
            this.косоТиков++;
            if (this.косоТиков >= тиковГлазам(угол, лицо)) {
               this.ведёмГолову = true;
            }
         } else {
            this.косоТиков = 0;
            this.ведёмГолову = false;
         }
      }

      if (!чутьЧуть) {
         if (угол > Math.min(FacePanel.squint(), лицо.pupilReach())) {
            this.косоТиков++;
            if (this.срочно || this.косоТиков >= тиковГлазам(угол, лицо)) {
               this.ведёмГолову = true;
            }
         } else if (угол > 3.0F) {
            this.косоТиков++;
            if (this.срочно || this.косоТиков >= (головой ? 3 : Math.round(FacePanel.patience() * 20.0F))) {
               this.ведёмГолову = true;
            }
         } else {
            this.косоТиков = 0;
         }
      }

      if (!чутьЧуть && this.ведёмГолову && угол <= 3.0F) {
         this.ведёмГолову = false;
         this.косоТиков = 0;
      }

      class_243 куда = !this.ведёмГолову ? this.кудаСмотрит() : (чутьЧуть ? this.вбокНа(лишнееВбок) : цель);
      this.считатьСкорость(чутьЧуть ? лишнееВбок : углы[0], чутьЧуть ? лишнееВвысь : остатокНаклона);
      this.неРезчеРазгона(куда, this.ведёмГолову ? цельНаклона : this.наклонСейчас);
      this.ставитГолову = true;

      try {
         Gaze.at(this.who, куда);
      } finally {
         this.ставитГолову = false;
      }

      if (this.устал() && !this.who.method_6113()) {
         this.наклонСейчас = кЦелиУгол(
            this.наклонСейчас, Math.max(this.ведёмГолову ? цельНаклона : this.наклонСейчас, 12.0F), Math.max(this.скоростьНаклона, 2.0F)
         );
      } else {
         this.наклонСейчас = кЦелиУгол(this.наклонСейчас, this.ведёмГолову ? цельНаклона : this.наклонСейчас, this.скоростьНаклона);
      }

      this.who.method_36457(this.наклонСейчас);
   }

   private float[] углыОтГлаз(class_243 цель, float наклон, Face лицо) {
      class_243 стержень = new class_243(this.who.method_23317(), this.who.method_23318() + 1.501, this.who.method_23321());
      float[] углы = Aim.pupil(
         стержень.field_1352, стержень.field_1351, стержень.field_1350, цель.field_1352, цель.field_1351, цель.field_1350, this.who.method_5791(), наклон, 1.0F
      );
      if (!this.отШеи) {
         углы[1] -= Aim.ниже(цель.method_1022(стержень), лицо.eyeSideY(true));
      }

      return углы;
   }

   public void неМоргать(int тиков) {
      this.неМоргатьТиков = Math.max(0, тиков);
      this.двойноеЧерез = 0;
   }

   public void моргнутьСейчас() {
      this.неМоргатьТиков = 0;
      this.моргнуть(false, "по реплике");
   }

   private void вестиМоргание(class_243 цель) {
      if (this.отдыхает > 0) {
         this.отдыхает--;
      }

      if (this.отВзглядаЖдать > 0) {
         this.отВзглядаЖдать--;
      }

      boolean резко = this.резкийПеревод(цель);
      if (this.неМоргатьТиков > 0) {
         this.неМоргатьТиков--;
      } else if (this.двойноеЧерез > 0) {
         this.двойноеЧерез--;
         if (this.двойноеЧерез == 0) {
            this.моргнуть(false, "сдвоенное");
         }
      } else if (резко && this.отВзглядаЖдать <= 0) {
         this.моргнуть(false, "перевод взгляда");
      } else {
         float среднее = FacePanel.blinkEvery();
         if (среднее <= 0.0F) {
            this.доСледующего = -1;
         } else if (this.доСледующего < 0) {
            this.завестиЧасы();
         } else if (this.доСледующего > 0) {
            this.доСледующего--;
         } else {
            this.моргнуть(true, "по времени");
         }
      }
   }

   private void моргнуть(boolean сдвоенное, String отчего) {
      this.морганийОтВзгляда++;
      this.отдыхает = 5;
      this.отВзглядаЖдать = 20;
      this.завестиЧасы();
      if (сдвоенное && this.who.method_59922().method_43057() * 100.0F < FacePanel.doubleBlink()) {
         this.двойноеЧерез = 5;
      }
   }

   private void завестиЧасы() {
      this.доСледующего = Blink.gap(this.who.method_59922().method_43058(), FacePanel.blinkEvery(), 20);
   }

   private boolean резкийПеревод(class_243 цель) {
      if (цель == null) {
         this.прошлоеНаправление = null;
         return false;
      } else {
         class_243 теперь = цель.method_1023(this.who.method_23317(), this.who.method_23318() + 1.501, this.who.method_23321());
         class_243 было = this.прошлоеНаправление;
         this.прошлоеНаправление = теперь;
         if (было != null && this.отдыхает <= 0 && !(FacePanel.blinkOnTurn() <= 0.0F)) {
            float поворот = Aim.between(было.field_1352, было.field_1351, было.field_1350, теперь.field_1352, теперь.field_1351, теперь.field_1350);
            return поворот >= FacePanel.blinkOnTurn();
         } else {
            return false;
         }
      }
   }

   private class_243 кудаСмотрит() {
      double поворот = Math.toRadians(this.who.method_5791());
      double наклон = Math.toRadians(this.наклонСейчас);
      double вдаль = Math.cos(наклон);
      return new class_243(
         this.who.method_23317() - Math.sin(поворот) * вдаль * 16.0,
         this.who.method_23318() + 1.501 - Math.sin(наклон) * 16.0,
         this.who.method_23321() + Math.cos(поворот) * вдаль * 16.0
      );
   }

   private class_243 вбокНа(float лишнее) {
      double поворот = Math.toRadians(this.who.method_5791() - лишнее);
      return new class_243(
         this.who.method_23317() - Math.sin(поворот) * 16.0, this.who.method_23318() + 1.501, this.who.method_23321() + Math.cos(поворот) * 16.0
      );
   }

   private void записать(class_243 цель, Face лицо) {
   }

   private static String округлить(double з) {
      return String.format(Locale.ROOT, "%.1f", з);
   }

   private void считатьСкорость(float вбок, float наклон) {
      if (!this.ведёмГолову) {
         this.тиковВедём = 0;
         this.торможениеСейчас = 1.0F;
         this.скоростьВбок = FacePanel.headSpeed();
         this.скоростьНаклона = FacePanel.headSpeed();
      } else {
         this.тиковВедём++;
         float дальше = Math.max(Math.abs(вбок), Math.abs(наклон));
         float разгон = this.срочно ? 1.0F : Math.min(1.0F, this.тиковВедём / 5.0F);
         float хвост = Math.max(20.0F, FacePanel.headSpeed() * 2.5F);
         float торможение = Math.min(1.0F, дальше / хвост);
         this.торможениеСейчас = торможение;
         float общая = FacePanel.headSpeed() * разгон * торможение;
         if (дальше < 0.001F) {
            this.скоростьВбок = общая;
            this.скоростьНаклона = общая;
         } else {
            this.скоростьВбок = Math.max(1.0F, общая * Math.abs(вбок) / дальше);
            this.скоростьНаклона = Math.max(1.0F, общая * Math.abs(наклон) / дальше);
         }
      }
   }

   private void неРезчеРазгона(class_243 куда, float наклонЦель) {
      float поворот = this.who.method_5791();
      boolean подряд = this.былТик == this.who.field_6012 - 1;
      float шёлВбок = подряд ? class_3532.method_15393(поворот - this.былПоворот) : 0.0F;
      float шёлНаклоном = подряд ? this.наклонСейчас - this.былНаклон : 0.0F;
      this.былПоворот = поворот;
      this.былНаклон = this.наклонСейчас;
      this.былТик = this.who.field_6012;
      if (!this.срочно && !(Math.hypot(this.who.method_23317() - this.who.field_6014, this.who.method_23321() - this.who.field_5969) > 0.05)) {
         float прибавка = FacePanel.headSpeed() / 5.0F * Math.max(0.2F, this.торможениеСейчас);
         double dx = куда.field_1352 - this.who.method_23317();
         double dz = куда.field_1350 - this.who.method_23321();
         float надоВбок = dx * dx + dz * dz < 1.0E-6
            ? 0.0F
            : class_3532.method_15393((float)(class_3532.method_15349(dz, dx) * (180.0 / Math.PI)) - 90.0F - поворот);
         float надоНаклоном = наклонЦель - this.наклонСейчас;
         this.скоростьВбок = Math.min(this.скоростьВбок, Math.max(1.0F, Math.signum(надоВбок) * шёлВбок + прибавка));
         this.скоростьНаклона = Math.min(this.скоростьНаклона, Math.max(1.0F, Math.signum(надоНаклоном) * шёлНаклоном + прибавка));
      }
   }

   public int getHeadRotSpeed() {
      return Math.max(1, Math.round(this.скоростьВбок));
   }

   public boolean ставитГолову() {
      return this.ставитГолову;
   }

   private static float кЦелиУгол(float откуда, float куда, float шаг) {
      float разница = class_3532.method_15393(куда - откуда);
      return Math.abs(разница) <= шаг ? куда : откуда + Math.copySign(шаг, разница);
   }

   private static int тиковГлазам(float угол, Face лицо) {
      float ехать = Math.min(Math.abs(угол), лицо.pupilReach());
      float секунд = ехать / Math.max(лицо.eyeSpeed(), 1.0F);
      return Math.max(2, Math.round(секунд * 20.0F) + 2);
   }

   public int getMaxHeadYRot() {
      return Math.max(1, Math.round(FacePanel.headLimit()));
   }

   public void вестиЗрачки(float лх, float лу, float пх, float пу, float скорость, float размах) {
      if (this.кукла == null) {
         long сейчас = System.nanoTime();
         if (this.зрачкиЗаведены && !(скорость <= 0.0F)) {
            float прошло = (float)(сейчас - this.зрачкиКогда) / 1.0E9F;
            this.зрачкиКогда = сейчас;
            if (!(прошло <= 0.0F) && !(прошло > 0.5F)) {
               float шаг = скорость * Math.max(размах, 1.0E-4F) * прошло;
               this.зЛХ = кЦели(this.зЛХ, лх, шаг);
               this.зЛУ = кЦели(this.зЛУ, лу, шаг);
               this.зПХ = кЦели(this.зПХ, пх, шаг);
               this.зПУ = кЦели(this.зПУ, пу, шаг);
               this.отметитьПриезд(this.зЛХ == лх && this.зЛУ == лу && this.зПХ == пх && this.зПУ == пу, сейчас);
            } else {
               this.зЛХ = лх;
               this.зЛУ = лу;
               this.зПХ = пх;
               this.зПУ = пу;
            }
         } else {
            this.зрачкиЗаведены = true;
            this.зрачкиКогда = сейчас;
            this.зЛХ = лх;
            this.зЛУ = лу;
            this.зПХ = пх;
            this.зПУ = пу;
         }
      }
   }

   private void отметитьПриезд(boolean доехали, long сейчас) {
      if (доехали && !this.зрачкиДоехали) {
         this.приехалиКогда = сейчас;
      }

      this.зрачкиДоехали = доехали;
   }

   private static float кЦели(float откуда, float куда, float шаг) {
      float разница = куда - откуда;
      return Math.abs(разница) <= шаг ? куда : откуда + Math.copySign(шаг, разница);
   }

   public void вестиРазмер(float ширина, float высота, float за) {
      if (this.кукла == null) {
         long сейчас = System.nanoTime();
         if (this.размерЗаведён && !(за <= 0.0F)) {
            float прошло = (float)(сейчас - this.размерКогда) / 1.0E9F;
            this.размерКогда = сейчас;
            if (!(прошло <= 0.0F) && !(прошло > 0.5F)) {
               float доля = Math.min(1.0F, прошло / за);
               this.ширинаСейчас = this.ширинаСейчас + (ширина - this.ширинаСейчас) * доля;
               this.высотаСейчас = this.высотаСейчас + (высота - this.высотаСейчас) * доля;
            } else {
               this.ширинаСейчас = ширина;
               this.высотаСейчас = высота;
            }
         } else {
            this.размерЗаведён = true;
            this.размерКогда = сейчас;
            this.ширинаСейчас = ширина;
            this.высотаСейчас = высота;
         }
      }
   }

   public void вестиВеки(Face лицо, float за) {
      if (this.кукла == null) {
         float[] надо = new float[]{
            лицо.leftUp(), лицо.leftUpTilt(), лицо.leftDown(), лицо.leftDownTilt(), лицо.rightUp(), лицо.rightUpTilt(), лицо.rightDown(), лицо.rightDownTilt()
         };
         long сейчас = System.nanoTime();
         if (this.векиСейчас != null && !(за <= 0.0F)) {
            float прошло = (float)(сейчас - this.векиКогда) / 1.0E9F;
            this.векиКогда = сейчас;
            if (!(прошло <= 0.0F) && !(прошло > 0.5F)) {
               float доля = Math.min(1.0F, прошло / за);
               this.векиЕдут = false;

               for (int i = 0; i < надо.length; i++) {
                  if (Math.abs(надо[i] - this.векиСейчас[i]) > 0.01F) {
                     this.векиЕдут = true;
                  }

                  this.векиСейчас[i] = this.векиСейчас[i] + (надо[i] - this.векиСейчас[i]) * доля;
               }
            } else {
               this.векиСейчас = надо;
            }
         } else {
            this.векиСейчас = надо;
            this.векиКогда = сейчас;
         }
      }
   }

   public float векоВерх(boolean левый) {
      return this.кукла != null ? this.кукла.верх : this.векиСейчас[левый ? 0 : 4];
   }

   public float наклонВерх(boolean левый) {
      return this.кукла != null ? 0.0F : this.векиСейчас[левый ? 1 : 5];
   }

   public float векоНиз(boolean левый) {
      return this.кукла != null ? this.кукла.низ : this.векиСейчас[левый ? 2 : 6];
   }

   public float наклонНиз(boolean левый) {
      return this.кукла != null ? 0.0F : this.векиСейчас[левый ? 3 : 7];
   }

   public float ширинаЗрачка() {
      return this.кукла != null ? this.кукла.ширина : this.ширинаСейчас;
   }

   public float высотаЗрачка() {
      return this.кукла != null ? this.кукла.высота : this.высотаСейчас;
   }

   public void вестиПлавание(Face лицо) {
      if (this.кукла != null) {
         this.плавВбок = 0.0F;
         this.плавВвысь = 0.0F;
      } else {
         long сейчас = System.nanoTime();
         if (this.плаваниеКогда == 0L) {
            this.плаваниеКогда = сейчас;
         } else {
            float прошло = (float)(сейчас - this.плаваниеКогда) / 1.0E9F;
            this.плаваниеКогда = сейчас;
            if (прошло <= 0.0F || прошло > 0.5F) {
               прошло = 0.0F;
            }

            float размах = лицо.sway() * (лицо.alive() ? лицо.swayAlive() / 100.0F : 1.0F);
            boolean можно = лицо.aiming()
               && размах > 0.0F
               && !this.векиЕдут
               && this.зрачкиДоехали
               && !this.выходкаИдёт()
               && (float)(сейчас - this.приехалиКогда) / 1.0E9F >= лицо.swayPause();
            if (!можно) {
               this.плавЦельВбок = 0.0F;
               this.плавЦельВвысь = 0.0F;
               this.ждётДо = 0L;
            } else if (лицо.swaySmooth()) {
               double т = сейчас / 1.0E9 / Math.max((double)лицо.swayWait(), 0.01);
               this.плавЦельВбок = (float)(Math.cos(т * 2.0 * Math.PI) * размах);
               this.плавЦельВвысь = (float)(Math.sin(т * 2.0 * Math.PI) * размах * 0.5);
            } else {
               boolean доехал = Math.abs(this.плавВбок - this.плавЦельВбок) < 0.01F && Math.abs(this.плавВвысь - this.плавЦельВвысь) < 0.01F;
               if (доехал) {
                  if (this.ждётДо == 0L) {
                     int пол = Math.max(1, Math.round(лицо.swayWait() * 20.0F * 0.25F));
                     int тиков = Blink.gap(this.who.method_59922().method_43058(), лицо.swayWait(), пол);
                     this.ждётДо = сейчас + (long)(тиков / 20.0 * 1.0E9);
                  }

                  if (сейчас >= this.ждётДо) {
                     double угол = this.who.method_59922().method_43058() * 2.0 * Math.PI;
                     double даль = Math.sqrt(this.who.method_59922().method_43058()) * размах;
                     this.плавЦельВбок = (float)(Math.cos(угол) * даль);
                     this.плавЦельВвысь = (float)(Math.sin(угол) * даль * 0.6);
                     this.ждётДо = 0L;
                  }
               }
            }

            float шаг = лицо.swaySpeed() * прошло;
            this.плавВбок = кЦели(this.плавВбок, this.плавЦельВбок, шаг);
            this.плавВвысь = кЦели(this.плавВвысь, this.плавЦельВвысь, шаг);
         }
      }
   }

   private void вестиВыходки() {
      this.отложенное();
      if (this.выходкаКакая != 0) {
         this.выходкаИдётТиков++;
         Face лицо = FacePanel.face();
         float прошло = this.выходкаИдётТиков / 20.0F;
         float держит = this.выходкаДержит != null ? this.выходкаДержит : лицо.trickHold();
         if (прошло >= Trick.длится(this.выходкаКакая, держит, лицо.hurtBack())) {
            this.выходкаКакая = 0;
            this.выходкаДержит = null;
            this.выходкаРеплики = false;
         }
      }

      float среднее = FacePanel.trickEvery();
      if (среднее <= 0.0F) {
         this.доВыходки = -1;
      } else if (this.доВыходки < 0) {
         this.завестиВыходки(среднее);
      } else if (this.доВыходки > 0) {
         this.доВыходки--;
      } else if (this.выходкаОтДела && this.выходкаКакая != 0) {
         this.завестиВыходки(среднее);
      } else if (!this.состояние && !this.злится && !this.испугИграет()) {
         int какая = Trick.выбрать(this.who.method_59922().method_43058(), FacePanel.trickWeights());
         if (какая != 0) {
            this.выходкаКакая = this.who.method_59922().method_43056() ? какая : -какая;
            this.выходкаНомер++;
            this.выходкаИдётТиков = 0;
            this.выходкаДержит = null;
            this.выходкаОтДела = false;
         }

         this.завестиВыходки(среднее);
      } else {
         this.завестиВыходки(среднее);
      }
   }

   private void завестиВыходки(float среднее) {
      this.доВыходки = Blink.gap(this.who.method_59922().method_43058(), среднее, Math.max(1, Math.round(среднее * 20.0F * 0.25F)));
   }

   public void вестиВыходку(Face лицо) {
      Arrays.fill(this.выходкаСейчас, 0.0F);
      if (this.кукла == null) {
         this.выходкаНовая(лицо);
         if (this.хвостС >= 0.0) {
            float доля = (float)((this.часы() - this.хвостС) / Math.max(0.01F, this.хвостЗа));
            if (доля >= 1.0F) {
               this.хвостС = -1.0;
            } else {
               float остаток = 1.0F - сглад(доля);

               for (int i = 0; i < 12; i++) {
                  this.выходкаСейчас[i] = this.выходкаСейчас[i] + this.хвост[i] * остаток;
               }
            }
         }
      }
   }

   private void выходкаНовая(Face лицо) {
      if (!(this.выходкаНачалась < 0.0) && лицо.trick() != 0 && this.векиСейчас != null) {
         float прошло = (float)(this.часы() - this.выходкаНачалась);
         float сила = this.who instanceof BoryaEntity боря ? боря.охотаСила() : 0.0F;
         float[] шаг = Trick.шаг(лицо.trick(), прошло, лицо.trickHold(), this.векиСейчас, лицо.hurtBack(), this.сонныеКлиент, сила);
         if (шаг != null) {
            System.arraycopy(шаг, 0, this.выходкаСейчас, 0, Math.min(шаг.length, this.выходкаСейчас.length));
         }
      }
   }

   public boolean выходкаИдёт() {
      for (float ч : this.выходкаСейчас) {
         if (ч != 0.0F) {
            return true;
         }
      }

      return false;
   }

   public float выходкаВбок() {
      return this.выходкаСейчас[0];
   }

   public float выходкаВвысь() {
      return this.выходкаСейчас[1];
   }

   public float выходкаВерх(boolean левый) {
      return this.выходкаСейчас[левый ? 2 : 6];
   }

   public float выходкаНиз(boolean левый) {
      return this.выходкаСейчас[левый ? 3 : 7];
   }

   public float выходкаНаклонВерх(boolean левый) {
      return this.выходкаСейчас[левый ? 8 : 10];
   }

   public float выходкаНаклонНиз(boolean левый) {
      return this.выходкаСейчас[левый ? 9 : 11];
   }

   public float выходкаЩель() {
      return this.выходкаСейчас[4];
   }

   public float выходкаШире() {
      return this.выходкаСейчас[5];
   }

   public void выходка(int какая) {
      this.выходка(какая, -1.0F);
   }

   public void выходка(int какая, float держит) {
      if (!this.who.method_73183().method_8608()) {
         this.откудаЛица = Откуда.где();
         if (Math.abs(какая) == 5 || !this.испугИграет() && (!this.выходкаРеплики || this.выходкаКакая == 0)) {
            this.начать(какая, держит);
         } else {
            this.отложить(какая, держит, false);
         }
      }
   }

   private void начать(int какая, float держит) {
      this.выходкаРеплики = false;
      this.выходкаДержит = держит < 0.0F ? null : держит;
      this.выходкаКакая = какая;
      this.выходкаНомер++;
      this.выходкаИдётТиков = 0;
      this.выходкаОтДела = true;
      this.завестиВыходки(Math.max(1.0F, FacePanel.trickEvery()));
   }

   public void лицоРеплики(int какая, float держит) {
      if (!this.who.method_73183().method_8608()) {
         if (Math.abs(какая) != 5 && this.испугИграет()) {
            this.отложить(какая, держит, true);
         } else {
            this.начать(какая, держит);
            this.выходкаРеплики = true;
         }
      }
   }

   private void отложить(int какая, float держит, boolean реплики) {
      this.ждётКакая = какая;
      this.ждётДержит = держит;
      this.ждётРеплики = реплики;
      this.ждётС = this.who.method_73183().method_75260();
   }

   private void отложенное() {
      if (this.ждётКакая != 0 && !this.испугИграет() && (this.ждётРеплики || !this.выходкаРеплики || this.выходкаКакая == 0)) {
         int какая = this.ждётКакая;
         float держит = this.ждётДержит;
         boolean реплики = this.ждётРеплики;
         float прошло = (float)(this.who.method_73183().method_75260() - this.ждётС) / 20.0F;
         this.ждётКакая = 0;
         if (держит < 0.0F) {
            this.начать(какая, держит);
         } else {
            if (!(держит - прошло > 0.25F)) {
               return;
            }

            this.начать(какая, держит - прошло);
         }

         this.выходкаРеплики = реплики;
      }
   }

   public void состояние(boolean держится) {
      this.состояние = держится;
   }

   public boolean состояние() {
      return this.состояние;
   }

   public void злиться(float осталось, boolean важное) {
      if (!this.who.method_73183().method_8608()) {
         this.злится = осталось > 0.0F;
         if (this.злится && !this.испугИграет() && this.ждётКакая == 0) {
            float держит = this.выходкаДержит != null ? this.выходкаДержит : FacePanel.face().trickHold();
            boolean возвращается = this.выходкаКакая != 0 && Trick.возвращается(this.выходкаКакая, this.выходкаИдётТиков / 20.0F, держит);
            if (this.выходкаКакая == 11 && !возвращается) {
               this.продлить(11, осталось);
               if (!важное) {
                  this.выходкаРеплики = false;
               }
            } else if (!важное || this.выходкаКакая == 0 || возвращается) {
               this.начать(11, осталось);
            }
         }
      }
   }

   public boolean злится() {
      return this.злится;
   }

   public void бой(int какая) {
      if (!this.who.method_73183().method_8608()) {
         long сейчас = this.who.method_73183().method_75260();
         this.бойЛицо = какая;
         this.бойДо = сейчас + 2L;
         if (!this.испугИграет() && this.ждётКакая == 0) {
            float держит = this.выходкаДержит != null ? this.выходкаДержит : FacePanel.face().trickHold();
            boolean возвращается = this.выходкаКакая != 0 && Trick.возвращается(this.выходкаКакая, this.выходкаИдётТиков / 20.0F, держит);
            if (this.выходкаКакая == какая && !возвращается) {
               if (сейчас % 10L == 0L) {
                  this.продлить(какая, 1.0F);
               }

               this.выходкаРеплики = false;
            } else if (сейчас >= this.обязательноеДо || this.выходкаКакая == 0 || возвращается) {
               if (какая != 16 || !this.выходкаРеплики || this.выходкаКакая == 0 || возвращается) {
                  this.начать(какая, 1.0F);
               }
            }
         }
      }
   }

   public boolean охотится() {
      return this.бойЛицо == 17 && this.who.method_73183().method_75260() <= this.бойДо;
   }

   public boolean бойЛицо() {
      return this.бойЛицо != 0 && this.who.method_73183().method_75260() <= this.бойДо;
   }

   public void обязательное(float секунд) {
      this.обязательноеДо = this.who.method_73183().method_75260() + Math.round(секунд * 20.0F);
   }

   public void мимоходом(int какая, float держит) {
      if (!this.состояние && !this.злится && !this.бойЛицо() && (!this.выходкаРеплики || this.выходкаКакая == 0) && !this.испугИграет()) {
         this.выходка(какая, держит);
      }
   }

   public void погасить(int какая) {
      if (!this.who.method_73183().method_8608() && this.ждётКакая == какая) {
         this.ждётКакая = 0;
      }

      if (!this.who.method_73183().method_8608() && this.выходкаКакая == какая) {
         float было = this.выходкаДержит != null ? this.выходкаДержит : FacePanel.face().trickHold();
         this.выходкаДержит = Math.min(было, Trick.держатьДо(какая, this.выходкаИдётТиков / 20.0F));
      }
   }

   public void продлить(int какая, float ещё) {
      if (!this.who.method_73183().method_8608() && this.выходкаКакая == какая) {
         float было = this.выходкаДержит != null ? this.выходкаДержит : FacePanel.face().trickHold();
         this.выходкаДержит = Math.max(было, Trick.держатьЕщё(какая, this.выходкаИдётТиков / 20.0F, ещё));
      }
   }

   public void продлитьРеплики(int какая, float ещё) {
      if (!this.who.method_73183().method_8608() && this.выходкаКакая == какая) {
         this.продлить(какая, ещё);
         this.выходкаРеплики = true;
      }
   }

   public boolean испугИграет() {
      if (Math.abs(this.выходкаКакая) != 5) {
         return false;
      } else {
         float держит = this.выходкаДержит != null ? this.выходкаДержит : FacePanel.face().trickHold();
         return this.выходкаИдётТиков / 20.0F < Trick.испугИграет(держит);
      }
   }

   public int выходкаСейчас() {
      return this.выходкаКакая;
   }

   public float плаваниеВбок() {
      return this.плавВбок;
   }

   public float плаваниеВвысь() {
      return this.плавВвысь;
   }

   public float зрачокХ(boolean левый) {
      if (this.кукла != null) {
         return this.кукла.зрачок[левый ? 0 : 1][0];
      } else {
         return левый ? this.зЛХ : this.зПХ;
      }
   }

   public float зрачокУ(boolean левый) {
      if (this.кукла != null) {
         return this.кукла.зрачок[левый ? 0 : 1][1];
      } else {
         return левый ? this.зЛУ : this.зПУ;
      }
   }

   public Face face() {
      return this.кукла != null ? Face.CALM : this.face;
   }

   public float blinkAmount() {
      if (this.кукла != null) {
         return this.кукла.моргание;
      } else if (this.blinkStarted == 0L) {
         return 0.0F;
      } else {
         long passed = (System.nanoTime() - this.blinkStarted) / 1000000L;
         if (passed >= 0L && passed < 233L) {
            double done = passed / 233.0;
            return (float)Math.sin(done * Math.PI) * 96.0F;
         } else {
            return 0.0F;
         }
      }
   }

   public static final class Кукла {
      public final float[][] зрачок = new float[2][2];
      public float верх = Face.CALM.leftUp();
      public float низ = Face.CALM.leftDown();
      public float ширина = Face.CALM.pupilW();
      public float высота = Face.CALM.pupilH();
      public float моргание;
   }
}
