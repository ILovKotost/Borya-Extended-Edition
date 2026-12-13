package net.donila.friend.nodes;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.diary.Diary;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.mind.Settings;
import net.donila.friend.talk.TalkAction;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Spots;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;

public final class Words {
   static final String ДА = "да";
   static final String НЕТ = "нет";
   static final int COSTLY_EVERY = 20;
   private static final Set<String> METERS = Set.of("сытость", "отношения", "желание внимания");
   static final double FAR = 64.0;
   static final int ГЛЯНУТЬ_ОТДАВАЯ = 30;
   private static final Set<String> EVENTS = Set.of("игрок дал");
   private static final int FULL = 20;

   private Words() {
   }

   private static String yes(boolean answer) {
      return answer ? "да" : "нет";
   }

   public static Question costly(Question question) {
      return new Question() {
         private int askedAt = Integer.MIN_VALUE;
         private String answer;
         private net.minecraft.world.entity.player.Player player;

         @Override
         public String ask(Run run) {
            int now = run.who.tickCount;
            if (this.answer != null && now >= this.askedAt && now - this.askedAt < 20) {
               run.player = this.player;
               return this.answer;
            } else {
               this.answer = question.ask(run);
               this.askedAt = now;
               this.player = run.player;
               return this.answer;
            }
         }
      };
   }

   private static String meter(String name) {
      if (!METERS.contains(name)) {
         throw new IllegalArgumentException("показателя «" + name + "» у Бори нет");
      } else {
         return name;
      }
   }

   public static Question meterBelow(String meter, double number) {
      String name = meter(meter);
      return run -> yes(run.who.meters().value(name) < number);
   }

   public static Question meterAbove(String meter, double number) {
      String name = meter(meter);
      return run -> yes(run.who.meters().value(name) > number);
   }

   public static Question belt(String meter, double[] edges, String... answers) {
      String name = meter(meter);
      if (answers.length != edges.length + 1) {
         throw new IllegalArgumentException("у «" + name + "» поясов " + (edges.length + 1) + ", а ответов " + answers.length);
      } else {
         return run -> {
            Meter m = run.who.meters().get(name);
            if (!Arrays.equals(m.edges(), edges)) {
               throw new IllegalStateException(
                  "границы поясов «"
                     + name
                     + "» у показателя "
                     + Arrays.toString(m.edges())
                     + ", а у этой ноды "
                     + Arrays.toString(edges)
                     + " — собранное из нод протухло, пересобери мод"
               );
            } else {
               return answers[m.level()];
            }
         };
      }
   }

   public static Question sumBelow(String first, String second, double number) {
      String a = meter(first);
      String b = meter(second);
      return run -> yes(run.who.meters().value(a) + run.who.meters().value(b) < number);
   }

   public static Action changeMeter(String meter, double delta) {
      String name = meter(meter);
      return instant(run -> run.who.meters().get(name).add(delta));
   }

   public static Question bagHas(String rule) {
      Predicate<net.minecraft.world.item.ItemStack> fits = Rules.of(rule);
      return run -> yes(Box.has(run.who.bag(), fits));
   }

   public static Question giftMatches(String rule) {
      Predicate<net.minecraft.world.item.ItemStack> fits = Rules.of(rule);
      return run -> yes(!run.gift().isEmpty() && fits.test(run.gift()));
   }

   public static Question chance(double share) {
      return run -> yes(run.who.getRandom().nextDouble() < share);
   }

   public static Question switchOn(String name) {
      if (!"ходить за мной".equals(name) && !"брать из моих сундуков".equals(name)) {
         throw new IllegalArgumentException("галочки «" + name + "» у Бори нет");
      } else {
         return run -> yes(run.who.switched(name));
      }
   }

   public static Question playerNear(double blocks) {
      return run -> {
         run.player = nearest(run.who, blocks);
         return yes(run.player != null);
      };
   }

   static net.minecraft.world.entity.player.Player nearest(BoryaEntity who, double within) {
      return who.level()
         .getNearestPlayer(who.getX(), who.getY(), who.getZ(), within, entity -> net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(entity) && entity.isAlive());
   }

