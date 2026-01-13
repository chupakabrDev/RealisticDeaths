package chupakabr.plugins.realisticdeaths.corpse;

import chupakabr.plugins.realisticdeaths.RealisticDeaths;
import chupakabr.plugins.realisticdeaths.configuration.GeneralConfig;
import dev.geco.gsit.api.GSitAPI;
import lombok.val;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.persistence.Persist;
import net.citizensnpcs.api.trait.Trait;
import net.citizensnpcs.api.trait.TraitName;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.api.trait.trait.Inventory;
import net.citizensnpcs.api.util.DataKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import pl.mikigal.config.ConfigAPI;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

@TraitName("corpse")
public class CorpseTrait extends Trait {
    private final GeneralConfig cfg = ConfigAPI.getConfiguration(GeneralConfig.class);

    @Persist("realisticcorpse.corpse")
    private long timer = cfg.getCorpseLifetime();
    @Persist("realisticcorpse.corpse")
    private long health = cfg.getCorpseMaxHealth();

    public CorpseTrait() {
        super("corpse");
    }

    public void update() {
        val inventory = getInventoryTrait().getContents();
        val equipment = getEquipmentTrait().getEquipment();

        if (Stream.concat(Arrays.stream(inventory), Arrays.stream(equipment)).allMatch(Objects::isNull)) {
            getInventoryTrait().getInventoryView().close();
            npc.destroy();
        }
    }

    private Inventory getInventoryTrait() {
        return npc.getOrAddTrait(Inventory.class);
    }

    private Equipment getEquipmentTrait() {
        return npc.getOrAddTrait(Equipment.class);
    }

    @Override
    public void onSpawn() {
        CorpseManager.get().getCorpses().add(npc);
        val player = (Player) npc.getEntity();
        if (RealisticDeaths.isGSitEnabled()) GSitAPI.setPlayerCanUsePlayerSit(player.getUniqueId(), false);
    }

    @Override
    public void save(DataKey key) {
        key.setLong("timer", timer);
        key.setLong("health", health);
    }

    @Override
    public void load(DataKey key) {
        this.timer = key.getLong("timer");
        this.health = key.getLong("health");

        val player = (Player) npc.getEntity();
        if (RealisticDeaths.isGSitEnabled()) GSitAPI.setPlayerCanUsePlayerSit(player.getUniqueId(), false);
    }

    @EventHandler
    public void onNPCClick(NPCRightClickEvent event) {
        val player = event.getClicker();

        if (player.isSneaking()) {
            val equipment = event.getNPC().getOrAddTrait(Equipment.class);

            for (Equipment.EquipmentSlot slot : Equipment.EquipmentSlot.values()) {
                if (equipment.get(slot) == null) continue;
                val inv = player.getInventory();
                val item = equipment.get(slot);

                if (Arrays.stream(inv.getStorageContents()).noneMatch(Objects::isNull)) {
                    player.getWorld().dropItemNaturally(player.getLocation(), item);
                } else inv.addItem(item);

                equipment.set(slot, null);
                break;
            }

            update();
        } else {
            event.getNPC().getOrAddTrait(Inventory.class).openInventory(player);
        }
    }

    @Override
    public void run() {
        val player = (Player) npc.getEntity();
        if (player == null)
            return;

        if (player.isInLava() && cfg.getCorpseLavaDamage()) {
            health--;
        }

        if (timer <= 0 || health < 1) {
            getInventoryTrait().getInventoryView().close();

            val inventory = getInventoryTrait().getContents();
            val equipment = getEquipmentTrait().getEquipment();

            equipment[0] = null;

            val a = Arrays.stream(inventory).filter(Objects::nonNull);
            val b = Arrays.stream(equipment).filter(Objects::nonNull);
            val items = Stream.concat(a, b).toList();

            items.forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
            CorpseManager.get().getCorpses().remove(npc);
            this.npc.destroy();
        } else {
            timer--;
        }
    }

}
