package net.donila.friend.home;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.donila.friend.McFriend;
import net.donila.friend.diary.Diary;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos.MutableBlockPos;

public final class HomeEvents {
   public static final String ОБУСТРАИВАЕТ = "дом обустраивает";
   public static final String ПОЧТИ_ДОМ = "дом почти";
   public static final String СТАЛ_ДОМ = "дом стал";
   public static final int ДАЛЬ_БОРИ = 32;
   public static final long ОКНО = 2400L;
   public static final int НУЖНО_БЛОКОВ = 20;
   public static final double ПОРОГ_ВЕЩИ = 0.35;
   public static final double ПОРОГ_ПОЧТИ = 0.65;
   public static final long ПОСЛЕ_ПРЕДЫДУЩЕГО = 6000L;
   public static final long ОТЛОЖИТЬ = 1200L;
   public static final long ПЕРЕРЫВ = 12000L;
   private static final double ТОТ_ЖЕ = 4.0;
   public static final int У_ПОСТРОЙКИ = 3;
   private final List<HomeEvents.Место> места = new ArrayList<>();
   private final List<double[]> выше = new ArrayList<>();
   private final List<double[]> домом = new ArrayList<>();
   private long последнее = -4611686018427387904L;
   private HomeEvents.Ждёт ждёт;
   private HomeEvents.Пункт пункт;
   private HomeEvents.Как было;
   private Set<String> метки = Set.of();
   private String последняя;
   private HomeEvents.Сказано звучит;
   static final String СВОЙ_В_ДЕРЕВНЕ = "свой в деревне";
   static final int У_ДЕРЕВНИ = 16;

   public HomeEvents.Как было() {
      return this.было;
   }

   public HomeEvents.Пункт пункт() {
      return this.пункт;
   }

   public Set<String> метки() {
      return this.метки;
   }

   public boolean ждёт() {
      return this.ждёт != null;
   }

   public boolean тыУПостройки(net.minecraft.world.entity.player.Player ты) {
      return this.ждёт != null && ты != null && у(this.ждёт.зона(), ты);
   }

   private static boolean у(Zones.Зона з, net.minecraft.world.entity.player.Player ты) {
      return ты.getY() >= з.низ() - 3 && ты.getY() <= з.верх() + 3 && HomeGuess.рядом(з, ты.getX(), ты.getZ(), 3);
   }

   public Zones.Зона зона() {
      return this.ждёт == null ? null : this.ждёт.зона();
   }

   public boolean тыВДоме(net.minecraft.world.entity.player.Player ты) {
      if (this.ждёт != null && ты != null) {
         Zones.Зона з = this.ждёт.зона();
         return ты.getY() >= з.низ() - 1 && ты.getY() <= з.верх() + 1 && HomeGuess.внутри(з, ты.getX(), ты.getZ());
      } else {
         return false;
      }
   }

   public boolean отложена(long сейчас) {
      return this.ждёт != null && сейчас - this.ждёт.место().отложено < 1200L;
   }

   public void отложить(long сейчас) {
      if (this.ждёт != null) {
         this.ждёт.место().отложено = сейчас;
      }
   }

   public HomeEvents.Сказано приготовить(BoryaEntity who) {
      if (this.ждёт == null) {
         return null;
      } else {
         HomeEvents.Ждёт ж = this.ждёт;
         Lines.Фраза фраза = фраза(who, ж);
         List<HomeEvents.Вещь> вещи = фраза.наВещи() ? новыеВещи(who.level(), ж.зона(), ж.место(), who.getEyePosition()) : List.of();
         return new HomeEvents.Сказано(фраза, вещи, ж.место(), ж.пункт());
      }
   }

   public String готовая() {
      return this.ждёт != null && this.ждёт.место().готова != null && this.ждёт.место().готовПункт == this.ждёт.пункт()
         ? this.ждёт.место().готова.текст()
         : null;
   }

   public String сказаноПоследним() {
      return this.последняя;
   }

   public void говорит(HomeEvents.Сказано сказано) {
      this.звучит = сказано;
   }

   public void договорил() {
      this.звучит = null;
   }

   public int новыхВещей(net.minecraft.world.level.Level level) {
      return this.ждёт == null ? -1 : новыеВещи(level, this.ждёт.зона(), this.ждёт.место(), net.minecraft.world.phys.Vec3.ZERO).size();
   }

