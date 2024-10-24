package chupakabr.plugins.realisticdeaths;

import chupakabr.plugins.realisticdeaths.corpse.CorpseTrait;
import chupakabr.plugins.realisticdeaths.listener.MyListener;
import chupakabr.plugins.util.command.ReloadCommand;
import chupakabr.plugins.util.configuration.Config;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.Getter;
import lombok.val;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.trait.TraitInfo;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Collections;

@SuppressWarnings("UnstableApiUsage")
public final class RealisticDeaths extends JavaPlugin {
    @Getter
    private static RealisticDeaths instance;
    private static Config cfg;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        cfg = new Config(new File(getDataFolder(), "config.yml"));

        Bukkit.getPluginManager().registerEvents(new MyListener(), this);

        CitizensAPI.getTraitFactory().registerTrait(TraitInfo.create(CorpseTrait.class));

        val manager = this.getLifecycleManager();
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            val commands = event.registrar();
            commands.register("reload",
                    "Reload configs",
                    new ReloadCommand(this, Collections.singletonList("reload"),
                            "realisticdeaths.reload", () -> cfg = new Config(new File(getDataFolder(), "config.yml"))));
        });
    }

    @Override
    public void onDisable() {
        CitizensAPI.getTraitFactory().deregisterTrait(TraitInfo.create(CorpseTrait.class));
    }

    public static Config cfg() {
        return cfg;
    }

    public static boolean isGSitEnabled() {
        return Bukkit.getPluginManager().getPlugin("GSit") != null;
    }
}
