package net.donila.friend.wood;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2501;

public final class Request {
   public UUID чей;
   public class_2338 откуда;
   public int сколько;
   public int нарублено;
   public Request.Шаг шаг = Request.Шаг.ТОПОР;
   public class_2338 дерево;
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
   public final List<class_2338> столб = new ArrayList<>();
   public final List<class_2338> мост = new ArrayList<>();
   public final List<class_2338> ямки = new ArrayList<>();
   public class_2338 сундук;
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
   public class_243 идуОткуда;
   public static final String ТОПОР = "топор";
   public static final String ТВОЁ = "твоё";
   public static final String СУНДУК = "сундук";
   public static final String РУКАМИ = "руками";
   public static final String МОЖНО = "можно";
   public static final String НЕЛЬЗЯ = "нельзя";
   public static final String ОТДАЙ = "отдай";
   public static final String ПУСТЬ = "пусть";

   public Request(UUID чей, class_2338 откуда) {
      this.чей = чей;
      this.откуда = откуда.method_10062();
   }

   public boolean идёт() {
      return this.шаг != Request.Шаг.ДОЛОЖИТЬ && this.шаг != Request.Шаг.ПРИ_ВСТРЕЧЕ && this.шаг != Request.Шаг.МЕСТО;
   }

   public class_2487 save() {
      class_2487 t = new class_2487();
      t.method_67494("who", net.minecraft.class_4844.field_40825, this.чей);
      t.method_10544("from", this.откуда.method_10063());
      t.method_10569("want", this.сколько);
      t.method_10569("have", this.нарублено);
      t.method_10582("step", this.шаг.name());
      if (this.дерево != null) {
         t.method_10544("tree", this.дерево.method_10063());
      }

      t.method_10556("yours", this.можноТвоё);
      t.method_10556("hands", this.руками);
      t.method_10556("asked", this.просилТопор);
      t.method_10544("until", this.ждётДо);
      t.method_10556("follow", this.заМной);
      t.method_10556("far", this.далеко);
      t.method_10582("quit", this.бросил);
      t.method_10566("no", new class_2501(this.нельзя.toLongArray()));
      t.method_10566("pillar", new class_2501(this.столб.stream().mapToLong(class_2338::method_10063).toArray()));
      t.method_10566("bridge", new class_2501(this.мост.stream().mapToLong(class_2338::method_10063).toArray()));
      t.method_10566("holes", new class_2501(this.ямки.stream().mapToLong(class_2338::method_10063).toArray()));
      if (this.сундук != null) {
         t.method_10544("chest", this.сундук.method_10063());
         t.method_10569("inChest", this.вСундуке);
      }

      t.method_10556("already", this.ужеГоворил);
      t.method_10569("chosen", this.выбрано);
      t.method_10582("question", this.вопрос);
      t.method_10582("answer", this.ответ);
      t.method_10556("slept", this.спал);
      t.method_10556("help", this.помощь);
      t.method_10566("treeLogs", new class_2501(this.брёвнаДерева.toLongArray()));
      t.method_10556("treeGiant", this.деревоГигант);
      t.method_10556("treeYours", this.деревоТвоё);
      t.method_10556("helpStarted", this.взялсяРядом);
      t.method_10556("helpFarSaid", this.далекоСказал);
      t.method_10556("helpYouLeft", this.ушёл);
      t.method_10556("helpYouRan", this.убежал);
      t.method_10544("waitDown", this.ждуСпускаДо);
      t.method_10556("waitedDown", this.ждалСпуска);
      t.method_10544("notBefore", this.неРаньше);
      t.method_10556("pillarToYou", this.столбКТебе);
      t.method_10556("pastYou", this.мимоТебя);
      t.method_10556("self", this.себе);
      t.method_10569("die", this.кубик);
      t.method_10556("makeAxe", this.делаетТопор);
      t.method_10569("yourShare", this.тебе);
      t.method_10569("selfNeed", this.себеНадо);
      t.method_10569("ownLogs", this.своих);
      t.method_10569("ownSticks", this.своихПалок);
      return t;
   }

