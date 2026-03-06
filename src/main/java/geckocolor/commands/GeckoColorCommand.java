package geckocolor.commands;

import geckocolor.GeckoColor;
import geckocolor.Effect;
import geckocolor.gui.ColorGUI;
import geckocolor.utils.LanguageManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.UUID;

public class GeckoColorCommand implements CommandExecutor {
    private final GeckoColor plugin = GeckoColor.getInstance();

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String lbl, String[] a) {
        if (!s.hasPermission("geckocolor.admin")) {
            s.sendMessage(LanguageManager.get("command.no-permission"));
            return true;
        }
        if (a.length == 0) {
            s.sendMessage("§eUsage: /geckoColor <setEffect|def|reload>");
            return true;
        }
        switch (a[0].toLowerCase()) {
            case "seteffect":
                if (a.length < 3) {
                    s.sendMessage("§cUsage: /geckoColor setEffect <player> <effect>");
                    return true;
                }
                OfflinePlayer op = Bukkit.getOfflinePlayer(a[1]);
                if (!op.hasPlayedBefore() && !op.isOnline()) {
                    s.sendMessage("§cPlayer not found.");
                    return true;
                }
                String eff = a[2];
                if (findEffect(eff) == null) {
                    s.sendMessage("§cEffect not found.");
                    return true;
                }
                UUID u = op.getUniqueId();
                plugin.getConfigData().players.put(u.toString(), eff);
                plugin.saveCfg();
                if (op.isOnline()) plugin.apply((Player) op);
                s.sendMessage(String.format("§aAssigned %s to %s", eff, op.getName()));
                break;
            case "def":
                if (a.length < 2) {
                    s.sendMessage("§cUsage: /geckoColor def <value>");
                    return true;
                }
                String val = String.join(" ", Arrays.copyOfRange(a, 1, a.length));
                plugin.getConfigData().defaultColor = val;
                plugin.saveCfg();
                plugin.updateAll();
                s.sendMessage(String.format("§aDefault set to %s", val));
                break;
            case "reload":
                plugin.loadCfg();
                s.sendMessage("§aConfig reloaded.");
                break;
            case "gui":
                if (!(s instanceof Player p)) {
                    s.sendMessage(LanguageManager.get("command.only-players"));
                    return true;
                }
                ColorGUI.open(p);
                break;
            default:
                s.sendMessage(LanguageManager.get("command.unknown-subcommand"));
        }
        return true;
    }

    private Effect findEffect(String name) {
        for (Effect e : plugin.getConfigData().effects) {
            if (e.name.equals(name)) return e;
        }
        return null;
    }
}