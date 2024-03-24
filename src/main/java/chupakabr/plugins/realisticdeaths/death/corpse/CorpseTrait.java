package chupakabr.plugins.realisticdeaths.death.corpse;

import chupakabr.plugins.realisticdeaths.data.Config;
import dev.geco.gsit.api.GSitAPI;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.persistence.Persist;
import net.citizensnpcs.api.trait.Trait;
import net.citizensnpcs.api.trait.TraitName;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.api.trait.trait.Inventory;
import net.citizensnpcs.api.util.DataKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

@TraitName("corpse")
public class CorpseTrait extends Trait {
    @Persist("realisticcorpse.corpse")
    private long timer = Config.getLong("corpse.lifetime");

    public CorpseTrait() {
        super("corpse");
    }
    
    public void update() {
        var inventory = getInventoryTrait().getContents();
        var equipment = getEquipmentTrait().getEquipment();

        if (Stream.concat(Arrays.stream(inventory), Arrays.stream(equipment)).allMatch(Objects::isNull)) {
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
        super.onSpawn();

        CorpseManager.getCorpses().add(npc);

        var entity = (Player) npc.getEntity();
        GSitAPI.startCrawl(entity);
        GSitAPI.setCanPlayerSit(entity, false);
    }

    @Override
    public void save(DataKey key) {
        super.save(key);
        key.setLong("timer", timer);
    }

    @Override
    public void load(DataKey key) {
        this.timer = key.getLong("timer");
    }

    @Override
    public void onDespawn() {
        super.onDespawn();

        var entity = npc.getEntity();

        var inventory = getInventoryTrait().getContents();
        var equipment = getEquipmentTrait().getEquipment();

        var a = Arrays.stream(inventory).filter(Objects::nonNull);
        var b = Arrays.stream(equipment).filter(Objects::nonNull);
        var items = Stream.concat(a, b).toList();

        items.forEach(item -> entity.getWorld().dropItemNaturally(entity.getLocation(), item));

        CorpseManager.getCorpses().remove(npc);
    }

    @EventHandler
    public void NPCClick(NPCRightClickEvent event) {
        var player = event.getClicker();

        if (player.isSneaking()) {
            Equipment equipment = getEquipmentTrait();

            for (int i = 1; i <= 5; i++) {
                if (equipment.get(i) != null) {
                    player.getInventory().addItem(equipment.get(i));
                    equipment.set(i, null);
                    break;
                }
            }
            
            update();
        } else {
            getInventoryTrait().openInventory(player);
        }
    }

    @Override
    public void run() {
        if (timer <= 0) {
            this.npc.destroy();
        } else {
            timer--;
        }
    }

}
