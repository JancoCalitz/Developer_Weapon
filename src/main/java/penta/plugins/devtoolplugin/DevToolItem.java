package penta.plugins.devtoolplugin;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class DevToolItem {

    public static final String ITEM_NAME = ChatColor.LIGHT_PURPLE + "§k|§r " + ChatColor.AQUA + "Aetherbinder" + ChatColor.LIGHT_PURPLE + " §k|§r";

    public static ItemStack getDevTool() {
        ItemStack item = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ITEM_NAME);
        meta.setLore(List.of(
                ChatColor.GRAY + "Forged from stardust and admin dreams.",
                ChatColor.DARK_GRAY + "Right-click, sneak, and jump to activate mystical effects."
        ));
        item.setItemMeta(meta);
        return item;
    }
}