   private static Lines.Фраза фраза(BoryaEntity who, HomeEvents.Ждёт ж) {
      HomeEvents.Место м = ж.место();
      if (м.готова == null || м.готовПункт != ж.пункт()) {
         м.готова = ж.пункт() == HomeEvents.Пункт.НАЧАЛ && ж.метки().contains("свой в деревне")
            ? Lines.про(ж.пункт().файл, who, who.met(), who.getRandom(), ж.метки(), Set.of("свой в деревне"))
            : Lines.про(ж.пункт().файл, who, who.met(), who.getRandom(), ж.метки());
         м.готовПункт = ж.пункт();
      }

      return м.готова;
   }

   public void сбросить() {
      this.последнее = -4611686018427387904L;
      this.места.clear();
      this.выше.clear();
      this.домом.clear();
      this.ждёт = null;
      this.пункт = null;
      this.было = null;
      this.метки = Set.of();
      this.последняя = null;
      this.звучит = null;
   }

   public void проверить(BoryaEntity who, net.minecraft.server.level.ServerPlayer игрок, List<HomeGuess.Оценка> рядом) {
      net.minecraft.server.level.ServerLevel мир = игрок.level();
      long сейчас = мир.getGameTime();
      List<double[]> прошлые = new ArrayList<>(this.выше);
      List<double[]> былиДомом = new ArrayList<>(this.домом);
      this.выше.clear();
      this.домом.clear();

      for (HomeGuess.Оценка о : рядом) {
         if (о.вероятность() >= 0.65) {
            this.выше.add(середина(о));
         }

         if (this.ступень(о) == HomeGuess.Ступень.ДОМ) {
            this.домом.add(середина(о));
         }
      }

      if (!this.пунктПервый(who, мир, рядом, сейчас)) {
         this.пунктВторой(who, мир, рядом, прошлые, сейчас);
         this.пунктТретий(who, мир, рядом, былиДомом, сейчас);
      }

      this.вОчередь(игрок, рядом, сейчас);
   }

   private boolean пунктПервый(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<HomeGuess.Оценка> рядом, long сейчас) {
      if (сейчас - this.последнее < 12000L) {
         return false;
      } else {
         List<net.minecraft.core.BlockPos> свежие = Placed.of(мир).свежие(who.blockPosition(), 32, сейчас - 2400L);
         if (свежие.isEmpty()) {
            return false;
         } else {
            Iterator var7 = свежие.iterator();

            net.minecraft.world.level.block.state.BlockState state;
            HomeGuess.Оценка о;
            float чужие;
            float природа;
            Structures.Постройка постройка;
            HomeEvents.Как как;
            Set<String> метки;
            while (true) {
               if (!var7.hasNext()) {
                  for (HomeGuess.Оценка оx : рядом) {
                     if (this.место(оx) == null && !другойДом(who, оx)) {
                        int свежих = 0;

                        for (net.minecraft.core.BlockPos p : свежие) {
                           if (внутри(оx, p)) {
                              свежих++;
                           }
                        }

                        if (свежих >= 20 && свежих * 2 >= оx.зона().клеток()) {
                           this.событие(
                              who, оx, HomeEvents.Как.СТРОИТ, своё(мир, оx), сейчас, String.format(Locale.ROOT, "%d свежих из %d", свежих, оx.зона().клеток())
                           );
                           return true;
                        }
                     }
                  }

                  return false;
               }

               net.minecraft.core.BlockPos px = (net.minecraft.core.BlockPos)var7.next();
               state = мир.getBlockState(px);
               if (вещь(state)) {
                  о = зона(рядом, px);
                  if (о != null
                     && о.есть(HomeGuess.Улика.КОРОБКА)
                     && !(о.вероятность() < 0.35)
                     && !(о.признаки().природные() < 0.5F)
                     && this.место(о) == null
                     && !другойДом(who, о)) {
                     чужие = о.признаки().чужие();
                     природа = о.признаки().природные() - чужие;
                     постройка = Structures.какая(мир, px);
                     метки = new LinkedHashSet<>();
                     if (постройка != null) {
                        как = HomeEvents.Как.ЧУЖОЙ;
                        метки.addAll(постройка.метки());
                        break;
                     }

                     if (природа >= 0.5F) {
                        как = HomeEvents.Как.ПЕЩЕРА;
                        break;
                     }

                     if (чужие >= 0.5F) {
                        как = HomeEvents.Как.ЧУЖОЙ;
                        метки.add("чужая постройка");
                        break;
                     }
                  }
               }
            }

            this.событие(
               who,
               о,
               как,
               метки,
               сейчас,
               String.format(
                  Locale.ROOT,
                  "поставил %s%s; стены: природа %.0f%%, чужое %.0f%%",
                  state.getBlock().getName().getString(),
                  постройка != null && !постройка.часть().isEmpty() ? "; часть " + постройка.часть() : "",
                  природа * 100.0F,
                  чужие * 100.0F
               )
            );
            return true;
         }
      }
   }

