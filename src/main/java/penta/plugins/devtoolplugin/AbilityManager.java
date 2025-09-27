package penta.plugins.devtoolplugin;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class AbilityManager {

    public static void astralLeap(Player player) {
        player.setVelocity(player.getLocation().getDirection().setY(1.0).multiply(0.6));
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation(), 100, 0.5, 0.5, 0.5, 0.1);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 2f);

        new BukkitRunnable() {
            @Override
            public void run() {
                player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 30, 1, 0.1, 1, 0.05);
            }
        }.runTaskLater(DevToolPlugin.getInstance(), 30);
    }

    public static void blinkstep(Player player) {
        Location target = player.getTargetBlockExact(15) != null ?
                player.getTargetBlockExact(15).getLocation().add(0, 1, 0) :
                player.getLocation().add(player.getLocation().getDirection().multiply(5));

        player.getWorld().spawnParticle(Particle.LARGE_SMOKE, player.getLocation(), 20, 0.5, 0.5, 0.5, 0.01);
        player.teleport(target);
        player.playSound(target, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);
        player.getWorld().spawnParticle(Particle.PORTAL, target, 40, 0.5, 1, 0.5, 0.1);
    }

    public static void phaseShift(Player player) {
        player.setGlowing(true);
        player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_RETURN, 1f, 0.5f);
        player.getWorld().spawnParticle(Particle.SOUL, player.getLocation(), 40, 0.5, 1, 0.5, 0.1);

        new BukkitRunnable() {
            @Override
            public void run() {
                player.setGlowing(false);
            }
        }.runTaskLater(DevToolPlugin.getInstance(), 20 * 5);
    }

    public static void realityStitch(Player player, Location loc) {
        player.sendMessage("§dReality wavers at your command...");
        player.playSound(loc, Sound.BLOCK_PORTAL_TRIGGER, 1f, 0.8f);
        player.getWorld().spawnParticle(Particle.REVERSE_PORTAL, loc.add(0.5, 1, 0.5), 60, 0.5, 1, 0.5, 0.1);
    }

    public static void chronoEcho(Player player, Location pastLoc) {
        player.teleport(pastLoc);
        player.playSound(pastLoc, Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1.4f);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, pastLoc, 20, 0.5, 0.5, 0.5, 0.05);
    }

    public static void passiveTrail(Player player) {
        player.getWorld().spawnParticle(Particle.ENCHANT, player.getLocation(), 2, 0.3, 0.1, 0.3, 0.02);
    }
}
