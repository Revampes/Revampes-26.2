package xyz.revampes.Revamp.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import xyz.revampes.Revamp.Revampes;
import xyz.revampes.Revamp.gui.component.*;
import xyz.revampes.Revamp.gui.component.impl.CategoryComponent;
import xyz.revampes.Revamp.gui.component.impl.ColorComponent;
import xyz.revampes.Revamp.gui.component.impl.InputComponent;
import xyz.revampes.Revamp.gui.component.impl.KeyBindComponent;
import xyz.revampes.Revamp.gui.component.impl.ModuleComponent;
import xyz.revampes.Revamp.gui.component.impl.MultiSelectComponent;
import xyz.revampes.Revamp.gui.component.impl.SelectComponent;
import xyz.revampes.Revamp.hud.HudEditorScreen;
import xyz.revampes.Revamp.modules.Module;
import xyz.revampes.Revamp.modules.ModuleManager;
import xyz.revampes.Revamp.modules.impl.client.UI;
import xyz.revampes.Revamp.utility.RenderUtils;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static xyz.revampes.Revamp.Revampes.mc;

public class ClickGui extends Screen {
    private static final int EDIT_HUD_WIDTH = 62;
    private static final int EDIT_HUD_HEIGHT = 13;

    private static ClickGui instance;
    private float x, y, width, height;
    private boolean dragging;
    private float dragX, dragY;
    private static Module.category lastSelectedCategory = null;
    private Module.category selectedCategory = null;
    private final List<CategoryComponent> categoryComponents;
    private final List<ModuleComponent> moduleComponents;
    private KeyBindComponent listeningKeyBind;
    private InputComponent focusedInput;
    private float scrollOffset = 0f;
    private float categoryScrollOffset = 0f;
    private float totalModuleHeight = 0f;
    private String searchText = "";
    private boolean searchFocused;

    public ClickGui() {
        super(Component.literal("Revampes"));
        instance = this;
        float screenWidth = mc.getWindow().getGuiScaledWidth();
        float screenHeight = mc.getWindow().getGuiScaledHeight();
        this.width = Math.min(760, screenWidth - 64);
        this.height = Math.min(500, screenHeight - 64);
        this.x = (screenWidth - width) / 2f;
        this.y = (screenHeight - height) / 2f;
        this.dragging = false;
        this.selectedCategory = lastSelectedCategory;
        this.categoryComponents = new ArrayList<>();
        this.moduleComponents = new ArrayList<>();
        this.listeningKeyBind = null;
        this.focusedInput = null;

        float categoryY = categoryStartY();
        for (Module.category category : Module.category.values()) {
            categoryComponents.add(new CategoryComponent(category, x + 7, categoryY, 104,
                    categoryButtonHeight(), category == selectedCategory));
            categoryY += categorySpacing();
        }

        updateModuleComponents();
    }

    public static ClickGui getInstance() {
        if (instance == null) {
            instance = new ClickGui();
        }
        return instance;
    }

