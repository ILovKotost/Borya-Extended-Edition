package net.donila.friend.mixin;

import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Foe;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1400;
import net.minecraft.class_1405;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_3222;
import net.minecraft.class_4051;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1400.class})
public abstract class MobTargetsBorya extends class_1405 implements Enemies.Цель {
   @Shadow
   @Final
   protected Class<?> field_6643;
   @Shadow
   protected class_1309 field_6644;
   @Shadow
   protected class_4051 field_6642;

   private MobTargetsBorya(class_1308 mob, boolean mustSee) {
      super(mob, mustSee);
   }

   @Shadow
   protected abstract class_238 method_6321(double var1);

   @Inject(
      method = {"method_18415"},
      at = {@At("TAIL")}
   )
   private void mcfriend$иБорю(CallbackInfo info) {
      if (this.mcfriend$наИгрока() && this.field_6660.method_73183() instanceof net.minecraft.class_3218 world) {
         List<BoryaEntity> бори = this.field_6660
            .method_73183()
            .method_8390(BoryaEntity.class, this.method_6321(this.method_6326()), боряx -> Foe.прячетсяЗа(боряx) == null);
         if (!бори.isEmpty()) {
            double x = this.field_6660.method_23317();
            double y = this.field_6660.method_23320();
            double z = this.field_6660.method_23321();
            BoryaEntity боря = (BoryaEntity)world.method_64393(бори, this.field_6642, this.field_6660, x, y, z);
            if (боря != null && (this.field_6644 == null || боря.method_5649(x, y, z) < this.field_6644.method_5649(x, y, z))) {
               this.field_6644 = боря;
            }
         }
      }
   }

   @Override
   public boolean mcfriend$наИгрока() {
      return this.field_6643 == class_1657.class || this.field_6643 == class_3222.class;
   }

   @Override
   public class_4051 mcfriend$условия() {
      return this.field_6642;
   }
}
