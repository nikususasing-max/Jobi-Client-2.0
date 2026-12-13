package com.jobi.client.mixin;

import com.jobi.client.module.ModuleManager;
import com.jobi.client.modules.Xray;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockMixin {
    /** Xray: only blocks it wants to show get any faces. require = 0 so a changed signature just disables Xray. */
    @Inject(method = "shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void jobi$xray(BlockState state, BlockState adjacent, Direction face,
                                  CallbackInfoReturnable<Boolean> cir) {
        Xray x = ModuleManager.get(Xray.class);
        if (x != null && x.isEnabled()) cir.setReturnValue(x.visible(state));
    }
}
