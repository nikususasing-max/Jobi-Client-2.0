package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Keeps a Totem of Undying in your off hand. */
public class AutoTotem extends Module {
    private int cooldown = 0;

    public AutoTotem() {
        super("Auto Totem", "Moves a Totem of Undying into your off hand when it is empty.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (cooldown-- > 0 || mc.gameMode == null) return;
        if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
        if (!mc.player.getOffhandItem().isEmpty()) return;

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (!stack.is(Items.TOTEM_OF_UNDYING)) continue;
            int slot = i < 9 ? i + 36 : i; // inventory index -> container slot
            int id = mc.player.inventoryMenu.containerId;
            mc.gameMode.handleInventoryMouseClick(id, slot, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(id, 45, 0, ClickType.PICKUP, mc.player);
            cooldown = 10;
            return;
        }
    }
}
