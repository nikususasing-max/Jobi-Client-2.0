package com.jobi.client.modules;

import com.jobi.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Eats the food in your hand or off hand when you get hungry. Hold the food you want to use. */
public class AutoEat extends Module {
    private boolean eating = false;

    public AutoEat() {
        super("Auto Eat", "Eats the food in your hand or off hand when hunger is low.");
    }

    private static boolean isFood(ItemStack s) {
        return !s.isEmpty() && s.get(DataComponents.FOOD) != null;
    }

    @Override
    public void onTick(Minecraft mc) {
        boolean hungry = mc.player.getFoodData().getFoodLevel() <= 14;
        boolean food = isFood(mc.player.getMainHandItem()) || isFood(mc.player.getOffhandItem());
        if (hungry && food && mc.screen == null) {
            mc.options.keyUse.setDown(true);
            eating = true;
        } else if (eating) {
            mc.options.keyUse.setDown(false);
            eating = false;
        }
    }

    @Override
    public void onDisable() {
        if (eating) Minecraft.getInstance().options.keyUse.setDown(false);
        eating = false;
    }
}
