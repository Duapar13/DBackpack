package com.duapar.dbackpack.storage;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class YamlBackpackStorage implements BackpackStorage {

    private final File file;
    private final Logger logger;
    private final int size;
    private YamlConfiguration config;

    public YamlBackpackStorage(File dataFolder, Logger logger, int size) {
        this.file = new File(new File(dataFolder, "data"), "backpacks.yml");
        this.logger = logger;
        this.size = size;
    }

    @Override
    public void init() throws IOException {
        File dir = file.getParentFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Impossible de créer le dossier de données " + dir);
        }
        if (!file.exists() && !file.createNewFile()) {
            throw new IOException("Impossible de créer " + file);
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public ItemStack[] load(UUID playerId) {
        String data = config.getString("backpacks." + playerId, null);
        return ItemArraySerialization.deserialize(data, size);
    }

    @Override
    public synchronized void save(UUID playerId, ItemStack[] contents) {
        config.set("backpacks." + playerId, ItemArraySerialization.serialize(contents));
        try {
            config.save(file);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Impossible de sauvegarder " + file, e);
        }
    }

    @Override
    public void close() {
        try {
            config.save(file);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Impossible de sauvegarder " + file, e);
        }
    }
}
