package net.donila.friend.face;

import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntries;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.class_1299;
import net.minecraft.class_1311;
import net.minecraft.class_1761;
import net.minecraft.class_1792;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_5321;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_1299.class_1300;
import net.minecraft.class_1792.class_1793;

public final class Peepers {
   public static final class_1299<Peeper> PEEPER = (class_1299<Peeper>)class_2378.method_10230(
      class_7923.field_41177,
      McFriend.id("lupoglazych"),
      class_1300.method_5903(Peeper::new, class_1311.field_6294).method_17687(0.6F, 1.8F).method_5905(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41266, net.donila.friend.McFriend.id("lupoglazych")))
   );
   public static final class_1792 GAZE = (class_1792)class_2378.method_10230(
      class_7923.field_41178, McFriend.id("gaze"), new EyeWand(new class_1793().method_63686(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41197, net.donila.friend.McFriend.id("gaze"))).method_7889(1))
   );
   private static final class_5321<class_1761> TOOLS = class_5321.method_29179(class_7924.field_44688, class_2960.method_60656("tools_and_utilities"));

   private Peepers() {
   }

   public static void register() {
      FabricDefaultAttributeRegistry.register(PEEPER, Peeper.createAttributes());
      ItemGroupEvents.modifyEntriesEvent(TOOLS).register((ModifyEntries)entries -> entries.method_45421(GAZE));
      FacePanel.start();
   }
}
