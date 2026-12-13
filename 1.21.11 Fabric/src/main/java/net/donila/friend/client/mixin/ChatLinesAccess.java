package net.donila.friend.client.mixin;
import java.util.List;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(class_338.class) public interface ChatLinesAccess {
 @Accessor("field_2061") List<class_303> borya$messages();
 @Invoker("method_44813") void borya$refresh();
}
