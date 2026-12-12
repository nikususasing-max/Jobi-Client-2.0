package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.Module;

/** Settings holder for the on-screen overlay. Drawing happens in HudRenderer. */
public class HudModule extends Module {
    public final BoolSetting watermark = bool("Watermark", true);
    public final BoolSetting fps = bool("FPS", true);
    public final BoolSetting coords = bool("Coordinates", true);
    public final BoolSetting finds = bool("Finder and player results", true);
    public final BoolSetting moduleList = bool("Active modules", true);

    public HudModule() {
        super("HUD", "On-screen info: FPS, coordinates, finder results and active modules.");
    }
}
