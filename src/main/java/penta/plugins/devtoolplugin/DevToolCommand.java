package penta.plugins.devtoolplugin;

import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class DevToolCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        player.getInventory().addItem(DevToolItem.getDevTool());
        player.sendMessage("§bYou have been granted the §dAetherbinder §bdeveloper tool.");
        return true;
    }
}
