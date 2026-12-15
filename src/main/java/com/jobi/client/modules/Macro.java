package com.jobi.client.modules;

import com.jobi.client.module.Module;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A one-shot action. Bind a key to it (right-click it in the menu, tap Keybind) and each press runs it once.
 * Clicking it in the menu runs it once too.
 */
public abstract class Macro extends Module {
    protected Macro(String name, String description) {
        super(name, description);
    }

    protected abstract void run(Minecraft mc);

    @Override
    public void onTick(Minecraft mc) {
        setEnabled(false); // first, so a failing macro can never run twice
        run(mc);
    }

    /** Switches to the first hotbar slot holding something that matches. */
    public static final class Swap extends Macro {
        private final Predicate<ItemStack> match;

        public Swap(String name, String description, Predicate<ItemStack> match) {
            super(name, description);
            this.match = match;
        }

        @Override
        protected void run(Minecraft mc) {
            int slot = HotbarUtil.find(mc, match);
            if (slot >= 0) HotbarUtil.select(mc, slot);
        }
    }

    /** Uses an item once (throw a pearl, fire a rocket...) and goes back to the slot you were on. */
    public static final class UseItem extends Macro {
        private final Item item;

        public UseItem(String name, String description, Item item) {
            super(name, description);
            this.item = item;
        }

        @Override
        protected void run(Minecraft mc) {
            if (mc.gameMode == null) return;
            int slot = HotbarUtil.find(mc, s -> s.is(item));
            if (slot < 0) return;
            int back = HotbarUtil.selected(mc);
            HotbarUtil.select(mc, slot);
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            mc.player.swing(InteractionHand.MAIN_HAND);
            HotbarUtil.select(mc, back);
        }
    }

    public static final class LogOut extends Macro {
        public LogOut() {
            super("Log Out", "Disconnects from the server right away.");
        }

        @Override
        protected void run(Minecraft mc) {
            mc.player.connection.getConnection().disconnect(Component.literal("Jobi macro: logged out"));
        }
    }

    /** Sends a chat message, or a command if the text starts with a slash. */
    public static final class Chat extends Macro {
        private final String text;

        public Chat(String name, String text) {
            super("Chat: " + name, "Sends: " + text);
            this.text = text;
        }

        @Override
        protected void run(Minecraft mc) {
            if (text.startsWith("/")) mc.player.connection.sendCommand(text.substring(1));
            else mc.player.connection.sendChat(text);
        }
    }

    public static Macro[] presets() {
        return new Macro[] {
            new Swap("Swap: Sword", "Switch to a sword in your hotbar.", s -> s.is(ItemTags.SWORDS)),
            new Swap("Swap: Axe", "Switch to an axe in your hotbar.", s -> s.is(ItemTags.AXES)),
            new Swap("Swap: Crystals", "Switch to end crystals.", s -> s.is(Items.END_CRYSTAL)),
            new Swap("Swap: Obsidian", "Switch to obsidian.", s -> s.is(Items.OBSIDIAN)),
            new Swap("Swap: Gapple", "Switch to a golden apple.",
                    s -> s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE)),
            new Swap("Swap: Totem", "Switch to a totem.", s -> s.is(Items.TOTEM_OF_UNDYING)),
            new UseItem("Throw Pearl", "Throws an ender pearl, then returns to your slot.", Items.ENDER_PEARL),
            new UseItem("Fire Rocket", "Uses a firework rocket (elytra boost).", Items.FIREWORK_ROCKET),
            new UseItem("Throw XP Bottle", "Throws an experience bottle.", Items.EXPERIENCE_BOTTLE),
            new LogOut()
        };
    }
}
