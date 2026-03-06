package geckocolor;

import java.util.*;

/**
 * Root config class representing config.json structure.
 */
public class Config {
    public String defaultColor = "&7";
    public List<Effect> effects = new ArrayList<>();
    public Map<String, String> players = new HashMap<>();
    public boolean enableNameTag = true;
    public String lang = "en";
}
