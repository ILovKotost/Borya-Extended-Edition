package net.donila.friend.task;

import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Lines;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

public final class Инвентарь {
   public static final double С_КНОПКОЙ = 32.0;
   public static final double БЕЗ_КНОПКИ = 64.0;
   public static final double ТЫ_БЛИЖЕ = 10.0;
   static final long ВЫКИНУЛ_ПЕРЕРЫВ = 1200L;
   static final long НЕ_ДОШЁЛ_ПЕРЕРЫВ = 2400L;
   static final int СМОТРЕТЬ_КАЖДЫЕ = 40;
   private Инвентарь.Запрос запрос;
   private boolean предупредил;
   private long выкинулФразаВ = -4611686018427387904L;
   private long неДошёлДо = -4611686018427387904L;
   private long смотрелВ = -4611686018427387904L;
   private net.minecraft.world.entity.item.ItemEntity некудаПро;
   private long некудаДо;
   static final int НЕКУДА_ПЕРЕРЫВ = 100;

   public Инвентарь.Запрос запрос() {
      return this.запрос;
   }

   void снятьЗапрос() {
      this.запрос = null;
   }

   void разгрузился() {
      this.предупредил = false;
   }

   void неДошёл(long сейчас) {
      this.неДошёлДо = сейчас + 2400L;
   }

   net.minecraft.core.BlockPos сундук(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, double даль) {
      return мир.getGameTime() < this.неДошёлДо ? null : Лишнее.сундук(who, мир, даль);
   }

   public static net.minecraft.world.entity.player.Player ты(BoryaEntity who) {
      return who.level()
         .getNearestPlayer(who.getX(), who.getY(), who.getZ(), 10.0, кто -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(кто) && кто.isAlive());
   }

   public void подбор(BoryaEntity who, net.minecraft.world.phys.AABB коробка, Predicate<net.minecraft.world.entity.item.ItemEntity> берёт) {
      if (who.level() instanceof net.minecraft.server.level.ServerLevel мир && who.bag() instanceof net.minecraft.world.SimpleContainer мешок && Лишнее.забит(who)) {
         long сейчас = мир.getGameTime();
         this.предупредить(who, мир, сейчас);
         if (this.запрос == null || сейчас - this.запрос.когда() > 40L) {
            for (net.minecraft.world.entity.item.ItemEntity e : мир.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, коробка, ex -> ex.isAlive() && берёт.test(ex) && !мешок.canAddItem(ex.getItem()))) {
               if (e != this.некудаПро || сейчас >= this.некудаДо) {
                  boolean подарок = e.getOwner() instanceof net.minecraft.world.entity.player.Player;
                  if (подарок || Лишнее.нужнаДелу(who, e)) {
                     this.неВлезло(who, мир, e, подарок, сейчас);
                     return;
                  }
               }
            }
         }
      }
   }

   private void неВлезло(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, net.minecraft.world.entity.item.ItemEntity e, boolean подарок, long сейчас) {
      boolean кнопка = who.switched("ходить за мной");
      double даль = кнопка ? 32.0 : 64.0;
      net.minecraft.core.BlockPos сундук = this.сундук(who, мир, даль);
      String что = e.getItem().getHoverName().getString();
      if (сундук == null || !кнопка && подарок) {
         if (сундук != null) {
            this.некудаПро = e;
            this.некудаДо = сейчас + 100L;
         } else {
            net.minecraft.world.item.ItemStack выкинул = Лишнее.выкинуть(who);
            if (выкинул.isEmpty()) {
               McFriend.LOGGER.info("Боря: инвентарь забит, {} не влезает, выкинуть нечего — лежит", что);
               this.некудаПро = e;
               this.некудаДо = сейчас + 100L;
            } else {
               McFriend.LOGGER
                  .info(
                     "Боря: инвентарь забит, до сундука не дойти — выкинул {} ×{}, беру {}",
                     new Object[]{выкинул.getHoverName().getString(), выкинул.getCount(), что}
                  );
               who.притянуть(e);
               net.minecraft.world.entity.player.Player ты = ты(who);
               if (ты != null && сейчас - this.выкинулФразаВ >= 1200L && !who.злится() && who.ответить(Lines.ИНВ_ВЫКИНУЛ, ты)) {
                  this.выкинулФразаВ = сейчас;
               }
            }
         }
      } else {
         this.запрос = new Инвентарь.Запрос(e, сейчас, даль, кнопка);
         McFriend.LOGGER
            .info(
               "Боря: инвентарь забит, {} не влезает — схожу разгрузиться в сундук {}{}",
               new Object[]{что, сундук.toShortString(), кнопка ? " (с «Иди за мной», догоню)" : ""}
            );
      }
   }

   private void предупредить(BoryaEntity who, net.minecraft.server.level.ServerLevel мир, long сейчас) {
      if (!this.предупредил && who.switched("ходить за мной") && сейчас - this.смотрелВ >= 40L && !who.злится()) {
         Task дело = who.tasks().current();
         if (дело == null || дело instanceof Follow) {
            this.смотрелВ = сейчас;
            net.minecraft.world.entity.player.Player ты = ты(who);
            if (ты != null && Лишнее.мест(who) != 0 && this.сундук(who, мир, 32.0) == null) {
               if (who.ответить(Lines.ИНВ_ЗАБИТ, ты)) {
                  this.предупредил = true;
                  McFriend.LOGGER.info("Боря: инвентарь забит, дом далеко — сказал тебе, что неплохо бы домой разгрузиться");
               }
            }
         }
      }
   }

   public net.minecraft.nbt.CompoundTag save() {
      net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
      t.putBoolean("Предупредил", this.предупредил);
      t.putLong("ВыкинулФраза", this.выкинулФразаВ);
      t.putLong("НеДошёлДо", this.неДошёлДо);
      return t;
   }

   public void load(net.minecraft.nbt.CompoundTag t) {
      this.предупредил = t.getBoolean("Предупредил").orElse(false);
      this.выкинулФразаВ = t.contains("ВыкинулФраза") ? t.getLong("ВыкинулФраза").orElse(0L) : -4611686018427387904L;
      this.неДошёлДо = t.contains("НеДошёлДо") ? t.getLong("НеДошёлДо").orElse(0L) : -4611686018427387904L;
   }

   public record Запрос(net.minecraft.world.entity.item.ItemEntity вещь, long когда, double даль, boolean кнопка) {
   }
}
