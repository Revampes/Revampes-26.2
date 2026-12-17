package xyz.revampes.Revamp.mixin;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.revampes.Revamp.Revampes;
import xyz.revampes.Revamp.events.impl.MouseButtonEvent;
import xyz.revampes.Revamp.events.impl.MouseScrollEvent;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.utility.Input;
import xyz.revampes.Revamp.utility.KeyAction;

import static org.lwjgl.glfw.GLFW.GLFW_RELEASE;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow
    public abstract double getScaledXPos(Window window);
    @Shadow
    public abstract double getScaledYPos(Window window);
    @Shadow @Final
    private Minecraft minecraft;

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void onMouseButton(long handle, MouseButtonInfo input, int action, CallbackInfo ci) {
        int button = input.button();
        Input.setButtonState(button, action != GLFW_RELEASE);

        var window = this.minecraft.getWindow();
        double xm = this.getScaledXPos(window);
        double ym = this.getScaledYPos(window);

        if (Revampes.EVENT_BUS.post(MouseButtonEvent.get(button, KeyAction.get(action), xm, ym)).isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (Revampes.EVENT_BUS.post(MouseScrollEvent.get(vertical)).isCancelled()) {
            ci.cancel();
        }
    }

    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void onLockCursor(CallbackInfo ci) {
        if (ModuleManager.ungrabMouse != null && ModuleManager.ungrabMouse.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void onUpdateMouse(CallbackInfo ci) {
        if (ModuleManager.ungrabMouse != null && ModuleManager.ungrabMouse.isEnabled()) {
            ci.cancel();
        }
    }
}