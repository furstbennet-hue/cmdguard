package de.cmdguard;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Die aus der config.yml gelesenen Regeln. */
final class Rules {
    final boolean whitelist;
    final boolean opBypass;
    final String bypassPermission;
    final boolean hideNamespaced;
    final boolean blockNamespaced;
    final boolean logAttempts;
    private final List<String> banned;
    private final List<String> allowed;

    Rules(FileConfiguration c) {
        this.whitelist = "WHITELIST".equalsIgnoreCase(c.getString("mode", "BLACKLIST"));
        this.opBypass = c.getBoolean("op-bypass", true);
        this.bypassPermission = c.getString("bypass-permission", "cmdguard.bypass");
        this.hideNamespaced = c.getBoolean("hide-namespaced-commands", true);
        this.blockNamespaced = c.getBoolean("block-namespaced-commands", true);
        this.logAttempts = c.getBoolean("log-attempts", true);
        this.banned = normalize(c.getStringList("banned-commands"));
        this.allowed = normalize(c.getStringList("allowed-commands"));
    }

    private static List<String> normalize(List<String> in) {
        List<String> out = new ArrayList<>();
        for (String s : in) {
            if (s == null) continue;
            String t = s.trim().toLowerCase(Locale.ROOT);
            if (t.startsWith("/")) t = t.substring(1);
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /** "/Plugins arg" -> "plugins" */
    static String labelOf(String line) {
        String s = line.trim();
        while (s.startsWith("/")) s = s.substring(1).trim();
        int space = s.indexOf(' ');
        if (space >= 0) s = s.substring(0, space);
        return s.toLowerCase(Locale.ROOT);
    }

    private static boolean matches(List<String> patterns, String label) {
        for (String p : patterns) {
            if (p.endsWith("*")) {
                if (label.startsWith(p.substring(0, p.length() - 1))) return true;
            } else if (p.equals(label)) {
                return true;
            }
        }
        return false;
    }

    boolean bypass(Player p) {
        if (opBypass && p.isOp()) return true;
        return bypassPermission != null && !bypassPermission.isBlank() && p.hasPermission(bypassPermission);
    }

    /** Darf ein normaler Spieler den Befehl in der Tab-Liste SEHEN? */
    boolean visible(String label) {
        if (label.isEmpty()) return false;
        if (hideNamespaced && label.indexOf(':') >= 0) return false;
        return whitelist ? matches(allowed, label) : !matches(banned, label);
    }

    /** Darf ein normaler Spieler den Befehl AUSFUEHREN? */
    boolean executable(String label) {
        if (label.isEmpty()) return false;
        if (blockNamespaced && label.indexOf(':') >= 0) return false;
        return whitelist ? matches(allowed, label) : !matches(banned, label);
    }
}
