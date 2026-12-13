package net.donila.friend.task;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.wood.Request;
import net.minecraft.class_1301;
import net.minecraft.class_1657;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_5712;
import net.minecraft.class_2350.class_2353;

final class Follow implements Task {
   static final int RANK = 10;
   static final int INNER = 2;
   static final int OUTER = 4;
   static final double CLOSE = 4.5;
   static final double REAIM = 3.0;
   static final int CHECK = 10;
   static final int GIVE_UP = 1200;
   static final double МИНУТА_БЛИЖЕ = 30.0;
   static final int REST = 40;
   static final int НЕ_ДОШЁЛ = 3;
   static final int REST_ДОЛГО = 200;
   static final int DOWN = 4;
   static final int UP = 3;
   static final int ПОГЛЯДЕТЬ_ОТ = 100;
   static final int ПОГЛЯДЕТЬ_ДО = 240;
   static final int ГЛЯДИТ_ОТ = 30;
   static final int ГЛЯДИТ_ДО = 60;
   static final int ЗАМЕТИЛ = 40;
   static final double БЕГОМ_ДАЛЬШЕ = 6.0;
   static final int ДОСМОТРЕТЬ = 20;
   static final double ОТСТАЛ_ДАЛЬ = 20.0;
   static final int ОТСТАЛ_ТИКОВ = 60;
   static final long ОТСТАЛ_ПОМНИТ = 6000L;
   static final double ТЫ_ИДЁШЬ = 0.5;
   static final int ТЫ_ШЁЛ_НЕДАВНО = 20;
   static final int ГЛЯНУЛ = 20;
   static final int НЕ_ДОЙТИ_ТИКОВ = 300;
   static final double НЕ_ДОЙТИ_СДВИГ = 3.0;
   static final int НЕ_ДОЙТИ_СМОТРЕТЬ = 20;
   private long неДойтиС = -1L;
   private class_243 неДойтиГде;
   private boolean неДойтиНаверняка;
   private boolean уТвоихНог;
   private class_1657 player;
   private boolean догнать;
   private class_2338 aim;
   private class_243 aimedFrom;
   private int trip = -1;
   private int walked;
   private double минутаДаль = -1.0;
   private int rest;
   private int неДошёл;
   private int nextCheck;
   private final Survey осмотр = new Survey();
   private int поглядеть;
   private int глядитДо;
   private boolean наВзглядСказал;
   private boolean walking;
   private long отсталС = -1L;
   private class_243 тыБыл;
   private int тыШёлТик = -1000;
   private class_243 глянулКуда;
   private int глянулДо;
   static final double ПОВОДОК_ПЕРВЫЕ_ДНИ = 16.0;
   static final double ПОВОДОК_ТРЕНИРОВКА = 8.0;
   static final long ОТПУСТИТЬ_ТИКОВ = 600L;
   static final double ОТПУСТИТЬ_ДАЛЬ = 32.0;
   static final int ОТПУСТИТЬ_ВНИЗ = 5;
   private boolean просит;
   private int просилТик = -1000;
   static final double ТОННЕЛЬ_ДАЛЬ = 16.0;
   static final double ИДЁШЬ_НА_НЕГО = 2.0;
   static final int ВПЕРЁД = 3;
   static final int ТОННЕЛЬ_КОЛЬЦО = 3;
   static final double ТОННЕЛЬ_БЛИЖЕ = 3.5;
   static final int ИДЁШЬ_НА_НЕГО_ШАГОВ = 2;
   static final int ВБОК_ДАЛЬ = 4;
   static final int СБОКУ_ДОЛЬШЕ = 60;
   private class_2338 сбоку;
   private int сбокуДо;
   private class_243 тыБылВТоннеле;
   private int тыБылТик;
   private int назадДо;
   private int назадВ;
   private final LongArrayList тыЛомал = new LongArrayList();
   static final int КОПАЕШЬ_ЛОМОК = 3;
   static final int КОПАЕШЬ_ЗА = 200;
   static final double ШИРОКО_БЛИЖЕ = 7.0;
   static final int ШИРОКО_ОТ = 4;
   static final int ШИРОКО_ДО = 6;
   private boolean подЗемлёй;
   private int впередиДо;
   private boolean тыНаВоде;
   private boolean видит = true;
   private int видитПроверял = -1000;
   static final int ВИДИТ_РАЗ_В = 10;
   private long неРядомС = -1L;
   private double неРядомДаль;
   private class_2338 столбБыл;
   private int nextLook;
   private java.util.UUID cachedLeader;

