package net.donila.friend.client;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.task.DanceStyle;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.client.model.HumanoidModel.ArmPose;

final class WalkerRenderState extends FaceLayer.State {
    net.minecraft.resources.Identifier texture;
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
        boating = entity.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat;
        paddling = motion && entity.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat boat
            && boat.getControllingPassenger() == entity && (boat.getPaddleState(0) || boat.getPaddleState(1));
        var offhand = entity.getOffhandItem();
        offhandShield = offhand.is(net.minecraft.world.item.Items.FISHING_ROD);
        raiseOffhand = offhand.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.Identifier.withDefaultNamespace("flowers")))
            || offhand.is(net.minecraft.tags.ItemTags.FISHES)
            || offhand.is(net.minecraft.tags.ItemTags.SWORDS)
            || offhand.is(net.minecraft.tags.ItemTags.AXES);
        falling = false;
        tiltFromFall = false;
        fallProgress = 0f;
        dance = null;
        bubble = null;
        if (entity instanceof BoryaEntity borya) {
            isCrouching = !boating && entity.isCrouching();
            var active = entity.getUseItem();
            rightArmPose = entity.isUsingItem() && active.is(net.minecraft.world.item.Items.BOW)
                ? net.minecraft.client.model.HumanoidModel.ArmPose.BOW_AND_ARROW : net.minecraft.client.model.HumanoidModel.ArmPose.EMPTY;
            leftArmPose = entity.isUsingItem() && entity.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND
                && active.is(net.minecraft.world.item.Items.SHIELD) ? net.minecraft.client.model.HumanoidModel.ArmPose.BLOCK : net.minecraft.client.model.HumanoidModel.ArmPose.EMPTY;
            falling = motion && borya.анимацияПадения();
            tiltFromFall = !boating && (borya.лежитПослеПадения() || borya.анимацияПадения())
                && !entity.hasPose(net.minecraft.world.entity.Pose.SLEEPING);
            fallProgress = motion ? borya.доляПадения(tickDelta) : 1f;
            raiseOffhand |= borya.показывает();
            if (BoryaOptions.overhead() || QuestionDisplay.head(entity.getId()) != null) {
                bubble = Bubbles.capture(entity);
            }
            if (motion && borya.dancing()) {
                dance = DanceStyle.fromWire(borya.danceStyle());
                rightHandItemState.clear();
                leftHandItemState.clear();
            }
        }
    }

    static void showOuterLayers(net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
        state.showHat = true;
        state.showJacket = true;
        state.showLeftPants = true;
        state.showRightPants = true;
        state.showLeftSleeve = true;
        state.showRightSleeve = true;
    }
}
