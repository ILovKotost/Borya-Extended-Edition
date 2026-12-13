package net.donila.friend.drop;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_238;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public final class Drops {
   public static final Predicate<class_1542> ЛЮБОЕ = dropped -> true;
   public static final Predicate<class_1542> ОТЛЕЖАВШЕЕСЯ = dropped -> !dropped.method_6977();

   private Drops() {
   }

   public static List<Drops.Taken> gather(class_1309 who, class_238 where, UnaryOperator<class_1799> into, Predicate<class_1542> wanted) {
      List<Drops.Taken> took = new ArrayList<>();

      for (class_1542 dropped : who.method_73183().method_18467(class_1542.class, where)) {
         if (dropped.method_5805() && wanted.test(dropped)) {
            class_1799 lying = dropped.method_6983();
            int had = lying.method_7947();
            class_1799 left = into.apply(lying);
            int taken = had - left.method_7947();
            if (taken > 0) {
               who.method_6103(dropped, taken);
               if (left.method_7960()) {
                  dropped.method_31472();
               } else {
                  dropped.method_6979(left);
               }

               pop(who);
               took.add(
                  new Drops.Taken(lying.method_46651(taken), dropped.method_24921() instanceof class_1657 thrower ? thrower : null, dropped.method_6985())
               );
            }
         }
      }

      return took;
   }

   private static void pop(class_1309 who) {
      float pitch = ((who.method_59922().method_43057() - who.method_59922().method_43057()) * 0.7F + 1.0F) * 2.0F;
      who.method_73183()
         .method_43128(null, who.method_23317(), who.method_23318(), who.method_23321(), class_3417.field_15197, class_3419.field_15254, 0.2F, pitch);
   }

   public static Predicate<class_1542> notFrom(class_1297 who) {
      return dropped -> dropped.method_24921() != who;
   }

   public record Taken(class_1799 what, class_1657 from, int возраст) {
   }
}
