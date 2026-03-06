package geckocolor.utils;

import java.util.HashMap;
import java.util.Map;

public class LanguageManager {
    private static Map<String, String> messages = new HashMap<>();
    private static String currentLang = "en";

    public static void init(String lang) {
        currentLang = lang;
        messages.clear();
        if ("ru".equals(lang)) {
            // Русский
            messages.put("gui.title", "Выбери цвет");
            messages.put("gui.red", "Красный");
            messages.put("gui.orange", "Оранжевый");
            messages.put("gui.yellow", "Жёлтый");
            messages.put("gui.green", "Зелёный");
            messages.put("gui.blue", "Голубой");
            messages.put("gui.dark_blue", "Синий");
            messages.put("gui.purple", "Фиолетовый");
            messages.put("gui.magenta", "Пурпурный");
            messages.put("gui.white", "Белый");
            messages.put("gui.random", "Случайный");
            messages.put("gui.background", "Фон :)");
            messages.put("gui.click-to-select", "Нажмите, чтобы выбрать {0}");
            messages.put("command.no-permission", "§cУ вас нет прав на использование этой команды.");
            messages.put("command.only-players", "§cКоманда доступна только игрокам.");
            messages.put("color.set", "§aВаш цвет изменён на {0} этот §r!");
        } else {
            // English (default)
            messages.put("gui.title", "Choose color");
            messages.put("gui.red", "Red");
            messages.put("gui.orange", "Orange");
            messages.put("gui.yellow", "Yellow");
            messages.put("gui.green", "Green");
            messages.put("gui.blue", "Blue");
            messages.put("gui.dark_blue", "Dark Blue");
            messages.put("gui.purple", "Purple");
            messages.put("gui.magenta", "Magenta");
            messages.put("gui.white", "White");
            messages.put("gui.random", "Random");
            messages.put("gui.background", "Background :)");
            messages.put("gui.click-to-select", "Click to select {0}");
            messages.put("command.no-permission", "§cYou don't have permission to use this command.");
            messages.put("command.only-players", "§cOnly players can use this command.");
            messages.put("color.set", "§aYour color has been set to {0} this §r!");
        }
    }

    public static String get(String key, Object... args) {
        String pattern = messages.getOrDefault(key, "!" + key + "!");
        if (args.length == 0) return pattern;
        return java.text.MessageFormat.format(pattern.replace("§", "&"), args).replace("&", "§");
    }
}