   public static Action lookAt(String what, double seconds, double until) {
      final int from = (int)Math.round(Math.max(0.0, seconds) * 20.0);
      final int to = (int)Math.round(Math.max(0.0, until) * 20.0);
      return new Action() {
         private int left;

         @Override
         public Step start(Run run) {
            this.цель(run);
            this.left = to > from ? from + run.who.getRandom().nextInt(to - from + 1) : from;
            return this.left <= 0 ? Step.DONE : Step.RUNNING;
         }

         @Override
         public Step tick(Run run) {
            if (--this.left > 0) {
               return Step.RUNNING;
            } else {
               run.who.eyes().отпустить();
               run.lookAt = null;
               return Step.DONE;
            }
         }

         @Override
         public void stop(Run run) {
            if (this.left > 0) {
               run.who.eyes().отпустить();
               run.lookAt = null;
            }
         }

         @Override
         public boolean gazes() {
            return true;
         }

         @Override
         public String doing() {
            return "смотрит";
         }

         private void цель(Run run) {
            if ("вперёд себя".equals(what)) {
               run.who.eyes().отпустить();
               run.lookAt = null;
            } else if (!"игрока".equals(what)) {
               throw new IllegalArgumentException("смотреть на «" + what + "» мод пока не умеет");
            } else {
               if (run.player == null) {
                  run.player = Words.nearest(run.who, 64.0);
               }

               if (run.player != null) {
                  run.who.eyes().смотреть(run.player);
               }

               run.lookAt = run.player;
            }
         }
      };
   }

   public static Action goTo(String where) {
      return (Action)(switch (where) {
         case "сундук" -> new ChestWords.Walk();
         case "игрок" -> new Words.PlayerWalk(4.0);
         default -> throw new IllegalArgumentException("идти к «" + where + "» мод пока не умеет");
      });
   }

   public static Action comeTo(double blocks) {
      return new Words.PlayerWalk(blocks);
   }

   public static Question chestNear(String whose, double blocks) {
      if (!"игрока".equals(whose)) {
         throw new IllegalArgumentException("сундуки «" + whose + "» книжка мест пока не различает");
      } else {
         return new ChestWords.Near(blocks);
      }
   }

   public static Action putIntoChest(String rule) {
      return new ChestWords.Put(Rules.of(rule));
   }

   public static Action waitFor(double seconds, double until) {
      final int from = (int)Math.round(Math.max(0.0, seconds) * 20.0);
      final int to = (int)Math.round(Math.max(0.0, until) * 20.0);
      return new Action() {
         private int waited;
         private int ticks;

         @Override
         public Step start(Run run) {
            this.waited = 0;
            this.ticks = to > from ? from + run.who.getRandom().nextInt(to - from + 1) : from;
            return this.ticks <= 0 ? Step.DONE : Step.RUNNING;
         }

         @Override
         public Step tick(Run run) {
            return ++this.waited >= this.ticks ? Step.DONE : Step.RUNNING;
         }

         @Override
         public String doing() {
            return "ждёт";
         }
      };
   }

   public static Question happened(String what, String rule, double minutes) {
      event(what);
      if (minutes < 0.0) {
         throw new IllegalArgumentException("«" + what + "» за " + minutes + " минут — назад журнал не смотрит");
      } else {
         long within = Math.round(minutes * 60.0 * 20.0);
         if (within > Diary.life(what)) {
            throw new IllegalArgumentException(
               "нода спрашивает про «"
                  + what
                  + "» за "
                  + minutes
                  + " минут, а журнал помнит его "
                  + Diary.life(what) / 1200.0
                  + ". Ответ был бы враньём — укороти вопрос или удлини память события"
            );
         } else {
            Predicate<Diary.Entry> fits = anything(rule) ? entry -> true : byRule(Rules.of(rule));
            return run -> yes(run.who.diary().happened(run.who.level().getGameTime(), what, within, fits));
         }
      }
   }

   private static String event(String name) {
      if (!EVENTS.contains(name)) {
         throw new IllegalArgumentException("события «" + name + "» мод не записывает. Есть: " + String.join(", ", EVENTS));
      } else {
         return name;
      }
   }

