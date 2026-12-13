package net.donila.friend.client.mixin;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(net.minecraft.client.gui.components.ChatComponent.class) public interface ChatLinesAccess {
 @Accessor("allMessages") List<net.minecraft.client.multiplayer.chat.GuiMessage> borya$messages();
 @Invoker("refreshTrimmedMessages") void borya$refresh();
}
