package de.cmdguard;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CmdGuard extends JavaPlugin implements CommandExecutor, TabCompleter {
    private Rules rules;
    /** Letzter bekannter Bypass-Status je Spieler (z.B. OP ja/nein) -> Befehlsliste neu senden bei Aenderung. */
    private final Map<UUID, Boolean> lastBypass = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        rules = new Rules(getConfig());

        getServer().getPluginManager().registerEvents(new GuardListener(this), this);
        if (getCommand("cmdguard") != null) {
            getCommand("cmdguard").setExecutor(this);
            getCommand("cmdguard").setTabCompleter(this);
        }

        for (Player p : Bukkit.getOnlinePlayers()) {
            rememberBypass(p);
            p.updateCommands();
        }

        // Wird jemand zum OP gemacht oder verliert OP (z.B. per /rank), bekommt er sofort die passende Befehlsliste.
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                boolean now = rules.bypass(p);
                Boolean before = lastBypass.put(p.getUniqueId(), now);
                if (before != null && before != now) p.updateCommands();
            }
        }, 40L, 20L);

        getLogger().info("CmdGuard aktiviert (" + (rules.whitelist ? "WHITELIST" : "BLACKLIST") + ").");
    }

    Rules rules() {
        return rules;
    }

    void rememberBypass(Player p) {
        lastBypass.put(p.getUniqueId(), rules.bypass(p));
    }

    void forget(Player p) {
        lastBypass.remove(p.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        MiniMessage mm = MiniMessage.miniMessage();
        if (!sender.hasPermission("cmdguard.admin")) {
            sender.sendMessage(mm.deserialize(getConfig().getString("messages.no-permission", "<red>Keine Berechtigung.")));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            rules = new Rules(getConfig());
            for (Player p : Bukkit.getOnlinePlayers()) {
                rememberBypass(p);
                p.updateCommands();
            }
            sender.sendMessage(mm.deserialize(getConfig().getString("messages.reloaded", "<green>Reloaded.")));
        } else {
            sender.sendMessage(mm.deserialize(getConfig().getString("messages.usage", "/cmdguard reload")));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        return args.length == 1 ? List.of("reload") : List.of();
    }
}