   private void пунктВторой(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<HomeGuess.Оценка> рядом, List<double[]> прошлые, long сейчас) {
      for (HomeGuess.Оценка о : рядом) {
         if (!(о.вероятность() < 0.65) && держалось(прошлые, о) && !другойДом(who, о)) {
            HomeEvents.Место м = this.место(о);
            if (м == null) {
               if (сейчас - this.последнее < 12000L) {
                  continue;
               }

               Set<String> постройка = new LinkedHashSet<>();
               HomeEvents.Как как = какУстроено(мир, о, постройка);
               м = this.событие(
                  who, о, как, постройка, сейчас, String.format(Locale.ROOT, "место уже %.0f%%, а пункт 1 про него не звучал", о.вероятность() * 100.0)
               );
            }

            if (!м.положен[HomeEvents.Пункт.ПОЧТИ.ordinal()]) {
               м.положен[HomeEvents.Пункт.ПОЧТИ.ordinal()] = true;
               Set<String> метки = new LinkedHashSet<>(м.метки);
               метки.add(о.ступень().слово);
               this.метки = Collections.unmodifiableSet(метки);
               who.diary()
                  .write(
                     сейчас,
                     "дом почти",
                     String.join(", ", метки),
                     "",
                     1,
                     "",
                     String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", о.вероятность() * 100.0, м.x, м.z)
                  );
               return;
            }
         }
      }
   }

   private void пунктТретий(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<HomeGuess.Оценка> рядом, List<double[]> былиДомом, long сейчас) {
      for (HomeGuess.Оценка о : рядом) {
         if (держалось(this.домом, о) && держалось(былиДомом, о) && !другойДом(who, о)) {
            HomeEvents.Место м = this.место(о);
            if (м == null) {
               if (сейчас - this.последнее < 12000L) {
                  continue;
               }

               Set<String> постройка = new LinkedHashSet<>();
               HomeEvents.Как как = какУстроено(мир, о, постройка);
               м = this.событие(
                  who, о, как, постройка, сейчас, String.format(Locale.ROOT, "место уже дом, %.0f%%, а пункт 1 про него не звучал", о.вероятность() * 100.0)
               );
            }

            if (!м.положен[HomeEvents.Пункт.ДОМ.ordinal()]) {
               Set<String> метки = new LinkedHashSet<>(м.метки);
               метки.add(о.ступень().слово);
               String где = String.format(Locale.ROOT, "%.0f%%, у %.0f %.0f", о.вероятность() * 100.0, м.x, м.z);
               if (!м.положен[HomeEvents.Пункт.ПОЧТИ.ordinal()]) {
                  м.положен[HomeEvents.Пункт.ПОЧТИ.ordinal()] = true;
                  who.diary().write(сейчас, "дом почти", String.join(", ", метки), "", 1, "", где + ", вместе с пунктом 3");
               }

               м.положен[HomeEvents.Пункт.ДОМ.ordinal()] = true;
               this.метки = Collections.unmodifiableSet(метки);
               who.diary().write(сейчас, "дом стал", String.join(", ", метки), "", 1, "", где);
               return;
            }
         }
      }
   }

   private HomeGuess.Ступень ступень(HomeGuess.Оценка о) {
      HomeEvents.Место м = this.место(о);
      if (м == null) {
         return о.ступень();
      } else {
         м.ступень = HomeGuess.ступень(о.вероятность(), м.ступень);
         return м.ступень;
      }
   }

