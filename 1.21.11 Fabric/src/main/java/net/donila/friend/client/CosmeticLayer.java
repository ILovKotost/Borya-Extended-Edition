package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import ru.tixyyy.boryaskineditor.CosmeticManager;
import ru.tixyyy.boryaskineditor.CosmeticModelLoader;

/** Renders the accessory selected in the fitting room on the live Borya model. */
@Environment(EnvType.CLIENT)
public final class CosmeticLayer extends class_3887<net.minecraft.class_10055, class_591> {
    public CosmeticLayer(class_3883<net.minecraft.class_10055, class_591> parent) {
        super(parent);
    }

    @Override
    public void method_4199(class_4587 matrices, net.minecraft.class_11659 queue, int light,
                            net.minecraft.class_10055 state, float netHeadYaw, float headPitch) {
        if (!(state instanceof WalkerRenderState) || !CosmeticManager.isEnabled()) return;
        String selected = CosmeticManager.getSelectedModel();
        if (selected == null || selected.isBlank()) return;

        CosmeticModelLoader.ParsedModel parsed = CosmeticModelLoader.getModel(selected);
        if (parsed == null) return;

        class_591 base = this.method_17165();
        if (!(base instanceof BoryaModel model)) return;
        model.method_62110(state);
        class_630 anchor = switch (CosmeticManager.getAnchorPart()) {
            case HEAD -> model.field_3398;
            case BODY -> model.field_3391;
            case RIGHT_ARM -> model.field_3401;
            case LEFT_ARM -> model.field_27433;
            case RIGHT_LEG -> model.field_3392;
            case LEFT_LEG -> model.field_3397;
        };

        matrices.method_22903();
        anchor.method_22703(matrices);
        matrices.method_46416(CosmeticManager.getX(), CosmeticManager.getY(), CosmeticManager.getZ());
        matrices.method_22907(net.minecraft.class_7833.field_40718.rotationDegrees(CosmeticManager.getRotZ()));
        matrices.method_22907(net.minecraft.class_7833.field_40716.rotationDegrees(CosmeticManager.getRotY()));
        matrices.method_22907(net.minecraft.class_7833.field_40714.rotationDegrees(CosmeticManager.getRotX()));
        float scale = CosmeticManager.getScale();
        matrices.method_22905(scale, scale, scale);
        var geometry = new QueuedGeometry();
        CosmeticModelLoader.renderModel(parsed, new class_4587(), geometry, light, CosmeticManager.getColor());
        geometry.submit(matrices, queue);
        matrices.method_22909();
    }
}