   private static boolean anything(String rule) {
      return rule == null || rule.isBlank() || "что-нибудь".equals(rule);
   }

   private static Predicate<Diary.Entry> byRule(Predicate<net.minecraft.world.item.ItemStack> fits) {
      return entry -> {
         net.minecraft.world.item.ItemStack thing = thing(entry.thing());
         return !thing.isEmpty() && fits.test(thing);
      };
   }

   static net.minecraft.world.item.ItemStack thing(String name) {
      if (name != null && !name.isEmpty()) {
         net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(name);
         if (id == null) {
            return net.minecraft.world.item.ItemStack.EMPTY;
         } else {
            net.minecraft.world.item.Item item = (net.minecraft.world.item.Item)net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(id);
            return item == net.minecraft.world.item.Items.AIR ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(item);
         }
      } else {
         return net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   public static Action talk(String name, String task, String wait, double seconds, String eye, double look, String... answers) {
      boolean waiting = switch (wait) {
         case "да" -> true;
         case "нет" -> false;
         default -> throw new IllegalArgumentException("ждать ответа — «да» или «нет», а не «" + wait + "»");
      };
      String var13 = eye == null ? "" : eye.trim();

      boolean looking = switch (var13) {
         case "да", "" -> true;
         case "нет" -> false;
         default -> throw new IllegalArgumentException("зрительный контакт — «да» или «нет», а не «" + eye + "»");
      };
      if (name.isBlank()) {
         throw new IllegalArgumentException("у разговора нет имени — не понять, куда писать промт");
      } else {
         int held = look > 0.0 ? (int)Math.round(look * 20.0) : 0;
         return new TalkAction(name.trim(), task, List.of(answers), waiting, (int)Math.round(seconds), looking, held);
      }
   }

   public static Question flagSet(String name) {
      return run -> yes(run.who.notes().flag(name));
   }

   public static Action setFlag(String name) {
      return instant(run -> run.who.notes().flag(name, true));
   }

   public static Action clearFlag(String name) {
      return instant(run -> run.who.notes().flag(name, false));
   }

   public static Question markSet(String name) {
      return run -> yes(run.who.notes().mark(name, run.who.level().getGameTime()));
   }

   public static Action setMark(String name, double seconds) {
      return instant(run -> run.who.notes().mark(name, seconds, run.who.level().getGameTime()));
   }

   public static Question counterReached(String name, double number) {
      return run -> yes(run.who.notes().count(name) >= number);
   }

   public static Action countUp(String name) {
      return instant(run -> run.who.notes().bump(name));
   }

   public static Action resetCounters() {
      return instant(run -> run.who.notes().resetAll());
   }

   public static Question foodThatFits() {
      return run -> {
         Meter satiety = run.who.meters().get("сытость");
         return satiety == null ? "нет" : yes(!Food.best(run.who.bag(), satiety.max() - satiety.value()).isEmpty());
      };
   }

   public static Action eat(String how) {
      boolean modest = switch (how) {
         case "скромное" -> true;
         case "сытное" -> false;
         default -> throw new IllegalArgumentException("есть можно «скромное» или «сытное», а не «" + how + "»");
      };
      return eating(run -> {
         Meter satiety = run.who.meters().get("сытость");
         double room = satiety == null ? 10.0 : satiety.max() - satiety.value();
         net.minecraft.world.item.ItemStack food = modest ? Food.modest(run.who.bag(), room) : Food.best(run.who.bag(), room);
         return food.isEmpty() ? Food.smallest(run.who.bag()) : food;
      });
   }

   public static Action eatGift() {
      return eating(
         run -> {
            net.minecraft.world.item.ItemStack same = alike(run.who.bag(), run.gift());
            if (same.isEmpty()) {
               McFriend.LOGGER
                  .info(
                     "Боря: «съесть ту вещь» — {}",
                     run.gift().isEmpty() ? "а вещи и не давали; иду дальше" : "«" + run.gift().getHoverName().getString() + "» в мешке нет; иду дальше"
                  );
            }

            return same;
         }
      );
   }

   public static Action giveBack() {
      return instant(run -> {
         net.minecraft.world.item.ItemStack gift = run.gift();
         if (gift.isEmpty()) {
            McFriend.LOGGER.info("Боря: «вернуть ту вещь» — а вещи и не давали; иду дальше");
         } else {
            net.minecraft.world.item.ItemStack back = Toss.take(run.who.bag(), gift, gift.getCount());
            if (back.isEmpty()) {
               McFriend.LOGGER.info("Боря: «вернуть ту вещь» — {} в мешке нет; иду дальше", gift.getHoverName().getString());
            } else {
               net.minecraft.world.entity.player.Player to = run.giver() != null ? run.giver() : run.player;
               if (to != null) {
                  run.who.eyes().оглянуться(to.getEyePosition(), 30);
               }

               Toss.toss(run.who, back, to == null ? null : to.position().add(0.0, 0.5, 0.0));
               McFriend.LOGGER.info("Боря: вернул {} {}", Toss.name(back), to == null ? "просто наземь" : "человеку " + to.getName().getString());
            }
         }
      });
   }

   public static Action giveTo(String rule, String how, int count, String which) {
      Predicate<net.minecraft.world.item.ItemStack> fits = Rules.of(rule);
      String mode = how == null ? "" : how.trim();
      if (!"число".equals(mode) && !"сколько не хватает".equals(mode) && !"половину своего".equals(mode)) {
         throw new IllegalArgumentException("отдавать можно «число», «сколько не хватает» или «половину своего», а не «" + how + "»");
      } else {
         String var7 = which == null ? "" : which.trim();

         boolean modest = switch (var7) {
            case "скромное", "" -> true;
            case "сытное" -> false;
            default -> throw new IllegalArgumentException("отдавать можно «скромное» или «сытное», а не «" + which + "»");
         };
         return instant(run -> {
            net.minecraft.world.entity.player.Player to = run.player != null ? run.player : nearest(run.who, 64.0);
            if (to == null) {
               McFriend.LOGGER.info("Боря: «отдать игроку» — а игрока рядом нет; иду дальше");
            } else {
               run.player = to;
               net.minecraft.world.Container bag = run.who.bag();
               net.minecraft.world.item.ItemStack pick = pickOut(bag, fits, modest);
               if (pick.isEmpty()) {
                  McFriend.LOGGER.info("Боря: «отдать игроку» — {} в мешке нет; иду дальше", rule);
               } else {
                  int want = switch (mode) {
                     case "сколько не хватает" -> toFill(to, pick);
                     case "половину своего" -> Math.max(1, sameCount(bag, pick) / 2);
                     default -> count;
                  };
                  net.minecraft.world.item.ItemStack out = Toss.take(bag, pick, want);
                  if (out.isEmpty()) {
                     McFriend.LOGGER.info("Боря: «отдать игроку» — просил себя отдать {} шт., а отдавать нечего; иду дальше", want);
                  } else {
                     run.who.eyes().оглянуться(to.getEyePosition(), 30);
                     Toss.toss(run.who, out, to.position().add(0.0, 0.5, 0.0));
                     McFriend.LOGGER.info("Боря: отдал {} человеку {}", Toss.name(out), to.getName().getString());
                  }
               }
            }
         });
      }
   }

   private static net.minecraft.world.item.ItemStack pickOut(net.minecraft.world.Container bag, Predicate<net.minecraft.world.item.ItemStack> fits, boolean modest) {
      net.minecraft.world.item.ItemStack best = net.minecraft.world.item.ItemStack.EMPTY;
      double mark = 0.0;
      if (bag == null) {
         return best;
      } else {
         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack there = bag.getItem(slot);
            if (!there.isEmpty() && fits.test(there)) {
               double gives = Food.restores(there);
               if (best.isEmpty() || (modest ? gives < mark : gives > mark)) {
                  best = there;
                  mark = gives;
               }
            }
         }

         return best;
      }
   }

   private static int sameCount(net.minecraft.world.Container bag, net.minecraft.world.item.ItemStack like) {
      int found = 0;

      for (int slot = 0; slot < bag.getContainerSize(); slot++) {
         net.minecraft.world.item.ItemStack there = bag.getItem(slot);
         if (!there.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(there, like)) {
            found += there.getCount();
         }
      }

      return found;
   }

   private static int toFill(net.minecraft.world.entity.player.Player to, net.minecraft.world.item.ItemStack food) {
      double gives = Food.restores(food) * 2.0;
      if (gives <= 0.0) {
         return 1;
      } else {
         int missing = Math.max(0, 20 - to.getFoodData().getFoodLevel());
         return Math.max(1, (int)Math.ceil(missing / gives));
      }
   }

   private static net.minecraft.world.item.ItemStack alike(net.minecraft.world.Container bag, net.minecraft.world.item.ItemStack want) {
      if (bag != null && want != null && !want.isEmpty()) {
         for (int slot = 0; slot < bag.getContainerSize(); slot++) {
            net.minecraft.world.item.ItemStack stack = bag.getItem(slot);
            if (!stack.isEmpty() && net.minecraft.world.item.ItemStack.isSameItemSameComponents(stack, want)) {
               return stack;
            }
         }

         return net.minecraft.world.item.ItemStack.EMPTY;
      } else {
         return net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   private static Action eating(Function<Run, net.minecraft.world.item.ItemStack> choose) {
      return new Action() {
         private net.minecraft.world.item.ItemStack food = net.minecraft.world.item.ItemStack.EMPTY;
         private boolean dressed;
         private net.minecraft.world.item.ItemStack costume = net.minecraft.world.item.ItemStack.EMPTY;
         private int pause;
         private int waited;
         private int chewed;
         private int chewing;

         @Override
         public Step start(Run run) {
            this.food = choose.apply(run);
            if (this.food.isEmpty()) {
               return Step.DONE;
            } else {
               net.minecraft.world.item.ItemStack held = run.who.getMainHandItem();
               if (held.isEmpty() || run.who.stow(held).isEmpty()) {
                  this.costume = this.food.copyWithCount(1);
                  run.who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, this.costume);
                  run.who.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0.0F);
                  this.dressed = true;
               }

               this.pause = Settings.get().eatPause();
               this.waited = 0;
               this.chewed = 0;
               this.chewing = Math.max(1, Food.chewTicks(this.food) - 1);
               return Step.RUNNING;
            }
         }

         @Override
         public Step tick(Run run) {
            if (this.food.isEmpty()) {
               this.undress(run);
               return Step.DONE;
            } else if (this.waited < this.pause) {
               this.waited++;
               if (this.waited == this.pause && this.dressed) {
                  run.who.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
               }

               return Step.RUNNING;
            } else if (++this.chewed < this.chewing) {
               return Step.RUNNING;
            } else if (this.dressed && !run.who.isUsingItem()) {
               this.undress(run);
               return Step.DONE;
            } else {
               if (this.dressed) {
                  run.who.stopUsingItem();
               }

               String name = this.food.getHoverName().getString();
               double gives = Food.eat(run.who.bag(), this.food);
               Meter satiety = run.who.meters().get("сытость");
               if (satiety != null) {
                  satiety.add(gives);
               }

               run.who.усталость().поел(run.who);
               run.who
                  .level()
                  .playSound(
                     null, run.who.getX(), run.who.getY(), run.who.getZ(), net.minecraft.sounds.SoundEvents.PLAYER_BURP, net.minecraft.sounds.SoundSource.NEUTRAL, 0.4F, 1.0F
                  );
               McFriend.LOGGER.info("Боря: съел {} — сытости прибыло {}", name, String.format("%.1f", gives));
               this.undress(run);
               return Step.DONE;
            }
         }

         @Override
         public void stop(Run run) {
            run.who.stopUsingItem();
            this.undress(run);
         }

         private void undress(Run run) {
            this.food = net.minecraft.world.item.ItemStack.EMPTY;
            if (this.dressed) {
               this.dressed = false;
               if (run.who.getMainHandItem() == this.costume) {
                  run.who.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                  run.who.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 2.0F);
               } else {
                  Words.strip(run.who.bag(), this.costume);
               }

               this.costume = net.minecraft.world.item.ItemStack.EMPTY;
            }
         }

         @Override
         public String doing() {
            return "ест";
         }
      };
   }

