package penta.plugins.devtoolplugin.abilities;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import penta.plugins.devtoolplugin.DevToolPlugin;

public class TornadoBlast {

    public static void trigger(Player player) {
        Location origin = player.getLocation().add(0, 1, 0);
        Vector forward = player.getLocation().getDirection().normalize();

        // Create left and right start points (4 blocks apart)
        Vector side = forward.clone().crossProduct(new Vector(0, 1, 0)).normalize().multiply(4);
        Location leftStart = origin.clone().add(side);
        Location rightStart = origin.clone().subtract(side);

        // Point each slightly inward
        Vector inwardLeft = forward.clone().subtract(side.clone().normalize().multiply(0.3)).normalize();
        Vector inwardRight = forward.clone().add(side.clone().normalize().multiply(0.3)).normalize();

        chargeTornado(player, leftStart, inwardLeft);
        chargeTornado(player, rightStart, inwardRight);

        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_AMBIENT, 1f, 1.2f);
    }

    private static void chargeTornado(Player caster, Location start, Vector launchDir) {
        new BukkitRunnable() {
            int chargeTicks = 0;
            double maxSize = 1.2;

            @Override
            public void run() {
                if (!caster.isOnline()) {
                    cancel();
                    return;
                }

                // Particle spiral while charging
                double size = (chargeTicks / 40.0) * maxSize; // grows to 1.2 over 2s
                for (double y = 0; y <= 2.5; y += 0.2) {
                    double radius = size * (0.5 + y * 0.3);
                    double angle = chargeTicks * 0.3 + y * 10;
                    double x = Math.cos(angle) * radius;
                    double z = Math.sin(angle) * radius;

                    start.getWorld().spawnParticle(Particle.SWEEP_ATTACK, start.clone().add(x, y, z), 0);
                    start.getWorld().spawnParticle(Particle.CLOUD, start.clone().add(x, y, z), 1, 0.01, 0.01, 0.01, 0.001);
                }

                chargeTicks++;
                if (chargeTicks >= 40) {
                    cancel();
                    launchTornado(caster, start.clone(), launchDir);
                }
            }
        }.runTaskTimer(DevToolPlugin.getInstance(), 0, 2);
    }

    private static void launchTornado(Player caster, Location start, Vector direction) {
        new BukkitRunnable() {
            Location loc = start.clone();
            int ticks = 0;

            @Override
            public void run() {
                if (!caster.isOnline() || ticks++ > 40) {
                    cancel();
                    return;
                }

                // Bigger, denser spiral (2.5x scale)
                for (double y = 0; y <= 3.5; y += 0.25) {
                    double radius = 1.25 + y * 0.4;
                    double angle = ticks * 0.4 + y * 10;
                    double x = Math.cos(angle) * radius;
                    double z = Math.sin(angle) * radius;

                    Location spiral = loc.clone().add(x, y, z);
                    loc.getWorld().spawnParticle(Particle.SWEEP_ATTACK, spiral, 0);
                    loc.getWorld().spawnParticle(Particle.CLOUD, spiral, 1, 0.01, 0.01, 0.01, 0.001);
                }

                loc.getWorld().spawnParticle(Particle.CRIT, loc, 5, 0.2, 0.2, 0.2, 0.01);
                loc.getWorld().spawnParticle(Particle.ASH, loc, 3, 0.3, 0.3, 0.3, 0.01);

                // Push nearby entities (wind gust)
                for (Entity e : loc.getWorld().getNearbyEntities(loc, 1.8, 2.5, 1.8)) {
                    if (e instanceof LivingEntity && !e.equals(caster)) {
                        Vector gust = direction.clone().multiply(0.3).setY(0.1);
                        e.setVelocity(e.getVelocity().add(gust));
                    }
                }

                // Move forward
                loc.add(direction.clone().multiply(0.6));
            }
        }.runTaskTimer(DevToolPlugin.getInstance(), 0, 2);
    }
}