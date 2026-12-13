package net.donila.friend.entity;

import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType.Builder;

public class ModEntities {
   public static final net.minecraft.world.entity.EntityType<FriendEntity> FRIEND = (net.minecraft.world.entity.EntityType<FriendEntity>)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,
      McFriend.id("friend"),
      net.minecraft.world.entity.EntityType.Builder.of(FriendEntity::new, net.minecraft.world.entity.MobCategory.CREATURE).sized(0.6F, 1.8F).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.donila.friend.McFriend.id("friend")))
   );
   public static final net.minecraft.world.entity.EntityType<WalkerEntity> WALKER = (net.minecraft.world.entity.EntityType<WalkerEntity>)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,
      McFriend.id("walker"),
      net.minecraft.world.entity.EntityType.Builder.of(WalkerEntity::new, net.minecraft.world.entity.MobCategory.CREATURE).sized(0.6F, 1.8F).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.donila.friend.McFriend.id("walker")))
   );
   public static final net.minecraft.world.entity.EntityType<BoryaEntity> BORYA = (net.minecraft.world.entity.EntityType<BoryaEntity>)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,
      McFriend.id("borya"),
      net.minecraft.world.entity.EntityType.Builder.of(BoryaEntity::new, net.minecraft.world.entity.MobCategory.CREATURE).sized(0.6F, 1.8F).clientTrackingRange(10).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.donila.friend.McFriend.id("borya")))
   );

   public static final net.minecraft.world.entity.EntityType<BoryaBobber> BOBBER = net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE, McFriend.id("borya_bobber"), net.minecraft.world.entity.EntityType.Builder.of(BoryaBobber::new,net.minecraft.world.entity.MobCategory.MISC).sized(.22f,.22f).noSave().noSummon().clientTrackingRange(8).updateInterval(1).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.donila.friend.McFriend.id("borya_bobber"))));

   public static void register() {
      FabricDefaultAttributeRegistry.register(FRIEND, FriendEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(WALKER, WalkerEntity.createAttributes());
      FabricDefaultAttributeRegistry.register(BORYA, WalkerEntity.createAttributes());
   }
}
