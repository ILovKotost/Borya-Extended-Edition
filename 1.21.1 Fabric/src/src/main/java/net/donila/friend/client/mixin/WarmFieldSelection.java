package net.donila.friend.client.mixin;
import net.minecraft.class_342;
import net.donila.friend.client.WarmWidgets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
/** Only Borya's text fields use warm selection; other mods keep Minecraft's original color. */
@Mixin(class_342.class)
abstract class WarmFieldSelection {
   @ModifyConstant(method="method_1886",constant=@Constant(intValue=-16776961))
   private int mcfriend$warmSelection(int original){return (Object)this instanceof WarmWidgets.Field?0xffbd9458:original;}
}
