package penta.plugins.devtoolplugin.abilities;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.*;
import penta.plugins.devtoolplugin.DevToolPlugin;

import java.util.*;

public class PhaseShift {

    private static final Set<UUID> activePhasers = new HashSet<>();
    private static final Map<UUID, Double> startYMap = new HashMap<>();

    public static void activate(Player player) {
        UUID uuid = player.getUniqueId();
        if (activePhasers.contains(uuid)) return;

        activePhasers.add(uuid);
        startYMap.put(uuid, player.getLocation().getY());

        // Apply visual effects
        player.setGlowing(true);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 9999, 1, false, false, false));
        player.sendMessage(ChatColor.DARK_PURPLE + "☁ You phase into the shadows...");

        // Disable collisions via scoreboard team
        addToNoCollisionTeam(player);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || !player.isSneaking()) {
                    deactivate(player);
                    cancel();
                    return;
                }

                Location current = player.getLocation();
                double currentY = current.getY();
                double startY = startYMap.getOrDefault(uuid, currentY);

                // Prevent falling through floor
                if (currentY < startY - 0.05) {
                    Location corrected = current.clone().add(0, 0.5, 0);
                    corrected.setPitch(player.getLocation().getPitch());
                    corrected.setYaw(player.getLocation().getYaw());
                    player.teleport(corrected);
                }

                // Visual trail
                player.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, current, 2, 0.2, 0.1, 0.2, 0.01);
            }
        }.runTaskTimer(DevToolPlugin.getInstance(), 0, 2);
    }

    public static void deactivate(Player player) {
        UUID uuid = player.getUniqueId();
        if (!activePhasers.contains(uuid)) return;

        activePhasers.remove(uuid);
        startYMap.remove(uuid);

        player.setGlowing(false);
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
        player.sendMessage(ChatColor.GRAY + "☁ You return to physical form.");

        removeFromNoCollisionTeam(player);
    }

    // Add player to "noclip" team to disable collisions
    private static void addToNoCollisionTeam(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = scoreboard.getTeam("noclip");

        if (team == null) {
            team = scoreboard.registerNewTeam("noclip");
            team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
            team.setCanSeeFriendlyInvisibles(true);
        }

        if (!team.hasEntry(player.getName())) {
            team.addEntry(player.getName());
        }
    }

    // Remove player from "noclip" team
    private static void removeFromNoCollisionTeam(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = scoreboard.getTeam("noclip");

        if (team != null && team.hasEntry(player.getName())) {
            team.removeEntry(player.getName());
        }
    }
}
