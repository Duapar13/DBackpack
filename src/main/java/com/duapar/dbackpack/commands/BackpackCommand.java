package com.duapar.dbackpack.commands;

import com.duapar.dbackpack.manager.BackpackManager;
import com.duapar.dbackpack.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BackpackCommand implements CommandExecutor {

    private final BackpackManager backpackManager;

    public BackpackCommand(BackpackManager backpackManager) {
        this.backpackManager = backpackManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            Msg.error(sender, "Seul un joueur peut utiliser cette commande.");
            return true;
        }
        Player player = (Player) sender;

        if (args.length >= 2 && "open".equalsIgnoreCase(args[0])) {
            if (!player.hasPermission("dbackpack.admin")) {
                Msg.error(player, "Tu n'as pas la permission de consulter le sac d'un autre joueur.");
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                Msg.error(player, "Joueur introuvable: " + args[1]);
                return true;
            }
            backpackManager.open(player, target.getUniqueId());
            return true;
        }

        if (!player.hasPermission("dbackpack.use")) {
            Msg.error(player, "Tu n'as pas la permission d'utiliser ton sac.");
            return true;
        }
        backpackManager.open(player, player.getUniqueId());
        return true;
    }
}
