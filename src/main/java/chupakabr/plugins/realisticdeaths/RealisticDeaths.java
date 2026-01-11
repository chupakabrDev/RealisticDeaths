package chupakabr.plugins.realisticdeaths;

import chupakabr.plugins.realisticdeaths.configuration.GeneralConfig;
import chupakabr.plugins.realisticdeaths.corpse.CorpseTrait;
import chupakabr.plugins.realisticdeaths.listener.MyListener;
import chupakabr.plugins.util.ChupakabrPlugin;
import lombok.val;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.trait.TraitInfo;
import org.bukkit.Bukkit;

public final class RealisticDeaths extends ChupakabrPlugin {

    @Override
    public void onEnable() {
        instance = this;
        registerCustomSerializers();
        initConfigs();

        registerLifecycle();
        registerListener(new MyListener());
        CitizensAPI.getTraitFactory().registerTrait(TraitInfo.create(CorpseTrait.class));
    }

    @Override
    public void onDisable() {
        CitizensAPI.getTraitFactory().deregisterTrait(TraitInfo.create(CorpseTrait.class));
    }

    public static boolean isGSitEnabled() {
        val gSit = Bukkit.getPluginManager().getPlugin("GSit");
        return gSit != null && gSit.isEnabled();
    }

    private void initConfigs() {
        initConfig(GeneralConfig.class);
    }
}
