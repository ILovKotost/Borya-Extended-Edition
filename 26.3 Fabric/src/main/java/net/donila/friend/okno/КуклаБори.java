package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;

public class КуклаБори extends BoryaEntity {
   private float плавает;
   private float плавалО;
   private boolean вВоде;
   private net.minecraft.core.Direction кровать;
   private boolean приняла;

   public КуклаБори(net.minecraft.world.level.Level мир) {
      super(ModEntities.BORYA, мир);
      net.donila.friend.client.PreviewEntityIds.assign(this);
   }

   public void принять(ОкноБориФигура ф) {
      for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < ф.вещи().size(); i++) {
         net.minecraft.world.entity.EquipmentSlot место = ОкноБориФигура.МЕСТА.get(i);
         net.minecraft.world.item.ItemStack пришла = ф.вещи().get(i);
         if (!net.minecraft.world.item.ItemStack.matches(this.getItemBySlot(место), пришла)) {
            this.setItemSlot(место, пришла.copy());
         }
      }

      net.minecraft.network.syncher.SynchedEntityData.DataItem<?>[] мои = ((SynchedEntityDataAccess)this.getEntityData()).mcfriend$все();
      List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> новые = new ArrayList<>();

      for (net.minecraft.network.syncher.SynchedEntityData.DataValue<?> ч : ф.числа()) {
         net.minecraft.network.syncher.SynchedEntityData.DataItem<?> моё = ч.id() >= 0 && ч.id() < мои.length ? мои[ч.id()] : null;
         if (моё != null && моё.getAccessor().serializer() == ч.serializer() && !равны(моё.getValue(), ч.value())) {
            новые.add(ч);
         }
      }

      if (!новые.isEmpty()) {
         this.getEntityData().assignValues(новые);
      }

      if (this.приняла) {
         this.xo = this.getX();
         this.yo = this.getY();
         this.zo = this.getZ();
      } else {
         this.xo = ф.x();
         this.yo = ф.y();
         this.zo = ф.z();
      }

      this.setPos(ф.x(), ф.y(), ф.z());
      this.yRotO = this.приняла ? this.getYRot() : ф.поворот();
      this.xRotO = this.приняла ? this.getXRot() : ф.наклон();
      this.yBodyRotO = this.приняла ? this.yBodyRot : ф.тело();
      this.yHeadRotO = this.приняла ? this.yHeadRot : ф.голова();
      this.setYRot(ф.поворот());
      this.setXRot(ф.наклон());
      this.yBodyRot = ф.тело();
      this.yHeadRot = ф.голова();
      this.calculateEntityAnimation(false);
      if (this.приняла && ф.боль() > this.hurtTime) {
         this.walkAnimation.setSpeed(1.5F);
      }

      net.donila.friend.client.okno.WindowSwingSamples.apply(this, ф.замах(), ф.правой(), !this.приняла);
      this.hurtTime = ф.боль();
      this.deathTime = ф.смерть();
      this.плавалО = this.приняла ? this.плавает : ф.плавает();
      this.плавает = ф.плавает();
      this.вВоде = ф.вВоде();
      this.useItemRemaining = ф.тянет();
      this.кровать = ф.кровать() >= 0 ? net.minecraft.core.Direction.from2DDataValue(ф.кровать()) : null;
      this.tickCount = ф.тик();
      this.приняла = true;
      if (this.level().isClientSide()) {
         this.eyes().tick();
      }
   }

   private static boolean равны(Object было, Object пришло) {
      return было instanceof net.minecraft.world.item.ItemStack а && пришло instanceof net.minecraft.world.item.ItemStack б ? net.minecraft.world.item.ItemStack.matches(а, б) : Objects.equals(было, пришло);
   }

   public float getSwimAmount(float доля) {
      return net.minecraft.util.Mth.lerp(доля, this.плавалО, this.плавает);
   }

   public boolean isInWater() {
      return this.вВоде;
   }

   @Override
   public net.minecraft.core.Direction getBedOrientation() {
      return this.кровать;
   }
}
