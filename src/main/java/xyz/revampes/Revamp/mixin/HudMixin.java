package xyz.revampes.Revamp.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.revampes.Revamp.Revampes;
import xyz.revampes.Revamp.events.impl.Render2DEvent;
import xyz.revampes.Revamp.events.impl.TitleReceivedEvent;
import xyz.revampes.Revamp.modules.ModuleManager;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Shadow
    private Component title;
    @Shadow
    private Component subtitle;

    @Unique
    private String revampes$lastTitleMessage = "";
    @Unique
    private String revampes$lastSubtitleMessage = "";

    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void onExtractScoreboardSidebar(GuiGraphicsExtractor graphics, Objective objective, CallbackInfo ci) {
        if (ModuleManager.noHudElement.isEnabled() && ModuleManager.noHudElement.scoreboard.isToggled()) ci.cancel();
    }

    @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void onExtractScoreboardSidebar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ModuleManager.noHudElement.isEnabled() && ModuleManager.noHudElement.scoreboard.isToggled()) ci.cancel();
    }

    @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
    private void onExtractTitle(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ModuleManager.noHudElement.isEnabled() && ModuleManager.noHudElement.title.isToggled()) ci.cancel();
    }

    /**
     * Reports the currently displayed title/subtitle (deduplicated) so trackers such as
     * the Kuudra supply progress can read it, matching IQAddons' InGameHudMixin behaviour.
     */
    @Inject(method = "extractTitle", at = @At("HEAD"))
    private void onExtractTitleEvent(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        boolean hasTitle = title != null && !title.getString().isEmpty();
        boolean hasSubtitle = subtitle != null && !subtitle.getString().isEmpty();
        if (!hasTitle && !hasSubtitle) {
            revampes$lastTitleMessage = "";
            revampes$lastSubtitleMessage = "";
            return;
        }

        String currentTitleMessage = title == null ? "" : title.getString();
        String currentSubtitleMessage = subtitle == null ? "" : subtitle.getString();
        if (currentTitleMessage.equals(revampes$lastTitleMessage)
                && currentSubtitleMessage.equals(revampes$lastSubtitleMessage)) {
            return;
        }

        revampes$lastTitleMessage = currentTitleMessage;
        revampes$lastSubtitleMessage = currentSubtitleMessage;

        Revampes.EVENT_BUS.post(new TitleReceivedEvent(title, subtitle));
    }

    @Inject(method = "extractConfusionOverlay", at = @At("HEAD"), cancellable = true)
    private void onExtractNausea(GuiGraphicsExtractor graphics, float strength, CallbackInfo ci) {
        if (ModuleManager.antiDebuff.isEnabled() && ModuleManager.antiDebuff.nausea.isToggled()) ci.cancel();
    }

    /**
     * Hides vanilla's camera overlay texture (e.g. the pumpkin / powder-snow outline screen tint).
     * Blindness and darkness no longer use a texture overlay in 26.2 — they are handled by
     * {@code BlindnessFogEnvironmentMixin} (fog) and {@code LightmapRenderStateExtractorMixin}
     * (world darkening).
     */
    @Inject(method = "extractTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void onExtractTextureOverlay(GuiGraphicsExtractor graphics, Identifier texture, float opacity, CallbackInfo ci) {
        if (!ModuleManager.antiDebuff.isEnabled() || !ModuleManager.antiDebuff.antiBlind.isToggled()) return;
        if (texture == null) return;
        String path = texture.getPath();
        if (path.contains("blindness") || path.contains("darkness")) ci.cancel();
    }

    @Inject(method = "onDisconnected", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;clearMessages(Z)V"), cancellable = true)
    private void onClear(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(at = @At("HEAD"), method = "extractTabList(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V")
    private void onRenderPlayerList(GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
        var mc = Minecraft.getInstance();

        float tickDelta = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        Revampes.EVENT_BUS.post(Render2DEvent.get(context, context.guiWidth(),
                context.guiHeight(), tickDelta));
    }
}
