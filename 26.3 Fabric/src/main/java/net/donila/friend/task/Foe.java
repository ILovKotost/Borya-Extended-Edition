package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Откуда;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Aim;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Terrain;
import net.donila.friend.perception.Ears;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;

public final class Foe implements Task {
   static final int RANK = 55;
   static final double ОПАСНО_БЛИЖЕ = 16.0;
   static final double ПЯТИТСЯ = 20.0;
   static final double ПЯТИТСЯ_ДО = 22.0;
   static final double БЕЖАТЬ = 10.0;
   static final double К_ТЕБЕ = 32.0;
   static final double ДОМ = 100.0;
   static final double ДОМ_САМ = 30.0;
   public static double домСамПроводы = 30.0;
   public static double домСам = 100.0;
   static final int ТЫ_БЕЖИШЬ = 20;
   static final double ТЫ_БЕЖИШЬ_ШАГ = 2.4;
   static final int НА_СТОН = 25;
   static final int ДОМА_ГЛЯДИТ = 50;
   static final double СТОН_УГОЛ = 70.0;
   static final int ДОМА_ДАЛЬ = 12;
   static final double КРИЧИТ_БЛИЖЕ = 7.0;
   static final int ТУТ_ЖДЁТ = 40;
   static final int ТУТ_НЕДАВНО = 100;
   static final double ОТКОПАЛ_БЛИЖЕ = 8.0;
   static final int ВЫШЕЛ_ИДЁТ = 100;
   static final int УЗНАЛ_ЗЛЫХ = 10;
   static final double УШЁЛ_ОТ_НОРЫ = 10.0;
   static final double РЯДОМ_С_ТОБОЙ = 8.0;
   static final int ГЛЯДИТ = 30;
   static final int УДИВИЛСЯ = 12;
   static final int ОГЛЯДЫВАЕТСЯ = 30;
   static final int ДОСМОТРЕТЬ = 6;
   static final double БЕЖАТЬ_СРАЗУ = 8.0;
   static final double ВПЛОТНУЮ = 3.0;
   static final int ПЯТИТЬСЯ_ТИКОВ = 200;
   static final int ТИШИНА = 200;
   static final double ЗА_СПИНОЙ = 2.0;
   static final int ЗА_СПИНОЙ_ВЫСОТА = 1;
   static final double ДОШЁЛ = 1.6;
   static final double ОТСТАЛ = 3.0;
   static final int СПОКОЙНО = 40;
   static final int СПОКОЙНО_УБИТ = 20;
   static final int ЗА_СПИНОЙ_ГОВОРИТ = 100;
   static final int ПРОЧЬ = 14;
   static final double[] ПРОЧЬ_ВЕЕР = new double[]{0.0, 0.5, -0.5, 1.0, -1.0, 1.5, -1.5, 2.0, -2.0};
   static final int ПРОЧЬ_ВЫСОТА = 8;
   static final int ПРОЧЬ_ДУМАЕТ = 10;
   static final int ПРОЧЬ_ДУМАЕТ_ДО = 80;
   static final double СТОЛБ_ОТРЫВ = 8.0;
   static final int ДОМ_НЕ_ДОВЕРЯЕТ = 1200;
   static final int ДОМОЙ_ТИКОВ = 600;
   static final int ДВЕРЬ_ТИКОВ = 200;
   static final double У_ДВЕРИ = 1.6;
   static final double У_ДВЕРИ_ПОЧТИ = 2.2;
   static final int ЗАЛИВКА = 10;
   static final int ДВЕРЕЙ = 4;
   static final double ТЫ_У_ДВЕРИ = 2.0;
   static final double КОМНАТ_ДАЛЬ = 16.0;
   static final int КОМНАТ = 6;
   static final double НЕ_МИМО = 2.0;
   static final double НАСТИГ = 2.0;
   static final double КРИПЕР_БЛИЖЕ = 8.0;
   private static final Set<Foe.Шаг> СЛЫШИТ_НА_БЕГУ = EnumSet.of(Foe.Шаг.К_ТЕБЕ, Foe.Шаг.ЗА_СПИНОЙ, Foe.Шаг.ДОМОЙ, Foe.Шаг.НОРА, Foe.Шаг.ПРОЧЬ);
   static final double ОТ_КРИПЕРА = 8.0;
   static final int ОТ_КРИПЕРА_ТИКОВ = 120;
   static final double ЩИТ_ОТ_КРИПЕРА = 6.0;
   static final int УКРЫТИЕ_ИЩЕТ = 10;
   static final double ПОДОШЁЛ = 4.0;
   static final double УШЁЛ = 24.0;
   static final int ТИХО_ВЫЙТИ = 100;
   static final int СЛАТЬ_НЕ_ЧАЩЕ = 20;
   static final int НЕ_ПРОЙТИ = 3;
   static final int К_ТЕБЕ_НЕЛЬЗЯ = 600;
   static final int БИЛИ_У_ТЕБЯ = 40;
   static final double У_ТЕБЯ = 4.0;
   private Foe.Шаг шаг = Foe.Шаг.НЕТ;
   private static final Set<Foe.Шаг> ПРЯЧЕТСЯ = EnumSet.of(
      Foe.Шаг.ПЯТИТСЯ,
      Foe.Шаг.К_ТЕБЕ,
      Foe.Шаг.ЗА_СПИНОЙ,
      Foe.Шаг.ДОМОЙ,
      Foe.Шаг.ДОМА,
      Foe.Шаг.ДВЕРЬ,
      Foe.Шаг.В_КОМНАТУ,
      Foe.Шаг.НОРА,
      Foe.Шаг.СТОЛБ,
      Foe.Шаг.НА_СТОЛБЕ,
      Foe.Шаг.КОРОБКА,
      Foe.Шаг.В_КОРОБКЕ,
      Foe.Шаг.В_НОРЕ,
      Foe.Шаг.ПРОЧЬ,
      Foe.Шаг.ОТ_КРИПЕРА,
      Foe.Шаг.УКРЫТИЕ,
      Foe.Шаг.ОТ_ВЫЗЫВАТЕЛЯ
   );
   private net.minecraft.world.entity.Mob моб;
   private int тиков;
   private int trip = -1;
   private net.minecraft.core.BlockPos куда;
   private Burrow нора;
   private boolean нораПодЗемлёй;
   private boolean лёжа;
   private boolean сказал;
   private int доехал = -1;
   private String откудаШаг;
   private net.minecraft.core.BlockPos через;
   private boolean безОбхода;
   private long оглянулсяВ = -1L;
   private long оглянутьсяВ;
   private net.minecraft.world.entity.Mob глядит;
   private net.minecraft.world.entity.player.Player заКем;
   private Set<net.minecraft.core.BlockPos> дом = Set.of();
   private boolean закрыватьДвери;
   private ArrayDeque<net.minecraft.core.BlockPos[]> комнаты;
   private Foe.Поиск комнатаПоиск;
   private net.minecraft.core.BlockPos дверь;
   private net.minecraft.core.BlockPos уДвери;
   private boolean закрывает;
   private final Set<net.minecraft.core.BlockPos> неВышло = new HashSet<>();
   private long заливкаВ;
   private boolean дырявый;
   private net.minecraft.core.BlockPos ждётУ;
   private long спокойноС = -1L;
   private long прочьВ;
   private int прочьСдвиг;
   private long домНеДоверяетДо = Long.MIN_VALUE;
   private net.minecraft.core.BlockPos[] кКомнате;
   private Set<net.minecraft.core.BlockPos> ударенДома;
   private int кКомнатеТиков;
   private long ударенДомаВ;
   private long кТебеНельзяДо = Long.MIN_VALUE;
   private long послалВ = -4611686018427387904L;
   private int неДошёл;
   private boolean загнан;
   private long нораСноваВ = -4611686018427387904L;
   private boolean пятитсяЗаТобой;
   private int толкнул;
   private long толкнутьВ = -4611686018427387904L;
   private long стонБыл = Long.MIN_VALUE;
   private List<net.minecraft.core.BlockPos> проёмы;
   private net.minecraft.world.phys.Vec3 домаКуда;
   private long домаДо;
   private net.minecraft.world.phys.Vec3 тыБыл;
   private long тыБылВ;
   private long тыБежишьС = -1L;
   private boolean самДомой;
   private boolean комнатаВыбрана;
   private boolean кНореШёл;
   private boolean кНореПодошёл;
   private boolean крикнулТут;
   private boolean крикнулОнТут;
   private long ближеС = -1L;
   private long кричалТутВ = -4611686018427387904L;
   private boolean приТебе;
   private boolean сказатьЗарылся;
   private boolean зарылсяСказал;
   private long шлоВ = -4611686018427387904L;
   private Pillar столб;
   private Bunker коробка;
   static final double КОРОБКА_НЕ_БЛИЖЕ = 1.5;
   static final double У_КОРОБКИ = 16.0;
   private boolean сказатьЗаметил;
   static final int СКАЗАТЬ_НЕ_ПОЗЖЕ = 15;
   static final int ОГЛЯНУТЬСЯ_КАЖДЫЕ = 50;
   static final int ОГЛЯНУТЬСЯ_НА = 10;
   static final double ОБХОД = 2.0;
   static final double ОБХОД_СБОКУ = 3.0;
   static final double ДОБЕЖАЛ = 6.0;
   static final double ПРИЖАЛ = 1.0;
   static final double МЕСТО_ОТЪЕХАЛО = 1.0;
   static final double МЕСТО_ДОШЁЛ = 0.5;
   static final double СТРЕЛА_ДО_ТЕБЯ = 8.0;
   private static final net.minecraft.core.BlockPos[] ИЩЕТ = new net.minecraft.core.BlockPos[0];
   private Foe.Поиск поиск;
   static final double У_СТОЛБА = 4.0;
   private float сторонаВНоре;
   private int сторонаВНореДо;
   private int вНореБыл = -1000;
   static final int НОРА_СНОВА = 100;
   static final double ЗЛОЙ_НА_ПОДХОДЕ = 8.0;
   static final double ЗАГНАЛ_БЛИЖЕ = 4.0;
   static final double ВЫЗЫВАТЕЛЬ_ДОСТАЁТ = 22.0;
   static final double ВЫЗЫВАТЕЛЬ_ДАЛЬ = 26.0;
   static final double ВЫЗЫВАТЕЛЬ_НЕ_ДАЛЬШЕ = 42.0;
   static final double ВЫЗЫВАТЕЛЬ_ЗАБЫТЬ = 48.0;
   private double отВызывателяДаль = 26.0;
   private int отВызывателяУдар;
   static final double СБОКУ = 2.0;
   static final double СТОИШЬ_РЯДОМ = 3.0;
   static final double ТЫ_ИДЁШЬ = 0.04;
   private net.minecraft.world.phys.Vec3 провожуБыл;
   private long провожуБылВ;
   private net.minecraft.world.phys.Vec3 провожуШёл;
   static final double НЕ_ТУДА = 16.0;
   static final double ПРОВОДЫ_БЕГОМ = 6.0;
   private double доДомаВНачале = -1.0;
   private boolean неТудаСказал;
   private HomeMemory.Дом домПроводов;
   private long проводыС;
   private boolean проситьСнова;
   private boolean сразуИдём;
   static final int ПО_ДОРОГЕ_НЕ_РАНЬШЕ = 600;
   private static final double У_ДОМА = 24.0;
   static final int ДРАЛСЯ = 100;

   public boolean провожают() {
      return this.шаг == Foe.Шаг.ПРОВОЖАЮТ;
   }

   public static boolean лежит(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && дело.лёжа;
   }

   public static boolean сидитДома(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && дело.шаг == Foe.Шаг.ДОМА;
   }

   public static net.minecraft.world.entity.player.Player прячетсяЗа(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && дело.шаг == Foe.Шаг.ЗА_СПИНОЙ ? дело.заКем : null;
   }

   public static boolean бежитКТебе(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && дело.шаг == Foe.Шаг.К_ТЕБЕ;
   }

   static boolean заСпиной(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && дело.шаг == Foe.Шаг.ЗА_СПИНОЙ;
   }

   @Override
   public String name() {
      return "враг атакует";
   }

   @Override
   public int rank() {
      return 55;
   }

   @Override
   public String doing() {
      return this.шаг.label;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (!(who.level() instanceof net.minecraft.server.level.ServerLevel) || !who.isAlive() || who.погиб() || who.isSleeping()) {
         return false;
      } else if (!who.нораОткрыть().isEmpty() && !who.обморокСохранён()) {
         return true;
      } else if (who.проводить() != BoryaEntity.Проводить.НЕТ) {
         return true;
      } else if (this.столб != null && this.столб.наСтолбе(who)) {
         return true;
      } else if (this.коробка != null && this.коробка.наМесте(who)) {
         return true;
      } else {
         Enemies враги = who.враги();
         if (who.вПутиДомой()) {
            return враги.шипит(who, 8.0) != null || вызыватель(who) != null || who.ранен() && враги.ближний(who, 16.0) != null;
         } else if (враги.шипит(who, 8.0) == null && вызыватель(who) == null && бежатьОт(who) == null && (!who.ранен() || враги.ближний(who, 16.0) == null)) {
            return Follow.наХоду(who)
               ? false
               : враги.новый(who) != null || враги.услышан(who) != null && !ПодЗемлёй.слушаетСам(who) && !СамВШахту.слушаетСам(who) || пятиться(who) != null;
         } else {
            return true;
         }
      }
   }

