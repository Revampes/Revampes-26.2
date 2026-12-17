package xyz.revampes.Revamp.gui.component.impl;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import xyz.revampes.Revamp.gui.LiquidGlassStyle;
import xyz.revampes.Revamp.gui.component.Component;
import xyz.revampes.Revamp.modules.impl.client.UI;
import xyz.revampes.Revamp.settings.impl.MultiSelectSetting;
import xyz.revampes.Revamp.utility.RenderUtils;

import java.awt.Color;

import static xyz.revampes.Revamp.Revampes.mc;

public class MultiSelectComponent extends Component {
    private static final float BOX_WIDTH = 88;
    private static final float RIGHT_INSET = 8;

    private final MultiSelectSetting setting;
    private boolean expanded;

    public MultiSelectComponent(MultiSelectSetting setting, float x, float y, float width, float height) {
        super(setting, x, y, width, height);
        this.setting = setting;
    }

    @Override
    public void render(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (!isVisible()) return;

        boolean isLight = UI.clickGuiColor.getValue() == 0;
        float boxX = x + width - BOX_WIDTH - RIGHT_INSET;
        isHovered = mouseX >= boxX && mouseX <= boxX + BOX_WIDTH && mouseY >= y && mouseY <= y + height;

        int textColor = LiquidGlassStyle.isEnabled() ? LiquidGlassStyle.textColor()
                : isLight ? Color.BLACK.getRGB() : Color.WHITE.getRGB();

        context.text(mc.font, setting.getName(), (int) (x + 2), (int) (y + height / 2 - 4), textColor, false);

        float boxHeight = Math.min(height - 2, 24);
        float boxY = y + (height - boxHeight) / 2;
        RenderUtils.drawRoundedRect(context, boxX, boxY, BOX_WIDTH, boxHeight, 7,
                isHovered ? (isLight ? 0xFFE4E6E8 : 0xFF383838) : (isLight ? 0xFFF1F1F1 : 0xFF2A2A2A));
        RenderUtils.drawRoundedBorder(context, boxX, boxY, BOX_WIDTH, boxHeight, 7, isLight ? 0xFFDDDDDD : 0xFF414141);

        String summary = setting.getSummary();
        context.text(mc.font, net.minecraft.network.chat.Component.literal(summary), (int) (boxX + 7), (int) (y + height / 2 - 4),
                LiquidGlassStyle.isEnabled() ? LiquidGlassStyle.textColor() : isLight ? Color.BLACK.getRGB() : Color.WHITE.getRGB(),
                false);

        context.text(mc.font, net.minecraft.network.chat.Component.literal(expanded ? "\u25B2" : "\u25BC"), (int) (boxX + BOX_WIDTH - 12),
                (int) (y + height / 2 - 4), isLight ? Color.BLACK.getRGB() : Color.WHITE.getRGB(), false);

        if (!expanded) return;

        String[] options = setting.getOptions();
        int listHeight = options.length * (int) height;

        if (LiquidGlassStyle.isEnabled()) {
            LiquidGlassStyle.drawGlass(context, boxX, y + height, BOX_WIDTH, listHeight, 5,
                    isLight ? 0xFFF7F7F7 : 0xFF252525);
        } else {
            context.fill((int) boxX, (int) (y + height),
                    (int) (boxX + BOX_WIDTH), (int) (y + height + listHeight), 0xFF000000);
        }

        for (int i = 0; i < options.length; i++) {
            int optionY = (int) (y + height * (i + 1));
            boolean optionHovered = mouseX >= boxX && mouseX <= boxX + BOX_WIDTH
                    && mouseY >= optionY && mouseY < optionY + height;

            if (LiquidGlassStyle.isEnabled()) {
                LiquidGlassStyle.drawControl(context, boxX + 2, optionY + 1, BOX_WIDTH - 4, height - 2,
                        setting.isSelected(i), optionHovered);
            } else {
                int color = setting.isSelected(i) ? (isLight ? 0xFFE1E4E6 : 0xFF353535)
                        : optionHovered ? (isLight ? 0xFFE9E9E9 : 0xFF383838)
                        : (isLight ? 0xFFF5F5F5 : 0xFF292929);
                context.fill((int) boxX, optionY, (int) (boxX + BOX_WIDTH), optionY + (int) height, color);
            }

            String label = (setting.isSelected(i) ? "\u2714 " : "  ") + options[i];
            context.text(mc.font, net.minecraft.network.chat.Component.literal(label), (int) (boxX + 7),
                    optionY + (int) (height / 2 - 4),
                    LiquidGlassStyle.isEnabled() ? LiquidGlassStyle.textColor() : 0xFFFFFFFF, false);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (!isVisible() || button != 0) return;

        float boxX = x + width - BOX_WIDTH - RIGHT_INSET;
        if (mouseX >= boxX && mouseX <= boxX + BOX_WIDTH && mouseY >= y && mouseY <= y + height) {
            expanded = !expanded;
            return;
        }

        if (!expanded) return;

        String[] options = setting.getOptions();
        for (int i = 0; i < options.length; i++) {
            int optionY = (int) (y + height * (i + 1));
            if (mouseX >= boxX && mouseX <= boxX + BOX_WIDTH
                    && mouseY >= optionY && mouseY < optionY + height) {
                setting.toggle(i);
                return;
            }
        }
    }

    @Override
    public boolean isVisible() {
        return setting.isVisible();
    }

    public boolean isExpanded() { return expanded; }

    public int getOptionsLength() { return setting.getOptions().length; }
}
