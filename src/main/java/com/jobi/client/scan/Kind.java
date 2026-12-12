package com.jobi.client.scan;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

/** Block entity categories used by the chunk and base finders. */
public enum Kind {
    CHEST("Chests"),
    ENDER("Ender chests"),
    SHULKER("Shulker boxes"),
    BARREL("Barrels"),
    BED("Beds"),
    HOPPER("Hoppers"),
    DISPENSER("Dispensers / droppers"),
    FURNACE("Furnaces"),
    SPAWNER("Spawners"),
    UTILITY("Beacons / enchanting / brewing"),
    SIGN("Signs / banners");

    public final String label;

    Kind(String label) {
        this.label = label;
    }

    /** Kinds that players place for storage and farms. Spawners, utility blocks and signs are excluded. */
    public boolean isBaseKind() {
        return this != SPAWNER && this != UTILITY && this != SIGN;
    }

    public static Kind of(BlockEntity be) {
        if (be instanceof ChestBlockEntity) return CHEST; // includes trapped chests
        if (be instanceof EnderChestBlockEntity) return ENDER;
        if (be instanceof ShulkerBoxBlockEntity) return SHULKER;
        if (be instanceof BarrelBlockEntity) return BARREL;
        if (be instanceof BedBlockEntity) return BED;
        if (be instanceof HopperBlockEntity) return HOPPER;
        if (be instanceof DispenserBlockEntity) return DISPENSER; // includes droppers
        if (be instanceof AbstractFurnaceBlockEntity) return FURNACE;
        if (be instanceof SpawnerBlockEntity) return SPAWNER;
        if (be instanceof BeaconBlockEntity
                || be instanceof EnchantingTableBlockEntity
                || be instanceof BrewingStandBlockEntity) return UTILITY;
        if (be instanceof SignBlockEntity || be instanceof BannerBlockEntity) return SIGN;
        return null;
    }
}
