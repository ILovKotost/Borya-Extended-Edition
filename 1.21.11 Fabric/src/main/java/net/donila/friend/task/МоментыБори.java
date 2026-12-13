package net.donila.friend.task;

import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1301;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_3218;

public final class МоментыБори implements Task {
   private enum Момент { ПОДАРОК, ОТДЫХ, КОСТЁР, ГРЯДКА, КОМПАНИЯ, ЗВУК }

   private Момент момент;
   private class_1657 игрок;
   private class_243 взгляд;
   private class_1799 вРуке;
   private int взялИз = -1;
   private int маршрут = -1;
   private int начал;
   private int показалВ;
   private int увиделВ;
   private boolean показ;
   private boolean присел;
   private boolean готово;
   private long следующаяПривычка;
   private long следующийПоказ;

   @Override public String name() { return "привычки Бори"; }
   @Override public int rank() { return 1; }

   @Override
   public boolean claims(BoryaEntity боря) {
      if (!(боря.method_73183() instanceof class_3218 мир) || боря.field_6012 % 10 != 0
          || боря.method_6113() || боря.вОбмороке() || боря.method_5799() || боря.bubble().говорит()
          || боря.свояШахта().вПоходе() || боря.цельХода() != null) return false;
      Память память = боря.свояШахта().память;
      if (мир.method_75260() >= следующийПоказ && !память.находка.isEmpty() && память.кому != null
          && мир.method_18470(память.кому) instanceof class_1657 получатель
          && получатель.method_5805() && боря.method_5739(получатель) <= 8.0) {
         игрок = получатель;
         момент = Момент.ПОДАРОК;
         return true;
      }
      if (мир.method_75260() < следующаяПривычка) return false;
      if (боря.field_6012 % 100 == 0 && боря.method_24828() && !боря.switched("ходить за мной")
         && боря.method_59922().method_43048(4) == 0) {
         var pos = боря.method_24515();
         for (var block : class_2338.method_10097(pos.method_10069(-2,-1,-2), pos.method_10069(2,0,2))) {
            if (!мир.method_8477(block)) continue;
            var state = мир.method_8320(block);
            String id = net.minecraft.class_7923.field_41178.method_10221(state.method_26204().method_8389()).toString();
            if (id.equals("minecraft:campfire") || id.equals("minecraft:soul_campfire")) {
               if (state.method_26213() <= 0 || !net.donila.friend.box.Box.visible(мир, боря.method_33571(), block)) continue;
               взгляд = block.method_46558();
               момент = Момент.КОСТЁР;
               return true;
            }
         }
      }
      if (!боря.уДома()) return false;
      var услышал = боря.враги().услышан(боря);
      if (услышал != null && боря.method_24828()) {
         боря.враги().оглянулся(услышал);
         взгляд = услышал.method_33571();
         момент = Момент.ЗВУК;
         return true;
      }
      if (память.отдыхВ > 0 && мир.method_75260() >= память.отдыхВ
          && мир.method_75260() - память.отдыхВ < 2400L && боря.method_24828()) {
         момент = Момент.ОТДЫХ;
         return true;
      }
      if (мир.method_75260() % 100L >= 10L) return false;
      следующаяПривычка = мир.method_75260() + 300L;
      class_2338 грядка = боря.свояШахта().грядка().видимая(боря, мир);
      if (грядка != null && боря.method_59922().method_43048(3) == 0) {
         взгляд = грядка.method_46558();
         момент = Момент.ГРЯДКА;
         return true;
      }
      игрок = мир.method_8604(боря.method_23317(), боря.method_23318(), боря.method_23321(), 5,
         кто -> class_1301.field_6155.test(кто) && кто.method_5805() && боря.method_6057(кто));
      if (игрок != null && боря.method_59922().method_43048(3) == 0) {
         момент = Момент.КОМПАНИЯ;
         return true;
      }
      игрок = null;
      return false;
   }

   @Override
   public void begin(BoryaEntity боря) {
      начал = боря.field_6012;
      показалВ = -1;
      увиделВ = -1;
      готово = false;
      маршрут = -1;
      следующаяПривычка = боря.method_73183().method_75260() + 300L;
      if (момент == Момент.ОТДЫХ || момент == Момент.КОМПАНИЯ || момент == Момент.КОСТЁР) {
         присел = true;
         боря.присесть(true);
      }
      if (момент == Момент.ПОДАРОК) следующийПоказ = боря.method_73183().method_75260() + 240L;
      if (момент == Момент.ОТДЫХ) боря.свояШахта().память.отдыхВ = 0;
      if (момент == Момент.КОСТЁР) {
         var phrases = java.util.List.of("Вот у этого огня можно и посидеть.", "Лапы наконец отогрелись.",
            "Пять минут у костра. А потом снова в путь.", "Посиди со мной. Тут тепло.");
         боря.bubble().сказать(phrases.get(боря.method_59922().method_43048(phrases.size())));
      }
      if (момент == Момент.ЗВУК) {
         боря.стоятьНаЗвук(22);
         боря.eyes().оглянуться(взгляд, 22);
      }
   }

