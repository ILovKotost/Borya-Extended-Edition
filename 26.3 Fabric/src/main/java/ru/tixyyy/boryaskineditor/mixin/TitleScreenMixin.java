/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.gui.screens.TitleScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.tixyyy.boryaskineditor.BoryaSkinScreen;

@Mixin(value={net.minecraft.client.gui.screens.TitleScreen.class})
public abstract class TitleScreenMixin
extends net.minecraft.client.gui.screens.Screen {
    protected TitleScreenMixin(net.minecraft.network.chat.Component title) {
        super(title);
    }

    @Inject(method={"init"}, at={@At(value="TAIL")})
    private void boryaSkinEditor$addButton(CallbackInfo ci) {
        int x = 10;
        int y = 10;
        this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0421\u043a\u0438\u043d\u044b \u0411\u043e\u0440\u0438"), button -> {
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen((net.minecraft.client.gui.screens.Screen)new BoryaSkinScreen(this));
            }
        }).bounds(x, y, 104, 20).build());
    }
}