   private static void strip(net.minecraft.world.Container bag, net.minecraft.world.item.ItemStack stack) {
      for (int slot = 0; slot < bag.getContainerSize(); slot++) {
         if (bag.getItem(slot) == stack) {
            bag.setItem(slot, net.minecraft.world.item.ItemStack.EMPTY);
            bag.setChanged();
            return;
         }
      }
   }

   private static Action instant(Consumer<Run> what) {
      return new Action() {
         @Override
         public Step start(Run run) {
            what.accept(run);
            return Step.DONE;
         }

         @Override
         public Step tick(Run run) {
            return Step.DONE;
         }
      };
   }

   static final class PlayerWalk implements Action {
      static final double DEFAULT = 4.0;
      static final double NEAREST = 1.0;
      static final double FARTHEST = 16.0;
      static final double REAIM = 3.0;
      static final int CHECK = 10;
      static final int GIVE_UP = 1200;
      private final double close;
      private final int inner;
      private final int outer;
      private final double reaim;
      private net.minecraft.world.entity.player.Player player;
      private net.minecraft.world.phys.Vec3 aimedAt;
      private int trip = -1;
      private int walked;
      private int nextCheck;

      PlayerWalk(double blocks) {
         double want = Math.max(1.0, Math.min(16.0, blocks));
         this.outer = (int)Math.round(want);
         this.inner = Math.max(1, this.outer - 2);
         this.close = Math.max(1.0, want - 1.0);
         this.reaim = Math.max(1.0, Math.min(3.0, this.close));
      }

