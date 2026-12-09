package xyz.revampes.Revamp.settings.impl;

import xyz.revampes.Revamp.modules.impl.client.UI;
import xyz.revampes.Revamp.settings.Setting;

/** A one-shot action, distinct from a persistent on/off ButtonSetting. */
public class ActionButtonSetting extends Setting {
    private final String cnName;
    private final Runnable action;

    public ActionButtonSetting(String name, Runnable action) {
        this(name, null, action);
    }

    public ActionButtonSetting(String name, String cnName, Runnable action) {
        super(name);
        this.cnName = cnName;
        this.action = action;
    }

    public String getTransName() {
        return cnName != null && !cnName.isEmpty() && UI.lang.getValue() == 1 ? cnName : getName();
    }

    public void run() {
        if (action != null) action.run();
    }
}
