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
public final class CosmeticLayer extends class_3887<WalkerEntity, class_591<WalkerEntity>> {
    public CosmeticLayer(class_3883<WalkerEntity, class_591<WalkerEntity>> parent) {
        super(parent);
    }

    @Override
    public void method_4199(class_4587 matrices, class_4597 buffers, int light, WalkerEntity entity,
                            float limbSwing, float limbSwingAmount, float partialTick,
                            float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(entity instanceof BoryaEntity) || !CosmeticManager.isEnabled()) return;
        String selected = CosmeticManager.getSelectedModel();
        if (selected == null || selected.isBlank()) return;

        CosmeticModelLoader.ParsedModel parsed = CosmeticModelLoader.getModel(selected);
        if (parsed == null) return;

        class_591<WalkerEntity> base = this.method_17165();
        if (!(base instanceof BoryaModel model)) return;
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
        CosmeticModelLoader.renderModel(parsed, matrices, buffers, light, CosmeticManager.getColor());
        matrices.method_22909();
    }
}
