package chupakabr.plugins.realisticdeaths;

import chupakabr.plugins.realisticdeaths.configuration.GeneralConfig;
import chupakabr.plugins.realisticdeaths.listener.MainListener;
import chupakabr.plugins.util.ChupakabrPlugin;

public final class RealisticDeaths extends ChupakabrPlugin {

    @Override
    public void onEnable() {
        instance = this;
        registerCustomSerializers();
        initConfigs();

        registerLifecycle();
        registerListener(new MainListener());
    }

    private void initConfigs() {
        initConfig(GeneralConfig.class);
    }
}
