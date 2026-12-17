package xyz.revampes.Revamp.modules.impl.client;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.resources.Identifier;
import xyz.revampes.Revamp.Revampes;
import xyz.revampes.Revamp.events.impl.SettingUpdateEvent;
import xyz.revampes.Revamp.modules.Module;
import xyz.revampes.Revamp.settings.impl.InputSetting;
import xyz.revampes.Revamp.settings.impl.SelectSetting;
import xyz.revampes.Revamp.utility.Utils;

import java.io.File;

public class Cape extends Module {
    public SelectSetting cape;
    public InputSetting customCape;

    private String[] capes = new String[]{"Revampes 1", "Revampes 2"};
    private Identifier currentCape = null;

    public Cape() {
        super("Cape", "披风", category.Client);

        this.registerSetting(cape = new SelectSetting("Cape", "披风", 0, capes, capes));
        this.registerSetting(customCape = new InputSetting("File name", "文件名", 16, ""));
    }

    @Override
    public String getDesc() {
        if (UI.lang.getValue() == 1) {
            return "● 文件名: 如果无法加载，尝试小写字母\n\n可能需要重新打开模块以应用";
        }
        return "● File name: if failed on load, try lowercase\n\nMight needs re-toggle to apply";
    }

    @Override
    public void onEnable() {
        loadCapes();
        applyCape();
    }

    @Override
    public void onDisable() {
        if (!Utils.nullCheck()) {
            return;
        }

        if (currentCape != null) {
            mc.getTextureManager().release(currentCape);
        }

        currentCape = null;
    }

    @EventHandler
    public void onSettingUpdate(SettingUpdateEvent event) {
        applyCape();
    }

    private void loadCapes() {
        File capeFolder = new File(mc.gameDirectory, "config/Revampes/cape");
    }

    public void applyCape() {
        if (!Utils.nullCheck()) {
            return;
        }

        if (customCape.getValue() == null || customCape.getValue().isEmpty()) {
            if (cape.getValue() == 0) {
                currentCape = Identifier.fromNamespaceAndPath("revampes", "capes/revampes_1.png");
            } else if (cape.getValue() == 1) {
                currentCape = Identifier.fromNamespaceAndPath("revampes", "capes/revampes_2.png");
            }
        } else {
            try {
                File capeFile = new File(mc.gameDirectory, "config/Revampes/cape/" + customCape.getValue());
                if (capeFile.exists() && capeFile.isFile()) {
                    currentCape = Identifier.fromNamespaceAndPath("revampes", "capes/" + customCape.getValue());
                    Revampes.registerCapeTexture(currentCape, capeFile);
                } else {
                    try {
                        File capeFile2 = new File(mc.gameDirectory, "config/Revampes/cape/" + customCape.getValue() + ".png");
                        if (capeFile2.exists() && capeFile2.isFile()) {
                            currentCape = Identifier.fromNamespaceAndPath("revampes", "capes/" + customCape.getValue());
                            Revampes.registerCapeTexture(currentCape, capeFile2);
                        }
                    } catch (Exception e) {
                        Utils.addChatMessage("§cCannot find cape file: " + customCape.getValue() + ".png");
                        loadCapes();
                        currentCape = Identifier.fromNamespaceAndPath("revampes", "capes/revampes_1.png");
                    }
                }
            } catch (Exception e) {
                Utils.addChatMessage("§cAn error on apply cape: " + e.getMessage());
                currentCape = Identifier.fromNamespaceAndPath("revampes", "capes/revampes_1.png");
            }
        }
    }


    public void onCapeSelectionChanged() {
        applyCape();
    }

    public Identifier getCurrentCape() {
        return currentCape;
    }
}