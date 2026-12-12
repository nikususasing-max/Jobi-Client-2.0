package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;

public class StorageEsp extends EspModule {
    private final BoolSetting chests = bool("Chests", true);
    private final BoolSetting trapped = bool("Trapped chests", true);
    private final BoolSetting ender = bool("Ender chests", true);
    private final BoolSetting barrels = bool("Barrels", true);
    private final BoolSetting shulkers = bool("Shulker boxes", true);
    private final BoolSetting hoppers = bool("Hoppers", false);
    private final BoolSetting furnaces = bool("Furnaces", false);
    private final BoolSetting dispensers = bool("Dispensers / droppers", false);
    private final BoolSetting spawners = bool("Spawners", false);
    private final BoolSetting signs = bool("Signs / banners", false);

    public StorageEsp() {
        super("Storage ESP", "Highlights containers through walls.");
    }

    @Override
    protected void scan(BlockEntity be, List<EspBox> out) {
        // TrappedChest extends Chest, so it must be checked first
        if (be instanceof TrappedChestBlockEntity) {
            if (trapped.get()) addChest(be, 0xFFFF4040, out);
        } else if (be instanceof ChestBlockEntity) {
            if (chests.get()) addChest(be, 0xFFFFA500, out);
        } else if (be instanceof EnderChestBlockEntity) {
            if (ender.get()) addSingle(be, 0xFFB030FF, out);
        } else if (be instanceof BarrelBlockEntity) {
            if (barrels.get()) addSingle(be, 0xFFC08040, out);
        } else if (be instanceof ShulkerBoxBlockEntity) {
            if (shulkers.get()) addSingle(be, 0xFFFF70D0, out);
        } else if (be instanceof HopperBlockEntity) {
            if (hoppers.get()) addSingle(be, 0xFF9090A0, out);
        } else if (be instanceof AbstractFurnaceBlockEntity) {
            if (furnaces.get()) addSingle(be, 0xFFE0E0E0, out);
        } else if (be instanceof DispenserBlockEntity) {
            if (dispensers.get()) addSingle(be, 0xFFA0A0FF, out);
        } else if (be instanceof SpawnerBlockEntity) {
            if (spawners.get()) addSingle(be, 0xFF30E0E0, out);
        } else if (be instanceof SignBlockEntity || be instanceof BannerBlockEntity) {
            if (signs.get()) addSingle(be, 0xFFE0C080, out);
        }
    }

    private void addSingle(BlockEntity be, int color, List<EspBox> out) {
        out.add(new EspBox(new AABB(be.getBlockPos()).inflate(0.002), color));
    }

    private void addChest(BlockEntity be, int color, List<EspBox> out) {
        BlockState state = be.getBlockState();
        BlockPos pos = be.getBlockPos();
        AABB box = new AABB(pos);
        if (state.hasProperty(ChestBlock.TYPE)) {
            ChestType type = state.getValue(ChestBlock.TYPE);
            if (type == ChestType.RIGHT) return; // the LEFT half draws the whole double chest
            if (type == ChestType.LEFT) {
                BlockPos other = pos.relative(ChestBlock.getConnectedDirection(state));
                box = box.minmax(new AABB(other));
            }
        }
        out.add(new EspBox(box.inflate(0.002), color));
    }
}
