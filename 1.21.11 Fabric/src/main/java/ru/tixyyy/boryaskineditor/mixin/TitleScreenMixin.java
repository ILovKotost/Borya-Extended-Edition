/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package ru.tixyyy.boryaskineditor.mixin;

import net.minecraft.class_2561;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.tixyyy.boryaskineditor.BoryaSkinScreen;

@Mixin(value={class_442.class})
public abstract class TitleScreenMixin
extends class_437 {
    protected TitleScreenMixin(class_2561 title) {
        super(title);
    }

    @Inject(method={"method_25426"}, at={@At(value="TAIL")})
    private void boryaSkinEditor$addButton(CallbackInfo ci) {
        int x = 10;
        int y = 10;
        this.method_37063(class_4185.method_46430((class_2561)class_2561.method_43470((String)"\u0421\u043a\u0438\u043d\u044b \u0411\u043e\u0440\u0438"), button -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437)new BoryaSkinScreen(this));
            }
        }).method_46434(x, y, 104, 20).method_46431());
    }
}