   private static net.minecraft.world.entity.Mob бежатьОт(BoryaEntity who) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob стрелок = враги.стрелок(who);
      if (стрелок != null && !ЗлойВШахте.заСтеной(who, стрелок)) {
         return стрелок;
      } else {
         net.minecraft.world.entity.Mob нацелился = враги.нацелился(who);
         return нацелился != null
               && (нацелился.distanceTo(who) <= 10.0 || who.hurtTime > 0 || рядомСТобой(who))
               && !Fight.возьмётся(who, нацелился)
               && !ЗлойВШахте.заСтеной(who, нацелился)
            ? нацелился
            : null;
      }
   }

   public static boolean рядомОпасно(BoryaEntity who) {
      Enemies враги = who.враги();
      return who.tasks().current() instanceof Foe || враги.нацелился(who) != null || враги.ближний(who, 16.0) != null;
   }

   public static Set<String> тонОтказа(BoryaEntity who) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob м = враги.нацелился(who);
      return Set.of(Уверенность.тонДоДраки(who, м != null ? м : враги.ближний(who, 16.0)));
   }

   @Override
   public void begin(BoryaEntity who) {
      this.сброс();
      if (who.level().getGameTime() - this.шлоВ > 200L) {
         this.зарылсяСказал = false;
      }

      if (this.коробка != null) {
         if (this.коробка.наМесте(who)) {
            this.моб = who.враги().нацелился(who);
            this.сказатьЗарылся = true;
            this.наШаг(Foe.Шаг.КОРОБКА);
            return;
         }

         McFriend.LOGGER.info("Боря: сбили с места — коробку бросаю");
         this.коробка = null;
      }

      if (!who.нораОткрыть().isEmpty()) {
         McFriend.LOGGER.info("Боря: перезашли — сижу в норе дальше");
         this.лечь(who);
         this.наШаг(who.нораСтоя() ? Foe.Шаг.В_КОРОБКЕ : Foe.Шаг.В_НОРЕ);
      } else {
         if (this.столб != null) {
            if (this.столб.наСтолбе(who)) {
               this.моб = who.враги().нацелился(who);
               this.наШаг(this.столб.готов() ? Foe.Шаг.НА_СТОЛБЕ : Foe.Шаг.СТОЛБ);
               return;
            }

            McFriend.LOGGER.info("Боря: сбили со столба — бросаю его");
            this.столб = null;
         }

         if (this.ударенДома == null || !this.послеУдараДома(who)) {
            if (who.проводить() == BoryaEntity.Проводить.ПРОСИТ) {
               this.наШаг(Foe.Шаг.ПРОСИТ);
               if (this.проситьСнова) {
                  this.проситьСнова = false;
                  McFriend.LOGGER.info("Боря: опасность кончилась — прошу снова");
                  Remark.сказать(who, who.дом().дом() != null ? Lines.БОЙ_ПРОВОДИ_СНОВА : Lines.БОЙ_С_ТОБОЙ_СНОВА, this);
               }
            } else if (who.проводить() == BoryaEntity.Проводить.ПРОВОЖАЮТ) {
               this.провожают(who);
            } else {
               Enemies враги = who.враги();
               net.minecraft.world.entity.Mob крипер = враги.шипит(who, 8.0);
               if (крипер != null) {
                  this.отКрипера(who, крипер);
               } else {
                  net.minecraft.world.entity.Mob вызыватель = вызыватель(who);
                  if (вызыватель != null) {
                     враги.заметил(вызыватель);
                     this.отВызывателя(who, вызыватель);
                  } else {
                     net.minecraft.world.entity.Mob нацелился = бежатьОт(who);
                     if (нацелился != null) {
                        if (!враги.замечен(нацелился) && !сразу(who, нацелился)) {
                           if (враги.видит(нацелился)) {
                              this.заметить(who, нацелился);
                           } else {
                              this.оглянуться(who, нацелился);
                           }
                        } else {
                           враги.заметил(нацелился);
                           this.бежать(who, нацелился, null);
                        }
                     } else {
                        net.minecraft.world.entity.Mob рядом = who.ранен() ? враги.ближний(who, 16.0) : null;
                        if (рядом != null) {
                           враги.заметил(рядом);
                           this.бежать(who, рядом, Lines.БОЙ_РАНЕН);
                        } else {
                           net.minecraft.world.entity.Mob новый = враги.новый(who);
                           if (новый != null) {
                              this.заметить(who, новый);
                           } else {
                              net.minecraft.world.entity.Mob услышан = враги.услышан(who);
                              if (услышан != null) {
                                 this.оглянуться(who, услышан);
                              } else {
                                 net.minecraft.world.entity.Mob от = пятиться(who);
                                 if (от != null) {
                                    this.пятиться(who, от);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.шаг != Foe.Шаг.НЕТ && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         this.шлоВ = мир.getGameTime();
         if (!this.грохнуло(who, мир)) {
            this.тиков++;
            if (ПРЯЧЕТСЯ.contains(this.шаг)) {
               who.eyes().бой(16);
            }

            if (!this.щитОтКрипера(who)) {
               if (СЛЫШИТ_НА_БЕГУ.contains(this.шаг)) {
                  net.minecraft.world.entity.Mob крипер = who.враги().шипит(who, 8.0);
                  if (крипер != null) {
                     who.крадётся(false);
                     this.отКрипера(who, крипер);
                     return;
                  }
               }

               who.бежитОтЗлого(this.бежит(who));
               this.оглядыватьсяНаБегу(who);
               who.закрыватьЗаСобой(this.шаг == Foe.Шаг.ДОМОЙ || this.шаг == Foe.Шаг.В_КОМНАТУ);
               switch (this.шаг) {
                  case ГЛЯДИТ:
                     this.глядит(who);
                     break;
                  case ОГЛЯДЫВАЕТСЯ:
                     this.оглядывается(who);
                     break;
                  case ПЯТИТСЯ:
                     this.пятится(who);
                     break;
                  case К_ТЕБЕ:
                  case ЗА_СПИНОЙ:
                     this.уТебя(who);
                     break;
                  case ДОМОЙ:
                     this.бежитДомой(who);
                     break;
                  case ДОМА:
                     this.дома(who);
                     break;
                  case ДВЕРЬ:
                     this.кДвери(who);
                     break;
                  case В_КОМНАТУ:
                     this.вКомнате(who);
                     break;
                  case НОРА:
                     this.прячется(who, мир);
                     break;
                  case СТОЛБ:
                     this.строитСтолб(who, мир);
                     break;
                  case НА_СТОЛБЕ:
                     this.наСтолбе(who, мир);
                     break;
                  case СЛЕЗАЕТ:
                     this.слезает(who, мир);
                     break;
                  case КОРОБКА:
                     this.строитКоробку(who, мир);
                     break;
                  case В_КОРОБКЕ:
                  case В_НОРЕ:
                     this.вНоре(who, мир);
                     break;
                  case ВЫХОДИТ:
                     this.выходит(who, мир);
                     break;
                  case ПРОЧЬ:
                     this.убегает(who);
                     break;
                  case ОТ_КРИПЕРА:
                     this.отКрипера(who);
                     break;
                  case УКРЫТИЕ:
                     this.вУкрытии(who);
                     break;
                  case ВЫКАПЫВАЕТСЯ:
                     this.выкапывается(who, мир);
                     break;
                  case ВЫШЕЛ_К_ТЕБЕ:
                     this.вышелКТебе(who);
                     break;
                  case ПРОСИТ:
                     this.просит(who, мир);
                     break;
                  case ПРОВОЖАЮТ:
                     this.провожаешь(who, мир);
                     break;
                  case ОТ_ВЫЗЫВАТЕЛЯ:
                     this.отходитОтВызывателя(who);
               }
            }
         }
      }
   }

   @Override
   public void end(BoryaEntity who) {
      Task кто = who.tasks().вытесняет();
      who.опуститьЩит();
      who.закрыватьЗаСобой(false);
      who.бежитОтЗлого(false);
      who.неЗакрывать(this.дверь);
      who.вплавь(false);
      who.строить(false);
      who.строитьЕслиНет(false);
      this.через = null;
      if (who.hurtTime > 0 && who.getLastHurtByMob() instanceof net.minecraft.world.entity.Mob) {
         boolean бежит = this.шаг == Foe.Шаг.В_КОМНАТУ && this.ещёБежитВКомнату(who);
         if (бежит || this.шаг == Foe.Шаг.ДОМА || this.шаг == Foe.Шаг.ДВЕРЬ || this.шаг == Foe.Шаг.В_КОМНАТУ) {
            this.кКомнате = бежит ? new net.minecraft.core.BlockPos[]{this.дверь, this.уДвери} : null;
            this.ударенДома = this.дом;
            this.кКомнатеТиков = this.тиков;
            this.ударенДомаВ = who.level().getGameTime();
         }
      }

      if (this.идёт(who)) {
         who.stop();
      }

      this.вольно(who);
      if (who.ordered()) {
         who.проводить(BoryaEntity.Проводить.НЕТ);
      }

      if (!(кто instanceof Faint) && !who.нораОткрыть().isEmpty() && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         for (net.minecraft.core.BlockPos где : who.нораОткрыть()) {
            мир.destroyBlock(где, true, who);
            who.подобрать(где);
         }

         who.нораОткрыть(List.of());
      }

      if (this.лёжа) {
         this.лёжа = false;
         if (!(кто instanceof Faint) && !(кто instanceof Fallen)) {
            who.setPose(net.minecraft.world.entity.Pose.STANDING);
         }
      }

      this.сброс();
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.шаг == Foe.Шаг.НЕТ;
   }

   private void сброс() {
      this.наШаг(Foe.Шаг.НЕТ);
      this.моб = null;
      this.тиков = 0;
      this.trip = -1;
      this.куда = null;
      this.нора = null;
      this.сказал = false;
      this.доехал = -1;
      this.глядит = null;
      this.заКем = null;
      this.дом = Set.of();
      this.спокойноС = -1L;
      this.неДошёл = 0;
      this.закрыватьДвери = false;
      this.дверь = null;
      this.уДвери = null;
      this.закрывает = false;
      this.неВышло.clear();
      this.заливкаВ = 0L;
      this.поиск = null;
      this.комнаты = null;
      this.комнатаПоиск = null;
      this.дырявый = false;
      this.ждётУ = null;
      this.проёмы = null;
      this.домаКуда = null;
      this.тыБыл = null;
      this.тыБежишьС = -1L;
      this.самДомой = false;
      this.комнатаВыбрана = false;
      this.сказатьЗарылся = false;
      this.прочьСдвиг = 0;
      this.загнан = false;
      this.нораСноваВ = -4611686018427387904L;
      this.толкнул = 0;
      this.толкнутьВ = -4611686018427387904L;
      this.пятитсяЗаТобой = false;
      this.изНорыЗабыть();
   }

   private void вольно(BoryaEntity who) {
      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.присесть(false);
      who.hurry(false);
      who.догоняет(false);
      who.eyes().отпустить();
   }

   private void кончить(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      this.вольно(who);
      this.наШаг(Foe.Шаг.НЕТ);
      this.зарылсяСказал = false;
      this.загнан = false;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private boolean послать(BoryaEntity who, net.minecraft.core.BlockPos цель) {
      this.куда = цель;
      this.послалВ = who.level().getGameTime();
      boolean вплавь = this.шаг == Foe.Шаг.ПРОВОЖАЮТ && !Tiredness.устал(who);
      who.вплавь(вплавь);
      if (вплавь) {
         who.вплавьДо(who.level().getGameTime() + 40L);
      }

      who.строить(false);
      who.строитьЕслиНет(this.шаг == Foe.Шаг.К_ТЕБЕ || this.шаг == Foe.Шаг.ЗА_СПИНОЙ);
      if (who.sendTo(цель)) {
         this.trip = who.trip();
         return true;
      } else {
         this.trip = -1;
         this.неДошёл++;
         return false;
      }
   }

   private boolean можноСлать(BoryaEntity who) {
      return who.level().getGameTime() - this.послалВ >= 20L;
   }

   private void заметить(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      who.враги().заметил(м);
      this.наШаг(Foe.Шаг.ГЛЯДИТ);
      this.моб = м;
      this.тиков = 0;
      this.доехал = -1;
      who.eyes().смотреть(м);
      who.враги().стеречь(м);
      вздрогнуть(who, м);
      this.сказал = false;
      this.сказатьЗаметил = true;
      McFriend.LOGGER
         .info("Боря: заметил злого — {} в {} бл", м.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", м.distanceTo(who)));
   }

   private void сказатьКакДоехал(BoryaEntity who) {
      if (this.сказатьЗаметил && this.моб != null && this.моб.isAlive() && (повёрнут(who, this.моб) || this.тиков >= 15)) {
         this.сказатьЗаметил = false;
         this.сказал = Постройки.заметил(who, this.моб, this)
            || (
               ПодЗемлёй.вТемноте(who, this.моб)
                  ? ПодЗемлёй.вТемнотеСказал(who, this.моб, this)
                  : Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, this, заметилМетки(who, this.моб))
            );
         if (this.сказал) {
            who.подЗемлёй().сказалПро(this.моб);
         }
      }
   }

   public static boolean смотритНаЗлого(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && (дело.шаг == Foe.Шаг.ГЛЯДИТ || дело.шаг == Foe.Шаг.ОГЛЯДЫВАЕТСЯ);
   }

   private void глядит(BoryaEntity who) {
      this.рывком(who);
      this.сказатьКакДоехал(who);
      if (!this.досмотрел(who) || !this.бежатьЕсли(who)) {
         if (this.моб != null && this.моб.isAlive()) {
            Gaze.глазами(who, this.моб);
            if (this.тиков == 12 && !this.сказал) {
               if (who.eyes().выходкаСейчас() == 15) {
                  who.eyes().продлить(15, 1.0F);
               } else {
                  who.eyes().выходка(15, 1.0F);
               }
            }

            if (this.тиков >= 30) {
               net.minecraft.world.entity.Mob от = пятиться(who);
               if (от != null) {
                  this.пятиться(who, от);
               } else {
                  this.кончить(who);
               }
            }
         } else {
            this.кончить(who);
         }
      }
   }

   private void оглянуться(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      who.враги().оглянулся(м);
      this.наШаг(Foe.Шаг.ОГЛЯДЫВАЕТСЯ);
      this.моб = м;
      this.тиков = 0;
      this.доехал = -1;
      boolean близко = м.distanceTo(who) <= 8.0;
      who.eyes().смотреть(м.getEyePosition(), false);
      if (близко) {
         вздрогнуть(who, м);
         this.рывком(who);
      }

      McFriend.LOGGER.info("Боря: услышал злого — {}, оборачиваюсь{}", м.getType().getDescription().getString(), близко ? " рывком" : "");
   }

   private void рывком(BoryaEntity who) {
      net.minecraft.world.entity.Mob м = this.моб;
      if (м != null && м.isAlive() && м.distanceTo(who) <= 8.0 && !повёрнут(who, м)) {
         who.eyes().вздрогнуть(м.getEyePosition(), 2);
      }
   }

   private void оглядывается(BoryaEntity who) {
      this.рывком(who);
      if (!this.досмотрел(who) || !this.бежатьЕсли(who)) {
         Enemies враги = who.враги();
         net.minecraft.world.entity.Mob новый = враги.новый(who);
         if (новый != null) {
            this.заметить(who, новый);
         } else {
            if (this.тиков >= 30 || this.моб == null || !this.моб.isAlive()) {
               net.minecraft.world.entity.Mob от = пятиться(who);
               if (от != null) {
                  this.пятиться(who, от);
               } else {
                  this.кончить(who);
               }
            }
         }
      }
   }

   static net.minecraft.world.phys.Vec3 заметилНаБегу(BoryaEntity who, Object чья) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob новый = враги.новый(who);
      if (новый == null) {
         net.minecraft.world.entity.Mob услышан = враги.услышан(who);
         if (услышан == null) {
            return null;
         } else {
            враги.оглянулся(услышан);
            if (услышан.distanceTo(who) <= 8.0) {
               вздрогнуть(who, услышан);
            }

            McFriend.LOGGER.info("Боря: услышал злого на бегу — {}", услышан.getType().getDescription().getString());
            return услышан.getEyePosition();
         }
      } else {
         враги.заметил(новый);
         вздрогнуть(who, новый);
         boolean сказал = Постройки.заметил(who, новый, чья)
            || (
               ПодЗемлёй.вТемноте(who, новый)
                  ? ПодЗемлёй.вТемнотеСказал(who, новый, чья)
                  : Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, чья, заметилМетки(who, новый))
            );
         if (сказал) {
            who.подЗемлёй().сказалПро(новый);
         }

         McFriend.LOGGER
            .info(
               "Боря: заметил злого на бегу — {} в {} бл{}",
               new Object[]{
                  новый.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", новый.distanceTo(who)), сказал ? ", сказал" : ""
               }
            );
         return новый.getEyePosition();
      }
   }

   private static net.minecraft.world.entity.Mob пятиться(BoryaEntity who) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob м = рядомСТобой(who) ? null : враги.подходит(who, 20.0);
      if (м == null) {
         м = враги.ближний(who, 10.0);
         if (м != null && Threat.наКого(м) == who) {
            м = null;
         }
      }

      return м != null && !враги.сторонился(м) && !неПятится(who, м) && !ЗлойВШахте.заСтеной(who, м) ? м : null;
   }

   private static boolean неПятится(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      return Threat.наКого(м) == null && !Enemies.невраждебенСейчас(м) && "уверенный".equals(Уверенность.тонДоДраки(who, м));
   }

   private void пятиться(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      this.наШаг(Foe.Шаг.ПЯТИТСЯ);
      this.моб = м;
      this.тиков = 0;
      if (this.идёт(who)) {
         who.stop();
      }

      who.крадётся(true);
      who.eyes().смотреть(м);
   }

   private void пятится(BoryaEntity who) {
      if (!this.бежатьЕсли(who)) {
         Enemies враги = who.враги();
         net.minecraft.world.entity.Mob м = this.моб;
         boolean ты = рядомСТобой(who);
         boolean хватит = м == null || !м.isAlive() || м.distanceTo(who) > 10.0 && (ты || !враги.подходит(м) || !(м.distanceTo(who) <= 22.0));
         if (хватит || this.тиков > 200 || !Fear.шагНазад(who, м)) {
            who.крадётся(false);
            if (!хватит) {
               if (Threat.наКого(м) == who) {
                  McFriend.LOGGER.info("Боря: пятиться {} — бегу", this.тиков > 200 ? "долго" : "некуда");
                  враги.заметил(м);
                  this.бежать(who, м, null);
                  return;
               }

               враги.сторонится(м);
            } else if (ты && м != null && м.isAlive()) {
               враги.сторонится(м);
            }

            this.кончить(who);
         }
      }
   }

   private boolean досмотрел(BoryaEntity who) {
      return this.досмотрел(who, 0);
   }

   private boolean досмотрел(BoryaEntity who, int наперёд) {
      int тиков = this.тиков + наперёд;
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob нацелился = враги.нацелился(who);
      net.minecraft.world.entity.Mob близкий = враги.ближний(who, 8.0);
      boolean обернулсяКБлизкому = this.моб != null
         && this.моб.isAlive()
         && this.моб.distanceTo(who) <= 8.0
         && повёрнут(who, this.моб)
         && !Sights.видноЧасть(who, this.моб);
      if (тиков < 30
         && враги.шипит(who, 8.0) == null
         && (близкий == null || !повёрнут(who, близкий))
         && !обернулсяКБлизкому
         && (нацелился == null || !сразу(who, нацелился))) {
         if (this.доехал < 0 && this.моб != null && враги.видит(this.моб) && повёрнут(who, this.моб)) {
            this.доехал = тиков;
         }

         return this.доехал >= 0 && тиков - this.доехал >= 6;
      } else {
         return true;
      }
   }

   static boolean можноВДраку(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      if (сразу(who, м)) {
         return true;
      } else {
         return !(who.tasks().current() instanceof Foe дело)
            ? who.враги().замечен(м)
            : дело.шаг != Foe.Шаг.ГЛЯДИТ && дело.шаг != Foe.Шаг.ОГЛЯДЫВАЕТСЯ || дело.досмотрел(who, 1);
      }
   }

   public static boolean ударНеСбивает(BoryaEntity who) {
      return who.tasks().current() instanceof Fight драка && драка.доСмерти()
         ? true
         : who.tasks().current() instanceof Foe дело
            && (
               дело.загнан
                  || дело.шаг == Foe.Шаг.К_ТЕБЕ
                  || дело.идёт(who) && (дело.шаг == Foe.Шаг.ДОМОЙ || дело.шаг == Foe.Шаг.ПРОЧЬ || дело.шаг == Foe.Шаг.ОТ_КРИПЕРА)
            );
   }

   static boolean загнан(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && дело.загнан;
   }

   private boolean бежит(BoryaEntity who) {
      return (
            this.шаг == Foe.Шаг.К_ТЕБЕ
               || this.шаг == Foe.Шаг.ДОМОЙ
               || this.шаг == Foe.Шаг.НОРА
               || this.шаг == Foe.Шаг.ПРОЧЬ
               || this.шаг == Foe.Шаг.ОТ_КРИПЕРА
               || this.шаг == Foe.Шаг.В_КОМНАТУ
               || this.шаг == Foe.Шаг.ОТ_ВЫЗЫВАТЕЛЯ
         )
         && who.удираетСейчас()
         && this.идёт(who);
   }

   private void оглядыватьсяНаБегу(BoryaEntity who) {
      boolean бежит = this.бежит(who);
      net.minecraft.world.entity.Mob за = who.враги().нацелился(who);
      long сейчас = who.level().getGameTime();
      if (бежит && за != null) {
         if (this.оглянулсяВ >= 0L) {
            if (сейчас - this.оглянулсяВ >= 10L) {
               this.оглянулсяВ = -1L;
               this.оглянутьсяВ = сейчас + 50L;
               who.eyes().отпустить();
            }
         } else {
            if (сейчас >= this.оглянутьсяВ) {
               this.оглянулсяВ = сейчас;
               who.eyes().глянуть(за.getEyePosition());
            }
         }
      } else {
         if (this.оглянулсяВ >= 0L) {
            who.eyes().отпустить();
         }

         this.оглянулсяВ = -1L;
         this.оглянутьсяВ = сейчас + 50L;
      }
   }

   private void наШаг(Foe.Шаг шаг) {
      this.шаг = шаг;
      this.откудаШаг = Откуда.где();
   }

   @Override
   public String откуда() {
      return this.откудаШаг;
   }

   static boolean повёрнут(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      net.minecraft.world.phys.Vec3 глаза = м.getEyePosition();
      float[] углы = Aim.pupil(
         who.getX(),
         who.getY() + 1.501,
         who.getZ(),
         глаза.x,
         глаза.y,
         глаза.z,
         who.getYHeadRot(),
         who.getXRot(),
         1.0F
      );
      return Math.max(Math.abs(углы[0]), Math.abs(углы[1])) <= who.eyes().ходЗрачков();
   }

   private static void вздрогнуть(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      who.eyes().выходка(м.distanceTo(who) < 8.0 ? 5 : 15, 1.0F);
   }

   private static boolean сразу(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      return м.distanceTo(who) <= 3.0 || who.hurtTime > 0;
   }

   private boolean бежатьЕсли(BoryaEntity who) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob крипер = враги.шипит(who, 8.0);
      if (крипер != null) {
         who.крадётся(false);
         this.отКрипера(who, крипер);
         return true;
      } else {
         net.minecraft.world.entity.Mob вызыватель = вызыватель(who);
         if (вызыватель != null) {
            who.крадётся(false);
            враги.заметил(вызыватель);
            this.отВызывателя(who, вызыватель);
            return true;
         } else {
            net.minecraft.world.entity.Mob нацелился = бежатьОт(who);
            if (нацелился != null) {
               who.крадётся(false);
               враги.заметил(нацелился);
               this.бежать(who, нацелился, null);
               return true;
            } else {
               net.minecraft.world.entity.Mob рядом = who.ранен() ? враги.ближний(who, 16.0) : null;
               if (рядом != null) {
                  who.крадётся(false);
                  враги.заметил(рядом);
                  this.бежать(who, рядом, Lines.БОЙ_РАНЕН);
                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   private void бежать(BoryaEntity who, net.minecraft.world.entity.Mob м, net.minecraft.resources.Identifier первая) {
      this.моб = м;
      this.спокойноС = -1L;
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)who.level();
      boolean домМожно = мир.getGameTime() >= this.домНеДоверяетДо;
      boolean говорить = true;
      if (ЗлойВШахте.заложить(who, мир, м)) {
         this.кончить(who);
      } else {
         if (первая == null && who.враги().стрелок(who) != null) {
            первая = Lines.БОЙ_СТРЕЛЯЕТ;
         }

         if (первая != null && Remark.сказать(who, первая, this, Enemies.про(м))) {
            говорить = false;
         }

         Set<net.minecraft.core.BlockPos> места = домМожно ? домРядом(who, мир) : Set.of();
         if (места.contains(who.blockPosition())) {
            McFriend.LOGGER
               .info(who.враги().вДоме(who, места) == null ? "Боря: злой нацелился — я дома, сижу дома" : "Боря: злой нацелился — я дома, и он в доме");
            this.дом = места;
            this.закрыватьДвери = true;
            this.вДоме(who);
         } else {
            if (битУТебя(who)) {
               McFriend.LOGGER.info("Боря: у тебя бьют, а я ранен — бегу без тебя");
               this.кТебеНельзяДо = мир.getGameTime() + 600L;
            }

            net.minecraft.world.entity.player.Player ты = мир.getGameTime() >= this.кТебеНельзяДо && !who.вПутиДомой() ? игрок(who, 32.0) : null;
            if (ты != null) {
               McFriend.LOGGER.info("Боря: злой нацелился — бегу к тебе");
               this.наШаг(Foe.Шаг.К_ТЕБЕ);
               this.тиков = 0;
               this.куда = null;
               if (говорить && (м.getType() != net.minecraft.world.entity.EntityTypes.WARDEN || !Постройки.заметил(who, м, this))) {
                  Remark.сказать(who, Lines.БОЙ_К_ТЕБЕ, this, Enemies.про(м));
               }

               who.безЛопаты(true);
               who.удирает(true);
               who.eyes().отпустить();
               this.через = null;
               this.безОбхода = false;
               this.кТебе(who, ты, true);
            } else {
               net.minecraft.core.BlockPos место = Burrow.серединаДома(места);
               net.minecraft.core.BlockPos вСвойХод = ЗлойВШахте.кудаБежать(who, мир, м);
               if (вСвойХод != null && место != null && ЗлойВШахте.домойОтВхода(who, мир, м, вСвойХод)) {
                  говорить = false;
               } else if (вСвойХод != null) {
                  место = вСвойХод;
                  места = Set.of();
                  говорить = false;
               } else if (ЗлойВШахте.свои(who)) {
                  место = null;
                  места = Set.of();
               }

               if (место != null) {
                  McFriend.LOGGER.info("Боря: злой нацелился — бегу домой, {}", место.toShortString());
                  this.наШаг(Foe.Шаг.ДОМОЙ);
                  this.тиков = 0;
                  this.комнатаВыбрана = false;
                  if (говорить) {
                     Remark.сказать(who, Lines.БОЙ_ДОМОЙ, this, Enemies.про(м));
                  }

                  who.безЛопаты(true);
                  who.удирает(true);
                  who.eyes().отпустить();
                  this.дом = места;
                  if (this.послать(who, место)) {
                     return;
                  }

                  McFriend.LOGGER.info("Боря: домой не добежать — дальше");
                  this.домНеДоверяетДо = мир.getGameTime() + 1200L;
               }

               if (домРядом(who, мир).contains(who.blockPosition()) || !this.вКоробку(who, мир, м, говорить)) {
                  this.сказатьЗарылся = this.вНору(who, мир, говорить);
               }
            }
         }
      }
   }

   private static net.minecraft.core.BlockPos обход(BoryaEntity who, net.minecraft.world.entity.player.Player ты, net.minecraft.core.BlockPos цель) {
      List<net.minecraft.world.entity.Mob> рядом = new ArrayList<>();

      for (net.minecraft.world.entity.Mob м : who.враги().злые()) {
         if (м.isAlive() && who.враги().знает(м) && м.distanceTo(ты) <= 16.0) {
            рядом.add(м);
         }
      }

      net.minecraft.world.phys.Vec3 от = who.position();
      net.minecraft.world.phys.Vec3 до = net.minecraft.world.phys.Vec3.atBottomCenterOf(цель);
      double прямо = дальОтЗлых(от, до, рядом);
      if (!рядом.isEmpty() && !(прямо >= 2.0)) {
         double сx = 0.0;
         double сz = 0.0;

         for (net.minecraft.world.entity.Mob мx : рядом) {
            сx += мx.getX();
            сz += мx.getZ();
         }

         double dx = ты.getX() - сx / рядом.size();
         double dz = ты.getZ() - сz / рядом.size();
         double длина = Math.hypot(dx, dz);
         if (длина < 0.001) {
            return null;
         } else {
            dx /= длина;
            dz /= длина;
            net.minecraft.world.phys.Vec3 лево = new net.minecraft.world.phys.Vec3(ты.getX() - dz * 3.0, ты.getY(), ты.getZ() + dx * 3.0);
            net.minecraft.world.phys.Vec3 право = new net.minecraft.world.phys.Vec3(ты.getX() + dz * 3.0, ты.getY(), ты.getZ() - dx * 3.0);
            double л = Math.min(дальОтЗлых(от, лево, рядом), дальОтЗлых(лево, до, рядом));
            double п = Math.min(дальОтЗлых(от, право, рядом), дальОтЗлых(право, до, рядом));
            return Math.max(л, п) <= прямо ? null : net.minecraft.core.BlockPos.containing(л >= п ? лево : право);
         }
      } else {
         return null;
      }
   }

   private static double дальОтЗлых(net.minecraft.world.phys.Vec3 а, net.minecraft.world.phys.Vec3 б, List<net.minecraft.world.entity.Mob> злые) {
      double мин = Double.MAX_VALUE;

      for (net.minecraft.world.entity.Mob м : злые) {
         double вx = б.x - а.x;
         double вz = б.z - а.z;
         double дл = вx * вx + вz * вz;
         double k = дл < 1.0E-6
            ? 0.0
            : net.minecraft.util.Mth.clamp(((м.getX() - а.x) * вx + (м.getZ() - а.z) * вz) / дл, 0.0, 1.0);
         мин = Math.min(мин, Math.hypot(м.getX() - (а.x + вx * k), м.getZ() - (а.z + вz * k)));
      }

      return мин;
   }

   private static boolean сзади(BoryaEntity who, net.minecraft.world.entity.Entity от, net.minecraft.core.BlockPos где) {
      double назадX = who.getX() - от.getX();
      double назадZ = who.getZ() - от.getZ();
      double кX = где.getX() + 0.5 - who.getX();
      double кZ = где.getZ() + 0.5 - who.getZ();
      double длины = Math.hypot(назадX, назадZ) * Math.hypot(кX, кZ);
      return длины > 0.001 && (назадX * кX + назадZ * кZ) / длины >= -0.1;
   }

   private static boolean злойСзади(BoryaEntity who, net.minecraft.world.entity.Entity от) {
      double кX = who.getX() - от.getX();
      double кZ = who.getZ() - от.getZ();

      for (net.minecraft.world.entity.Mob м : who.level()
         .getEntitiesOfClass(net.minecraft.world.entity.Mob.class, who.getBoundingBox().inflate(3.0), к -> к != от && к.isAlive() && Enemies.злой(к))) {
         if ((м.getX() - who.getX()) * кX + (м.getZ() - who.getZ()) * кZ > 0.0) {
            return true;
         }
      }

      return false;
   }

   private static net.minecraft.core.BlockPos заСпиной(BoryaEntity who, net.minecraft.world.entity.player.Player ты, net.minecraft.world.entity.Mob м) {
      net.minecraft.world.phys.Vec3 от = м != null && м.isAlive() ? м.position() : who.position();
      double dx = ты.getX() - от.x;
      double dz = ты.getZ() - от.z;
      double длина = Math.hypot(dx, dz);
      if (длина < 0.01) {
         dx = ты.getX() - who.getX();
         dz = ты.getZ() - who.getZ();
         длина = Math.hypot(dx, dz);
      }

      if (длина < 0.01) {
         return null;
      } else {
         int x = net.minecraft.util.Mth.floor(ты.getX() + dx / длина * 2.0);
         int z = net.minecraft.util.Mth.floor(ты.getZ() + dz / длина * 2.0);
         return Spots.ground(who.level(), x, z, ты.getBlockY(), 1, 1, who.getBbHeight());
      }
   }

   private void кТебе(BoryaEntity who, net.minecraft.world.entity.player.Player ты, boolean сразу) {
      net.minecraft.core.BlockPos цель = this.тыУбегаешь(who) ? рядомСТобой(who, ты, 2.0) : заСпиной(who, ты, this.страшный(who, ты));
      if (цель == null) {
         цель = ты.blockPosition();
      }

      if (this.через != null && who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(this.через)) <= 1.6) {
         this.через = null;
         сразу = true;
      }

      if (this.через == null && !this.безОбхода && (сразу || this.можноСлать(who))) {
         net.minecraft.core.BlockPos через = обход(who, ты, цель);
         if (через != null && this.послать(who, через)) {
            this.через = через;
            return;
         }
      }

      if (this.через == null) {
         boolean встал = !this.идёт(who) && who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(цель)) > 1.6;
         if (сразу || this.можноСлать(who)) {
            if (сразу || this.куда == null || цель.distSqr(this.куда) > 2.25 || встал) {
               if (встал && !сразу) {
                  this.неДошёл++;
               }

               this.послать(who, цель);
            }
         }
      }
   }

   private net.minecraft.world.entity.Mob страшный(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob м = враги.стрелок(who);
      if (м == null) {
         м = враги.нацелился(who);
      }

      if (м == null && ты != null) {
         м = враги.наТебя(ты);
      }

      if (м == null) {
         м = враги.ближний(who, 16.0);
      }

      return м != null ? м : (this.моб != null && this.моб.isAlive() ? this.моб : null);
   }

   private static int спокойно(BoryaEntity who) {
      return who.враги().убилиПоследнего() ? 20 : 40;
   }

   private static boolean опасно(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      Enemies враги = who.враги();
      return враги.злыеУ(ты) || who.ранен() && враги.ближний(who, 16.0) != null;
   }

   private static boolean битУТебя(BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = игрок(who, 32.0);
      return ты != null && who.ранен() && who.getLastHurtByMob() instanceof net.minecraft.world.entity.Mob && who.tickCount - who.getLastHurtByMobTimestamp() <= 40 && ты.distanceTo(who) <= 4.0;
   }

   private boolean стрелаНаБегу(BoryaEntity who) {
      net.minecraft.world.damagesource.DamageSource чем = who.getLastDamageSource();
      if (чем != null && who.hurtTime > 0 && чем.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         net.minecraft.world.entity.player.Player ты = игрок(who, 64.0);
         if (ты != null && ты.distanceTo(who) <= 8.0) {
            return false;
         } else {
            net.minecraft.world.entity.Mob от = чем.getEntity() instanceof net.minecraft.world.entity.Mob стрелок ? стрелок : this.страшный(who, null);
            String доТебя = ты == null ? "—" : String.format(Locale.ROOT, "%.1f", ты.distanceTo(who));
            if (!this.вКоробку(who, мир, от, true) && !this.зарыться(who, мир, true)) {
               return false;
            } else {
               McFriend.LOGGER.info("Боря: стрела на бегу к тебе, до тебя {} бл — дальше не бегу, прячусь на месте", доТебя);
               this.кТебеНельзяДо = мир.getGameTime() + 600L;
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void уТебя(BoryaEntity who) {
      if (this.шаг != Foe.Шаг.К_ТЕБЕ || !this.стрелаНаБегу(who)) {
         if (битУТебя(who) && who.level().getGameTime() >= this.кТебеНельзяДо) {
            net.minecraft.world.entity.Mob от = this.страшный(who, null);
            if (от != null) {
               this.бежать(who, от, null);
               return;
            }
         }

         net.minecraft.world.entity.player.Player ты = игрок(who, 64.0);
         if (ты == null) {
            net.minecraft.world.entity.Mob м = this.страшный(who, null);
            if (м == null) {
               this.спасся(who);
            } else {
               this.бежать(who, м, null);
            }
         } else {
            long сейчас = who.level().getGameTime();
            if (опасно(who, ты)) {
               this.спокойноС = -1L;
            } else if (this.спокойноС < 0L) {
               this.спокойноС = сейчас;
            }

            if (this.спокойноС >= 0L && сейчас - this.спокойноС >= спокойно(who)) {
               this.спасся(who);
            } else {
               net.minecraft.world.entity.Mob страшный = this.страшный(who, ты);
               this.замеритьТебя(who, ты, страшный);
               if (this.тыУбегаешь(who) && ты.distanceTo(who) > 24.0) {
                  McFriend.LOGGER.info("Боря: ты убежал — не догнать, бегу без тебя");
                  this.кТебеНельзяДо = сейчас + 600L;
                  net.minecraft.world.entity.Mob м = this.страшный(who, null);
                  if (м != null) {
                     this.бежать(who, м, null);
                  } else {
                     this.спасся(who);
                  }
               } else {
                  if (this.шаг != Foe.Шаг.ЗА_СПИНОЙ && this.тиков % 10 == 0) {
                     this.кТебе(who, ты, false);
                  }

                  double доМеста = this.куда == null ? 0.0 : who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(this.куда));
                  if (this.через == null || this.неДошёл < 3 && (this.идёт(who) || !(доМеста > 1.6) || this.тиков <= 20)) {
                     if (this.шаг == Foe.Шаг.К_ТЕБЕ
                        && !this.идёт(who)
                        && доМеста > 1.6
                        && this.тиков > 20
                        && !добежал(who, ты)
                        && (who.hurtTime > 0 || who.враги().нацелился(who) != null && who.враги().нацелился(who).distanceTo(who) < 8.0)) {
                        this.неДошёл = 3;
                     }

                     if (this.неДошёл >= 3) {
                        if (добежал(who, ты)) {
                           McFriend.LOGGER
                              .info("Боря: на место не встать, но я рядом с тобой, в {} бл — за спину", String.format(Locale.ROOT, "%.1f", ты.distanceTo(who)));
                           this.неДошёл = 0;
                           this.через = null;
                           this.куда = who.blockPosition();
                           this.наШаг(Foe.Шаг.ЗА_СПИНОЙ);
                           this.тиков = 0;
                           this.заКем = ты;
                           if (this.идёт(who)) {
                              who.stop();
                           }

                           who.удирает(false);
                           this.отдатьМобов(who, ты);
                        } else {
                           McFriend.LOGGER.info("Боря: к тебе не пройти — бегу без тебя");
                           this.кТебеНельзяДо = сейчас + 600L;
                           this.неДошёл = 0;
                           net.minecraft.world.entity.Mob м = this.страшный(who, null);
                           if (м != null) {
                              this.бежать(who, м, null);
                           } else {
                              this.спасся(who);
                           }
                        }
                     } else {
                        if (доМеста <= 1.6) {
                           this.неДошёл = 0;
                        }

                        if (this.шаг == Foe.Шаг.К_ТЕБЕ
                           && this.через == null
                           && !this.тыУбегаешь(who)
                           && (доМеста <= 1.6 || !this.идёт(who) && this.тиков > 20 && добежал(who, ты))) {
                           this.наШаг(Foe.Шаг.ЗА_СПИНОЙ);
                           this.тиков = 0;
                           this.заКем = ты;
                           if (this.идёт(who)) {
                              who.stop();
                           }

                           who.удирает(false);
                           this.отдатьМобов(who, ты);
                        }

                        if (this.шаг == Foe.Шаг.ЗА_СПИНОЙ) {
                           this.заКем = ты;
                           if (this.тиков % 10 == 0) {
                              this.отдатьМобов(who, ты);
                           }

                           net.minecraft.core.BlockPos место = страшный != null ? заСпиной(who, ты, страшный) : null;
                           double доНего = место == null ? доМеста : who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(место));
                           boolean уехало = доНего > 3.0;
                           boolean местоСзади = место != null && доНего > (this.пятитсяЗаТобой ? 0.5 : 1.0) && сзади(who, страшный, место);
                           boolean надоНазад = страшный != null && (ты.distanceTo(who) < (this.пятитсяЗаТобой ? 1.3 : 1.0) || местоСзади);
                           if (надоНазад && !уехало && место != null && !this.тыУбегаешь(who) && !злойСзади(who, страшный) && Fear.лицомК(who, страшный, место)
                              )
                            {
                              this.пятитсяЗаТобой = true;
                              this.куда = who.blockPosition();
                              who.присесть(false);
                           } else {
                              this.пятитсяЗаТобой = false;
                              if ((!уехало && !надоНазад || !this.можноСлать(who)) && !this.тыУбегаешь(who)) {
                                 this.глядетьНа(who, страшный);
                                 who.присесть(!this.идёт(who) && доМеста <= 1.6);
                                 if (страшный != null && this.тиков >= 100) {
                                    Set<String> метки = new HashSet<>(Enemies.про(страшный));
                                    if (who.враги().нацелился(who) != null) {
                                       метки.add("на меня");
                                    }

                                    Remark.сказать(who, Lines.БОЙ_ЗА_СПИНОЙ, this, метки);
                                 }
                              } else {
                                 this.наШаг(Foe.Шаг.К_ТЕБЕ);
                                 this.тиков = 0;
                                 who.присесть(false);
                                 who.удирает(true);
                                 this.глядетьНа(who, null);
                                 this.кТебе(who, ты, true);
                              }
                           }
                        }
                     }
                  } else {
                     McFriend.LOGGER.info("Боря: обход не вышел, {} — прямо к тебе", this.через.toShortString());
                     this.через = null;
                     this.безОбхода = true;
                     this.неДошёл = 0;
                     this.кТебе(who, ты, true);
                  }
               }
            }
         }
      }
   }

   private void замеритьТебя(BoryaEntity who, net.minecraft.world.entity.player.Player ты, net.minecraft.world.entity.Mob злой) {
      long сейчас = who.level().getGameTime();
      if (this.тыБыл == null || сейчас - this.тыБылВ >= 10L) {
         boolean прочь = false;
         if (this.тыБыл != null && злой != null && сейчас - this.тыБылВ <= 15L) {
            double шx = ты.getX() - this.тыБыл.x;
            double шz = ты.getZ() - this.тыБыл.z;
            double шаг = Math.hypot(шx, шz);
            double отx = ты.getX() - злой.getX();
            double отz = ты.getZ() - злой.getZ();
            double от = Math.hypot(отx, отz);
            прочь = шаг >= 2.4 && от > 0.01 && (шx * отx + шz * отz) / (шаг * от) >= 0.7;
         }

         if (!прочь) {
            this.тыБежишьС = -1L;
         } else if (this.тыБежишьС < 0L) {
            this.тыБежишьС = this.тыБылВ;
         }

         this.тыБыл = ты.position();
         this.тыБылВ = сейчас;
      }
   }

   private static boolean добежал(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      return ты.distanceTo(who) <= 6.0 && who.hasLineOfSight(ты);
   }

   private boolean тыУбегаешь(BoryaEntity who) {
      return this.тыБежишьС >= 0L && who.level().getGameTime() - this.тыБежишьС >= 20L;
   }

   private void отдатьМобов(BoryaEntity who, net.minecraft.world.entity.player.Player ты) {
      if (ты.canBeSeenAsEnemy()) {
         int сколько = 0;

         for (net.minecraft.world.entity.Mob м : who.враги().злые()) {
            if (м.isAlive() && м.getTarget() == who) {
               м.setTarget(ты);
               сколько++;
            }
         }

         if (сколько > 0) {
            McFriend.LOGGER.info("Боря: добежал за спину — мобы на тебя ({})", сколько);
         }
      }
   }

   private void глядетьНа(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      if (м != null && who.враги().видит(м)) {
         Gaze.глазами(who, м);
         this.глядит = м;
      } else if (this.глядит != null) {
         Gaze.отпустить(who, this.глядит);
         this.глядит = null;
      }
   }

   private void бежитДомой(BoryaEntity who) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)who.level();
      if (ЗлойВШахте.наБегу(who, мир, this.моб)) {
         this.кончить(who);
      } else {
         if (!this.комнатаВыбрана && this.дом.contains(who.blockPosition()) && !who.закроетЗаСобой()) {
            this.комнатаВыбрана = true;
            Set<net.minecraft.core.BlockPos> комната = this.комнатаГде(who.blockPosition());
            if (this.куда != null && !комната.contains(this.куда)) {
               net.minecraft.core.BlockPos сюда = Burrow.серединаДома(комната);
               McFriend.LOGGER.info("Боря: вошёл, дверь за собой закрыл — вглубь не иду, встану в {}", сюда.toShortString());
               this.послать(who, сюда);
            }
         }

         if (!this.дом.contains(who.blockPosition())
            || this.идёт(who) && this.куда != null && (!(who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(this.куда)) <= 1.0) || who.закроетЗаСобой())) {
            if (!this.самДомой || this.идёт(who) && this.тиков <= 600) {
               if (!this.идёт(who) || this.тиков > 600) {
                  McFriend.LOGGER.info("Боря: до дома не добежал — дальше");
                  ЗлойВШахте.неДобежал(who, this.куда);
                  this.домНеДоверяетДо = мир.getGameTime() + 1200L;
                  this.бежать(who, this.страшный(who, игрок(who, 32.0)), null);
               }
            } else {
               McFriend.LOGGER.info("Боря: сам до дома не дошёл — дальше как было");
               this.кончить(who);
            }
         } else if (this.самДомой) {
            McFriend.LOGGER.info("Боря: сам добежал домой");
            this.кончить(who);
         } else {
            this.закрыватьДвери = true;
            this.вДоме(who);
         }
      }
   }

   private Set<net.minecraft.core.BlockPos> комнатаГде(net.minecraft.core.BlockPos я) {
      Set<net.minecraft.core.BlockPos> комната = new HashSet<>();
      ArrayDeque<net.minecraft.core.BlockPos> очередь = new ArrayDeque<>();
      комната.add(я);
      очередь.add(я);

      while (!очередь.isEmpty()) {
         net.minecraft.core.BlockPos к = очередь.poll();

         for (net.minecraft.core.Direction ход : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            for (int dy = -1; dy <= 1; dy++) {
               net.minecraft.core.BlockPos рядом = к.relative(ход).above(dy);
               if (this.дом.contains(рядом) && комната.add(рядом)) {
                  очередь.add(рядом);
               }
            }
         }
      }

      return комната;
   }

   private void вДоме(BoryaEntity who) {
      this.наШаг(Foe.Шаг.ДОМА);
      this.тиков = 0;
      if (this.идёт(who)) {
         who.stop();
      }

      who.удирает(false);
      who.безЛопаты(false);
      this.стонБыл = who.враги().стонВ();
      this.проёмы = null;
      this.домаКуда = null;
   }

   private void дома(BoryaEntity who) {
      if (!this.опасноДома(who) && !this.закрытьЕсли(who)) {
         Enemies враги = who.враги();
         net.minecraft.world.entity.Mob ломится = враги.неспокойный(who, 32.0);
         this.глядетьНа(who, ломится);
         if (ломится == null) {
            this.оглядыватьсяДома(who);
         }

         if (враги.тихо() >= 200L) {
            this.спасся(who);
         }
      }
   }

   private void оглядыватьсяДома(BoryaEntity who) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)who.level();
      long сейчас = мир.getGameTime();
      Enemies враги = who.враги();
      net.minecraft.world.phys.Vec3 стон = враги.стонПосле(this.стонБыл);
      if (стон != null) {
         this.стонБыл = враги.стонВ();
         net.minecraft.world.phys.Vec3 куда = this.проёмК(who, мир, стон);
         if (куда != null) {
            who.eyes().оглянуться(куда, 25);
            this.домаКуда = куда;
            this.домаДо = сейчас + 25L + 50L;
            if (who.eyes().выходкаСейчас() == 15) {
               who.eyes().продлить(15, 1.0F);
            } else if (!who.eyes().выходкаИдёт()) {
               who.eyes().выходка(15, 1.0F);
            }

            McFriend.LOGGER
               .info(
                  "Боря: дома — стонут за стеной, гляжу на {} {}",
                  мир.getBlockState(net.minecraft.core.BlockPos.containing(куда)).getBlock() instanceof net.minecraft.world.level.block.DoorBlock ? "дверь" : "окно",
                  net.minecraft.core.BlockPos.containing(куда).toShortString()
               );
         }
      }

      if (this.домаКуда == null || сейчас >= this.домаДо) {
         this.домаКуда = this.кудаДома(who, мир);
         this.домаДо = сейчас + 50L + who.getRandom().nextInt(50);
      }

      if (this.домаКуда != null) {
         Gaze.глазами(who, this.домаКуда);
      }
   }

   private List<net.minecraft.core.BlockPos> проёмы(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.проёмы != null) {
         return this.проёмы;
      } else {
         Set<net.minecraft.core.BlockPos> нашли = new LinkedHashSet<>();
         net.minecraft.core.BlockPos я = who.blockPosition();

         for (net.minecraft.core.BlockPos клетка : this.дом) {
            if (!(клетка.distSqr(я) > 144.0)) {
               for (net.minecraft.core.Direction вбок : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                  for (int вверх = 0; вверх <= 2; вверх++) {
                     net.minecraft.core.BlockPos где = клетка.relative(вбок).above(вверх);
                     if (!this.дом.contains(где)) {
                        net.minecraft.world.level.block.state.BlockState блок = мир.getBlockState(где);
                        if (блок.getBlock() instanceof net.minecraft.world.level.block.DoorBlock) {
                           нашли.add(блок.getValue(net.minecraft.world.level.block.DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER ? где.immutable() : где.above());
                        } else if (блок.getBlock() instanceof net.minecraft.world.level.block.TransparentBlock || блок.getBlock() instanceof net.minecraft.world.level.block.IronBarsBlock) {
                           нашли.add(где.immutable());
                        }
                     }
                  }
               }
            }
         }

         this.проёмы = new ArrayList<>(нашли);
         return this.проёмы;
      }
   }

   private net.minecraft.world.phys.Vec3 проёмК(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.phys.Vec3 стон) {
      net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();
      double кx = стон.x - глаза.x;
      double кz = стон.z - глаза.z;
      double к = Math.hypot(кx, кz);
      net.minecraft.world.phys.Vec3 лучше = null;
      double ближе = Math.cos(Math.toRadians(70.0));
      if (к > 0.01) {
         for (net.minecraft.core.BlockPos где : this.проёмы(who, мир)) {
            net.minecraft.world.phys.Vec3 с = net.minecraft.world.phys.Vec3.atCenterOf(где);
            double дx = с.x - глаза.x;
            double дz = с.z - глаза.z;
            double д = Math.hypot(дx, дz);
            if (!(д < 0.5) && !(д > 12.0)) {
               double угол = (кx * дx + кz * дz) / (к * д);
               if (угол > ближе && Sights.видноВКлетке(who, где)) {
                  ближе = угол;
                  лучше = с;
               }
            }
         }
      }

      return лучше != null ? лучше : this.своюДверь(who, мир);
   }

   private net.minecraft.world.phys.Vec3 своюДверь(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.world.phys.Vec3 лучше = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.core.BlockPos где : this.проёмы(who, мир)) {
         if (мир.getBlockState(где).getBlock() instanceof net.minecraft.world.level.block.DoorBlock) {
            double д = who.getEyePosition().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(где));
            if (д < ближе && Sights.видноВКлетке(who, где)) {
               ближе = д;
               лучше = net.minecraft.world.phys.Vec3.atCenterOf(где);
            }
         }
      }

      return лучше;
   }

   private net.minecraft.world.phys.Vec3 кудаДома(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.util.RandomSource жребий = who.getRandom();
      if (жребий.nextInt(5) < 2) {
         net.minecraft.world.phys.Vec3 дверь = this.своюДверь(who, мир);
         if (дверь != null && (this.домаКуда == null || дверь.distanceToSqr(this.домаКуда) > 0.25)) {
            return дверь;
         }
      }

      List<net.minecraft.world.phys.Vec3> можно = new ArrayList<>();

      for (net.minecraft.core.BlockPos где : this.проёмы(who, мир)) {
         if (Sights.видноВКлетке(who, где)) {
            можно.add(net.minecraft.world.phys.Vec3.atCenterOf(где));
         }
      }

      for (Sights.Приметное п : Sights.приметное(мир, who, 6, 2, жребий)) {
         if ((п.вид() == Sights.Примета.ВЕЩЬ || п.вид() == Sights.Примета.СВЕТ) && this.уКомнаты(п.где()) && Sights.видноВКлетке(who, п.где())) {
            можно.add(net.minecraft.world.phys.Vec3.atCenterOf(п.где()));
         }
      }

      if (this.домаКуда != null) {
         net.minecraft.world.phys.Vec3 было = this.домаКуда;
         можно.removeIf(в -> в.distanceToSqr(было) < 0.25);
      }

      return можно.isEmpty() ? null : можно.get(жребий.nextInt(можно.size()));
   }

   private boolean уКомнаты(net.minecraft.core.BlockPos где) {
      if (this.дом.contains(где)) {
         return true;
      } else {
         for (net.minecraft.core.Direction к : net.minecraft.core.Direction.values()) {
            if (this.дом.contains(где.relative(к))) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean опасноДома(BoryaEntity who) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob вДоме = враги.вДоме(who, this.дом);
      net.minecraft.world.entity.Mob нацелился = враги.нацелился(who);
      boolean настиг = нацелился != null && нацелился.distanceTo(who) < 2.0 && нацелился.hasLineOfSight(who);
      if (вДоме == null && !настиг && this.всёЕщёДома(who)) {
         this.комнаты = null;
         return false;
      } else {
         net.minecraft.world.entity.Mob ворвался = вДоме != null ? вДоме : (настиг ? нацелился : null);
         if (ворвался != null && this.всёЕщёДома(who) && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
            if (this.комнаты == null) {
               this.комнаты = this.комнатыРядом(who, мир, ворвался);
               this.комнатаПоиск = new Foe.Поиск(who, Set.of());
               this.комнатаПоиск.учесть(ворвался);
            }

            net.minecraft.core.BlockPos[] где = this.комната(мир);
            if (где == ИЩЕТ) {
               return true;
            }

            this.комнаты = null;
            if (где != null) {
               this.вКомнату(who, где, ворвался);
               return true;
            }
         }

         this.комнаты = null;
         this.изДома(who, вДоме, нацелился, настиг);
         return true;
      }
   }

   private boolean всёЕщёДома(BoryaEntity who) {
      net.minecraft.core.BlockPos где = who.blockPosition();
      if (this.дом.contains(где)) {
         return true;
      } else {
         net.minecraft.world.level.block.state.BlockState s = who.level().getBlockState(где);
         if (!(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
            return false;
         } else {
            net.minecraft.core.Direction вдоль = (net.minecraft.core.Direction)s.getValue(net.minecraft.world.level.block.DoorBlock.FACING);
            return this.дом.contains(где.relative(вдоль)) || this.дом.contains(где.relative(вдоль.getOpposite()));
         }
      }
   }

   private void изДома(BoryaEntity who, net.minecraft.world.entity.Mob вДоме, net.minecraft.world.entity.Mob нацелился, boolean настиг) {
      McFriend.LOGGER.info("Боря: дома опасно ({}) — бегу дальше", вДоме != null ? "злой в доме" : (настиг ? "настиг" : "я не дома"));
      this.отДвери(who);
      this.домНеДоверяетДо = who.level().getGameTime() + 1200L;
      this.бежать(who, вДоме != null ? вДоме : (нацелился != null ? нацелился : this.моб), вДоме != null ? Lines.БОЙ_В_ДОМЕ : null);
   }

   private ArrayDeque<net.minecraft.core.BlockPos[]> комнатыРядом(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.Mob вДоме) {
      Foe.Поиск поиск = new Foe.Поиск(who, Set.of());
      поиск.учесть(вДоме);
      List<net.minecraft.world.entity.Mob> злые = поиск.злые;
      List<net.minecraft.core.BlockPos[]> все = new ArrayList<>();

      for (net.minecraft.core.BlockPos у : this.дом) {
         if (!(у.distSqr(who.blockPosition()) > 256.0)) {
            for (net.minecraft.core.Direction к : net.minecraft.core.Direction.Plane.HORIZONTAL) {
               net.minecraft.core.BlockPos дверь = у.relative(к);
               net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(дверь);
               if (Terrain.openableDoor(s)
                  && s.getValue(net.minecraft.world.level.block.DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER
                  && ((net.minecraft.core.Direction)s.getValue(net.minecraft.world.level.block.DoorBlock.FACING)).getAxis() == к.getAxis()
                  && !this.неВышло.contains(дверь)
                  && неМимо(who, у, злые)) {
                  все.add(new net.minecraft.core.BlockPos[]{дверь.immutable(), у});
               }
            }
         }
      }

      все.sort(Comparator.comparingDouble(кx -> who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(кx[1]))));
      return new ArrayDeque<>(все.subList(0, Math.min(6, все.size())));
   }

   private net.minecraft.core.BlockPos[] комната(net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.core.BlockPos[] к = this.комнаты.poll();
      if (к == null) {
         return null;
      } else {
         Foe.Поиск п = this.комнатаПоиск;
         Breach.Итог итог = Breach.найти(мир, к[1], this.дом, п.где, п.падение, Set.of(к[0]));
         if (итог.вид() == Breach.Вид.ЗАКРЫТО) {
            return к;
         } else {
            return this.комнаты.isEmpty() ? null : ИЩЕТ;
         }
      }
   }

   private boolean послеУдараДома(BoryaEntity who) {
      Set<net.minecraft.core.BlockPos> места = this.ударенДома;
      net.minecraft.core.BlockPos[] где = this.кКомнате;
      this.ударенДома = null;
      this.кКомнате = null;
      if (who.level().getGameTime() - this.ударенДомаВ > 40L) {
         return false;
      } else {
         net.minecraft.world.entity.Mob злой = who.враги().нацелился(who);
         if (злой == null && who.getLastHurtByMob() instanceof net.minecraft.world.entity.Mob м && м.isAlive()) {
            злой = м;
         }

         this.дом = места;
         if (this.всёЕщёДома(who) && злой != null) {
            net.minecraft.world.entity.Mob вДоме = who.враги().вДоме(who, места);
            boolean настиг = злой.distanceTo(who) < 2.0 && злой.hasLineOfSight(who);
            if (где != null || вДоме != null || настиг) {
               this.моб = злой;
               this.закрыватьДвери = true;
               who.враги().заметил(злой);
               if (где == null) {
                  this.вДоме(who);
                  return true;
               }

               this.вКомнату(who, где, злой);
               if (this.шаг == Foe.Шаг.В_КОМНАТУ) {
                  this.тиков = this.кКомнатеТиков;
               }

               return true;
            }
         }

         this.дом = Set.of();
         this.домНеДоверяетДо = who.level().getGameTime() + 1200L;
         return false;
      }
   }

   boolean укрылся() {
      return switch (this.шаг) {
         case НОРА, СТОЛБ, НА_СТОЛБЕ, СЛЕЗАЕТ, КОРОБКА, В_КОРОБКЕ, В_НОРЕ, ВЫХОДИТ, ВЫКАПЫВАЕТСЯ -> true;
         default -> false;
      };
   }

   private boolean ещёБежитВКомнату(BoryaEntity who) {
      net.minecraft.world.level.block.state.BlockState s = who.level().getBlockState(this.дверь);
      return s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock
         && ((Boolean)s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN) || who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(this.уДвери)) > 1.6);
   }

   private static boolean неМимо(BoryaEntity who, net.minecraft.core.BlockPos куда, List<net.minecraft.world.entity.Mob> злые) {
      net.minecraft.world.phys.Vec3 а = who.position();
      net.minecraft.world.phys.Vec3 б = net.minecraft.world.phys.Vec3.atBottomCenterOf(куда);

      for (net.minecraft.world.entity.Mob м : злые) {
         if (м.position().distanceTo(а) < 2.0) {
            if (б.subtract(а).normalize().dot(м.position().subtract(а).normalize()) > 0.5) {
               return false;
            }
         } else if (доОтрезка(м.position(), а, б) < 2.0) {
            return false;
         }
      }

      return true;
   }

   private static double доОтрезка(net.minecraft.world.phys.Vec3 т, net.minecraft.world.phys.Vec3 а, net.minecraft.world.phys.Vec3 б) {
      double dx = б.x - а.x;
      double dz = б.z - а.z;
      double длина = dx * dx + dz * dz;
      double доля = длина < 1.0E-6 ? 0.0 : net.minecraft.util.Mth.clamp(((т.x - а.x) * dx + (т.z - а.z) * dz) / длина, 0.0, 1.0);
      return Math.hypot(т.x - (а.x + dx * доля), т.z - (а.z + dz * доля));
   }

   private void вКомнату(BoryaEntity who, net.minecraft.core.BlockPos[] где, net.minecraft.world.entity.Mob вДоме) {
      McFriend.LOGGER.info("Боря: злой в доме — прячусь в другой комнате, за дверью {}", где[0].toShortString());
      who.неЗакрывать(this.дверь);
      this.дверь = где[0];
      this.уДвери = где[1];
      this.закрывает = false;
      this.наШаг(Foe.Шаг.В_КОМНАТУ);
      this.тиков = 0;
      who.безЛопаты(true);
      who.удирает(true);
      who.eyes().отпустить();
      Remark.сказать(who, Lines.БОЙ_В_ДОМЕ, this, Enemies.про(вДоме));
      if (who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(где[1])) <= 1.0) {
         if (this.идёт(who)) {
            who.stop();
         }

         this.trip = -1;
      } else if (!this.послать(who, где[1])) {
         this.изДома(who, вДоме, null, false);
      }
   }

   private void вКомнате(BoryaEntity who) {
      net.minecraft.world.level.block.state.BlockState s = who.level().getBlockState(this.дверь);
      net.minecraft.world.entity.Mob нацелился = who.враги().нацелился(who);
      boolean настиг = нацелился != null && нацелился.distanceTo(who) < 2.0 && нацелился.hasLineOfSight(who);
      boolean наМесте = who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(this.уДвери)) <= 1.6;
      boolean закрывают = who.закрываетДверь();
      if (s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock
         && this.тиков <= 200
         && (!настиг || (наМесте ? (Boolean)s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN) : неМимо(who, this.уДвери, List.of(нацелился))))
         && (!this.закрывает || закрывают || !(Boolean)s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN))
         && (this.идёт(who) || наМесте || закрывают)) {
         if (!закрывают) {
            if (!(Boolean)s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN)) {
               if (наМесте) {
                  McFriend.LOGGER.info("Боря: спрятался за дверью {}", this.дверь.toShortString());
                  this.неВышло.add(this.дверь);
                  this.отДвери(who);
                  this.вДоме(who);
               }
            } else if (наМесте && !this.закрывает) {
               if (this.идёт(who)) {
                  who.stop();
               }

               who.закрытьДверь(this.дверь, this.уДвери);
               this.закрывает = true;
            }
         }
      } else {
         this.изДома(who, who.враги().вДоме(who, this.дом), нацелился, настиг);
      }
   }

   private boolean закрытьЕсли(BoryaEntity who) {
      if (this.закрыватьДвери && !who.закрываетДверь() && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         if (this.поиск == null) {
            if (мир.getGameTime() < this.заливкаВ) {
               return false;
            }

            this.поиск = new Foe.Поиск(who, this.неВышло);
         }

         net.minecraft.core.BlockPos[] найдена = this.искать(who, мир);
         if (найдена == null) {
            return false;
         } else {
            this.дверь = найдена[0];
            this.уДвери = найдена[1];
            this.закрывает = false;
            this.наШаг(Foe.Шаг.ДВЕРЬ);
            this.тиков = 0;
            if (доДвери(who, найдена[0]) <= 1.6) {
               if (this.идёт(who)) {
                  who.stop();
               }

               this.trip = -1;
            } else if (!this.послать(who, найдена[1])) {
               McFriend.LOGGER.info("Боря: к двери не пройти — сижу дома как есть");
               this.неВышло.add(найдена[0]);
               this.отДвери(who);
               this.вДоме(who);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private net.minecraft.core.BlockPos[] искать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      Foe.Поиск п = this.поиск;
      long с = System.nanoTime();
      Breach.Итог итог = Breach.найти(мир, who.blockPosition(), this.дом, п.где, п.падение, п.мимо);
      п.нс = п.нс + (System.nanoTime() - с);
      п.клеток = п.клеток + итог.клеток();
      п.заливок++;
      if (итог.вид() == Breach.Вид.ДВЕРЬ) {
         п.двери.add(итог);
         п.мимо.add(итог.дверь());
         if (п.двери.size() < 4) {
            return null;
         }
      } else if (итог.вид() == Breach.Вид.ДЫРЯВЫЙ && п.двери.isEmpty() && !this.дырявый && this.дом.contains(who.blockPosition())) {
         this.дырявый = true;
         McFriend.LOGGER.info("Боря: дом дырявый — с улицы дойдут мимо дверей, двери не трогаю (заливка {} клеток)", п.клеток);
      }

      this.поиск = null;
      this.заливкаВ = мир.getGameTime() + 10L;
      return this.выбрать(who, мир, п);
   }

   private net.minecraft.core.BlockPos[] выбрать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, Foe.Поиск п) {
      Breach.Итог лучше = null;
      double ближе = Double.MAX_VALUE;

      for (Breach.Итог д : п.двери) {
         net.minecraft.world.phys.Vec3 середина = net.minecraft.world.phys.Vec3.atCenterOf(д.дверь());
         double мне = who.position().distanceTo(середина);
         if (!п.злые.stream().anyMatch(м -> м.position().distanceTo(середина) < мне)) {
            if (тыУ(мир, д.дверь())) {
               if (!д.дверь().equals(this.ждётУ)) {
                  this.ждётУ = д.дверь();
                  McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", д.дверь().toShortString());
               }
            } else {
               double даль = who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(д.изнутри()));
               if (даль < ближе) {
                  ближе = даль;
                  лучше = д;
               }
            }
         }
      }

      if (лучше == null) {
         return null;
      } else {
         this.ждётУ = null;
         McFriend.LOGGER
            .info(
               "Боря: с улицы дойдут через дверь {} — иду закрыть (дверей {}, заливок {} по тику, {} клеток, {} мс)",
               new Object[]{лучше.дверь().toShortString(), п.двери.size(), п.заливок, п.клеток, String.format(Locale.ROOT, "%.2f", п.нс / 1000000.0)}
            );
         return new net.minecraft.core.BlockPos[]{лучше.дверь(), лучше.изнутри()};
      }
   }

   private static boolean тыУ(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos дверь) {
      net.minecraft.world.phys.Vec3 середина = net.minecraft.world.phys.Vec3.atBottomCenterOf(дверь);

      for (net.minecraft.world.entity.player.Player ты : мир.players()) {
         if (net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(ты)
            && ты.isAlive()
            && Math.abs(ты.getY() - середина.y) < 2.0
            && ты.position().subtract(середина).horizontalDistance() < 2.0) {
            return true;
         }
      }

      return false;
   }

   private void кДвери(BoryaEntity who) {
      if (!this.опасноДома(who)) {
         net.minecraft.world.level.block.state.BlockState s = who.level().getBlockState(this.дверь);
         if (s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock && (Boolean)s.getValue(net.minecraft.world.level.block.DoorBlock.OPEN)) {
            if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && тыУ(мир, this.дверь)) {
               McFriend.LOGGER.info("Боря: ты у двери {} — жду, пока отойдёшь", this.дверь.toShortString());
               this.ждётУ = this.дверь;
               this.отДвери(who);
               this.вДоме(who);
            } else if (this.тиков <= 200 && (!this.закрывает || who.закрываетДверь())) {
               if (!this.закрывает) {
                  this.глядетьНа(who, who.враги().ближний(who, 32.0));
                  boolean уДвери = доДвери(who, this.дверь) <= 1.6;
                  if (!this.идёт(who) || уДвери) {
                     if (!уДвери && доДвери(who, this.дверь) > 2.2) {
                        McFriend.LOGGER.info("Боря: до двери {} не дошёл — сижу дома как есть", this.дверь.toShortString());
                        this.неВышло.add(this.дверь);
                        this.отДвери(who);
                        this.вДоме(who);
                     } else {
                        if (this.идёт(who)) {
                           who.stop();
                        }

                        if (this.глядит != null) {
                           Gaze.отпустить(who, this.глядит);
                           this.глядит = null;
                        }

                        who.закрытьДверь(this.дверь, this.уДвери);
                        this.закрывает = true;
                     }
                  }
               }
            } else {
               McFriend.LOGGER.info("Боря: дверь {} закрыть не вышло — сижу дома как есть", this.дверь.toShortString());
               this.неВышло.add(this.дверь);
               this.отДвери(who);
               this.вДоме(who);
            }
         } else {
            McFriend.LOGGER.info("Боря: дверь {} закрыта — сижу дома", this.дверь.toShortString());
            this.отДвери(who);
            this.вДоме(who);
         }
      }
   }

   private static double доДвери(BoryaEntity who, net.minecraft.core.BlockPos дверь) {
      return who.position().subtract(net.minecraft.world.phys.Vec3.atBottomCenterOf(дверь)).horizontalDistance();
   }

   private void отДвери(BoryaEntity who) {
      who.неЗакрывать(this.дверь);
      this.дверь = null;
      this.уДвери = null;
      this.закрывает = false;
      this.заливкаВ = 0L;
      this.поиск = null;
   }

   private boolean вНору(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, boolean говорить) {
      if (this.зарыться(who, мир, говорить)) {
         return true;
      } else {
         McFriend.LOGGER.info("Боря: злой нацелился — спрятаться негде, бегу прочь");
         this.прочь(who);
         return false;
      }
   }

   private boolean зарыться(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, boolean говорить) {
      Burrow нора = Burrow.найтиБезДома(who, мир);
      if (нора == null) {
         return false;
      } else {
         McFriend.LOGGER.info("Боря: злой нацелился — прячусь: {}", нора);
         if (говорить) {
            Set<String> метки = new HashSet<>(Enemies.про(this.моб));
            метки.addAll(небо(who));
            Remark.сказать(who, Lines.БОЙ_НОРА, this, метки);
         }

         this.нора = нора;
         this.нораПодЗемлёй = Where.подЗемлёй(мир, who.blockPosition());
         this.наШаг(Foe.Шаг.НОРА);
         this.тиков = 0;
         this.изНорыЗабыть();
         who.безЛопаты(true);
         who.удирает(true);
         who.eyes().отпустить();
         return true;
      }
   }

   private void прячется(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.world.entity.Mob нацелился = who.враги().нацелился(who);
      if (нацелился != null && нацелился.distanceTo(who) < 2.0 && !this.нора.лёг && !this.загнан) {
         this.нора = null;
         this.моб = нацелился;
         if (!this.наСтолб(who, мир, нацелился)) {
            McFriend.LOGGER.info("Боря: прятался — настиг, бегу");
            this.прочь(who);
         }
      } else {
         if (нацелился != null && this.загнан && !this.нора.лёг && нацелился.distanceTo(who) < 2.0 && this.толкнул < 2 && мир.getGameTime() >= this.толкнутьВ) {
            this.толкнул++;
            this.толкнутьВ = мир.getGameTime() + 12L;
            Bunker.оттолкнуть(who, нацелился);
         }

         if (!this.нора.tick(who, мир)) {
            McFriend.LOGGER.info("Боря: спрятаться не вышло — {}", this.нора);
            this.нора = null;
            this.нораСноваВ = мир.getGameTime() + 100L;
            this.прочь(who);
         } else {
            if (this.нора.лёг) {
               this.лечь(who);
               if (this.нора.шаг == Burrow.Шаг.ЛЕЖИТ) {
                  if (this.нора.ниша()) {
                     this.нора.лицомКВыходу(who);
                  }

                  this.приТебе = игрок(who, 16.0) != null;
                  this.наШаг(Foe.Шаг.В_НОРЕ);
                  this.тиков = 0;
                  this.загнан = false;
                  this.зарылся(who, мир);
               }
            }
         }
      }
   }

   private void зарылся(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.сказатьЗарылся && !this.зарылсяСказал) {
         this.сказатьЗарылся = false;
         this.зарылсяСказал = true;
         net.minecraft.world.entity.player.Player кому = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 512.0, кто -> кто.isAlive());
         if (кому != null) {
            кому.sendSystemMessage(
               net.minecraft.network.chat.Component.translatable(
                  who.нораСтоя() ? "mcfriend.box.hid" : "mcfriend.burrow.hid", new Object[]{who.getBlockX(), who.getBlockY(), who.getBlockZ()}
               ));
         }
      }
   }

   private boolean вКоробку(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.Mob от, boolean говорить) {
      Bunker коробка = Bunker.вокруг(who, мир, от);
      if (коробка == null) {
         return false;
      } else {
         if (от != null && от.distanceTo(who) < 1.5) {
            if (this.наСтолб(who, мир, от)) {
               return true;
            }

            if (!this.загнан) {
               return false;
            }

            if (this.толкнул < 2 && мир.getGameTime() >= this.толкнутьВ) {
               this.толкнул++;
               this.толкнутьВ = мир.getGameTime() + 12L;
               Bunker.оттолкнуть(who, от);
            }
         }

         McFriend.LOGGER
            .info(
               "Боря: {} в {} бл — окапываюсь в {}",
               new Object[]{
                  от != null ? от.getType().getDescription().getString() : "злых нет",
                  от != null ? String.format(Locale.ROOT, "%.1f", от.distanceTo(who)) : "-",
                  коробка.низ.toShortString()
               }
            );
         if (говорить) {
            Remark.сказать(who, Lines.БОЙ_КОРОБКА, this, от != null ? Enemies.про(от) : Set.of());
         }

         коробка.толкнул = this.толкнул;
         this.коробка = коробка;
         this.нораПодЗемлёй = Where.подЗемлёй(мир, who.blockPosition());
         this.нора = null;
         this.моб = от;
         this.сказатьЗарылся = true;
         this.наШаг(Foe.Шаг.КОРОБКА);
         this.тиков = 0;
         if (this.идёт(who)) {
            who.stop();
         }

         who.удирает(false);
         who.безЛопаты(false);
         who.eyes().отпустить();
         коробка.держать(who);
         return true;
      }
   }

   private void строитКоробку(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.коробка.готов()) {
         McFriend.LOGGER.info("Боря: окопался — {} блоков, {}", this.коробка.поставлено.size(), this.коробка.низ.toShortString());
         List<net.minecraft.core.BlockPos> ломать = new ArrayList<>(who.нораОткрыть());
         ломать.addAll(this.коробка.чтоЛомать(who, мир));
         who.нораОткрыть(ломать);
         who.нораСтоя(true);
         this.коробка = null;
         this.загнан = false;
         this.наШаг(Foe.Шаг.В_КОРОБКЕ);
         this.тиков = 0;
         this.изНорыЗабыть();
         this.зарылся(who, мир);
      } else if (this.коробка.наМесте(who) && this.коробка.строить(who, мир)) {
         if (this.коробка.ждёт()) {
            net.minecraft.world.entity.Mob нацелился = who.враги().нацелился(who);
            if (нацелился != null && who.hasLineOfSight(нацелился)) {
               Gaze.глазами(who, нацелился);
            }
         }
      } else {
         McFriend.LOGGER.info("Боря: коробка не вышла — поставил {}", this.коробка.поставлено.size());
         this.толкнул = this.коробка.толкнул;
         this.коробка = null;
         net.minecraft.world.entity.Mob нацелился = who.враги().нацелился(who);
         if (нацелился == null || !this.наСтолб(who, мир, нацелился)) {
            this.прочь(who);
         }
      }
   }

   private static boolean злойУКоробки(BoryaEntity who) {
      return who.враги().рядом(who, 16.0);
   }

   private boolean пробита(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (who.tickCount % 10 == 0 && this.дыра(who, мир)) {
         net.minecraft.world.entity.Mob от = who.враги().нацелился(who);
         McFriend.LOGGER.info("Боря: коробку пробили");
         if (this.вКоробку(who, мир, от, false)) {
            return true;
         } else {
            who.нораОткрыть(List.of());
            net.minecraft.world.entity.Mob кто = от != null ? от : this.моб;
            if (кто != null && кто.isAlive()) {
               this.бежать(who, кто, null);
            } else {
               this.спасся(who);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private boolean дыра(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      for (net.minecraft.core.BlockPos где : who.нораОткрыть()) {
         if (мир.getBlockState(где).isAir()) {
            return true;
         }
      }

      return false;
   }

   private boolean наСтолб(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.Mob от) {
      Pillar столб = от instanceof net.minecraft.world.entity.monster.zombie.Zombie ? Pillar.под(who, мир, от) : null;
      if (столб == null) {
         return false;
      } else {
         McFriend.LOGGER
            .info(
               "Боря: {} в {} бл — ставлю столб в {} блока",
               new Object[]{от.getType().getDescription().getString(), String.format(Locale.ROOT, "%.1f", от.distanceTo(who)), столб.высота}
            );
         this.столб = столб;
         this.наШаг(Foe.Шаг.СТОЛБ);
         this.тиков = 0;
         if (this.идёт(who)) {
            who.stop();
         }

         who.удирает(false);
         столб.держать(who);
         return true;
      }
   }

   private void строитСтолб(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.столб.готов()) {
         McFriend.LOGGER.info("Боря: на столбе — сижу, пока не уйдёт");
         if (!this.столб.сказал) {
            this.столб.сказал = true;
            Remark.сказать(who, Lines.БОЙ_НА_СТОЛБЕ, this, Enemies.про(this.моб));
         }

         this.наШаг(Foe.Шаг.НА_СТОЛБЕ);
         this.тиков = 0;
      } else if (this.столб.наСтолбе(who) && this.столб.строить(who, мир)) {
         net.minecraft.world.entity.Mob внизу = who.враги().нацелился(who);
         if (внизу != null) {
            this.моб = внизу;
            Gaze.глазами(who, внизу);
         }
      } else {
         McFriend.LOGGER.info("Боря: столб не вышел — бегу");
         this.столб = null;
         this.прочь(who);
      }
   }

   private void наСтолбе(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.world.entity.Mob достаёт = Wood.достаёт(who);
      if (this.столб.наСтолбе(who) && достаёт == null) {
         this.столб.держать(who);
         net.minecraft.world.entity.Mob внизу = who.враги().нацелился(who);
         if (внизу != null) {
            this.моб = внизу;
            Gaze.глазами(who, внизу);
         } else {
            if (тихоРядом(who) && !злойУСтолба(who)) {
               McFriend.LOGGER.info("Боря: ушёл — слезаю, разбирая столб");
               this.наШаг(Foe.Шаг.СЛЕЗАЕТ);
               this.тиков = 0;
            }
         }
      } else {
         McFriend.LOGGER.info("Боря: со столба — {}", достаёт != null ? "достаёт " + достаёт.getType().getDescription().getString() : "сбили");
         this.столб = null;
         net.minecraft.world.entity.Mob от = достаёт != null ? достаёт : who.враги().нацелился(who);
         if (от != null) {
            this.бежать(who, от, null);
         } else {
            this.спасся(who);
         }
      }
   }

   private static boolean злойУСтолба(BoryaEntity who) {
      for (net.minecraft.world.entity.Mob м : who.враги().злые()) {
         if (м.isAlive() && Math.hypot(м.getX() - who.getX(), м.getZ() - who.getZ()) <= 4.0) {
            return true;
         }
      }

      return false;
   }

   private void слезает(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (who.враги().нацелился(who) != null) {
         McFriend.LOGGER.info("Боря: слезал — снова нацелился, наверх");
         this.наШаг(Foe.Шаг.СТОЛБ);
      } else {
         if (this.столб.разобрать(who, мир)) {
            McFriend.LOGGER.info("Боря: слез, столб разобрал");
            this.столб = null;
            this.спасся(who);
         }
      }
   }

   private void лечь(BoryaEntity who) {
      if (who.нораСтоя() || (this.нора != null ? this.нора.ниша() : Burrow.вРост(who))) {
         this.лёжа = false;
         if (who.hasPose(net.minecraft.world.entity.Pose.SLEEPING)) {
            who.setPose(net.minecraft.world.entity.Pose.STANDING);
         }

         net.minecraft.world.phys.Vec3 стоя = who.getDeltaMovement();
         who.setDeltaMovement(0.0, стоя.y, 0.0);
      } else {
         this.лёжа = true;
         who.удирает(false);
         if (!who.hasPose(net.minecraft.world.entity.Pose.SLEEPING)) {
            who.setPose(net.minecraft.world.entity.Pose.SLEEPING);
         }

         net.minecraft.world.phys.Vec3 v = who.getDeltaMovement();
         who.setDeltaMovement(0.0, v.y, 0.0);
      }
   }

   private void бояться(BoryaEntity who) {
      if (!this.лёжа) {
         who.присесть(true);
      }

      who.осматриваться();
      if (who.tickCount - this.вНореБыл > 40) {
         McFriend.LOGGER.info("Боря: в норе — {}, голова по сторонам, лицо страх", this.лёжа ? "лёжа" : "присел");
      }

      this.вНореБыл = who.tickCount;
      if (who.tickCount >= this.сторонаВНореДо || this.сторонаВНореДо - who.tickCount > 120) {
         float угол = 20.0F + who.getRandom().nextFloat() * 40.0F;
         this.сторонаВНоре = this.сторонаВНоре > 0.0F ? -угол : угол;
         float наклон = who.getRandom().nextFloat() < 0.3F ? -(5.0F + who.getRandom().nextFloat() * 15.0F) : 0.0F;
         this.сторонаВНореДо = who.tickCount + 40 + who.getRandom().nextInt(61);
         net.minecraft.world.phys.Vec3 куда = who.getEyePosition().add(net.minecraft.world.phys.Vec3.directionFromRotation(наклон, who.yBodyRot + this.сторонаВНоре).scale(8.0));
         who.eyes().смотреть(куда, false);
         who.eyes().выходка(16, (this.сторонаВНореДо - who.tickCount) / 20.0F + 0.5F);
      }
   }

   private boolean ночьДляНоры(net.minecraft.server.level.ServerLevel мир) {
      return мир.isDarkOutside() && мир.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && !this.нораПодЗемлёй;
   }

   private void вНоре(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      this.лечь(who);
      this.бояться(who);
      boolean вКоробке = who.нораСтоя();
      if (!вКоробке || !this.пробита(who, мир)) {
         if (вКоробке || !this.откопали(who, мир)) {
            boolean тихо = this.тиков >= 10 && тихоУНоры(who) && (!вКоробке || !злойУКоробки(who) && this.тиков >= 100);
            this.кричатьИзНоры(who, тихо);
            boolean вНише = !вКоробке && (this.нора != null ? this.нора.ниша() : Burrow.вРост(who));
            if ((вКоробке || вНише) && ЗлойВШахте.изКоробкиНаверх(who, мир, тихо)) {
               who.нораОткрыть(List.of());
               this.коробка = null;
               this.нора = null;
               this.лёжа = false;
               who.setPose(net.minecraft.world.entity.Pose.STANDING);
               this.кончить(who);
            } else if (!this.ночьДляНоры(мир) || who.вПутиДомой() && !who.ранен()) {
               if (вКоробке ? тихо : тихо && (who.враги().тихо() >= 200L || игрок(who, 4.0) != null)) {
                  this.наШаг(Foe.Шаг.ВЫХОДИТ);
                  this.тиков = 0;
               }
            } else if ("провожу".equals(who.ответПроводить())) {
               who.ответПроводить("");
               this.сразуИдём = true;
               this.наШаг(Foe.Шаг.ВЫКАПЫВАЕТСЯ);
               this.тиков = 0;
            } else {
               if (игрок(who, 4.0) != null && !who.отказалиПроводить() && тихо) {
                  this.наШаг(Foe.Шаг.ВЫКАПЫВАЕТСЯ);
                  this.тиков = 0;
               }
            }
         }
      }
   }

   private static Set<net.minecraft.core.BlockPos> домРядом(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом != null && мир.isLoaded(net.minecraft.core.BlockPos.containing(дом.x(), дом.низ(), дом.z())) ? Burrow.местаДома(who, мир, 100.0) : Set.of();
   }

   private static boolean тихоРядом(BoryaEntity who) {
      Enemies враги = who.враги();
      return враги.нацелился(who) == null && враги.ближний(who, 16.0) == null && враги.тихо() >= 100L;
   }

   private static boolean тихоУНоры(BoryaEntity who) {
      net.minecraft.world.entity.player.Player ты = игрок(who, 7.0);
      return ты != null ? who.враги().уНоры(who, ты).isEmpty() : тихоРядом(who);
   }

   private boolean откопали(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.world.entity.player.Player ты = игрок(who, 8.0);
      if (ты != null && who.tickCount % 5 == 0) {
         List<net.minecraft.core.BlockPos> вход = who.нораВход().isEmpty() ? who.нораОткрыть() : who.нораВход();
         if (вход.stream().noneMatch(где -> мир.getBlockState(где).isAir())) {
            return false;
         } else {
            McFriend.LOGGER.info("Боря: ты меня откопал");
            List<net.minecraft.world.entity.Mob> злые = who.враги().уНоры(who, ты);
            if (!злые.isEmpty() && Burrow.вРост(who)) {
               who.нораОткрыть(List.of());
               this.лёжа = false;
               who.setPose(net.minecraft.world.entity.Pose.STANDING);
               this.бежать(who, злые.get(0), null);
               return true;
            } else {
               this.наШаг(this.ночьДляНоры(мир) && !who.отказалиПроводить() ? Foe.Шаг.ВЫКАПЫВАЕТСЯ : Foe.Шаг.ВЫХОДИТ);
               this.тиков = 0;
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void вылезКТебе(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.player.Player ты) {
      McFriend.LOGGER.info("Боря: вылез к тебе{}", this.приТебе ? ", зарылся при тебе" : "");
      if (мир.getGameTime() - this.кричалТутВ < 100L || !Remark.сказать(who, Lines.БОЙ_ВЫЛЕЗ, this, this.тыПришёл())) {
         who.eyes().выходка(9, 1.0F);
      }

      net.minecraft.core.BlockPos место = Spots.near(who.level(), Spots.of(who.level()), ты.blockPosition(), 1, 4, 4, 3, ты.blockPosition(), who.getBbHeight());
      if (место != null && !место.equals(who.blockPosition())) {
         this.наШаг(Foe.Шаг.ВЫШЕЛ_К_ТЕБЕ);
         this.тиков = 0;
         who.hurry(true);
         if (!this.послать(who, место)) {
            this.кончить(who);
         }
      } else {
         this.кончить(who);
      }
   }

   private Set<String> тыПришёл() {
      return this.приТебе ? Set.of() : Set.of("ты пришёл");
   }

   private void вышелКТебе(BoryaEntity who) {
      if (!this.бежатьЕсли(who)) {
         if (!this.идёт(who) || this.тиков > 100) {
            this.кончить(who);
         }
      }
   }

   private void кричатьИзНоры(BoryaEntity who, boolean тихо) {
      net.minecraft.world.entity.player.Player ты = игрок(who, 16.0);
      double даль = ты == null ? Double.MAX_VALUE : ты.distanceTo(who);
      long сейчас = who.level().getGameTime();
      if (даль <= 4.0) {
         this.кНореПодошёл = true;
      }

      if (даль <= 7.0) {
         this.кНореШёл = true;
         if (this.ближеС < 0L) {
            this.ближеС = сейчас;
         }

         if (тихо && !this.крикнулТут && даль > 4.0 && сейчас - this.ближеС >= 40L) {
            this.крикнулТут = true;
            this.кричалТутВ = сейчас;
            McFriend.LOGGER.info("Боря: из норы тебе — «я тут»");
            Remark.сказать(who, Lines.БОЙ_Я_ТУТ, this, this.тыПришёл());
         } else if (!тихо && !this.крикнулОнТут && this.тиков >= 10) {
            this.крикнулОнТут = true;
            int злых = who.враги().уНоры(who, ты).size();
            McFriend.LOGGER.info("Боря: из норы тебе — «он ещё тут», злых {}", злых);
            Remark.сказать(who, Lines.БОЙ_ОН_ТУТ, this, Set.of(злых > 1 ? "много злых" : "один злой"));
         }
      } else {
         this.ближеС = -1L;
         if (даль > 10.0 && this.кНореШёл) {
            if (!this.кНореПодошёл) {
               McFriend.LOGGER.info("Боря: из норы тебе — «не уходи»");
               Remark.сказать(who, Lines.БОЙ_НЕ_УХОДИ, this);
            }

            this.изНорыЗабыть();
         }
      }
   }

   private void изНорыЗабыть() {
      this.кНореШёл = false;
      this.кНореПодошёл = false;
      this.крикнулТут = false;
      this.крикнулОнТут = false;
      this.ближеС = -1L;
   }

   private boolean домойСам(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      Set<net.minecraft.core.BlockPos> места = домРядом(who, мир);
      net.minecraft.core.BlockPos место = Burrow.серединаДома(места);
      if (место == null) {
         return false;
      } else {
         this.дом = места;
         this.самДомой = true;
         this.моб = null;
         this.наШаг(Foe.Шаг.ДОМОЙ);
         this.тиков = 0;
         this.комнатаВыбрана = false;
         who.безЛопаты(true);
         who.hurry(true);
         who.догоняет(true);
         who.eyes().отпустить();
         if (this.послать(who, место)) {
            return true;
         } else {
            this.самДомой = false;
            this.вольно(who);
            return false;
         }
      }
   }

   private void выходит(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (who.нораСтоя() && who.враги().нацелился(who) != null && this.вКоробку(who, мир, who.враги().нацелился(who), false)) {
         McFriend.LOGGER.info("Боря: выходил из коробки — снова нацелился, закрываюсь");
      } else if (!Burrow.открыть(who, мир, this)) {
         this.лечь(who);
      } else {
         this.лёжа = false;
         who.setPose(net.minecraft.world.entity.Pose.STANDING);
         net.minecraft.world.entity.player.Player ты = игрок(who, 7.0);
         if (ты != null && !тыДрался(ты)) {
            List<net.minecraft.world.entity.Mob> злые = who.враги().уНоры(who, ты);
            if (!злые.isEmpty()) {
               this.бежать(who, злые.get(0), null);
            } else {
               this.вылезКТебе(who, мир, ты);
            }
         } else {
            this.спасся(who);
         }
      }
   }

   private void прочь(BoryaEntity who) {
      net.minecraft.world.entity.Mob стрелок = who.враги().стрелок(who);
      net.minecraft.core.BlockPos укрытие = стрелок != null ? укрытие(who, стрелок) : null;
      if (укрытие != null) {
         McFriend.LOGGER.info("Боря: стреляют — в укрытие {}", укрытие.toShortString());
         Remark.сказать(who, Lines.БОЙ_СТРЕЛЯЕТ, this);
         this.моб = стрелок;
         this.наШаг(Foe.Шаг.УКРЫТИЕ);
         this.тиков = 0;
         this.спокойноС = -1L;
         who.безЛопаты(true);
         who.удирает(true);
         this.послать(who, укрытие);
      } else {
         net.minecraft.world.entity.Mob от = this.моб != null && this.моб.isAlive() ? this.моб : who.враги().нацелился(who);
         if (от == null) {
            this.кончить(who);
         } else {
            this.моб = от;
            this.наШаг(Foe.Шаг.ПРОЧЬ);
            this.тиков = 0;
            net.minecraft.core.BlockPos цель = прочьОт(who, от, 14.0, this.прочьСдвиг);
            who.безЛопаты(true);
            who.удирает(true);
            this.прочьВ = who.level().getGameTime();
            if (цель != null) {
               this.загнан = false;
               this.глядетьНа(who, null);
               this.послать(who, цель);
            } else {
               this.некуда(who);
            }
         }
      }
   }

   private void некуда(BoryaEntity who) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)who.level();
      boolean был = this.загнан;
      this.загнан = true;
      this.куда = null;
      if (!this.вКоробку(who, мир, this.моб != null && this.моб.isAlive() ? this.моб : who.враги().нацелился(who), false)) {
         if (мир.getGameTime() >= this.нораСноваВ && this.зарыться(who, мир, false)) {
            this.сказатьЗарылся = true;
         } else {
            who.удирает(false);
            if (!был) {
               McFriend.LOGGER.info("Боря: бежать прочь некуда, зарыться негде — стою, гляжу на него");
            }
         }
      }
   }

   private void убегает(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      net.minecraft.world.entity.Mob нацелился = who.враги().нацелился(who);
      if (нацелился != null || who.ранен() && who.враги().ближний(who, 16.0) != null) {
         this.спокойноС = -1L;
         if (нацелился == null
            || !who.onGround()
            || !(нацелился.distanceTo(who) >= 8.0)
            || !this.вКоробку(who, (net.minecraft.server.level.ServerLevel)who.level(), нацелился, true) && !this.наСтолб(who, (net.minecraft.server.level.ServerLevel)who.level(), нацелился)) {
            boolean идёт = this.идёт(who);
            boolean думает = идёт && who.getRoute().isEmpty();
            if (идёт && !думает) {
               this.прочьСдвиг = 0;
            }

            net.minecraft.world.entity.Mob злой = нацелился != null ? нацелился : who.враги().ближний(who, 16.0);
            boolean вплотную = злой != null && злой.distanceTo(who) < 4.0;
            if (!идёт && !this.загнан && вплотную && this.куда != null && who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(this.куда)) > 1.6) {
               this.некуда(who);
               if (this.шаг != Foe.Шаг.ПРОЧЬ) {
                  return;
               }
            }

            if (this.загнан && вплотную) {
               if (сейчас - this.прочьВ >= 20L) {
                  this.прочьВ = сейчас;
                  this.некуда(who);
                  if (this.шаг != Foe.Шаг.ПРОЧЬ) {
                     return;
                  }
               }

               if (who.hasLineOfSight(злой)) {
                  Gaze.глазами(who, злой);
                  this.глядит = злой;
               }
            } else {
               if (!идёт && сейчас - this.прочьВ >= 20L || думает && сейчас - this.прочьВ >= Math.min(80, 10 << this.прочьСдвиг)) {
                  if (думает) {
                     this.прочьСдвиг = (this.прочьСдвиг + 1) % ПРОЧЬ_ВЕЕР.length;
                  }

                  this.моб = нацелился != null ? нацелился : this.моб;
                  this.прочь(who);
               }
            }
         }
      } else {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= спокойно(who)) {
            this.спасся(who);
         }
      }
   }

   private boolean грохнуло(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      long сейчас = мир.getGameTime();
      Ears.Звук взрыв = who.уши().найти(сейчас, з -> з.это(net.minecraft.world.level.gameevent.GameEvent.EXPLODE));
      if (взрыв == null) {
         return false;
      } else {
         boolean знакомый = взрыв.кто() instanceof net.minecraft.world.entity.monster.Creeper && who.враги().помнит(взрыв.кто().getUUID());
         if (знакомый && !Boom.опасноРядом(who) && !this.claims(who)) {
            McFriend.LOGGER.info("Боря: рванул крипер, больше никого — гляну, где рванул ({})", this.шаг.label);
            net.minecraft.world.entity.player.Player ты = игрок(who, 16.0);
            if (ты != null) {
               who.послеДраки(ты);
            } else {
               who.пронесло();
            }

            who.враги().забытьДраку();
            this.кончить(who);
            return true;
         } else {
            who.уши().взять(сейчас, з -> з == взрыв);
            McFriend.LOGGER.info("Боря: грохнуло в бою — вздрогнул ({})", this.шаг.label);
            Boom.вздрогнутьВБою(who, взрыв.где());
            return false;
         }
      }
   }

   private boolean щитОтКрипера(BoryaEntity who) {
      net.minecraft.world.entity.Mob крипер = who.враги().шипит(who, 6.0);
      if (крипер != null && !(крипер instanceof net.minecraft.world.entity.monster.Creeper к && Fight.успеет(who, к)) && Снаряжение.умеетЩит(who) && who.снаряжение().достатьЩит(who)) {
         if (this.идёт(who)) {
            who.stop();
         }

         Fear.телом(who, крипер);
         who.eyes().смотреть(крипер);
         who.поднятьЩит();
         return true;
      } else {
         who.опуститьЩит();
         return false;
      }
   }

   private void отКрипера(BoryaEntity who, net.minecraft.world.entity.Mob крипер) {
      McFriend.LOGGER.info("Боря: крипер шипит в {} бл — прочь", String.format(Locale.ROOT, "%.1f", крипер.distanceTo(who)));
      this.наШаг(Foe.Шаг.ОТ_КРИПЕРА);
      this.моб = крипер;
      this.тиков = 0;
      Remark.сказать(who, Lines.БОЙ_КРИПЕР, this);
      who.безЛопаты(true);
      who.удирает(true);
      who.eyes().отпустить();
      this.отКрипераНоги(who, крипер);
   }

   private void отКрипераНоги(BoryaEntity who, net.minecraft.world.entity.Mob крипер) {
      net.minecraft.core.BlockPos цель = прочьОт(who, крипер, 11.0, 0);
      if (цель != null) {
         this.послать(who, цель);
      }
   }

   private void отКрипера(BoryaEntity who) {
      net.minecraft.world.entity.Mob крипер = this.моб;
      boolean далеко = крипер == null || !крипер.isAlive() || крипер.distanceTo(who) >= 8.0;
      if (!далеко && Enemies.шипит(крипер) && this.тиков <= 120) {
         if (!this.идёт(who) && this.можноСлать(who)) {
            this.отКрипераНоги(who, крипер);
         }
      } else {
         net.minecraft.world.entity.Mob нацелился = who.враги().нацелился(who);
         if (нацелился != null && нацелился != крипер) {
            this.бежать(who, нацелился, null);
         } else if (крипер != null && крипер.isAlive() && Threat.наКого(крипер) == who && !далеко) {
            this.бежать(who, крипер, null);
         } else {
            this.спасся(who);
         }
      }
   }

   static net.minecraft.world.entity.Mob вызыватель(BoryaEntity who) {
      net.minecraft.world.entity.Mob ближний = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.world.entity.monster.illager.Evoker м : who.level()
         .getEntitiesOfClass(net.minecraft.world.entity.monster.illager.Evoker.class, who.getBoundingBox().inflate(22.0), мx -> мx.isAlive() && мx.getTarget() != null)) {
         double д = м.distanceTo(who);
         if (д <= 22.0 && д < ближе && !Fight.возьмётся(who, м)) {
            ближний = м;
            ближе = д;
         }
      }

      return ближний;
   }

   private void отВызывателя(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      if (this.шаг != Foe.Шаг.ОТ_ВЫЗЫВАТЕЛЯ) {
         this.отВызывателяДаль = 26.0;
         this.отВызывателяУдар = who.getLastHurtByMobTimestamp();
         McFriend.LOGGER.info("Боря: вызыватель в {} бл — отхожу от клыков", String.format(Locale.ROOT, "%.1f", м.distanceTo(who)));
      }

      this.наШаг(Foe.Шаг.ОТ_ВЫЗЫВАТЕЛЯ);
      this.моб = м;
      this.тиков = 0;
      who.удирает(true);
      who.eyes().отпустить();
      this.отВызывателяНоги(who, м);
   }

   private void отВызывателяНоги(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      double ещё = Math.max(4.0, this.отВызывателяДаль - м.distanceTo(who) + 2.0);
      net.minecraft.core.BlockPos цель = прочьОт(who, м, ещё, 0);
      if (цель != null) {
         this.послать(who, цель);
      }
   }

   private void отходитОтВызывателя(BoryaEntity who) {
      Enemies враги = who.враги();
      net.minecraft.world.entity.Mob крипер = враги.шипит(who, 8.0);
      if (крипер != null) {
         this.отКрипера(who, крипер);
      } else {
         net.minecraft.world.entity.Mob другой = вызыватель(who);
         if (другой != null) {
            this.моб = другой;
         }

         if (!(
            this.моб instanceof net.minecraft.world.entity.monster.illager.Evoker вызыватель
               && вызыватель.isAlive()
               && вызыватель.level() == who.level()
               && !(вызыватель.distanceTo(who) > 48.0)
               && (вызыватель.getTarget() != null || !(вызыватель.distanceTo(who) > 22.0))
         )) {
            McFriend.LOGGER.info("Боря: вызывателя не стало — дальше как было");
            who.удирает(false);
            this.кончить(who);
         } else if (who.getLastHurtByMobTimestamp() != this.отВызывателяУдар && who.getLastHurtByMob() instanceof net.minecraft.world.entity.monster.illager.Evoker) {
            this.отВызывателяУдар = who.getLastHurtByMobTimestamp();
            this.отВызывателяДаль = Math.min(42.0, this.отВызывателяДаль + 8.0);
            McFriend.LOGGER.info("Боря: клыки задели и тут — отхожу дальше, на {} бл", (int)this.отВызывателяДаль);
            who.удирает(true);
            this.отВызывателяНоги(who, вызыватель);
         } else if (вызыватель.distanceTo(who) >= this.отВызывателяДаль - 2.0) {
            if (this.идёт(who)) {
               who.stop();
            }

            who.удирает(false);
            who.eyes().смотреть(вызыватель);
         } else {
            if (!this.идёт(who) && this.можноСлать(who)) {
               who.удирает(true);
               this.отВызывателяНоги(who, вызыватель);
            }
         }
      }
   }

   static net.minecraft.core.BlockPos прочьОт(BoryaEntity who, net.minecraft.world.entity.Mob от, double даль, int сдвиг) {
      double dx = who.getX() - от.getX();
      double dz = who.getZ() - от.getZ();
      double угол = Math.hypot(dx, dz) < 0.01 ? who.getRandom().nextDouble() * Math.PI * 2.0 : Math.atan2(dz, dx);

      for (double сколько : new double[]{даль, даль * 0.7}) {
         for (int i = сдвиг; i < ПРОЧЬ_ВЕЕР.length; i++) {
            double куда = угол + ПРОЧЬ_ВЕЕР[i];
            int x = net.minecraft.util.Mth.floor(who.getX() + Math.cos(куда) * сколько);
            int z = net.minecraft.util.Mth.floor(who.getZ() + Math.sin(куда) * сколько);
            net.minecraft.core.BlockPos клетка = Spots.ground(who.level(), x, z, who.getBlockY(), 8, 8, who.getBbHeight());
            if (клетка != null && net.minecraft.world.phys.Vec3.atBottomCenterOf(клетка).distanceTo(от.position()) >= сколько - 1.0) {
               return клетка;
            }
         }
      }

      return null;
   }

   private static net.minecraft.core.BlockPos укрытие(BoryaEntity who, net.minecraft.world.entity.Mob стрелок) {
      net.minecraft.core.BlockPos лучше = null;
      double ближе = Double.MAX_VALUE;
      net.minecraft.world.phys.Vec3 глаза = стрелок.getEyePosition();

      for (int dx = -10; dx <= 10; dx++) {
         for (int dz = -10; dz <= 10; dz++) {
            double даль = dx * dx + dz * dz;
            if (!(даль > 100.0) && !(даль >= ближе)) {
               net.minecraft.core.BlockPos клетка = Spots.ground(
                  who.level(), who.getBlockX() + dx, who.getBlockZ() + dz, who.getBlockY(), 3, 3, who.getBbHeight()
               );
               if (клетка != null && !(net.minecraft.world.phys.Vec3.atBottomCenterOf(клетка).distanceTo(стрелок.position()) < 4.0)) {
                  net.minecraft.world.phys.Vec3 низ = net.minecraft.world.phys.Vec3.atBottomCenterOf(клетка);
                  if (закрыто(who, глаза, низ.add(0.0, who.getEyeHeight(), 0.0), стрелок)
                     && закрыто(who, глаза, низ.add(0.0, who.getBbHeight() * 0.5, 0.0), стрелок)) {
                     ближе = даль;
                     лучше = клетка;
                  }
               }
            }
         }
      }

      return лучше;
   }

   private static boolean закрыто(BoryaEntity who, net.minecraft.world.phys.Vec3 от, net.minecraft.world.phys.Vec3 до, net.minecraft.world.entity.Mob стрелок) {
      return who.level().clip(new net.minecraft.world.level.ClipContext(от, до, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, стрелок)).getType()
         != net.minecraft.world.phys.HitResult.Type.MISS;
   }

   private void вУкрытии(BoryaEntity who) {
      long сейчас = who.level().getGameTime();
      net.minecraft.world.entity.Mob стрелок = who.враги().стрелок(who);
      net.minecraft.world.entity.Mob нацелился = who.враги().нацелился(who);
      if (нацелился != null && нацелился.distanceTo(who) < 3.0) {
         this.моб = нацелился;
         this.прочь(who);
      } else if (стрелок == null && нацелился == null) {
         if (this.спокойноС < 0L) {
            this.спокойноС = сейчас;
         }

         if (сейчас - this.спокойноС >= спокойно(who)) {
            this.спасся(who);
         }
      } else {
         this.спокойноС = -1L;
         if (стрелок != null && !this.идёт(who) && this.тиков % 20 == 0) {
            net.minecraft.core.BlockPos другое = укрытие(who, стрелок);
            if (другое != null && !другое.equals(this.куда)) {
               who.удирает(true);
               this.послать(who, другое);
            }
         }

         if (!this.идёт(who)) {
            who.удирает(false);
            this.глядетьНа(who, стрелок != null ? стрелок : нацелился);
         }
      }
   }

   private void выкапывается(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (!Burrow.открыть(who, мир, this)) {
         this.лечь(who);
      } else {
         this.лёжа = false;
         who.setPose(net.minecraft.world.entity.Pose.STANDING);
         if (this.сразуИдём) {
            this.сразуИдём = false;
            who.проводить(BoryaEntity.Проводить.ПРОВОЖАЮТ);
            McFriend.LOGGER.info("Боря: позвал колесом у норы — выкопался, идём");
            Remark.сказать(who, Lines.БОЙ_ПОШЛИ, this);
            this.проводыНачались(who);
            this.провожают(who);
         } else {
            net.minecraft.world.entity.player.Player рядом = игрок(who, 7.0);
            if (who.switched("ходить за мной") && рядом != null) {
               this.вылезКТебе(who, мир, рядом);
            } else if (доДома(who) <= домСам && this.домойСам(who, мир)) {
               McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, дом близко, бегу домой сам");
               Remark.сказать(who, Lines.БОЙ_ИЗ_НОРЫ_ДОМОЙ, this);
            } else {
               who.проводить(BoryaEntity.Проводить.ПРОСИТ);
               this.наШаг(Foe.Шаг.ПРОСИТ);
               this.тиков = 0;
               McFriend.LOGGER.info("Боря: ночью в норе — ты пришёл, выкопался, прошу {}", who.дом().дом() != null ? "проводить" : "с тобой");
               if (!who.бросили() || !Remark.сказать(who, Lines.БОЙ_БРОСИЛ, this)) {
                  Remark.сказать(who, who.дом().дом() != null ? Lines.БОЙ_ПРОВОДИ : Lines.БОЙ_С_ТОБОЙ, this);
               }
            }
         }
      }
   }

   private void просит(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.бежатьЕсли(who)) {
         this.проситьСнова = true;
      } else if (!мир.isDarkOutside() || !никогоВИгре(мир)) {
         net.minecraft.world.entity.player.Player ты = игрок(who, 24.0);
         if (мир.isDarkOutside() && ты != null) {
            Gaze.глазами(who, ты);
            String ответ = who.ответПроводить();
            if ("провожу".equals(ответ)) {
               who.проводить(BoryaEntity.Проводить.ПРОВОЖАЮТ);
               McFriend.LOGGER.info("Боря: «Провожу» — идём домой");
               Remark.сказать(who, Lines.БОЙ_ПОШЛИ, this);
               this.проводыНачались(who);
               this.провожают(who);
            } else if ("не_провожу".equals(ответ)) {
               who.проводить(BoryaEntity.Проводить.НЕТ);
               who.отказалиПроводить(true);
               McFriend.LOGGER.info("Боря: «Нет» — зарываюсь обратно до утра");
               Remark.сказать(who, Lines.БОЙ_НЕ_ПРОВОДИЛ, this);
               this.вНору(who, мир, false);
            }
         } else {
            who.проводить(BoryaEntity.Проводить.НЕТ);
            if (мир.isDarkOutside()) {
               McFriend.LOGGER.info("Боря: ты ушёл, не ответив — зарываюсь обратно");
               this.вНору(who, мир, false);
            } else {
               this.кончить(who);
            }
         }
      }
   }

   public static boolean вНоре(BoryaEntity who) {
      return who.tasks().current() instanceof Foe дело && (дело.шаг == Foe.Шаг.В_НОРЕ || дело.шаг == Foe.Шаг.В_КОРОБКЕ);
   }

   private void проводыНачались(BoryaEntity who) {
      this.доДомаВНачале = доДома(who);
      this.неТудаСказал = false;
      this.проводыС = who.level().getGameTime();
   }

   private static double доДома(BoryaEntity who) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом == null ? Double.MAX_VALUE : Math.hypot(who.getX() - дом.x(), who.getZ() - дом.z());
   }

   private static boolean домЦел(HomeMemory.Дом дом) {
      return дом != null && (дом.вероятность() > 0.0 || дом.ночует());
   }

   private void освежитьДом(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      HomeMemory.Дом д = who.дом().дом();
      if (д != this.домПроводов) {
         boolean былПуст = this.дом.isEmpty();
         this.домПроводов = д;
         this.дом = домЦел(д) ? Burrow.местаДома(who, мир, Double.MAX_VALUE) : Set.of();
         if (былПуст && !this.дом.isEmpty()) {
            this.доДомаВНачале = доДома(who);
            this.неТудаСказал = false;
            McFriend.LOGGER.info("Боря: провожаешь — дом появился, мест {}", this.дом.size());
         } else if (!былПуст && this.дом.isEmpty()) {
            McFriend.LOGGER.info("Боря: провожаешь — дома больше нет, иду с тобой дальше");
         }
      }
   }

   private boolean домСтоит(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (игрок(who, 64.0) instanceof net.minecraft.server.level.ServerPlayer ты) {
         who.дом().проверить(who, ты);
      }

      this.освежитьДом(who, мир);
      return !this.дом.isEmpty();
   }

   private void провожают(BoryaEntity who) {
      net.minecraft.server.level.ServerLevel мир = (net.minecraft.server.level.ServerLevel)who.level();
      this.домПроводов = who.дом().дом();
      this.дом = домЦел(this.домПроводов) ? Burrow.местаДома(who, мир, Double.MAX_VALUE) : Set.of();
      this.наШаг(Foe.Шаг.ПРОВОЖАЮТ);
      this.тиков = 0;
      this.куда = null;
      this.провожуБыл = null;
      this.провожуШёл = null;
      if (this.доДомаВНачале < 0.0) {
         this.проводыНачались(who);
      }

      this.вольно(who);
   }

   private void провожаешь(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (!this.бежатьЕсли(who)) {
         if (Sleep.тыЛёг(мир, who)) {
            this.проводыКончились(who);
            McFriend.LOGGER.info("Боря: провожал — ты лёг, ложусь и я");
            who.бросили(false);
            this.кончить(who);
         } else {
            this.освежитьДом(who, мир);
            if (this.дом.contains(who.blockPosition()) && this.домСтоит(who, мир) && this.дом.contains(who.blockPosition())) {
               this.проводыКончились(who);
               McFriend.LOGGER.info("Боря: проводил — дома");
               who.бросили(false);
               Remark.сказать(who, Lines.БОЙ_ДОШЛИ, this);
               this.кончить(who);
            } else if (!мир.isDarkOutside()) {
               this.проводыКончились(who);
               McFriend.LOGGER.info("Боря: провожал — утро, дальше сам");
               who.бросили(false);
               Remark.сказать(who, Lines.БОЙ_УТРО, this, небо(who));
               this.кончить(who);
            } else if (!никогоВИгре(мир)) {
               net.minecraft.world.entity.player.Player ты = игрок(who, 64.0);
               if (ты == null || ты.distanceTo(who) > 24.0) {
                  this.проводыКончились(who);
                  McFriend.LOGGER.info("Боря: провожал — ты ушёл, не успел; зарываюсь");
                  net.minecraft.world.entity.player.Player далеко = мир.getNearestPlayer(who.getX(), who.getY(), who.getZ(), 512.0, net.minecraft.world.entity.EntitySelector.NO_SPECTATORS);
                  if (далеко != null) {
                     далеко.sendSystemMessage(
                        net.minecraft.network.chat.Component.translatable("mcfriend.escort.lost", new Object[]{who.getBlockX(), who.getBlockY(), who.getBlockZ()}));
                     who.бросили(далеко.isAlive());
                  }

                  this.вНору(who, мир, false);
               } else if (!this.дом.isEmpty() && доДома(who) <= домСамПроводы && тихоРядом(who) && this.домСтоит(who, мир) && this.домойСам(who, мир)) {
                  this.проводыКончились(who);
                  McFriend.LOGGER.info("Боря: провожал — дом рядом, дальше сам");
                  Remark.сказать(who, Lines.БОЙ_ДАЛЬШЕ_САМ, this);
               } else {
                  if (!this.неТудаСказал && !this.дом.isEmpty() && доДома(who) >= this.доДомаВНачале + 16.0) {
                     this.неТудаСказал = true;
                     McFriend.LOGGER.info("Боря: провожаешь не к дому — спрашиваю");
                     Remark.сказать(who, Lines.БОЙ_НЕ_ТУДА, this);
                  }

                  if (who.level().getGameTime() - this.проводыС >= 600L) {
                     Remark.сказать(who, Lines.БОЙ_ПО_ДОРОГЕ, this, небо(who));
                  }

                  Enemies враги = who.враги();
                  net.minecraft.world.entity.Mob новый = враги.новый(who);
                  if (новый != null) {
                     враги.заметил(новый);
                     вздрогнуть(who, новый);
                     if (!Постройки.заметил(who, новый, this)) {
                        Remark.сказать(who, Lines.БОЙ_ЗАМЕТИЛ, this, заметилМетки(who, новый));
                     }
                  }

                  net.minecraft.world.entity.Mob отКого = пятиться(who);
                  if (отКого != null) {
                     McFriend.LOGGER.info("Боря: провожаешь — злой рядом, пячусь, как без проводов");
                     this.пятиться(who, отКого);
                  } else {
                     if (who.isInWater() && !Tiredness.устал(who)) {
                        who.вплавьДо(who.level().getGameTime() + 40L);
                     }

                     if (this.тиков % 5 == 0 && (this.можноСлать(who) || this.идёт(who))) {
                        long сейчас = who.level().getGameTime();
                        net.minecraft.world.phys.Vec3 тыСейчас = ты.position();
                        boolean стоишь = true;
                        if (this.провожуБыл != null && сейчас > this.провожуБылВ) {
                           double шёл = Math.hypot(тыСейчас.x - this.провожуБыл.x, тыСейчас.z - this.провожуБыл.z);
                           if (шёл / (сейчас - this.провожуБылВ) >= 0.04) {
                              стоишь = false;
                              this.провожуШёл = new net.minecraft.world.phys.Vec3(
                                 тыСейчас.x - this.провожуБыл.x, 0.0, тыСейчас.z - this.провожуБыл.z
                              );
                           }
                        }

                        this.провожуБыл = тыСейчас;
                        this.провожуБылВ = сейчас;
                        if (!стоишь || !(who.distanceTo(ты) <= 3.0)) {
                           net.minecraft.core.BlockPos место = рядомСТобой(who, ты, 2.0, стоишь ? null : this.провожуШёл);
                           if (место != null) {
                              boolean уехало = this.куда == null || место.distSqr(this.куда) > 2.25;
                              boolean встал = !this.идёт(who) && who.position().distanceTo(net.minecraft.world.phys.Vec3.atBottomCenterOf(место)) > 1.2;
                              if ((уехало || встал) && this.можноСлать(who)) {
                                 who.hurry(true);
                                 who.догоняет(ты.isSprinting() || who.distanceTo(ты) > 6.0);
                                 who.eyes().отпустить();
                                 this.послать(who, место);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static Set<String> небо(BoryaEntity who) {
      Set<String> метки = new HashSet<>();
      if (!who.level().isRaining() && !who.level().isThundering()) {
         метки.add("ясно");
      }

      метки.add(who.level().canSeeSky(net.minecraft.core.BlockPos.containing(who.getEyePosition())) ? "не под крышей" : "под крышей");
      return метки;
   }

   private static Set<String> заметилМетки(BoryaEntity who, net.minecraft.world.entity.Mob м) {
      Set<String> метки = new HashSet<>(Enemies.про(м));
      if (доДома(who) <= 24.0) {
         метки.add("у дома");
      }

      метки.add(Уверенность.тонДоДраки(who, м));
      return метки;
   }

   private void проводыКончились(BoryaEntity who) {
      who.проводить(BoryaEntity.Проводить.НЕТ);
      this.доДомаВНачале = -1.0;
      this.неТудаСказал = false;
   }

   private static net.minecraft.core.BlockPos рядомСТобой(BoryaEntity who, net.minecraft.world.entity.player.Player ты, double сбоку) {
      net.minecraft.world.phys.Vec3 взгляд = ты.getViewVector(1.0F);
      if (Math.hypot(взгляд.x, взгляд.z) < 0.01) {
         взгляд = new net.minecraft.world.phys.Vec3(who.getX() - ты.getX(), 0.0, who.getZ() - ты.getZ());
      }

      return рядомСТобой(who, ты, сбоку, взгляд);
   }

   private static net.minecraft.core.BlockPos рядомСТобой(BoryaEntity who, net.minecraft.world.entity.player.Player ты, double сбоку, net.minecraft.world.phys.Vec3 ход) {
      double вx = ход == null ? 0.0 : ход.x;
      double вz = ход == null ? 0.0 : ход.z;
      double длина = Math.hypot(вx, вz);
      double бx;
      double бz;
      if (длина < 0.01) {
         double кнего = Math.max(0.01, Math.hypot(who.getX() - ты.getX(), who.getZ() - ты.getZ()));
         бx = (who.getX() - ты.getX()) / кнего;
         бz = (who.getZ() - ты.getZ()) / кнего;
      } else {
         бx = -вz / длина;
         бz = вx / длина;
         if (бx * (who.getX() - ты.getX()) + бz * (who.getZ() - ты.getZ()) < 0.0) {
            бx = -бx;
            бz = -бz;
         }
      }

      int x = net.minecraft.util.Mth.floor(ты.getX() + бx * сбоку);
      int z = net.minecraft.util.Mth.floor(ты.getZ() + бz * сбоку);
      net.minecraft.core.BlockPos плечом = Spots.ground(who.level(), x, z, ты.getBlockY(), 3, 3, who.getBbHeight());
      if (плечом != null) {
         return плечом;
      } else {
         net.minecraft.core.BlockPos рядом = Spots.near(who.level(), Spots.of(who.level()), ты.blockPosition(), 2, 4, 4, 3, who.blockPosition(), who.getBbHeight());
         if (рядом != null) {
            return рядом;
         } else {
            net.minecraft.core.BlockPos ноги = ты.blockPosition();

            for (net.minecraft.core.BlockPos вода : List.of(ноги, ноги.below())) {
               if (Terrain.wet(who.level().getBlockState(вода))) {
                  net.minecraft.core.BlockPos верх = вода;

                  while (Terrain.wet(who.level().getBlockState(верх.above()))) {
                     верх = верх.above();
                  }

                  return верх;
               }
            }

            return null;
         }
      }
   }

   private void спасся(BoryaEntity who) {
      McFriend.LOGGER.info("Боря: опасность кончилась ({})", this.шаг.label);
      net.minecraft.world.entity.player.Player ты = игрок(who, 16.0);
      if (ты != null && тыДрался(ты)) {
         who.послеДраки(ты);
         who.враги().забытьДраку();
      } else if (!Remark.сказать(who, Lines.БОЙ_СПАССЯ, this)) {
         who.eyes().выходка(9, 1.0F);
      }

      this.кончить(who);
   }

   static boolean тыДрался(net.minecraft.world.entity.player.Player ты) {
      return ты.getLastHurtMob() instanceof net.minecraft.world.entity.monster.Enemy && ты.tickCount - ты.getLastHurtMobTimestamp() <= 100;
   }

   private static boolean никогоВИгре(net.minecraft.server.level.ServerLevel мир) {
      return мир.getServer().getPlayerList().getPlayerCount() == 0;
   }

   static net.minecraft.world.entity.player.Player игрок(BoryaEntity who, double даль) {
      return who.шахта().тыНедоступен()
         ? null
         : who.level()
            .getNearestPlayer(who.getX(), who.getY(), who.getZ(), даль, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   static boolean рядомСТобой(BoryaEntity who) {
      return игрок(who, 8.0) != null;
   }

   private static final class Поиск {
      final List<net.minecraft.world.entity.Mob> злые = new ArrayList<>();
      final List<net.minecraft.core.BlockPos> где = new ArrayList<>();
      final Set<net.minecraft.core.BlockPos> мимо;
      final List<Breach.Итог> двери = new ArrayList<>();
      int падение = 3;
      int заливок;
      int клеток;
      long нс;

      Поиск(BoryaEntity who, Set<net.minecraft.core.BlockPos> неВышло) {
         this.мимо = new HashSet<>(неВышло);

         for (net.minecraft.world.entity.Mob м : who.враги().злые()) {
            if (м.isAlive() && who.враги().знает(м)) {
               this.злые.add(м);
               this.где.add(м.blockPosition());
               this.падение = Math.max(this.падение, м.getMaxFallDistance());
            }
         }
      }

      void учесть(net.minecraft.world.entity.Mob м) {
         if (!this.злые.contains(м)) {
            this.злые.add(м);
            this.где.add(м.blockPosition());
            this.падение = Math.max(this.падение, м.getMaxFallDistance());
         }
      }
   }

   static enum Шаг {
      ГЛЯДИТ("заметил злого"),
      ОГЛЯДЫВАЕТСЯ("оглянулся на звук"),
      ПЯТИТСЯ("пятится от злого"),
      К_ТЕБЕ("бежит к тебе"),
      ЗА_СПИНОЙ("у тебя за спиной"),
      ДОМОЙ("бежит домой"),
      ДОМА("прячется дома"),
      ДВЕРЬ("закрывает дверь"),
      В_КОМНАТУ("прячется в другой комнате"),
      НОРА("прячется в нору"),
      СТОЛБ("лезет на столб"),
      НА_СТОЛБЕ("сидит на столбе"),
      СЛЕЗАЕТ("слезает со столба"),
      КОРОБКА("окапывается"),
      В_КОРОБКЕ("сидит в коробке"),
      В_НОРЕ("сидит в норе"),
      ВЫХОДИТ("выходит из норы"),
      ПРОЧЬ("убегает"),
      ОТ_КРИПЕРА("убегает от крипера"),
      УКРЫТИЕ("прячется от стрел"),
      ВЫКАПЫВАЕТСЯ("выкапывается к тебе"),
      ВЫШЕЛ_К_ТЕБЕ("вылез, идёт к тебе"),
      ПРОСИТ("просит проводить до дома"),
      ПРОВОЖАЮТ("идёт домой с тобой"),
      ОТ_ВЫЗЫВАТЕЛЯ("отходит от вызывателя"),
      НЕТ("");

      final String label;

      private Шаг(String label) {
         this.label = label;
      }
   }
}
