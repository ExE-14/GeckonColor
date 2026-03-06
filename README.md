# GeckoColor Plugin for Paper 1.21.1

GeckoColor is a lightweight plugin that lets players customize the color of their name in chat, tab list, and above their head. It supports simple colors, rainbow effects, and gradients, with optional permission-based assignment via LuckPerms. Players can pick colors through an easy GUI, and admins have full control via commands.

## What it does
=> Colors player names in chat, tab, and name tag (configurable).
=> Three effect types: simple (single color with optional formatting), rainbow (each character cycles through a list of colors), gradient (smooth transition between two colors).
=> GUI for players: open with `/color` and click on colored glass to choose a color, or the nether star for a random color.
=> Permission integration: effects can be tied to LuckPerms permissions, so players automatically get the right color based on their rank.
=> Admin commands to set player effects, change default color, reload config, and open the GUI.
=> JSON configuration with clear structure.
=> Localization: English and Russian built‑in.
=> Caching for instant updates.
=> Proper reset of formatting after the name – brackets and punctuation stay normal.

## Installation
Place the GeckoColor.jar into your `plugins` folder. If you plan to use permission‑based effects, also install LuckPerms. Restart your server. A default `config.json` will be created in `plugins/GeckoColor/`.

## Configuration (`config.json`)
```json
{
  "defaultColor": "&7",
  "effects": [
    {
      "name": "rainbow",
      "type": "rainbow",
      "colors": ["#FF0000", "#FFAA00", "#FFFF00", "#00FF00", "#00AAFF", "#AA00FF"],
      "bold": false
    },
    {
      "name": "gold",
      "type": "simple",
      "value": "&6&l",
      "permission": "group.vip"
    },
    {
      "name": "red_gradient",
      "type": "gradient",
      "from": "#FF5555",
      "to": "#AA0000",
      "bold": true,
      "permission": "group.admin"
    }
  ],
  "players": {
    "Alex": "&a",
    "2fcaf637-a75f-3781-baf2-1c244c1d4b1f": "&a"
  },
  "enableNameTag": true,
  "lang": "en"
}
```
- `defaultColor` – fallback color (code or effect name).
- `effects` – list of available effects. Each has a unique `name`, `type`, and type‑specific fields. `permission` ties it to a LuckPerms node.
- `players` – individual overrides (by name or UUID). Value can be a color code or effect name.
- `enableNameTag` – if `true`, also colors the name above the player.
- `lang` – language (`en` or `ru`).

## Commands
Admin commands need `geckocolor.admin` (default for OPs). The player command `/color` is open to everyone.
- `/color` – opens the color selection GUI.
- `/geckoColor setEffect <player> <effect>` – assigns an effect to a player (saved in `players`). Works offline (saves by UUID).
- `/geckoColor def <value>` – sets the default color.
- `/geckoColor reload` – reloads config and reapplies colors.
- `/geckoColor gui` – same as `/color`.

## LuckPerms integration
If an effect has a `permission` field, any player with that exact permission node will automatically get that effect (unless overridden in `players`). Permissions are checked in the order effects are listed.

Example: give VIPs a gold effect.
1. In `config.json`, add an effect with `"permission": "group.vip"`.
2. In LuckPerms: `/lp user Steve parent add vip`.
3. Reload with `/geckoColor reload`.

## Adding new effects
Simply add a new object to the `effects` array with a unique `name` and the required fields for its type. Then use `/geckoColor setEffect <player> <name>` or assign it via permission.

## Localization
Set `"lang"` to `"ru"` for Russian messages and GUI titles. The plugin ships with English and Russian; more languages can be added by editing the LanguageManager class (requires Java).

## Tips
- After editing `config.json`, use `/geckoColor reload` to apply changes.
- If a player doesn't see the new color, clear the cache by reloading or having them rejoin.
- Use hex colors like `#FF69B4` for precise shades in rainbow and gradient effects.
- For simple colors, standard Minecraft codes (`&c`, `&6`, etc.) work fine.

GeckoColor is simple, flexible, and designed to make your server’s chat more vibrant. For any issues or suggestions, contact the developer.