   private static boolean держалось(List<double[]> прошлые, HomeGuess.Оценка о) {
      double[] с = середина(о);

      for (double[] было : прошлые) {
         if (Math.hypot(было[0] - с[0], было[1] - с[1]) <= 4.0 || HomeGuess.внутри(о.зона(), было[0], было[1])) {
            return true;
         }
      }

      return false;
   }

   private static Set<String> своё(net.minecraft.server.level.ServerLevel мир, HomeGuess.Оценка о) {
      Set<String> метки = new LinkedHashSet<>();
      double[] с = середина(о);
      net.minecraft.core.BlockPos где = net.minecraft.core.BlockPos.containing(с[0], о.зона().низ(), с[1]);
      Structures.Постройка игры = Structures.какая(мир, где);
      if (игры != null && игры.метки().contains("деревня") || мир.isVillage(где) || Structures.уДеревни(мир, где, 16)) {
         метки.add("свой в деревне");
      }

      return метки;
   }

   private static HomeEvents.Как какУстроено(net.minecraft.server.level.ServerLevel мир, HomeGuess.Оценка о, Set<String> постройка) {
      double[] с = середина(о);
      Structures.Постройка игры = Structures.какая(мир, net.minecraft.core.BlockPos.containing(с[0], о.зона().низ(), с[1]));
      if (игры != null) {
         if (о.признаки().природные() < 0.5F) {
            постройка.addAll(своё(мир, о));
            return HomeEvents.Как.СТРОИТ;
         } else {
            постройка.addAll(игры.метки());
            return HomeEvents.Как.ЧУЖОЙ;
         }
      } else {
         float чужие = о.признаки().чужие();
         if (о.признаки().природные() - чужие >= 0.5F) {
            return HomeEvents.Как.ПЕЩЕРА;
         } else if (чужие >= 0.5F) {
            постройка.add("чужая постройка");
            return HomeEvents.Как.ЧУЖОЙ;
         } else {
            return HomeEvents.Как.СТРОИТ;
         }
      }
   }

   private void вОчередь(net.minecraft.server.level.ServerPlayer игрок, List<HomeGuess.Оценка> рядом, long сейчас) {
      HomeGuess.Оценка выбрал = null;
      HomeEvents.Место место = null;
      HomeEvents.Пункт какой = null;
      boolean тамТы = false;

      for (HomeGuess.Оценка о : рядом) {
         HomeEvents.Место м = this.место(о);
         HomeEvents.Пункт п = м == null ? null : м.следующий(сейчас);
         if (п != null) {
            boolean ты = у(о.зона(), игрок);
            if (выбрал == null || ты && !тамТы) {
               выбрал = о;
               место = м;
               какой = п;
               тамТы = ты;
            }
         }
      }

      if (выбрал != null) {
         if (this.ждёт == null || this.ждёт.место() == место || тамТы && !this.тыУПостройки(игрок)) {
            Set<String> метки = new LinkedHashSet<>(место.метки);
            if (место.метки.contains(HomeEvents.Как.ЧУЖОЙ.слово) && выбрал.признаки().природные() < 0.5F) {
               метки = new LinkedHashSet<>();
               метки.add(HomeEvents.Как.СТРОИТ.слово);
               метки.addAll(своё(игрок.level(), выбрал));
            }

            метки.add(выбрал.ступень().слово);
            this.ждёт = new HomeEvents.Ждёт(какой, Collections.unmodifiableSet(метки), выбрал.зона(), место);
            this.пункт = какой;
         }
      }
   }