   static boolean наХоду(BoryaEntity who) {
      return who.tasks().current() instanceof Follow дело && !дело.догнать && (дело.walking && дело.mine(who) || who.field_6012 - дело.тыШёлТик <= 20);
   }

   static boolean стоитСТобой(BoryaEntity who) {
      return who.tasks().current() instanceof Follow дело && !дело.догнать && !наХоду(who);
   }

   static boolean самСтоит(BoryaEntity who) {
      return who.tasks().current() instanceof Follow дело && !дело.догнать && (!дело.walking || !дело.mine(who));
   }

   @Override
   public String name() {
      return "ходить за мной";
   }

   @Override
   public int rank() {
      return 10;
   }

   boolean стоитРядом(BoryaEntity who) {
      if (this.ведётВТоннеле(who)) {
         return false;
      } else {
         return !this.walking && !this.догнать ? true : !this.догнать && this.player != null && who.method_5739(this.player) <= 4.5;
      }
   }

   @Override
   public String doing() {
      if (this.rest > 0) {
         return "пережидает";
      } else if (this.догнать) {
         return "догоняет тебя";
      } else {
         return this.walking ? "идёт за тобой" : "рядом";
      }
   }

   private boolean заТобой(BoryaEntity who) {
      if (who.switched("ходить за мной")) {
         return true;
      } else if (who.вПутиДомой()) {
         return false;
      } else if (this.вТоннеле(who) && !дроваПоПросьбе(who) && !(who.tasks().current() instanceof КопаетКамень)) {
         return true;
      } else {
         if (who.field_6012 - this.просилТик >= 20) {
            this.просилТик = who.field_6012;
            this.просит = Tiredness.отдыхает(who) && !Sleep.естьГдеЛечь(who);
         }

         return this.просит;
      }
   }

   private static boolean дроваПоПросьбе(BoryaEntity who) {
      Request р = who.дрова();
      return р != null && (р.идёт() || Wood.отдастСейчас(who));
   }

   private boolean вТоннеле(BoryaEntity who) {
      return this.player != null && who.тесно() && who.method_5739(this.player) <= 16.0;
   }

   public boolean ведётВТоннеле(BoryaEntity who) {
      return who.field_6012 < this.впередиДо && this.walking;
   }

