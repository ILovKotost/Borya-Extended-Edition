package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.task.DanceStyle;
import net.minecraft.class_10055;
import net.minecraft.class_10255;
import net.minecraft.class_1268;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_3489;
import net.minecraft.class_572.class_573;

final class WalkerRenderState extends FaceLayer.State {
    class_2960 texture;
    boolean boating;
    boolean paddling;
    boolean falling;
    boolean tiltFromFall;
    boolean offhandShield;
    boolean raiseOffhand;
    float fallProgress;
    DanceStyle dance;
    Bubbles.Display bubble;

    void capture(WalkerEntity entity, float tickDelta) {
        showOuterLayers(this);
        boolean motion = BoryaOptions.motion();
        boating = entity.method_5854() instanceof class_10255;
        paddling = motion && entity.method_5854() instanceof class_10255 boat
            && boat.method_5642() == entity && (boat.method_64491(0) || boat.method_64491(1));
        var offhand = entity.method_6079();
        offhandShield = offhand.method_31574(class_1802.field_8378);
        raiseOffhand = offhand.method_31573(class_3489.field_58042)
            || offhand.method_31573(class_3489.field_15527)
            || offhand.method_31573(class_3489.field_42611)
            || offhand.method_31573(class_3489.field_42612);
        falling = false;
        tiltFromFall = false;
        fallProgress = 0f;
        dance = null;
        bubble = null;
        if (entity instanceof BoryaEntity borya) {
            field_53410 = !boating && entity.method_18276();
            var active = entity.method_6030();
            field_55304 = entity.method_6115() && active.method_31574(class_1802.field_8102)
                ? class_573.field_3403 : class_573.field_3409;
            field_55306 = entity.method_6115() && entity.method_6058() == class_1268.field_5810
                && active.method_31574(class_1802.field_8255) ? class_573.field_3406 : class_573.field_3409;
            falling = motion && borya.анимацияПадения();
            tiltFromFall = !boating && (borya.лежитПослеПадения() || borya.анимацияПадения())
                && !entity.method_41328(net.minecraft.class_4050.field_18078);
            fallProgress = motion ? borya.доляПадения(tickDelta) : 1f;
            raiseOffhand |= borya.показывает();
            if (BoryaOptions.overhead() || QuestionDisplay.head(entity.method_5628()) != null) {
                bubble = Bubbles.capture(entity);
            }
            if (motion && borya.dancing()) {
                dance = DanceStyle.fromWire(borya.danceStyle());
                field_55305.method_65605();
                field_55307.method_65605();
            }
        }
    }

    static void showOuterLayers(class_10055 state) {
        state.field_53543 = true;
        state.field_53544 = true;
        state.field_53545 = true;
        state.field_53546 = true;
        state.field_53530 = true;
        state.field_53531 = true;
    }
}