   public HomeEvents.Сказано сказатьТебе(BoryaEntity who, Object чья) {
      if (this.ждёт == null) {
         return null;
      } else {
         HomeEvents.Ждёт ж = this.ждёт;
         this.ждёт = null;
         ж.место().сказан[ж.пункт().ordinal()] = who.level().getGameTime();
         Lines.Фраза фраза = фраза(who, ж);
         ж.место().готова = null;
         ж.место().готовПункт = null;
         List<HomeEvents.Вещь> вещи = фраза.наВещи() ? новыеВещи(who.level(), ж.зона(), ж.место(), who.getEyePosition()) : List.of();
         McFriend.LOGGER
            .info(
               "Боря: дом — {}{} — {}{}",
               new Object[]{
                  String.join(", ", ж.метки()),
                  ж.пункт() == HomeEvents.Пункт.ПОЧТИ ? " (почти дом)" : (ж.пункт() == HomeEvents.Пункт.ДОМ ? " (стало домом)" : ""),
                  фраза.куски().isEmpty() ? "реплики нет, молчит" : "«" + фраза.текст() + "»",
                  фраза.наВещи() ? "; новых вещей " + вещи.size() : ""
               }
            );
         who.bubble().сказатьСЛицом(фраза, чья);
         this.последняя = фраза.текст();
         return new HomeEvents.Сказано(фраза, вещи, ж.место(), ж.пункт());
      }
   }

   private HomeEvents.Место событие(BoryaEntity who, HomeGuess.Оценка о, HomeEvents.Как как, Set<String> постройка, long сейчас, String почему) {
      Set<String> своё = new LinkedHashSet<>();
      своё.add(как.слово);
      своё.addAll(постройка);
      Set<String> метки = new LinkedHashSet<>(своё);
      метки.add(о.ступень().слово);
      double[] середина = середина(о);
      HomeEvents.Место м = new HomeEvents.Место(середина[0], середина[1], Collections.unmodifiableSet(своё));
      м.положен[HomeEvents.Пункт.НАЧАЛ.ordinal()] = true;
      м.ступень = о.ступень();
      this.места.add(м);
      this.последнее = сейчас;
      this.было = как;
      this.метки = Collections.unmodifiableSet(метки);
      who.diary()
         .write(
            сейчас, "дом обустраивает", String.join(", ", метки), "", 1, "", String.format(Locale.ROOT, "%s, у %.0f %.0f", почему, середина[0], середина[1])
         );
      return м;
   }

   private HomeEvents.Место место(HomeGuess.Оценка о) {
      double[] с = середина(о);

      for (HomeEvents.Место м : this.места) {
         if (Math.hypot(м.x - с[0], м.z - с[1]) <= 4.0 || HomeGuess.внутри(о.зона(), м.x, м.z)) {
            return м;
         }
      }

      return null;
   }

   private static boolean другойДом(BoryaEntity who, HomeGuess.Оценка о) {
      HomeMemory.Дом дом = who.дом().дом();
      if (дом == null) {
         return false;
      } else {
         double[] с = середина(о);
         return Math.hypot(дом.x() - с[0], дом.z() - с[1]) > 4.0 && !HomeGuess.внутри(о.зона(), дом.x(), дом.z());
      }
   }

