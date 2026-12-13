/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.screens.PauseScreen
 *  net.minecraft.client.gui.screens.Screen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.tixyyy.boryaskineditor.BoryaSkinScreen;

@Mixin(value={net.minecraft.client.gui.screens.PauseScreen.class})
public abstract class PauseMenuMixin
extends net.minecraft.client.gui.screens.Screen {
    protected PauseMenuMixin(net.minecraft.network.chat.Component title) {
        super(title);
    }

    @Inject(method={"init"}, at={@At(value="TAIL")})
    private void boryaSkinEditor$addWardrobeButton(CallbackInfo ci) {
        int x;
        int buttonWidth = 96;
        int buttonHeight = 20;
        int y = this.height / 4 + 48;
        if (this.width >= 420) {
            x = this.width / 2 + 104;
        } else {
            x = this.width / 2 - 100;
            y += 24;
            buttonWidth = 200;
        }
        this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder((net.minecraft.network.chat.Component)net.minecraft.network.chat.Component.literal((String)"\u0413\u0430\u0440\u0434\u0435\u0440\u043e\u0431"), button -> {
            if (this.minecraft != null) {
                this.minecraft.gui.setScreen((net.minecraft.client.gui.screens.Screen)new BoryaSkinScreen(this));
            }
        }).bounds(x, y, buttonWidth, buttonHeight).build());
    }
}

