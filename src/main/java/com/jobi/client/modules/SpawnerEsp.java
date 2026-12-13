package com.jobi.client.modules;

import com.jobi.client.module.EspModule;
import com.jobi.client.render.EspBox;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Highlights mob spawners, trial spawners and vaults through walls. */
public class SpawnerEsp extends EspModule {
    public SpawnerEsp() {
        super("Spawner ESP", "Highlights spawners, trial spawners and vaults.");
    }

    @Override
    protected void scan(BlockEntity be, List<EspBox> out) {
        BlockState s = be.getBlockState();
        AABB box = new AABB(be.getBlockPos()).inflate(0.002);
        if (s.is(Blocks.SPAWNER)) out.add(new EspBox(box, 0xFFB040FF));
        else if (s.is(Blocks.TRIAL_SPAWNER)) out.add(new EspBox(box, 0xFFFFA030));
        else if (s.is(Blocks.VAULT)) out.add(new EspBox(box, 0xFF30FFD0));
    }
}
