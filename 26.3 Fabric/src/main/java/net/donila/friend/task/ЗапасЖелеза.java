package net.donila.friend.task;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.talk.Lines;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ЗапасЖелеза {
   static final int СЧИТАТЬ = 20;
   static final int ВЕРНИ_ЖДЁТ = 200;
   static final long ДУЕТСЯ = 1200L;
   private ЖелезныеВещи.Расклад расклад = new ЖелезныеВещи.Расклад();
   private long раскладВ = -4611686018427387904L;
   private int вОкне;
   private boolean просил;
   private int просилНужно;
   private boolean просилКамень;
   private net.minecraft.core.BlockPos печка;
   private boolean уличная;
   boolean ставитПечку;
   private net.minecraft.core.BlockPos плавит;
   private int положил;
   private int забрал;
   private int чужого;
   private net.minecraft.world.item.Item топливо = net.minecraft.world.item.Items.AIR;
   private int былоРуды = -1;
   private int былоСлитков;
   private int былоТоплива;
   private net.minecraft.world.item.Item былоТопливо = net.minecraft.world.item.Items.AIR;
   private boolean сказалУПечки;
   private int долг;
   private ЗапасЖелеза.Что долгЧто = ЗапасЖелеза.Что.СЛИТКИ;
   private UUID долгКто;
   private net.minecraft.world.item.Item долгВещь = net.minecraft.world.item.Items.AIR;
   private int топливаЗабрали;
   private UUID топливоКто;
   private net.minecraft.core.BlockPos сломана;
   private boolean сломанаСвоя;
   private UUID сломалКто;
   private int сЗемли;
   private int сЗемлиТоплива;
   private int сЗемлиБыло;
   private long виделДо = Long.MIN_VALUE;

   public ЖелезныеВещи.Расклад расклад(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      long сейчас = мир.getGameTime();
      if (сейчас - this.раскладВ >= 20L || сейчас < this.раскладВ) {
         this.раскладВ = сейчас;
         this.расклад = ЖелезныеВещи.посчитать(who, мир);
      }

      return this.расклад;
   }

   public void пересчитать() {
      this.раскладВ = -4611686018427387904L;
   }

   public boolean нужноЖелезное() {
      return this.расклад.нужно > 0;
   }

   public int вОкне() {
      return this.вОкне;
   }

   boolean просил() {
      return this.просил && this.расклад.нужно <= this.просилНужно;
   }

   void попросил() {
      this.просил = true;
      this.просилНужно = this.расклад.нужно;
   }

   boolean просилКамень() {
      return this.просилКамень;
   }

   void попросилКамень() {
      this.просилКамень = true;
   }

   boolean каменьНаПечку(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, BoryaEntity.Подобрал п) {
      if (!this.просилКамень || п == null || п.от() == null || !ДеревянныеВещи.камень(п.что()) || Печка.вМешке(who)) {
         return false;
      } else if (ЗапасДерева.камняНеХватало(who, п, who.запасДерева().нужны())) {
         return false;
      } else {
         int разом = 0;

         for (BoryaEntity.Подобрал д : who.подобрано()) {
            if (д.когда() == п.когда() && д.от() != null && ДеревянныеВещи.камень(д.что())) {
               разом += д.что().getCount();
            }
         }

         return Math.max(0, ДеревянныеВещи.камняУНего(who) - разом) < 8 && this.печкуДелать(who, мир);
      }
   }

   private boolean печкуДелать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      HomeMemory.Дом дом = who.дом().дом();
      return дом == null
         ? false
         : ДелаетВещи.плавить(ЖелезныеВещи.посчитать(who, мир)) > 0 && Печка.выбрать(who, мир, net.minecraft.core.BlockPos.containing(дом.x(), дом.низ(), дом.z())) == null;
   }

   public net.minecraft.core.BlockPos печка() {
      return this.печка;
   }

   void печка(net.minecraft.core.BlockPos где, boolean наУлице) {
      this.печка = где == null ? null : где.immutable();
      this.уличная = где != null && наУлице;
   }

   boolean уличная() {
      return this.печка != null && this.уличная;
   }

   public net.minecraft.core.BlockPos плавит() {
      return this.плавит;
   }

   public int моёВПечке() {
      return this.плавит == null ? 0 : Math.max(0, this.положил - this.забрал);
   }

   boolean сказалУПечки() {
      return this.сказалУПечки;
   }

   void сказалУПечки(boolean да) {
      this.сказалУПечки = да;
   }

   void начать(net.minecraft.server.level.ServerLevel мир, net.minecraft.core.BlockPos где) {
      this.плавит = где.immutable();
      this.положил = 0;
      this.забрал = 0;
      this.чужого = 0;
      this.сказалУПечки = false;
      this.топливаЗабрали = 0;
      this.снять(мир);
      McFriend.LOGGER.info("Боря: железо — плавлю в печке {}", где.toShortString());
   }

   void положилРуды(net.minecraft.server.level.ServerLevel мир, int сколько) {
      this.положил += сколько;
      this.снять(мир);
      this.пересчитать();
   }

   void положилТопливо(net.minecraft.server.level.ServerLevel мир, net.minecraft.world.item.Item что) {
      this.топливо = что;
      this.снять(мир);
   }

   void забралСлитки(net.minecraft.server.level.ServerLevel мир, int сколько) {
      this.забрал += сколько;
      this.снять(мир);
      this.пересчитать();
      if (this.моёВПечке() <= 0 && this.долг <= 0) {
         this.кончить();
      }
   }

   void кончить() {
      if (this.плавит != null) {
         McFriend.LOGGER
            .info("Боря: железо — плавка в {} кончена (положил {}, забрал {})", new Object[]{this.плавит.toShortString(), this.положил, this.забрал});
      }

      this.плавит = null;
      this.положил = 0;
      this.забрал = 0;
      this.чужого = 0;
      this.былоРуды = -1;
      this.сказалУПечки = false;
      this.топливаЗабрали = 0;
      this.пересчитать();
   }

   private void снять(net.minecraft.server.level.ServerLevel мир) {
      net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь = this.плавит == null ? null : Печка.тут(мир, this.плавит);
      if (печь == null) {
         this.былоРуды = -1;
      } else {
         this.былоРуды = Печка.руды(печь);
         this.былоСлитков = Печка.слитков(печь);
         this.былоТоплива = печь.getItem(1).getCount();
         this.былоТопливо = печь.getItem(1).getItem();
      }
   }

   public int долг() {
      return this.долг;
   }

   ЗапасЖелеза.Что долгЧто() {
      return this.долгЧто;
   }

   net.minecraft.world.entity.player.Player должник(net.minecraft.server.level.ServerLevel мир) {
      return this.долгКто == null ? null : мир.getPlayerByUUID(this.долгКто);
   }

   net.minecraft.resources.Identifier фразаВерни() {
      return switch (this.долгЧто) {
         case СЛИТКИ -> Lines.ПЕЧКА_ВЕРНИ_СЛИТКИ;
         case РУДА -> Lines.ПЕЧКА_ВЕРНИ_РУДУ;
         case ТОПЛИВО -> Lines.ПЕЧКА_ВЕРНИ_ТОПЛИВО;
      };
   }

   private boolean подходитДолгу(net.minecraft.world.level.Level мир, net.minecraft.world.item.ItemStack s) {
      return this.долгЧто != ЗапасЖелеза.Что.ТОПЛИВО ? ЖелезныеВещи.железо(s) : s.is(this.долгВещь) || (мир instanceof net.minecraft.server.level.ServerLevel live && s.has(net.minecraft.core.component.DataComponents.COOKING_FUEL));
   }

   int топливаЗабрали() {
      return this.топливаЗабрали;
   }

   void топливоПодложил() {
      this.топливаЗабрали = 0;
   }

   void долгЗаТопливо() {
      if (this.топливаЗабрали > 0 && this.топливоКто != null) {
         this.долг = this.топливаЗабрали;
         this.долгЧто = ЗапасЖелеза.Что.ТОПЛИВО;
         this.долгКто = this.топливоКто;
         this.долгВещь = this.былоТопливо != net.minecraft.world.item.Items.AIR ? this.былоТопливо : this.топливо;
         this.топливаЗабрали = 0;
         McFriend.LOGGER.info("Боря: железо — топить нечем, прошу вернуть топливо: {} шт.", this.долг);
      }
   }

   net.minecraft.core.BlockPos сломана() {
      return this.сломана;
   }

   net.minecraft.world.entity.player.Player сломалКто(net.minecraft.server.level.ServerLevel мир) {
      return this.сломалКто == null ? null : мир.getPlayerByUUID(this.сломалКто);
   }

   void сломануЗабыть() {
      this.сломана = null;
      this.сЗемли = 0;
      this.сЗемлиТоплива = 0;
      this.сломалКто = null;
   }

   private void печкуСломали(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      this.сломана = this.плавит;
      this.сЗемлиБыло = ЖелезныеВещи.слитковУНего(who) + ЖелезныеВещи.сырьяУНего(who);
      this.сломанаСвоя = this.плавит.equals(this.печка);
      this.сЗемли = this.моёВПечке();
      this.сЗемлиТоплива = Math.max(0, this.былоТоплива);
      this.сломалКто = Печка.ктоСломал(мир, this.плавит);
      if (this.сломанаСвоя) {
         this.печка = null;
      }

      McFriend.LOGGER
         .info(
            "Боря: железо — печки {} больше нет ({}), моего было: железа {}, топлива {}; сломал {}",
            new Object[]{
               this.плавит.toShortString(), this.сломанаСвоя ? "моя" : "не моя", this.сЗемли, this.сЗемлиТоплива, this.сломалКто == null ? "не игрок" : "игрок"
            }
         );
      net.minecraft.world.item.Item чем = this.былоТопливо;
      this.кончить();
      this.былоТопливо = чем;
   }

   void подобратьСЗемли(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.сломана != null) {
         List<net.minecraft.world.entity.item.ItemEntity> лежит = мир.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(this.сломана).inflate(5.0), net.minecraft.world.entity.Entity::isAlive);
         int сам = Math.max(0, ЖелезныеВещи.слитковУНего(who) + ЖелезныеВещи.сырьяУНего(who) - this.сЗемлиБыло);
         int железа = Math.max(0, this.сЗемли - сам);
         int топлива = this.сЗемлиТоплива;
         boolean печка = false;

         for (net.minecraft.world.entity.item.ItemEntity е : лежит) {
            net.minecraft.world.item.ItemStack s = е.getItem();
            int беру = 0;
            if (железа > 0 && ЖелезныеВещи.железо(s)) {
               беру = Math.min(железа, s.getCount());
            } else if (топлива > 0 && this.былоТопливо != net.minecraft.world.item.Items.AIR && s.is(this.былоТопливо)) {
               беру = Math.min(топлива, s.getCount());
            } else if (this.сломанаСвоя && !печка && s.is(net.minecraft.world.item.Items.FURNACE)) {
               беру = 1;
            }

            if (беру > 0) {
               net.minecraft.world.item.ItemStack взял = s.split(беру);
               net.minecraft.world.item.ItemStack остаток = who.stow(взял.copy());
               int легло = беру - остаток.getCount();
               if (!остаток.isEmpty()) {
                  s.grow(остаток.getCount());
               }

               if (ЖелезныеВещи.железо(взял)) {
                  железа -= легло;
               } else if (взял.is(net.minecraft.world.item.Items.FURNACE)) {
                  печка = легло > 0;
               } else {
                  топлива -= легло;
               }

               if (s.isEmpty()) {
                  е.discard();
               } else {
                  е.setItem(s);
               }
            }
         }

         McFriend.LOGGER
            .info(
               "Боря: железо — подобрал у сломанной печки: железа {} из {} (сам по дороге {}), топлива {} из {}, печку {}",
               new Object[]{this.сЗемли - железа, this.сЗемли, сам, this.сЗемлиТоплива - топлива, this.сЗемлиТоплива, печка}
            );
         net.minecraft.world.entity.player.Player кто = this.сломалКто(мир);
         if (железа > 0 && кто != null && кто.isAlive()) {
            this.долг = железа;
            this.долгЧто = ЗапасЖелеза.Что.РУДА;
            this.долгКто = кто.getUUID();
            this.долгВещь = net.minecraft.world.item.Items.RAW_IRON;
            McFriend.LOGGER.info("Боря: железо — {} моего железа с земли подобрал ты: прошу вернуть", железа);
         }

         if (this.сломанаСвоя && Печка.вМешке(who)) {
            net.minecraft.core.BlockPos куда = ДеревянныеВещи.можноПоставить(мир, who, this.сломана) ? this.сломана : ДеревянныеВещи.гдеПоставить(мир, who, this.сломана);
            if (куда != null && Печка.поставить(who, мир, куда)) {
               this.печка = куда.immutable();
               McFriend.LOGGER.info("Боря: железо — поставил свою печку снова {}", куда.toShortString());
            }
         }

         this.сломануЗабыть();
         this.пересчитать();
      }
   }

   void наказать(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.server.level.ServerPlayer кто) {
      int отнял = кто == null ? 0 : Печка.отнять(кто, this.долгЧто, this.долгВещь, this.долг);
      int моё = this.моёВПечке();
      int слитков = моё + (this.долгЧто == ЗапасЖелеза.Что.ТОПЛИВО ? 0 : this.долг);
      if (this.плавит != null && моё > 0) {
         Печка.убратьМоё(мир, this.плавит, моё);
      }

      McFriend.LOGGER
         .info("Боря: железо — не вернул: долг {} {}, отнял у тебя {}, беру всё сплавленное: {} слитков", new Object[]{this.долг, this.долгЧто, отнял, слитков});
      int осталось = слитков;

      while (осталось > 0) {
         int n = Math.min(осталось, 64);
         net.minecraft.world.item.ItemStack остаток = who.stow(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT, n));
         if (!остаток.isEmpty()) {
            if (who.level() instanceof net.minecraft.server.level.ServerLevel dropWorld) who.spawnAtLocation(dropWorld, остаток);
         }

         осталось -= n;
      }

      this.долг = 0;
      this.долгКто = null;
      this.кончить();
      if (кто != null) {
         кто.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mcfriend.furnace.jerk"));
         long до = мир.getGameTime() + 1200L;
         who.дуться(кто, до);
         who.обиделсяЗаПечку(до);
      }
   }

   public boolean просит(BoryaEntity who, net.minecraft.world.item.ItemStack s) {
      return this.долг > 0 && this.подходитДолгу(who.level(), s)
         ? true
         : ЖелезныеВещи.делает() && ЖелезныеВещи.железо(s) && this.расклад.нужно > this.расклад.слитков + this.расклад.сырья + this.расклад.вПечке;
   }

   private void подобрал(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, List<BoryaEntity.Подобрал> новое) {
      int дали = 0;
      net.minecraft.world.entity.player.Player кто = null;
      BoryaEntity.Подобрал камень = null;

      for (BoryaEntity.Подобрал п : новое) {
         net.minecraft.world.item.ItemStack что = п.что();
         if (п.от() != null) {
            if (this.долг > 0 && this.долгКто != null && this.долгКто.equals(п.от().getUUID()) && this.подходитДолгу(мир, что)) {
               int n = Math.min(this.долг, что.getCount());
               this.долг -= n;
               this.пересчитать();
               McFriend.LOGGER.info("Боря: железо — ты вернул броском {} {}, долг теперь {}", new Object[]{n, что.getItem(), this.долг});
            } else if (ЖелезныеВещи.делает() && ЖелезныеВещи.железо(что)) {
               дали += что.getCount();
               кто = п.от();
            } else if (ДеревянныеВещи.камень(что)) {
               камень = п;
            }
         }
      }

      if (камень != null && this.каменьНаПечку(who, мир, камень)) {
         boolean мало = ДеревянныеВещи.камняУНего(who) < 8;
         who.ответить(мало ? Lines.ПЕЧКА_КАМЕНЬ_МАЛО : Lines.ПЕЧКА_КАМЕНЬ_СПАСИБО, камень.от());
         McFriend.LOGGER
            .info(
               "Боря: железо — ты дал булыжника на печку, у него теперь {} из {}, он просил: {}",
               new Object[]{ДеревянныеВещи.камняУНего(who), 8, мало ? "спасибо, но мало" : "спасибо"}
            );
      }

      if (дали > 0) {
         ЖелезныеВещи.Расклад р = ЖелезныеВещи.посчитать(who, мир);
         int было = Math.max(0, р.всего() - дали);
         if (было < р.нужно) {
            who.ответить(this.просил ? Lines.ЖЕЛЕЗО_СПАСИБО : Lines.ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ, кто);
         }

         this.пересчитать();
         McFriend.LOGGER
            .info("Боря: железо — ты дал железа {}, было {}, нужно {}, {}", new Object[]{дали, было, р.нужно, this.просил ? "он просил" : "он не просил"});
      }
   }

   public void тик(BoryaEntity who) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир) {
         BoryaEntity.Подобрал последнее = who.подобрал();
         if (последнее != null && последнее.когда() > this.виделДо) {
            List<BoryaEntity.Подобрал> новое = new ArrayList<>();

            for (BoryaEntity.Подобрал п : who.подобрано()) {
               if (п.когда() > this.виделДо) {
                  новое.add(п);
               }
            }

            this.виделДо = последнее.когда();
            this.подобрал(who, мир, новое);
         }

         if (who.tickCount % 20 == 0) {
            ЖелезныеВещи.Расклад р = this.расклад(who, мир);
            this.вОкне = ЖелезныеВещи.маска(р);
            if (р.неХватает() <= 0) {
               this.просил = false;
            }

            if (ДеревянныеВещи.камняУНего(who) >= 8 || Печка.вМешке(who)) {
               this.просилКамень = false;
            }
         }

         this.следить(who, мир);
      }
   }

   void проверить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      this.следить(who, мир);
   }

   private void следить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир) {
      if (this.плавит != null && мир.isLoaded(this.плавит)) {
         net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity печь = Печка.тут(мир, this.плавит);
         if (печь == null) {
            this.печкуСломали(who, мир);
         } else if (this.былоРуды < 0) {
            this.снять(мир);
         } else {
            int руды = Печка.руды(печь);
            int слитков = Печка.слитков(печь);
            net.minecraft.world.item.ItemStack вТопке = печь.getItem(1);
            int дельта = руды + слитков - this.былоРуды - this.былоСлитков;
            if (дельта > 0) {
               int вернул = this.долг > 0 && this.долгЧто != ЗапасЖелеза.Что.ТОПЛИВО ? Math.min(this.долг, дельта) : 0;
               this.долг -= вернул;
               this.положил += вернул;
               this.чужого += дельта - вернул;
               this.пересчитать();
               McFriend.LOGGER.info("Боря: железо — в мою печку подложили {}: вернул долг {}, твоего теперь {}", new Object[]{дельта, вернул, this.чужого});
            } else if (дельта < 0) {
               int ушло = -дельта;
               int твоё = Math.min(this.чужого, ушло);
               this.чужого -= твоё;
               ушло -= твоё;
               if (ушло > 0) {
                  net.minecraft.server.level.ServerPlayer кто = Печка.ктоУПечки(мир, this.плавит);
                  ушло = Math.min(ушло, this.моёВПечке());
                  this.положил -= ушло;
                  if (кто != null && ушло > 0) {
                     boolean слитки = слитков < this.былоСлитков;
                     this.долг = (this.долгЧто == ЗапасЖелеза.Что.ТОПЛИВО ? 0 : this.долг) + ушло;
                     this.долгЧто = слитки ? ЗапасЖелеза.Что.СЛИТКИ : ЗапасЖелеза.Что.РУДА;
                     this.долгКто = кто.getUUID();
                     this.долгВещь = слитки ? net.minecraft.world.item.Items.IRON_INGOT : net.minecraft.world.item.Items.RAW_IRON;
                     McFriend.LOGGER.info("Боря: железо — ты забрал из моей печки {} {}, долг {}", new Object[]{ушло, this.долгЧто, this.долг});
                  } else {
                     McFriend.LOGGER.info("Боря: железо — из моей печки пропало {} железа, рядом никого", ушло);
                  }

                  this.пересчитать();
               }
            }

            if (вТопке.getCount() < this.былоТоплива) {
               int ушло = this.былоТоплива - вТопке.getCount();
               int полный = this.былоТопливо == null ? 0 : ((net.donila.friend.mixin.FurnaceFuelAccess)печь).borya$burnDuration(мир, new net.minecraft.world.item.ItemStack(this.былоТопливо));
               int горит = Печка.горит(мир, печь);
               if (полный > 0 && горит >= полный - 2) {
                  ушло--;
               }

               net.minecraft.server.level.ServerPlayer кто = ушло > 0 ? Печка.ктоУПечки(мир, this.плавит) : null;
               if (кто != null) {
                  this.топливаЗабрали += ушло;
                  this.топливоКто = кто.getUUID();
                  McFriend.LOGGER.info("Боря: железо — ты забрал из моей печки топливо: {} шт.", ушло);
               }
            } else if (вТопке.getCount() > this.былоТоплива && this.долг > 0 && this.долгЧто == ЗапасЖелеза.Что.ТОПЛИВО) {
               this.долг = Math.max(0, this.долг - (вТопке.getCount() - this.былоТоплива));
               McFriend.LOGGER.info("Боря: железо — топливо вернули в печку, долг {}", this.долг);
            }

            this.былоРуды = руды;
            this.былоСлитков = слитков;
            this.былоТоплива = вТопке.getCount();
            if (!вТопке.isEmpty()) {
               this.былоТопливо = вТопке.getItem();
            }
         }
      }
   }

   public void сброс() {
      this.кончить();
      this.печка = null;
      this.уличная = false;
      this.просил = false;
      this.просилНужно = 0;
      this.просилКамень = false;
      this.долг = 0;
      this.долгКто = null;
      this.топливаЗабрали = 0;
      this.топливоКто = null;
      this.сломануЗабыть();
      this.ставитПечку = false;
      this.пересчитать();
   }

   public void назначитьПечку(net.minecraft.core.BlockPos где) {
      this.печка(где, false);
   }

   public void сохранить(net.minecraft.nbt.CompoundTag t) {
      t.putBoolean("ЖелезоПросил", this.просил);
      t.putInt("ЖелезоПросилНужно", this.просилНужно);
      t.putBoolean("ЖелезоПросилКамень", this.просилКамень);
      if (this.печка != null) {
         t.putLong("ЖелезоПечка", this.печка.asLong());
         t.putBoolean("ЖелезоПечкаНаУлице", this.уличная);
      }

      if (this.плавит != null) {
         t.putLong("ЖелезоПлавит", this.плавит.asLong());
         t.putInt("ЖелезоПоложил", this.положил);
         t.putInt("ЖелезоЗабрал", this.забрал);
         t.putInt("ЖелезоЧужого", this.чужого);
         t.putBoolean("ЖелезоСказалУПечки", this.сказалУПечки);
      }

      if (this.долг > 0 && this.долгКто != null) {
         t.putInt("ЖелезоДолг", this.долг);
         t.putInt("ЖелезоДолгЧто", this.долгЧто.ordinal());
         t.store("ЖелезоДолгКто", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, this.долгКто);
         t.putString("ЖелезоДолгВещь", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this.долгВещь).toString());
      }

      if (this.сломана != null) {
         t.putLong("ЖелезоСломана", this.сломана.asLong());
         t.putBoolean("ЖелезоСломанаСвоя", this.сломанаСвоя);
         t.putInt("ЖелезоСЗемли", this.сЗемли);
         t.putInt("ЖелезоСЗемлиТоплива", this.сЗемлиТоплива);
         t.putString("ЖелезоТопливо", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this.былоТопливо).toString());
         if (this.сломалКто != null) {
            t.store("ЖелезоСломалКто", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, this.сломалКто);
         }
      }
   }

   public void прочитать(net.minecraft.nbt.CompoundTag t) {
      this.просил = t.getBoolean("ЖелезоПросил").orElse(false);
      this.просилНужно = t.getInt("ЖелезоПросилНужно").orElse(0);
      this.просилКамень = t.getBoolean("ЖелезоПросилКамень").orElse(false);
      this.печка = t.contains("ЖелезоПечка") ? net.minecraft.core.BlockPos.of(t.getLong("ЖелезоПечка").orElse(0L)) : null;
      this.уличная = t.getBoolean("ЖелезоПечкаНаУлице").orElse(false);
      this.плавит = t.contains("ЖелезоПлавит") ? net.minecraft.core.BlockPos.of(t.getLong("ЖелезоПлавит").orElse(0L)) : null;
      this.положил = t.getInt("ЖелезоПоложил").orElse(0);
      this.забрал = t.getInt("ЖелезоЗабрал").orElse(0);
      this.чужого = t.getInt("ЖелезоЧужого").orElse(0);
      this.сказалУПечки = t.getBoolean("ЖелезоСказалУПечки").orElse(false);
      this.былоРуды = -1;
      this.долг = t.read("ЖелезоДолгКто", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? t.getInt("ЖелезоДолг").orElse(0) : 0;
      this.долгЧто = ЗапасЖелеза.Что.values()[Math.floorMod(t.getInt("ЖелезоДолгЧто").orElse(0), ЗапасЖелеза.Что.values().length)];
      this.долгКто = t.read("ЖелезоДолгКто", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? t.read("ЖелезоДолгКто", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;
      this.долгВещь = вещь(t.getString("ЖелезоДолгВещь").orElse(""));
      this.сломана = t.contains("ЖелезоСломана") ? net.minecraft.core.BlockPos.of(t.getLong("ЖелезоСломана").orElse(0L)) : null;
      this.сломанаСвоя = t.getBoolean("ЖелезоСломанаСвоя").orElse(false);
      this.сЗемли = t.getInt("ЖелезоСЗемли").orElse(0);
      this.сЗемлиТоплива = t.getInt("ЖелезоСЗемлиТоплива").orElse(0);
      this.былоТопливо = вещь(t.getString("ЖелезоТопливо").orElse(""));
      this.сломалКто = t.read("ЖелезоСломалКто", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).isPresent() ? t.read("ЖелезоСломалКто", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow() : null;
      this.пересчитать();
   }

   private static net.minecraft.world.item.Item вещь(String имя) {
      net.minecraft.resources.Identifier id = имя.isEmpty() ? null : net.minecraft.resources.Identifier.tryParse(имя);
      return id == null ? net.minecraft.world.item.Items.AIR : (net.minecraft.world.item.Item)net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(id);
   }

   public static enum Что {
      СЛИТКИ,
      РУДА,
      ТОПЛИВО;
   }
}
