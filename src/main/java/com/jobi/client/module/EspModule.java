package com.jobi.client.module;

import com.jobi.client.render.BlockScan;
import com.jobi.client.render.EspBox;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Base for modules that draw boxes. By default it scans loaded block entities every
 * {@link #interval()} ticks; override {@link #collect} to scan something else.
 * Every ESP module gets a Tracers setting that draws a line from your crosshair to each box.
 */
public abstract class EspModule extends Module {
    private final BoolSetting tracers = bool("Tracers", false);
    private List<EspBox> boxes = List.of();
    private int cooldown = 0;

    protected EspModule(String name, String description) {
        super(name, description);
    }

    /** Ticks between rescans. */
    protected int interval() {
        return 10;
    }

    @Override
    public final void onTick(Minecraft mc) {
        if (cooldown-- > 0) return;
        cooldown = interval();
        List<EspBox> out = new ArrayList<>();
        collect(mc, out);
        if (tracers.get()) {
            for (int i = 0; i < out.size(); i++) out.set(i, out.get(i).withTracer());
        }
        boxes = out;
    }

    protected void collect(Minecraft mc, List<EspBox> out) {
        BlockScan.forEach(mc, be -> scan(be, out));
    }

    protected void scan(BlockEntity blockEntity, List<EspBox> out) {}

    @Override
    public void onDisable() {
        boxes = List.of();
        cooldown = 0;
    }

    public List<EspBox> boxes() {
        return boxes;
    }
}
