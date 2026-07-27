package com.duapar.dbackpack.manager;

import com.duapar.dbackpack.gui.BackpackHolder;
import com.duapar.dbackpack.storage.BackpackStorage;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Un sac est chargé à la demande (première ouverture) et gardé en cache
 * tant que son propriétaire est en ligne - contrairement aux autres états
 * "tout en mémoire" de l'écosystème (TpaManager, TradeManager...), un sac
 * est bien persisté (voir BackpackStorage), simplement pas préchargé pour
 * tout le monde au démarrage.
 */
public class BackpackManager {

    private final BackpackStorage storage;
    private final Logger logger;
    private final int size;
    private final Map<UUID, ItemStack[]> cache = new HashMap<>();

    public BackpackManager(BackpackStorage storage, Logger logger, int size) {
        this.storage = storage;
        this.logger = logger;
        this.size = size;
    }

    private ItemStack[] getOrLoad(UUID ownerId) {
        return cache.computeIfAbsent(ownerId, id -> {
            try {
                return storage.load(id);
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Erreur lors du chargement du sac de " + id, e);
                return new ItemStack[size];
            }
        });
    }

    public void open(Player viewer, UUID ownerId) {
        ItemStack[] contents = getOrLoad(ownerId);
        OfflinePlayer owner = Bukkit.getOfflinePlayer(ownerId);
        String ownerName = owner.getName() != null ? owner.getName() : ownerId.toString();

        BackpackHolder holder = new BackpackHolder(ownerId);
        Inventory inventory = Bukkit.createInventory(holder, size, ChatColor.DARK_GREEN + "Sac de " + ownerName);
        holder.setInventory(inventory);
        inventory.setContents(contents);
        viewer.openInventory(inventory);
    }

    public void save(UUID ownerId, ItemStack[] contents) {
        ItemStack[] copy = new ItemStack[size];
        for (int i = 0; i < size && i < contents.length; i++) {
            copy[i] = contents[i];
        }
        cache.put(ownerId, copy);
        storage.save(ownerId, copy);
    }

    /** À appeler à la déconnexion pour libérer le cache une fois la dernière sauvegarde faite. */
    public void unload(UUID ownerId) {
        cache.remove(ownerId);
    }

    public void saveAll() {
        for (Map.Entry<UUID, ItemStack[]> entry : cache.entrySet()) {
            storage.save(entry.getKey(), entry.getValue());
        }
    }
}
