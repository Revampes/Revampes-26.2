package xyz.revampes.Revamp.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.modules.impl.dungeon.BetterTerminal;
import xyz.revampes.Revamp.modules.impl.dungeon.LeapMenu;

/**
 * Better Terminal has to suppress the chest texture here rather than in
 * {@code extractContents}: 26.2 renders a screen in two steps, and
 * {@code Screen#extractRenderStateWithTooltipAndSubtitles} calls {@code extractBackground}
 * (the chest panel, via this override) before {@code extractRenderState} (which reaches
 * {@code AbstractContainerScreen#extractContents}). Cancelling only {@code extractContents}
 * leaves the chest texture on screen.
 */
@Mixin(ContainerScreen.class)
public abstract class ContainerScreenMixin {

    @Unique
    private boolean revampes$backgroundScaled;

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void revampes$beforeBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        revampes$backgroundScaled = false;

        ContainerScreen screen = (ContainerScreen) (Object) this;

        LeapMenu leapMenu = ModuleManager.leapMenu;
        if (leapMenu != null && leapMenu.hidesVanillaChest(screen)) {
            ci.cancel();
            return;
        }

        BetterTerminal module = ModuleManager.betterTerminal;
        if (module == null) return;

        if (module.hidesVanillaChest(screen)) {
            ci.cancel();
            return;
        }

        float scale = module.chestDisplayScale(screen);
        if (scale == 1.0f) return;

        Matrix3x2fStack pose = context.pose();
        pose.pushMatrix();
        pose.scale(scale, scale);
        revampes$backgroundScaled = true;
    }

    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void revampes$afterBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!revampes$backgroundScaled) return;
        revampes$backgroundScaled = false;
        context.pose().popMatrix();
    }
}

