package xyz.revampes.Revamp.interfaces;

import net.minecraft.client.KeyMapping;

public interface IKeyMapping {

    public default boolean revampes$isActuallyDown()
    {
        return revampes$isActuallyDown();
    }

    public default void revampes$resetPressedState()
    {
        revampes$resetPressedState();
    }

    public default void revampes$simulatePress(boolean pressed)
    {
        revampes$simulatePress(pressed);
    }

    public default void setDown(boolean down)
    {
        asVanilla().setDown(down);
    }

    public default KeyMapping asVanilla()
    {
        return (KeyMapping)this;
    }

    public static IKeyMapping get(KeyMapping kb)
    {
        return (IKeyMapping)kb;
    }
}