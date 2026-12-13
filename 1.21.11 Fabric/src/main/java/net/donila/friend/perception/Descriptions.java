package net.donila.friend.perception;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_2246;
import net.minecraft.class_2248;

public final class Descriptions {
   private static final Map<class_2248, String> BY_BLOCK = new HashMap<>();
   private static final String UNKNOWN = "какой-то незнакомый камень, внутри что-то есть";

   private Descriptions() {
   }

   private static void describe(String text, class_2248... blocks) {
      for (class_2248 block : blocks) {
         BY_BLOCK.put(block, text);
      }
   }

   public static String of(class_2248 block) {
      return BY_BLOCK.getOrDefault(block, "какой-то незнакомый камень, внутри что-то есть");
   }

   static {
      describe("чёрные матовые пятна в сером камне", class_2246.field_10418);
      describe("угольно-чёрные пятна в почти чёрном камне", class_2246.field_29219);
      describe("бледно-рыжие продолговатые потёки в сером камне", class_2246.field_10212);
      describe("бледно-рыжие потёки в тёмно-сером камне", class_2246.field_29027);
      describe("оранжевые и зеленоватые пятна вперемешку в сером камне", class_2246.field_27120);
      describe("оранжевые и зеленоватые пятна в тёмно-сером камне", class_2246.field_29221);
      describe("крупные жёлтые блестящие капли в сером камне", class_2246.field_10571);
      describe("жёлтые блестящие капли в тёмно-сером камне", class_2246.field_29026);
      describe("ярко-красные округлые пятна в сером камне", class_2246.field_10080);
      describe("ярко-красные пятна в тёмно-сером камне", class_2246.field_29030);
      describe("ярко-синие угловатые крапины в сером камне", class_2246.field_10090);
      describe("ярко-синие крапины в тёмно-сером камне", class_2246.field_29028);
      describe("ярко-зелёные кристаллики в сером камне", class_2246.field_10013);
      describe("ярко-зелёные кристаллики в тёмно-сером камне", class_2246.field_29220);
      describe("бирюзовые угловатые кристаллы, светлые на изломе, в сером камне", class_2246.field_10442);
      describe("бирюзовые кристаллы в тёмно-сером камне", class_2246.field_29029);
      describe("мелкие жёлтые крапинки в тёмно-красной ноздреватой породе", class_2246.field_23077);
      describe("белые изогнутые полосы в тёмно-красной ноздреватой породе", class_2246.field_10213);
      describe("бурый металлический блок с тёмными разводами, без блеска", class_2246.field_22109);
   }
}