   private boolean вперёдВТоннеле(BoryaEntity who) {
      if (who.switched("ходить за мной") || !this.вТоннеле(who)) {
         this.тыБылВТоннеле = null;
         this.впередиДо = 0;
         this.сбоку = null;
         return false;
      } else {
         boolean ведёт = who.field_6012 < this.впередиДо && this.walking && this.mine(who);
         class_243 ты = this.player.method_73189();
         if (this.тыБылВТоннеле != null && who.field_6012 - this.тыБылТик < 5) {
            return ведёт;
         } else {
            class_243 был = this.тыБылВТоннеле;
            this.тыБылВТоннеле = ты;
            this.тыБылТик = who.field_6012;
            if (был != null && (!this.walking || ведёт)) {
               if (!ведёт || this.сбоку == null) {
                  class_243 кНему = who.method_73189().method_1020(ты).method_18805(1.0, 0.0, 1.0);
                  class_243 шаг = ты.method_1020(был).method_18805(1.0, 0.0, 1.0);
                  boolean идёшь = шаг.method_1033() >= 0.2;
                  boolean отНего = идёшь && кНему.method_1033() > 0.001 && шаг.method_1029().method_1026(кНему.method_1029()) < -0.3;
                  if (!ведёт || идёшь && !отНего) {
                     if (!идёшь || шаг.method_1026(кНему) <= 0.0 || кНему.method_1033() > 4.5) {
                        return ведёт;
                     } else if (ведёт && this.aim != null && who.method_73189().method_1022(class_243.method_24955(this.aim)) > 1.5) {
                        this.впередиДо = who.field_6012 + 40;
                        return true;
                     } else {
                        double рост = who.method_17682();
                        class_2338 твоя = ПоТоннелю.клетка(who.method_73183(), this.player.method_24515(), рост);
                        class_2338 его = ПоТоннелю.клетка(who.method_73183(), who.method_24515(), рост);
                        ПоТоннелю дорога = твоя != null && его != null ? ПоТоннелю.от(who.method_73183(), твоя, его, рост) : null;
                        int доНего = дорога == null ? -1 : дорога.шагов(его);
                        if (доНего >= 0 && доНего <= (ведёт ? 3 : 2)) {
                           List<class_2338> путь = дорога.путьМимо(шаг);
                           int он = путь.indexOf(его);
                           if (он >= 0 && он < путь.size() - 1) {
                              class_2338 сбоку = дорога.сбоку(путь, он, 4);
                              class_2338 цель = сбоку != null ? сбоку : путь.get(Math.min(он + 3, путь.size() - 1));
                              if (сбоку != null) {
                                 McFriend.LOGGER.info("Боря: в тоннеле ты идёшь на меня — отхожу в сторону, {}, пропущу тебя", сбоку.method_23854());
                              } else if (!ведёт) {
                                 McFriend.LOGGER.info("Боря: в тоннеле ты идёшь на меня — иду к выходу первым, {}", цель.method_23854());
                              }

                              who.hurry(false);
                              who.sendTo(цель);
                              this.aim = цель;
                              this.aimedFrom = ты;
                              this.trip = who.trip();
                              this.walking = true;
                              this.walked = 0;
                              this.минутаДаль = this.player != null ? who.method_5739(this.player) : -1.0;
                              this.nextCheck = who.field_6012 + 10;
                              this.впередиДо = who.field_6012 + 40;
                              this.сбоку = сбоку;
                              this.сбокуДо = who.field_6012 + 60;
                              return true;
                           } else {
                              if (ведёт) {
                                 who.stop();
                                 this.walking = false;
                              }

                              this.впередиДо = 0;
                              return false;
                           }
                        } else {
                           return ведёт;
                        }
                     }
                  } else {
                     McFriend.LOGGER.info("Боря: в тоннеле ты встал — встал и я");
                     who.stop();
                     this.walking = false;
                     this.впередиДо = 0;
                     return false;
                  }
               } else if (who.method_73189().method_1022(class_243.method_24955(this.сбоку)) > 0.7 && who.field_6012 < this.сбокуДо) {
                  this.впередиДо = who.field_6012 + 40;
                  return true;
               } else {
                  McFriend.LOGGER.info("Боря: в тоннеле встал сбоку, {} — пропускаю тебя", this.сбоку.method_23854());
                  this.сбоку = null;
                  who.stop();
                  this.walking = false;
                  this.впередиДо = 0;
                  return false;
               }
            } else {
               return ведёт;
            }
         }
      }
   }

   private boolean глазаВТоннеле(BoryaEntity who) {
      if (this.вТоннеле(who) && !this.walking) {
         long мир = who.method_73183().method_75260();

         while (who.уши().взять(мир, з -> з.кто() == this.player && з.это(class_5712.field_28165) && з.где().method_1022(who.method_33571()) <= 8.0) != null) {
            this.тыЛомал.add(мир);
         }

         while (!this.тыЛомал.isEmpty() && мир - this.тыЛомал.getLong(0) > 200L) {
            this.тыЛомал.removeLong(0);
         }

         if (this.тыЛомал.size() >= 3) {
            who.присесть(true);
         } else if (this.тыЛомал.isEmpty()) {
            who.присесть(false);
         }

         int сейчас = who.field_6012;
         if (this.назадВ == 0) {
            this.назадВ = сейчас + this.между(who, 60, 120);
         }

         if (сейчас >= this.назадВ) {
            class_243 отТебя = who.method_73189().method_1020(this.player.method_73189()).method_18805(1.0, 0.0, 1.0);
            if (отТебя.method_1033() > 0.001) {
               who.eyes().смотреть(who.method_33571().method_1019(отТебя.method_1029().method_1021(8.0)), false);
               this.назадДо = сейчас + this.между(who, 25, 40);
            }

            this.назадВ = сейчас + this.между(who, 80, 140);
         }

         return сейчас < this.назадДо;
      } else {
         return false;
      }
   }

