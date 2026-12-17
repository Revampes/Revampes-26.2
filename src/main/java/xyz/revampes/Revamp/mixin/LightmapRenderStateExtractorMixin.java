package xyz.revampes.Revamp.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import xyz.revampes.Revamp.modules.ModuleManager;

/**
 * AntiBlind world darkening / screen shading.
 * <p>
 * 26.2 darkens the world through the effect blend factor read while the directional lightmap is
 * extracted (the old {@code FogRenderer.darkenWorldAmount} is gone). This class is obfuscated in
 * production, so the mixin is marked {@link Pseudo} - otherwise the "No refMap loaded" error
 * throws when it is applied.
 */
@Pseudo
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {

    @ModifyExpressionValue(method = "extract",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F"))
    private float revampes$antiBlindDarkness(float original) {
        if (ModuleManager.antiDebuff.isEnabled() && ModuleManager.antiDebuff.antiBlind.isToggled()) {
            return 0.0f;
        }
        return original;
    }
}