package chupakabr.plugins.realisticdeaths.listener;

import chupakabr.plugins.realisticdeaths.RealisticDeaths;
import chupakabr.plugins.realisticdeaths.corpse.CorpseManager;
import chupakabr.plugins.realisticdeaths.corpse.CorpseTrait;
import lombok.val;
import net.citizensnpcs.api.trait.trait.Inventory;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class MyListener implements Listener {

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        val player = event.getEntity();
        player.addScoreboardTag("death");

        if (event.getDrops().isEmpty()) return;
        event.getDrops().clear();

        CorpseManager.get().spawnCorpse(player);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!RealisticDeaths.cfg().getBoolean("custom-respawn.enable")) return;

        val player = event.getPlayer();
        if (!player.getScoreboardTags().contains("death")) return;
        player.removeScoreboardTag("death");

        Bukkit.getScheduler().runTaskLater(RealisticDeaths.getInstance(), () -> {
            player.setHealth(RealisticDeaths.cfg().getDouble("custom-respawn.respawn-health"));
            player.setFoodLevel(RealisticDeaths.cfg().getInt("custom-respawn.respawn-food"));

            player.addPotionEffects(RealisticDeaths.cfg().gerEffectList("custom-respawn.respawn-effects"));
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
