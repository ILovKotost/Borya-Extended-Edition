package net.donila.friend.mixin;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.HearBorya;
import net.donila.friend.talk.Hears;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Threat;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1355;
import net.minecraft.class_1361;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_4095;
import net.minecraft.class_4102;
import net.minecraft.class_4135;
import net.minecraft.class_4140;
import net.minecraft.class_4141;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_1308.class})
public abstract class MobHearsBorya implements Hears {
   @Shadow
   @Final
   protected class_1355 field_6201;
   @Unique
   private BoryaEntity mcfriend$боря;
   @Unique
   private long mcfriend$до;

   @Inject(
      method = {"<init>"},
      at = {@At("TAIL")}
   )
   private void mcfriend$замечатьБорю(class_1299<? extends class_1308> type, class_1937 level, CallbackInfo info) {
      class_1308 сам = (class_1308) (Object) this;
      if (level != null && !level.method_8608() && Lines.знаем(сам)) {
         List<class_4135> наИгрока = new ArrayList<>();

         for (class_4135 дело : this.field_6201.method_35115()) {
            if (дело.method_19058().getClass() == class_1361.class && ((LookAtPlayerGoalAccess)дело.method_19058()).mcfriend$наКого() == class_1657.class) {
               наИгрока.add(дело);
            }
         }

         for (class_4135 делоx : наИгрока) {
            LookAtPlayerGoalAccess числа = (LookAtPlayerGoalAccess)делоx.method_19058();
            this.field_6201
               .method_6277(
                  делоx.method_19057(), new class_1361(сам, BoryaEntity.class, числа.mcfriend$докуда(), числа.mcfriend$часто(), числа.mcfriend$толькоВбок())
               );
         }

         this.field_6201.method_6277(1, new HearBorya(сам));
      }
   }

   @Override
   public void mcfriend$слушать(BoryaEntity боря, long до) {
      this.mcfriend$боря = боря;
      this.mcfriend$до = до;
      class_4095<?> мозг = ((class_1308) (Object) this).method_18868();
      if (мозг.method_18876(class_4140.field_18446, class_4141.field_18458) && !Threat.занят((class_1308) (Object) this)) {
         мозг.method_18878(class_4140.field_18446, new class_4102(боря, true));
      }
   }

   @Override
   public BoryaEntity mcfriend$кого() {
      class_1308 сам = (class_1308) (Object) this;
      BoryaEntity боря = this.mcfriend$боря;
      if (боря != null && боря.method_5805() && боря.method_73183() == сам.method_73183() && сам.method_73183().method_75260() <= this.mcfriend$до) {
         return боря;
      } else {
         this.mcfriend$боря = null;
         return null;
      }
   }
}