   private static List<HomeEvents.Вещь> новыеВещи(net.minecraft.world.level.Level level, Zones.Зона з, HomeEvents.Место место, net.minecraft.world.phys.Vec3 глаза) {
      if (!(level instanceof net.minecraft.server.level.ServerLevel мир)) {
         return List.of();
      } else {
         Placed отметки = Placed.of(мир);
         Map<Long, net.minecraft.world.level.block.state.BlockState> клетки = new LinkedHashMap<>();
         double x0 = Double.MAX_VALUE;
         double x1 = -Double.MAX_VALUE;
         double z0 = Double.MAX_VALUE;
         double z1 = -Double.MAX_VALUE;

         for (int p = 0; p < з.x().length; p++) {
            x0 = Math.min(x0, з.x()[p]);
            x1 = Math.max(x1, з.x()[p]);
            z0 = Math.min(z0, з.z()[p]);
            z1 = Math.max(z1, з.z()[p]);
         }

         net.minecraft.core.BlockPos.MutableBlockPos p = new net.minecraft.core.BlockPos.MutableBlockPos();

         for (int y = з.низ(); y < з.верх(); y++) {
            for (int x = (int)Math.floor(x0); x < Math.ceil(x1); x++) {
               for (int z = (int)Math.floor(z0); z < Math.ceil(z1); z++) {
                  if (HomeGuess.внутри(з, x + 0.5, z + 0.5)) {
                     p.set(x, y, z);
                     if (отметки.есть(p)) {
                        net.minecraft.world.level.block.state.BlockState s = мир.getBlockState(p);
                        if (дляОсмотра(s)) {
                           клетки.put(p.asLong(), s);
                        }
                     }
                  }
               }
            }
         }

         List<HomeEvents.Вещь> вещи = new ArrayList<>();
         Set<Long> взяты = new HashSet<>();

         for (Entry<Long, net.minecraft.world.level.block.state.BlockState> к : клетки.entrySet()) {
            if (взяты.add(к.getKey())) {
               net.minecraft.world.level.block.Block блок = к.getValue().getBlock();
               List<Long> своя = new ArrayList<>();
               ArrayDeque<Long> очередь = new ArrayDeque<>();
               своя.add(к.getKey());
               очередь.add(к.getKey());

               while (!очередь.isEmpty()) {
                  net.minecraft.core.BlockPos тут = net.minecraft.core.BlockPos.of(очередь.poll());

                  for (net.minecraft.core.Direction сторона : net.minecraft.core.Direction.values()) {
                     long рядом = тут.relative(сторона).asLong();
                     net.minecraft.world.level.block.state.BlockState там = (net.minecraft.world.level.block.state.BlockState)клетки.get(рядом);
                     if (там != null && там.getBlock() == блок && взяты.add(рядом)) {
                        своя.add(рядом);
                        очередь.add(рядом);
                     }
                  }
               }

               int знак = знак(блок);
               long[] где = new long[своя.size()];
               double sx = 0.0;
               double sy = 0.0;
               double sz = 0.0;
               boolean новая = false;

               for (int i = 0; i < где.length; i++) {
                  где[i] = своя.get(i);
                  net.minecraft.core.BlockPos клетка = net.minecraft.core.BlockPos.of(где[i]);
                  sx += клетка.getX() + 0.5;
                  sy += клетка.getY() + 0.5;
                  sz += клетка.getZ() + 0.5;
                  Integer был = место.осмотрено.get(где[i]);
                  новая |= был == null || был != знак;
               }

               if (новая) {
                  вещи.add(new HomeEvents.Вещь(new net.minecraft.world.phys.Vec3(sx / где.length, sy / где.length, sz / где.length), где, знак));
               }
            }
         }

         вещи.sort(Comparator.comparingDouble(в -> в.где().distanceToSqr(глаза)));
         return вещи;
      }
   }

   private static boolean дляОсмотра(net.minecraft.world.level.block.state.BlockState s) {
      return s.is(net.minecraft.tags.BlockTags.WOOL_CARPETS) ? false : HomeGuess.мебель(s) || s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock || s.getLightEmission() > 0;
   }

   private static int знак(net.minecraft.world.level.block.Block блок) {
      return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(блок).toString().hashCode();
   }

   public void save(net.minecraft.nbt.CompoundTag tag) {
      net.minecraft.nbt.CompoundTag с = new net.minecraft.nbt.CompoundTag();
      net.minecraft.nbt.ListTag список = new net.minecraft.nbt.ListTag();

      for (HomeEvents.Место м : this.места) {
         net.minecraft.nbt.CompoundTag точка = new net.minecraft.nbt.CompoundTag();
         точка.putDouble("x", м.x);
         точка.putDouble("z", м.z);
         net.minecraft.nbt.ListTag метки = new net.minecraft.nbt.ListTag();

         for (String метка : м.метки) {
            метки.add(net.minecraft.nbt.StringTag.valueOf(метка));
         }

         точка.put("метки", метки);
         byte[] положен = new byte[м.положен.length];

         for (int i = 0; i < положен.length; i++) {
            положен[i] = (byte)(м.положен[i] ? 1 : 0);
         }

         точка.putByteArray("положен", положен);
         long[] сказан = (long[])м.сказан.clone();
         if (this.звучит != null && this.звучит.место == м) {
            сказан[this.звучит.пункт.ordinal()] = -1L;
         }

         точка.putLongArray("сказан", сказан);
         long[] клетки = new long[м.осмотрено.size()];
         int[] знаки = new int[клетки.length];
         int k = 0;

         for (Entry<Long, Integer> о : м.осмотрено.entrySet()) {
            клетки[k] = о.getKey();
            знаки[k] = о.getValue();
            k++;
         }

         точка.putLongArray("осмотрено", клетки);
         точка.putIntArray("знаки", знаки);
         точка.putLong("отложено", м.отложено);
         точка.putByte("ступень", (byte)(м.ступень == null ? -1 : м.ступень.ordinal()));
         список.add(точка);
      }

      с.put("места", список);
      с.putLong("последнее", this.последнее);
      tag.put("СобытияДома", с);
   }

