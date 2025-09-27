package penta.plugins.devtoolplugin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.Location;
import org.bukkit.ChatColor;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import penta.plugins.devtoolplugin.abilities.DisguiseManager;
import penta.plugins.devtoolplugin.abilities.PhaseShift;


import java.util.*;

public class DevToolListener implements Listener {

    private final Map<UUID, Location> echoTracker = new HashMap<>();

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!isHoldingDevTool(player)) return;

        Action action = event.getAction();

        if (action == Action.RIGHT_CLICK_BLOCK || action == Action.RIGHT_CLICK_AIR) {
            if (player.isSneaking()) {
                AbilityManager.blinkstep(player); // Shift + Right-click → teleport
            } else {
                penta.plugins.devtoolplugin.abilities.AstralLeap.trigger(player);
            }
        }

        if (action == Action.LEFT_CLICK_AIR) {
            penta.plugins.devtoolplugin.abilities.TornadoBlast.trigger(player);
        }
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!isHoldingDevTool(player)) return;

        if (event.isSneaking()) {
            player.sendMessage("§7[Crouch detected] Attempting disguise...");
            DisguiseManager.handleCrouch(player); // ← hook
        }
    }


    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!isHoldingDevTool(player)) return;
        AbilityManager.passiveTrail(player);
    }


    private boolean isHoldingDevTool(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        return item != null &&
                item.hasItemMeta() &&
                item.getItemMeta().hasDisplayName() &&
                item.getItemMeta().getDisplayName().contains("Aetherbinder");
    }
}
