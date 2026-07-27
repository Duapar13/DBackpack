package com.duapar.dbackpack.listeners;

import com.duapar.dbackpack.gui.BackpackHolder;
import com.duapar.dbackpack.manager.BackpackManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.InventoryHolder;

public class BackpackQuitListener implements Listener {

    private final BackpackManager backpackManager;

    public BackpackQuitListener(BackpackManager backpackManager) {
        this.backpackManager = backpackManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        InventoryHolder holder = event.getPlayer().getOpenInventory().getTopInventory().getHolder();
        if (holder instanceof BackpackHolder) {
            BackpackHolder backpackHolder = (BackpackHolder) holder;
            backpackManager.save(backpackHolder.getOwnerId(), event.getPlayer().getOpenInventory().getTopInventory().getContents());
        }
        backpackManager.unload(event.getPlayer().getUniqueId());
    }
}
