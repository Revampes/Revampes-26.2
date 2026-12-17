package xyz.revampes.Revamp.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.revampes.Revamp.Revampes;
import xyz.revampes.Revamp.events.impl.*;
import xyz.revampes.Revamp.interfaces.ICameraOverriddenEntity;
import xyz.revampes.Revamp.modules.impl.render.FreeLook;
import xyz.revampes.Revamp.utility.DirectionalInput;
import xyz.revampes.Revamp.utility.Rotations;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends net.minecraft.client.player.AbstractClientPlayer implements ICameraOverriddenEntity {

    public LocalPlayerMixin(net.minecraft.client.multiplayer.ClientLevel level, com.mojang.authlib.GameProfile profile) {
        super(level, profile);
    }

    @Unique private float cameraPitch;
    @Unique private float cameraYaw;
    @Shadow public net.minecraft.client.player.ClientInput input;


    @ModifyExpressionValue(
            method = {"sendPosition", "tick"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getYRot()F")
    )
    private float hookSilentRotationYaw(float original) {
        if (Rotations.rotating) {
            return Rotations.lastServerYaw = Rotations.serverYaw;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = {"sendPosition", "tick"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXRot()F")
    )
    private float hookSilentRotationPitch(float original) {
        if (Rotations.rotating) {
            Rotations.lastServerPitch = Rotations.serverPitch;
            return Rotations.serverPitch;
        }
        return original;
    }


    @Inject(method = "sendPosition", at = @At("HEAD"))
    private void hookPreSendMovementPackets(CallbackInfo ci) {
        Revampes.EVENT_BUS.post(PreSendMovementPacketsEvent.get());

        PreMotionEvent preMotionEvent = new PreMotionEvent(
                this.getX(), this.getY(), this.getZ(),
                this.getYRot(), this.getXRot(),
                this.onGround(), this.isSprinting(), this.isCrouching()
        );
        Revampes.EVENT_BUS.post(preMotionEvent);
    }

    @Inject(method = "sendPosition", at = @At("TAIL"))
    private void hookPostSendMovementPackets(CallbackInfo ci) {
        Revampes.EVENT_BUS.post(PostSendMovementPacketsEvent.get());
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = At.Shift.AFTER))
    private void hookSprintInput(CallbackInfo ci) {
        var event = new SprintEvent(new DirectionalInput(this.input.keyPresses), this.input.hasForwardImpulse(), SprintEvent.Source.INPUT);
        Revampes.EVENT_BUS.post(event);
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;canStartSprinting()Z"))
    private boolean modifyCanSprint(boolean original) {
        var event = new SprintEvent(new DirectionalInput(this.input.keyPresses), original, SprintEvent.Source.MOVEMENT_TICK);
        Revampes.EVENT_BUS.post(event);
        return event.getSprint();
    }

    @ModifyExpressionValue(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;shouldStopRunSprinting()Z"))
    private boolean hookSprintStop(boolean original) {
        var event = new SprintEvent(new DirectionalInput(this.input.keyPresses), !original, SprintEvent.Source.MOVEMENT_TICK);
        Revampes.EVENT_BUS.post(event);
        return !event.getSprint();
    }

    @Override @Unique public float revampes$getCameraPitch() { return this.cameraPitch; }
    @Override @Unique public float revampes$getCameraYaw() { return this.cameraYaw; }
    @Override @Unique public void revampes$setCameraPitch(float pitch) { this.cameraPitch = pitch; }
    @Override @Unique public void revampes$setCameraYaw(float yaw) { this.cameraYaw = yaw; }
}