   public static Request load(class_2487 t) {
      Request р = new Request(t.method_67491("who", net.minecraft.class_4844.field_40825).orElseThrow(), class_2338.method_10092(t.method_10537("from").orElse(0L)));
      р.сколько = t.method_10550("want").orElse(0);
      р.нарублено = t.method_10550("have").orElse(0);

      try {
         р.шаг = Request.Шаг.valueOf(t.method_10558("step").orElse(""));
      } catch (IllegalArgumentException var7) {
         р.шаг = Request.Шаг.ИСКАТЬ;
      }

      р.дерево = t.method_10537("tree").isPresent() ? class_2338.method_10092(t.method_10537("tree").orElse(0L)) : null;
      р.можноТвоё = t.method_10577("yours").orElse(false);
      р.руками = t.method_10577("hands").orElse(false);
      р.просилТопор = t.method_10577("asked").orElse(false);
      р.ждётДо = t.method_10537("until").orElse(0L);
      р.заМной = t.method_10577("follow").orElse(false);
      р.далеко = t.method_10577("far").orElse(false);
      р.бросил = t.method_10558("quit").orElse("");

      for (long к : t.method_10565("no").orElse(new long[0])) {
         р.нельзя.add(к);
      }

      for (long к : t.method_10565("bridge").orElse(new long[0])) {
         р.мост.add(class_2338.method_10092(к));
      }

      for (long к : t.method_10565("pillar").orElse(new long[0])) {
         р.столб.add(class_2338.method_10092(к));
      }

      for (long к : t.method_10565("holes").orElse(new long[0])) {
         р.ямки.add(class_2338.method_10092(к));
      }

      if (t.method_10537("chest").isPresent()) {
         р.сундук = class_2338.method_10092(t.method_10537("chest").orElse(0L));
         р.вСундуке = t.method_10550("inChest").orElse(0);
      }

      р.ужеГоворил = t.method_10577("already").orElse(false);
      р.выбрано = t.method_10550("chosen").orElse(0);
      р.вопрос = t.method_10558("question").orElse("");
      р.ответ = t.method_10558("answer").orElse("");
      р.спал = t.method_10577("slept").orElse(false);
      р.помощь = t.method_10577("help").orElse(false);

      for (long к : t.method_10565("treeLogs").orElse(new long[0])) {
         р.брёвнаДерева.add(к);
      }

      р.деревоГигант = t.method_10577("treeGiant").orElse(false);
      р.деревоТвоё = t.method_10577("treeYours").orElse(false);
      р.взялсяРядом = t.method_10577("helpStarted").orElse(false);
      р.далекоСказал = t.method_10577("helpFarSaid").orElse(false);
      р.ушёл = t.method_10577("helpYouLeft").orElse(false);
      р.убежал = t.method_10577("helpYouRan").orElse(false);
      р.ждуСпускаДо = t.method_10545("waitDown") ? t.method_10537("waitDown").orElse(0L) : -1L;
      р.ждалСпуска = t.method_10577("waitedDown").orElse(false);
      р.неРаньше = t.method_10545("notBefore") ? t.method_10537("notBefore").orElse(0L) : -1L;
      р.столбКТебе = t.method_10577("pillarToYou").orElse(false);
      р.мимоТебя = t.method_10577("pastYou").orElse(false);
      р.себе = t.method_10577("self").orElse(false);
      р.кубик = t.method_10550("die").orElse(0);
      р.делаетТопор = t.method_10577("makeAxe").orElse(false);
      р.тебе = t.method_10545("yourShare") ? t.method_10550("yourShare").orElse(0) : -1;
      р.себеНадо = t.method_10550("selfNeed").orElse(0);
      р.своих = t.method_10550("ownLogs").orElse(0);
      р.своихПалок = t.method_10550("ownSticks").orElse(0);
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
