package mcfriend.addons.litematica.mixin;

import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.blueprint.Blueprint;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Blueprint.class, remap = false)
abstract class BlueprintReceiver {
    @Unique
    private static final Map<net.minecraft.server.level.ServerPlayer, Integer> borya$lastExport = new WeakHashMap<>();

    @Shadow
    private static void export(Blueprint.Request request, net.minecraft.server.level.ServerPlayer player) {
        throw new AssertionError();
    }

    @Inject(method = "register", at = @At("TAIL"))
    private static void borya$register(CallbackInfo ci) {
        ServerPlayNetworking.registerGlobalReceiver(Blueprint.Request.TYPE, (request, context) ->
            context.server().execute(() -> {
                net.minecraft.server.level.ServerPlayer player = context.player();
                int tick = context.server().getTickCount();
                Integer last = borya$lastExport.get(player);
                if (last != null && tick - last < 20) return;
                borya$lastExport.put(player, tick);
                export(request, player);
            }));
    }
}