   public void load(net.minecraft.nbt.CompoundTag tag, long сейчас) {
      this.места.clear();
      this.выше.clear();
      this.домом.clear();
      this.ждёт = null;
      this.звучит = null;
      this.последнее = -4611686018427387904L;
      if (tag.contains("СобытияДома")) {
         net.minecraft.nbt.CompoundTag с = tag.getCompoundOrEmpty("СобытияДома");
         net.minecraft.nbt.ListTag прежние = с.getListOrEmpty("объявлено");

         for (int i = 0; i < прежние.size(); i++) {
            net.minecraft.nbt.CompoundTag точка = прежние.getCompoundOrEmpty(i);
            HomeEvents.Место м = new HomeEvents.Место(точка.getDouble("x").orElse(0D), точка.getDouble("z").orElse(0D), Set.of());
            м.положен[HomeEvents.Пункт.НАЧАЛ.ordinal()] = true;
            м.сказан[HomeEvents.Пункт.НАЧАЛ.ordinal()] = сейчас;
            this.места.add(м);
         }

         net.minecraft.nbt.ListTag список = с.getListOrEmpty("места");

         for (int i = 0; i < список.size(); i++) {
            net.minecraft.nbt.CompoundTag точка = список.getCompoundOrEmpty(i);
            net.minecraft.nbt.ListTag метки = точка.getListOrEmpty("метки");
            Set<String> своё = new LinkedHashSet<>();

            for (int k = 0; k < метки.size(); k++) {
               своё.add(метки.getString(k).orElse(""));
            }

            HomeEvents.Место м = new HomeEvents.Место(точка.getDouble("x").orElse(0D), точка.getDouble("z").orElse(0D), Collections.unmodifiableSet(своё));
            if (!точка.contains("положен")) {
               long когда = точка.getLong("первыйДосказан").orElse(0L);
               м.положен[HomeEvents.Пункт.НАЧАЛ.ordinal()] = true;
               м.сказан[HomeEvents.Пункт.НАЧАЛ.ordinal()] = когда < 0L ? -1L : Math.min(когда, сейчас);
               if (точка.getBoolean("почти").orElse(false)) {
                  м.положен[HomeEvents.Пункт.ПОЧТИ.ordinal()] = true;
                  м.сказан[HomeEvents.Пункт.ПОЧТИ.ordinal()] = сейчас;
               }
            } else {
               byte[] положен = точка.getByteArray("положен").orElse(new byte[0]);
               long[] сказан = точка.getLongArray("сказан").orElse(new long[0]);

               for (int k = 0; k < м.положен.length; k++) {
                  м.положен[k] = k < положен.length && положен[k] != 0;
                  м.сказан[k] = k < сказан.length && сказан[k] >= 0L ? Math.min(сказан[k], сейчас) : -1L;
               }

               long[] клетки = точка.getLongArray("осмотрено").orElse(new long[0]);
               int[] знаки = точка.getIntArray("знаки").orElse(new int[0]);

               for (int k = 0; k < клетки.length && k < знаки.length; k++) {
                  м.осмотрено.put(клетки[k], знаки[k]);
               }

               if (точка.contains("отложено")) {
                  м.отложено = Math.min(точка.getLong("отложено").orElse(0L), сейчас);
               }

               int ступень = точка.contains("ступень") ? точка.getByte("ступень").orElse((byte) 0) : -1;
               if (ступень >= 0 && ступень < HomeGuess.Ступень.values().length) {
                  м.ступень = HomeGuess.Ступень.values()[ступень];
               }
            }

            this.места.add(м);
         }

         if (с.contains("последнее")) {
            this.последнее = Math.min(с.getLong("последнее").orElse(0L), сейчас);
         }
      }
   }

   private static boolean вещь(net.minecraft.world.level.block.state.BlockState state) {
      return state.getBlock() instanceof net.minecraft.world.level.block.BedBlock
         || state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock
         || state.getBlock() instanceof net.minecraft.world.level.block.BarrelBlock
         || state.getBlock() instanceof net.minecraft.world.level.block.DoorBlock;
   }

