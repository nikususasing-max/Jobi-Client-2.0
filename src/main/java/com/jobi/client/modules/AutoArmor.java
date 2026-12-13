package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/** Puts armor from your inventory onto any empty armor slot (shift-click). */
public class AutoArmor extends Module {
    private int cooldown = 0;

    public AutoArmor() {
        super("Auto Armor", "Equips armor from your inventory into empty armor slots.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (cooldown-- > 0 || mc.gameMode == null || mc.screen != null) return;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;
            Equippable eq = stack.get(DataComponents.EQUIPPABLE);
            if (eq == null) continue;
            EquipmentSlot slot = eq.slot();
            if (slot != EquipmentSlot.HEAD && slot != EquipmentSlot.CHEST
                    && slot != EquipmentSlot.LEGS && slot != EquipmentSlot.FEET) continue;
            if (!mc.player.getItemBySlot(slot).isEmpty()) continue;
            int container = i < 9 ? i + 36 : i;
            mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, container, 0,
                    ClickType.QUICK_MOVE, mc.player);
            cooldown = 6;
            return;
        }
    }
}
