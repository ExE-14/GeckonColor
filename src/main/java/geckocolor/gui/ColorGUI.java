package geckocolor.gui;

import geckocolor.utils.LanguageManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ColorGUI {

    // Predefined set of colors (codes and display names)
    private static final ColorOption[] COLORS = {
            new ColorOption("&c", "red", Material.RED_STAINED_GLASS),
            new ColorOption("&6", "orange", Material.ORANGE_STAINED_GLASS),
            new ColorOption("&e", "yellow", Material.YELLOW_STAINED_GLASS),
            new ColorOption("&a", "green", Material.LIME_STAINED_GLASS),
            new ColorOption("&b", "blue", Material.LIGHT_BLUE_STAINED_GLASS),
            new ColorOption("&9", "dark_blue", Material.BLUE_STAINED_GLASS),
            new ColorOption("&d", "purple", Material.PURPLE_STAINED_GLASS),
            new ColorOption("&5", "magenta", Material.MAGENTA_STAINED_GLASS),
            new ColorOption("&f", "white", Material.WHITE_STAINED_GLASS)
    };

    public static void open(Player p) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text(LanguageManager.get("gui.title")));
        String backgroundName = LanguageManager.get("gui.background");

        // Fill the entire background with panes
        ItemStack bgGray = createBackgroundItem(Material.GRAY_STAINED_GLASS_PANE, backgroundName);
        ItemStack bgBlack = createBackgroundItem(Material.BLACK_STAINED_GLASS_PANE, backgroundName);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, i % 2 == 0 ? bgGray : bgBlack);
        }

        // Place colored glass panes in rows 1 and 4 (slots 9-17 and 36-44)
        // Slots in these rows: 1st, 4th, 7th columns (indices 1,4,7 relative to the start of the row)
        int[] rows = {1, 4}; // rows 2 and 5 (indexing from 0)
        int[] cols = {1, 4, 7};

        int colorIndex = 0;
        for (int row : rows) {
            for (int col : cols) {
                int slot = row * 9 + col;
                ColorOption opt = COLORS[colorIndex % COLORS.length];
                String displayName = LanguageManager.get("gui." + opt.langKey);
                inv.setItem(slot, createColorItem(opt.material, displayName, opt.code));
                colorIndex++;
            }
        }

        // Add random color button in the last row (slot 49)
        inv.setItem(49, createRandomItem());

        p.openInventory(inv);
    }

    private static ItemStack createBackgroundItem(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createColorItem(Material mat, String displayName, String colorCode) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(displayName));
        String lore = LanguageManager.get("gui.click-to-select", displayName);
        meta.lore(List.of(Component.text(lore)));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createRandomItem() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        String name = LanguageManager.get("gui.random");
        meta.displayName(Component.text("§e" + name));
        String lore = LanguageManager.get("gui.click-to-select", name);
        meta.lore(List.of(Component.text(lore)));
        item.setItemMeta(meta);
        return item;
    }

    // Helper class for storing color information
    private static class ColorOption {
        String langKey;
        String code;
        Material material;

        ColorOption( String code, String langKey, Material material) {
            this.code = code;
            this.langKey = langKey;
            this.material = material;
        }
    }
}