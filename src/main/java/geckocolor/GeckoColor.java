package geckocolor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import geckocolor.commands.ColorCommand;
import geckocolor.listeners.GUIListener;
import geckocolor.utils.LanguageManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import geckocolor.commands.GeckoColorCommand;
import geckocolor.listeners.PlayerListener;
import geckocolor.utils.ColorUtils;

import java.io.*;
import java.util.*;

/**
 * Main plugin class for GeckoColor.
 */
public class GeckoColor extends JavaPlugin {
    private static GeckoColor instance;
    private Map<UUID, Component> colCache = new HashMap<>();
    private Config cfg;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    public void onEnable() {
        instance = this;
        getDataFolder().mkdirs();
        loadCfg();
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getCommand("geckocolor").setExecutor(new GeckoColorCommand());
        getServer().getOnlinePlayers().forEach(this::apply);
        getLogger().info("GeckoColor enabled");

        getServer().getPluginManager().registerEvents(new GUIListener(), this);
        getCommand("color").setExecutor(new ColorCommand());

        LanguageManager.init(cfg.lang);
    }

    public static GeckoColor getInstance() {
        return instance;
    }

    /**
     * Loads or creates config.json and validates effects.
     */
    public void loadCfg() {
        File f = new File(getDataFolder(), "config.json");
        if (!f.exists()) {
            cfg = createDefault();
            saveCfg();
        } else {
            try (Reader r = new FileReader(f)) {
                cfg = gson.fromJson(r, Config.class);
            } catch (Exception e) {
                getLogger().warning("Config load failed: " + e.getMessage());
                cfg = createDefault();
            }
        }
        if (cfg.effects == null) cfg.effects = new ArrayList<>();
        if (cfg.players == null) cfg.players = new HashMap<>();
        validateEffects();
        getLogger().info("Config loaded with " + cfg.effects.size() + " effects");
        updateAll();
    }

    /**
     * Validates each effect: checks name/type and removes invalid ones.
     */
    private void validateEffects() {
        Iterator<Effect> it = cfg.effects.iterator();
        while (it.hasNext()) {
            Effect e = it.next();
            if (e.name == null || e.name.isEmpty() || e.type == null) {
                getLogger().warning("Invalid effect (missing name or type), skipping");
                it.remove();
                continue;
            }
            String t = e.type.toLowerCase();
            if (!"simple".equals(t) && !"rainbow".equals(t) && !"gradient".equals(t)) {
                getLogger().warning("Unknown effect type '" + t + "' in effect " + e.name + ", skipping");
                it.remove();
            }
        }
    }

    private Config createDefault() {
        Config c = new Config();
        c.defaultColor = "&7";

        Effect r = new Effect();
        r.name = "rainbow";
        r.type = "rainbow";
        r.colors = List.of("#FF0000", "#FFAA00", "#FFFF00", "#00FF00", "#00AAFF", "#AA00FF");
        r.bold = false;
        c.effects.add(r);

        Effect g = new Effect();
        g.name = "gold";
        g.type = "simple";
        g.value = "&6&l";
        g.permission = "group.vip";
        c.effects.add(g);

        Effect rg = new Effect();
        rg.name = "red_gradient";
        rg.type = "gradient";
        rg.from = "#FF5555";
        rg.to = "#AA0000";
        rg.bold = true;
        rg.permission = "group.admin";
        c.effects.add(rg);

        c.players.put("Steve", "rainbow");
        c.players.put("Alex", "&a");
        c.enableNameTag = false;
        c.lang = "en";
        return c;
    }

    public void saveCfg() {
        File f = new File(getDataFolder(), "config.json");
        try (Writer w = new FileWriter(f)) {
            gson.toJson(cfg, w);
        } catch (Exception e) {
            getLogger().warning("Config save failed");
        }
    }

    public void updateAll() {
        getServer().getOnlinePlayers().forEach(p -> {
            colCache.remove(p.getUniqueId());
            apply(p);
        });
    }

    public void apply(Player p) {
        Component c = getColored(p);
        colCache.put(p.getUniqueId(), c);
        if (cfg.enableNameTag) {
            String leg = LegacyComponentSerializer.legacySection().serialize(c);
            p.setCustomName(leg);
            p.setCustomNameVisible(true);
        }
        p.playerListName(c);
    }

    private Component getColored(Player p) {
        UUID u = p.getUniqueId();
        return colCache.computeIfAbsent(u, k -> build(getSpec(p), p.getName()));
    }

    /**
     * Determines the effect specification for a player:
     * 1. Direct player mapping (UUID or name)
     * 2. First effect with matching permission
     * 3. Default color
     */
    private String getSpec(Player p) {
        UUID u = p.getUniqueId();
        String n = p.getName();
        String k = u.toString();
        if (cfg.players.containsKey(k)) return cfg.players.get(k);
        if (cfg.players.containsKey(n)) return cfg.players.get(n);
        for (Effect e : cfg.effects) {
            if (e.permission != null && p.hasPermission(e.permission)) return e.name;
        }
        return cfg.defaultColor;
    }

    private Component build(String spec, String txt) {
        Effect e = findEffect(spec);
        if (e != null) {
            try {
                return buildEffect(e, txt);
            } catch (Exception ex) {
                getLogger().warning("Effect " + spec + " build failed, falling back to default");
            }
        }
        return LegacyComponentSerializer.legacyAmpersand().deserialize(spec + txt);
    }

    private Effect findEffect(String n) {
        for (Effect e : cfg.effects) if (e.name.equals(n)) return e;
        return null;
    }

    /**
     * Builds a Component based on effect type with NPE protection.
     */
    private Component buildEffect(Effect e, String txt) {
        return switch (e.type) {
            case "simple" -> {
                String v = e.value != null ? e.value : "";
                yield LegacyComponentSerializer.legacyAmpersand().deserialize(v + txt);
            }
            case "rainbow" -> {
                List<TextColor> cs = ColorUtils.parseColors(e.colors, e.name, getLogger());
                yield ColorUtils.rainbow(txt, cs, e.bold != null && e.bold);
            }
            case "gradient" -> {
                TextColor f = ColorUtils.parseColor(e.from, e.name, getLogger());
                TextColor t = ColorUtils.parseColor(e.to, e.name, getLogger());
                yield ColorUtils.gradient(txt, f, t, e.bold != null && e.bold);
            }
            default -> Component.text(txt);
        };
    }

    public Config getConfigData() {
        return cfg;
    }

    public Map<UUID, Component> getCache() {
        return colCache;
    }
}