/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.minecraft.class_2561;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.tixyyy.boryaskineditor.BoryaSkinScreen;

@Mixin(value={class_433.class})
public abstract class PauseMenuMixin
extends class_437 {
    protected PauseMenuMixin(class_2561 title) {
        super(title);
    }

    @Inject(method={"method_25426"}, at={@At(value="TAIL")})
    private void boryaSkinEditor$addWardrobeButton(CallbackInfo ci) {
        int x;
        int buttonWidth = 96;
        int buttonHeight = 20;
        int y = this.field_22790 / 4 + 48;
        if (this.field_22789 >= 420) {
            x = this.field_22789 / 2 + 104;
        } else {
            x = this.field_22789 / 2 - 100;
            y += 24;
            buttonWidth = 200;
        }
        this.method_37063(class_4185.method_46430((class_2561)class_2561.method_43470((String)"\u0413\u0430\u0440\u0434\u0435\u0440\u043e\u0431"), button -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new BoryaSkinScreen(this));
            }
        }).method_46434(x, y, buttonWidth, buttonHeight).method_46431());
    }
}

