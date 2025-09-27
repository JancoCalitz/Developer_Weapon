package penta.plugins.devtoolplugin.abilities;

import me.libraryaddict.disguise.DisguiseAPI;
import me.libraryaddict.disguise.disguisetypes.Disguise;
import me.libraryaddict.disguise.disguisetypes.MobDisguise;
import me.libraryaddict.disguise.disguisetypes.PlayerDisguise;
import me.libraryaddict.disguise.disguisetypes.DisguiseType;
import me.libraryaddict.disguise.disguisetypes.FlagWatcher;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class DisguiseManager {

    public static void handleCrouch(Player player) {
        Entity target = null;
        for (Entity nearby : player.getNearbyEntities(6, 6, 6)) {
            if (nearby.getLocation().distance(player.getEyeLocation()) <= 6 &&
                    nearby.getLocation().toVector().subtract(player.getEyeLocation().toVector()).normalize()
                            .angle(player.getEyeLocation().getDirection()) < Math.toRadians(30)) {
                target = nearby;
                break;
            }
        }

        if (target == null) {
            undisguise(player);
            player.sendMessage(ChatColor.GRAY + "☁ Returned to your normal form.");
            return;
        }

        // --- 1. Disguise as another player
        if (target instanceof Player targetPlayer) {
            String name = targetPlayer.getName();
            PlayerDisguise disguise = new PlayerDisguise(name);

            stripAllEquipment(disguise.getWatcher());

            DisguiseAPI.disguiseToAll(player, disguise);
            player.sendMessage(ChatColor.DARK_PURPLE + "☁ You now look like " + name);
            return;
        }

        // --- 2. Disguise as a Citizens NPC
        if (target.hasMetadata("NPC")) {
            NPC npc = CitizensAPI.getNPCRegistry().getNPC(target);
            String skin = npc.getName(); // Assumes Citizens skin name matches NPC name
            PlayerDisguise disguise = new PlayerDisguise(skin);

            stripAllEquipment(disguise.getWatcher());

            DisguiseAPI.disguiseToAll(player, disguise);
            player.sendMessage(ChatColor.DARK_PURPLE + "☁ You now look like NPC: " + skin);
            return;
        }

        // --- 3. Disguise as a mob
        EntityType type = target.getType();
        try {
            DisguiseType disguiseType = DisguiseType.valueOf(type.name());
            MobDisguise mobDisguise = new MobDisguise(disguiseType);

            stripAllEquipment(mobDisguise.getWatcher());

            DisguiseAPI.disguiseToAll(player, mobDisguise);
            player.sendMessage(ChatColor.DARK_PURPLE + "☁ You now look like a " +
                    type.name().toLowerCase().replace("_", " "));
        } catch (IllegalArgumentException e) {
            player.sendMessage(ChatColor.RED + "☠ Cannot disguise as this entity type.");
        }
    }

    public static void undisguise(Player player) {
        DisguiseAPI.undisguiseToAll(player);
    }

    private static void stripAllEquipment(FlagWatcher watcher) {
        try {
            watcher.setItemInMainHand(null);
        } catch (Exception ignored) {}
        try {
            watcher.setItemInOffHand(null);
        } catch (Exception ignored) {}
        try {
            watcher.setHelmet(null);
        } catch (Exception ignored) {}
        try {
            watcher.setChestplate(null);
        } catch (Exception ignored) {}
        try {
            watcher.setLeggings(null);
        } catch (Exception ignored) {}
        try {
            watcher.setBoots(null);
        } catch (Exception ignored) {}
    }
}
