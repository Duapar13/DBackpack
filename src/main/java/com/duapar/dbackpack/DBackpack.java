package com.duapar.dbackpack;

import com.duapar.dbackpack.commands.BackpackCommand;
import com.duapar.dbackpack.integration.DAPIHook;
import com.duapar.dbackpack.listeners.BackpackCloseListener;
import com.duapar.dbackpack.listeners.BackpackQuitListener;
import com.duapar.dbackpack.manager.BackpackManager;
import com.duapar.dbackpack.storage.BackpackStorage;
import com.duapar.dbackpack.storage.MySQLBackpackStorage;
import com.duapar.dbackpack.storage.YamlBackpackStorage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class DBackpack extends JavaPlugin {

    private BackpackStorage storage;
    private BackpackManager backpackManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        int size = clampSize(getConfig().getInt("backpack.size", 27));
        String storageType = getConfig().getString("storage.type", "local");
        if ("mysql".equalsIgnoreCase(storageType)) {
            storage = new MySQLBackpackStorage(this,
                    getConfig().getString("storage.mysql.host", "localhost"),
                    getConfig().getInt("storage.mysql.port", 3306),
                    getConfig().getString("storage.mysql.database", "dbackpack"),
                    getConfig().getString("storage.mysql.username", "root"),
                    getConfig().getString("storage.mysql.password", ""),
                    getConfig().getBoolean("storage.mysql.useSSL", false), size);
        } else {
            storage = new YamlBackpackStorage(getDataFolder(), getLogger(), size);
        }

        try {
            storage.init();
        } catch (Exception e) {
            getLogger().severe("Impossible d'initialiser le stockage (" + storageType + "): " + e.getMessage());
            getLogger().severe("Le plugin va se désactiver.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        backpackManager = new BackpackManager(storage, getLogger(), size);

        BackpackCommand backpackCommand = new BackpackCommand(backpackManager);
        PluginCommand backpack = getCommand("backpack");
        if (backpack != null) {
            backpack.setExecutor(backpackCommand);
        }

        getServer().getPluginManager().registerEvents(new BackpackCloseListener(backpackManager), this);
        getServer().getPluginManager().registerEvents(new BackpackQuitListener(backpackManager), this);

        if (getServer().getPluginManager().isPluginEnabled("DAPI")) {
            DAPIHook.registerPlugin(this);
        }

        getLogger().info("DBackpack activé (taille: " + size + ", stockage: " + storageType + ").");
    }

    private int clampSize(int size) {
        int rounded = Math.max(9, Math.min(54, size));
        return (rounded / 9) * 9;
    }

    @Override
    public void onDisable() {
        if (backpackManager != null) {
            backpackManager.saveAll();
        }
        if (storage != null) {
            storage.close();
        }
    }
}
