package chupakabr.plugins.realisticdeaths.listener;

import chupakabr.plugins.realisticdeaths.RealisticDeaths;
import chupakabr.plugins.realisticdeaths.configuration.GeneralConfig;
import chupakabr.plugins.realisticdeaths.corpse.CorpseManager;
import chupakabr.plugins.realisticdeaths.corpse.CorpseTrait;
import lombok.val;
import net.citizensnpcs.api.trait.trait.Inventory;
import org.bukkit.Bukkit;
import org.bukkit.damage.DamageType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import pl.mikigal.config.ConfigAPI;

public class MyListener implements Listener {
    private final GeneralConfig cfg = ConfigAPI.getConfiguration(GeneralConfig.class);

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        val player = event.getEntity();
        player.addScoreboardTag("death");

        if (event.getDrops().isEmpty() || event.getDamageSource().getDamageType() == DamageType.OUT_OF_WORLD) return;
        event.getDrops().clear();

        CorpseManager.get().spawnCorpse(player);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!cfg.getCustomRespawn()) return;

        val player = event.getPlayer();
        if (!player.getScoreboardTags().contains("death")) return;
        player.removeScoreboardTag("death");

        Bukkit.getScheduler().runTaskLater(RealisticDeaths.getInstance(), () -> {
            player.setHealth(cfg.getRespHealth());
            player.setFoodLevel(cfg.getRespFood());

            player.addPotionEffects(cfg.getRespEffects());
        }, 5);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCloseInventory(InventoryCloseEvent event) {
        val corpse = CorpseManager.get().getCorpses().stream().filter(npc -> {
            val view = npc.getOrAddTrait(Inventory.class).getInventoryView();
            return view != null && view.equals(event.getInventory());
        }).findFirst().orElse(null);

        if (corpse == null) return;

        corpse.getOrAddTrait(CorpseTrait.class).update();
    }
}
