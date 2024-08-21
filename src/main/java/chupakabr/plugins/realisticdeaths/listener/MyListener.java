package chupakabr.plugins.realisticdeaths.listener;

import chupakabr.plugins.realisticdeaths.RealisticDeaths;
import chupakabr.plugins.realisticdeaths.data.Config;
import chupakabr.plugins.realisticdeaths.death.corpse.CorpseManager;
import chupakabr.plugins.realisticdeaths.death.corpse.CorpseTrait;
import net.citizensnpcs.api.trait.trait.Inventory;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import plugins.util.Utils;

import java.util.List;

public class MyListener implements Listener {

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!Config.getBoolean("corpse.enable")) return;

        var player = event.getEntity();
        player.addScoreboardTag("death");

        if (event.getDrops().isEmpty()) return;
        event.getDrops().clear();

        CorpseManager.get().spawnCorpse(player);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!Config.getBoolean("bad-respawn")) return;

        var player = event.getPlayer();
        if (!player.getScoreboardTags().contains("death")) return;
        player.removeScoreboardTag("death");

        Bukkit.getScheduler().runTaskLater(RealisticDeaths.getInstance(), () -> {
            player.setHealth(2.0);
            player.setFoodLevel(6);

            var effects = List.of(
                    new PotionEffect(PotionEffectType.DARKNESS, 20 * 5, 1),
                    new PotionEffect(PotionEffectType.NAUSEA, 20 * 10, 1)
            );

            player.addPotionEffects(effects);
        }, 5);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCloseInventory(InventoryCloseEvent event) {
        var corpse = Utils.findByProperty(CorpseManager.get().getCorpses(), npc -> {
            var view = npc.getOrAddTrait(Inventory.class).getInventoryView();
            return view != null && view.equals(event.getInventory());
        });

        if (corpse == null) return;

        corpse.getOrAddTrait(CorpseTrait.class).update();
    }
}
