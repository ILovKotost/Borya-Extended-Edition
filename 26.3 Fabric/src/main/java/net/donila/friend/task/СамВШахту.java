package net.donila.friend.task;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Breaking;
import net.donila.friend.move.Heat;
import net.donila.friend.move.Surface;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.talk.Lines;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public final class СамВШахту implements Task {
   static final int RANK = 2;
   public static final String ИМЯ = "в своей шахте";
   private static final int ПЕРЕГОН = 6;
   private static final int ВЗМАХ = 6;
   private static final int ИСКАТЬ_ЗА_ТИК = 1000;
   private static final int ДОЙТИ = 300;
   private static final int НЕ_ДОШЁЛ = 3;
   private static final double ТЫ_РЯДОМ = 60.0;
   private static final double ОТ_ДОМА = 36.0;
   private static final double ОТ_ДОМА_ДО = 64.0;
   private static final double БЕЗ_ДОМА_ОТ = 6.0;
   private static final double БЕЗ_ДОМА_ДО = 24.0;
   private static final double ГОЛОДЕН = 3.0;
   private boolean кончил;
   private String что = "";
   private int trip = -1;
   private net.minecraft.core.BlockPos иду;
   private int послалВ;
   private int неДошёл;
   private Трасса поиск;
   private final Deque<net.minecraft.core.BlockPos> план = new ArrayDeque<>();
   private int безТрассы;
   private net.minecraft.core.BlockPos кандидат;
   private final Set<Long> плохиеМеста = new HashSet<>();
   private final List<net.minecraft.core.BlockPos> неДойти = new ArrayList<>();
   private static final double НЕ_ДОЙТИ_РЯДОМ = 12.0;
   private static final int НЕ_ДОЙТИ_МЕСТ = 4;
   private long местаПохода = -1L;
   private Set<Long> назад;
   private ArrayDeque<net.minecraft.core.BlockPos> назадОчередь;
   private long назадПоход = -1L;
   private boolean назадГотов;
   private int назадТиков;
   private static final int НАЗАД_КЛЕТОК = 40000;
   private static final int НАЗАД_ЗА_ТИК = 500;
   private long голоденС = -1L;
   private static final long ГОЛОДЕН_ЖДАТЬ = 600L;
   private Добывает добыча;
   private Кирка.Жила добычаЖила;
   private int добычаС;
   private int добычаБыло;
   public static volatile boolean безДобычиНаСтенде;
   private static final int ДОБЫЧА_НЕ_ДОЛЬШЕ = 4800;
   private net.minecraft.core.BlockPos бью;
   private double сделано;
   private int взмах;
   private int осмотрелНа = -2;
   private boolean выбираюсь;
   private net.minecraft.core.BlockPos кСледу;
   private int следДо;
   private int выходБезДелаС;
   private net.minecraft.core.BlockPos выходНачало;
   private Лаз лазПоиск;
   private final Deque<net.minecraft.core.BlockPos> лаз = new ArrayDeque<>();
   private int ходыВ = -1000;
   private int лазНеРаньше;
   private int лазСбоев;
   private boolean лазКопает;
   private int лазаНет;
   private boolean безЛаза;
   private int наЭтаже = -1;
   private Вылазка вылазка;
   private final Set<net.minecraft.core.BlockPos> дошёл = new HashSet<>();
   private net.minecraft.core.BlockPos окноСмотрел;
   private boolean упёрлась;
   private final boolean[] этажПройден = new boolean[3];
   private net.minecraft.core.BlockPos осмотрелТут;
   private int мостик;
   private boolean подложил;
   private static final int МОСТИК = 10;
   private static final int ПУСТО_НА_ЭТАЖЕ = 100;
   private int пустых;
   private net.minecraft.core.BlockPos прерванГде;
   private int прерванЭтаж = -1;
   private boolean прерванВПещере;
   private long согналиВ = -4611686018427387904L;
   public static volatile boolean БЕЗ_МНОГО_ЗЛЫХ;
   private static final int ОТ_ЗЛЫХ_НЕ_ДОЛЬШЕ = 200;
   private static final int ОТ_ЗЛЫХ_НЕ_ЧАЩЕ = 200;
   private net.minecraft.core.BlockPos отЗлыхКуда;
   private int отЗлыхС;
   private net.minecraft.world.entity.Mob отЗлыхОт;
   private static final double ОТ_ЗЛЫХ_ДЕРЖИТ = 24.0;
   private int отЗлыхНеРаньше;
   private boolean отЗлыхНазад;
   private static final int ОТ_ЗЛЫХ_НАЗАД = 1200;
   private net.minecraft.core.BlockPos рудаНеВзял;
   static final int ОБОРАЧИВАЕТСЯ = 30;
   static final long ОБОРАЧИВАЕТСЯ_НЕ_ЧАЩЕ = 400L;
   static final int ГЛЯНУЛ = 20;
   private final Map<UUID, Long> слушал = new HashMap<>();
   private long обернулсяВ = -4611686018427387904L;
   private int слушаетДо = -1073741824;
   private net.minecraft.world.phys.Vec3 глянулКуда;
   private int глянулДо;
   private static final int БЕЗ_ДЕЛА = 400;
   private static final int БЕЗ_ДЕЛА_НА_ХОДУ = 1800;
   private static final double ДЕЛО_ШАГОВ = 4.0;
   private int делоВ;
   private int местоВ;
   private net.minecraft.world.phys.Vec3 делоГде;
   private int застрял;
   private static final double ГОСТЬ_БЛИЖЕ = 10.0;
   private static final double ГОСТЬ_РЯДОМ = 24.0;
   private static final double ГОСТЬ_ОТОШЁЛ = 12.0;
   private static final int ГОСТЬ_ЖДАТЬ = 100;
   private net.minecraft.world.phys.Vec3 тыБыл;
   private int уходит;
   private static final String[] НЕ_ВХОД = new String[]{
      "годится",
      "не земля",
      "песок или гравий",
      "под листвой",
      "не встать",
      "твои блоки рядом",
      "вода или лава рядом",
      "уже смотрел",
      "рядом с местом, куда не дошёл",
      "мир не загружен",
      "оттуда пешком назад не дойти"
   };
   private static final int[] НАЗАД_ШАГИ = new int[]{0, -1, 1, 2, 3};
   private net.minecraft.core.BlockPos кСтупени;
   private boolean кСтупениВход;
   private net.minecraft.core.BlockPos жарДля;
   private boolean жарТам;
   private String плохоПочему = "";
   private net.minecraft.core.BlockPos плохоГде;
   private static final int СРЫВОВ = 2;
   private boolean поЛестнице;
   private int срывов;
   private int дошёлДо = -1;
   private int вышеВсего = Integer.MAX_VALUE;
   private int безПодъёма;
   private static final int НЕ_ПОДНИМАЮСЬ = 600;
   public static volatile boolean БЕЗ_СТОРОЖА_ПОДЪЁМА;
   private net.minecraft.core.BlockPos неЧинится;
   private net.minecraft.core.BlockPos чиню;
   private net.minecraft.core.BlockPos крайСказал;
   private static final int ПОЛ_НЕ_ДОЛЬШЕ = 1200;
   private static final int ПОЛ_БЛОК = 8;
   private int полС = -1;
   private int полСтавилВ = -1073741824;
   private static final int ИЗНОС_КАМНЯ = 4;
   private int камней;
   public static volatile boolean НАВЕРХУ_ПО_СТАРОМУ;
   private int камня = 2;
   private net.minecraft.core.BlockPos кКраюОткуда;
   private int кКраюСтоит;
   private boolean ямуСказал;
   private static final int КРАЙ_ВБОК = 3;
   private static final int КРАЙ_ВВЕРХ = 6;
   private static final int К_КРАЮ_РАЗ = 5;
   private static final double ДОНЕСТИ_ДО = 8.0;
   private static final int НЕСТИ_НЕ_ДОЛЬШЕ = 1800;
   private long несуС = -1L;
   private long несуПоход = -1L;
   private final Посылка кТебе = new Посылка();

   @Override
   public String name() {
      return "в своей шахте";
   }

   @Override
   public int rank() {
      return 2;
   }

   @Override
   public String doing() {
      return this.что;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && !who.isSleeping() && !who.вОбмороке()) {
         СвояШахта.Поход п = who.свояШахта().поход();
         if (п == null || Tiredness.отдыхает(who)) {
            return false;
         } else {
            return п.шаг != СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ ? true : мир.getGameTime() >= п.неРаньше && ты(мир, who, п) != null;
         }
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity who) {
      this.кончил = false;
      this.кСледу = null;
      this.выходНачало = null;
      this.что = "";
      this.trip = -1;
      this.иду = null;
      this.неДошёл = 0;
      this.поиск = null;
      this.план.clear();
      if (this.отЗлыхКуда != null && (who.tickCount - this.отЗлыхС > 200 || who.tickCount < this.отЗлыхС)) {
         this.отЗлыхКуда = null;
         this.отЗлыхОт = null;
      }

      if (this.отЗлыхНазад && (who.tickCount - this.отЗлыхС > 1200 || who.tickCount < this.отЗлыхС)) {
         this.отЗлыхНазад = false;
      }

      this.лазПоиск = null;
      this.лаз.clear();
      this.лазНеРаньше = 0;
      this.лазСбоев = 0;
      this.камня = 2;
      if (who.свояШахта().поход() == null || who.свояШахта().поход().шаг != СвояШахта.Шаг.НАВЕРХ) {
         this.безЛаза = false;
         this.лазаНет = 0;
      }

      this.безТрассы = 0;
      this.кандидат = null;
      this.добыча = null;
      this.добычаЖила = null;
      this.бью = null;
      this.осмотрелНа = -2;
      this.выбираюсь = false;
      this.кСтупени = null;
      this.наЭтаже = -1;
      this.упёрлась = false;
      this.осмотрелТут = null;
      this.окноСмотрел = null;
      this.уходит = 0;
      this.делоГде = null;
      this.застрял = 0;
      this.поЛестнице = false;
      this.срывов = 0;
      this.дошёлДо = -1;
      this.неЧинится = null;
      this.чиню = null;
      this.кТебе.сброс();
      if (this.вылазка != null) {
         this.вылазка.назад = true;
      }

      Arrays.fill(this.этажПройден, false);
      СвояШахта.Поход п = who.свояШахта().поход();
      if (п == null || п.начат != this.несуПоход) {
         this.несуС = -1L;
      }

      if (п != null) {
         McFriend.LOGGER
            .info(
               "Боря: своя шахта — берусь за поход: шаг {}, руды {} из {} ({}/{}/{}), ступеней {}",
               new Object[]{п.шаг, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], who.свояШахта().ступени().size()}
            );
      }
   }

   @Override
   public void end(BoryaEntity who) {
      this.прерванГде = who.blockPosition().immutable();
      this.прерванЭтаж = this.наЭтаже >= 0 ? this.наЭтаже : who.свояШахта().этажГде(who);
      this.прерванВПещере = this.вылазка != null;
      if (this.добыча != null) {
         this.добыча.end(who);
         this.добыча = null;
         this.добычаЖила = null;
      }

      this.полС = -1;
      who.кирка().самОт = null;
      this.стоять(who);
      who.пешком(false);
      if (this.бью != null && who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         мир.destroyBlockProgress(who.getId(), this.бью, -1);
      }

      this.бью = null;
      this.поиск = null;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.кончил || who.свояШахта().поход() == null;
   }

   @Override
   public void tick(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         СвояШахта ш = who.свояШахта();
         СвояШахта.Поход п = ш.поход();
         if (п == null) {
            this.кончил = true;
         } else {
            if ((!net.donila.friend.skills.OpenSkills.шахта() || !MineProgress.взят("сам")) && (п.шаг == СвояШахта.Шаг.МЕСТО || п.шаг == СвояШахта.Шаг.ВНИЗ)) {
               this.домой(who,мир,ш,п,"навык шахты закрыт");
               if(ш.поход()==null)return;
            }
            if (п.вернуться) {
               п.вернуться = false;
               if (п.шаг == СвояШахта.Шаг.МЕСТО || п.шаг == СвояШахта.Шаг.ВНИЗ) {
                  this.домой(who, мир, ш, п, "ты позвал обратно");
               }
            }
            if (п.шаг == СвояШахта.Шаг.ВНИЗ && who.tickCount % 10 == 0) {
               if (п.чей != null && п.чей.equals(ш.память.виделСбой)
                   && мир.getGameTime() - ш.память.сбойВ <= 72000L
                   && мир.getPlayerByUUID(п.чей) instanceof net.minecraft.world.entity.player.Player рядом
                   && who.distanceTo(рядом) <= 8 && !who.bubble().говорит()) {
                  who.bubble().сказать("В прошлый раз я тут заплутал. Сейчас запомню, как выйти.");
                  ш.память.виделСбой = null;
               }
               net.minecraft.core.BlockPos тут = who.blockPosition();
               net.minecraft.core.BlockPos последняя = п.след.peekLast();
               if ((последняя == null || !тут.closerThan(последняя, 3.0))
                   && Terrain.standable(мир, тут, who.getBbHeight()) && !Terrain.wet(мир, тут)) {
                  if (п.след.size() >= 128) п.след.removeFirst();
                  п.след.addLast(тут.immutable());
               }
            }
            СвояШахта.Согнали согнали = ш.взятьСогнали();
            if (согнали != null && (п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.НАВЕРХ)) {
               this.послеОпасности(who, мир, ш, п, согнали);
            }

            if (ш.наверхСам() && п.шаг == СвояШахта.Шаг.НАВЕРХ && !this.выбираюсь) {
               this.вылазка = null;
               this.выбираюсь = true;
               this.послалВ = who.tickCount - 20;
            }

            ш.окно(this.вылазка == null ? null : this.вылазка.окно);
            if (п.шаг != СвояШахта.Шаг.НАВЕРХ) {
               this.вышеВсего = Integer.MAX_VALUE;
               this.безПодъёма = 0;
            }

            if (п.шаг != СвояШахта.Шаг.ВНИЗ) {
               this.отЗлыхКуда = null;
            } else if (this.отЗлых(who, мир, ш, п)) {
               return;
            }

            if (!this.слушает(who, мир)) {
               if (п.шаг == СвояШахта.Шаг.ВНИЗ) {
                  this.гость(who, мир, п);
                  this.сторож(who, мир, ш, п);
               }

               if (п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.МЕСТО) {
                  String пора = this.пораДомой(who, мир, п);
                  if (пора != null && (this.добыча == null || !терпит(пора))) {
                     this.домой(who, мир, ш, п, пора);
                  }
               }

               if ((п.шаг == СвояШахта.Шаг.ВНИЗ || п.шаг == СвояШахта.Шаг.МЕСТО) && this.голоденС >= 0L && this.ждётЕды(who, мир)) {
                  this.стоять(who);
                  this.что = "хочет есть, в шахту пока не идёт";
                  this.дело(who);
               } else {
                  switch (п.шаг) {
                     case МЕСТО:
                        this.место(who, мир, ш, п);
                        break;
                     case ВНИЗ:
                        this.вниз(who, мир, ш, п);
                        break;
                     case НАВЕРХ:
                        this.наверх(who, мир, ш, п);
                        break;
                     case ОТДАТЬ:
                     case ПРИ_ВСТРЕЧЕ:
                        this.отдать(who, мир, ш, п);
                  }
               }
            }
         }
      }
   }

   private boolean отЗлых(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      if (БЕЗ_МНОГО_ЗЛЫХ) {
         return false;
      } else {
         if (this.отЗлыхНазад) {
            net.minecraft.world.entity.Mob от = this.отЗлыхОт;
            if (this.вылазка != null
               && !ш.место(who.blockPosition())
               && от != null
               && от.isAlive()
               && от.level() == мир
               && !(от.distanceToSqr(who) > 576.0)
               && !ЗлойВШахте.заСтеной(who, от)
               && who.tickCount - this.отЗлыхС <= 1200) {
               int стенБыло = ш.стены().size();
               if (who.tickCount % 5 == 0 && ЗлойВШахте.заложить(who, мир, от)) {
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — уходил от злых из пещеры{}; я в {}",
                        ш.стены().size() > стенБыло ? " и проход за собой заложил" : ": до меня они уже не дойдут",
                        who.blockPosition().toShortString()
                     );
                  this.отЗлыхНазад = false;
                  this.стоять(who);
                  return true;
               }

               this.вылазка.назад = true;
               this.дело(who);
               return false;
            }

            this.отЗлыхНазад = false;
         }

         if (this.отЗлыхКуда == null) {
            if (who.tickCount % 10 == 0 && who.tickCount >= this.отЗлыхНеРаньше) {
               net.minecraft.world.entity.Mob от = ЗлойВШахте.многоЗлых(who, мир);
               if (от == null) {
                  return false;
               } else {
                  int сколько = ЗлойВШахте.злыхРядом(who);
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — злых рядом {}, ближний {} в {} бл, на меня ещё никто не идёт: в пещеру не выхожу; я в {}, на ступени {} из {}",
                        new Object[]{
                           сколько,
                           от.getType().getDescription().getString(),
                           String.format(Locale.ROOT, "%.1f", от.distanceTo(who)),
                           who.blockPosition().toShortString(),
                           ш.гдеЯ(who),
                           ш.ступени().size()
                        }
                     );
                  this.кончитьДобычу(who, мир, п, "рядом злые");
                  this.дело(who);
                  if (ЗлойВШахте.заложить(who, мир, от)) {
                     this.стоять(who);
                     return true;
                  } else {
                     net.minecraft.core.BlockPos куда = ЗлойВШахте.кудаБежать(who, мир, от, true);
                     if (куда == null && this.вылазка != null && !ш.место(who.blockPosition())) {
                        this.вылазка.назад = true;
                        this.отЗлыхНазад = true;
                        this.отЗлыхОт = от;
                        this.отЗлыхС = who.tickCount;
                        McFriend.LOGGER
                           .info(
                              "Боря: своя шахта — злых рядом {}, я в пещере, свой ход далеко: дальше не иду, по своим точкам назад к окну {}; я в {}",
                              new Object[]{сколько, this.вылазка.окно.toShortString(), who.blockPosition().toShortString()}
                           );
                        return false;
                     } else if (куда == null) {
                        this.неЗаложил(who, мир, ш, от, "тут не заложить, и своего хода рядом нет");
                        return false;
                     } else {
                        this.отЗлыхКуда = куда;
                        this.отЗлыхОт = от;
                        this.отЗлыхС = who.tickCount;
                        this.стоять(who);
                        this.что = "отходит от злых";
                        this.идти(who, куда, true);
                        return true;
                     }
                  }
               }
            } else {
               return false;
            }
         } else {
            net.minecraft.world.entity.Mob от = this.отЗлыхОт;
            if (от == null || !от.isAlive() || от.level() != мир || от.distanceToSqr(who) > 576.0 || ЗлойВШахте.заСтеной(who, от)) {
               от = ЗлойВШахте.многоЗлых(who, мир);
               this.отЗлыхОт = от;
            }

            if (от == null) {
               McFriend.LOGGER
                  .info("Боря: своя шахта — отходил от злых, а они ушли или до меня не дойдут: дальше своим ходом; я в {}", who.blockPosition().toShortString());
               this.отЗлыхКуда = null;
               return false;
            } else {
               this.дело(who);
               boolean дошёл = who.blockPosition().closerThan(this.отЗлыхКуда, 1.5) && !this.иду(who);
               int стенБыло = ш.стены().size();
               if ((дошёл || who.tickCount % 5 == 0) && ЗлойВШахте.заложить(who, мир, от)) {
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — отошёл от злых{}; я в {}",
                        ш.стены().size() > стенБыло ? " и ход заложил" : ": до меня они уже не дойдут",
                        who.blockPosition().toShortString()
                     );
                  this.стоять(who);
                  this.отЗлыхКуда = null;
                  return true;
               } else {
                  if (дошёл && who.tickCount - this.отЗлыхС <= 200) {
                     int k = ш.гдеЯ(who);
                     if (k < 0) {
                        k = ш.ближняя(who);
                     }

                     if (k > 0) {
                        this.отЗлыхКуда = ш.ступени().get(k - 1);
                        дошёл = false;
                     }
                  }

                  if (!дошёл && who.tickCount - this.отЗлыхС <= 200) {
                     this.что = "отходит от злых";
                     this.идти(who, this.отЗлыхКуда, true);
                     return true;
                  } else {
                     this.неЗаложил(
                        who, мир, ш, от, дошёл ? "поднялся до входа, а заложить ход не вышло" : "отхожу дольше десяти секунд, а заложить ход не вышло"
                     );
                     return false;
                  }
               }
            }
         }
      }
   }

   private void неЗаложил(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, net.minecraft.world.entity.Mob от, String почему) {
      net.minecraft.core.BlockPos где = от.blockPosition();
      ш.опасно(где);
      ш.согнал(где, List.of(), мир.getGameTime());
      this.отЗлыхКуда = null;
      this.отЗлыхНеРаньше = who.tickCount + 200;
      McFriend.LOGGER
         .info(
            "Боря: своя шахта — злых рядом несколько, {}: место запомнил, туда не пойду; злой в {}, я в {}",
            new Object[]{почему, где.toShortString(), who.blockPosition().toShortString()}
         );
   }

   static boolean слушаетСам(BoryaEntity who) {
      return who.tasks().current() instanceof СамВШахту || ЗлойВШахте.свои(who);
   }

   private boolean слушает(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.глянулКуда != null && who.tickCount >= this.глянулДо) {
         Gaze.отпустить(who, this.глянулКуда);
         this.глянулКуда = null;
      }

      if (who.tickCount < this.слушаетДо) {
         this.что = "обернулся на звук";
         return true;
      } else if (ПодЗемлёй.слушаетСам(who)) {
         return false;
      } else {
         Enemies враги = who.враги();
         net.minecraft.world.entity.Mob м = враги.услышан(who);
         if (м == null) {
            return false;
         } else {
            враги.оглянулся(м);
            long сейчас = мир.getGameTime();
            this.слушал.values().removeIf(когда -> сейчас - когда > 600L);
            boolean знает = this.слушал.containsKey(м.getUUID());
            net.minecraft.world.phys.Vec3 где = м.getEyePosition();
            double даль = м.distanceTo(who);
            boolean близко = даль < 8.0;
            String кто = м.getType().getDescription().getString();
            if (!знает && сейчас - this.обернулсяВ >= 400L && who.onGround() && !who.isInWater() && !who.onClimbable()) {
               this.слушал.put(м.getUUID(), сейчас);
               this.обернулсяВ = сейчас;
               this.слушаетДо = who.tickCount + 30;
               who.стоятьНаЗвук(30);
               who.eyes().выходка(близко ? 5 : 15, 1.0F);
               if (близко) {
                  who.eyes().вздрогнуть(где, 30);
               } else {
                  who.eyes().оглянуться(где, 30);
               }

               this.что = "обернулся на звук";
               McFriend.LOGGER
                  .info(
                     "Боря: своя шахта — услышал злого — {} в {} бл: встал, оборачиваюсь{}",
                     new Object[]{кто, String.format(Locale.ROOT, "%.1f", даль), близко ? " рывком" : ""}
                  );
               return true;
            } else {
               if (знает) {
                  this.слушал.put(м.getUUID(), сейчас);
               }

               if (близко) {
                  who.eyes().выходка(5, 1.0F);
               }

               this.глянулКуда = Gaze.вПределахЗрачков(who, где);
               this.глянулДо = who.tickCount + 20;
               who.eyes().глянуть(this.глянулКуда);
               McFriend.LOGGER.info("Боря: своя шахта — услышал злого — {} в {} бл: гляжу на ходу", кто, String.format(Locale.ROOT, "%.1f", даль));
               return false;
            }
         }
      }
   }

   private void дело(BoryaEntity who) {
      this.делоВ = who.tickCount;
      this.местоВ = who.tickCount;
      this.делоГде = who.position();
      this.застрял = 0;
   }

   private void сторож(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      if (this.делоГде != null && this.поиск == null) {
         if (who.position().distanceTo(this.делоГде) > 4.0) {
            this.местоВ = who.tickCount;
            this.делоГде = who.position();
         }

         boolean стоит = who.tickCount - this.местоВ >= 400;
         boolean ходит = who.tickCount - this.делоВ >= 1800;
         if (стоит || ходит) {
            this.застрял++;
            McFriend.LOGGER
               .info(
                  "Боря: своя шахта — застрял ({} раз): {} с без дела ({}), делал «{}», шёл к {}, я в {}, на ступени {} из {}, низ {}, трасса {} ступеней, жила {}, вылазка {}",
                  new Object[]{
                     this.застрял,
                     (who.tickCount - this.делоВ) / 20,
                     стоит ? "на одном месте" : "на ходу",
                     this.что,
                     this.иду == null ? "—" : this.иду.toShortString(),
                     who.blockPosition().toShortString(),
                     ш.гдеЯ(who),
                     ш.ступени().size(),
                     ш.есть() ? ш.низ().toShortString() : "—",
                     this.план.size(),
                     this.добыча != null,
                     this.вылазка != null
                  }
               );
            if (this.застрял >= 2) {
               this.домой(who, мир, ш, п, "застрял");
            } else {
               this.кончитьДобычу(who, мир, п, "застрял");
               this.стоять(who);
               this.иду = null;
               this.неДошёл = 0;
               this.план.clear();
               this.осмотрелНа = -2;
               this.осмотрелТут = null;
               this.наЭтаже = -1;
               if (this.вылазка != null) {
                  this.вылазка.назад = true;
               }

               this.делоВ = who.tickCount;
               this.местоВ = who.tickCount;
               this.делоГде = who.position();
            }
         }
      } else {
         if (this.делоГде == null) {
            this.дело(who);
         } else if (who.tickCount - this.делоВ >= БЕЗ_ДЕЛА_НА_ХОДУ) {
            this.домой(who, мир, ш, п, "поиск маршрута затянулся");
         }
      }
   }

   private void гость(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта.Поход п) {
      if (who.tickCount % 10 == 0 && п.бросил.isEmpty()) {
         net.minecraft.world.entity.player.Player ты = п.чей == null ? null : мир.getPlayerByUUID(п.чей);
         if (ты != null && ты.isAlive() && !ты.isSpectator()) {
            double даль = ты.distanceTo(who);
            if (!п.гость) {
               if (даль <= 10.0 && Where.подЗемлёй(мир, who.blockPosition()) && Where.подЗемлёй(мир, ты.blockPosition())) {
                  п.гость = true;
                  this.тыБыл = ты.position();
                  this.уходит = 0;
                  who.ответить(Lines.САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ, ты);
                  McFriend.LOGGER.info("Боря: своя шахта — ты пришёл ко мне ({} бл): рад, копаю дальше; уйдёшь — пойду с тобой", (int)даль);
               }
            } else if (!(даль <= 24.0) && this.тыБыл != null) {
               if (ты.position().distanceTo(this.тыБыл) < 12.0) {
                  this.уходит = 0;
               } else {
                  this.уходит += 10;
                  if (this.уходит >= 100) {
                     п.бросил = "ты уходишь";
                     п.заМной = true;
                     who.ответить(Lines.САМ_В_ШАХТУ_Я_С_ТОБОЙ, ты);
                     McFriend.LOGGER
                        .info(
                           "Боря: своя шахта — ты уходишь ({} бл от меня): иду с тобой, отдам, что накопал ({} из {})",
                           new Object[]{(int)даль, п.всего(), п.норма}
                        );
                  }
               }
            } else {
               this.тыБыл = ты.position();
               this.уходит = 0;
            }
         } else {
            this.уходит = 0;
         }
      }
   }

   private static boolean терпит(String пора) {
      return "норма".equals(пора) || "20 минут".equals(пора);
   }

   private String пораДомой(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта.Поход п) {
      if (!п.бросил.isEmpty()) {
         return п.бросил;
      } else if (п.набрал()) {
         return "норма";
      } else if (мир.getGameTime() - п.начат >= 24000L) {
         return "20 минут";
      } else if (Tiredness.устал(who)) {
         return "устал";
      } else if (!who.естьКирка()) {
         return "нет кирки";
      } else {
         if (who.meters().value("сытость") < 3.0) {
            if (Where.подЗемлёй(мир, who.blockPosition())) {
               return "голоден";
            }

            if (this.ждётЕды(who, мир) && мир.getGameTime() - this.голоденС >= 600L) {
               McFriend.LOGGER.info("Боря: своя шахта — {} с голоден, еды с собой нет: в шахту не пойду", 30L);
               return "голоден";
            }
         } else {
            this.голоденС = -1L;
         }

         return who.getHealth() <= who.getMaxHealth() / 2.0F ? "мало здоровья" : null;
      }
   }

   private boolean ждётЕды(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (!(who.meters().value("сытость") >= 3.0) && !Where.подЗемлёй(мир, who.blockPosition()) && !естьЕда(who)) {
         if (this.голоденС < 0L) {
            this.голоденС = мир.getGameTime();
            McFriend.LOGGER
               .info(
                  "Боря: своя шахта — голоден (сытость {}), еды с собой нет: в шахту пока не иду, жду еды",
                  String.format(Locale.ROOT, "%.1f", who.meters().value("сытость"))
               );
         }

         return true;
      } else {
         this.голоденС = -1L;
         return false;
      }
   }

   private static boolean естьЕда(BoryaEntity who) {
      for (int i = 0; i < who.bag().getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack s = who.bag().getItem(i);
         if (s.has(net.minecraft.core.component.DataComponents.FOOD) && !s.is(net.minecraft.world.item.Items.GOLDEN_APPLE) && !s.is(net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE)) {
            return true;
         }
      }

      return false;
   }

   public static void позватьОбратно(BoryaEntity боря) {
      СвояШахта ш = боря.свояШахта();
      СвояШахта.Поход п = ш.поход();
      if (п == null) return;
      if (боря.tasks().current() instanceof СамВШахту задача && боря.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         задача.слушаетДо = боря.tickCount;
         задача.отЗлыхКуда = null;
         задача.отЗлыхНазад = false;
         задача.домой(боря, мир, ш, п, "ты позвал обратно");
      } else {
         п.вернуться = true;
      }
   }

   private void домой(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п, String почему) {
      п.бросил = почему;
      this.выходНачало = null;
      this.кСледу = null;
      п.шаг = ш.есть() ? СвояШахта.Шаг.НАВЕРХ : СвояШахта.Шаг.ОТДАТЬ;
      this.кончитьДобычу(who, мир, п, почему);
      who.кирка().самОт = null;
      this.поиск = null;
      this.план.clear();
      this.стоять(who);
      this.неДошёл = 0;
      this.наЭтаже = -1;
      this.поЛестнице = false;
      this.срывов = 0;
      this.дошёлДо = -1;
      this.неЧинится = null;
      this.чиню = null;
      if (this.вылазка != null) {
         this.вылазка.назад = true;
      }

      if (this.бью != null) {
         мир.destroyBlockProgress(who.getId(), this.бью, -1);
         this.бью = null;
      }

      McFriend.LOGGER
         .info(
            "Боря: своя шахта — домой ({}): руды {} из {} ({}/{}/{}), прошло {} с, я в {}",
            new Object[]{
               почему, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2], (мир.getGameTime() - п.начат) / 20L, who.blockPosition().toShortString()
            }
         );
   }

   private void послеОпасности(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п, СвояШахта.Согнали с) {
      if (мир.getGameTime() - this.согналиВ >= 600L) {
         п.согнали++;
      }

      this.согналиВ = мир.getGameTime();
      net.minecraft.core.BlockPos я = who.blockPosition();
      boolean былВПещере = this.прерванВПещере || this.вылазка != null;
      this.вылазка = null;
      net.minecraft.core.BlockPos где = this.прерванГде != null ? this.прерванГде : я;
      Кирка к = who.кирка();
      if (к.жила != null) {
         net.minecraft.core.BlockPos было = к.самОт;
         к.самОт = было != null ? было : я.immutable();
         к.бросить(мир, "опасное место");
         к.самОт = было;
      }

      int стенаНа = -1;
      net.minecraft.core.BlockPos стенаКлетка = с.стена().isEmpty() ? null : с.стена().get(0);

      for (int i = 0; i < ш.ступени().size() && стенаНа < 0; i++) {
         net.minecraft.core.BlockPos ст = ш.ступени().get(i);

         for (net.minecraft.core.BlockPos кл : с.стена()) {
            if (ст.getX() == кл.getX()
               && ст.getZ() == кл.getZ()
               && кл.getY() >= ст.getY()
               && кл.getY() <= ст.getY() + 2) {
               стенаНа = i;
               стенаКлетка = кл;
               break;
            }
         }
      }

      int ступень = ш.гдеЯ(who);
      int этаж = ступень < 0 ? ш.этажГде(who) : -1;
      if (ступень < 0) {
         ступень = этаж >= 0 && ш.этаж(этаж).начат() ? ш.ступени().indexOf(ш.этаж(этаж).площадка()) : ш.ближняя(who);
      }

      boolean домЗаСтеной = стенаНа >= 0 && (стенаНа < ступень || стенаНа == ступень && стенаКлетка.getY() >= я.getY());
      if (!домЗаСтеной && стенаНа < 0 && стенаКлетка != null && этаж >= 0 && ш.этаж(этаж).начат()) {
         СвояШахта.Этаж э = ш.этаж(этаж);
         net.minecraft.core.BlockPos п0 = э.площадка();
         домЗаСтеной = э.коридорГде(стенаКлетка) >= 0 && э.коридорГде(стенаКлетка) == э.коридорГде(я) && стенаКлетка.distManhattan(п0) < я.distManhattan(п0);
      }

      if (домЗаСтеной) {
         this.камня = 2;
         ЗлойВШахте.ходЗлых(who, мир, this.камня);
         int брошено = стенаНа >= 1 ? ш.обрезать(стенаНа - 1) : 0;
         if (этаж >= 0 && стенаНа < 0) {
            int коридор = ш.этаж(этаж).коридорГде(я);
            if (коридор >= 0) {
               ш.этаж(этаж).закрыть(коридор);
            }
         }

         McFriend.LOGGER
            .info(
               "Боря: своя шахта — тут опасно (злой был в {}), он между мной и выходом: домой, наверх выберусь сам{}; согнали {} раз за поход; я в {}",
               new Object[]{
                  с.злой().toShortString(), брошено > 0 ? ", лестницу от стены вниз бросаю (ступеней " + брошено + ")" : "", п.согнали, я.toShortString()
               }
            );
         this.вылазка = null;
         if (п.шаг == СвояШахта.Шаг.ВНИЗ) {
            this.домой(who, мир, ш, п, "злые");
         }

         this.вылазка = null;
         this.выбираюсь = true;
         ш.наверхСам(true);
         this.послалВ = who.tickCount - 20;
      } else {
         int ниже = -1;

         for (int i = ступень + 1; стенаНа < 0 && !былВПещере && this.прерванЭтаж < 0 && i < ш.ступени().size() && ниже < 0; i++) {
            if (ш.ступени().get(i).closerThan(с.злой(), 8.0)) {
               ниже = i;
            }
         }

         String что;
         if (стенаНа < 0 && ниже < 0) {
            if (былВПещере) {
               что = "в ту пещеру больше не загляну";
            } else if (this.прерванЭтаж >= 0 && ш.этаж(this.прерванЭтаж).начат()) {
               СвояШахта.Этаж э = ш.этаж(this.прерванЭтаж);
               int коридор = э.коридорГде(где);
               if (коридор < 0) {
                  СвояШахта.Забой з = э.следующий();
                  коридор = з == null ? -1 : з.коридор();
               }

               if (коридор >= 0) {
                  э.закрыть(коридор);
               }

               что = коридор < 0
                  ? "этаж " + (this.прерванЭтаж + 1) + " и так кончен"
                  : "коридор этажа "
                     + (this.прерванЭтаж + 1)
                     + (коридор == 0 ? " вправо" : " влево")
                     + " от лестницы бросаю, "
                     + (э.следующий() == null ? "этаж кончен" : "копаю в другую сторону");
            } else {
               что = "туда больше не пойду";
            }
         } else {
            int до = стенаНа >= 0 ? Math.max(0, стенаНа - 1) : Math.max(0, ступень);
            int брошеноx = ш.обрезать(до);
            this.план.clear();
            this.поиск = null;
            this.упёрлась = false;
            this.безТрассы = 0;
            что = "лестницу ниже ступени " + до + " бросаю (ступеней " + брошеноx + "), новую поведу в сторону";
         }

         McFriend.LOGGER
            .info(
               "Боря: своя шахта — тут опасно (злой был в {}): {}; согнали {} раз за поход; я в {}",
               new Object[]{с.злой().toShortString(), что, п.согнали, я.toShortString()}
            );
         if (п.согнали >= 3 && п.шаг == СвояШахта.Шаг.ВНИЗ) {
            this.домой(who, мир, ш, п, "злые");
         }
      }
   }

   private void место(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      if (ш.есть()) {
         п.шаг = СвояШахта.Шаг.ВНИЗ;
      } else {
         if (this.местаПохода != п.начат) {
            this.местаПохода = п.начат;
            this.плохиеМеста.clear();
            this.неДойти.clear();
         }

         if (!this.назадСчитан(who, мир, п)) {
            this.что = "ищет место для шахты";
            this.стоять(who);
         } else {
            if (this.кандидат == null) {
               this.кандидат = this.найтиМесто(who, мир);
               if (this.кандидат == null) {
                  McFriend.LOGGER
                     .info("Боря: своя шахта — места для входа нет (смотрел {} мест, не дошёл до {})", this.плохиеМеста.size(), this.неДойти.size());
                  this.назад = null;
                  this.домой(who, мир, ш, п, "нет места");
                  return;
               }

               this.неДошёл = 0;
               HomeMemory.Дом дом = who.дом().дом();
               McFriend.LOGGER
                  .info(
                     "Боря: своя шахта — место входа {}, от края дома {}",
                     this.кандидат.toShortString(),
                     дом == null
                        ? "дома нет"
                        : String.format(
                           Locale.ROOT, "%.0f бл", ЗапасБлоков.отКраяДома(дом, this.кандидат.getX() + 0.5, this.кандидат.getZ() + 0.5)
                        )
                  );
            }

            this.что = "ищет место для шахты";
            if (who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(this.кандидат)) > 6.25) {
               this.идти(who, this.кандидат, false);
               if (this.неДошёл >= 6) {
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — до места {} не дойти (я в {}): рядом с ним больше не ищу; таких мест {}",
                        new Object[]{this.кандидат.toShortString(), who.blockPosition().toShortString(), this.неДойти.size() + 1}
                     );
                  this.плохиеМеста.add(this.кандидат.asLong());
                  this.неДойти.add(this.кандидат);
                  this.кандидат = null;
                  this.иду = null;
                  this.неДошёл = 0;
                  if (this.неДойти.size() >= 4) {
                     McFriend.LOGGER.info("Боря: своя шахта — места для входа нет: не дошёл до {} мест", this.неДойти.size());
                     this.домой(who, мир, ш, п, "нет места");
                  }
               }
            } else {
               this.стоять(who);
               if (this.поиск == null) {
                  this.поиск = new Трасса(мир, who, ш, this.кандидат, -1, -58);
               }

               if (this.поиск.шаг(1000)) {
                  List<net.minecraft.core.BlockPos> путь = this.поиск.путь();
                  int узлов = this.поиск.узлов();
                  boolean доДна = this.поиск.доЦели();
                  this.поиск = null;
                  if (путь != null && !путь.isEmpty() && путь.get(путь.size() - 1).getY() <= СвояШахта.ЭТАЖИ[0]) {
                     ш.основать(this.кандидат);
                     this.назад = null;
                     this.план.clear();
                     this.план.addAll(путь);
                     п.шаг = СвояШахта.Шаг.ВНИЗ;
                     McFriend.LOGGER
                        .info(
                           "Боря: своя шахта — вход в {}, лестница {}: ступеней {}, поворотов {}, узлов поиска {}",
                           new Object[]{
                              this.кандидат.toShortString(),
                              доДна ? "до дна" : "до высоты " + путь.get(путь.size() - 1).getY() + " (до дна не пройти)",
                              путь.size(),
                              повороты(this.кандидат, путь),
                              узлов
                           }
                        );
                     this.кандидат = null;
                  } else {
                     McFriend.LOGGER.info("Боря: своя шахта — от {} лестницу не проложить (узлов {}): ищу другое место", this.кандидат.toShortString(), узлов);
                     this.плохиеМеста.add(this.кандидат.asLong());
                     this.кандидат = null;
                     if (this.плохиеМеста.size() >= 8) {
                        this.домой(who, мир, ш, п, "нет места");
                     }
                  }
               }
            }
         }
      }
   }

   private static int повороты(net.minecraft.core.BlockPos от, List<net.minecraft.core.BlockPos> путь) {
      int повороты = 0;
      int было = -1;
      net.minecraft.core.BlockPos прошлая = от;

      for (net.minecraft.core.BlockPos с : путь) {
         int сторона = Трасса.сторона(прошлая, с);
         if (было >= 0 && сторона != было) {
            повороты++;
         }

         было = сторона;
         прошлая = с;
      }

      return повороты;
   }

   private net.minecraft.core.BlockPos найтиМесто(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      Set<Long> назад = this.назад;
      net.minecraft.core.BlockPos место = this.найтиМесто(who, мир, назад);
      if (назад == null) {
         return место;
      } else {
         net.minecraft.core.BlockPos безПравила = this.найтиМесто(who, мир, (Set<Long>)null);
         if (место == null) {
            McFriend.LOGGER
               .info(
                  "Боря: своя шахта — мест входа, откуда дойду назад пешком, нет (клеток обхода {}): беру, как раньше, {}",
                  назад.size(),
                  безПравила == null ? "и так места нет" : безПравила.toShortString()
               );
            return безПравила;
         } else {
            if (!место.equals(безПравила)) {
               McFriend.LOGGER
                  .info(
                     "Боря: своя шахта — место входа {} вместо ближнего {}: от ближнего пешком назад не дойти",
                     место.toShortString(),
                     безПравила == null ? "—" : безПравила.toShortString()
                  );
            }

            return место;
         }
      }
   }

   private net.minecraft.core.BlockPos найтиМесто(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, Set<Long> назад) {
      int[] счёт = new int[НЕ_ВХОД.length];
      net.minecraft.core.BlockPos место = this.найтиМесто(who, мир, true, счёт, назад);
      if (место != null) {
         return место;
      } else {
         int[] проще = new int[НЕ_ВХОД.length];
         место = this.найтиМесто(who, мир, false, проще, назад);
         McFriend.LOGGER
            .info(
               "Боря: своя шахта — хорошего места для входа нет ({}); {}",
               почемуНет(счёт),
               место == null ? "и попроще нет (" + почемуНет(проще) + ")" : "беру попроще, на сыпучем или под листвой: " + место.toShortString()
            );
         return место;
      }
   }

   private boolean назадСчитан(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта.Поход п) {
      if (this.назадПоход == п.начат && this.назадГотов) {
         return true;
      } else {
         HomeMemory.Дом дом = who.дом().дом();
         net.minecraft.core.BlockPos я = who.blockPosition();
         int cx = дом != null ? (int)Math.floor(дом.x()) : я.getX();
         int cz = дом != null ? (int)Math.floor(дом.z()) : я.getZ();
         int размах = (дом != null ? 96 : 24) + 8;
         double рост = who.getBbHeight();
         if (this.назадПоход != п.начат || this.назадОчередь == null) {
            this.назадПоход = п.начат;
            this.назадГотов = false;
            this.назадТиков = 0;
            this.назад = new HashSet<>();
            this.назадОчередь = new ArrayDeque<>();
            if (Terrain.standable(мир, я, рост) && this.назад.add(я.asLong())) {
               this.назадОчередь.add(я);
            }

            for (int dx = -4; дом != null && dx <= 4; dx++) {
               for (int dz = -4; dz <= 4; dz++) {
                  for (int dy = -1; dy <= 1; dy++) {
                     net.minecraft.core.BlockPos к = net.minecraft.core.BlockPos.containing(дом.x() + dx, дом.низ() + dy, дом.z() + dz);
                     if (Math.hypot(к.getX() + 0.5 - дом.x(), к.getZ() + 0.5 - дом.z()) <= 3.5
                        && мир.hasChunkAt(к)
                        && !Terrain.wet(мир, к)
                        && Terrain.standable(мир, к, рост)
                        && this.назад.add(к.asLong())) {
                        this.назадОчередь.add(к);
                     }
                  }
               }
            }
         }

         ArrayDeque<net.minecraft.core.BlockPos> очередь = this.назадОчередь;
         Set<Long> были = this.назад;
         int взято = 0;
         this.назадТиков++;

         while (!очередь.isEmpty() && были.size() < 40000 && взято++ < 500) {
            net.minecraft.core.BlockPos сюда = очередь.poll();

            for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.Plane.HORIZONTAL) {
               for (int dyx : НАЗАД_ШАГИ) {
                  net.minecraft.core.BlockPos оттуда = сюда.relative(сторона).above(dyx);
                  if (Math.abs(оттуда.getX() - cx) <= размах
                     && Math.abs(оттуда.getZ() - cz) <= размах
                     && !были.contains(оттуда.asLong())
                     && мир.hasChunkAt(оттуда)
                     && !Terrain.wet(мир, оттуда)
                     && Terrain.standable(мир, оттуда, рост)) {
                     boolean пусто = true;

                     for (int y = 2; y <= dyx + 1 && пусто; y++) {
                        net.minecraft.core.BlockPos над = сюда.above(y);
                        пусто = мир.getBlockState(над).getCollisionShape(мир, над).isEmpty();
                     }

                     if (пусто) {
                        были.add(оттуда.asLong());
                        очередь.add(оттуда);
                     }
                  }
               }
            }
         }

         if (!очередь.isEmpty() && были.size() < 40000) {
            return false;
         } else {
            McFriend.LOGGER
               .info(
                  "Боря: своя шахта — откуда дойду назад пешком: клеток {}{}, сосчитано за {} тиков",
                  new Object[]{были.size(), очередь.isEmpty() ? "" : " (больше не считаю)", this.назадТиков}
               );
            this.назадГотов = true;
            this.назадОчередь = null;
            return true;
         }
      }
   }

   private static String почемуНет(int[] счёт) {
      StringBuilder с = new StringBuilder();

      for (int i = 1; i < счёт.length; i++) {
         if (счёт[i] > 0) {
            с.append(с.length() == 0 ? "" : ", ").append(НЕ_ВХОД[i]).append(' ').append(счёт[i]);
         }
      }

      return с.length() == 0 ? "клеток в кольце нет" : "клеток: " + с;
   }

   private net.minecraft.core.BlockPos найтиМесто(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, boolean строго, int[] счёт, Set<Long> назад) {
      HomeMemory.Дом дом = who.дом().дом();
      net.minecraft.core.BlockPos я = who.blockPosition();
      int cx = дом != null ? (int)Math.floor(дом.x()) : я.getX();
      int cz = дом != null ? (int)Math.floor(дом.z()) : я.getZ();
      int размах = дом != null ? 96 : 24;
      net.minecraft.core.BlockPos лучшее = null;
      double лучше = Double.MAX_VALUE;
      net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();

      for (int dx = -размах; dx <= размах; dx += 2) {
         for (int dz = -размах; dz <= размах; dz += 2) {
            int x = cx + dx;
            int z = cz + dz;
            p.set(x, я.getY(), z);
            if (дом != null) {
               double край = ЗапасБлоков.отКраяДома(дом, x + 0.5, z + 0.5);
               if (край < 36.0 || край > 64.0) {
                  continue;
               }
            } else {
               double даль = Math.hypot(dx, dz);
               if (даль < 6.0 || даль > 24.0) {
                  continue;
               }
            }

            if (!мир.isLoaded(p)) {
               счёт[9]++;
            } else {
               int y = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
               p.set(x, y, z);
               double дальx = p.distSqr(я);
               if (!(дальx >= лучше)) {
                  if (this.плохиеМеста.contains(p.asLong())) {
                     счёт[7]++;
                  } else {
                     boolean тотЖеБерег = false;

                     for (net.minecraft.core.BlockPos н : this.неДойти) {
                        if (Math.hypot(н.getX() - x, н.getZ() - z) < 12.0) {
                           тотЖеБерег = true;
                           break;
                        }
                     }

                     if (тотЖеБерег) {
                        счёт[8]++;
                     } else {
                        int почему = вход(мир, who, p, строго);
                        if (почему != 0) {
                           счёт[почему]++;
                        } else if (назад != null && !назад.contains(p.asLong())) {
                           счёт[10]++;
                        } else {
                           лучшее = p.immutable();
                           лучше = дальx;
                        }
                     }
                  }
               }
            }
         }
      }

      return лучшее;
   }

   private static int вход(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, net.minecraft.core.BlockPos ноги, boolean строго) {
      net.minecraft.core.BlockPos пол = ноги.below();
      net.minecraft.world.level.block.state.BlockState земля = мир.getBlockState(пол);
      boolean природное = Terrain.natural(земля)
         || земля.is(net.minecraft.tags.BlockTags.TERRACOTTA)
         || земля.is(net.minecraft.world.level.block.Blocks.SANDSTONE)
         || земля.is(net.minecraft.world.level.block.Blocks.RED_SANDSTONE);
      if (природное && земля.isFaceSturdy(мир, пол, net.minecraft.core.Direction.UP) && !земля.is(net.minecraft.tags.BlockTags.LEAVES)) {
         if (строго && земля.getBlock() instanceof net.minecraft.world.level.block.FallingBlock) {
            return 2;
         } else if (строго && !мир.canSeeSky(ноги)) {
            return 3;
         } else if (!Terrain.standable(мир, ноги, who.getBbHeight())) {
            return 4;
         } else if (Placed.of(мир).естьРядом(ноги, 3)) {
            return 5;
         } else {
            for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(ноги.offset(-4, -3, -4), ноги.offset(4, 1, 4))) {
               if (!мир.getFluidState(к).isEmpty()) {
                  return 6;
               }
            }

            return 0;
         }
      } else {
         return 1;
      }
   }

   private void вниз(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      if (!ш.есть()) {
         п.шаг = СвояШахта.Шаг.МЕСТО;
      } else if (this.добывать(who, мир, ш, п)) {
         this.поЛестнице = false;
      } else if (this.вылазка != null) {
         this.поЛестнице = false;
         this.вылазка(who, мир, ш, п);
      } else {
         int я = ш.гдеЯ(who);
         int этаж = this.наЭтаже >= 0 ? this.наЭтаже : (я < 0 ? ш.этажГде(who) : -1);
         if (этаж >= 0 && this.этаж(who, мир, ш, п, этаж, я)) {
            this.поЛестнице = false;
         } else if (я < 0) {
            this.сорвался(who);
            if (this.кЛестнице(who, мир, ш)) {
               this.домой(who, мир, ш, п, "до шахты не дойти");
            }
         } else {
            this.выбираюсь = false;
            this.кСтупени = null;
            if (я != this.осмотрелНа) {
               this.осмотрелНа = я;
               if (this.вПещеру(who, мир, ш, п)) {
                  return;
               }
            }

            net.minecraft.core.BlockPos ступень = ш.ступени().get(я);
            int пояс = СвояШахта.пояс(ступень.getY());
            п.перенестиВниз(пояс);
            boolean конец = я == ш.ступени().size() - 1 && (ступень.getY() <= -58 || this.упёрлась);
            if (п.надо(пояс) && (СвояШахта.высотаЭтажа(пояс, ступень.getY()) || конец)) {
               СвояШахта.Этаж э = ш.этаж(пояс);
               boolean новый = !э.начат()
                  ? ступень.getY() == СвояШахта.ЭТАЖИ[пояс] || конец
                  : !э.площадка().equals(ступень)
                     && э.следующий() == null
                     && (пояс == 2 ? ступень.getY() > э.площадка().getY() : ступень.getY() < э.площадка().getY());
               if (новый) {
                  int вдоль = я > 0 ? Трасса.сторона(ш.ступени().get(я - 1), ступень) : 0;
                  ш.начатьЭтаж(пояс, ступень, Math.max(0, вдоль));
                  this.этажПройден[пояс] = false;
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — начинаю этаж пояса {} на высоте {} от площадки {}",
                        new Object[]{пояс + 1, ступень.getY(), ступень.toShortString()}
                     );
               }

               if (э.начат() && э.площадка().equals(ступень) && !this.этажПройден[пояс]) {
                  if (э.следующий() != null) {
                     this.наЭтаже = пояс;
                     this.пустых = 0;
                     return;
                  }

                  this.этажПройден[пояс] = true;
               }
            }

            int низ = ш.ступени().size() - 1;
            if (я < низ) {
               if (я > this.дошёлДо) {
                  this.дошёлДо = я;
                  this.срывов = 0;
                  this.дело(who);
               }

               if (!this.чинить(who, мир, ш, п, я, я + 1)) {
                  this.что = "спускается";
                  this.поЛестнице = true;
                  this.идти(who, ш.ступени().get(Math.min(низ, я + 6)), this.срывов < 2);
                  if (this.неДошёл >= 6 || this.срывов >= 6) {
                     this.домой(who, мир, ш, п, "лестницу завалило");
                  }
               }
            } else if (ш.низ().getY() > -58 && !this.упёрлась) {
               this.копатьСтупень(who, мир, ш, п);
            } else {
               int последний = СвояШахта.пояс(ш.низ().getY());
               СвояШахта.Этаж нижний = ш.этаж(последний);
               if (п.надо(последний) && нижний.начат() && нижний.следующий() == null) {
                  int выше = нижний.площадка().getY() + 5;
                  int к = -1;

                  for (int i = ш.ступени().size() - 1; i >= 0 && СвояШахта.пояс(выше) == последний && выше <= ш.низ().getY() + 20; i--) {
                     if (ш.ступени().get(i).getY() == выше) {
                        к = i;
                        break;
                     }
                  }

                  if (к >= 0) {
                     this.что = "поднимается на этаж выше";
                     this.идти(who, ш.ступени().get(к), true);
                     return;
                  }
               }

               this.домой(who, мир, ш, п, this.упёрлась ? "лестница упёрлась" : "дно");
            }
         }
      }
   }

   private boolean вПещеру(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      net.minecraft.core.BlockPos я = who.blockPosition();
      if (я.equals(this.окноСмотрел) || !п.надо(СвояШахта.пояс(я.getY())) || !ш.место(я) || !Where.подЗемлёй(мир, я)) {
         return false;
      } else if (!БЕЗ_МНОГО_ЗЛЫХ && ЗлойВШахте.многоЗлых(who, мир) != null) {
         return false;
      } else {
         this.окноСмотрел = я.immutable();
         net.minecraft.core.BlockPos куда = Вылазка.дальше(мир, who, ш, я, this.дошёл, true);
         if (куда == null) {
            return false;
         } else {
            this.вылазка = new Вылазка(я, who.tickCount);
            this.вылазка.путь.add(куда);
            this.неДошёл = 0;
            this.осмотрелТут = null;
            McFriend.LOGGER
               .info("Боря: своя шахта — из {} виден проход в пещеру, где я не был: загляну (первая точка {})", я.toShortString(), куда.toShortString());
            return true;
         }
      }
   }

   private void вылазка(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      Вылазка в = this.вылазка;
      net.minecraft.core.BlockPos я = who.blockPosition();
      if (!в.назад) {
         String хватит = !п.надо(СвояШахта.пояс(в.окно.getY()))
            ? "доля пояса набрана"
            : (who.tickCount - в.начал > 3600 ? "три минуты прошли" : (в.длина() > 48.0 ? "далеко от шахты" : null));
         if (хватит != null) {
            McFriend.LOGGER
               .info("Боря: своя шахта — из пещеры назад ({}); точек пути {}, руды {} из {}", new Object[]{хватит, в.путь.size(), п.всего(), п.норма});
            в.назад = true;
         }
      }

      this.что = в.назад ? "возвращается из пещеры" : "осматривает пещеру";
      net.minecraft.core.BlockPos цель = в.путь.isEmpty() ? в.окно : в.путь.get(в.путь.size() - 1);
      boolean тут = Math.abs(я.getY() - цель.getY()) <= 1 && who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(цель)) <= 1.6900000000000002;
      if (!тут) {
         this.идти(who, цель, true);
         if (this.неДошёл >= 3) {
            this.неДошёл = 0;
            this.иду = null;
            if (в.путь.isEmpty()) {
               McFriend.LOGGER.info("Боря: своя шахта — из пещеры к окну {} не пройти; я в {}", в.окно.toShortString(), я.toShortString());
               this.вылазка = null;
            } else {
               ш.крошка(в.путь.get(в.путь.size() - 1));
               в.путь.remove(в.путь.size() - 1);
            }
         }
      } else {
         this.неДошёл = 0;
         if (в.путь.isEmpty()) {
            McFriend.LOGGER.info("Боря: своя шахта — вернулся из пещеры в свой ход {}; руды {} из {}", new Object[]{в.окно.toShortString(), п.всего(), п.норма});
            this.вылазка = null;
            this.осмотрелНа = -2;
            this.осмотрелТут = null;
         } else if (в.назад) {
            ш.крошка(цель);
            в.путь.remove(в.путь.size() - 1);
         } else {
            ш.крошка(цель);
            this.дело(who);
            net.minecraft.core.BlockPos дальше = Вылазка.дальше(мир, who, ш, я, this.дошёл, false);
            if (дальше == null) {
               в.путь.remove(в.путь.size() - 1);
            } else {
               в.путь.add(дальше);
            }
         }
      }
   }

   private boolean кЛестнице(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш) {
      boolean наверху = Surface.outside(мир, who.blockPosition());
      if (this.выбираюсь && !наверху) {
         this.что = "выбирается наверх";
         if (!this.иду(who) && who.tickCount - this.послалВ >= 20) {
            who.пешком(false);
            if (who.выбратьсяНаверх()) {
               this.trip = who.trip();
               this.послалВ = who.tickCount;
            }
         }

         return false;
      } else {
         if (this.выбираюсь) {
            this.выбираюсь = false;
            this.неДошёл = 0;
            this.кСтупени = null;
         }

         if (this.кСтупени == null || !ш.место(this.кСтупени)) {
            int ближняя = наверху ? 0 : ш.ближняя(who);
            this.кСтупени = ш.ступени().get(ближняя);
            this.кСтупениВход = ближняя == 0;
         }

         this.что = this.кСтупениВход ? "идёт к своей шахте" : "возвращается на лестницу";
         this.идти(who, this.кСтупени, false);
         if (this.неДошёл >= 3) {
            this.кСтупени = null;
            if (наверху) {
               return true;
            }

            McFriend.LOGGER.info("Боря: своя шахта — до лестницы отсюда не дойти, выбираюсь наверх и пойду к входу; я в {}", who.blockPosition().toShortString());
            this.выбираюсь = true;
            this.неДошёл = 0;
            this.стоять(who);
         }

         return false;
      }
   }

   private boolean этаж(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п, int пояс, int наСтупени) {
      СвояШахта.Этаж э = ш.этаж(пояс);
      if (!э.начат()) {
         this.наЭтаже = -1;
         return false;
      } else {
         this.наЭтаже = пояс;
         net.minecraft.core.BlockPos я = who.blockPosition();
         if (!я.equals(this.осмотрелТут)) {
            this.осмотрелТут = я.immutable();
            if (this.вПещеру(who, мир, ш, п)) {
               return true;
            }
         }

         boolean нижеНекуда = пояс == СвояШахта.пояс(ш.низ().getY()) && (ш.низ().getY() <= -58 || this.упёрлась);
         if (this.пустых >= 100 && !this.этажПройден[пояс] && !нижеНекуда) {
            McFriend.LOGGER
               .info(
                  "Боря: своя шахта — этаж пояса {} не даёт нужной руды ({} блоков камня подряд): иду ниже; руды {} из {} ({}/{}/{})",
                  new Object[]{пояс + 1, this.пустых, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2]}
               );
            this.этажПройден[пояс] = true;
         }

         СвояШахта.Забой з = п.надо(пояс) && !this.этажПройден[пояс] ? э.следующий() : null;
         if (з == null) {
            this.этажПройден[пояс] = true;
            if (наСтупени >= 0) {
               this.наЭтаже = -1;
               this.неДошёл = 0;
               this.мостик = 0;
               McFriend.LOGGER
                  .info(
                     "Боря: своя шахта — с этажа {} вернулся на лестницу; руды {} из {} ({}/{}/{})",
                     new Object[]{пояс + 1, п.всего(), п.норма, п.добыто[0], п.добыто[1], п.добыто[2]}
                  );
               return false;
            } else {
               this.что = "возвращается на лестницу";
               this.идти(who, э.площадка(), true);
               return true;
            }
         } else {
            this.что = з.ветка() < 0 ? "копает коридор" : "копает ветку";
            if (я.equals(з.от()) || я.getY() == з.от().getY() && who.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(з.от())) <= 0.48999999999999994) {
               Placed твоё = Placed.of(мир);
               if (this.жарко(мир, з.к())) {
                  this.упёрся(э, з, "лава ближе трёх клеток");
                  return true;
               } else {
                  for (int i = 1; i >= 0; i--) {
                     net.minecraft.core.BlockPos к = з.к().above(i);
                     net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
                     if (!s.getFluidState().isEmpty()) {
                        this.упёрся(э, з, "вода или лава");
                        return true;
                     }

                     if (!Трасса.пусто(мир, к, s)) {
                        if (!Трасса.ломается(мир, who, ш, твоё, к, s)) {
                           this.упёрся(э, з, "нельзя ломать");
                           return true;
                        }

                        this.стоять(who);
                        if (ПодЗемлёй.руда(s) != null) {
                           this.бить(who, мир, п, к, s);
                        } else {
                           this.копнуть(who, мир, к, s);
                        }

                        return true;
                     }

                     if (Трасса.вредит(s)) {
                        this.упёрся(э, з, "опасное");
                        return true;
                     }
                  }

                  net.minecraft.core.BlockPos пол = з.к().below();
                  net.minecraft.world.level.block.state.BlockState подНогами = мир.getBlockState(пол);
                  if (!подНогами.getFluidState().isEmpty()) {
                     this.упёрся(э, з, "под ходом вода или лава");
                     return true;
                  } else if (!подНогами.isFaceSturdy(мир, пол, net.minecraft.core.Direction.UP)) {
                     if (!Трасса.пусто(мир, пол, подНогами)) {
                        this.упёрся(э, з, "под ходом не пол");
                        return true;
                     } else if (this.мостик >= 10) {
                        this.упёрся(э, з, "провал длиннее 10 блоков");
                        this.мостик = 0;
                        return true;
                     } else {
                        this.стоять(who);
                        if (!Burrow.поставить(who, мир, пол)) {
                           this.упёрся(э, з, "провал, а блоков нет");
                           return true;
                        } else {
                           this.мостик++;
                           this.подложил = true;
                           return true;
                        }
                     }
                  } else {
                     if (!this.подложил) {
                        this.мостик = 0;
                     }

                     this.подложил = false;
                     ш.прошёл(пояс, з);
                     this.дело(who);
                     return true;
                  }
               }
            } else {
               this.идти(who, з.от(), true);
               if (this.неДошёл >= 6) {
                  this.упёрся(э, з, "к забою не пройти");
               }

               return true;
            }
         }
      }
   }

   private boolean жарко(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos ноги) {
      if (!ноги.equals(this.жарДля)) {
         Heat жар = Heat.of(мир);
         this.жарДля = ноги.immutable();
         this.жарТам = Math.min(Трасса.жарПосле(мир, жар, ноги), Трасса.жарПосле(мир, жар, ноги.above())) <= 3;
      }

      return this.жарТам;
   }

   private void упёрся(СвояШахта.Этаж э, СвояШахта.Забой з, String почему) {
      McFriend.LOGGER.info("Боря: своя шахта — {} упёрся в {}: {}", new Object[]{з.ветка() < 0 ? "коридор" : "ветка", з.к().toShortString(), почему});
      э.упёрся(з);
      this.неДошёл = 0;
      this.иду = null;
   }

   private void копатьСтупень(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      net.minecraft.core.BlockPos низ = ш.низ();
      if (this.план.isEmpty()) {
         this.стоять(who);
         this.что = "думает, куда копать";
         if (this.поиск == null) {
            List<net.minecraft.core.BlockPos> ступени = ш.ступени();
            int сторона = ступени.size() >= 2 ? Трасса.сторона(ступени.get(ступени.size() - 2), низ) : -1;
            this.поиск = new Трасса(мир, who, ш, низ, сторона, -58);
         }

         if (!this.поиск.шаг(1000)) {
            return;
         }

         List<net.minecraft.core.BlockPos> путь = this.поиск.путь();
         int узлов = this.поиск.узлов();
         this.поиск = null;
         if (путь == null || путь.isEmpty()) {
            McFriend.LOGGER.info("Боря: своя шахта — от {} лестницу дальше не проложить (узлов {}): тут её конец", низ.toShortString(), узлов);
            this.упёрлась = true;
            this.осмотрелНа = -2;
            return;
         }

         this.безТрассы = 0;
         this.план.addAll(путь);
         McFriend.LOGGER
            .info(
               "Боря: своя шахта — трасса от {}: ещё ступеней {}, поворотов {}, узлов поиска {}",
               new Object[]{низ.toShortString(), путь.size(), повороты(низ, путь), узлов}
            );
      }

      net.minecraft.core.BlockPos след = this.план.peekFirst();
      if (Трасса.сторона(низ, след) >= 0 && след.getY() <= низ.getY() && низ.getY() - след.getY() <= 1) {
         this.что = "копает лестницу";
         switch (this.готовить(who, мир, ш, п, низ, след)) {
            case РАБОТАЮ:
               return;
            case НЕЛЬЗЯ:
               this.переложить(who, this.плохоГде, this.плохоПочему);
               return;
            default:
               ш.добавить(след);
               this.план.pollFirst();
               this.дело(who);
         }
      } else {
         this.план.clear();
      }
   }

   private static String вокруг(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, СвояШахта ш) {
      net.minecraft.core.BlockPos я = who.blockPosition();
      StringBuilder с = new StringBuilder("ноги ").append(я.toShortString()).append(", на земле ").append(who.onGround());

      for (int dy = 2; dy >= -2; dy--) {
         с.append(" | y").append(dy > 0 ? "+" : "").append(dy).append(":");

         for (int dz = -1; dz <= 1; dz++) {
            с.append(dz == -1 ? " " : " / ");

            for (int dx = -1; dx <= 1; dx++) {
               net.minecraft.core.BlockPos к = я.offset(dx, dy, dz);
               net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
               String имя = s.isAir() ? "." : net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
               с.append(dx == -1 ? "" : " ").append(ш.место(к) ? "(С)" : "").append(имя);
            }
         }
      }

      с.append(" | рядом:");
      int рядом = 0;

      for (net.minecraft.world.entity.Entity кто : мир.getEntities(who, who.getBoundingBox().inflate(2.0))) {
         с.append(' ').append(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(кто.getType()).getPath()).append('@').append(кто.blockPosition().toShortString());
         if (++рядом >= 8) {
            break;
         }
      }

      if (рядом == 0) {
         с.append(" никого");
      }

      if (who.getVehicle() != null) {
         с.append(" | сидит в ").append(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(who.getVehicle().getType()).getPath());
      }

      return с.toString();
   }

   private СамВШахту.Ступень нельзя(net.minecraft.core.BlockPos где, String почему) {
      this.плохоГде = где;
      this.плохоПочему = почему;
      return СамВШахту.Ступень.НЕЛЬЗЯ;
   }

   private СамВШахту.Ступень готовить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п, net.minecraft.core.BlockPos от, net.minecraft.core.BlockPos след) {
      return this.готовить(who, мир, ш, п, от, след, false);
   }

   private СамВШахту.Ступень готовить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п, net.minecraft.core.BlockPos от, net.minecraft.core.BlockPos след, boolean запас) {
      Placed твоё = Placed.of(мир);
      int выше = след.getY() >= от.getY() && !запас ? 1 : 2;
      if (this.жарко(мир, след)) {
         return this.нельзя(след, "лава ближе трёх клеток");
      } else {
         List<net.minecraft.core.BlockPos> клетки = new ArrayList<>(4);
         if (след.getY() > от.getY()) {
            клетки.add(от.above(2));
         }

         for (int i = выше; i >= 0; i--) {
            клетки.add(след.above(i));
         }

         for (net.minecraft.core.BlockPos к : клетки) {
            net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(к);
            if (!s.getFluidState().isEmpty()) {
               return this.нельзя(к, "вода или лава");
            }

            if (!Трасса.пусто(мир, к, s)) {
               if (!Трасса.ломается(мир, who, ш, твоё, к, s, this.лазКопает)) {
                  return this.нельзя(к, "нельзя ломать");
               }

               this.стоять(who);
               if (ПодЗемлёй.руда(s) != null) {
                  this.бить(who, мир, п, к, s);
               } else {
                  this.копнуть(who, мир, к, s);
               }

               return СамВШахту.Ступень.РАБОТАЮ;
            }

            if (Трасса.вредит(s)) {
               return this.нельзя(к, "опасное");
            }
         }

         net.minecraft.core.BlockPos верх = след.above(выше);
         if (!мир.getEntitiesOfClass(
               net.minecraft.world.entity.item.FallingBlockEntity.class,
               new net.minecraft.world.phys.AABB(
                  след.getX(),
                  след.getY(),
                  след.getZ(),
                  след.getX() + 1.0,
                  след.getY() + 16.0,
                  след.getZ() + 1.0
               )
            )
            .isEmpty()) {
            this.стоять(who);
            return СамВШахту.Ступень.РАБОТАЮ;
         } else {
            net.minecraft.core.BlockPos над = верх.above();
            net.minecraft.world.level.block.state.BlockState сверху = мир.getBlockState(над);
            if (сверху.getBlock() instanceof net.minecraft.world.level.block.FallingBlock
               && net.minecraft.world.level.block.FallingBlock.isFree(мир.getBlockState(верх))
               && Трасса.ломается(мир, who, ш, твоё, над, сверху, this.лазКопает)) {
               this.стоять(who);
               this.копнуть(who, мир, над, сверху);
               return СамВШахту.Ступень.РАБОТАЮ;
            } else {
               net.minecraft.core.BlockPos пол = след.below();
               net.minecraft.world.level.block.state.BlockState подНогами = мир.getBlockState(пол);
               if (!подНогами.getFluidState().isEmpty()) {
                  return this.нельзя(пол, "под ступенью вода или лава");
               } else if (!подНогами.isFaceSturdy(мир, пол, net.minecraft.core.Direction.UP)) {
                  if (!Трасса.пусто(мир, пол, подНогами)) {
                     return this.нельзя(пол, "под ступенью не пол");
                  } else if (who.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(пол)) && !БЕЗ_СТОРОЖА_ПОДЪЁМА) {
                     if (!who.blockPosition().equals(от) && !who.гдеСтоит().equals(от)) {
                        this.идти(who, от, true);
                     } else {
                        if (!who.blockPosition().equals(от) && !от.equals(this.крайСказал)) {
                           this.крайСказал = от;
                           McFriend.LOGGER
                              .info(
                                 "Боря: своя шахта — стою на краю своей ступени {}, серединой над {}: встаю на середину",
                                 от.toShortString(),
                                 who.blockPosition().toShortString()
                              );
                        }

                        this.стоять(who);
                        net.minecraft.world.phys.Vec3 v = who.getDeltaMovement();
                        who.setDeltaMovement(0.0, v.y, 0.0);
                        who.snapTo(от.getX() + 0.5, who.getY(), от.getZ() + 0.5, who.getYRot(), who.getXRot());
                     }

                     return СамВШахту.Ступень.РАБОТАЮ;
                  } else {
                     this.стоять(who);
                     if (БЕЗ_СТОРОЖА_ПОДЪЁМА && who.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(пол))) {
                        if (who.blockPosition().equals(от)) {
                           net.minecraft.world.phys.Vec3 v = who.getDeltaMovement();
                           who.setDeltaMovement(0.0, v.y, 0.0);
                           who.snapTo(от.getX() + 0.5, who.getY(), от.getZ() + 0.5, who.getYRot(), who.getXRot());
                        } else {
                           this.идти(who, от, true);
                        }

                        return СамВШахту.Ступень.РАБОТАЮ;
                     } else {
                        if (!Burrow.поставить(who, мир, пол)) {
                           McFriend.LOGGER.info("Боря: своя шахта — под ступень {} нечего подложить", след.toShortString());
                           this.домой(who, мир, ш, п, "нет блоков");
                        }

                        return СамВШахту.Ступень.РАБОТАЮ;
                     }
                  }
               } else {
                  return СамВШахту.Ступень.ГОТОВА;
               }
            }
         }
      }
   }

   private boolean чинить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п, int от, int к) {
      net.minecraft.core.BlockPos тут = ш.ступени().get(от);
      net.minecraft.core.BlockPos след = ш.ступени().get(к);
      if (!who.blockPosition().closerThan(тут, 1.5)) {
         return false;
      } else {
         switch (this.готовить(who, мир, ш, п, тут, след)) {
            case РАБОТАЮ:
               if (!след.equals(this.чиню)) {
                  this.чиню = след;
                  McFriend.LOGGER.info("Боря: своя шахта — ступень {} не пройти: чиню её; я на ступени {}", след.toShortString(), тут.toShortString());
               }

               this.что = "чинит лестницу";
               return true;
            case НЕЛЬЗЯ:
               if (!след.equals(this.неЧинится)) {
                  this.неЧинится = след;
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — ступень {} не починить: {} в {}", new Object[]{след.toShortString(), this.плохоПочему, this.плохоГде.toShortString()}
                     );
               }

               return false;
            default:
               return false;
         }
      }
   }

   private void сорвался(BoryaEntity who) {
      if (this.поЛестнице) {
         this.поЛестнице = false;
         this.срывов++;
         McFriend.LOGGER.info("Боря: своя шахта — сошёл с лестницы, не дойдя ({} раз подряд); я в {}", this.срывов, who.blockPosition().toShortString());
      }
   }

   private void переложить(BoryaEntity who, net.minecraft.core.BlockPos где, String почему) {
      McFriend.LOGGER.info("Боря: своя шахта — ступень не выкопать, {} в {}: ищу трассу заново", почему, где.toShortString());
      this.план.clear();
   }

   private boolean добывать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      if (безДобычиНаСтенде) {
         return false;
      } else {
         Кирка к = who.кирка();
         if (this.добыча == null && this.чинитьПол(who, мир, ш)) {
            return true;
         } else {
            if (this.добыча == null) {
               net.minecraft.core.BlockPos я = who.blockPosition();
               if (ш.место(я) || this.вылазка != null && this.дошёл.contains(я)) {
                  к.самОт = я.immutable();
               }

               if (к.самОт == null) {
                  return false;
               }

               if (к.жила != null) {
                  if (!к.докопать(мир, who)) {
                     к.бросить(мир, "докапывать нельзя");
                  } else if (!рядом(к.жила, к.самОт)) {
                     к.докопал(мир);
                  }
               }

               net.minecraft.core.BlockPos начало = к.жила != null ? null : к.найти(мир, who);
               if (!БЕЗ_МНОГО_ЗЛЫХ && (к.жила != null || начало != null) && ЗлойВШахте.многоЗлых(who, мир) != null) {
                  net.minecraft.core.BlockPos ближний = начало != null ? начало : к.следующий(мир, who, null);
                  if (ближний == null || !ближний.equals(this.рудаНеВзял)) {
                     this.рудаНеВзял = ближний == null ? null : ближний.immutable();
                     McFriend.LOGGER
                        .info(
                           "Боря: своя шахта — руда в {}, а злых рядом {}: не беру", ближний == null ? "—" : ближний.toShortString(), ЗлойВШахте.злыхРядом(who)
                        );
                  }

                  if (к.жила != null) {
                     к.бросить(мир, "рядом злые");
                  } else if (ближний != null) {
                     к.недостать(мир, ближний);
                  }

                  return false;
               }

               boolean злыеЕсть = (к.жила != null || начало != null) && ЗлойВШахте.злойУ(who, who.blockPosition(), 32.0) != null;
               if ((!ш.опасные().isEmpty() || злыеЕсть) && (к.жила != null || начало != null)) {
                  net.minecraft.core.BlockPos ближнийx = начало != null ? начало : к.следующий(мир, who, null);
                  net.minecraft.world.entity.Mob злой = ближнийx != null && злыеЕсть ? ЗлойВШахте.злойУ(who, ближнийx, 10.0) : null;
                  if (ближнийx != null && (злой != null || ш.опасноБлиже(ближнийx, 10.0))) {
                     McFriend.LOGGER
                        .info(
                           "Боря: своя шахта — руда в {} у {}: не беру",
                           ближнийx.toShortString(),
                           злой != null
                              ? "злого (" + злой.getType().getDescription().getString() + " в " + злой.blockPosition().toShortString() + ")"
                              : "опасного места"
                        );
                     if (к.жила != null) {
                        к.бросить(мир, злой != null ? "рядом злой" : "у опасного места");
                     } else {
                        к.недостать(мир, ближнийx);
                     }

                     return false;
                  }
               }

               if (к.жила == null && начало == null) {
                  return false;
               }

               this.стоять(who);
               this.добыча = new Добывает();
               this.добыча.begin(who);
               this.добычаЖила = к.жила;
               this.добычаС = who.tickCount;
               this.добычаБыло = к.жила == null ? 0 : к.жила.добыто;
               if (this.добычаЖила != null) {
                  net.minecraft.core.BlockPos где = начало != null ? начало : к.следующий(мир, who, null);
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — вижу руду: {} в {}, жила {} бл; я в {}, смотрю от {}{}",
                        new Object[]{
                           this.добычаЖила.какая.метка,
                           где == null ? "—" : где.toShortString(),
                           this.добычаЖила.блоки.size(),
                           я.toShortString(),
                           к.самОт.toShortString(),
                           начало == null ? " (докапываю прежнюю, осталось " + к.осталось(мир) + ")" : ""
                        }
                     );
               }
            }

            if (Лишнее.забит(who) && Лишнее.выкинуть(who).isEmpty()) {
               п.бросил = "мешок полон";
               this.кончитьДобычу(who, мир, п, "мешок полон");
               return true;
            } else {
               int было = п.всего();
               this.добыча.tick(who);
               this.что = this.добыча.doing();
               this.дело(who);
               if (п.всего() > было) {
                  this.пустых = 0;
               }

               if (this.добыча.done(who)) {
                  this.кончитьДобычу(who, мир, п, null);
               } else if (who.tickCount - this.добычаС > 4800) {
                  this.кончитьДобычу(who, мир, п, "долго");
               }

               return true;
            }
         }
      }
   }

   private boolean чинитьПол(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш) {
      Кирка к = who.кирка();
      if (к.полВыбит.isEmpty()) {
         this.полС = -1;
         return false;
      } else {
         к.полВыбит.removeIf(пx -> мир.getBlockState(пx).isFaceSturdy(мир, пx, net.minecraft.core.Direction.UP));
         if (к.полВыбит.isEmpty()) {
            this.полС = -1;
            return false;
         } else {
            if (this.полС < 0) {
               this.полС = who.tickCount;
               McFriend.LOGGER.info("Боря: своя шахта — чиню пол своего хода: выбито {} бл, я в {}", к.полВыбит.size(), who.blockPosition().toShortString());
            }

            if (who.tickCount - this.полС > 1200) {
               McFriend.LOGGER
                  .info(
                     "Боря: своя шахта — пол своего хода за {} с не починил, оставляю: {} бл, я в {}",
                     new Object[]{60, к.полВыбит.size(), who.blockPosition().toShortString()}
                  );
               к.полВыбит.clear();
               this.полС = -1;
               this.стоять(who);
               return false;
            } else {
               this.что = "чинит свой ход";
               this.дело(who);
               net.minecraft.core.BlockPos я = Кирка.гдеСтоит(мир, who);
               if (who.onGround() && ш.место(я) && !к.полВыбит.contains(я.below())) {
                  net.minecraft.world.phys.Vec3 глаза = who.getEyePosition();

                  for (net.minecraft.core.BlockPos п : к.полВыбит) {
                     net.minecraft.world.phys.AABB клетка = new net.minecraft.world.phys.AABB(п);
                     if (!(клетка.distanceToSqr(глаза) > 20.25) && !who.getBoundingBox().intersects(клетка)) {
                        this.стоять(who);
                        if (who.tickCount - this.полСтавилВ < 8) {
                           return true;
                        }

                        net.minecraft.world.level.block.state.BlockState там = мир.getBlockState(п);
                        if (там.getFluidState().isEmpty() && Трасса.пусто(мир, п, там)) {
                           if (!Burrow.поставить(who, мир, п)) {
                              McFriend.LOGGER.info("Боря: своя шахта — выбитый пол в {} нечем заделать, оставляю {} бл", п.toShortString(), к.полВыбит.size());
                              к.полВыбит.clear();
                              this.полС = -1;
                              return false;
                           }

                           this.полСтавилВ = who.tickCount;
                           к.полВыбит.remove(п);
                           McFriend.LOGGER
                              .info(
                                 "Боря: своя шахта — поставил блок на место выбитого пола в {}, осталось {}; я в {}",
                                 new Object[]{п.toShortString(), к.полВыбит.size(), я.toShortString()}
                              );
                           return true;
                        }

                        McFriend.LOGGER.info("Боря: своя шахта — выбитый пол в {} не поставить: там {}", п.toShortString(), там.getBlock());
                        к.полВыбит.remove(п);
                        return true;
                     }
                  }
               }

               net.minecraft.core.BlockPos место = уДыры(who, мир, ш, к.полВыбит);
               if (место == null) {
                  McFriend.LOGGER.info("Боря: своя шахта — к выбитому полу не подойти, оставляю: {} бл, я в {}", к.полВыбит.size(), я.toShortString());
                  к.полВыбит.clear();
                  this.полС = -1;
                  return false;
               } else {
                  this.идти(who, место, false);
                  return true;
               }
            }
         }
      }
   }

   private static net.minecraft.core.BlockPos уДыры(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, Set<net.minecraft.core.BlockPos> дыры) {
      net.minecraft.core.BlockPos лучшая = null;
      double лучше = Double.MAX_VALUE;
      double рука = 16.0;
      net.minecraft.core.BlockPos я = who.blockPosition();

      for (net.minecraft.core.BlockPos п : дыры) {
         for (net.minecraft.core.BlockPos к : net.minecraft.core.BlockPos.betweenClosed(п.offset(-4, -3, -4), п.offset(4, 4, 4))) {
            if (ш.место(к) && !дыры.contains(к.below()) && !к.equals(п)) {
               double д = к.distSqr(я);
               if (!(д >= лучше) && !(new net.minecraft.world.phys.AABB(п).distanceToSqr(Кирка.глазаВ(who, к)) > рука) && Terrain.standable(мир, к, who.getBbHeight())) {
                  лучше = д;
                  лучшая = к.immutable();
               }
            }
         }
      }

      return лучшая;
   }

   private static boolean рядом(Кирка.Жила жила, net.minecraft.core.BlockPos от) {
      for (net.minecraft.core.BlockPos б : жила.блоки) {
         if (б.distSqr(от) <= 256.0) {
            return true;
         }
      }

      return false;
   }

   private void кончитьДобычу(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта.Поход п, String почему) {
      if (this.добыча != null) {
         Кирка к = who.кирка();
         Кирка.Жила жила = this.добычаЖила;
         if (почему != null && к.жила != null) {
            к.бросить(мир, почему);
         }

         this.добыча.end(who);
         this.добыча = null;
         this.добычаЖила = null;
         if (жила != null) {
            int[] счёт = Кирка.осталосьОткрыто(мир, who, жила);
            McFriend.LOGGER
               .info(
                  "Боря: своя шахта — с жилой всё ({}): взял {} из {} бл, осталось {}, открытых {} (у лавы или воды {}){}; в счёте похода {} из {}",
                  new Object[]{
                     жила.какая.метка,
                     жила.добыто - this.добычаБыло,
                     жила.блоки.size(),
                     счёт[0],
                     счёт[1],
                     счёт[2],
                     почему == null ? "" : " (" + почему + ")",
                     п.всего(),
                     п.норма
                  }
               );
            if (счёт[1] > 0) {
               int разобрано = 0;

               for (net.minecraft.core.BlockPos б : жила.блоки) {
                  if (разобрано >= 12) {
                     break;
                  }

                  if (Кирка.рудаЛи(мир, б, жила.какая) && Кирка.открыт(мир, б)) {
                     разобрано++;
                     McFriend.LOGGER
                        .info(
                           "Боря: своя шахта — остался открытый блок: {} в {}; я в {}: {}",
                           new Object[]{жила.какая.метка, б.toShortString(), who.blockPosition().toShortString(), Кирка.почемуОстался(мир, who, б)}
                        );
                  }
               }
            }
         }

         this.иду = null;
         this.неДошёл = 0;
         this.осмотрелНа = -2;
         this.осмотрелТут = null;
      }
   }

   static void вСчётПохода(BoryaEntity who, net.minecraft.core.BlockPos б, ПодЗемлёй.Руда какая) {
      СвояШахта.Поход п = who.свояШахта().поход();
      if (п != null) {
         int пояс = СвояШахта.пояс(б.getY());
         boolean вСчёт = п.вСчёт(пояс, какая);
         if (вСчёт) {
            п.выкопал(пояс, какая);
         }

         McFriend.LOGGER
            .info(
               "Боря: своя шахта — выкопал {} в {} (пояс {}: {} из {}{}); всего {} из {}",
               new Object[]{какая.метка, б.toShortString(), пояс + 1, п.добыто[пояс], п.доля[пояс], вСчёт ? "" : ", сверх счёта", п.всего(), п.норма}
            );
      }
   }

   private void бить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта.Поход п, net.minecraft.core.BlockPos б, net.minecraft.world.level.block.state.BlockState s) {
      if (!б.equals(this.бью)) {
         this.новыйУдар(who, мир, б);
      }
      Кирка к = who.кирка();
      к.другойКиркой = Кирка.хозяйкинаНеБерёт(who, s);
      who.инструментДля(s);
      к.другойКиркой = false;

      net.minecraft.world.item.ItemStack кирка = who.getMainHandItem();
      if (!кирка.isCorrectToolForDrops(s)) {
         this.бью = null;
      } else if (this.сделано == 0.0 && Лишнее.забит(who) && Лишнее.выкинуть(who).isEmpty()) {
         п.бросил = "мешок полон";
      } else if (this.удар(who, мир, б, s)) {
         Map<net.minecraft.world.item.Item, Integer> было = Кирка.рудноеУНего(who);
         net.minecraft.world.phys.Vec3 середина = net.minecraft.world.phys.Vec3.atCenterOf(б);
         int удача = MineProgress.удача();
         if (удача > 0 && who.getRandom().nextDouble() < Добывает.УДАЧА[удача]) {
            for (net.minecraft.world.item.ItemStack вещь : net.minecraft.world.level.block.Block.getDrops(s, мир, б, null, who, net.minecraft.world.item.ItemStack.EMPTY)) {
               net.minecraft.world.level.block.Block.popResource(мир, б, вещь);
            }

            мир.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, false, false, середина.x, середина.y, середина.z, 14, 0.45, 0.45, 0.45, 0.0);
         }

         мир.destroyBlock(б, true, who);
         who.подобрать(б);
         if (кирка.isDamageableItem()) {
            кирка.hurtAndBreak(1, who, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
         }

         for (Entry<net.minecraft.world.item.Item, Integer> е : Кирка.рудноеУНего(who).entrySet()) {
            int сколько = е.getValue() - было.getOrDefault(е.getKey(), 0);
            if (сколько > 0) {
               who.кирка().добыл(е.getKey(), сколько);
            }
         }

         ПодЗемлёй.Руда какая = ПодЗемлёй.руда(s);
         int пояс = СвояШахта.пояс(б.getY());
         boolean вСчёт = п.вСчёт(пояс, какая);
         if (вСчёт) {
            п.выкопал(пояс, какая);
            this.пустых = 0;
         }

         MineProgress.добавитьОпыт(Добывает.вес(какая));
         McFriend.LOGGER
            .info(
               "Боря: своя шахта — выкопал {} в {} (пояс {}: {} из {}{}); всего {} из {}",
               new Object[]{какая.метка, б.toShortString(), пояс + 1, п.добыто[пояс], п.доля[пояс], вСчёт ? "" : ", сверх счёта", п.всего(), п.норма}
            );
      }
   }

   private void копнуть(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.state.BlockState s) {
      if (!где.equals(this.бью)) {
         this.новыйУдар(who, мир, где);
      }
      who.инструментДля(s);

      float твёрдость = s.getDestroySpeed(мир, где);
      if (this.удар(who, мир, где, s)) {
         if (this.наЭтаже >= 0) {
            this.пустых++;
         }

         boolean взять = блокДляСтройки(s) && Burrow.блоков(who) < 128 && !Лишнее.забит(who);
         мир.destroyBlock(где, взять, who);
         if (взять) {
            who.подобрать(где);
         }

         net.minecraft.world.item.ItemStack чем = who.getMainHandItem();
         if (твёрдость > 0.0F && чем.isDamageableItem() && ++this.камней % 4 == 0) {
            чем.hurtAndBreak(1, who, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
         }
      }
   }

   private static boolean блокДляСтройки(net.minecraft.world.level.block.state.BlockState s) {
      return s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
         || s.is(net.minecraft.world.level.block.Blocks.COBBLESTONE)
         || s.is(net.minecraft.world.level.block.Blocks.COBBLED_DEEPSLATE)
         || s.is(net.minecraft.world.level.block.Blocks.DIRT)
         || s.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
         || s.is(net.minecraft.world.level.block.Blocks.COARSE_DIRT);
   }

   private void новыйУдар(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      if (this.бью != null) {
         мир.destroyBlockProgress(who.getId(), this.бью, -1);
      }

      this.бью = где.immutable();
      this.сделано = 0.0;
      this.взмах = 0;
   }

   private boolean удар(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где, net.minecraft.world.level.block.state.BlockState s) {
      net.minecraft.world.phys.Vec3 середина = net.minecraft.world.phys.Vec3.atCenterOf(где);
      Gaze.глазами(who, середина);
      who.копаетДелом();
      if (this.взмах++ % 6 == 0) {
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
         net.minecraft.world.level.block.SoundType звук = s.getSoundType();
         мир.playSound(null, где, звук.getHitSound(), net.minecraft.sounds.SoundSource.BLOCKS, (звук.getVolume() + 1.0F) / 8.0F, звук.getPitch() * 0.5F);
         мир.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, s), false, false, середина.x, середина.y, середина.z, 6, 0.3, 0.3, 0.3, 0.02);
      }

      double тиков = Math.max(1.0, Breaking.ticksКакНаЗемле(мир, где, s, who));
      this.сделано += 1.0 / тиков;
      мир.destroyBlockProgress(who.getId(), где, Math.min(9, (int)(this.сделано * 10.0)));
      if (this.сделано < 1.0) {
         return false;
      } else {
         мир.destroyBlockProgress(who.getId(), где, -1);
         this.бью = null;
         this.сделано = 0.0;
         this.дело(who);
         return true;
      }
   }

   private void наверх(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      if (this.поСледам(who, мир, ш, п)) return;
      if (this.вылазка != null) {
         this.вылазка.назад = true;
         this.вылазка(who, мир, ш, п);
      } else {
         this.что = "поднимается из шахты";
         if (!ш.есть()) {
            п.шаг = СвояШахта.Шаг.ОТДАТЬ;
         } else {
            int я = ш.гдеЯ(who);
            if (я != 0 && (!Surface.outside(мир, who.blockPosition()) || !who.blockPosition().closerThan(ш.вход(), 6.0))) {
               if (this.выбираюсь || this.добыча != null || !this.чинитьПол(who, мир, ш)) {
                  if (this.выбираюсь) {
                     net.minecraft.core.BlockPos тут = who.blockPosition();
                     boolean небо = WalkerEntity.выбрался(мир, тут);
                     int земля = небо ? Where.рельеф(мир, тут.getX(), тут.getZ(), net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG) : 0;
                     boolean наЗемле = небо && (НАВЕРХУ_ПО_СТАРОМУ || земля - who.getY() <= 0.5);
                     if (наЗемле || !this.лазом(who, мир, ш, п)) {
                        boolean лезет = this.иду(who);
                        if (небо) {
                           int доЗемли = земля - тут.getY();
                           if (!наЗемле && лезет) {
                              if (!this.ямуСказал) {
                                 this.ямуСказал = true;
                                 McFriend.LOGGER
                                    .info(
                                       "Боря: своя шахта — над головой небо, а лаз не докопан (до земли {} бл): лезу дальше; я в {}",
                                       доЗемли,
                                       тут.toShortString()
                                    );
                              }
                           } else {
                              net.minecraft.core.BlockPos край = !наЗемле && this.кКраюСтоит < 5 ? край(мир, тут) : null;
                              if (край == null) {
                                 п.шаг = СвояШахта.Шаг.ОТДАТЬ;
                                 this.выбираюсь = false;
                                 this.кКраюОткуда = null;
                                 this.кКраюСтоит = 0;
                                 this.ямуСказал = false;
                                 McFriend.LOGGER
                                    .info(
                                       "Боря: своя шахта — выбрался наверх не по лестнице, в {}; до земли тут {} бл, ходок {}{}",
                                       new Object[]{
                                          тут.toShortString(), Math.max(0, доЗемли), лезет ? "ещё лез" : "встал", наЗемле ? "" : ", края рядом нет или не взять"
                                       }
                                    );
                              } else {
                                 if (who.tickCount - this.послалВ >= 20) {
                                    who.пешком(false);
                                    this.кКраюСтоит = тут.equals(this.кКраюОткуда) ? this.кКраюСтоит + 1 : 0;
                                    this.кКраюОткуда = тут;
                                    if (who.выбратьсяНаверх(край)) {
                                       this.trip = who.trip();
                                       this.послалВ = who.tickCount;
                                       McFriend.LOGGER
                                          .info(
                                             "Боря: своя шахта — лаз не докопан: над головой небо, а до земли {} бл — долезаю до края {}; я в {}, раз с этого места {}",
                                             new Object[]{доЗемли, край.toShortString(), тут.toShortString(), this.кКраюСтоит + 1}
                                          );
                                    }
                                 }
                              }
                           }
                        } else {
                           this.кКраюОткуда = null;
                           this.кКраюСтоит = 0;
                           this.ямуСказал = false;
                           if (!лезет && who.tickCount - this.послалВ >= 20) {
                              who.пешком(false);
                              if (who.выбратьсяНаверх()) {
                                 this.trip = who.trip();
                                 this.послалВ = who.tickCount;
                              }
                           }
                        }
                     }
                  } else {
                     int этаж = я < 0 ? ш.этажГде(who) : -1;
                     if (этаж >= 0 && ш.этаж(этаж).начат()) {
                        this.поЛестнице = false;
                        this.идти(who, ш.этаж(этаж).площадка(), true);
                     } else if (я < 0) {
                        this.сорвался(who);
                        if (this.кСтупени == null || !ш.место(this.кСтупени)) {
                           this.кСтупени = ближняяЦелая(who, мир, ш);
                        }

                        this.идти(who, this.кСтупени, false);
                     } else {
                        this.кСтупени = null;
                        if (this.дошёлДо < 0 || я < this.дошёлДо) {
                           this.дошёлДо = я;
                           this.срывов = 0;
                        }

                        if (я < this.вышеВсего) {
                           this.вышеВсего = я;
                           this.безПодъёма = 0;
                        }

                        if (!БЕЗ_СТОРОЖА_ПОДЪЁМА && ++this.безПодъёма > 600) {
                           McFriend.LOGGER
                              .info(
                                 "Боря: своя шахта — {} с иду по своей лестнице, а выше ступени {} не поднялся: выбираюсь сам; я в {}",
                                 new Object[]{30, this.вышеВсего, who.blockPosition().toShortString()}
                              );
                           McFriend.LOGGER.info("Боря: своя шахта — что вокруг (сторож подъёма): {}", вокруг(мир, who, ш));
                           this.безПодъёма = 0;
                           this.выбираюсь = true;
                           this.кСтупени = null;
                           this.неДошёл = 0;
                           this.срывов = 0;
                           this.поЛестнице = false;
                           this.стоять(who);
                           return;
                        }

                        if (this.чинить(who, мир, ш, п, я, я - 1)) {
                           return;
                        }

                        this.поЛестнице = true;
                        this.идти(who, ш.ступени().get(Math.max(0, я - 6)), this.срывов < 2);
                     }

                     if (this.неДошёл >= (я < 0 && этаж < 0 ? 3 : 6) || this.срывов >= 6) {
                        McFriend.LOGGER.info("Боря: своя шахта — по лестнице наверх не пройти, выбираюсь сам; я в {}", who.blockPosition().toShortString());
                        McFriend.LOGGER.info("Боря: своя шахта — что вокруг (не пройти): {}", вокруг(мир, who, ш));
                        this.выбираюсь = true;
                        this.кСтупени = null;
                        this.неДошёл = 0;
                        this.срывов = 0;
                        this.поЛестнице = false;
                        this.стоять(who);
                     }
                  }
               }
            } else {
               п.шаг = СвояШахта.Шаг.ОТДАТЬ;
               this.выбираюсь = false;
               McFriend.LOGGER.info("Боря: своя шахта — вышел наверх в {}", who.blockPosition().toShortString());
            }
         }
      }
   }

   private boolean лазом(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      if (this.безЛаза) {
         return false;
      } else {
         net.minecraft.core.BlockPos тут = who.blockPosition();
         if (who.tickCount - this.ходыВ >= 40) {
            this.ходыВ = who.tickCount;
            ЗлойВШахте.ходЗлых(who, мир, this.камня);
         }

         if (this.лаз.isEmpty() && this.лазПоиск == null) {
            if (!ЗлойВШахте.ходыЕсть()) {
               this.камня = 2;
               this.лазСбоев = 0;
               return false;
            }

            this.стоять(who);
            if (who.tickCount < this.лазНеРаньше) {
               this.что = "ждёт в укрытии";
               return true;
            }

            this.ходыВ = who.tickCount;
            ЗлойВШахте.ходЗлых(who, мир, this.камня);
            if (!ЗлойВШахте.ходыЕсть()) {
               return false;
            }

            this.лазПоиск = ЗлойВШахте.лаз(who, мир);
         }

         if (this.лазПоиск != null) {
            this.что = "думает, куда копать";
            if (!this.лазПоиск.шаг(1000)) {
               return true;
            }

            List<net.minecraft.core.BlockPos> путь = this.лазПоиск.путь();
            int узлов = this.лазПоиск.узлов();
            boolean доЗемли = this.лазПоиск.доЗемли();
            this.лазПоиск = null;
            if (путь == null || путь.isEmpty()) {
               if (this.камня > 1) {
                  this.камня = 1;
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — лаза наверх с двумя блоками камня до хода злых нет (узлов {}): тесно, держу один блок; я в {}",
                        узлов,
                        тут.toShortString()
                     );
                  return true;
               } else {
                  this.камня = 2;
                  if (++this.лазаНет >= 3) {
                     this.безЛаза = true;
                     ш.запретить(Set.of());
                     McFriend.LOGGER
                        .info(
                           "Боря: своя шахта — лаза наверх в обход хода злых нет третий раз подряд (узлов {}): выбираюсь напрямик, как умеет ходок; я в {}",
                           узлов,
                           тут.toShortString()
                        );
                     return false;
                  } else {
                     this.лазНеРаньше = who.tickCount + 200;
                     McFriend.LOGGER
                        .info(
                           "Боря: своя шахта — лаза наверх в обход хода злых нет (узлов {}, раз {}): камня рядом нет, жду в укрытии, через 10 с попробую снова; я в {}",
                           new Object[]{узлов, this.лазаНет, тут.toShortString()}
                        );
                     return true;
                  }
               }
            }

            this.лазаНет = 0;
            int подСебя = 0;

            for (net.minecraft.core.BlockPos к : путь) {
               if (к.getX() == тут.getX() && к.getZ() == тут.getZ() && к.getY() < тут.getY()) {
                  подСебя++;
               }
            }

            this.лаз.addAll(путь);
            net.minecraft.core.BlockPos конец = путь.get(путь.size() - 1);
            McFriend.LOGGER
               .info(
                  "Боря: своя шахта — лаз наверх в обход хода злых: клеток {}, под себя {}, {} {}, узлов поиска {}, камня до хода держу {} бл; я в {}",
                  new Object[]{путь.size(), подСебя, доЗемли ? "выйдет на землю в" : "пока до", конец.toShortString(), узлов, this.камня, тут.toShortString()}
               );
         }

         net.minecraft.core.BlockPos след;
         for (след = this.лаз.peekFirst(); след != null && тут.equals(след); след = this.лаз.peekFirst()) {
            this.лаз.pollFirst();
            this.лазСбоев = 0;
         }

         if (след == null) {
            return true;
         } else {
            this.что = "копает лаз наверх";
            if (след.getX() == тут.getX() && след.getZ() == тут.getZ() && след.getY() == тут.getY() - 1) {
               net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(след);
               if (!s.getFluidState().isEmpty()) {
                  this.лазЗаново(who, след, "под ногами вода или лава");
                  return true;
               } else if (Трасса.пусто(мир, след, s)) {
                  return true;
               } else if (!Трасса.ломается(мир, who, ш, Placed.of(мир), след, s, true)) {
                  this.лазЗаново(who, след, "под ногами нельзя ломать");
                  return true;
               } else {
                  this.стоять(who);
                  if (ПодЗемлёй.руда(s) != null) {
                     this.бить(who, мир, п, след, s);
                  } else {
                     this.копнуть(who, мир, след, s);
                  }

                  return true;
               }
            } else if (Трасса.сторона(тут, след) < 0 || Math.abs(след.getY() - тут.getY()) > 1) {
               this.лазЗаново(who, тут, "сошёл с лаза");
               return true;
            } else if (this.иду(who)) {
               return true;
            } else {
               boolean запас = false;
               Iterator<net.minecraft.core.BlockPos> дальше = this.лаз.iterator();
               дальше.next();
               if (дальше.hasNext()) {
                  запас = дальше.next().getY() > след.getY();
               }

               this.лазКопает = true;

               СамВШахту.Ступень ступень;
               try {
                  ступень = this.готовить(who, мир, ш, п, тут, след, запас);
               } finally {
                  this.лазКопает = false;
               }

               switch (ступень) {
                  case РАБОТАЮ:
                     return true;
                  case НЕЛЬЗЯ:
                     this.лазЗаново(who, this.плохоГде, this.плохоПочему);
                     return true;
                  default:
                     if (след.equals(this.иду) && this.неДошёл >= 3) {
                        this.лазЗаново(who, след, "на готовую ступень не встал");
                        return true;
                     } else {
                        this.идти(who, след, true);
                        return true;
                     }
               }
            }
         }
      }
   }

   private void лазЗаново(BoryaEntity who, net.minecraft.core.BlockPos где, String почему) {
      this.лаз.clear();
      this.лазПоиск = null;
      this.стоять(who);
      this.лазСбоев++;
      McFriend.LOGGER
         .info(
            "Боря: своя шахта — лаз наверх заново ({} раз подряд): {} в {}; я в {}",
            new Object[]{this.лазСбоев, почему, где == null ? "—" : где.toShortString(), who.blockPosition().toShortString()}
         );
      if (this.лазСбоев >= 4) {
         this.лазСбоев = 0;
         this.лазНеРаньше = who.tickCount + 200;
      }
   }

   private static net.minecraft.core.BlockPos край(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos тут) {
      net.minecraft.core.BlockPos лучший = null;
      double ближе = Double.MAX_VALUE;

      for (int dx = -3; dx <= 3; dx++) {
         for (int dz = -3; dz <= 3; dz++) {
            if (dx != 0 || dz != 0) {
               int x = тут.getX() + dx;
               int z = тут.getZ() + dz;
               int верх = мир.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
               net.minecraft.core.BlockPos клетка = new net.minecraft.core.BlockPos(x, верх, z);
               int ниже = Where.нижеРельефа(мир, клетка);
               if (верх >= тут.getY() - 3 && верх <= тут.getY() + 6 && ниже <= 0 && ниже >= -1 && встать(мир, клетка)) {
                  double даль = клетка.distSqr(тут);
                  if (даль < ближе) {
                     ближе = даль;
                     лучший = клетка;
                  }
               }
            }
         }
      }

      return лучший;
   }

   private static boolean встать(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos клетка) {
      net.minecraft.core.BlockPos под = клетка.below();
      return !мир.getBlockState(под).getCollisionShape(мир, под).isEmpty()
         && мир.getFluidState(под).isEmpty()
         && свободно(мир, клетка)
         && свободно(мир, клетка.above());
   }

   private static boolean свободно(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos клетка) {
      return мир.getBlockState(клетка).getCollisionShape(мир, клетка).isEmpty() && мир.getFluidState(клетка).isEmpty();
   }

   private static net.minecraft.core.BlockPos ближняяЦелая(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш) {
      net.minecraft.core.BlockPos лучшая = null;
      double ближе = Double.MAX_VALUE;

      for (net.minecraft.core.BlockPos с : ш.ступени()) {
         double даль = who.distanceToSqr(с.getX() + 0.5, с.getY(), с.getZ() + 0.5);
         if (даль < ближе && Terrain.standable(мир, с, who.getBbHeight())) {
            ближе = даль;
            лучшая = с;
         }
      }

      return лучшая != null ? лучшая : ш.ступени().get(ш.ближняя(who));
   }

   private boolean поСледам(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      net.minecraft.core.BlockPos тут = who.blockPosition();
      if (this.выходНачало == null || !тут.closerThan(this.выходНачало, 4.0)) {
         this.выходНачало = тут.immutable();
         this.выходБезДелаС = who.tickCount;
         п.нужнаПомощь = false;
      }
      if (this.кСледу != null) {
         if (тут.closerThan(this.кСледу, 1.5) || who.tickCount >= this.следДо || !this.иду(who)) {
            this.стоять(who);
            this.кСледу = null;
         } else {
            return true;
         }
      }
      boolean застрял = who.tickCount - this.выходБезДелаС >= 300;
      if ((!this.выбираюсь && !застрял) || Surface.outside(мир, тут)) return false;
      while (!п.след.isEmpty()) {
         net.minecraft.core.BlockPos цель = п.след.removeLast();
         if (тут.closerThan(цель, 2.0) || !мир.isLoaded(цель) || ш.опасноБлиже(цель, 3.0)
             || Terrain.wet(мир, цель) || !Terrain.standable(мир, цель, who.getBbHeight())) continue;
         this.стоять(who);
         this.идти(who, цель, true);
         if (this.иду(who)) {
            this.кСледу = цель;
            this.следДо = who.tickCount + 180;
            this.что = "возвращается по своим следам";
            п.нужнаПомощь = false;
            return true;
         }
         break;
      }
      if (застрял && п.след.isEmpty() && !п.нужнаПомощь) {
         п.нужнаПомощь = true;
         п.застревал = true;
         if (п.чей != null && мир.getPlayerByUUID(п.чей) instanceof net.minecraft.server.level.ServerPlayer игрок) {
            игрок.sendSystemMessage(net.minecraft.network.chat.Component.literal("Боря: Я не вижу выхода. Я здесь: " + тут.toShortString()));
         }
      }
      return false;
   }

   private void отдать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, СвояШахта ш, СвояШахта.Поход п) {
      this.что = "несёт руду";
      boolean руда = !who.кирка().своя(who).isEmpty();
      boolean подарок = !п.находка.isEmpty();
      if (ш.память.отдыхВ == 0 && п.шаг == СвояШахта.Шаг.ОТДАТЬ) {
         ш.память.отдыхВ = мир.getGameTime() + 100L;
      }
      net.minecraft.world.entity.player.Player ты = ты(мир, who, п);
      if (ты != null && (руда || подарок) && who.distanceTo(ты) > 8.0) {
         if (this.несуС < 0L) {
            this.несуС = мир.getGameTime();
            this.несуПоход = п.начат;
            this.кТебе.сброс();
            McFriend.LOGGER.info("Боря: своя шахта — несу руду тебе: до тебя {} бл", (int)who.distanceTo(ты));
         }

         if (мир.getGameTime() - this.несуС <= 1800L) {
            who.пешком(false);
            if (this.кТебе.пора(who, ты.position(), 2.0)) {
               net.minecraft.core.BlockPos к = Spots.near(мир, Spots.of(мир), ты.blockPosition(), 1, 2, 2, 2, who.blockPosition(), who.getBbHeight());
               this.кТебе.кТебе(who, к != null ? к : ты.blockPosition(), ты.position(), 2.0);
            }

            return;
         }

         McFriend.LOGGER
            .info(
               "Боря: своя шахта — до тебя с рудой не дошёл за {} с (осталось {} бл): несу, как будто тебя нет рядом",
               (мир.getGameTime() - this.несуС) / 20L,
               (int)who.distanceTo(ты)
            );
         ты = null;
      }

      this.стоять(who);
      if (this.кТебе.идёт(who)) {
         who.stop();
      }

      this.несуС = -1L;
      if (ты != null) {
         if (п.застревал && who.distanceTo(ты) <= 8.0) {
            ш.память.виделСбой = ты.getUUID();
            ш.память.сбойВ = мир.getGameTime();
         }
         if (!п.находка.isEmpty()) {
            ш.память.находка = п.находка;
            ш.память.кому = ты.getUUID();
            п.находка = "";
         }
         if (руда) {
            РудуТебе.нажал(who, ты);
         }

         if (п.заМной && !who.шахта().нельзяЗаТобой()) {
            who.flip("ходить за мной", true);
         }

         McFriend.LOGGER
            .info(
               "Боря: своя шахта — поход кончен ({}), ты рядом: {}; руды {} из {} ({}/{}/{}), за {} с",
               new Object[]{
                  п.бросил.isEmpty() ? "норма" : п.бросил,
                  руда ? "отдаю тебе" : "отдавать нечего",
                  п.всего(),
                  п.норма,
                  п.добыто[0],
                  п.добыто[1],
                  п.добыто[2],
                  (мир.getGameTime() - п.начат) / 20L
               }
            );
         ш.кончить(false);
         this.кончил = true;
      } else if ((who.дом().дом() == null && руда) || подарок) {
         if (п.шаг != СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ) {
            McFriend.LOGGER
               .info("Боря: своя шахта — поход кончен ({}), ни тебя, ни дома: ношу руду с собой, отдам при встрече", п.бросил.isEmpty() ? "норма" : п.бросил);
         }

         п.шаг = СвояШахта.Шаг.ПРИ_ВСТРЕЧЕ;
         п.неРаньше = мир.getGameTime() + 100L;
         this.кончил = true;
      } else {
         McFriend.LOGGER
            .info(
               "Боря: своя шахта — поход кончен ({}), тебя рядом нет: {}; руды {} из {} ({}/{}/{}), за {} с",
               new Object[]{
                  п.бросил.isEmpty() ? "норма" : п.бросил,
                  руда ? "несу домой в сундук" : "нести нечего",
                  п.всего(),
                  п.норма,
                  п.добыто[0],
                  п.добыто[1],
                  п.добыто[2],
                  (мир.getGameTime() - п.начат) / 20L
               }
            );
         ш.кончить(п.заМной);
         this.кончил = true;
      }
   }

   private static net.minecraft.world.entity.player.Player ты(net.minecraft.server.level.ServerLevel мир, BoryaEntity who, СвояШахта.Поход п) {
      net.minecraft.world.entity.player.Player ты = п.чей == null ? null : мир.getPlayerByUUID(п.чей);
      return ты != null && ты.isAlive() && !ты.isSpectator() && ты.distanceTo(who) <= 60.0 ? ты : null;
   }

   private boolean иду(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip && who.цельХода() != null;
   }

   private void стоять(BoryaEntity who) {
      if (this.иду(who)) {
         who.stop();
      }

      this.trip = -1;
      this.иду = null;
   }

   private void идти(BoryaEntity who, net.minecraft.core.BlockPos куда, boolean пешком) {
      boolean туда = куда.equals(this.иду);
      if (!туда) {
         this.неДошёл = 0;
      }

      if (!туда || !this.иду(who) || who.tickCount - this.послалВ > 300) {
         if (!туда || who.tickCount - this.послалВ >= 20) {
            if (туда) {
               this.неДошёл++;
            }

            who.пешком(пешком && this.неДошёл < 3);
            if (who.sendTo(куда)) {
               if (!туда) {
                  СвояШахта ш = who.свояШахта();
                  McFriend.LOGGER
                     .info(
                        "Боря: своя шахта — иду ({}) к {}, я в {}, на ступени {} из {}, низ {}",
                        new Object[]{
                           this.что,
                           куда.toShortString(),
                           who.blockPosition().toShortString(),
                           ш.гдеЯ(who),
                           ш.ступени().size(),
                           ш.есть() ? ш.низ().toShortString() : "—"
                        }
                     );
               }

               this.trip = who.trip();
               this.иду = куда.immutable();
               this.послалВ = who.tickCount;
            }
         }
      }
   }

   private static enum Ступень {
      ГОТОВА,
      РАБОТАЮ,
      НЕЛЬЗЯ;
   }
}
