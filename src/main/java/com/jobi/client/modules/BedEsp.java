package com.jobi.client.modules;

import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;

public class BedEsp extends EspModule {
    public BedEsp() {
        super("Bed ESP", "Highlights beds through walls.");
    }

    @Override
    protected void scan(BlockEntity be, List<EspBox> out) {
        if (!(be instanceof BedBlockEntity)) return;
        BlockState state = be.getBlockState();
        if (!state.hasProperty(BedBlock.PART)) return;
        if (state.getValue(BedBlock.PART) != BedPart.HEAD) return; // the head half draws the whole bed

        BlockPos head = be.getBlockPos();
        BlockPos foot = head.relative(state.getValue(BedBlock.FACING).getOpposite());
        AABB box = new AABB(head).minmax(new AABB(foot)).inflate(0.002);
        out.add(new EspBox(box, 0xFFFF3030));
    }
}