   @Override
   public boolean claims(BoryaEntity who) {
      this.look(who);
      if (this.player == null) {
         return false;
      } else if (who.шахта().нельзяЗаТобой()) {
         return false;
      } else if (who.вПутиДомой()) {
         return false;
      } else if (!who.switched("ходить за мной") && Wood.отдастСейчас(who)) {
         return false;
      } else if (who.свояШахта().вПоходе()) {
         return false;
      } else if (who.switched("ходить за мной") && who.method_5739(this.player) > who.followDistance()) {
         return !Sleep.пораСпать(who);
      } else if (this.заТобой(who)) {
         if (Блоки.копаетРядомСТобой(who) && !Блоки.тыУшёл(who)) {
            return false;
         } else if ((!КопаетКамень.копаетРядомСТобой(who) || КопаетКамень.тыУшёл(who))
            && !who.запасДерева().делатьРядом()
            && (!ДелаетВещи.делаетРядомСТобой(who) || ДелаетВещи.тыУшёл(who))) {
            return Hide.сТобойПрячется(who) ? false : !Sleep.пораСпать(who);
         } else {
            return false;
         }
      } else if (!Блоки.тыУшёл(who) && !КопаетКамень.тыУшёл(who)) {
         Task сейчас = who.tasks().current();
         double поводок = who.шахта().встретить(who)
            ? 4.5
            : (this.подЗемлёй ? 7.0 : (who.шахта().сам().тренировочнаяНочь(who) ? 8.0 : (Появление.первыеДни(who.method_73183()) ? 16.0 : 32.0)));
         return (сейчас == null || сейчас instanceof NothingToDo)
            && !who.уДома()
            && who.method_5739(this.player) > поводок
            && !who.погода().вУкрытии()
            && (!who.погода().вСухомУДождя() || !who.method_73183().method_8520(this.player.method_24515().method_10084()))
            && !Sleep.пораСпать(who)
            && !who.запасБлоков().держитТут(who.method_73183().method_75260())
            && !who.роща().держит(who.method_73183().method_75260());
      } else {
         return !Sleep.пораСпать(who);
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.nextLook = who.field_6012;
      this.look(who);
      this.aim = null;
      this.aimedFrom = null;
      this.trip = -1;
      this.walked = 0;
      this.минутаДаль = -1.0;
      this.rest = 0;
      this.неДошёл = 0;
      this.nextCheck = 0;
      this.walking = false;
      this.неДойтиС = -1L;
      this.неДойтиНаверняка = false;
      this.неРядомС = -1L;
      this.уТвоихНог = false;
      this.догнать = !this.заТобой(who);
      this.поглядеть = 0;
      this.глядитДо = 0;
      this.отсталС = -1L;
      this.глянулКуда = null;
      if (this.догнать) {
         McFriend.LOGGER.info("Боря: догоняю тебя — ты в {} бл", String.format("%.0f", who.method_5739(this.player)));
      } else {
         McFriend.LOGGER.info("Боря: иду за тобой");
      }
   }

   @Override
   public boolean done(BoryaEntity who) {
      if (this.player == null || who.шахта().нельзяЗаТобой()) {
         return true;
      } else if (who.switched("ходить за мной") && who.method_5739(this.player) > who.followDistance()) {
         return Sleep.пораСпать(who);
      } else if (this.заТобой(who)) {
         return Sleep.пораСпать(who)
            || who.запасБлоков().можноРядом()
            || who.запасДерева().камняРядом()
            || who.запасДерева().делатьРядом()
            || Hide.сТобойПрячется(who);
      } else {
         return this.плывётСТобой(who) && !Sleep.пораСпать(who)
            ? false
            : !this.догнать || who.method_5739(this.player) <= (this.подЗемлёй && !this.вТоннеле(who) ? 7.0 : 4.5) || Sleep.пораСпать(who);
      }
   }

   private boolean плывётСТобой(BoryaEntity who) {
      return this.тыНаВоде && мокрый(who) && !Tiredness.устал(who);
   }

   private static boolean мокрый(BoryaEntity who) {
      return who.method_5799() || Terrain.wet(who.method_73183(), who.method_24515()) || Terrain.wet(who.method_73183(), who.method_24515().method_10074());
   }

   private class_2338 водаНадТобой(BoryaEntity who) {
      class_2338 ноги = this.player.method_24515();

      for (class_2338 вода : List.of(ноги, ноги.method_10074())) {
         if (Terrain.wet(who.method_73183(), вода)) {
            class_2338 верх = вода;

            while (Terrain.wet(who.method_73183(), верх.method_10084())) {
               верх = верх.method_10084();
            }

            return верх;
         }
      }

      return null;
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.mine(who)) {
         who.stop();
      }

      who.hurry(false);
      who.догоняет(false);
      who.вплавь(false);
      who.строить(false);
      this.осмотр.сброс(who);
      Gaze.отпустить(who, this.player);
      Gaze.отпустить(who, this.глянулКуда);
      this.глянулКуда = null;
      this.aim = null;
      this.aimedFrom = null;
      this.trip = -1;
      this.walking = false;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.player != null && this.player.method_73183() != who.method_73183()) {
         McFriend.LOGGER.info("Боря: ты в другом мире — к тебе не иду");
         this.player = null;
         this.nextLook = who.field_6012;
      }

