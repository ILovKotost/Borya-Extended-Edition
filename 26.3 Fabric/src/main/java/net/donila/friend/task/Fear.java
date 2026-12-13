package net.donila.friend.task;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Terrain;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Sounds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class Fear implements Task {
   static final int RANK = 3;
   static final double БЛИЗКО = 3.0;
   static final long ИСПУГ_НЕ_ЧАЩЕ = 600L;
   static final double ОТЛЕТЕЛА = 6.0;
   private net.minecraft.world.entity.Entity испугалсяКого;
   private long испугалсяВ = -1000L;
   static final double БЕЖАТЬ_ОТ = 6.0;
   static final double БЕЖАТЬ_ДО = 9.0;
   static final double ПОДАЛЬШЕ = 6.0;
   static final int ПОПЫТОК = 24;
   static final int БЕЖАТЬ_ТИКОВ = 200;
   static final int СМОТРЕТЬ_ОТ = 100;
   static final int СМОТРЕТЬ_ДО = 200;
   static final double ПЯТИТЬСЯ_ДО = 5.0;
   static final int ПЯТИТЬСЯ_ТИКОВ = 100;
   static final double ДАЛЕКО = 24.0;
   private Fear.Phase phase = Fear.Phase.DONE;
   private net.minecraft.world.entity.Entity страшный;
   private int left;
   private int trip = -1;
   private int прошло;
   static final double ЛИЦОМ_ХОД = 0.35;
   static final float ПЯТИТЬСЯ_ХОД = 0.3F;
   private static final double НАЗАД_В_ПРЫЖКЕ = 0.1;

   @Override
   public String name() {
      return "страх";
   }

   @Override
   public int rank() {
      return 3;
   }

   @Override
   public String doing() {
      return this.phase.label;
   }

   @Override
   public boolean claims(BoryaEntity who) {
      if (this.испугалсяКого != null && (!this.испугалсяКого.isAlive() || this.испугалсяКого.distanceTo(who) > 6.0)) {
         this.испугалсяКого = null;
      }

      Task сейчас = who.tasks().current();
      return сейчас != null
            && !(сейчас instanceof NothingToDo)
            && !(сейчас instanceof Afar)
            && !(сейчас instanceof Tell)
            && !(сейчас instanceof Wood)
            && !(сейчас instanceof HomeIdle)
         ? false
         : страшный(who, 3.0) != null;
   }

   @Override
   public void begin(BoryaEntity who) {
      this.страшный = страшный(who, 3.0);
      this.trip = -1;
      if (this.страшный == null) {
         this.phase = Fear.Phase.DONE;
      } else {
         this.испугаться(who);
      }
   }

   @Override
   public void tick(BoryaEntity who) {
      if (this.phase != Fear.Phase.DONE) {
         net.minecraft.world.entity.Entity он = this.страшный;
         if (он != null && он.isAlive() && !он.isRemoved() && !(он.distanceTo(who) > 24.0) && !Threat.угроза(он)) {
            this.прошло++;
            switch (this.phase) {
               case RUN:
                  boolean дошёл = !this.идёт(who);
                  if (дошёл || this.прошло > 200) {
                     if (!дошёл) {
                        who.stop();
                     }

                     who.удирает(false);
                     this.смотреть(who);
                  }
                  break;
               case BACK:
                  if (он.distanceTo(who) >= 5.0 || this.прошло > 100 || !шагНазад(who, он)) {
                     who.крадётся(false);
                     this.смотреть(who);
                  }
                  break;
               case WATCH:
                  who.eyes().смотреть(он);
                  net.minecraft.world.entity.Entity рядом = страшный(who, 3.0);
                  if (рядом != null) {
                     this.страшный = рядом;
                     this.испугаться(who);
                     return;
                  }

                  if (--this.left <= 0) {
                     this.кончить(who);
                  }
            }
         } else {
            this.кончить(who);
         }
      }
   }

   @Override
   public void end(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.hurry(false);
      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.eyes().отпустить();
      this.phase = Fear.Phase.DONE;
      this.страшный = null;
      this.trip = -1;
   }

   @Override
   public boolean done(BoryaEntity who) {
      return this.phase == Fear.Phase.DONE;
   }

   private void испугаться(BoryaEntity who) {
      net.minecraft.world.entity.Entity он = this.страшный;
      net.minecraft.resources.Identifier вид = Lines.имя(он);
      long сейчас = who.level().getGameTime();
      boolean тотЖеИспуг = он == this.испугалсяКого && сейчас - this.испугалсяВ < 600L;
      if (!тотЖеИспуг) {
         this.испугалсяКого = он;
         this.испугалсяВ = сейчас;
      }

      Lines.Фраза фраза = null;
      if (!тотЖеИспуг && !who.молчитБезТебя() && who.said().можно(вид, сейчас)) {
         фраза = Lines.про(он, who.met(), who.getRandom());
      }

      if (фраза != null && !фраза.пусто()) {
         who.said().сказал(вид, сейчас);
         who.met().встретил(вид);
         who.bubble().сказать(фраза, this);
         who.eyes().выходка(фраза.взглядНачала(), фраза.прогон(0));
         McFriend.LOGGER.info("Боря: испугался {} — «{}»", вид, фраза.текст());
      } else if (!тотЖеИспуг) {
         Sounds.ай(who);
         who.eyes().выходка(5, 1.5F);
         McFriend.LOGGER.info("Боря: испугался {} — молча, кричал меньше минуты назад", вид);
      }

      this.прошло = 0;
      if (фраза != null && фраза.пятится()) {
         this.phase = Fear.Phase.BACK;
         who.stop();
         who.крадётся(true);
         who.eyes().смотреть(он);
      } else {
         net.minecraft.core.BlockPos куда = this.куда(who, он);
         if (куда == null) {
            McFriend.LOGGER.info("Боря: бежать от {} некуда — смотрю отсюда", вид);
            this.смотреть(who);
         } else {
            this.phase = Fear.Phase.RUN;
            who.безЛопаты(true);
            who.удирает(true);
            who.eyes().отпустить();
            who.sendTo(куда);
            this.trip = who.trip();
         }
      }
   }

   private void смотреть(BoryaEntity who) {
      this.phase = Fear.Phase.WATCH;
      this.left = 100 + who.getRandom().nextInt(101);
      this.trip = -1;
      who.безЛопаты(false);
      who.удирает(false);
      if (this.страшный != null) {
         who.eyes().смотреть(this.страшный);
      }
   }

   private void кончить(BoryaEntity who) {
      if (this.идёт(who)) {
         who.stop();
      }

      who.hurry(false);
      who.удирает(false);
      who.безЛопаты(false);
      who.крадётся(false);
      who.eyes().отпустить();
      this.phase = Fear.Phase.DONE;
      this.страшный = null;
   }

   private boolean идёт(BoryaEntity who) {
      return this.trip >= 0 && who.trip() == this.trip;
   }

   private net.minecraft.core.BlockPos куда(BoryaEntity who, net.minecraft.world.entity.Entity он) {
      net.minecraft.core.BlockPos рядомСТобой = this.куда(who, он, true);
      return рядомСТобой != null ? рядомСТобой : this.куда(who, он, false);
   }

   private net.minecraft.core.BlockPos куда(BoryaEntity who, net.minecraft.world.entity.Entity он, boolean поводок) {
      net.minecraft.util.RandomSource жребий = who.getRandom();
      Spots.Columns колонны = Spots.of(who.level());
      net.minecraft.world.entity.player.Player игрок = игрок(who);
      double прочьX = who.getX() - он.getX();
      double прочьZ = who.getZ() - он.getZ();
      double прочь = Math.hypot(прочьX, прочьZ) < 0.01 ? жребий.nextDouble() * Math.PI * 2.0 : Math.atan2(прочьZ, прочьX);

      for (int попытка = 0; попытка < 24; попытка++) {
         double угол = прочь + (жребий.nextDouble() - 0.5) * Math.PI;
         double даль = 6.0 + жребий.nextDouble() * 3.0;
         int x = net.minecraft.util.Mth.floor(who.getX() + Math.cos(угол) * даль);
         int z = net.minecraft.util.Mth.floor(who.getZ() + Math.sin(угол) * даль);
         if (колонны.loaded(x, z) && (!поводок || игрок == null || !(Math.hypot(x + 0.5 - игрок.getX(), z + 0.5 - игрок.getZ()) > 24.0))) {
            net.minecraft.core.BlockPos клетка = Spots.ground(who.level(), x, z, who.getBlockY(), 3, 3, who.getBbHeight());
            if (клетка != null && !(net.minecraft.world.phys.Vec3.atBottomCenterOf(клетка).distanceTo(он.position()) < 6.0)) {
               return клетка;
            }
         }
      }

      return null;
   }

   private static net.minecraft.world.entity.player.Player игрок(BoryaEntity who) {
      return who.level()
         .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 64.0, entity -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
   }

   static boolean шагНазад(BoryaEntity who, net.minecraft.world.entity.Entity он) {
      if (!шагНазад(who, он.getX(), он.getZ())) {
         return false;
      } else {
         who.eyes().смотреть(он);
         return true;
      }
   }

   static boolean лицомК(BoryaEntity who, net.minecraft.world.entity.Entity он, net.minecraft.core.BlockPos куда) {
      double кX = он.getX() - who.getX();
      double кZ = он.getZ() - who.getZ();
      double идтиX = куда.getX() + 0.5 - who.getX();
      double идтиZ = куда.getZ() + 0.5 - who.getZ();
      double идти = Math.hypot(идтиX, идтиZ);
      if (!(Math.hypot(кX, кZ) < 0.01)
         && !(идти < 0.01)
         && ровно(who, net.minecraft.core.BlockPos.containing(who.getX() + идтиX / идти * 0.8, who.getY(), who.getZ() + идтиZ / идти * 0.8))) {
         float лицом = (float)(net.minecraft.util.Mth.atan2(кZ, кX) * 180.0F / (float)Math.PI) - 90.0F;
         who.setYRot(лицом);
         who.setYBodyRot(лицом);
         double sin = net.minecraft.util.Mth.sin(лицом * (float) (Math.PI / 180.0));
         double cos = net.minecraft.util.Mth.cos(лицом * (float) (Math.PI / 180.0));
         who.ходом((float)((идтиZ * cos - идтиX * sin) / идти), (float)((идтиX * cos + идтиZ * sin) / идти), 0.35);
         who.eyes().смотреть(он);
         return true;
      } else {
         return false;
      }
   }

   static void телом(BoryaEntity who, net.minecraft.world.entity.Entity он) {
      double кX = он.getX() - who.getX();
      double кZ = он.getZ() - who.getZ();
      if (!(Math.hypot(кX, кZ) < 0.01)) {
         float лицом = (float)(net.minecraft.util.Mth.atan2(кZ, кX) * 180.0F / (float)Math.PI) - 90.0F;
         who.setYRot(лицом);
         who.setYBodyRot(лицом);
      }
   }

   static boolean шагНазад(BoryaEntity who, net.minecraft.world.phys.Vec3 точка) {
      if (!шагНазад(who, точка.x, точка.z)) {
         return false;
      } else {
         who.eyes().смотреть(точка, false);
         return true;
      }
   }

   private static boolean шагНазад(BoryaEntity who, double отX, double отZ) {
      double кX = отX - who.getX();
      double кZ = отZ - who.getZ();
      double длина = Math.hypot(кX, кZ);
      if (длина < 0.01) {
         return false;
      } else {
         net.minecraft.core.BlockPos сзади = net.minecraft.core.BlockPos.containing(who.getX() - кX / длина * 0.8, who.getY(), who.getZ() - кZ / длина * 0.8);
         if (!ровно(who, сзади)) {
            return false;
         } else {
            float лицом = (float)(net.minecraft.util.Mth.atan2(кZ, кX) * 180.0F / (float)Math.PI) - 90.0F;
            who.setYRot(лицом);
            who.setYBodyRot(лицом);
            who.getMoveControl().strafe(-0.3F, 0.0F);
            return true;
         }
      }
   }

   static void назадВПрыжке(BoryaEntity who, net.minecraft.world.entity.Entity он, net.minecraft.core.BlockPos ноги) {
      double кX = он.getX() - who.getX();
      double кZ = он.getZ() - who.getZ();
      double длина = Math.hypot(кX, кZ);
      if (!(длина < 0.01)) {
         for (double шаг : new double[]{0.8, 1.4}) {
            if (!ровно(who, ноги, net.minecraft.core.BlockPos.containing(who.getX() - кX / длина * шаг, ноги.getY(), who.getZ() - кZ / длина * шаг))) {
               return;
            }
         }

         who.setDeltaMovement(-кX / длина * 0.1, who.getDeltaMovement().y, -кZ / длина * 0.1);
      }
   }

   private static boolean ровно(BoryaEntity who, net.minecraft.core.BlockPos клетка) {
      return ровно(who, who.blockPosition(), клетка);
   }

   private static boolean ровно(BoryaEntity who, net.minecraft.core.BlockPos ноги, net.minecraft.core.BlockPos клетка) {
      net.minecraft.world.level.block.state.BlockState здесь = who.level().getBlockState(ноги);
      net.minecraft.world.level.block.state.BlockState там = who.level().getBlockState(клетка);
      if (!Terrain.wet(там) && !Terrain.climbable(там)) {
         return !Terrain.standable(who.level(), клетка, who.getBbHeight(), там)
            ? false
            : клетка.getY() == ноги.getY()
               && Math.abs(Terrain.footHeight(who.level(), клетка, там) - Terrain.footHeight(who.level(), ноги, здесь)) < 0.6;
      } else {
         return false;
      }
   }

   static net.minecraft.world.entity.Entity страшный(BoryaEntity who, double радиус) {
      List<net.minecraft.world.entity.Mob> рядом = who.level()
         .getEntitiesOfClass(net.minecraft.world.entity.Mob.class, who.getBoundingBox().inflate(радиус), ктоx -> ктоx.isAlive() && Lines.боится(ктоx) && !Threat.угроза(ктоx));
      net.minecraft.world.entity.Entity ближний = null;
      double ближе = радиус * радиус;

      for (net.minecraft.world.entity.Mob кто : рядом) {
         double даль = кто.distanceToSqr(who);
         if (даль <= ближе) {
            ближе = даль;
            ближний = кто;
         }
      }

      return ближний;
   }

   private static enum Phase {
      RUN("убегает от пчелы"),
      BACK("пятится от пчелы"),
      WATCH("смотрит издалека"),
      DONE("отбоялся");

      final String label;

      private Phase(String label) {
         this.label = label;
      }
   }
}