   @Override
   public void tick(BoryaEntity боря) {
      int сейчас = боря.field_6012;
      if (момент == Момент.ПОДАРОК) {
         показатьНаходку(боря, сейчас);
      } else if (момент == Момент.КОМПАНИЯ) {
         if (игрок == null || !игрок.method_5805() || игрок.method_73183() != боря.method_73183()
             || боря.method_5739(игрок) > 6.0 || сейчас - начал >= 100) {
            готово = true;
         } else if (сейчас - начал < 20) {
            Gaze.глазами(боря, игрок);
         } else {
            Gaze.отпустить(боря, игрок);
         }
      } else {
         if (момент == Момент.ГРЯДКА) Gaze.глазами(боря, взгляд);
         int длительность = момент == Момент.ОТДЫХ || момент == Момент.КОСТЁР ? 120 : 25;
         готово = сейчас - начал >= длительность;
      }
   }

   private void показатьНаходку(BoryaEntity боря, int сейчас) {
      Память память = боря.свояШахта().память;
      if (игрок == null || !игрок.method_5805() || игрок.method_73183() != боря.method_73183()
          || боря.method_5739(игрок) > 10.0 || сейчас - начал >= 140) {
         готово = true;
         return;
      }
      if (боря.method_5739(игрок) > 3.5 && увиделВ < 0) {
         if (маршрут < 0 && боря.method_73183() instanceof class_3218 мир) {
            class_2338 куда = Spots.near(мир, Spots.of(мир), игрок.method_24515(), 1, 2, 1, 2,
               боря.method_24515(), боря.method_17682());
            if (куда != null && боря.sendTo(куда)) маршрут = боря.trip();
         }
         return;
      }
      if (увиделВ < 0) {
         if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
         маршрут = -1;
         увиделВ = сейчас;
         class_1792 тип = Находки.тип(память.находка);
         for (int i = 0; тип != null && i < боря.bag().method_5439(); i++) {
            class_1799 вещь = боря.bag().method_5438(i);
            if (!вещь.method_31574(тип)) continue;
            if (боря.method_6079().method_7960()) {
               вРуке = боря.bag().method_5434(i, 1);
               взялИз = i;
               боря.method_5673(class_1304.field_6171, вРуке);
               боря.показывать(true);
               показ = true;
               взгляд = УчитсяКопать.гдеРука(боря);
            }
            break;
         }
      }
      if (сейчас - увиделВ < 13) {
         if (взгляд != null) Gaze.глазами(боря, взгляд);
         return;
      }
      Gaze.глазами(боря, игрок);
      if (показалВ < 0 && сейчас - увиделВ >= 22
          && (смотрит(игрок, боря) || сейчас - увиделВ >= 42)) {
         Находки.показать(боря, игрок, память.находка, вРуке);
         память.находка = "";
         память.кому = null;
         показалВ = сейчас;
      }
      готово = показалВ >= 0 && сейчас - показалВ >= 38;
   }

   private static boolean смотрит(class_1657 игрок, BoryaEntity боря) {
      var кБоре = боря.method_33571().method_1020(игрок.method_33571()).method_1029();
      return игрок.method_6057(боря) && игрок.method_5828(1.0F).method_1026(кБоре) >= 0.82;
   }

   @Override public boolean done(BoryaEntity боря) { return готово; }

   @Override
   public void end(BoryaEntity боря) {
      if (маршрут >= 0 && боря.trip() == маршрут) боря.stop();
      if (показ) боря.показывать(false);
      if (вРуке != null && !вРуке.method_7960() && боря.method_6079() == вРуке) {
         боря.method_5673(class_1304.field_6171, class_1799.field_8037);
         if (боря.bag().method_5438(взялИз).method_7960()) {
            боря.bag().method_5447(взялИз, вРуке);
         } else {
            var остаток = боря.stow(вРуке);
            if (!остаток.method_7960()) class_2248.method_9577(боря.method_73183(), боря.method_24515(), остаток);
         }
      }
      if (присел) боря.присесть(false);
      Gaze.отпустить(боря, игрок);
      Gaze.отпустить(боря, взгляд);
      маршрут = -1;
      взялИз = -1;
      игрок = null;
      взгляд = null;
      вРуке = null;
      показ = false;
      присел = false;
      момент = null;
   }

   static final class Память {
      String находка = "";
      UUID кому;
      long отдыхВ;
      UUID виделСбой;
      long сбойВ;

      void save(class_2487 tag) {
         tag.method_10582("recentFind", находка);
         tag.method_10544("restAfter", отдыхВ);
         if (кому != null) tag.method_67494("findPlayer", net.minecraft.class_4844.field_40825, кому);
         if (виделСбой != null) {
            tag.method_67494("mineWitness", net.minecraft.class_4844.field_40825, виделСбой);
            tag.method_10544("mineTroubleAt", сбойВ);
         }
      }

      void load(class_2487 tag) {
         находка = tag.method_10558("recentFind").orElse("");
         кому = tag.method_67491("findPlayer", net.minecraft.class_4844.field_40825).isPresent() ? tag.method_67491("findPlayer", net.minecraft.class_4844.field_40825).orElseThrow() : null;
         отдыхВ = tag.method_10537("restAfter").orElse(0L);
         виделСбой = tag.method_67491("mineWitness", net.minecraft.class_4844.field_40825).isPresent() ? tag.method_67491("mineWitness", net.minecraft.class_4844.field_40825).orElseThrow() : null;
         сбойВ = tag.method_10537("mineTroubleAt").orElse(0L);
      }
   }
}
