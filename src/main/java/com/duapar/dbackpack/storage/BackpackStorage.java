package com.duapar.dbackpack.storage;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public interface BackpackStorage {

    void init() throws Exception;

    /** @return le contenu sauvegardé du sac (tableau de la taille configurée), ou un sac vide s'il n'existait pas encore. */
    ItemStack[] load(UUID playerId) throws Exception;

    void save(UUID playerId, ItemStack[] contents);

    void close();
}
