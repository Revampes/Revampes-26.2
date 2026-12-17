package xyz.revampes.Revamp.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.fog.environment.MobEffectFogEnvironment;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import xyz.revampes.Revamp.modules.ModuleManager;

/**
 * AntiBlind fog.
 * <p>
 * In 26.2 the blindness fog is produced by {@code BlindnessFogEnvironment}, which does not declare
 * {@code isApplicable} itself - the single implementation lives in the abstract parent
 * {@code MobEffectFogEnvironment} and asks {@code LivingEntity.hasEffect(getMobEffect())}.
 * That parent is shared with {@code DarknessFogEnvironment}, so the mixin is applied to the parent
 * ({@link Pseudo} keeps it off the concrete subclasses, which no longer own the method) and the
 * effect is checked at runtime: only the blindness environment reports "not affected", so the tiny
 * blindness view distance and its fog disappear while darkness and water / lava fog keep working.
 * The matching world darkening is handled in {@link LightmapRenderStateExtractorMixin}.
 */
@Pseudo
@Mixin(MobEffectFogEnvironment.class)
public abstract class BlindnessFogEnvironmentMixin {

    @ModifyExpressionValue(method = "isApplicable",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean revampes$antiBlindFog(boolean original) {
        if (!original || !ModuleManager.antiDebuff.isEnabled() || !ModuleManager.antiDebuff.antiBlind.isToggled()) {
            return original;
        }
        Holder<MobEffect> effect = ((MobEffectFogEnvironment) (Object) this).getMobEffect();
        return !(effect != null && effect.is(MobEffects.BLINDNESS));
    }
}