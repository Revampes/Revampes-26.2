package xyz.revampes.Revamp.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.modules.impl.render.FreeLook;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @ModifyArgs(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private void onAlignSetRotationArgs(Args args, float partialTicks) {
        FreeLook freeLook = ModuleManager.freeLook;
        if (FreeLook.freelooking) {
            args.set(0, freeLook.cameraYaw);
            args.set(1, freeLook.cameraPitch);
        }
    }

    /**
     * AntiBlind: makes the camera never report blindness/darkness (the two {@code MobEffects}
     * {@code hasEffect} checks in {@code extractRenderState}, 26.2's world darkening switch).
     * Returning {@code false} yields {@code darkenWorldAmount = 0}, so the world is not darkened;
     * the fog environments that read the same render state turn back into normal air fog.
     */
    @ModifyExpressionValue(method = "extractRenderState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean onHasBlindnessEffect(boolean original) {
        if (original && ModuleManager.antiDebuff.isEnabled() && ModuleManager.antiDebuff.antiBlind.isToggled()) {
            return false;
        }
        return original;
    }
}
