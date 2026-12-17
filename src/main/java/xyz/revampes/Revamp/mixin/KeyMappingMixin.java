package xyz.revampes.Revamp.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import xyz.revampes.Revamp.Revampes;
import xyz.revampes.Revamp.interfaces.IKeyMapping;

import static xyz.revampes.Revamp.Revampes.mc;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin implements IKeyMapping
{
    @Shadow
    private InputConstants.Key key;

    @Override
    @Unique
    @Deprecated
    public boolean revampes$isActuallyDown()
    {
        Window window = mc.getWindow();
        int code = key.getValue();

        if(key.getType() == InputConstants.Type.MOUSE)
            return GLFW.glfwGetMouseButton(window.handle(), code) == 1;

        return InputConstants.isKeyDown(window, code);
    }

    @Override
    @Unique
    @Deprecated
    public void revampes$resetPressedState()
    {
        setDown(revampes$isActuallyDown());
    }

    @Override
    @Unique
    @Deprecated
    public void revampes$simulatePress(boolean pressed)
    {
        Minecraft mc = Revampes.mc;
        Window window = mc.getWindow();
        int action = pressed ? 1 : 0;

        switch(key.getType())
        {
            case KEYSYM:
                mc.keyboardHandler.keyPress(window.handle(), action,
                        new KeyEvent(key.getValue(), 0, 0));
                break;

            case SCANCODE:
                mc.keyboardHandler.keyPress(window.handle(), action,
                        new KeyEvent(GLFW.GLFW_KEY_UNKNOWN, key.getValue(), 0));
                break;

            case MOUSE:
                mc.mouseHandler.onButton(window.handle(),
                        new MouseButtonInfo(key.getValue(), 0), action);
                break;

            default:
                System.out.println("Unknown key mapping type: " + key.getType());
                break;
        }
    }

    @Override
    @Shadow
    public abstract void setDown(boolean pressed);
}