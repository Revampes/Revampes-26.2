package xyz.revampes.Revamp.interfaces;

import net.minecraft.network.chat.Component;

public interface IChatComponent {
    Component revampes$getMessageAt(double mouseX, double mouseY, int screenHeight);
}