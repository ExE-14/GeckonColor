package geckocolor.listeners;

import geckocolor.GeckoColor;
import geckocolor.utils.LanguageManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Random;

public class GUIListener implements Listener {
    private final GeckoColor plugin = GeckoColor.getInstance();
    private final Random random = new Random();

    private final String[] colorCodes = {
            "&c", "&6", "&e", "&a", "&b", "&9", "&d", "&5", "&f", "&7", "&8", "&0"
    };

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!e.getView().title().equals(Component.text(LanguageManager.get("gui.title")))) return;

        e.setCancelled(true);

        ItemStack item = e.getCurrentItem();
        if (item == null || item.getType() == Material.AIR) return;

        Material type = item.getType();

        if (type == Material.GRAY_STAINED_GLASS_PANE || type == Material.BLACK_STAINED_GLASS_PANE) return;

        String colorCode = null;

        // Handle random color (star)
        if (type == Material.NETHER_STAR) {
            colorCode = colorCodes[random.nextInt(colorCodes.length)];
        } else {
            colorCode = switch (type) {
                case RED_STAINED_GLASS -> "&c";
                case ORANGE_STAINED_GLASS -> "&6";
                case YELLOW_STAINED_GLASS -> "&e";
                case LIME_STAINED_GLASS -> "&a";
                case LIGHT_BLUE_STAINED_GLASS -> "&b";
                case BLUE_STAINED_GLASS -> "&9";
                case PURPLE_STAINED_GLASS -> "&d";
                case MAGENTA_STAINED_GLASS -> "&5";
                case WHITE_STAINED_GLASS -> "&f";
                default -> null;
            };
        }

        if (colorCode != null) {
            // Save choice
            plugin.getConfigData().players.put(p.getUniqueId().toString(), colorCode);
            plugin.saveCfg();
            GeckoColor.getInstance().updateAll();
            plugin.apply(p);
            p.sendMessage(LanguageManager.get("color.set", colorCode));
            p.closeInventory();
        }
    }
}