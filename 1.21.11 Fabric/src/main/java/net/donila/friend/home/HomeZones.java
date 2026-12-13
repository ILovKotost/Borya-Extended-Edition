package net.donila.friend.home;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.class_2540;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import net.minecraft.class_8710.class_9154;

public record HomeZones(List<HomeZones.Зона> зоны) implements class_8710 {
   public static final class_9154<HomeZones> TYPE = new class_9154(McFriend.id("home_zones"));
   public static final class_9139<class_2540, HomeZones> CODEC = class_8710.method_56484(HomeZones::write, HomeZones::read);

   public static HomeZones из(List<HomeGuess.Оценка> оценки) {
      return из(оценки, null);
   }

   public static HomeZones из(List<HomeGuess.Оценка> оценки, HomeMemory.Дом дом) {
      List<HomeZones.Зона> зоны = new ArrayList<>();

      for (HomeGuess.Оценка о : оценки) {
         float[] x = new float[о.зона().x().length];
         float[] z = new float[x.length];

         for (int i = 0; i < x.length; i++) {
            x[i] = (float)о.зона().x()[i];
            z[i] = (float)о.зона().z()[i];
         }

         зоны.add(
            new HomeZones.Зона(
               x,
               z,
               о.зона().низ(),
               о.зона().верх(),
               (float)о.вероятность(),
               о.улики(),
               (float[])о.признаки().доли().clone(),
               о.признаки().природные(),
               о.признаки().обжито(),
               дом != null && HomeGuess.внутри(о.зона(), дом.x(), дом.z()) ? дом.ступень().ordinal() : -1
            )
         );
      }

      return new HomeZones(зоны);
   }

   public class_9154<? extends class_8710> method_56479() {
      return TYPE;
   }

   private void write(class_2540 buf) {
      buf.method_10804(this.зоны.size());

      for (HomeZones.Зона з : this.зоны) {
         buf.method_10804(з.x().length);

         for (int i = 0; i < з.x().length; i++) {
            buf.method_52941(з.x()[i]);
            buf.method_52941(з.z()[i]);
         }

         buf.method_10804(з.низ());
         buf.method_10804(з.верх());
         buf.method_52941(з.вероятность());
         buf.method_10804(з.улики());

         for (float доля : з.доли()) {
            buf.method_52941(доля);
         }

         buf.method_52941(з.природные());
         buf.method_52941(з.обжито());
         buf.method_10804(з.боря() + 1);
      }
   }

   private static HomeZones read(class_2540 buf) {
      int сколько = buf.method_10816();
      List<HomeZones.Зона> зоны = new ArrayList<>(сколько);

      for (int k = 0; k < сколько; k++) {
         int n = buf.method_10816();
         float[] x = new float[n];
         float[] z = new float[n];

         for (int i = 0; i < n; i++) {
            x[i] = buf.readFloat();
            z[i] = buf.readFloat();
         }

         int низ = buf.method_10816();
         int верх = buf.method_10816();
         float вероятность = buf.readFloat();
         int улики = buf.method_10816();
         float[] доли = new float[HomeGuess.Материал.values().length];

         for (int i = 0; i < доли.length; i++) {
            доли[i] = buf.readFloat();
         }

         float природные = buf.readFloat();
         float обжито = buf.readFloat();
         зоны.add(new HomeZones.Зона(x, z, низ, верх, вероятность, улики, доли, природные, обжито, buf.method_10816() - 1));
      }

      return new HomeZones(зоны);
   }

   public record Зона(float[] x, float[] z, int низ, int верх, float вероятность, int улики, float[] доли, float природные, float обжито, int боря) {
   }
}
