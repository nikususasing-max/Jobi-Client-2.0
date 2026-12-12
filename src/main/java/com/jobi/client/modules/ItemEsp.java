package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public class ItemEsp extends EspModule {
    private final BoolSetting valuablesOnly = bool("Valuables only", false);

    public ItemEsp() {
        super("Item ESP", "Highlights dropped items through walls.");
    }

    @Override
    protected int interval() {
        return 2;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof ItemEntity item)) continue;
            boolean valuable = isValuable(item.getItem());
            if (valuablesOnly.get() && !valuable) continue;
            out.add(new EspBox(item.getBoundingBox().inflate(0.1), valuable ? 0xFFFFD700 : 0xFFFFFFFF));
        }
    }

    private static boolean isValuable(ItemStack s) {
        return s.is(Items.DIAMOND)
                || s.is(Items.EMERALD)
                || s.is(Items.NETHERITE_INGOT)
                || s.is(Items.NETHERITE_SCRAP)
                || s.is(Items.ANCIENT_DEBRIS)
                || s.is(Items.ENCHANTED_GOLDEN_APPLE)
                || s.is(Items.TOTEM_OF_UNDYING)
                || s.is(Items.ELYTRA)
                || s.is(Items.NETHER_STAR)
                || (s.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock);
    }
}
