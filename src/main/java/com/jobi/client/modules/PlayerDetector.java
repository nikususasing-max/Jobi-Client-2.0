package com.jobi.client.modules;

import com.jobi.client.module.BoolSetting;
import com.jobi.client.module.Module;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Chat alerts when another player comes into view, and when someone with a staff-looking rank
 * (Admin, Mod, Owner, Helper, Staff, Support, Dev...) is on the tab list or nearby.
 * Staff detection reads rank prefixes, so it only works on servers that show ranks.
 */
public class PlayerDetector extends Module {
    private static final Set<String> STAFF = Set.of("admin", "administrator", "mod", "moderator", "owner",
            "helper", "staff", "support", "manager", "dev", "developer", "jrmod", "srmod", "headadmin", "gm");

    private final BoolSetting players = bool("Alert when any player is in view", true);
    private final BoolSetting staffNear = bool("Alert when staff is nearby", true);
    private final BoolSetting staffTab = bool("Alert when staff joins the tab list", true);

    private final Set<String> inView = new HashSet<>();
    private final Set<String> tabStaff = new HashSet<>();
    private List<String> lines = List.of();
    private int cooldown = 0;
    private boolean primed = false;

    public PlayerDetector() {
        super("Player Detector", "Warns you about players and staff (rank prefixes) near you or online.");
    }

    private static boolean looksStaff(String text) {
        for (String token : text.toLowerCase().split("[^a-z]+")) {
            if (STAFF.contains(token)) return true;
        }
        return false;
    }

    private static void say(Minecraft mc, String msg, ChatFormatting color) {
        mc.player.displayClientMessage(Component.literal("[Jobi] " + msg).withStyle(color), false);
    }

    @Override
    public void onTick(Minecraft mc) {
        if (cooldown-- > 0) return;
        cooldown = 10;

        Set<String> nowView = new HashSet<>();
        List<String> next = new ArrayList<>();
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isSpectator()) continue;
            String name = p.getName().getString();
            boolean staff = looksStaff(p.getDisplayName().getString());
            nowView.add(name);
            long dist = Math.round(mc.player.distanceTo(p));
            if (staff) next.add("STAFF " + name + " " + dist + "m");
            if (primed && !inView.contains(name)) {
                String where = " at " + p.getBlockX() + ", " + p.getBlockY() + ", " + p.getBlockZ()
                        + " (" + dist + "m)";
                if (staff && staffNear.get()) say(mc, "STAFF nearby: " + name + where, ChatFormatting.RED);
                else if (players.get()) say(mc, "Player in view: " + name + where, ChatFormatting.YELLOW);
            }
        }
        inView.clear();
        inView.addAll(nowView);

        Set<String> nowTab = new HashSet<>();
        if (mc.getConnection() != null) {
            for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
                String text = "";
                if (info.getTeam() != null) text += info.getTeam().getPlayerPrefix().getString();
                if (info.getTabListDisplayName() != null) text += " " + info.getTabListDisplayName().getString();
                text = text.trim();
                if (!text.isEmpty() && looksStaff(text)) nowTab.add(text);
            }
        }
        for (String t : nowTab) {
            next.add("Online: " + t);
            if (primed && staffTab.get() && !tabStaff.contains(t)) say(mc, "Staff online: " + t, ChatFormatting.RED);
        }
        tabStaff.clear();
        tabStaff.addAll(nowTab);
        primed = true;
        lines = next.size() > 6 ? next.subList(0, 6) : next;
    }

    @Override
    public void onDisable() {
        inView.clear();
        tabStaff.clear();
        lines = List.of();
        primed = false;
    }

    @Override
    public List<String> hudLines() {
        return lines;
    }
}
