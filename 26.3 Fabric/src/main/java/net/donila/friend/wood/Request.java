package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;

public final class Request {
   public UUID чей;
   public net.minecraft.core.BlockPos откуда;
   public int сколько;
   public int нарублено;
   public Request.Шаг шаг = Request.Шаг.ТОПОР;
   public net.minecraft.core.BlockPos дерево;
   public final LongArrayList брёвнаДерева = new LongArrayList();
   public boolean деревоГигант;
   public boolean деревоТвоё;
   public boolean можноТвоё;
   public boolean руками;
   public boolean просилТопор;
   public long ждётДо = -1L;
   public boolean заМной;
   public boolean далеко;
   public String бросил = "";
   public final LongOpenHashSet нельзя = new LongOpenHashSet();
   public final List<net.minecraft.core.BlockPos> столб = new ArrayList<>();
   public final List<net.minecraft.core.BlockPos> мост = new ArrayList<>();
   public final List<net.minecraft.core.BlockPos> ямки = new ArrayList<>();
   public net.minecraft.core.BlockPos сундук;
   public int вСундуке;
   public boolean ужеГоворил;
   public int выбрано;
   public String вопрос = "";
   public String ответ = "";
   public boolean помощь;
   public boolean взялсяРядом;
   public boolean далекоСказал;
   public boolean ушёл;
   public boolean убежал;
   public boolean другаяСказал;
   public boolean спал;
   public long ждуСпускаДо = -1L;
   public boolean ждалСпуска;
   public long неРаньше = -1L;
   public boolean столбКТебе;
   public boolean мимоТебя;
   public boolean себе;
   public int кубик;
   public static final int ПРОСИТ = 1;
   public static final int САМ = 2;
   public boolean делаетТопор;
   public int тебе = -1;
   public int себеНадо;
   public int своих;
   public int своихПалок;
   public boolean сменилась;
   public int переменБыло = -1;
   public net.minecraft.world.phys.Vec3 идуОткуда;
   public static final String ТОПОР = "топор";
   public static final String ТВОЁ = "твоё";
   public static final String СУНДУК = "сундук";
   public static final String РУКАМИ = "руками";
   public static final String МОЖНО = "можно";
   public static final String НЕЛЬЗЯ = "нельзя";
   public static final String ОТДАЙ = "отдай";
   public static final String ПУСТЬ = "пусть";

   public Request(UUID чей, net.minecraft.core.BlockPos откуда) {
      this.чей = чей;
      this.откуда = откуда.immutable();
   }

   public boolean идёт() {
      return this.шаг != Request.Шаг.ДОЛОЖИТЬ && this.шаг != Request.Шаг.ПРИ_ВСТРЕЧЕ && this.шаг != Request.Шаг.МЕСТО;
   }

   public net.minecraft.nbt.CompoundTag save() {
      net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
      t.store("who", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC, this.чей);
      t.putLong("from", this.откуда.asLong());
      t.putInt("want", this.сколько);
      t.putInt("have", this.нарублено);
      t.putString("step", this.шаг.name());
      if (this.дерево != null) {
         t.putLong("tree", this.дерево.asLong());
      }

      t.putBoolean("yours", this.можноТвоё);
      t.putBoolean("hands", this.руками);
      t.putBoolean("asked", this.просилТопор);
      t.putLong("until", this.ждётДо);
      t.putBoolean("follow", this.заМной);
      t.putBoolean("far", this.далеко);
      t.putString("quit", this.бросил);
      t.put("no", new net.minecraft.nbt.LongArrayTag(this.нельзя.toLongArray()));
      t.put("pillar", new net.minecraft.nbt.LongArrayTag(this.столб.stream().mapToLong(net.minecraft.core.BlockPos::asLong).toArray()));
      t.put("bridge", new net.minecraft.nbt.LongArrayTag(this.мост.stream().mapToLong(net.minecraft.core.BlockPos::asLong).toArray()));
      t.put("holes", new net.minecraft.nbt.LongArrayTag(this.ямки.stream().mapToLong(net.minecraft.core.BlockPos::asLong).toArray()));
      if (this.сундук != null) {
         t.putLong("chest", this.сундук.asLong());
         t.putInt("inChest", this.вСундуке);
      }

      t.putBoolean("already", this.ужеГоворил);
      t.putInt("chosen", this.выбрано);
      t.putString("question", this.вопрос);
      t.putString("answer", this.ответ);
      t.putBoolean("slept", this.спал);
      t.putBoolean("help", this.помощь);
      t.put("treeLogs", new net.minecraft.nbt.LongArrayTag(this.брёвнаДерева.toLongArray()));
      t.putBoolean("treeGiant", this.деревоГигант);
      t.putBoolean("treeYours", this.деревоТвоё);
      t.putBoolean("helpStarted", this.взялсяРядом);
      t.putBoolean("helpFarSaid", this.далекоСказал);
      t.putBoolean("helpYouLeft", this.ушёл);
      t.putBoolean("helpYouRan", this.убежал);
      t.putLong("waitDown", this.ждуСпускаДо);
      t.putBoolean("waitedDown", this.ждалСпуска);
      t.putLong("notBefore", this.неРаньше);
      t.putBoolean("pillarToYou", this.столбКТебе);
      t.putBoolean("pastYou", this.мимоТебя);
      t.putBoolean("self", this.себе);
      t.putInt("die", this.кубик);
      t.putBoolean("makeAxe", this.делаетТопор);
      t.putInt("yourShare", this.тебе);
      t.putInt("selfNeed", this.себеНадо);
      t.putInt("ownLogs", this.своих);
      t.putInt("ownSticks", this.своихПалок);
      return t;
   }

