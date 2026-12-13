package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.item.Items;

/** Entities that tend to give away bases, farms and danger. */
public class EntityEsp extends EspModule {
    private final BoolSetting minecarts = bool("Minecarts (chest, hopper, TNT, furnace)", true);
    private final BoolSetting frames = bool("Item frames", true);
    private final BoolSetting stands = bool("Armor stands", true);
    private final BoolSetting villagers = bool("Villagers", false);
    private final BoolSetting hostile = bool("Hostile mobs", false);
    private final BoolSetting passive = bool("Passive animals", false);
    private final BoolSetting boats = bool("Boats", false);
    private final BoolSetting tnt = bool("Primed TNT / falling blocks", true);
    private final BoolSetting crystals = bool("End crystals", true);
    private final BoolSetting xp = bool("XP orbs", false);
    private final BoolSetting llamas = bool("Llamas / wandering traders", false);
    private final BoolSetting skeletons = bool("Skeletons", false);
    private final BoolSetting tridents = bool("Drowned holding tridents", false);
    private final BoolSetting skeletons = bool("Skeletons / strays", false);
    private final BoolSetting traders = bool("Wandering traders", false);
    private final BoolSetting tridentDrowned = bool("Drowned with tridents", true);
    private final BoolSetting projectiles = bool("Arrows / pearls", false);

    public EntityEsp() {
        super("Entity ESP", "Minecarts, frames, stands, villagers, mobs, boats, TNT, crystals and more.");
    }

    @Override
    protected int interval() {
        return 2;
    }

    private static boolean isBoat(EntityType<?> t) {
        String path = BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath();
        return path.endsWith("boat") || path.endsWith("raft");
    }

    private int colorOf(EntityType<?> t) {
        if (minecarts.get() && (t == EntityType.MINECART || t == EntityType.CHEST_MINECART
                || t == EntityType.HOPPER_MINECART || t == EntityType.TNT_MINECART
                || t == EntityType.FURNACE_MINECART || t == EntityType.SPAWNER_MINECART)) return 0xFFD0A060;
        if (frames.get() && (t == EntityType.ITEM_FRAME || t == EntityType.GLOW_ITEM_FRAME)) return 0xFFFFA040;
        if (stands.get() && t == EntityType.ARMOR_STAND) return 0xFFC0C0C0;
        if (villagers.get() && t == EntityType.VILLAGER) return 0xFF60D060;
        if (tnt.get() && (t == EntityType.TNT || t == EntityType.FALLING_BLOCK)) return 0xFFFF2020;
        if (crystals.get() && t == EntityType.END_CRYSTAL) return 0xFFFF60FF;
        if (xp.get() && t == EntityType.EXPERIENCE_ORB) return 0xFF80FF40;
        if (projectiles.get() && (t == EntityType.ARROW || t == EntityType.ENDER_PEARL)) return 0xFFFFFF60;
        if (llamas.get() && (t == EntityType.LLAMA || t == EntityType.TRADER_LLAMA
                || t == EntityType.WANDERING_TRADER)) return 0xFFE0C080;
        if (skeletons.get() && (t == EntityType.SKELETON || t == EntityType.STRAY
                || t == EntityType.WITHER_SKELETON || t == EntityType.BOGGED)) return 0xFFDDDDDD;
        if (boats.get() && isBoat(t)) return 0xFFA07040;
        if (hostile.get() && t.getCategory() == MobCategory.MONSTER) return 0xFFFF5050;
        if (passive.get() && t.getCategory() == MobCategory.CREATURE) return 0xFF70D0FF;
        return 0;
    }

    @Override
    protected void collect(Minecraft mc, List<EspBox> out) {
        for (Entity e : mc.level.entitiesForRendering()) {
            int color = colorOf(e.getType());
            if (color == 0) {
                if (skeletons.get() && (e.getType() == EntityType.SKELETON || e.getType() == EntityType.STRAY)) color = 0xFFD0D0D0;
                else if (traders.get() && e.getType() == EntityType.WANDERING_TRADER) color = 0xFF40A0FF;
                else if (tridentDrowned.get() && e instanceof Drowned d && d.getMainHandItem().is(Items.TRIDENT)) color = 0xFF30E0D0;
            }
            if (color == 0 && tridents.get() && e instanceof net.minecraft.world.entity.LivingEntity le
                    && e.getType() == EntityType.DROWNED
                    && le.getMainHandItem().is(net.minecraft.world.item.Items.TRIDENT)) color = 0xFF40E0D0;
            if (color != 0) out.add(new EspBox(e.getBoundingBox().inflate(0.05), color));
        }
    }
}
