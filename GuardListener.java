package de.cmdguard;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Locale;

public final class GuardListener implements Listener {
    private final CmdGuard plugin;

    public GuardListener(CmdGuard plugin) {
        this.plugin = plugin;
    }

    /** Befehlsliste, die der Client bekommt (Tab-Vervollstaendigung bei "/"). */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onSend(PlayerCommandSendEvent e) {
        Rules rules = plugin.rules();
        if (rules.bypass(e.getPlayer())) return;
        e.getCommands().removeIf(cmd -> !rules.visible(cmd.toLowerCase(Locale.ROOT)));
    }

    /** Ausfuehren verhindern (auch wenn der Befehl per Hand getippt wird). */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Rules rules = plugin.rules();
        Player p = e.getPlayer();
        if (rules.bypass(p)) return;
        String label = Rules.labelOf(e.getMessage());
        if (rules.executable(label)) return;

        e.setCancelled(true);
        p.sendMessage(MiniMessage.miniMessage().deserialize(
                plugin.getConfig().getString("messages.blocked", "<red>Unknown command.")));
        if (rules.logAttempts) {
            plugin.getLogger().info(p.getName() + " hat den gesperrten Befehl /" + label + " versucht.");
        }
    }

    /** Auch keine Argument-Vorschlaege fuer gesperrte Befehle. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onTab(AsyncTabCompleteEvent e) {
        if (!e.isCommand() || !(e.getSender() instanceof Player p)) return;
        Rules rules = plugin.rules();
        if (rules.bypass(p)) return;
        String buffer = e.getBuffer();
        if (buffer.indexOf(' ') < 0) return; // Befehlsname selbst steuert die Tab-Liste oben
        if (!rules.executable(Rules.labelOf(buffer))) e.setCancelled(true);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        plugin.rememberBypass(e.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.forget(e.getPlayer());
    }
}