   public static Request load(net.minecraft.nbt.CompoundTag t) {
      Request р = new Request(t.read("who", net.minecraft.core.UUIDUtil.AUTHLIB_CODEC).orElseThrow(), net.minecraft.core.BlockPos.of(t.getLong("from").orElse(0L)));
      р.сколько = t.getInt("want").orElse(0);
      р.нарублено = t.getInt("have").orElse(0);

      try {
         р.шаг = Request.Шаг.valueOf(t.getString("step").orElse(""));
      } catch (IllegalArgumentException var7) {
         р.шаг = Request.Шаг.ИСКАТЬ;
      }

      р.дерево = t.getLong("tree").isPresent() ? net.minecraft.core.BlockPos.of(t.getLong("tree").orElse(0L)) : null;
      р.можноТвоё = t.getBoolean("yours").orElse(false);
      р.руками = t.getBoolean("hands").orElse(false);
      р.просилТопор = t.getBoolean("asked").orElse(false);
      р.ждётДо = t.getLong("until").orElse(0L);
      р.заМной = t.getBoolean("follow").orElse(false);
      р.далеко = t.getBoolean("far").orElse(false);
      р.бросил = t.getString("quit").orElse("");

      for (long к : t.getLongArray("no").orElse(new long[0])) {
         р.нельзя.add(к);
      }

      for (long к : t.getLongArray("bridge").orElse(new long[0])) {
         р.мост.add(net.minecraft.core.BlockPos.of(к));
      }

      for (long к : t.getLongArray("pillar").orElse(new long[0])) {
         р.столб.add(net.minecraft.core.BlockPos.of(к));
      }

      for (long к : t.getLongArray("holes").orElse(new long[0])) {
         р.ямки.add(net.minecraft.core.BlockPos.of(к));
      }

      if (t.getLong("chest").isPresent()) {
         р.сундук = net.minecraft.core.BlockPos.of(t.getLong("chest").orElse(0L));
         р.вСундуке = t.getInt("inChest").orElse(0);
      }

      р.ужеГоворил = t.getBoolean("already").orElse(false);
      р.выбрано = t.getInt("chosen").orElse(0);
      р.вопрос = t.getString("question").orElse("");
      р.ответ = t.getString("answer").orElse("");
      р.спал = t.getBoolean("slept").orElse(false);
      р.помощь = t.getBoolean("help").orElse(false);

      for (long к : t.getLongArray("treeLogs").orElse(new long[0])) {
         р.брёвнаДерева.add(к);
      }

      р.деревоГигант = t.getBoolean("treeGiant").orElse(false);
      р.деревоТвоё = t.getBoolean("treeYours").orElse(false);
      р.взялсяРядом = t.getBoolean("helpStarted").orElse(false);
      р.далекоСказал = t.getBoolean("helpFarSaid").orElse(false);
      р.ушёл = t.getBoolean("helpYouLeft").orElse(false);
      р.убежал = t.getBoolean("helpYouRan").orElse(false);
      р.ждуСпускаДо = t.contains("waitDown") ? t.getLong("waitDown").orElse(0L) : -1L;
      р.ждалСпуска = t.getBoolean("waitedDown").orElse(false);
      р.неРаньше = t.contains("notBefore") ? t.getLong("notBefore").orElse(0L) : -1L;
      р.столбКТебе = t.getBoolean("pillarToYou").orElse(false);
      р.мимоТебя = t.getBoolean("pastYou").orElse(false);
      р.себе = t.getBoolean("self").orElse(false);
      р.кубик = t.getInt("die").orElse(0);
      р.делаетТопор = t.getBoolean("makeAxe").orElse(false);
      р.тебе = t.contains("yourShare") ? t.getInt("yourShare").orElse(0) : -1;
      р.себеНадо = t.getInt("selfNeed").orElse(0);
      р.своих = t.getInt("ownLogs").orElse(0);
      р.своихПалок = t.getInt("ownSticks").orElse(0);
      return р;
   }

   public static enum Шаг {
      ТОПОР,
      ИСКАТЬ,
      СПРОСИТЬ,
      ИДТИ,
      РУБИТЬ,
      СПУСК,
      ОТДАТЬ,
      СУНДУК,
      ПРЯТАТЬСЯ,
      ДОЛОЖИТЬ,
      ПРИ_ВСТРЕЧЕ,
      МЕСТО,
      ЖДАТЬ,
      КРАФТ;
   }
}
