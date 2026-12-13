package net.donila.friend.client.skills;

import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
final class SkillSounds {
   static final net.minecraft.util.RandomSource СЛУЧАЙ = net.minecraft.util.RandomSource.create();
   static final net.minecraft.sounds.SoundEvent МУРЧАНИЕ = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(McFriend.id("skills.purr"));
   static final net.minecraft.sounds.SoundEvent АМЕТИСТ = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(McFriend.id("skills.amethyst"));
   static final net.minecraft.sounds.SoundEvent РАЙЗЕР = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(McFriend.id("skills.riser"));
   static final net.minecraft.sounds.SoundEvent СТУК = net.minecraft.sounds.SoundEvent.createVariableRangeEvent(McFriend.id("skills.stone_hit"));
   static SkillSounds.Слух слух;

   private SkillSounds() {
   }

   static float случ(double a, double b) {
      return (float)(a + СЛУЧАЙ.nextDouble() * (b - a));
   }

   static float разброс() {
      return СЛУЧАЙ.nextFloat() - СЛУЧАЙ.nextFloat();
   }

   static void звук(net.minecraft.sounds.SoundEvent з, double громкость, double высота) {
      if (слух != null) {
         слух.звук(з.location().toString(), громкость, высота);
      } else {
         net.minecraft.client.Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(з, (float)высота, (float)громкость));
      }
   }

   @Environment(EnvType.CLIENT)
   interface Слух {
      void звук(String var1, double var2, double var4);
   }
}
