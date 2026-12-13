package net.donila.friend.face;

import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.ModifyOutput;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.item.Item.Properties;

public final class Peepers {
   public static final net.minecraft.world.entity.EntityType<Peeper> PEEPER = (net.minecraft.world.entity.EntityType<Peeper>)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE,
      McFriend.id("lupoglazych"),
      net.minecraft.world.entity.EntityType.Builder.of(Peeper::new, net.minecraft.world.entity.MobCategory.CREATURE).sized(0.6F, 1.8F).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.donila.friend.McFriend.id("lupoglazych")))
   );
   public static final net.minecraft.world.item.Item GAZE = (net.minecraft.world.item.Item)net.minecraft.core.Registry.register(
      net.minecraft.core.registries.BuiltInRegistries.ITEM, McFriend.id("gaze"), new EyeWand(new net.minecraft.world.item.Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.donila.friend.McFriend.id("gaze"))).stacksTo(1))
   );
   private static final net.minecraft.resources.ResourceKey<net.minecraft.world.item.CreativeModeTab> TOOLS = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, net.minecraft.resources.Identifier.withDefaultNamespace("tools_and_utilities"));

   private Peepers() {
   }

   public static void register() {
      FabricDefaultAttributeRegistry.register(PEEPER, Peeper.createAttributes());
      CreativeModeTabEvents.modifyOutputEvent(TOOLS).register((ModifyOutput)entries -> entries.accept(GAZE));
      FacePanel.start();
   }
}
