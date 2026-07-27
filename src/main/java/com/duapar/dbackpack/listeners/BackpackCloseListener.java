package com.duapar.dbackpack.listeners;

import com.duapar.dbackpack.gui.BackpackHolder;
import com.duapar.dbackpack.manager.BackpackManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;

public class BackpackCloseListener implements Listener {

    private final BackpackManager backpackManager;

    public BackpackCloseListener(BackpackManager backpackManager) {
        this.backpackManager = backpackManager;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof BackpackHolder)) {
            return;
        }
        BackpackHolder holder = (BackpackHolder) event.getInventory().getHolder();
        backpackManager.save(holder.getOwnerId(), event.getInventory().getContents());
    }
}