   private static HomeGuess.Оценка зона(List<HomeGuess.Оценка> рядом, net.minecraft.core.BlockPos p) {
      for (HomeGuess.Оценка о : рядом) {
         if (внутри(о, p)) {
            return о;
         }
      }

      return null;
   }

   private static boolean внутри(HomeGuess.Оценка о, net.minecraft.core.BlockPos p) {
      return p.getY() >= о.зона().низ()
         && p.getY() < о.зона().верх()
         && HomeGuess.внутри(о.зона(), p.getX() + 0.5, p.getZ() + 0.5);
   }

   private static double[] середина(HomeGuess.Оценка о) {
      double cx = 0.0;
      double cz = 0.0;
      int n = о.зона().x().length;

      for (int i = 0; i < n; i++) {
         cx += о.зона().x()[i] / n;
         cz += о.зона().z()[i] / n;
      }

      return new double[]{cx, cz};
   }

   static {
      Diary.класс("дом обустраивает", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом почти", Diary.Класс.ВПЕЧАТЛЕНИЯ);
      Diary.класс("дом стал", Diary.Класс.ВПЕЧАТЛЕНИЯ);
   }

   public record Вещь(net.minecraft.world.phys.Vec3 где, long[] клетки, int знак) {
   }

   private record Ждёт(HomeEvents.Пункт пункт, Set<String> метки, Zones.Зона зона, HomeEvents.Место место) {
   }

   public static enum Как {
      СТРОИТ("строит сам"),
      ПЕЩЕРА("пещера"),
      ЧУЖОЙ("чужой дом");

      public final String слово;

      private Как(String слово) {
         this.слово = слово;
      }
   }

   private static final class Место {
      final double x;
      final double z;
      final Set<String> метки;
      final boolean[] положен = new boolean[HomeEvents.Пункт.values().length];
      final long[] сказан = new long[HomeEvents.Пункт.values().length];
      final Map<Long, Integer> осмотрено = new HashMap<>();
      long отложено = -4611686018427387904L;
      HomeGuess.Ступень ступень;
      Lines.Фраза готова;
      HomeEvents.Пункт готовПункт;

      Место(double x, double z, Set<String> метки) {
         this.x = x;
         this.z = z;
         this.метки = метки;
         Arrays.fill(this.сказан, -1L);
      }

      HomeEvents.Пункт следующий(long сейчас) {
         for (HomeEvents.Пункт п : HomeEvents.Пункт.values()) {
            int i = п.ordinal();
            if (!this.положен[i]) {
               return null;
            }

            if (this.сказан[i] < 0L) {
               return i > 0 && сейчас - this.сказан[i - 1] < 6000L ? null : п;
            }
         }

         return null;
      }
   }

   public static enum Пункт {
      НАЧАЛ(Lines.ДОМ_НАЧАЛ),
      ПОЧТИ(Lines.ДОМ_ПОЧТИ),
      ДОМ(Lines.ДОМ_СТАЛ);

      public final net.minecraft.resources.Identifier файл;

      private Пункт(net.minecraft.resources.Identifier файл) {
         this.файл = файл;
      }
   }

   public static final class Сказано {
      private final Lines.Фраза фраза;
      private final List<HomeEvents.Вещь> вещи;
      private final HomeEvents.Место место;
      private final HomeEvents.Пункт пункт;

      private Сказано(Lines.Фраза фраза, List<HomeEvents.Вещь> вещи, HomeEvents.Место место, HomeEvents.Пункт пункт) {
         this.фраза = фраза;
         this.вещи = вещи;
         this.место = место;
         this.пункт = пункт;
      }

      public void несказано(long сейчас) {
         this.место.сказан[this.пункт.ordinal()] = -1L;
         this.место.готова = this.фраза;
         this.место.готовПункт = this.пункт;
         this.место.отложено = сейчас;
      }

      public Lines.Фраза фраза() {
         return this.фраза;
      }

      public List<HomeEvents.Вещь> вещи() {
         return this.вещи;
      }

      public void осмотрел(HomeEvents.Вещь вещь) {
         for (long клетка : вещь.клетки()) {
            this.место.осмотрено.put(клетка, вещь.знак());
         }
      }
   }
}
