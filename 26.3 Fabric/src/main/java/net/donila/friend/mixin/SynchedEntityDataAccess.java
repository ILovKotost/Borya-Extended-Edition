package net.donila.friend.mixin;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({net.minecraft.network.syncher.SynchedEntityData.class})
public interface SynchedEntityDataAccess {
   @Accessor("itemsById")
   net.minecraft.network.syncher.SynchedEntityData.DataItem<?>[] mcfriend$все();
}
