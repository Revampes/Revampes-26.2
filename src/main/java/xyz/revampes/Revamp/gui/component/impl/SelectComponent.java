package xyz.revampes.Revamp.gui.component.impl;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import xyz.revampes.Revamp.gui.LiquidGlassStyle;
import xyz.revampes.Revamp.gui.component.Component;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.modules.impl.client.UI;
import xyz.revampes.Revamp.settings.impl.SelectSetting;
import xyz.revampes.Revamp.utility.RenderUtils;

import java.awt.*;

import static xyz.revampes.Revamp.Revampes.mc;

public class SelectComponent extends Component {
    private static final float BOX_WIDTH = 88;
    private static final float RIGHT_INSET = 8;
    private final SelectSetting setting;
    private boolean expanded;
    private boolean clickConsumed;

    public SelectComponent(SelectSetting setting, float x, float y, float width, float height) {
        super(x, y, width, height);
        this.setting = setting;
        this.expanded = false;
        this.clickConsumed = false;
    }

    @Override
    public void render(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (!isVisible()) return;
        boolean isLight = UI.clickGuiColor.getValue() == 0;
        float boxX = x + width - BOX_WIDTH - RIGHT_INSET;
        isHovered = mouseX >= boxX && mouseX <= boxX + BOX_WIDTH && mouseY >= y && mouseY <= y + height;

        context.text(mc.font, setting.getTransName(), (int) (x + 2), (int) (y + height / 2 - 4), LiquidGlassStyle.isEnabled() ? LiquidGlassStyle.textColor() : isLight ? Color.BLACK.getRGB() : Color.WHITE.getRGB(), false);

        float boxHeight = Math.min(height - 2, 24);
        float boxY = y + (height - boxHeight) / 2;
        RenderUtils.drawRoundedRect(context, boxX, boxY, BOX_WIDTH, boxHeight, 7,
                isHovered ? (isLight ? 0xFFE4E6E8 : 0xFF383838) : (isLight ? 0xFFF1F1F1 : 0xFF2A2A2A));
        RenderUtils.drawRoundedBorder(context, boxX, boxY, BOX_WIDTH, boxHeight, 7,
                isLight ? 0xFFDDDDDD : 0xFF414141);

        String currentOption = setting.getTransOptions()[(int) setting.getValue()];
        context.text(mc.font, net.minecraft.network.chat.Component.literal(currentOption), (int) (boxX + 7), (int) (y + height / 2 - 4), LiquidGlassStyle.textColor(), false);

        context.text(mc.font, net.minecraft.network.chat.Component.literal(expanded ? "▲" : "▼"), (int) (boxX + BOX_WIDTH - 12), (int) (y + height / 2 - 4), LiquidGlassStyle.textColor(), false);

        if (expanded) {
            if (LiquidGlassStyle.isEnabled()) {
                LiquidGlassStyle.drawGlass(context, boxX, y + height, BOX_WIDTH,
                        setting.getOptions().length * height, 5,
                        isLight ? 0xFFF7F7F7 : 0xFF252525);
            } else {
                context.fill((int) boxX, (int) (y + height),
                        (int) (boxX + BOX_WIDTH), (int) (y + height + setting.getOptions().length * height),
                        0xFF000000);
            }

            for (int i = 0; i < setting.getTransOptions().length; i++) {
                int optionY = (int) (y + height * (i + 1));
                boolean optionHovered = mouseX >= boxX && mouseX <= boxX + BOX_WIDTH &&
                        mouseY >= optionY && mouseY < optionY + height;

                if (LiquidGlassStyle.isEnabled()) {
                    LiquidGlassStyle.drawControl(context, boxX + 2, optionY + 1,
                            BOX_WIDTH - 4, height - 2, false, optionHovered);
                } else {
                    context.fill((int) boxX, optionY,
                            (int) (boxX + BOX_WIDTH), optionY + (int) height,
                            isLight ? (optionHovered ? 0xFFE9E9E9 : 0xFFF5F5F5)
                                    : (optionHovered ? 0xFF383838 : 0xFF292929));
                }

                context.text(mc.font, net.minecraft.network.chat.Component.literal(setting.getTransOptions()[i]),
                        (int) (boxX + 7), optionY + (int) (height / 2 - 4),
                        LiquidGlassStyle.isEnabled() ? LiquidGlassStyle.textColor()
                                : isLight ? Color.BLACK.getRGB() : Color.WHITE.getRGB(), false);
            }
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isVisible() || button != 0) return;

        clickConsumed = false;

        float boxX = x + width - BOX_WIDTH - RIGHT_INSET;
        if (mouseX >= boxX && mouseX <= boxX + BOX_WIDTH && mouseY >= y && mouseY <= y + height) {
            expanded = !expanded;
            clickConsumed = true;
            return;
        }

        if (expanded) {
            for (int i = 0; i < setting.getTransOptions().length; i++) {
                int optionY = (int) (y + height * (i + 1));
                if (mouseX >= boxX && mouseX <= boxX + BOX_WIDTH &&
                        mouseY >= optionY && mouseY < optionY + height) {
                    setting.setValue(i);
                    expanded = false;
                    clickConsumed = true;
                    return;
                }
            }

            float selectBottom = y + height + setting.getTransOptions().length * height;
            if (mouseX >= boxX && mouseX <= boxX + BOX_WIDTH &&
                    mouseY >= y + height && mouseY <= selectBottom) {
                expanded = false;
                clickConsumed = true;
                return;
            }
        }
    }

    public boolean isClickConsumed() {
        return clickConsumed;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public int getOptionsLength() {
        return setting != null ? setting.getTransOptions().length : 0;
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }
}
