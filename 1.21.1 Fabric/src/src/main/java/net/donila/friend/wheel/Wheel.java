package net.donila.friend.wheel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Появление;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Рыбалка;
import net.donila.friend.task.Лодка;
import net.donila.friend.task.СамВШахту;
import net.donila.friend.task.РудуТебе;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.wood.Axes;
import net.donila.friend.wood.Chops;
import net.donila.friend.wood.Request;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_2244;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class Wheel {
   public static final String ИДИ = "иди";
   public static final String НЕ_ХОДИ = "не_ходи";
   public static final String ДОМОЙ = "домой";
   public static final String КРОВАТЬ = "кровать";
   public static final String РАЗБУДИТЬ = "разбудить";
   public static final String ДЕРЕВО = "дерево";
   public static final String ЕДЫ = "еды";
   public static final String ПРОВОЖУ = "провожу";
   public static final String НЕ_ПРОВОЖУ = "не_провожу";
   public static final String ШАХТА_ПОШЛИ = "шахта_пошли";
   public static final String ШАХТА_НЕТ = "шахта_нет";
   public static final String ОТДАЙ_РУДУ = "отдай_руду";
   public static final String В_ШАХТУ = "в_шахту";
   public static final String ПОПРОСИТЬ = "Попросить…";
   public static final double РАЗБУДИТЬ_РЯДОМ = 4.0;
   public static final double БОРЯ_ДАЛЬШЕ = 128.0;
   public static final double РУКА = 6.0;
   static final String ПОКАЖИ_МЕСТО = "Сначала покажи место";
   public static final String ВЕРСТАК_ПОКАЖУ = "верстак_покажу";
   public static final String ВЕРСТАК_ГДЕ_ХОЧЕШЬ = "верстак_где_хочешь";
   public static final String ПОКА_ТАК = "снаряжение_пока";
   public static final String ЕДА_НЕТ = "еда_нет";
   public static final String ЭТО_ТЕБЕ = "это_тебе";
   public static final String ХВАТИТ = "дрова_хватит";
   public static final String РУКАМИ = "дрова_руками";
   public static final String МОЖНО = "дрова_можно";
   public static final String НЕЛЬЗЯ = "дрова_нельзя";
   public static final String ОТДАЙ = "дрова_отдай";
   public static final String ПУСТЬ = "дрова_пусть";
   public static final String НЕ_НАДО = "дрова_не_надо";
   static final String В_ШАХТУ_УЖЕ = "Боря и так уже это делает";
   static final String В_ШАХТУ_ПОСЛЕ_ДОЖДЯ = "Пойдёт после дождя";
   static final String В_ШАХТУ_РАНЕН = "Боря ранен";
   static final String ЕДЫ_УЖЕ = "Боря и так уже это делает";
   private static final String ПРОВОДЫ_ОТВЕТЬ = "Сначала ответь Боре";
   static final String ШАХТА_ЗАПЕРТА = "Сначала выйдите из шахты";
   static final String ДАЛЕКО_ОТ_ДОМА = "Сначала вернитесь к дому";
   static final long ПРОСЬБЫ_ПОСЛЕ = 3600L;
   static final String[] ПРОСЬБЫ_РАНО = new String[]{
      "Сначала сам хоть что-нибудь сделай",
      "Только пришёл, а уже просишь?",
      "Пару минут поиграй сам",
      "Начни сам, просьбы подождут",
      "Боря пока посмотрит, как ты сам",
      "Ты тут главный, вот и начни",
      "Руки есть? Вот и начни",
      "Сначала покажи, как ты умеешь",
      "Сначала докажи, что ты не лентяй",
      "Хоть пару минут без просьб",
      "Сначала ты, потом Боря"
   };
   public static boolean первыеМинутыНаСтенде;
   private static final boolean НА_СТЕНДЕ = System.getProperty("fabric-api.gametest") != null;
   static final String ГЛУБОКО_В_ШАХТЕ = "Мы глубоко в шахте";

   private Wheel() {
   }

   public static BoryaEntity ближний(class_3222 игрок) {
      return игрок.method_51469()
         .method_18198(ModEntities.BORYA, б -> б.method_5805() && б.method_5858(игрок) <= 16384.0
            && б.allowsCompanionUse(игрок))
         .stream()
         .min(Comparator.<BoryaEntity>comparingInt(б -> б.isCompanionOwner(игрок) ? 0 : б.companionOwner() == null ? 1 : 2)
            .thenComparingDouble(игрок::method_5858))
         .orElse(null);
   }

   public static class_2338 кровать(class_3222 игрок, long смотрю) {
      if (смотрю == Long.MIN_VALUE) {
         return null;
      } else {
         class_2338 где = class_2338.method_10092(смотрю);
         class_3218 мир = игрок.method_51469();
         if (мир.method_8477(где) && !(игрок.method_33571().method_1022(где.method_46558()) > 6.0)) {
            class_2680 s = мир.method_8320(где);
            if (!(s.method_26204() instanceof class_2244)) {
               return null;
            } else {
               return s.method_11654(class_2244.field_9967) == class_2742.field_12560
                  ? где
                  : где.method_10093((class_2350)s.method_11654(class_2244.field_11177));
            }
         } else {
            return null;
         }
      }
   }

   private static java.util.List<WheelPetting> pettingAddons() {
      return net.fabricmc.loader.api.FabricLoader.getInstance().getEntrypoints("mcfriend:petting", WheelPetting.class);
   }

   private static boolean canPet(class_3222 player, BoryaEntity borya) {
      return player.method_5858(borya) <= 9 && borya.method_5805() && !borya.вОбмороке() && !borya.method_6113();
   }

   public static List<WheelShow.Ответ> ответы(class_3222 игрок, BoryaEntity боря, class_2338 кровать) {
      try (var progress = net.donila.friend.skills.WorldSkills.forCat(боря)) {
         return companionAnswers(игрок, боря, кровать);
      }
   }

   private static List<WheelShow.Ответ> companionAnswers(class_3222 игрок, BoryaEntity боря, class_2338 кровать) {
      List<WheelShow.Ответ> ответы = new ArrayList<>();
      net.donila.friend.blueprint.Construction.answers(игрок, боря, ответы);
      net.donila.friend.task.Observations.answers(игрок, боря, ответы);
      net.donila.friend.task.SecondHome.buttons(игрок, боря, ответы);
      if (боря.isCompanionOwner(игрок) && боря.switched("ходить за мной") && боря.method_5858(игрок) <= 144) {
         ответы.add(new WheelShow.Ответ("follow_close", "Держись ближе", true, "", "Попросить…"));
         ответы.add(new WheelShow.Ответ("follow_far", "Держись подальше", true, "", "Попросить…"));
         ответы.add(new WheelShow.Ответ("follow_default", "Обычная дистанция", true, "", "Попросить…"));
      }
      if (true
          && игрок.method_5858(боря) <= 64 && !боря.вОбмороке() && !боря.method_6113()) {
         ответы.add(new WheelShow.Ответ("ai_question", "Задать вопрос Боре", true, "", "Веселье"));
      }
      if (!pettingAddons().isEmpty() && canPet(игрок, боря)) {
         ответы.add(new WheelShow.Ответ("погладить", "Погладить Борю", true, ""));
      }
      if (игрок.method_5858(боря) <= 9 && (боря.погиб() || боря.вОбмороке() || боря.обморокСохранён())) {
         boolean owner=боря.companionOwner()==null||боря.isCompanionOwner(игрок);
         boolean apple=игрок.method_6047().method_31574(net.minecraft.class_1802.field_8463);
         boolean can=owner&&(!боря.погиб()||apple);
         ответы.add(new WheelShow.Ответ("очнись", боря.погиб()?"Спасти Борю (золотое яблоко)":"Боря, очнись", can, !owner?"Только владелец":боря.погиб()&&!apple?"Возьми золотое яблоко в руку":""));
      }
      String ждёшь = ждёшь(боря);
      if (игрок.method_5858(боря) <= 64.0 && !боря.свояШахта().вПоходе()) {
         if (игрок.method_5858(боря) <= 16.0 && Рыбалка.местоУдочки(боря) < 0
             && игрок.method_6047().method_31574(net.minecraft.class_1802.field_8378)) {
            ответы.add(new WheelShow.Ответ("дать_удочку", "Дать удочку", true, "", "Попросить…"));
         }
         if (Рыбалка.естьРыба(боря)) ответы.add(new WheelShow.Ответ("рыба_отдай", "Отдай рыбу", true, "", "Попросить…"));
         if (Рыбалка.заказана(боря)) {
            ответы.add(new WheelShow.Ответ("рыбалка_стоп", "Хватит рыбачить", true, ""));
         } else {
            String причина = Рыбалка.местоУдочки(боря) < 0 && !боря.method_6079().method_31574(net.minecraft.class_1802.field_8378) ? "Дай Боре удочку" :
               net.donila.friend.meter.Tiredness.устал(боря) ? "Боря устал" :
               Рыбалка.водаРядом(боря) == null ? "Подойдите к открытому берегу" : ждёшь;
            ответы.add(new WheelShow.Ответ("рыбалка", "Порыбачь", причина.isEmpty(), причина, "Попросить…"));
         }
         if (Лодка.вРейсе(боря)) {
            ответы.add(new WheelShow.Ответ("лодка_стоп", "Останови лодку", true, ""));
         } else {
            ответы.add(new WheelShow.Ответ("лодка_берег", "Переплыви к этому берегу", ждёшь.isEmpty(), ждёшь, "Попросить…"));
         }
      }
      СвояШахта.Поход поход = боря.свояШахта().поход();
      if (поход != null) {
         String статус = поход.нужнаПомощь ? "Ждёт помощи" : switch (поход.шаг) {
            case МЕСТО -> "Ищет вход";
            case ВНИЗ -> "Ищет руду";
            case НАВЕРХ -> "Идёт к выходу";
            case ОТДАТЬ, ПРИ_ВСТРЕЧЕ -> "Вернулся с добычей";
         };
         boolean можно = (поход.чей == null || поход.чей.equals(игрок.method_5667()))
            && (поход.шаг == СвояШахта.Шаг.МЕСТО || поход.шаг == СвояШахта.Шаг.ВНИЗ) && !поход.вернуться;
         if (поход.вернуться) статус = "Идёт к выходу";
         ответы.add(new WheelShow.Ответ("вернуться_из_шахты", можно ? "Возвращайся · " + статус : статус, можно, статус));
      }
      if (игрок.method_5858(боря) <= 64.0) {
         String нетОчков = "Нужно очко Бори";
         boolean очко = net.donila.friend.skills.BoryaProgress.очки() > 0;
         if (!OpenSkills.открыт("borya", "мешок")) {
            ответы.add(new WheelShow.Ответ("выучить_мешок", "Мешок (+9 ячеек)", очко, очко ? "" : нетОчков));
         }
         if (!net.donila.friend.task.Садовничество.открыт()) {
            ответы.add(new WheelShow.Ответ("выучить_сад", "Садовничество", очко, очко ? "" : нетОчков));
         } else if (боря.свояШахта().грядка().может(игрок)) {
            class_2338 цель = net.donila.friend.task.Садовничество.взгляд(игрок);
            ответы.add(new WheelShow.Ответ("сад_палка", "Взять палку разметки грядок", true, ""));
            if (net.donila.friend.task.Садовничество.сундук(игрок.method_51469(), цель)) {
               ответы.add(new WheelShow.Ответ("сад_сундук", "Назначить сундук урожая", true, ""));
            }
         }
      }
      if (боря.switched("ходить за мной")) {
         boolean заперта = боря.шахта().заперта();
         boolean далеко = боря.заМнойДалеко();
         if (далеко) {
            boolean спит = боря.method_6113();
            boolean обморок = боря.вОбмороке();
            boolean замурован = боря.замуровал() != null;
            ответы.add(
               new WheelShow.Ответ(
                  "домой",
                  "Иди домой",
                  !заперта && !спит && !обморок && !замурован && ждёшь.isEmpty(),
                  заперта ? "Сначала выйдите из шахты" : (замурован ? "Боря замурован" : (обморок ? "Боря в обмороке" : (спит ? "Боря спит" : ждёшь)))
               )
            );
         } else {
            ответы.add(new WheelShow.Ответ("не_ходи", "Можешь не ходить за мной", !заперта && ждёшь.isEmpty(), заперта ? "Сначала выйдите из шахты" : ждёшь));
         }
      } else {
         boolean спит = боря.method_6113();
         boolean обморок = боря.вОбмороке();
         boolean отказал = Tiredness.отдыхает(боря) && боря.усталость().отказалЗаМной() && Sleep.естьГдеЛечь(боря);
         boolean злой = боря.злится() && боря.злойОтказал();
         boolean провожаешь = боря.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ;
         boolean просит = !ждёшь.isEmpty();
         boolean замурован = боря.замуровал() != null;
         ответы.add(
            new WheelShow.Ответ(
               "иди",
               "Иди за мной",
               !спит && !обморок && !отказал && !злой && !провожаешь && !просит && !замурован,
               замурован
                  ? "Боря замурован"
                  : (
                     обморок
                        ? "Боря в обмороке"
                        : (спит ? "Боря спит" : (злой ? "Боря злится" : (отказал ? "Боря без сил" : (провожаешь ? "Боря и так рядом" : ждёшь))))
                  )
            )
         );
      }

      if (Кирка.умеет() && боря.шахта().заперта()) {
         boolean есть = !боря.кирка().своя(боря).isEmpty();
         boolean спит = боря.method_6113();
         boolean обморок = боря.вОбмороке();
         ответы.add(
            new WheelShow.Ответ(
               "отдай_руду",
               "Отдай мне руду",
               есть && !спит && !обморок && ждёшь.isEmpty(),
               обморок ? "Боря в обмороке" : (спит ? "Боря спит" : (!есть ? "У Бори нет руды" : ждёшь))
            )
         );
      }

      if (боря.method_6113()) {
         String нельзя = игрок.method_5739(боря) > 4.0 ? "Подойди к нему" : ждёшь;
         ответы.add(new WheelShow.Ответ("разбудить", "Разбудить Борю", нельзя.isEmpty(), нельзя));
      }

      if (кровать != null) {
         HomeMemory.Дом дом = боря.дом().дом();
         String нельзя = "";
         if (дом == null) {
            нельзя = "Дома нет";
         } else if (!BoryaBed.вДоме(дом, кровать)) {
            нельзя = "Кровать не в доме";
         } else if (кровать.equals(боря.кровать().где())) {
            нельзя = "Она и так его";
         } else {
            нельзя = ждёшь;
         }

         ответы.add(new WheelShow.Ответ("кровать", "Это твоя кровать", нельзя.isEmpty(), нельзя));
      }

      String пойти = боря.дом().дом() != null ? "Провожу" : "Пошли";
      if (боря.шахта().ждётОтвета()) {
         ответы.add(new WheelShow.Ответ("шахта_пошли", "Пошли", true, ""));
         ответы.add(new WheelShow.Ответ("шахта_нет", "Нет", true, ""));
      }

      if (боря.проводить() == BoryaEntity.Проводить.ПРОСИТ) {
         ответы.add(new WheelShow.Ответ("провожу", пойти, true, ""));
         ответы.add(new WheelShow.Ответ("не_провожу", "Нет", true, ""));
      } else if (Foe.вНоре(боря) && игрок.method_37908().method_23886() && игрок.method_5739(боря) <= 6.0) {
         ответы.add(new WheelShow.Ответ("провожу", пойти, ждёшь.isEmpty(), ждёшь));
      }

      if (боря.снаряжение().ждёт()) {
         ответы.add(new WheelShow.Ответ("снаряжение_пока", боря.снаряжение().ждётБроню() ? "Пока так" : "Пока кулаками", true, ""));
      }

      if (боря.голод().ждётОтвета()) {
         ответы.add(new WheelShow.Ответ("еда_нет", "Нет", true, ""));
      }

      if (боря.запасДерева().ждётТвоегоОтвета()) {
         ответы.add(new WheelShow.Ответ("верстак_покажу", "Сейчас покажу", true, ""));
         ответы.add(new WheelShow.Ответ("верстак_где_хочешь", "Ставь где хочешь", true, ""));
      }

      if (боря.броски().мусорРядом(игрок, боря)) {
         ответы.add(new WheelShow.Ответ("это_тебе", "Это тебе", ждёшь.isEmpty(), ждёшь));
      }

      дрова(боря, ответы, ждёшь);
      return ответы;
   }

   static String ждёшь(BoryaEntity боря) {
      return ждётОтвета(боря) ? "Сначала ответь Боре" : (боря.запасДерева().показЖдёт() ? "Сначала покажи место" : "");
   }

   public static boolean ждётОтвета(BoryaEntity боря) {
      Request р = боря.дрова();
      return боря.проводить() == BoryaEntity.Проводить.ПРОСИТ
         || р != null && !р.вопрос.isEmpty() && р.ответ.isEmpty()
         || боря.снаряжение().ждёт()
         || боря.голод().ждётОтвета()
         || боря.шахта().ждётОтвета()
         || боря.запасДерева().ждётТвоегоОтвета();
   }

   private static void дрова(BoryaEntity боря, List<WheelShow.Ответ> ответы, String ждёшь) {
      Request р = боря.дрова();
      if (р != null && р.идёт() && !р.себе) {
         ответы.add(
            new WheelShow.Ответ(
               "дерево", "Добудь дерева", !р.ужеГоворил && ждёшь.isEmpty(), р.ужеГоворил ? "Отстань от Бори, он и так уже это делает" : ждёшь, "Попросить…"
            )
         );
         ответы.add(р.помощь ? new WheelShow.Ответ("дрова_не_надо", "Не надо", true, "") : new WheelShow.Ответ("дрова_хватит", "Хватит", true, ""));
         if ("топор".equals(р.вопрос)) {
            ответы.add(new WheelShow.Ответ("дрова_руками", "Руби руками", true, ""));
         }

         if ("твоё".equals(р.вопрос)) {
            ответы.add(new WheelShow.Ответ("дрова_можно", "Можно рубить", true, ""));
            ответы.add(new WheelShow.Ответ("дрова_нельзя", "Не трогай", true, ""));
         }

         вШахту(боря, ответы, проводы(боря), ждёшь);
      } else {
         if (р != null && "сундук".equals(р.вопрос)) {
            ответы.add(new WheelShow.Ответ("дрова_отдай", "Отдай", true, ""));
            ответы.add(new WheelShow.Ответ("дрова_пусть", "Пусть лежит", true, ""));
         }

         String отказ = боря.дроваОтказ();
         String проводы = проводы(боря);
         String нельзя = !рано(боря, 0).isEmpty()
            ? рано(боря, 0)
            : (
               !проводы.isEmpty()
                  ? проводы
                  : (
                     боря.шахта().глубоко(боря)
                        ? "Мы глубоко в шахте"
                        : (
                           боря.шахта().заперта()
                              ? "Сначала выйдите из шахты"
                              : (
                                 боря.замуровал() != null
                                    ? "Боря замурован"
                                    : (
                                       боря.вОбмороке()
                                          ? "Боря в обмороке"
                                          : (
                                             боря.method_6113()
                                                ? "Боря спит"
                                                : (
                                                   боря.злится() && боря.злойОтказал()
                                                      ? "Боря злится"
                                                      : ("дождь".equals(отказ) ? "Идёт дождь" : ("устал".equals(отказ) ? "Боря устал" : ждёшь))
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
         int ступень = Axes.ступеньУ(боря);
         if (нельзя.isEmpty() && ступень >= 4) {
            for (int сколько : ступень >= 5 ? new int[]{16, 32, 64, 128} : new int[]{16, 32, 64}) {
               ответы.add(new WheelShow.Ответ("дерево:" + сколько, String.valueOf(сколько), true, "", "Попросить…/Добудь дерева"));
            }

            ответы.add(еды(боря, проводы, ждёшь));
            вШахту(боря, ответы, проводы, ждёшь);
         } else {
            ответы.add(new WheelShow.Ответ("дерево", "Добудь дерева", нельзя.isEmpty(), нельзя, "Попросить…"));
            ответы.add(еды(боря, проводы, ждёшь));
            вШахту(боря, ответы, проводы, ждёшь);
         }
      }
   }

   private static void вШахту(BoryaEntity боря, List<WheelShow.Ответ> ответы, String проводы, String ждёшь) {
      if (MineProgress.взят("сам")) {
         String нельзя = !проводы.isEmpty() ? проводы : вШахтуНельзя(боря);
         if (нельзя.isEmpty()) {
            нельзя = боря.свояШахта().ждётДождя() ? "Пойдёт после дождя" : ждёшь;
         }

         ответы.add(new WheelShow.Ответ("в_шахту", "Сходи в шахту", нельзя.isEmpty(), нельзя, "Попросить…"));
      }
   }

   public static String вШахтуНельзя(BoryaEntity боря) {
      if(!OpenSkills.шахта()||!MineProgress.взят("сам"))return "Изучи самостоятельную шахту";
      String проводы = проводы(боря);
      return !проводы.isEmpty()
         ? проводы
         : (
            боря.шахта().заперта()
               ? "Сначала выйдите из шахты"
               : (
                  боря.замуровал() != null
                     ? "Боря замурован"
                     : (
                        боря.вОбмороке()
                           ? "Боря в обмороке"
                           : (
                              боря.method_6113()
                                 ? "Боря спит"
                                 : (
                                    боря.злится()
                                       ? "Боря злится"
                                       : (
                                          боря.свояШахта().вПоходе()
                                             ? "Боря и так уже это делает"
                                             : (
                                                !боря.естьКирка()
                                                   ? "У Бори нет кирки"
                                                   : (
                                                      Tiredness.устал(боря)
                                                         ? "Боря устал"
                                                         : (боря.method_6032() <= боря.method_6063() / 2.0F ? "Боря ранен" : "")
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
   }

   private static boolean вШахтуНачать(class_3222 игрок, BoryaEntity боря) {
      class_3218 мир = игрок.method_51469();
      if (Wood.дождь(мир, боря)) {
         боря.свояШахта().послеДождя(игрок.method_5667(), мир.method_8510());
         боря.ответить(Lines.САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ, игрок);
         McFriend.LOGGER.info("Боря: колесо — «Сходи в шахту» в дождь: подожду и пойду сам, когда кончится");
         return true;
      } else {
         вШахтуПойти(боря, игрок.method_5667(), мир.method_8510());
         боря.ответить(Lines.САМ_В_ШАХТУ_ИДУ, игрок);
         return true;
      }
   }

   public static void вШахтуПойти(BoryaEntity боря, UUID чей, long сейчас) {
      if(!OpenSkills.шахта()||!MineProgress.взят("сам"))return;
      boolean заМной = боря.switched("ходить за мной");
      if (заМной) {
         боря.flip("ходить за мной", false);
      }

      СвояШахта ш = боря.свояШахта();
      if (ш.есть()) {
         double до = Math.hypot(ш.вход().method_10263() + 0.5 - боря.method_23317(), ш.вход().method_10260() + 0.5 - боря.method_23321());
         if (до > 200.0) {
            McFriend.LOGGER.info("Боря: своя шахта осталась далеко ({} бл, вход {}): выкопаю новую", (int)до, ш.вход().method_23854());
            ш.забыть();
         }
      }

      int норма = СвояШахта.норма(MineProgress.уровень(), MineProgress.ПОСЛЕДНИЙ);
      ш.начать(чей, сейчас, норма, заМной);
      McFriend.LOGGER.info("Боря: колесо — «Сходи в шахту»: норма {} блоков руды, своя шахта {}", норма, ш.есть() ? "есть" : "ещё не выкопана");
   }

   private static WheelShow.Ответ еды(BoryaEntity боря, String проводы, String ждёшь) {
      String нельзя = !рано(боря, 1).isEmpty()
         ? рано(боря, 1)
         : (
            !проводы.isEmpty()
               ? проводы
               : (
                  боря.шахта().глубоко(боря)
                     ? "Мы глубоко в шахте"
                     : (
                        боря.шахта().заперта()
                           ? "Сначала выйдите из шахты"
                           : (
                              боря.замуровал() != null
                                 ? "Боря замурован"
                                 : (
                                    боря.вОбмороке()
                                       ? "Боря в обмороке"
                                       : (
                                          боря.method_6113()
                                             ? "Боря спит"
                                             : (
                                                боря.злится() && боря.злойОтказал()
                                                   ? "Боря злится"
                                                   : (
                                                      "дождь".equals(боря.едаОтказ())
                                                         ? "Идёт дождь"
                                                         : (
                                                            "устал".equals(боря.едаОтказ())
                                                               ? "Боря устал"
                                                               : (боря.найдиЕды() != null ? "Боря и так уже это делает" : ждёшь)
                                                         )
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         );
      return new WheelShow.Ответ("еды", "Найди еды", нельзя.isEmpty(), нельзя, "Попросить…");
   }

   private static String проводы(BoryaEntity боря) {
      return боря.проводить() != BoryaEntity.Проводить.ПРОСИТ && !боря.шахта().ждётОтвета()
         ? (боря.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ ? "Сначала проводи Борю" : "")
         : "Сначала ответь Боре";
   }

   static String рано(BoryaEntity боря, int какая) {
      return (!НА_СТЕНДЕ || первыеМинутыНаСтенде) && боря.method_37908() instanceof class_3218 мир && мир.method_8510() < 3600L
         ? подпись(мир.method_8412(), какая)
         : "";
   }

   public static String подпись(long зерно, int какая) {
      return ПРОСЬБЫ_РАНО[Math.floorMod(Long.hashCode(зерно) + какая, ПРОСЬБЫ_РАНО.length)];
   }

   private static boolean дроваНачать(class_3222 игрок, BoryaEntity боря, int выбрано) {
      if (боря.замуровал() != null) {
         return true;
      } else {
         Request р = боря.дрова();
         if (р != null && р.идёт() && !р.себе) {
            р.ужеГоворил = true;
            боря.ответить(р.помощь ? Lines.ДРОВА_УЖЕ_ПОМОГАЮ : Lines.ДРОВА_УЖЕ, игрок);
            return true;
         } else if (Foe.рядомОпасно(боря)) {
            боря.ответить(Lines.БОЙ_ОПАСНО, игрок, Foe.тонОтказа(боря));
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а рядом злой: сейчас опасно");
            return true;
         } else if (боря.злится()) {
            боря.злойОтказал(боря.обиделсяДо());
            боря.ворчать(
               боря.злитсяЗаСтену()
                  ? Lines.ЗАМУРОВАН_ДРОВА_ЗЛЮСЬ
                  : (
                     боря.злитсяЗаДобычу()
                        ? Lines.ДОБЫЧА_ДРОВА_ЗЛЮСЬ
                        : (боря.злитсяЗаПечку() ? Lines.ПЕЧКА_ДРОВА_ЗЛЮСЬ : (боря.злитсяЗаВоду() ? Lines.ВОДА_ДРОВА_ЗЛЮСЬ : Lines.ДРОВА_ЗЛЮСЬ))
                  ),
               Set.of(),
               игрок
            );
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а он злится: не пойду");
            return true;
         } else if (Tiredness.устал(боря)) {
            боря.ответить(Lines.ДРОВА_БЕЗ_СИЛ, игрок);
            боря.дроваОтказ("устал");
            McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а сил нет: пока не отдохнёт, кнопка серая");
            return true;
         } else {
            class_3218 мир = игрок.method_51469();
            if (Wood.дождь(мир, боря)) {
               боря.ответить(Lines.ДРОВА_ДОЖДЬ, игрок);
               боря.дроваОтказ("дождь");
               McFriend.LOGGER.info("Боря: колесо — «Добудь дерева», а на улице дождь: до конца дождя кнопка серая");
               return true;
            } else {
               boolean старыеВСундуке = р != null && р.шаг == Request.Шаг.ДОЛОЖИТЬ && р.вСундуке > 0;
               Request новая;
               if (р != null && р.себе) {
                  новая = р;
                  Wood.себеВТвою(боря, р, игрок, выбрано);
               } else {
                  новая = new Request(игрок.method_5667(), игрок.method_24515());
                  новая.выбрано = выбрано;
               }

               новая.заМной = боря.switched("ходить за мной");
               if (новая.заМной) {
                  боря.flip("ходить за мной", false);
               }

               боря.дрова(новая);
               if (старыеВСундуке) {
                  боря.ответить(Lines.ДРОВА_ЕЩЁ_А_В_СУНДУКЕ, игрок);
               } else if (!Wood.будетПроситьТопор(боря) && (мир.method_8530() || !боря.ответить(Lines.ДРОВА_НОЧЬЮ, игрок))) {
                  боря.ответить(Lines.ДРОВА_ИДУ, игрок);
               }

               McFriend.LOGGER.info("Боря: колесо — «Добудь дерева»{}", выбрано > 0 ? " (" + выбрано + ")" : "");
               return true;
            }
         }
      }
   }

   private static boolean едыНачать(class_3222 игрок, BoryaEntity боря) {
      if (боря.замуровал() != null) {
         return true;
      } else if (боря.злится()) {
         боря.злойОтказал(боря.обиделсяДо());
         боря.ворчать(
            боря.злитсяЗаСтену()
               ? Lines.НАЙДИ_ЗЛЮСЬ_СТЕНА
               : (
                  боря.злитсяЗаДобычу()
                     ? Lines.НАЙДИ_ЗЛЮСЬ_ДОБЫЧА
                     : (боря.злитсяЗаПечку() ? Lines.НАЙДИ_ЗЛЮСЬ_ПЕЧКА : (боря.злитсяЗаВоду() ? Lines.НАЙДИ_ЗЛЮСЬ_ВОДА : Lines.НАЙДИ_ЗЛЮСЬ_УДАРЫ))
               ),
            Set.of(),
            игрок
         );
         McFriend.LOGGER.info("Боря: колесо — «Найди еды», а он злится: не пойду");
         return true;
      } else {
         class_3218 мир = игрок.method_51469();
         if (Wood.дождь(мир, боря)) {
            боря.ответить(Lines.НАЙДИ_ДОЖДЬ, игрок, Set.of("охота"));
            боря.едаОтказ("дождь");
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а на улице дождь: не пойду, до конца дождя кнопка серая");
            return true;
         } else if (Tiredness.устал(боря)) {
            боря.ответить(Lines.НАЙДИ_УСТАЛ, игрок, Set.of("охота"));
            боря.едаОтказ("устал");
            McFriend.LOGGER.info("Боря: колесо — «Найди еды», а сил нет: пока не отдохнёт, кнопка серая");
            return true;
         } else {
            boolean заМной = боря.switched("ходить за мной");
            if (заМной) {
               боря.flip("ходить за мной", false);
            }

            боря.найдиЕды(игрок.method_5667(), мир.method_8510(), заМной);
            боря.ответить(Lines.НАЙДИ_ИДУ, игрок, Set.of("охота"));
            McFriend.LOGGER.info("Боря: колесо — «Найди еды»");
            return true;
         }
      }
   }

   public static void открыть(class_3222 игрок, WheelAsk просьба) {
      BoryaEntity боря = ближний(игрок);
      boolean recall = просьба.recall() && net.donila.friend.task.CompanionRecall.available(игрок);
      if (боря == null && !recall) {
         игрок.method_7353(class_2561.method_43470("Бори рядом нет"), true);
         return;
      }
      class_2338 кровать = боря == null ? null : кровать(игрок, просьба.смотрю());
      var options = new ArrayList<WheelShow.Ответ>();
      if (recall) options.add(new WheelShow.Ответ(net.donila.friend.task.CompanionRecall.CHOICE, "Позвать к себе", true, ""));
      if (боря != null) options.addAll(ответы(игрок, боря, кровать));
      String заголовок = боря == null ? "Боря далеко" : боря.method_5477().getString();
      if (боря != null) {
         String статус = "";
         if (боря.method_5854() instanceof net.minecraft.class_1690) статус = "В лодке";
         else if (игрок.method_5854() instanceof net.minecraft.class_1690 судно
             && !(судно instanceof net.minecraft.class_7264) && судно.method_5685().size() >= 2) статус = "В лодке нет места";
         else if (боря.tasks().current() instanceof Лодка) статус = "Иду к лодке";
         else if (боря.tasks().стоитЗаТобой(боря)) статус = "Жду рядом";
         else if (боря.tasks().заТобой()) статус = "Иду за тобой";
         else if (боря.tasks().current() instanceof Рыбалка) статус = "Рыбачу";
         if (!статус.isEmpty()) заголовок += " · " + статус;
      }
      ServerPlayNetworking.send(игрок, new WheelShow(заголовок,
         options, кровать == null ? Long.MIN_VALUE : кровать.method_10063()));
   }

   public static boolean выбрал(class_3222 игрок, WheelPick выбор) {
      if (net.donila.friend.task.CompanionRecall.CHOICE.equals(выбор.id())) {
         return net.donila.friend.task.CompanionRecall.request(игрок);
      }
      BoryaEntity боря = ближний(игрок);
      if (боря == null) return false;
      try (var progress = net.donila.friend.skills.WorldSkills.forCat(боря)) {
         return chooseForCat(игрок, выбор, боря);
      }
   }

   public static java.util.Set<String> dialogueActions(class_3222 player,BoryaEntity cat) {
      if(cat.companionOwner()!=null&&!cat.isCompanionOwner(player))return java.util.Set.of();
      try(var progress=net.donila.friend.skills.WorldSkills.forCat(cat)){
         return ответы(player,cat,null).stream().filter(WheelShow.Ответ::можно).map(WheelShow.Ответ::id)
            .map(id -> id.startsWith("дерево:") ? "дерево" : id)
            .filter(java.util.Set.of("иди","не_ходи","домой","рыбалка","рыбалка_стоп","рыба_отдай","в_шахту","вернуться_из_шахты","follow_close","follow_far","follow_default","погладить","дерево","еды")::contains).collect(java.util.stream.Collectors.toUnmodifiableSet());
      }
   }
   public static boolean dialogueAction(class_3222 player,BoryaEntity cat,String action){
      if(!dialogueActions(player,cat).contains(action))return false;
      try(var progress=net.donila.friend.skills.WorldSkills.forCat(cat)){
         String choice = action;
         if (action.equals("дерево") && Axes.ступеньУ(cat) >= 4) {
            choice = ответы(player,cat,null).stream().anyMatch(answer -> answer.id().equals("дерево:32") && answer.можно())
               ? "дерево:32" : "дерево";
         }
         boolean handled = chooseForCat(player,new WheelPick(choice,Long.MIN_VALUE),cat);
         return handled && (!action.equals("дерево") || cat.дрова() != null && !cat.дрова().себе && cat.дрова().идёт());
      }
   }
   private static boolean chooseForCat(class_3222 игрок, WheelPick выбор, BoryaEntity боря) {
      {
         class_2338 кровать = выбор.кровать() == Long.MIN_VALUE ? null : кровать(игрок, выбор.кровать());
         WheelShow.Ответ ответ = ответы(игрок, боря, кровать).stream().filter(о -> о.id().equals(выбор.id())).findFirst().orElse(null);
         if (ответ != null && ответ.можно()) {
            String var5 = ответ.id();
            switch (var5) {
               case "cat_son", "cat_why", "cat_joke", "cat_twins":
                  return net.donila.friend.task.Observations.answer(игрок, боря, var5);
               case "blueprint_confirm", "blueprint_cancel":
                  return net.donila.friend.blueprint.Construction.choose(игрок, боря, var5);
               case "иди":
                  СвояШахта.Поход текущийПоход = боря.свояШахта().поход();
                  if (текущийПоход != null && (текущийПоход.чей == null || текущийПоход.чей.equals(игрок.method_5667()))
                      && (текущийПоход.шаг == СвояШахта.Шаг.МЕСТО || текущийПоход.шаг == СвояШахта.Шаг.ВНИЗ)) {
                     текущийПоход.заМной = true;
                     СамВШахту.позватьОбратно(боря);
                     игрок.method_7353(class_2561.method_43470(net.donila.friend.talk.AiSettings.get().enabled()?"[Задание] Возврат из шахты":"Боря: Бросаю копать и иду к тебе."), true);
                     return true;
                  }
                  if (боря.шахта().нельзяЗаТобой() && !OpenSkills.шахта()) {
                     боря.said().забыть(Lines.ШАХТА_НЕ_ПОЛЕЗУ);
                     боря.ворчать(Lines.ШАХТА_НЕ_ПОЛЕЗУ, Set.of(), игрок);
                     McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а ты в шахте и навыка шахты нет: не полезу");
                     return true;
                  }

                  if (боря.злится()) {
                     боря.злойОтказал(боря.обиделсяДо());
                     class_2960 злюсь = боря.злитсяЗаСтену()
                        ? Lines.ЗАМУРОВАН_ЗЛЮСЬ
                        : (
                           боря.злитсяЗаДобычу()
                              ? Lines.ДОБЫЧА_ЗЛЮСЬ
                              : (боря.злитсяЗаПечку() ? Lines.ПЕЧКА_ЗЛЮСЬ : (боря.злитсяЗаВоду() ? Lines.ВОДА_ЗЛЮСЬ : Lines.ЗЛЮСЬ))
                        );
                     боря.said().забыть(злюсь);
                     боря.ворчать(злюсь, Set.of(), игрок);
                     McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а он злится: не пойду");
                     return true;
                  }

                  if (Tiredness.отдыхает(боря) && Sleep.естьГдеЛечь(боря)) {
                     боря.усталость().отказалЗаМной(true);
                     боря.said().забыть(Lines.НЕ_ПОЙДУ);
                     Remark.сказать(боря, Lines.НЕ_ПОЙДУ, null);
                     McFriend.LOGGER.info("Боря: колесо — «Иди за мной», а сил нет: не пойду, пока не отдохну");
                     return true;
                  }

                  if (боря.свояШахта().вПоходе()) {
                     СвояШахта.Поход поход = боря.свояШахта().поход();
                     поход.заМной = true;
                     if (поход.бросил.isEmpty()) {
                        поход.бросил = "за мной";
                     }

                     боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                     McFriend.LOGGER
                        .info(
                           "Боря: колесо — «Иди за мной» посреди похода в шахту: поднимусь, отдам, что накопал, и пойду ({} из {})", поход.всего(), поход.норма
                        );
                     return true;
                  }

                  Request р = боря.дрова();
                  if (р != null && р.себе) {
                     Wood.себеБросить(боря);
                  } else if (р != null && (р.идёт() || р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ)) {
                     р.заМной = true;
                     р.неРаньше = -1L;
                     if (р.шаг == Request.Шаг.ПРИ_ВСТРЕЧЕ) {
                        р.шаг = Request.Шаг.ОТДАТЬ;
                     }

                     if (р.бросил.isEmpty() || "топор".equals(р.бросил)) {
                        р.бросил = "за мной";
                     }

                     боря.шахта().позвал(боря);
                     боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                     McFriend.LOGGER.info("Боря: колесо — «Иди за мной» посреди дров: отдам, что успел, и пойду ({}/{})", р.нарублено, р.сколько);
                     return true;
                  }

                  if (боря.найдиЕды() != null) {
                     боря.найдиЕдыПозвать();
                     боря.шахта().позвал(боря);
                     боря.ответить(Lines.ИДУ_ЗА_ТОБОЙ, игрок);
                     McFriend.LOGGER.info("Боря: колесо — «Иди за мной» посреди «Найди еды»: отдам, что добыл, и пойду");
                     return true;
                  }

                  Рыбалка.заказать(боря,false);
                  боря.flip("ходить за мной", true);
                  боря.следоватьЗа(игрок);
                  боря.шахта().позвал(боря);
                  Remark.сказать(боря, боря.кровать().несёт() ? Lines.НЕСУ_А_ТЫ_ЗОВЁШЬ : Lines.ИДУ_ЗА_ТОБОЙ, null);
                  break;
               case "домой":
                  боря.flip("ходить за мной", false);
                  боря.запасБлоков().отпустил();
                  боря.домой();
                  if (боря.злится()) {
                     боря.said().забыть(Lines.ДОМОЙ_ЗЛОЙ);
                     боря.ворчать(Lines.ДОМОЙ_ЗЛОЙ, Set.of(), игрок);
                  } else if (Tiredness.отдыхает(боря)) {
                     боря.ответить(Lines.ДОМОЙ_БЕЗ_СИЛ, игрок);
                  } else {
                     боря.ответить(Lines.ДОМОЙ_ИДУ, игрок);
                  }

                  McFriend.LOGGER.info("Боря: колесо — «Иди домой»");
                  break;
               case "не_ходи":
                  боря.flip("ходить за мной", false);
                  боря.запасБлоков().отпустил();
                  break;
               case "кровать":
                  boolean новая = !кровать.equals(боря.кровать().где());
                  боря.кровать().назначить(боря, кровать);
                  if (новая) {
                     Remark.сказать(боря, Lines.НОВАЯ_КРОВАТЬ, null, Set.of("колесом"));
                  }
                  break;
               case "очнись":
                  if((боря.companionOwner()!=null&&!боря.isCompanionOwner(игрок))||игрок.method_5858(боря)>9||!(боря.погиб()||боря.вОбмороке()||боря.обморокСохранён()))return false;
                  boolean fallen=боря.погиб();
                  if(fallen){var apple=игрок.method_6047();if(!apple.method_31574(net.minecraft.class_1802.field_8463))return false;if(!игрок.method_31549().field_7477)apple.method_7934(1);}
                  боря.очнуться();
                  if(fallen){боря.method_6033(Math.min(боря.method_6063(),6));боря.bubble().сказать("Спасибо, что не бросил меня.");}
                  return true;
               case "разбудить":
                  Sleep.разбудить(боря, игрок);
                  break;
               case "провожу":
               case "не_провожу":
                  боря.ответПроводить(ответ.id());
                  break;
               case "шахта_пошли":
                  боря.шахта().ответ(боря, true);
                  break;
               case "шахта_нет":
                  боря.шахта().ответ(боря, false);
                  break;
               case "отдай_руду":
                  РудуТебе.нажал(боря, игрок);
                  break;
               case "в_шахту":
                  return вШахтуНачать(игрок, боря);
               case "follow_close", "follow_far", "follow_default":
                  боря.followDistanceMode(var5.equals("follow_close") ? 1 : var5.equals("follow_far") ? 2 : 0);
                  боря.bubble().сказать(var5.equals("follow_close") ? "Буду рядом." :
                     var5.equals("follow_far") ? "Ладно, буду держаться чуть дальше." : "Пойдём как обычно.");
                  return true;
               case "second_home_yes", "second_home_no", "second_home_check":
                  return net.donila.friend.task.SecondHome.answer(игрок, боря, var5);
               case "ai_question":
                  игрок.method_43496(class_2561.method_43470("Открой чат и нажми сюда, чтобы написать Боре").method_27694(style ->
                     style.method_10958(new net.minecraft.class_2558(net.minecraft.class_2558.class_2559.field_11745, "/borya ask "))));
                  return true;
               case "погладить":
                  return canPet(игрок, боря) && pettingAddons().stream().anyMatch(addon -> addon.pet(игрок, боря));
               case "дать_удочку":
                  var удочка = игрок.method_6047();
                  if (!боря.stow(удочка.method_46651(1)).method_7960()) {
                     игрок.method_7353(class_2561.method_43470("В мешке Бори нет места для удочки."), true);
                     return false;
                  }
                  удочка.method_7934(1);
                  игрок.method_7353(class_2561.method_43470("Боря взял удочку."), true);
                  return true;
               case "рыба_отдай":
                  return Рыбалка.отдатьРыбу(боря, игрок);
               case "рыбалка", "рыбалка_стоп":
                  Рыбалка.заказать(боря, var5.equals("рыбалка"));
                  return true;
               case "лодка_стоп":
                  Лодка.отменить(боря);
                  return true;
               case "лодка_берег":
                  boolean рейс = Лодка.заказать(боря, игрок);
                  if (!рейс) игрок.method_7353(class_2561.method_43470("Нужна пустая лодка рядом с Борей и прямой путь по воде к берегу. Посмотри на берег."), true);
                  return рейс;
               case "вернуться_из_шахты":
                  СамВШахту.позватьОбратно(боря);
                  игрок.method_7353(class_2561.method_43470(net.donila.friend.talk.AiSettings.get().enabled()?"[Задание] Возврат из шахты":"Боря: Иду к выходу!"), true);
                  return true;
               case "выучить_мешок", "выучить_сад":
                  boolean куплено = net.donila.friend.skills.BoryaProgress.взять(var5.equals("выучить_мешок") ? "мешок" : "сад");
                  if (куплено) игрок.method_7353(class_2561.method_43470("Навык открыт"), true);
                  return куплено;
               case "сад_палка":
                  return net.donila.friend.task.Садовничество.giveWand(игрок);
               case "сад_грядка", "сад_сундук":
                  class_2338 цель = net.donila.friend.task.Садовничество.взгляд(игрок);
                  boolean грядка = var5.equals("сад_грядка");
                  boolean принято = грядка ? боря.свояШахта().грядка().отметить(игрок, цель)
                     : боря.свояШахта().грядка().склад(игрок, цель);
                  игрок.method_7353(class_2561.method_43470(принято ? (грядка ? "Грядка отмечена. Укажи сундук в пределах 8 блоков." : "Сундук урожая назначен.")
                     : "Сначала отметь грядку и выбери сундук рядом с ней."), true);
                  return принято;
               case "дерево":
                  return дроваНачать(игрок, боря, 0);
               case "еды":
                  return едыНачать(игрок, боря);
               case "дрова_хватит":
                  боря.дрова().бросил = "хватит";
                  break;
               case "дрова_не_надо":
                  боря.дрова().бросил = "не надо";
                  боря.помощьНеНадо(Chops.серия(игрок.method_5667()));
                  break;
               case "снаряжение_пока":
                  боря.снаряжение().покаТак(боря, игрок);
                  break;
               case "еда_нет":
                  боря.голод().ответНет(игрок);
                  break;
               case "верстак_покажу":
                  боря.запасДерева().ответил("покажу");
                  break;
               case "верстак_где_хочешь":
                  боря.запасДерева().ответил("где хочешь");
                  break;
               case "это_тебе":
                  боря.броски().этоТебе(игрок, боря);
                  break;
               case "дрова_руками":
                  боря.дрова().ответ = "руками";
                  break;
               case "дрова_можно":
                  боря.дрова().ответ = "можно";
                  break;
               case "дрова_нельзя":
                  боря.дрова().ответ = "нельзя";
                  break;
               case "дрова_отдай":
                  боря.дрова().ответ = "отдай";
                  break;
               case "дрова_пусть":
                  боря.дрова().ответ = "пусть";
                  break;
               default:
                  if (ответ.id().startsWith("дерево:")) {
                     return дроваНачать(игрок, боря, Integer.parseInt(ответ.id().substring("дерево".length() + 1)));
                  }

                  return false;
            }

            McFriend.LOGGER.info("Боря: колесо — «{}»", ответ.текст());
            return true;
         } else {
            McFriend.LOGGER.info("Боря: колесо — «{}» уже нельзя", выбор.id());
            return false;
         }
      }
   }
}
