package xyz.revampes.Revamp.gui.component.impl;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import xyz.revampes.Revamp.gui.LiquidGlassStyle;
import xyz.revampes.Revamp.gui.component.Component;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.settings.impl.ButtonSetting;
import xyz.revampes.Revamp.utility.RenderUtils;

import java.awt.*;

import static xyz.revampes.Revamp.Revampes.mc;

public class ButtonComponent extends Component {
    private final ButtonSetting setting;

    public ButtonComponent(ButtonSetting setting, float x, float y, float width, float height) {
        super(x, y, width, height);
        this.setting = setting;
    }

    @Override
    public boolean isHovered(double mouseX, double mouseY) {
        float switchX = x + width - 36;
        float switchY = y + (height - 16) / 2f;
        return mouseX >= switchX && mouseX <= switchX + 28 && mouseY >= switchY && mouseY <= switchY + 16;
    }

    @Override
    public void render(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (!isVisible()) {
            return;
        }
        boolean isLight = ModuleManager.ui.clickGuiColor.getValue() == 0;
        isHovered = isHovered(mouseX, mouseY);
        context.text(mc.font, setting.getTransName(), (int) (x + 4), (int) (y + height / 2 - 4),
                LiquidGlassStyle.textColor(), false);
        float switchX = x + width - 36;
        float switchY = y + (height - 16) / 2f;
        RenderUtils.drawRoundedRect(context, switchX, switchY, 28, 16, 8,
                setting.isToggled() ? (isLight ? 0xFF8A939A : 0xFFB4B4B4)
                        : (isLight ? 0xFFDADADA : 0xFF3A3A3A));
        RenderUtils.drawRoundedRect(context, setting.isToggled() ? switchX + 14 : switchX + 2,
                switchY + 2, 12, 12, 6,
                setting.isToggled() ? 0xFFFFFFFF : (isLight ? 0xFFFFFFFF : 0xFF858585));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isVisible()) {
            return;
        }

        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            if (setting.isMethodButton) {
                setting.runMethod();
            } else if (isHovered(mouseX, mouseY)) {
                setting.toggle();
            }
        }
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
