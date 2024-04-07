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
import org.bukkit.Bukkit;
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
        CorpseManager.get().getCorpses().add(npc);

        var entity = (Player) npc.getEntity();
        GSitAPI.startCrawl(entity);
        GSitAPI.setCanPlayerSit(entity, false);
    }

    @Override
    public void save(DataKey key) {
        key.setLong("timer", timer);
    }

    @Override
    public void load(DataKey key) {
        this.timer = key.getLong("timer");
    }

    @EventHandler
    public void NPCClick(NPCRightClickEvent event) {
        var player = event.getClicker();

        if (player.isSneaking()) {
            var equipment = event.getNPC().getOrAddTrait(Equipment.class);

            for (int i = 1; i <= 5; i++) {
                if (equipment.get(i) == null) continue;
                var inv = player.getInventory();
                var item = equipment.get(i);

                if (Arrays.stream(inv.getStorageContents()).noneMatch(Objects::isNull)) {
                    player.getWorld().dropItemNaturally(player.getLocation(), item);
                } else inv.addItem(item);

                equipment.set(i, null);
                break;
            }

            update();
        } else {
            event.getNPC().getOrAddTrait(Inventory.class).openInventory(player);
        }
    }

    @Override
    public void run() {
        if (timer <= 0) {
            var entity = npc.getEntity();

            var inventory = getInventoryTrait().getContents();
            var equipment = getEquipmentTrait().getEquipment();

            equipment[0] = null;

            var a = Arrays.stream(inventory).filter(Objects::nonNull);
            var b = Arrays.stream(equipment).filter(Objects::nonNull);
            var items = Stream.concat(a, b).toList();

            items.forEach(item -> entity.getWorld().dropItemNaturally(entity.getLocation(), item));

            CorpseManager.get().getCorpses().remove(npc);

            this.npc.destroy();
        } else {
            timer--;
        }
    }

}
