package chupakabr.plugins.realisticdeaths.listener;

import chupakabr.plugins.realisticdeaths.RealisticDeaths;
import chupakabr.plugins.realisticdeaths.configuration.GeneralConfig;
import chupakabr.plugins.realisticdeaths.corpse.Corpse;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mannequin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import pl.mikigal.config.ConfigAPI;

public class MainListener implements Listener {
    private final GeneralConfig cfg = ConfigAPI.getConfiguration(GeneralConfig.class);

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getDrops().isEmpty() || event.getDamageSource().getDamageType() == DamageType.OUT_OF_WORLD) return;
        event.getDrops().clear();

        new Corpse(event.getPlayer());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!cfg.getCustomRespawn()) return;

        val player = event.getPlayer();
        if (event.getRespawnReason() != PlayerRespawnEvent.RespawnReason.DEATH) return;

        Bukkit.getScheduler().runTaskLater(RealisticDeaths.getInstance(), () -> {
            player.setHealth(cfg.getRespHealth());
            player.setFoodLevel(cfg.getRespFood());

            player.addPotionEffects(cfg.getRespEffects());
        }, 5);
    }

    @EventHandler
    public void onSpawn(EntitiesLoadEvent event) {
        for (val entity : event.getEntities()) {
            if (entity instanceof Mannequin mannequin && mannequin.getPersistentDataContainer().has(Corpse.TIMER_KEY))
                new Corpse(mannequin);
        }
    }

}
