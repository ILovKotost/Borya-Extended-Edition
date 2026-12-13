package net.donila.friend.wheel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record WheelShow(String вопрос, List<WheelShow.Ответ> ответы, long кровать) implements class_8710 {
   public static final String ПАПКА = "папка:";
   public static final class_9154<WheelShow> TYPE = new class_9154(McFriend.id("wheel_show"));
   public static final class_9139<class_2540, WheelShow> CODEC = class_8710.method_56484(WheelShow::write, WheelShow::read);

   public static List<WheelShow.Ответ> вПапке(List<WheelShow.Ответ> все, String папка) {
      List<WheelShow.Ответ> круг = new ArrayList<>();
      Set<String> уже = new HashSet<>();
      String начало = папка.isEmpty() ? "" : папка + "/";

      for (WheelShow.Ответ о : все) {
         if (о.папка().equals(папка)) {
            круг.add(о);
         } else if (о.папка().startsWith(начало) && о.папка().length() > начало.length()) {
            int конец = о.папка().indexOf(47, начало.length());
            String путь = конец < 0 ? о.папка() : о.папка().substring(0, конец);
            if (уже.add(путь)) {
               круг.add(new WheelShow.Ответ("папка:" + путь, путь.substring(начало.length()), true, "", папка));
            }
         }
      }

      return круг;
   }

   public static String имяПапки(String папка) {
      return папка.substring(папка.lastIndexOf(47) + 1);
   }

   public static String выше(String папка) {
      int i = папка.lastIndexOf(47);
      return i < 0 ? "" : папка.substring(0, i);
   }

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10814(this.вопрос);
      buf.method_10804(this.ответы.size());

      for (WheelShow.Ответ о : this.ответы) {
         buf.method_10814(о.id());
         buf.method_10814(о.текст());
         buf.method_52964(о.можно());
         buf.method_10814(о.почему());
         buf.method_10814(о.папка());
      }

      buf.method_52974(this.кровать);
   }

   private static WheelShow read(class_2540 buf) {
      String вопрос = buf.method_19772();
      int n = buf.method_10816();
      List<WheelShow.Ответ> ответы = new ArrayList<>(n);

      for (int i = 0; i < n; i++) {
         ответы.add(new WheelShow.Ответ(buf.method_19772(), buf.method_19772(), buf.readBoolean(), buf.method_19772(), buf.method_19772()));
      }

      return new WheelShow(вопрос, ответы, buf.readLong());
   }

   public record Ответ(String id, String текст, boolean можно, String почему, String папка) {
      public Ответ(String id, String текст, boolean можно, String почему) {
         this(id, текст, можно, почему, "");
      }

      public boolean папкаЛи() {
         return this.id.startsWith("папка:");
      }

      public String открывает() {
         return this.id.substring("папка:".length());
      }
   }
}