      @Override
      public Step start(Run run) {
         this.player = run.player != null ? run.player : Words.nearest(run.who, 64.0);
         this.trip = -1;
         this.walked = 0;
         if (this.player == null) {
            return Step.done("не дошёл");
         } else {
            run.player = this.player;
            return this.close(run) ? Step.done("дошёл") : this.aim(run);
         }
      }

      @Override
      public Step tick(Run run) {
         BoryaEntity who = run.who;
         if (!this.player.isRemoved() && this.player.isAlive()) {
            Gaze.глазами(who, this.player);
            if (this.close(run)) {
               this.stop(run);
               return Step.done("дошёл");
            } else if (!this.mine(who)) {
               Gaze.отпустить(who, this.player);
               return Step.done(who.distanceTo(this.player) <= this.outer + 1.0 ? "дошёл" : "не дошёл");
            } else if (++this.walked > 1200) {
               this.stop(run);
               return Step.done("не дошёл");
            } else {
               if (who.tickCount >= this.nextCheck) {
                  this.nextCheck = who.tickCount + 10;
                  if (this.player.position().distanceToSqr(this.aimedAt) > this.reaim * this.reaim) {
                     return this.aim(run);
                  }
               }

               return Step.RUNNING;
            }
         } else {
            this.stop(run);
            return Step.done("не дошёл");
         }
      }

      @Override
      public void stop(Run run) {
         if (this.mine(run.who)) {
            run.who.stop();
         }

         Gaze.отпустить(run.who, this.player);
      }

      @Override
      public String doing() {
         return "идёт к игроку";
      }

      @Override
      public boolean gazes() {
         return true;
      }

      private boolean close(Run run) {
         return run.who.distanceTo(this.player) <= this.close;
      }

      private boolean mine(BoryaEntity who) {
         return this.trip >= 0 && who.trip() == this.trip;
      }

      private Step aim(Run run) {
         BoryaEntity who = run.who;
         net.minecraft.core.BlockPos spot = Spots.near(
            who.level(), Spots.of(who.level()), this.player.blockPosition(), this.inner, this.outer, 4, 3, who.blockPosition(), who.getBbHeight()
         );
         if (spot == null) {
            this.stop(run);
            return Step.done("не дошёл");
         } else {
            who.sendTo(spot);
            this.aimedAt = this.player.position();
            this.trip = who.trip();
            this.nextCheck = who.tickCount + 10;
            return Step.RUNNING;
         }
      }
   }
}