      this.look(who);
      if (this.player != null) {
         if (this.догнать && this.заТобой(who)) {
            this.догнать = false;
         }

         if (this.плывётСТобой(who)) {
            who.вплавьДо(who.method_73183().method_75260() + 40L);
         }

         if (!this.отстал(who)) {
            if (!this.отпустить(who)) {
               if (this.догнать || !Wood.помочьПоКнопке(who)) {
                  if (!this.вперёдВТоннеле(who)) {
                     this.ноги(who);
                  }

                  this.заметить(who);
                  this.глаза(who);
               }
            }
         }
      }
   }

   private void заметить(BoryaEntity who) {
      if (наХоду(who)) {
         class_243 туда = Foe.заметилНаБегу(who, this);
         if (туда != null && !this.взглядДержат(who)) {
            this.глянулКуда = Gaze.вПределахЗрачков(who, туда);
            this.глянулДо = who.field_6012 + 20;
            this.осмотр.сброс(who);
            who.eyes().глянуть(this.глянулКуда);
         }
      }
   }

   private boolean взглядДержат(BoryaEntity who) {
      return who.оДожде().держитВзгляд() || who.вода().мнётся() || !"НЕТ".equals(who.вода().наБерегу());
   }

   private boolean отпустить(BoryaEntity who) {
      return false; // explicit follow does not expire when the player stops
   }

   private boolean отстал(BoryaEntity who) {
      return false; // fatigue can slow movement but does not revoke the command
   }

   private void ноги(BoryaEntity who) {
      double away = who.method_5739(this.player);
      this.сверитьДорогу(who, away);
      if (this.rest > 0) {
         this.rest--;
      } else if (this.рядом(who, away)) {
         this.неДошёл = 0;
         this.arrived(who);
      } else if (this.walking && !this.mine(who) && this.aim != null && who.method_73189().method_1022(class_243.method_24955(this.aim)) > 1.5) {
         this.неДойтиОтсюда(who);
         this.pause(who);
         if (++this.неДошёл >= 3) {
            this.rest = who.switched("ходить за мной") ? 20 : 200;
         }
      } else if (this.walking && this.mine(who)) {
         this.onTheWay(who);
      } else if (who.field_6012 >= this.nextCheck) {
         this.nextCheck = who.field_6012 + 8;
         this.aimAt(who);
      }
   }

   private void глаза(BoryaEntity who) {
      if (!this.взглядДержат(who)) {
         if (this.глянулКуда != null) {
            if (who.field_6012 < this.глянулДо) {
               return;
            }

            Gaze.отпустить(who, this.глянулКуда);
            this.глянулКуда = null;
         }

         if (this.walking && this.mine(who)) {
            this.наТебя(who);
         } else {
            int сейчас = who.field_6012;
            Watched взгляд = who.watched();
            if (взгляд.смотрит() && взгляд.кто() == this.player && взгляд.копилка() >= 40) {
               this.глядитДо = Math.max(this.глядитДо, сейчас + 20);
               if (!this.наВзглядСказал && взгляд.копилка() >= 120) {
                  this.наВзглядСказал = true;
                  Remark.сказать(who, Lines.УСТАВИЛСЯ, this);
               }
            } else if (взгляд.копилка() < 40) {
               this.наВзглядСказал = false;
            }

            if (this.поглядеть == 0) {
               this.поглядеть = сейчас + this.между(who, 100, 240);
            }

            if (сейчас >= this.поглядеть) {
               this.глядитДо = Math.max(this.глядитДо, сейчас + this.между(who, 30, 60));
               this.поглядеть = сейчас + this.между(who, 100, 240);
            }

            if (сейчас < this.глядитДо) {
               this.наТебя(who);
            } else {
               Gaze.отпустить(who, this.player);
               if (!this.глазаВТоннеле(who)) {
                  this.осмотр.tick(who);
               }
            }
         }
      }
   }

   private void наТебя(BoryaEntity who) {
      if (!this.видитТебя(who)) {
         Gaze.отпустить(who, this.player);
         if (!this.walking) {
            this.осмотр.tick(who);
         } else {
            this.осмотр.сброс(who);
         }
      } else {
         this.осмотр.сброс(who);
         Gaze.глазами(who, this.player);
      }
   }

   private boolean видитТебя(BoryaEntity who) {
      if (who.field_6012 - this.видитПроверял >= 10 || who.field_6012 < this.видитПроверял) {
         this.видитПроверял = who.field_6012;
         this.видит = this.player != null && Sights.видитТебя(who, this.player);
      }

      return this.видит;
   }

   private int между(BoryaEntity who, int least, int most) {
      return least + who.method_59922().method_43048(most - least + 1);
   }

   private void arrived(BoryaEntity who) {
      if (this.walking) {
         if (this.mine(who)) {
            who.stop();
         }

         who.hurry(false);
         who.догоняет(false);
         this.walking = false;
         this.aim = null;
         this.aimedFrom = null;
         this.trip = -1;
      }
   }

   private void onTheWay(BoryaEntity who) {
      if (++this.walked > 1200) {
         double даль = who.method_5739(this.player);
         if (!(this.минутаДаль >= 0.0) || !(this.минутаДаль - даль >= 30.0)) {
            McFriend.LOGGER
               .info(
                  "Боря: за тобой не поспеть, пережду (за минуту ближе на {} бл)", this.минутаДаль >= 0.0 ? String.valueOf((int)(this.минутаДаль - даль)) : "?"
               );
            this.pause(who);
            return;
         }

         McFriend.LOGGER.info("Боря: минуту иду за тобой, стал ближе на {} бл — иду дальше", (int)(this.минутаДаль - даль));
         this.walked = 0;
         this.минутаДаль = даль;
      }

      if (who.field_6012 >= this.nextCheck) {
         this.nextCheck = who.field_6012 + 10;
         if (this.aimedFrom != null && this.player.method_73189().method_1025(this.aimedFrom) > 9.0) {
            this.aimAt(who);
         }
      }
   }

   private class_2338 тыСтоишь(BoryaEntity who) {
      class_2338 ноги = this.player.method_24515();
      return !this.player.method_24828() && !летит(this.player) && !this.player.method_5799() && !this.player.method_6101() && !this.player.method_5765()
         ? Terrain.footing(who.method_73183(), ноги, this.player.method_17682())
         : ноги;
   }

   private double тыВысота(BoryaEntity who) {
      class_2338 где = this.тыСтоишь(who);
      return где.equals(this.player.method_24515()) ? this.player.method_23318() : Terrain.footHeight(who.method_73183(), где);
   }

   private void aimAt(BoryaEntity who) {
      class_2338 тыСтоишь = this.тыСтоишь(who);
      class_243 ты = this.player.method_73189();
      class_2338 вода = Tiredness.устал(who) ? null : this.водаНадТобой(who);
      class_2338 spot = мокрый(who) ? вода : null;
      Predicate<class_2338> вровень = Теснота.подЗемлёй(who.method_73183(), who.method_24515())
         ? this.вровень(who).and(место -> !Теснота.подСталактитом(who.method_73183(), место)).and(место -> !Постройки.уСпавнера(who, место))
         : this.вровень(who);
      boolean столбом = false;
      if (spot == null && this.вТоннеле(who)) {
         spot = Spots.near(who.method_73183(), Spots.of(who.method_73183()), тыСтоишь, 2, 3, 4, 3, who.method_24515(), who.method_17682(), вровень);
      }

      if (spot == null && this.подЗемлёй && !this.вТоннеле(who) && !who.switched("ходить за мной")) {
         spot = Spots.near(
            who.method_73183(),
            Spots.of(who.method_73183()),
            тыСтоишь,
            4,
            6,
            4,
            3,
            who.method_24515(),
            who.method_17682(),
            место -> class_243.method_24955(место).method_1022(ты) <= 7.0 && вровень.test(место)
         );
      }

      if (spot == null) {
         double distance = who.followDistance();
         int outer = (int)Math.ceil(distance);
         spot = Spots.near(who.method_73183(), Spots.of(who.method_73183()), тыСтоишь,
            distance > 5 ? 5 : 1, outer, 4, 3, who.method_24515(), who.method_17682(),
            место -> class_243.method_24955(место).method_1022(ты) <= distance && вровень.test(место));
      }

      if (spot == null) {
         spot = Spots.near(who.method_73183(), Spots.of(who.method_73183()), тыСтоишь, 2, 4, 4, 3, who.method_24515(), who.method_17682(), вровень);
      }

      if (spot == null) {
         spot = Spots.near(who.method_73183(), Spots.of(who.method_73183()), тыСтоишь, 1, 4, 4, 3, who.method_24515(), who.method_17682(), вровень);
      }

      if (spot == null && Постройки.уСпавнера(who, тыСтоишь)) {
         this.pause(who);
      } else {
         if (spot == null) {
            spot = вода;
         }

         if (spot == null) {
            this.неДойтиОтсюда(who);
            spot = this.столбКТебе(who);
            столбом = spot != null;
         }

         this.уТвоихНог = spot != null && spot.equals(who.method_24515());
         if (spot != null && !this.уТвоихНог) {
            who.hurry(true);
            who.догоняет(who.method_5739(this.player) > 6.0 || this.player.method_5624());
            who.вплавь(true);
            who.строить(true);
            boolean наХоду = this.walking && this.mine(who) && who.перецелиться(spot, столбом);
            if (!наХоду) {
               if (столбом) {
                  who.sendToExact(spot);
               } else {
                  who.sendTo(spot);
               }
            }

            this.aim = spot;
            this.aimedFrom = this.player.method_73189();
            this.trip = who.trip();
            this.walking = true;
            this.walked = 0;
            this.минутаДаль = who.method_5739(this.player);
            this.nextCheck = who.field_6012 + 10;
         } else {
            this.pause(who);
         }
      }
   }

   private void сверитьДорогу(BoryaEntity who, double away) {
      if (!this.рядом(who, away) && !this.уТвоихНог) {
         if (who.field_6012 % 20 == 0) {
            Дорога.Ответ дорога = Дорога.спросить(who, this.player);
            if (дорога == Дорога.Ответ.НЕТ) {
               this.неДойтиОтсюда(who);
               this.неДойтиНаверняка = true;
            } else if (дорога == Дорога.Ответ.ЕСТЬ && this.неДойтиНаверняка) {
               this.неДойтиС = -1L;
               this.неДойтиНаверняка = false;
            }
         }

         if (this.неДойтиС >= 0L && !this.неДойтиНаверняка && who.method_73189().method_1022(this.неДойтиГде) > 3.0) {
            this.неДойтиС = -1L;
         }

         long сейчас = who.method_73183().method_75260();
         if (!(away <= 8.0) && (Теснота.подЗемлёй(who.method_73183(), who.method_24515()) || Теснота.подЗемлёй(who.method_73183(), this.player.method_24515()))
            )
          {
            if (this.неРядомС < 0L || away <= this.неРядомДаль - 2.0) {
               this.неРядомС = сейчас;
               this.неРядомДаль = away;
            } else if (сейчас - this.неРядомС >= 300L) {
               if (this.неДойтиС < 0L || this.неДойтиС > this.неРядомС) {
                  this.неДойтиС = this.неРядомС;
                  this.неДойтиГде = who.method_73189();
                  McFriend.LOGGER.info("Боря: под землёй дорога к тебе дольше {} с — как «дороги нет», телепорт", 15);
               }

               this.неДойтиНаверняка = true;
            }
         } else {
            this.неРядомС = -1L;
         }
      } else {
         this.неДойтиС = -1L;
         this.неДойтиНаверняка = false;
         this.неРядомС = -1L;
      }
   }

   private class_2338 столбКТебе(BoryaEntity who) {
      if (who.естьЧемСтроить() && !летит(this.player)) {
         class_2338 ты = this.тыСтоишь(who);
         class_2338 лучшее = null;
         double ближе = Double.MAX_VALUE;

         for (class_2350 сторона : class_2353.field_11062) {
            class_2338 к = ты.method_10093(сторона);
            boolean пусто = true;

            for (int y = 0; y < Math.ceil(who.method_17682()) && пусто; y++) {
               class_2338 клетка = к.method_10086(y);
               пусто = who.method_73183().method_8320(клетка).method_26220(who.method_73183(), клетка).method_1110()
                  && who.method_73183().method_8316(клетка).method_15769();
            }

            double д = к.method_10262(who.method_24515());
            if (пусто && д < ближе) {
               ближе = д;
               лучшее = к;
            }
         }

         if (лучшее != null && !лучшее.equals(this.столбБыл)) {
            McFriend.LOGGER.info("Боря: места у тебя нет — строю столб к тебе, в {}", лучшее.method_23854());
         }

         this.столбБыл = лучшее;
         return лучшее;
      } else {
         return null;
      }
   }

   private boolean рядом(BoryaEntity who, double away) {
      if (away > (who.switched("ходить за мной") ? Math.min(who.followDistance(), this.вТоннеле(who) ? 3.5 : 8.0) : (this.вТоннеле(who) ? 3.5 : (this.подЗемлёй ? 7.0 : who.followDistance())))) {
         return false;
      } else {
         return who.естьЧемСтроить() && !летит(this.player) ? who.method_24828() && this.вровень(who).test(who.method_24515()) : true;
      }
   }

   private Predicate<class_2338> вровень(BoryaEntity who) {
      double ты = this.тыВысота(who);
      return who.естьЧемСтроить() && !летит(this.player) ? место -> место.method_10264() > ты - 1.0 : место -> true;
   }

   private static boolean летит(class_1657 ты) {
      return ты.method_31549().field_7479 || ты.method_6128();
   }

   private void неДойтиОтсюда(BoryaEntity who) {
      if (this.неДойтиС < 0L) {
         this.неДойтиС = who.method_73183().method_75260();
         this.неДойтиГде = who.method_73189();
         McFriend.LOGGER.info("Боря: дороги к тебе нет, через {} с телепорт", 15);
      }
   }

   boolean неДойти(BoryaEntity who) {
      return this.неДойтиС >= 0L && who.method_73183().method_75260() - this.неДойтиС >= 300L;
   }

   private void pause(BoryaEntity who) {
      if (this.mine(who)) {
         who.stop();
      }

      who.hurry(false);
      who.догоняет(false);
      this.walking = false;
      this.aim = null;
      this.aimedFrom = null;
      this.trip = -1;
      this.rest = who.switched("ходить за мной") ? 8 : 40;
   }

   private boolean mine(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private void look(BoryaEntity who) {
      boolean explicit = who.switched("ходить за мной") && who.ктоВедёт() != null;
      // A new leader must not inherit the previous player's cached target.
      java.util.UUID leader = explicit ? who.ктоВедёт() : null;
      boolean changedLeader = !java.util.Objects.equals(leader, this.cachedLeader);
      if (who.field_6012 >= this.nextLook || changedLeader) {
         this.nextLook = who.field_6012 + 10;
         this.cachedLeader = leader;
         if (who.switched("ходить за мной") && who.ктоВедёт() != null) {
            class_1657 ведущий = who.method_73183().method_18470(who.ктоВедёт());
            this.player = ведущий != null && ведущий.method_5805() && class_1301.field_6155.test(ведущий) ? ведущий : null;
         } else if (who.companionOwner() != null) {
            var owner = who.method_73183().method_18470(who.companionOwner());
            this.player = owner != null && owner.method_5805() && class_1301.field_6155.test(owner) ? owner : null;
         } else {
            this.player = who.method_73183()
            .method_8604(who.method_23317(), who.method_23318(), who.method_23321(), 64.0, entity -> class_1301.field_6155.test(entity) && entity.method_5805());
         if (this.player == null && !who.былРядом()) {
            this.player = who.method_73183()
               .method_8604(
                  who.method_23317(), who.method_23318(), who.method_23321(), -1.0, entity -> class_1301.field_6155.test(entity) && entity.method_5805()
               );
         }

         }

         this.тыНаВоде = this.player != null && this.водаНадТобой(who) != null;
         this.подЗемлёй = this.player != null && Теснота.подЗемлёй(who.method_73183(), this.player.method_24515());
         if (this.player != null) {
            class_243 где = this.player.method_73189();
            if (this.тыБыл != null && где.method_1022(this.тыБыл) > 0.5) {
               this.тыШёлТик = who.field_6012;
            }

            this.тыБыл = где;
         }
      }
   }
}
