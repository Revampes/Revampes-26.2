package xyz.revampes.Revamp.gui.component.impl;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import xyz.revampes.Revamp.gui.ClickGui;
import xyz.revampes.Revamp.gui.LiquidGlassStyle;
import xyz.revampes.Revamp.modules.Module;
import xyz.revampes.Revamp.gui.component.Component;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.modules.impl.client.UI;
import xyz.revampes.Revamp.settings.Setting;
import xyz.revampes.Revamp.settings.impl.ActionButtonSetting;
import xyz.revampes.Revamp.utility.RenderUtils;

import java.util.ArrayList;
import java.util.List;

import java.awt.*;
import static xyz.revampes.Revamp.Revampes.mc;

public class ModuleComponent extends Component {
    private final Module module;
    private boolean expanded;
    private final List<Component> settingComponents;
    private final float moduleSpacing = 5f;

    public ModuleComponent(Module module, float x, float y, float width, float height) {
        super(x, y, width, height);
        this.module = module;
        this.expanded = false;
        this.settingComponents = new ArrayList<>();

        float settingY = y + height + moduleSpacing;
        String currentGroup = "";
        for (Setting setting : module.getSettings()) {
            if (!setting.getGroup().isEmpty() && !setting.getGroup().equals(currentGroup)) {
                currentGroup = setting.getGroup();
                settingComponents.add(new LabelComponent(currentGroup, x + 5, settingY, width - 10, 11));
                settingY += 11 + 2;
            }
            if (setting instanceof xyz.revampes.Revamp.settings.impl.KeyBindSetting) {
                settingComponents.add(new KeyBindComponent((xyz.revampes.Revamp.settings.impl.KeyBindSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            } else if (setting instanceof ActionButtonSetting) {
                settingComponents.add(new ActionButtonComponent((ActionButtonSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            } else if (setting instanceof xyz.revampes.Revamp.settings.impl.ButtonSetting) {
                settingComponents.add(new ButtonComponent((xyz.revampes.Revamp.settings.impl.ButtonSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            } else if (setting instanceof xyz.revampes.Revamp.settings.impl.SliderSetting) {
                settingComponents.add(new SliderComponent((xyz.revampes.Revamp.settings.impl.SliderSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            } else if (setting instanceof xyz.revampes.Revamp.settings.impl.SelectSetting) {
                settingComponents.add(new SelectComponent((xyz.revampes.Revamp.settings.impl.SelectSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            } else if (setting instanceof xyz.revampes.Revamp.settings.impl.MultiSelectSetting) {
                settingComponents.add(new MultiSelectComponent((xyz.revampes.Revamp.settings.impl.MultiSelectSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            } else if (setting instanceof xyz.revampes.Revamp.settings.impl.InputSetting) {
                settingComponents.add(new InputComponent((xyz.revampes.Revamp.settings.impl.InputSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            } else if (setting instanceof xyz.revampes.Revamp.settings.impl.ColorSetting) {
                settingComponents.add(new ColorComponent((xyz.revampes.Revamp.settings.impl.ColorSetting) setting,
                        x + 5, settingY, width - 10, height - 5));
                settingY += height - 5 + 2;
            }
        }
    }

    @Override
    public void render(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        isHovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        boolean isLight = UI.clickGuiColor.getValue() == 0;
        boolean isDangerous = ModuleManager.isDangerousModule(this.module);
        int background = isLight ? 0xFFFFFFFF : 0xFF202020;
        int outline = isLight ? 0xFFE2E2E2 : 0xFF303030;
        RenderUtils.drawRoundedRect(context, x, y, width, height, 8,
                isHovered ? (isLight ? 0xFFFFFFFF : 0xFF252525) : background);
        RenderUtils.drawRoundedBorder(context, x, y, width, height, 8,
                isDangerous ? 0xFFB01235 : outline);
        int text = module.isHidden() ? 0xFFFF7777 : (isLight ? 0xFF17191C : 0xFFF2F2F2);
        context.text(mc.font, module.getTransName(), (int) (x + 11), (int) (y + 7), text, false);
        String description = module.getDesc().isEmpty() ? module.moduleCategory().name() : module.getDesc();
        List<FormattedCharSequence> lines = mc.font.split(net.minecraft.network.chat.Component.literal(description), (int) width - 58);
        if (!lines.isEmpty()) context.text(mc.font, lines.get(0), (int) (x + 11), (int) (y + 22),
                isLight ? 0xFF777777 : 0xFF858585, false);
        float switchX = x + width - 38;
        float switchY = y + (height - 16) / 2f;
        boolean switchHover = mouseX >= switchX && mouseX <= switchX + 28 && mouseY >= switchY && mouseY <= switchY + 16;
        RenderUtils.drawRoundedRect(context, switchX, switchY, 28, 16, 8,
                module.isEnabled() ? (isLight ? 0xFF8A939A : 0xFFB4B4B4) : (isLight ? 0xFFDADADA : 0xFF3A3A3A));
        RenderUtils.drawRoundedRect(context, module.isEnabled() ? switchX + 14 : switchX + 2, switchY + 2, 12, 12, 6,
                module.isEnabled() ? 0xFFFFFFFF : (isLight ? 0xFFFFFFFF : 0xFF858585));
        if (expanded) RenderUtils.drawRoundedBorder(context, x, y, width, getTotalHeight(), 8, outline);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            if (button == 0 && mouseX >= x + width - 44 && module != ModuleManager.ui) module.toggle();
            else if (button == 0 || button == 1) expanded = !expanded;
            else if (button == 2) module.setHidden(!module.isHidden());
            return;
        }
    }

    /**
     * Layout height of this module including every visible setting.
     *
     * <p>Computed on demand rather than cached during {@code render}: the cached value used to
     * be reset to the collapsed height whenever the ClickGui rebuilt its component list, which
     * made a tall, partially scrolled-out module stop rendering and pulled every module below
     * it upwards (the "scrolling teleports" symptom).
     */
    public float getTotalHeight() {
        if (!expanded) return height + moduleSpacing;

        float total = height + 6;
        for (Component component : settingComponents) {
            if (component.isVisible()) {
                total += component.getHeight() + 3;
                if (component instanceof ColorComponent color && color.isExpanded()) {
                    total += color.getPickerHeight();
                }
            }
        }
        return total;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    public Module getModule() {
        return module;
    }

    public void mouseReleased(double mouseX, double mouseY, int button) {
        if (expanded) {
            for (Component component : settingComponents) {
                if (component instanceof SliderComponent) {
                    ((SliderComponent) component).mouseReleased(mouseX, mouseY, button);
                } else if (component instanceof ColorComponent) {
                    ((ColorComponent) component).mouseReleased();
                }
            }
        }
    }

    public void mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (expanded) {
            for (Component component : settingComponents) {
                if (component instanceof SliderComponent) {
                    ((SliderComponent) component).mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
                } else if (component instanceof ColorComponent) {
                    ((ColorComponent) component).mouseDragged(mouseX, mouseY, button);
                }
            }
        }
    }

    public List<Component> getSettingComponents() {
        return settingComponents;
    }
}
