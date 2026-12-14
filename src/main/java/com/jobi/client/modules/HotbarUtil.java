package com.jobi.client.modules;

import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Small helpers shared by the PvP modules: hotbar switching and block clicking. */
public final class HotbarUtil {
    private HotbarUtil() {}

    public static int find(Minecraft mc, Predicate<ItemStack> test) {
        for (int i = 0; i < 9; i++) {
            if (test.test(mc.player.getInventory().getItem(i))) return i;
        }
        return -1;
    }

    public static int selected(Minecraft mc) {
        return mc.player.getInventory().getSelectedSlot();
    }

    public static void select(Minecraft mc, int slot) {
        if (slot >= 0 && slot < 9 && slot != selected(mc)) mc.player.getInventory().setSelectedSlot(slot);
    }

    /** Right-clicks the given face of a block (places the held block/item against it, or uses the block). */
    public static void click(Minecraft mc, BlockPos pos, Direction face) {
        Vec3 hit = Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, pos, false));
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    /** Finds a solid neighbour of an empty spot so something can be placed there; returns the face to click or null. */
    public static Direction supportFace(Minecraft mc, BlockPos spot) {
        for (Direction d : Direction.values()) {
            BlockPos n = spot.relative(d);
            if (!mc.level.getBlockState(n).isAir() && mc.level.getBlockState(n).getFluidState().isEmpty()) {
                return d.getOpposite(); // face of the neighbour that points at the spot
            }
        }
        return null;
    }
}
