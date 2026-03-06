package geckocolor.commands;

import geckocolor.gui.ColorGUI;
import geckocolor.utils.LanguageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ColorCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender s, Command cmd, String lbl, String[] a) {
        if (!(s instanceof Player p)) {
            s.sendMessage(LanguageManager.get("gui.only-player"));
            return true;
        }
        ColorGUI.open(p);
        return true;
    }
}