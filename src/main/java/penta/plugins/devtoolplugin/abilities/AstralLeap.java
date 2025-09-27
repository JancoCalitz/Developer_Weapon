package penta.plugins.devtoolplugin.abilities;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import penta.plugins.devtoolplugin.DevToolPlugin;

import java.util.*;

public class AstralLeap {

    private static final Set<UUID> activeLeapers = new HashSet<>();
    private static final Map<UUID, Boolean> hasDashed = new HashMap<>();

    public static void trigger(Player player) {
        UUID uuid = player.getUniqueId();

        // If already leaping and hasn't dashed yet, trigger dash (Phase 2)
        if (activeLeapers.contains(uuid) && !hasDashed.getOrDefault(uuid, false)) {
            hasDashed.put(uuid, true);
            performDash(player);
            return;
        }

        // Begin Phase 1: Leap
        activeLeapers.add(uuid);
        hasDashed.put(uuid, false);

        Vector direction = player.getLocation().getDirection().normalize();
        Vector leapVelocity = direction.clone().multiply(2.2).setY(2.2);
        player.setVelocity(leapVelocity);

        // Apply strong slow falling
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 100, 1, false, false, false));

        // Hover cloud visuals
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || !activeLeapers.contains(uuid)) {
                    cancel();
                    return;
                }

                Location feet = player.getLocation().subtract(0, 1, 0);
                player.getWorld().spawnParticle(Particle.CLOUD, feet, 12, 0.3, 0.1, 0.3, 0.01);

                if (++ticks >= 100) cancel();
            }
        }.runTaskTimer(DevToolPlugin.getInstance(), 0, 5);

        // Nearby broadcast
        String msg = ChatColor.LIGHT_PURPLE + "☁ " + ChatColor.AQUA + player.getName() + " activates " + ChatColor.WHITE + "Astral Leap!" + ChatColor.LIGHT_PURPLE + " ☁";
        for (Player nearby : player.getWorld().getPlayers()) {
            if (!nearby.equals(player) && nearby.getLocation().distance(player.getLocation()) <= 10) {
                nearby.sendMessage(msg);
            }
        }

        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 2f);

        // DELAY before slam check to avoid instant ground activation
        new BukkitRunnable() {
            @Override
            public void run() {
                // Now begin ground watching
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!player.isOnline()) {
                            cancel();
                            return;
                        }

                        if (player.isOnGround() && activeLeapers.contains(uuid)) {
                            performSlam(player);
                            activeLeapers.remove(uuid);
                            hasDashed.remove(uuid);
                            cancel();
                        }
                    }
                }.runTaskTimer(DevToolPlugin.getInstance(), 0, 2);
            }
        }.runTaskLater(DevToolPlugin.getInstance(), 10); // 10 ticks = 0.5 sec delay
    }

    private static void performDash(Player player) {
        RayTraceResult result = player.rayTraceBlocks(100);
        Location target;

        if (result != null && result.getHitPosition() != null) {
            target = result.getHitPosition().toLocation(player.getWorld()).add(0, 1, 0);
        } else {
            target = player.getLocation().add(player.getLocation().getDirection().normalize().multiply(10));
        }

        Vector dashDir = target.toVector().subtract(player.getLocation().toVector()).normalize();
        double totalDistance = player.getLocation().distance(target);

        // Simulate motion manually
        new BukkitRunnable() {
            double distanceTravelled = 0;

            @Override
            public void run() {
                if (!player.isOnline() || player.isOnGround()) {
                    cancel();
                    return;
                }

                if (distanceTravelled >= totalDistance) {
                    cancel();
                    return;
                }

                Vector velocity = dashDir.clone().multiply(1.6);
                player.setVelocity(velocity);
                distanceTravelled += velocity.length();

                player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 5, 0.2, 0.1, 0.2, 0.01);
            }
        }.runTaskTimer(DevToolPlugin.getInstance(), 0, 1);

        player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_1, 1f, 1.3f);
    }

    private static void performSlam(Player player) {
        Location loc = player.getLocation();
        World world = player.getWorld();

        world.spawnParticle(Particle.BLOCK_CRUMBLE, loc, 50, 1, 0.2, 1, 0.1, Material.STONE.createBlockData());
        world.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 1, 0, 0, 0, 0);
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1.0f);

        for (Entity entity : player.getNearbyEntities(3, 2, 3)) {
            if (entity instanceof LivingEntity && !entity.equals(player)) {
                Vector knockback = entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(1.3);
                knockback.setY(0.5);
                entity.setVelocity(knockback);
            }
        }

        player.removePotionEffect(PotionEffectType.SLOW_FALLING);
    }
}
