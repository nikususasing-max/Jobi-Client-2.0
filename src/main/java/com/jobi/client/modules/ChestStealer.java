package com.jobi.client.modules;

import com.jobi.client.module.IntSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;

/** Open a chest, barrel or shulker box and every item is moved into your inventory. */
public class ChestStealer extends Module {
    private final IntSetting delay = integer("Delay (ticks)", 1, 0, 10, 1);
    private int cooldown;

    public ChestStealer() {
        super("Chest Stealer", "Automatically takes everything out of an opened chest, barrel or shulker.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (!(mc.screen instanceof ContainerScreen) && !(mc.screen instanceof ShulkerBoxScreen)) return;
        if (mc.gameMode == null || cooldown-- > 0) return;
        AbstractContainerMenu menu = mc.player.containerMenu;
        int n = menu.slots.size() - 36; // the last 36 slots are your own inventory
        for (int i = 0; i < n; i++) {
            if (!menu.getSlot(i).hasItem()) continue;
            mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, ClickType.QUICK_MOVE, mc.player);
            cooldown = delay.get();
            return;
        }
    }
}
