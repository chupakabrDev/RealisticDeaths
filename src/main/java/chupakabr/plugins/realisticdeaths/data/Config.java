package chupakabr.plugins.realisticdeaths.data;

import chupakabr.plugins.realisticdeaths.RealisticDeaths;
import org.bukkit.configuration.file.FileConfiguration;

public class Config {

    public static String getString(String path) {
        return getCfg().getString(path, "");
    }

    public static boolean getBoolean(String path) {
        return getCfg().getBoolean(path, false);
    }

    public static long getLong(String path) {
        return getCfg().getLong(path, 0L);
    }

    private static FileConfiguration getCfg() {
        return RealisticDeaths.getInstance().getConfig();
    }
}
