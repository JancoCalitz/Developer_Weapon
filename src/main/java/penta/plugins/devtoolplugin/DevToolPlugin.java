package penta.plugins.devtoolplugin;

import org.bukkit.plugin.java.JavaPlugin;

public class DevToolPlugin extends JavaPlugin {

    private static DevToolPlugin instance;

    public static DevToolPlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;
        getServer().getPluginManager().registerEvents(new DevToolListener(), this);
        getCommand("giveDevTool").setExecutor(new DevToolCommand());
        getLogger().info("DevToolPlugin has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("DevToolPlugin has been disabled.");
    }
}
