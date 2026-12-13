package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.class_1299;
import net.minecraft.class_1311;
import net.minecraft.class_2378;
import net.minecraft.class_7923;
import net.minecraft.class_1299.class_1300;

public class ModEntities {
   public static final class_1299<FriendEntity> FRIEND = (class_1299<FriendEntity>)class_2378.method_10230(
      class_7923.field_41177,
      McFriend.id("friend"),
      class_1300.method_5903(FriendEntity::new, class_1311.field_6294).method_17687(0.6F, 1.8F).method_5905(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41266, net.donila.friend.McFriend.id("friend")))
   );
   public static final class_1299<WalkerEntity> WALKER = (class_1299<WalkerEntity>)class_2378.method_10230(
      class_7923.field_41177,
      McFriend.id("walker"),
      class_1300.method_5903(WalkerEntity::new, class_1311.field_6294).method_17687(0.6F, 1.8F).method_5905(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41266, net.donila.friend.McFriend.id("walker")))
   );
   public static final class_1299<BoryaEntity> BORYA = (class_1299<BoryaEntity>)class_2378.method_10230(
      class_7923.field_41177,
      McFriend.id("borya"),
      class_1300.method_5903(BoryaEntity::new, class_1311.field_6294).method_17687(0.6F, 1.8F).method_27299(10).method_5905(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41266, net.donila.friend.McFriend.id("borya")))
   );

   public static final class_1299<BoryaBobber> BOBBER = class_2378.method_10230(class_7923.field_41177, McFriend.id("borya_bobber"), class_1300.method_5903(BoryaBobber::new,class_1311.field_17715).method_17687(.22f,.22f).method_5904().method_5901().method_27299(8).method_27300(1).method_5905(net.minecraft.class_5321.method_29179(net.minecraft.class_7924.field_41266, net.donila.friend.McFriend.id("borya_bobber"))));

   public static void register() {
      FabricDefaultAttributeRegistry.register(FRIEND, FriendEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(WALKER, WalkerEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(BORYA, WalkerEntity.createAttributes());
   }
}
