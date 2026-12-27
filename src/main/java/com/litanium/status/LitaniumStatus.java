package com.litanium.status;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LitaniumStatus extends JavaPlugin implements CommandExecutor {

    private final Map<UUID, String> playerStatuses = new HashMap<>();

    @Override
    public void onEnable() {
        getCommand("afk").setExecutor(this);
        getCommand("pvp").setExecutor(this);
        getCommand("pve").setExecutor(this);
        getCommand("status").setExecutor(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков.");
            return true;
        }

        UUID uuid = player.getUniqueId();
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("status") && args.length > 0 && args[0].equalsIgnoreCase("off")) {
            clearStatus(player);
            player.sendMessage("§bСтатус §fсброшен.");
            return true;
        }

        String current = playerStatuses.getOrDefault(uuid, "");
        String newStatus;
        String prefix;

        switch (cmd) {
            case "afk" -> {
                newStatus = "AFK";
                prefix = "§b[§fAFK§b] §f";
            }
            case "pvp" -> {
                newStatus = "PVP";
                prefix = "§b[§fPVP§b] §f";
            }
            case "pve" -> {
                newStatus = "PVE";
                prefix = "§b[§fPVE§b] §f";
            }
            default -> {
                return false;
            }
        }

        if (current.equals(newStatus)) {
            clearStatus(player);
            player.sendMessage("§bСтатус §f" + newStatus + " выключен.");
        } else {
            playerStatuses.put(uuid, newStatus);
            applyTabPrefix(player, prefix);
            player.sendMessage("§bСтатус §f" + newStatus + " включён.");
        }
        return true;
    }

    private void applyTabPrefix(Player player, String prefix) {
        String name = player.getName();
        // Устанавливает префикс в табе и над головой напрямую через плагин TAB
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tab player " + name + " tabprefix " + prefix);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tab player " + name + " tagprefix " + prefix);
    }

    private void clearStatus(Player player) {
        playerStatuses.remove(player.getUniqueId());
        String name = player.getName();
        // Сбрасывает личный префикс обратно к настройкам по умолчанию в TAB
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tab player " + name + " tabprefix");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "tab player " + name + " tagprefix");
    }
}
