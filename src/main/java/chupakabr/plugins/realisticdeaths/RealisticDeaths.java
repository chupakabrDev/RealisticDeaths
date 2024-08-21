package chupakabr.plugins.realisticdeaths;

import chupakabr.plugins.realisticdeaths.death.corpse.CorpseTrait;
import chupakabr.plugins.realisticdeaths.listener.MyListener;
import lombok.Getter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.trait.TraitInfo;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class RealisticDeaths extends JavaPlugin {
    @Getter
    private static RealisticDeaths instance;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        Bukkit.getPluginManager().registerEvents(new MyListener(), this);

        CitizensAPI.getTraitFactory().registerTrait(TraitInfo.create(CorpseTrait.class));
    }

    @Override
    public void onDisable() {
        CitizensAPI.getTraitFactory().deregisterTrait(TraitInfo.create(CorpseTrait.class));
    }

    public static boolean isGSitEnabled() {
        return Bukkit.getPluginManager().getPlugin("GSit") != null;
    }
}
