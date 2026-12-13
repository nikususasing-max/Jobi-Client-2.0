package com.jobi.client.modules;

import com.jobi.client.gui.Notifier;
import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Corner popups for low health, low hunger and a nearly broken tool. */
public class Warnings extends Module {
    private final BoolSetting health = bool("Low health", true);
    private final BoolSetting hunger = bool("Low hunger", true);
    private final BoolSetting durability = bool("Tool almost broken", true);

    private int cooldown = 0;

    public Warnings() {
        super("Warnings", "Pops up a warning when health, hunger or tool durability gets low.");
    }

    @Override
    public void onTick(Minecraft mc) {
        if (cooldown-- > 0 || mc.player.isDeadOrDying()) return;
        cooldown = 100;

        if (health.get() && mc.player.getHealth() <= 6.0f) {
            Notifier.push("Low health: " + Math.round(mc.player.getHealth() / 2.0f) + " hearts", 0xFFFF5555);
        }
        if (hunger.get() && mc.player.getFoodData().getFoodLevel() <= 6) {
            Notifier.push("Low hunger", 0xFFFFAA33);
        }
        if (durability.get()) {
            ItemStack held = mc.player.getMainHandItem();
            if (held.isDamageableItem() && held.getMaxDamage() > 0) {
                int left = held.getMaxDamage() - held.getDamageValue();
                if (left * 10 <= held.getMaxDamage()) {
                    Notifier.push("Tool almost broken: " + left + " uses left", 0xFFFFAA33);
                }
            }
        }
    }
}
