package chupakabr.plugins.realisticdeaths;

import chupakabr.plugins.realisticdeaths.listener.MainListener;
import chupakabr.plugins.util.ChupakabrPlugin;

public final class RealisticDeaths extends ChupakabrPlugin {

    @Override
    public void onEnable() {
        instance = this;

        registerLifecycle();
        registerListeners(new MainListener());
    }
}
