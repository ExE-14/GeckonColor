package geckocolor.listeners;

import geckocolor.GeckoColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {

    private final GeckoColor plugin = GeckoColor.getInstance();

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        plugin.apply(e.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        Component comp = plugin.getCache().getOrDefault(p.getUniqueId(), Component.text(p.getName()));

        String leg = LegacyComponentSerializer.legacySection().serialize(comp);
        String fmt = e.getFormat().replace("%1$s", leg + "§r");

        e.setFormat(fmt);
    }
}