    private void updateModuleComponents() {
        Map<String, Boolean> moduleExpandedStates = new HashMap<>();
        for (ModuleComponent component : moduleComponents) {
            String moduleName = component.getModule().getName();
            moduleExpandedStates.put(moduleName, component.isExpanded());
        }

        moduleComponents.clear();
        float moduleY = y + 94;
        totalModuleHeight = 0;

        List<Module> modules = selectedCategory == null ? ModuleManager.modules : ModuleManager.getModulesByCategory(selectedCategory);
        float contentX = x + 130;
        float contentWidth = width - 145;
        float gap = 10;
        float cardWidth = Math.max(150, (contentWidth - gap) / 2f);
        float[] columnY = {moduleY, moduleY};
        for (Module module : modules) {
            if (!searchText.isBlank() && !module.getName().toLowerCase().contains(searchText.toLowerCase())
                    && !module.getDesc().toLowerCase().contains(searchText.toLowerCase())) continue;
            int column = columnY[0] <= columnY[1] ? 0 : 1;
            float moduleX = contentX + column * (cardWidth + gap);
            moduleY = columnY[column];
            ModuleComponent component = new ModuleComponent(module, moduleX, moduleY, cardWidth, 38);
            component.setExpanded(moduleExpandedStates.getOrDefault(module.getName(), false));
            moduleComponents.add(component);
            columnY[column] += component.getTotalHeight() + 8;
        }
        totalModuleHeight = Math.max(columnY[0], columnY[1]) - (y + 94);

        float maxScroll = Math.max(0, totalModuleHeight - (height - 106));
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll);
    }

    /** Recomputes the scrollable content height without rebuilding the component list. */
    private void recomputeTotalModuleHeight() {
        float[] columnHeights = {0, 0};
        for (ModuleComponent component : moduleComponents) {
            int column = columnHeights[0] <= columnHeights[1] ? 0 : 1;
            columnHeights[column] += component.getTotalHeight() + 8;
        }
        totalModuleHeight = Math.max(columnHeights[0], columnHeights[1]);
    }

    public void setFocusedInput(InputComponent input) {
        if (focusedInput != null && focusedInput != input) {
            focusedInput.setFocused(false);
        }
        focusedInput = input;
    }

    public void clearFocusedInput() {
        if (focusedInput != null) {
            focusedInput.setFocused(false);
            focusedInput = null;
        }
    }

    private float categorySpacing() {
        int count = Module.category.values().length;
        float available = Math.max(0, height - 120);
        return Math.min(29, Math.max(16, available / Math.max(1, count)));
    }

    private float categoryButtonHeight() {
        return Math.min(24, categorySpacing() - 3);
    }

    private float categoryStartY() {
        return y + 108 - categoryScrollOffset;
    }

    private float maxCategoryScroll() {
        float contentHeight = Module.category.values().length * categorySpacing();
        return Math.max(0, contentHeight - Math.max(0, height - 120));
    }

    private void layoutCategories() {
        float categoryY = categoryStartY();
        for (CategoryComponent component : categoryComponents) {
            component.updatePosition(x + 7, categoryY);
            categoryY += categorySpacing();
        }
    }

    private void layoutModuleCards() {
        float contentX = x + 130;
        float contentY = y + 94 - scrollOffset;
        float contentWidth = width - 145;
        float gap = 10;
        float cardWidth = Math.max(150, (contentWidth - gap) / 2f);
        float[] columnY = {contentY, contentY};
        for (ModuleComponent component : moduleComponents) {
            int column = columnY[0] <= columnY[1] ? 0 : 1;
            float cardY = columnY[column];
            float cardX = contentX + column * (cardWidth + gap);
            component.updatePosition(cardX, cardY);
            columnY[column] += component.getTotalHeight() + 8;
        }
        totalModuleHeight = Math.max(columnY[0], columnY[1]) - contentY;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        boolean isLight = UI.clickGuiColor.getValue() == 0;
        int bg = isLight ? 0xFFF4F4F4 : 0xFF151515;
        int rail = isLight ? 0xFFF8F8F8 : 0xFF191919;
        int border = isLight ? 0xFFE2E2E2 : 0xFF303030;
        int primary = isLight ? 0xFF17191C : 0xFFF2F2F2;
        int muted = isLight ? 0xFF777777 : 0xFF858585;
        context.fill(0, 0, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), 0x99000000);
        if (LiquidGlassStyle.isEnabled()) LiquidGlassStyle.drawPanel(context, x, y, width, height);
        RenderUtils.drawRoundedRect(context, x, y, width, height, 12, bg);
        RenderUtils.drawRoundedBorder(context, x, y, width, height, 12, border);
        context.fill((int) (x + 1), (int) (y + 1), (int) (x + 117), (int) (y + height - 1), rail);
        context.fill((int) (x + 118), (int) y, (int) (x + width), (int) (y + 44), rail);
        context.fill((int) (x + 118), (int) (y + 43), (int) (x + width), (int) (y + 44), border);
        context.fill((int) (x + 117), (int) y, (int) (x + 118), (int) (y + height), border);
        context.text(this.font, "REVAMPES", (int) (x + 138), (int) (y + 15), primary);
        context.text(this.font, "MODULES", (int) (x + 190), (int) (y + 62), muted);

        int searchX = (int) (x + width - 238);
        boolean searchHover = mouseX >= searchX && mouseX <= x + width - 80 && mouseY >= y + 8 && mouseY <= y + 36;
        LiquidGlassStyle.drawControl(context, searchX, y + 8, 158, 28, searchFocused, searchHover);
        context.text(this.font, "⌕", searchX + 10, (int) (y + 17), muted);
        String searchLabel = searchText.isEmpty() ? "Search features..." : searchText;
        context.text(this.font, searchLabel, searchX + 28, (int) (y + 17), searchText.isEmpty() ? muted : primary);
        renderEditHudButton(context, mouseX, mouseY, isLight);

        boolean allHovered = mouseX >= x + 130 && mouseX <= x + 178 && mouseY >= y + 53 && mouseY <= y + 77;
        LiquidGlassStyle.drawControl(context, x + 130, y + 53, 48, 24, selectedCategory == null, allHovered);
        context.text(this.font, "All", (int) (x + 145), (int) (y + 61), primary);
        context.enableScissor((int) (x + 1), (int) (y + 100), (int) (x + 117), (int) (y + height - 8));
        for (CategoryComponent component : categoryComponents) component.render(context, mouseX, mouseY, delta);
        context.disableScissor();

        layoutModuleCards();
        context.enableScissor((int) (x + 124), (int) (y + 84), (int) (x + width - 8), (int) (y + height - 8));
        for (ModuleComponent component : moduleComponents) {
            if (component.getY() < y + height && component.getY() + component.getTotalHeight() > y + 84) {
                if (component.isExpanded()) {
                    float settingY = component.getY() + component.getHeight() + 6;
                    for (xyz.revampes.Revamp.gui.component.Component setting : component.getSettingComponents()) {
                        if (!setting.isVisible()) continue;
                        setting.updatePosition(component.getX() + 10, settingY);
                        LiquidGlassStyle.drawControl(context, component.getX() + 8, settingY - 2,
                                component.getWidth() - 16, setting.getHeight() + 1, false, false);
                        if (!(setting instanceof SelectComponent && ((SelectComponent) setting).isExpanded())
                                && !(setting instanceof MultiSelectComponent && ((MultiSelectComponent) setting).isExpanded())
                                && !(setting instanceof ColorComponent && ((ColorComponent) setting).isExpanded())) {
                            setting.render(context, mouseX, mouseY, delta);
                        }
                        settingY += setting.getHeight() + 3
                                + (setting instanceof ColorComponent color && color.isExpanded() ? color.getPickerHeight() : 0);
                    }
                }
                component.render(context, mouseX, mouseY, delta);
            }
        }
        for (ModuleComponent component : moduleComponents) {
            if (!component.isExpanded()) continue;
            float settingY = component.getY() + component.getHeight() + 6;
            for (xyz.revampes.Revamp.gui.component.Component setting : component.getSettingComponents()) {
                if (!setting.isVisible()) continue;
                if ((setting instanceof SelectComponent && ((SelectComponent) setting).isExpanded())
                        || (setting instanceof MultiSelectComponent && ((MultiSelectComponent) setting).isExpanded())
                        || (setting instanceof ColorComponent && ((ColorComponent) setting).isExpanded())) {
                    setting.updatePosition(component.getX() + 10, settingY);
                    setting.render(context, mouseX, mouseY, delta);
                }
                settingY += setting.getHeight() + 3
                        + (setting instanceof ColorComponent color && color.isExpanded() ? color.getPickerHeight() : 0);
            }
        }
        context.disableScissor();
        RenderUtils.drawRoundedBorder(context, x, y, width, height, 12, border);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= x && mouseX <= x + 118 && mouseY >= y + 84 && mouseY <= y + height) {
            float maxCategoryScroll = maxCategoryScroll();
            if (maxCategoryScroll > 0) {
                categoryScrollOffset = Mth.clamp(categoryScrollOffset - (float) verticalAmount * 18,
                        0, maxCategoryScroll);
                layoutCategories();
            }
            return true;
        }
        if (mouseX >= x + 120 && mouseX <= x + width && mouseY >= y + 44 && mouseY <= y + height) {

            recomputeTotalModuleHeight();

            float scrollSpeed = 15f;
            scrollOffset -= verticalAmount * scrollSpeed;

            float maxScroll = Math.max(0, totalModuleHeight - (height - 106));
            scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll);
            layoutModuleCards();

            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        int searchX = (int) (x + width - 238);
        if (isEditHudButtonHovered(mouseX, mouseY) && button == 0) {
            clearFocusedInput();
            mc.gui.setScreen(new HudEditorScreen());
            return true;
        }
        if (mouseX >= searchX && mouseX <= x + width - 80 && mouseY >= y + 8 && mouseY <= y + 36 && button == 0) {
            searchFocused = true;
            clearFocusedInput();
            return true;
        }
        searchFocused = false;
        if (button == 0 && mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + 44) {
            dragging = true;
            dragX = (float) mouseX - x;
            dragY = (float) mouseY - y;
            clearFocusedInput();
            return true;
        }
        if (mouseX >= x + 130 && mouseX <= x + 178 && mouseY >= y + 53 && mouseY <= y + 77 && button == 0) {
            selectedCategory = null;
            lastSelectedCategory = null;
            for (CategoryComponent category : categoryComponents) category.setSelected(false);
            scrollOffset = 0;
            updateModuleComponents();
            clearFocusedInput();
            return true;
        }
        for (CategoryComponent category : categoryComponents) {
            if (mouseY >= y + 100 && mouseY <= y + height - 8
                    && category.isHovered(mouseX, mouseY) && button == 0) {
                for (CategoryComponent item : categoryComponents) item.setSelected(false);
                category.setSelected(true);
                selectedCategory = category.getCategory();
                lastSelectedCategory = selectedCategory;
                scrollOffset = 0;
                updateModuleComponents();
                clearFocusedInput();
                return true;
            }
        }
        layoutModuleCards();
        for (ModuleComponent module : moduleComponents) {
            if (module.isExpanded()) {
                for (xyz.revampes.Revamp.gui.component.Component setting : module.getSettingComponents()) {
                    if (!setting.isVisible()) continue;
                    float extra = setting instanceof SelectComponent && ((SelectComponent) setting).isExpanded()
                            ? ((SelectComponent) setting).getOptionsLength() * setting.getHeight()
                            : setting instanceof MultiSelectComponent && ((MultiSelectComponent) setting).isExpanded()
                            ? ((MultiSelectComponent) setting).getOptionsLength() * setting.getHeight()
                            : setting instanceof ColorComponent && ((ColorComponent) setting).isExpanded()
                            ? ((ColorComponent) setting).getPickerHeight() : 0;
                    if (mouseX >= setting.getX() && mouseX <= setting.getX() + setting.getWidth()
                            && mouseY >= setting.getY() && mouseY <= setting.getY() + setting.getHeight() + extra) {
                        setting.mouseClicked(mouseX, mouseY, button);
                        recomputeTotalModuleHeight();
                        layoutModuleCards();
                        return true;
                    }
                }
            }
            if (mouseX >= module.getX() && mouseX <= module.getX() + module.getWidth()
                    && mouseY >= module.getY() && mouseY <= module.getY() + module.getHeight()) {
                module.mouseClicked(mouseX, mouseY, button);
                recomputeTotalModuleHeight();
                layoutModuleCards();
                clearFocusedInput();
                return true;
            }
        }
        /* Legacy fallthrough is retained for uncommon input widgets and key binding capture. */
        float scale = 1.0f;
        mouseX *= scale;
        mouseY *= scale;

        if (isEditHudButtonHovered(mouseX, mouseY) && button == 0) {
            clearFocusedInput();
            mc.gui.setScreen(new HudEditorScreen());
            return true;
        }

        boolean selectClicked = false;
        float currentModuleY = y + 25 - scrollOffset;
        float renderBottom = y + height - 5;

        for (ModuleComponent moduleComponent : moduleComponents) {
            if (moduleComponent.isExpanded() && currentModuleY < renderBottom && currentModuleY + moduleComponent.getTotalHeight() > y + 25) {
                float currentSettingY = currentModuleY + moduleComponent.getHeight() + 5;
                for (xyz.revampes.Revamp.gui.component.Component component : moduleComponent.getSettingComponents()) {
                    if (component.isVisible() && component instanceof SelectComponent &&
                            ((SelectComponent) component).isExpanded() &&
                            currentSettingY < renderBottom && currentSettingY + component.getHeight() > y + 25) {

                        float selectX = component.getX();
                        float selectWidth = component.getWidth();
                        float selectY = component.getY();
                        float selectDropdownHeight = ((SelectComponent) component).getOptionsLength() * component.getHeight();
                        float selectBottom = selectY + component.getHeight() + selectDropdownHeight;

                        float clickTop = Math.max(selectY, y + 25);
                        float clickBottom = Math.min(selectBottom, renderBottom);

                        if (mouseX >= selectX && mouseX <= selectX + selectWidth &&
                                mouseY >= clickTop && mouseY <= clickBottom) {
                            component.mouseClicked(mouseX, mouseY, button);
                            if (((SelectComponent) component).isClickConsumed()) {
                                return true;
                            }
                        }
                    }

                    if (component.isVisible() && component instanceof ColorComponent colorComponent &&
                            colorComponent.isExpanded() &&
                            currentSettingY < renderBottom && currentSettingY + component.getHeight() > y + 25) {

                        float pickerX = component.getX();
                        float pickerWidth = component.getWidth();
                        float pickerY = component.getY();
                        float pickerBottom = pickerY + component.getHeight() + colorComponent.getPickerHeight();

                        float clickTop = Math.max(pickerY, y + 25);
                        float clickBottom = Math.min(pickerBottom, renderBottom);

                        if (mouseX >= pickerX && mouseX <= pickerX + pickerWidth &&
                                mouseY >= clickTop && mouseY <= clickBottom) {
                            colorComponent.mouseClicked(mouseX, mouseY, button);
                            if (colorComponent.isClickConsumed()) {
                                return true;
                            }
                        }
                    }

                    if (component.isVisible()) {
                        currentSettingY += component.getHeight() + 2;
                    }
                }
            }
            currentModuleY += moduleComponent.getTotalHeight();
        }

        if (!selectClicked) {
            float moduleY = y + 25 - scrollOffset;
            for (ModuleComponent moduleComponent : moduleComponents) {
                if (moduleComponent.isExpanded() && moduleY < renderBottom && moduleY + moduleComponent.getTotalHeight() > y + 25) {
                    float currentSettingY = moduleY + moduleComponent.getHeight() + 5;
                    for (xyz.revampes.Revamp.gui.component.Component component : moduleComponent.getSettingComponents()) {
                        if (component.isVisible() && component instanceof InputComponent && currentSettingY < renderBottom && currentSettingY + component.getHeight() > y + 25) {
                            float inputX = component.getX() + component.getWidth() - 150;
                            float inputWidth = 140;
                            float inputY = component.getY();
                            float inputHeight = component.getHeight();

                            float clickTop = Math.max(inputY, y + 25);
                            float clickBottom = Math.min(inputY + inputHeight, renderBottom);

                            if (mouseX >= inputX && mouseX <= inputX + inputWidth &&
                                    mouseY >= clickTop && mouseY <= clickBottom) {
                                component.mouseClicked(mouseX, mouseY, button);
                                return true;
                            }
                        }
                        if (component.isVisible()) {
                            currentSettingY += component.getHeight() + 2;
                        }
                    }
                }
                moduleY += moduleComponent.getTotalHeight();
            }
        }

        for (CategoryComponent component : categoryComponents) {
            if (component.isHovered(mouseX, mouseY) && button == 0) {
                for (CategoryComponent cat : categoryComponents) {
                    cat.setSelected(false);
                }
                component.setSelected(true);
                selectedCategory = component.getCategory();
                lastSelectedCategory = selectedCategory;
                scrollOffset = 0;
                updateModuleComponents();
                clearFocusedInput();
                return true;
            }
        }

        currentModuleY = y + 25 - scrollOffset;
        for (ModuleComponent component : moduleComponents) {
            if (currentModuleY < renderBottom && currentModuleY + component.getTotalHeight() > y + 25) {
                float clickTop = Math.max(currentModuleY, y + 25);
                float clickBottom = Math.min(currentModuleY + component.getTotalHeight(), renderBottom);
                if (mouseY >= clickTop && mouseY <= clickBottom) {
                    component.mouseClicked(mouseX, mouseY, button);
                    for (xyz.revampes.Revamp.gui.component.Component settingComponent : moduleComponents) {
                        if (settingComponent instanceof InputComponent) {
                            ((InputComponent) settingComponent).setFocused(false);
                        }
                    }
                    clearFocusedInput();
                    return true;
                }
            }
            currentModuleY += component.getTotalHeight();
        }

        clearFocusedInput();
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        dragging = false;
        float scale = 1.0f;
        mouseX *= scale;
        mouseY *= scale;

        for (ModuleComponent component : moduleComponents) {
            component.mouseReleased(mouseX, mouseY, button);
        }

        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        float scale = 1.0f;
        if (dragging) {
            x = Mth.clamp((float) mouseX - dragX, 0, mc.getWindow().getGuiScaledWidth() - width);
            y = Mth.clamp((float) mouseY - dragY, 0, mc.getWindow().getGuiScaledHeight() - height);
            layoutCategories();

            updateModuleComponents();
            return true;
        }

        mouseX *= scale;
        mouseY *= scale;

        for (ModuleComponent component : moduleComponents) {
            component.mouseDragged(mouseX, mouseY, button, offsetX, offsetY);
        }

        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        int keyCode = input.key();
        int scanCode = input.scancode();
        int modifiers = input.modifiers();
        if (searchFocused) {
            if (keyCode == 256) {
                searchFocused = false;
                return true;
            }
            if (keyCode == 259 && !searchText.isEmpty()) {
                searchText = searchText.substring(0, searchText.length() - 1);
                scrollOffset = 0;
                updateModuleComponents();
                return true;
            }
            if (keyCode == 257 || keyCode == 335) {
                searchFocused = false;
                return true;
            }
            return true;
        }
        if (listeningKeyBind != null) {
            listeningKeyBind.keyPressed(keyCode, scanCode, modifiers);
            listeningKeyBind = null;
            updateModuleComponents();
            return true;
        }

        for (ModuleComponent moduleComponent : moduleComponents) {
            for (xyz.revampes.Revamp.gui.component.Component component : moduleComponent.getSettingComponents()) {
                if (component instanceof InputComponent && ((InputComponent) component).isFocused()) {
                    if (component.keyPressed(keyCode, scanCode, modifiers)) {
                        return true;
                    }
                }
                if (component instanceof KeyBindComponent && ((KeyBindComponent) component).isListening()) {
                    if (component.keyPressed(keyCode, scanCode, modifiers)) {
                        return true;
                    }
                }
            }
        }

        if (keyCode == 256) {
            ModuleManager.ui.disable();
            clearFocusedInput();
            return true;
        }

        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharacterEvent input) {
        char chr = Character.toChars(input.codepoint())[0];
        if (searchFocused && !Character.isISOControl(chr)) {
            searchText += chr;
            scrollOffset = 0;
            updateModuleComponents();
            return true;
        }
        for (ModuleComponent moduleComponent : moduleComponents) {
            for (xyz.revampes.Revamp.gui.component.Component component : moduleComponent.getSettingComponents()) {
                if (component instanceof InputComponent && ((InputComponent) component).isFocused()) {
                    if (((InputComponent) component).charTyped(chr, 0)) {
                        return true;
                    }
                }
            }
        }

        return super.charTyped(input);
    }

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {
        if (LiquidGlassStyle.isEnabled()) {
            return;
        }
        super.extractBlurredBackground(graphics);
    }

    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor graphics) {
        if (LiquidGlassStyle.isEnabled()) {
            return;
        }
        super.extractMenuBackground(graphics);
    }

    @Override
    public void extractTransparentBackground(GuiGraphicsExtractor graphics) {
        if (LiquidGlassStyle.isEnabled()) {
            return;
        }
        super.extractTransparentBackground(graphics);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public List<ModuleComponent> getModuleComponents() {
        return moduleComponents;
    }

    private float editHudButtonX() {
        return x + width - EDIT_HUD_WIDTH - 5;
    }

    private float editHudButtonY() {
        return y + 4;
    }

    private boolean isEditHudButtonHovered(double mouseX, double mouseY) {
        return mouseX >= editHudButtonX() && mouseX <= editHudButtonX() + EDIT_HUD_WIDTH
                && mouseY >= editHudButtonY() && mouseY <= editHudButtonY() + EDIT_HUD_HEIGHT;
    }

    private void renderEditHudButton(GuiGraphicsExtractor context, int mouseX, int mouseY, boolean isLight) {
        float buttonX = editHudButtonX();
        float buttonY = editHudButtonY();
        boolean hovered = isEditHudButtonHovered(mouseX, mouseY);

        if (LiquidGlassStyle.isEnabled()) {
            LiquidGlassStyle.drawControl(context, buttonX, buttonY, EDIT_HUD_WIDTH, EDIT_HUD_HEIGHT, hovered, hovered);
        } else {
            int background = isLight
                    ? (hovered ? new Color(120, 120, 220).getRGB() : new Color(140, 140, 230).getRGB())
                    : (hovered ? new Color(95, 95, 170).getRGB() : new Color(70, 70, 130).getRGB());
            context.fill((int) buttonX, (int) buttonY, (int) (buttonX + EDIT_HUD_WIDTH),
                    (int) (buttonY + EDIT_HUD_HEIGHT), background);
        }

        String label = "Edit HUD";
        context.text(this.font, label, (int) (buttonX + (EDIT_HUD_WIDTH - this.font.width(label)) / 2.0f),
                (int) (buttonY + (EDIT_HUD_HEIGHT - 8) / 2.0f), Color.WHITE.getRGB());
    }
}
